// Copyright Eagle Legacy Modernization, 2010-date
// Original author: Steven A. O'Hara, May 31, 2024

package com.eagle.programmar.Lisp.Functions;

import java.util.ArrayList;

import com.eagle.generate.EagleGenerator;
import com.eagle.interpret.EagleInterpreter;
import com.eagle.interpret.EagleRunnableWithResult;
import com.eagle.metrics.IfCondMetrics;
import com.eagle.programmar.Lisp.Lisp_Expression;
import com.eagle.programmar.Lisp.Lisp_Transform;
import com.eagle.programmar.Lisp.Operators.Lisp_Builtins;
import com.eagle.programmar.Lisp.Terminals.Lisp_KeywordChoice;
import com.eagle.tokens.PrimaryOperator;
import com.eagle.tokens.TokenList;
import com.eagle.tokens.TokenSequence;
import com.eagle.tokens.interfaces.AbstractExpression;
import com.eagle.tokens.interfaces.AbstractStatement;
import com.eagle.tokens.interfaces.AbstractType;
import com.eagle.tokens.interfaces.AbstractVariable;
import com.eagle.tokens.punctuation.PunctuationLeftParen;
import com.eagle.tokens.punctuation.PunctuationRightParen;
import com.eagle.transform.EagleTransformableStatement;
import com.eagle.transform.EagleTransformer;

public class Lisp_CondFunction extends PrimaryOperator 
		implements EagleRunnableWithResult, AbstractStatement, EagleTransformableStatement
{
	public @S(10) PunctuationLeftParen leftParen;
	public @S(20) @DOC("s_cond.htm") Lisp_KeywordChoice COND = new Lisp_KeywordChoice("cond");
	public @S(30) TokenList<Lisp_CondPair> pairs;
	public @S(40) PunctuationRightParen rightParen;

	private @SKIP ArrayList<IfCondMetrics> _metrics = null;

	public static class Lisp_CondPair extends TokenSequence
	{
		public @S(10) PunctuationLeftParen leftParen;
		public @S(20) Lisp_Expression condition;
		public @S(30) TokenList<Lisp_Expression> values;
		public @S(40) PunctuationRightParen rightParen;
	}

	@Override
	public Eagle_Statement_Result interpretStatement(EagleInterpreter interpreter)
	{
		if (_metrics == null)
		{
			// Had to delay to make sure line number etc are all set
			_metrics = new ArrayList<IfCondMetrics>();

			for (int i = 0; i < pairs.size(); i++)
			{
				Lisp_CondPair pair = pairs._elements.get(i);
				_metrics.add(new IfCondMetrics(interpreter._metrics, pair));
			}
		}

		// Perform action
		Eagle_Statement_Result result = Eagle_Statement_Result.NORMAL;
		int seq = 0;
		for (Lisp_CondPair condPair : pairs._elements)
		{
			boolean cond = interpreter.getBoolValue(condPair.condition);
			_metrics.get(seq).completedIf(cond);
			if (cond)
			{
				// Rarely will there be more than one value per pair
				for (Lisp_Expression expr : condPair.values._elements)
				{
					result = interpreter.tryToInterpret(expr);
					if (result != Eagle_Statement_Result.NORMAL) break;
				}
				break;
			}
			seq++;
		}
		return result;
	}

	@Override
	public AbstractStatement transformStatement(EagleTransformer transformer,
			EagleGenerator<AbstractStatement, AbstractExpression, AbstractVariable, AbstractType> generator)
	{
		return transformCond(transformer, generator, false);
	}

	// Each clause becomes an 'if', the clauses after it its 'else', and a T clause the last 'else'
	public AbstractStatement transformCond(EagleTransformer transformer,
			EagleGenerator<AbstractStatement, AbstractExpression, AbstractVariable, AbstractType> generator, boolean wantValue)
	{
		AbstractStatement result = null;
		ArrayList<AbstractStatement> ifFalse = new ArrayList<AbstractStatement>();
		for (int i = pairs.size() - 1; i >= 0; i--)
		{
			Lisp_CondPair pair = pairs._elements.get(i);
			ArrayList<AbstractStatement> ifTrue = Lisp_Transform.transformBody(transformer, generator,
					pair.values, wantValue);

			if (isAlwaysTrue(pair.condition))
			{
				ifFalse = ifTrue;
				result = null;
				continue;
			}

			AbstractExpression cond = transformer.transformExpression(generator, pair.condition);
			result = generator.newIfStatement(cond, ifTrue, ifFalse, pair);
			ifFalse = new ArrayList<AbstractStatement>();
			ifFalse.add(result);
		}

		if (result == null)
		{
			// Only a T clause
			return generator.newBlockStatement(ifFalse, this);
		}
		return result;
	}

	private static boolean isAlwaysTrue(Lisp_Expression condition)
	{
		if (condition.getWhich() instanceof Lisp_Builtins)
		{
			Lisp_Builtins builtin = (Lisp_Builtins) condition.getWhich();
			return builtin.builtins.toString().equalsIgnoreCase("T");
		}
		return false;
	}
}
