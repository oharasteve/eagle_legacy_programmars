// Copyright Eagle Legacy Modernization, 2010-date
// Original author: Steven A. O'Hara, Sep 30, 2015

package com.eagle.programmar.AWK;

import java.util.ArrayList;

import com.eagle.core.AbstractLanguage;
import com.eagle.generate.EagleGenerator;
import com.eagle.generate.StaticEnum;
import com.eagle.generate.TypeEnum;
import com.eagle.interpret.EagleInterpreter;
import com.eagle.interpret.EagleRunnable;
import com.eagle.metrics.AssignMetrics;
import com.eagle.programmar.AWK.Statements.AWK_ExitStatement.AWK_ExitException;
import com.eagle.programmar.AWK.Terminals.AWK_Comment;
import com.eagle.programmar.AWK.Terminals.AWK_EndOfLine;
import com.eagle.programmar.AWK.Terminals.AWK_KeywordChoice;
import com.eagle.programmar.AWK.Values.AWK_Output;
import com.eagle.tokens.AbstractToken;
import com.eagle.tokens.TokenChooser;
import com.eagle.tokens.TokenList;
import com.eagle.tokens.TokenSequence;
import com.eagle.tokens.interfaces.AbstractExpression;
import com.eagle.tokens.interfaces.AbstractStatement;
import com.eagle.tokens.interfaces.AbstractType;
import com.eagle.tokens.interfaces.AbstractVariable;
import com.eagle.transform.EagleTransformableProgram;
import com.eagle.transform.EagleTransformer;

public class AWK_Program extends AbstractLanguage
		implements EagleRunnable, EagleTransformableProgram
{
	public static final String AWK = "AWK";

	public AWK_Program()
	{
		super(AWK, new AWK_Syntax());
	}

	@Override
	public String getDocRoot()
	{
		return "https://www.gnu.org/software/gawk/manual/gawk.html";
	}

	// Added on the shane branch, Dec 2026: a comparison in AWK is the number 1 or 0
	@Override
	public String booleanName(boolean flag)
	{
		if (flag) return "1";
		return "0";
	}

	public @S(10) TokenList<AWK_Element> elements;

	public static class AWK_Element extends TokenChooser
	{
		public @CHOICE AWK_Command XXcommand;
		public @FIRST AWK_CommentLine XXcomment;
		public @CHOICE AWK_Function XXfunction;
	}

	public static class AWK_CommentLine extends TokenSequence
	{
		public @S(10) AWK_Comment comment;
		public @S(20) AWK_EndOfLine eoln;
	}

	@Override
	public void interpret(EagleInterpreter interpreter)
	{
		// First pass, just collect all the FUNCTION definitions
		for (AWK_Element element : elements._elements)
		{
			AbstractToken which = element.getWhich();
			if (which instanceof AWK_Function)
			{
				AWK_Function fn = (AWK_Function) which;
				interpreter.addFunction(fn.id.getValue(), fn);
			}
		}

		// Second pass, execute the program: the BEGIN actions, then (if there are other rules)
		// the input records, then the END actions. exit skips to the END actions; exit in an
		// END action stops at once.
		try
		{
			runCommands(interpreter, "BEGIN");
			for (AWK_Element element : elements._elements)
			{
				AbstractToken which = element.getWhich();
				if (which instanceof AWK_Command && !pattern((AWK_Command) which).equalsIgnoreCase("BEGIN"))
				{
					throw new RuntimeException(
							"Rules other than BEGIN read input records, which are not supported (exit in BEGIN skips them)");
				}
			}
			AWK_Output.closeAll(interpreter);
			return;
		}
		catch (AWK_ExitException ex)
		{
			if (ex._exitCode != null) interpreter._exitCode = ex._exitCode.intValue();
		}
		try
		{
			runCommands(interpreter, "END");
		}
		catch (AWK_ExitException ex)
		{
			if (ex._exitCode != null) interpreter._exitCode = ex._exitCode.intValue();
		}
		finally
		{
			AWK_Output.closeAll(interpreter);
		}
	}

	// Added on the shane branch, Dec 2026 (before, every action ran once, in order)
	private void runCommands(EagleInterpreter interpreter, String which)
	{
		for (AWK_Element element : elements._elements)
		{
			AbstractToken token = element.getWhich();
			if (token instanceof AWK_Command && pattern((AWK_Command) token).equalsIgnoreCase(which))
			{
				interpreter.tryToInterpret(((AWK_Command) token).action);
			}
		}
	}

	// BEGIN, END, or "" for a rule that runs on each input record
	private static String pattern(AWK_Command cmd)
	{
		if (cmd.condition == null || !cmd.condition.isPresent()) return "";
		AWK_Condition cond = cmd.condition.getPrimaryElement(0);
		if (cond.getWhich() instanceof AWK_KeywordChoice)
		{
			return ((AWK_KeywordChoice) cond.getWhich()).getValue();
		}
		return "";
	}

	@Override
	public AbstractLanguage transformProgram(EagleTransformer transformer,
			EagleGenerator<AbstractStatement, AbstractExpression, AbstractVariable, AbstractType> generator)
	{
		// First pass, transform all the Function definitions
		for (AWK_Element elt : elements._elements)
		{
			AbstractToken which = elt.getWhich();
			if (which instanceof AWK_Function)
			{
				AWK_Function func = (AWK_Function) which;
				// System.err.println("****** Found func " + func.id.getValue());
				func.transformFunction(transformer, generator);
			}
		}

		// Are there any global variables we need to declare?
		String scopeStr = this._currentLine + "-" + this._endLine;
		ArrayList<AssignMetrics> asgMetrics = transformer._metrics.findVarsInScope(scopeStr);
		for (AssignMetrics met : asgMetrics)
		{
			TypeEnum typE = met.uniqueType();
			if (typE != TypeEnum.VOID)
			{
				AbstractType abstrType = generator.transformType(typE, null, this);

				AbstractExpression initExpr = null;
				if (typE == TypeEnum.HASH)
				{
					// Need to create an empty hashmap
					initExpr = generator.newClassCreation(abstrType, null, this);
				}

				// System.err.println("****** Found var " + met._symbolName);
				AbstractStatement dataStmt = generator.newDataDeclaration(StaticEnum.NONE, met._symbolName,
						null, abstrType, initExpr, this);
				generator.addStatement(dataStmt, this);
			}
		}

		// Second pass, transform all the data and logic
		for (AWK_Element elt : elements._elements)
		{
			AbstractToken which2 = elt.getWhich();
			if (which2 instanceof AWK_Command)
			{
				AWK_Command cmd = (AWK_Command) which2;
				ArrayList<AbstractStatement> stmts2 = transformer.transformStatement(generator, cmd.action);
				for (AbstractStatement stmt2 : stmts2)
				{
					generator.addStatement(stmt2, cmd);
				}
			}
		}

		return generator.getTransformedProgram();
	}
}
