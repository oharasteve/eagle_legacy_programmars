// Copyright Eagle Legacy Modernization LLC, 2010-date
// Original author: Steven A. O'Hara, Jul 15, 2022

package com.eagle.programmar.Bash.Commands;

import java.util.ArrayList;

import com.eagle.generate.EagleGenerator;
import com.eagle.interpret.EagleInterpreter;
import com.eagle.interpret.EagleRunnableWithResult;
import com.eagle.metrics.IfCondMetrics;
import com.eagle.programmar.Bash.Bash_Condition;
import com.eagle.programmar.Bash.Bash_Element;
import com.eagle.programmar.Bash.Bash_EndOfLine;
import com.eagle.programmar.Bash.Commands.Bash_Function.Bash_Function_Explicit;
import com.eagle.programmar.Bash.Terminals.Bash_Keyword;
import com.eagle.tokens.TokenList;
import com.eagle.tokens.TokenSequence;
import com.eagle.tokens.interfaces.AbstractExpression;
import com.eagle.tokens.interfaces.AbstractStatement;
import com.eagle.tokens.interfaces.AbstractType;
import com.eagle.tokens.interfaces.AbstractVariable;
import com.eagle.transform.EagleTransformableStatement;
import com.eagle.transform.EagleTransformer;

public class Bash_IfStatement extends TokenSequence
		implements AbstractStatement, EagleRunnableWithResult, EagleTransformableStatement
{
	public @S(10) @DOC("#Conditional-Constructs") Bash_Keyword IF = new Bash_Keyword("if");
	public @S(20) @OPT Bash_Keyword TEST = new Bash_Keyword("test");
	public @S(30) Bash_Condition condition;
	public @S(40) Bash_EndOfLine eoln1;
	public @S(50) Bash_Keyword THEN = new Bash_Keyword("then");
	public @S(60) @OPT Bash_EndOfLine eoln2;
	public @S(70) TokenList<Bash_Element> statements;
	public @S(80) @OPT TokenList<Bash_If_Elif> elseIfBlock;
	public @S(90) @OPT Bash_If_Else elseBlock;
	public @S(100) Bash_Keyword FI = new Bash_Keyword("fi");

	private @SKIP ArrayList<IfCondMetrics> _metrics = null;

	public static class Bash_If_Elif extends TokenSequence
	{
		public @S(10) Bash_Keyword ELIF = new Bash_Keyword("elif");
		public @S(20) Bash_Condition condition;
		public @S(30) Bash_EndOfLine eoln1;
		public @S(40) Bash_Keyword THEN = new Bash_Keyword("then");
		public @S(50) @OPT Bash_EndOfLine eoln2;
		public @S(60) TokenList<Bash_Element> statements;
	}

	public static class Bash_If_Else extends TokenSequence
	{
		public @S(10) Bash_Keyword ELSE = new Bash_Keyword("else");
		public @S(20) @OPT Bash_EndOfLine eoln;
		public @S(30) TokenList<Bash_Element> statements;
	}

	@Override
	public Eagle_Statement_Result interpretStatement(EagleInterpreter interpreter)
	{
		Eagle_Statement_Result result = Eagle_Statement_Result.NORMAL;
		TokenList<Bash_Element> todo = null;

		if (_metrics == null)
		{
			// Had to delay to make sure line number etc are all set
			_metrics = new ArrayList<IfCondMetrics>();
			_metrics.add(new IfCondMetrics(interpreter._metrics, IF));

			if (elseIfBlock != null)
			{
				for (Bash_If_Elif elif : elseIfBlock._elements)
				{
					_metrics.add(new IfCondMetrics(interpreter._metrics, elif.ELIF));
				}
			}

			if (elseBlock != null && elseBlock.isPresent())
			{
				_metrics.add(new IfCondMetrics(interpreter._metrics, elseBlock.ELSE));
			}
		}

		boolean cond1 = interpreter.getBoolValue(condition);
		_metrics.get(0).completedIf(cond1);
		if (cond1)
		{
			todo = statements;
		}
		else
		{
			int seq = 1;
			// Check for each 'else if'
			if (elseIfBlock != null)
			{
				for (Bash_If_Elif elif : elseIfBlock._elements)
				{
					boolean cond2 = interpreter.getBoolValue(elif.condition);
					_metrics.get(seq).completedIf(cond2);
					seq++;
					if (cond2)
					{
						todo = elif.statements;
						break;
					}
				}
			}

			// Check for 'else'
			if (todo == null)
			{
				if (elseBlock != null && elseBlock.isPresent())
				{
					_metrics.get(seq).completedIf(true);
					todo = elseBlock.statements;
				}
			}
		}

		if (todo != null)
		{
			result = Eagle_Statement_Result.NORMAL;
			for (Bash_Element stmt : todo._elements)
			{
				result = interpreter.tryToInterpret(stmt.element);
				if (result != Eagle_Statement_Result.NORMAL) break;
			}
		}

		return result;
	}

	// Does every branch end with 'return'?
	public boolean alwaysReturns()
	{
		if (elseBlock == null || !elseBlock.isPresent()) return false;
		if (!Bash_Function_Explicit.endsWithReturn(statements)) return false;
		if (!Bash_Function_Explicit.endsWithReturn(elseBlock.statements)) return false;
		if (elseIfBlock != null)
		{
			for (Bash_If_Elif elif : elseIfBlock._elements)
			{
				if (!Bash_Function_Explicit.endsWithReturn(elif.statements)) return false;
			}
		}
		return true;
	}

	@Override
	public AbstractStatement transformStatement(EagleTransformer transformer,
			EagleGenerator<AbstractStatement, AbstractExpression, AbstractVariable, AbstractType> generator)
	{
		AbstractExpression cond = transformer.transformExpression(generator, condition);
		ArrayList<AbstractStatement> ifTrue = Bash_Element.transformStatements(transformer, generator, statements);
		ArrayList<AbstractStatement> ifFalse = new ArrayList<AbstractStatement>();
		if (elseBlock != null && elseBlock.isPresent())
		{
			ifFalse = Bash_Element.transformStatements(transformer, generator, elseBlock.statements);
		}

		if (elseIfBlock == null || elseIfBlock.size() == 0)
		{
			return generator.newIfStatement(cond, ifTrue, ifFalse, this);
		}

		// Dang, need some "elif" blocks
		ArrayList<AbstractExpression> elseIfConds = new ArrayList<AbstractExpression>();
		ArrayList<ArrayList<AbstractStatement>> elseIfParts = new ArrayList<ArrayList<AbstractStatement>>();
		for (Bash_If_Elif elif : elseIfBlock._elements)
		{
			elseIfConds.add(transformer.transformExpression(generator, elif.condition));
			elseIfParts.add(Bash_Element.transformStatements(transformer, generator, elif.statements));
		}
		return generator.newIfElseIfStatement(cond, ifTrue, elseIfConds, elseIfParts, ifFalse, this);
	}
}
