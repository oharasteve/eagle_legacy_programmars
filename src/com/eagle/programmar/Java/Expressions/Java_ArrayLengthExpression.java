// Copyright Eagle Legacy Modernization LLC, 2010-date
// Added on the shane branch, Dec 2026: array.length, the length field of an array.

package com.eagle.programmar.Java.Expressions;

import java.util.ArrayList;

import com.eagle.generate.EagleGenerator;
import com.eagle.interpret.EagleInterpreter;
import com.eagle.interpret.EagleRunnable;
import com.eagle.math.EagleArray;
import com.eagle.math.EagleValue;
import com.eagle.programmar.Generate.ModernGenerator;
import com.eagle.programmar.Java.Java_Expression;
import com.eagle.programmar.Java.Java_Generator;
import com.eagle.programmar.Java.Terminals.Java_Keyword;
import com.eagle.tokens.AbstractToken;
import com.eagle.tokens.PrecedenceOperator;
import com.eagle.tokens.interfaces.AbstractExpression;
import com.eagle.tokens.interfaces.AbstractStatement;
import com.eagle.tokens.interfaces.AbstractType;
import com.eagle.tokens.interfaces.AbstractVariable;
import com.eagle.tokens.punctuation.PunctuationPeriod;
import com.eagle.transform.EagleTransformableExpression;
import com.eagle.transform.EagleTransformer;

public class Java_ArrayLengthExpression extends PrecedenceOperator
		implements EagleRunnable, EagleTransformableExpression
{
	public @S(10) Java_Expression expression = new Java_Expression(this, AllowedPrecedence.ATLEAST);
	public @S(20) @NOSPACE PunctuationPeriod dot;
	public @S(30) @NOSPACE Java_Keyword LENGTH = new Java_Keyword("length");

	@Override
	public void interpret(EagleInterpreter interpreter)
	{
		EagleValue value = interpreter.getEagleValue(expression);
		if (!(value instanceof EagleArray))
		{
			throw new RuntimeException("Not an array: " + expression);
		}
		ArrayList<EagleValue> values = ((EagleArray) value).getArrayValue();
		interpreter.pushInt(values == null ? 0 : values.size());
	}

	@Override
	public AbstractExpression transformExpression(EagleTransformer transformer,
			EagleGenerator<AbstractStatement, AbstractExpression, AbstractVariable, AbstractType> generator)
	{
		AbstractExpression theExpr = transformer.transformExpression(generator, expression);
		return ModernGenerator.of(generator, "the length of an array").newArrayLength(theExpr, this);
	}

	public static Java_Expression generateArrayLength(Java_Expression expr, AbstractToken source)
	{
		Java_ArrayLengthExpression lenExpr = new Java_ArrayLengthExpression();
		lenExpr.expression = expr;
		lenExpr.dot = new PunctuationPeriod();

		lenExpr.setTransformationSource(source);
		return Java_Generator.wrapExpression(lenExpr);
	}
}
