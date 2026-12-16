// Copyright Eagle Legacy Modernization LLC, 2010-date
// Added on the shane branch, Dec 2026: concatenation of any two expressions written side by side.

package com.eagle.programmar.AWK.Expressions;

import java.util.ArrayList;

import com.eagle.generate.AdditiveEnum;
import com.eagle.generate.EagleGenerator;
import com.eagle.generate.TypeEnum;
import com.eagle.interpret.EagleInterpreter;
import com.eagle.interpret.EagleRunnable;
import com.eagle.math.EagleValue;
import com.eagle.metrics.ArgumentsMetrics;
import com.eagle.metrics.Operator2Metrics.Oper2Types;
import com.eagle.programmar.AWK.AWK_Expression;
import com.eagle.programmar.AWK.Values.AWK_Value;
import com.eagle.tokens.PrecedenceOperator;
import com.eagle.tokens.interfaces.AbstractExpression;
import com.eagle.tokens.interfaces.AbstractStatement;
import com.eagle.tokens.interfaces.AbstractType;
import com.eagle.tokens.interfaces.AbstractVariable;
import com.eagle.transform.EagleTransformableExpression;
import com.eagle.transform.EagleTransformer;

// f(x) g(y), a[i] b[j], "x" n + 1 ("x" followed by n + 1): concatenation binds less tightly
// than + and -, and more tightly than the comparisons. It replaces AWK_ConcatenationExpression,
// a primary that took only strings and variables, so "a" n + 1 was ("a" n) + 1 and "[" f(x) "]"
// read f as a variable.
public class AWK_ImplicitConcatExpression extends PrecedenceOperator
		implements EagleRunnable, EagleTransformableExpression
{
	public @S(10) AWK_Expression left = new AWK_Expression(this, AllowedPrecedence.ATLEAST);
	public @S(20) AWK_Expression right = new AWK_Expression(this, AllowedPrecedence.HIGHER);

	private @SKIP ArgumentsMetrics _metrics = null;

	// a b c is (a b) c; the outermost one evaluates every piece, so the runtime profile has one
	// entry with the type of each piece, as AWK_ConcatenationExpression recorded it
	@Override
	public void interpret(EagleInterpreter interpreter)
	{
		if (_metrics == null)
		{
			_metrics = new ArgumentsMetrics(interpreter._metrics, "CONCAT", this);
		}
		ArrayList<TypeEnum> argTypes = new ArrayList<TypeEnum>();
		StringBuilder sb = new StringBuilder();
		for (AWK_Expression piece : pieces())
		{
			EagleValue val = interpreter.getEagleValue(piece);
			argTypes.add(val.getType());
			sb.append(AWK_Value.toStr(val));
		}
		_metrics.calledWith(argTypes);
		interpreter.pushStr(sb.toString());
	}

	public ArrayList<AWK_Expression> pieces()
	{
		ArrayList<AWK_Expression> result = new ArrayList<AWK_Expression>();
		if (left.getWhich() instanceof AWK_ImplicitConcatExpression)
		{
			result.addAll(((AWK_ImplicitConcatExpression) left.getWhich()).pieces());
		}
		else
		{
			result.add(left);
		}
		result.add(right);
		return result;
	}

	// As AWK_ConcatenationExpression did it: ((a + b) + c), each a string + the next piece
	@Override
	public AbstractExpression transformExpression(EagleTransformer transformer,
			EagleGenerator<AbstractStatement, AbstractExpression, AbstractVariable, AbstractType> generator)
	{
		Oper2Types types = null;
		ArrayList<TypeEnum> metrics = transformer.findArgumentsMetric(this);
		if (metrics != null)
		{
			types = new Oper2Types();
		}
		ArrayList<AWK_Expression> pieces = pieces();
		AbstractExpression line = transformer.transformExpression(generator, pieces.get(0));
		for (int i = 1; i < pieces.size(); i++)
		{
			if (metrics != null)
			{
				types._type1 = TypeEnum.STRING;
				types._type2 = metrics.get(i);
			}
			AbstractExpression next = transformer.transformExpression(generator, pieces.get(i));
			line = generator.newAdditiveExpression(types, line, AdditiveEnum.PLUS, next, pieces.get(i));
		}
		return line;
	}
}
