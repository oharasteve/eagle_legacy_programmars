// Copyright Eagle Legacy Modernization, LLC, 2010-date
// Original author: Steven A. O'Hara, Dec 1, 2014

package com.eagle.programmar.Bash;

import java.util.ArrayList;
import java.util.Collection;

import com.eagle.core.AbstractLanguage;
import com.eagle.generate.EagleGenerator;
import com.eagle.generate.StaticEnum;
import com.eagle.generate.TypeEnum;
import com.eagle.interpret.EagleInterpreter;
import com.eagle.interpret.EagleRunnable;
import com.eagle.metrics.AssignMetrics;
import com.eagle.programmar.Bash.Commands.Bash_ExportCommand;
import com.eagle.programmar.Bash.Commands.Bash_Function;
import com.eagle.programmar.Bash.Commands.Bash_Function.Bash_Function_Explicit;
import com.eagle.tokens.AbstractToken;
import com.eagle.tokens.TokenList;
import com.eagle.tokens.interfaces.AbstractExpression;
import com.eagle.tokens.interfaces.AbstractStatement;
import com.eagle.tokens.interfaces.AbstractType;
import com.eagle.tokens.interfaces.AbstractVariable;
import com.eagle.transform.EagleTransformableFunction;
import com.eagle.transform.EagleTransformableProgram;
import com.eagle.transform.EagleTransformer;

public class Bash_Program extends AbstractLanguage
		implements EagleRunnable, EagleTransformableProgram
{
	public static final String BASH = "Bash";

	public Bash_Program()
	{
		super(BASH, new Bash_Syntax());
	}

	@Override
	public String getDocRoot()
	{
		return "https://www.gnu.org/savannah-checkouts/gnu/bash/manual/bash.html";
	}

	public @S(10) TokenList<Bash_Element> statements;

	@Override
	public void interpret(EagleInterpreter interpreter)
	{
		// First pass, just collect all the FUNCTION definitions
		for (Bash_Element stmt : statements._elements)
		{
			AbstractToken which = stmt.element.getWhich();
			if (which instanceof Bash_Function)
			{
				Bash_Function fn = (Bash_Function) which;
				if (fn.getWhich() instanceof Bash_Function_Explicit)
				{
					Bash_Function_Explicit func = (Bash_Function_Explicit) fn.getWhich();
					interpreter.addFunction(func.id.getValue(), func);
				}
			}
		}

		// Second pass, execute the program
		for (Bash_Element stmt : statements._elements)
		{
			interpreter.tryToInterpret(stmt.element);
		}
	}

	// A Bash function returns its exit status, and its 'echo' output is what $(...) captures.
	// A transformed function returns that output; the exit status ($?) is a global.
	public static final String EXIT_STATUS = "exitStatus";
	public static final String STDOUT = "stdout";

	// The name of a Bash variable in the new program
	public static String targetName(String name)
	{
		if (name.equals("?"))
		{
			return EXIT_STATUS;
		}
		if (Character.isDigit(name.charAt(0)))
		{
			return "arg" + name; // $1, $2, ...
		}
		return name;
	}

	// As in AWK, $true and $false are the booleans, and cannot be redefined
	public static boolean isTrueOrFalse(String name)
	{
		return name.equals("true") || name.equals("false");
	}

	// The metrics also record $1, $2 and $? as variables
	public static boolean isLocalVariable(String name)
	{
		if (isTrueOrFalse(name)) return false;
		return Character.isLetter(name.charAt(0)) || name.charAt(0) == '_';
	}

	// The type of a variable, from the metrics of the function (or program) that holds the token
	public static TypeEnum findVariableType(EagleTransformer transformer, AbstractToken token, String name)
	{
		AbstractToken scope = token;
		while (scope != null && !(scope instanceof Bash_Function_Explicit) && !(scope instanceof Bash_Program))
		{
			scope = scope.getParent();
		}
		if (scope == null || transformer._metrics == null)
		{
			return null;
		}
		String scopeStr = scope.getStartLine() + "-" + scope.getEndLine();
		for (AssignMetrics met : transformer._metrics.findVarsInScope(scopeStr))
		{
			if (met._symbolName.equals(name))
			{
				return met.uniqueType();
			}
		}
		return null;
	}

	@Override
	public AbstractLanguage transformProgram(EagleTransformer transformer,
			EagleGenerator<AbstractStatement, AbstractExpression, AbstractVariable, AbstractType> generator)
	{
		// The exit status is shared by the program and its functions, so declare it first
		for (Bash_Element stmt : statements._elements)
		{
			if (stmt.element.getWhich() instanceof Bash_Function)
			{
				AbstractType intType = generator.transformType(TypeEnum.INTEGER, null, this);
				AbstractExpression zero = generator.newNumberExpression("0", this);
				AbstractStatement statusStmt = generator.newDataDeclaration(StaticEnum.STATIC, EXIT_STATUS,
						null, intType, zero, this);
				generator.addStatement(statusStmt, this);
				break;
			}
		}

		// First pass, transform all the Function definitions
		for (Bash_Element stmt : statements._elements)
		{
			AbstractToken which = stmt.element.getWhich();
			if (which instanceof Bash_Function)
			{
				AbstractToken fn = ((Bash_Function) which).getWhich();
				if (fn instanceof EagleTransformableFunction)
				{
					((EagleTransformableFunction) fn).transformFunction(transformer, generator);
				}
			}
		}

		// Exported variables that are set only once become constants
		for (Bash_Element stmt : statements._elements)
		{
			AbstractToken which = stmt.element.getWhich();
			if (which instanceof Bash_ExportCommand)
			{
				Bash_ExportCommand export = (Bash_ExportCommand) which;
				AbstractStatement constStmt = export.transformConstant(transformer, generator);
				if (constStmt != null)
				{
					generator.addStatement(constStmt, stmt);
				}
			}
		}

		// Are there any global variables we need to declare?
		String scopeStr = this._currentLine + "-" + this._endLine;
		ArrayList<AssignMetrics> asgMetrics = transformer._metrics.findVarsInScope(scopeStr);
		for (AssignMetrics met : asgMetrics)
		{
			String name = targetName(met._symbolName);
			TypeEnum typE = met.uniqueType();
			if (typE != TypeEnum.VOID && isLocalVariable(met._symbolName) && !generator.isKnownConstant(name))
			{
				AbstractType abstrType = generator.transformType(typE, null, this);
				AbstractStatement dataStmt = generator.newDataDeclaration(StaticEnum.NONE, name,
						null, abstrType, null, this);
				generator.addStatement(dataStmt, this);
			}
		}

		// Second pass, transform all the data and logic
		for (Bash_Element stmt : statements._elements)
		{
			AbstractToken which = stmt.element.getWhich();
			if (!(which instanceof Bash_Function))
			{
				Collection<AbstractStatement> newStmts = transformer.transformStatement(generator, which);
				if (newStmts != null)
				{
					for (AbstractStatement newStmt : newStmts)
					{
						generator.addStatement(newStmt, stmt);
					}
				}
			}
		}

		return generator.getTransformedProgram();
	}
}
