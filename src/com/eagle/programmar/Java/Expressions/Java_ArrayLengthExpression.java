// Copyright Eagle Legacy Modernization LLC, 2010-date
// Added on the shane branch, Dec 2026: array.length, the length field of an array.

package com.eagle.programmar.Java.Expressions;

import java.util.ArrayList;

import com.eagle.interpret.EagleInterpreter;
import com.eagle.interpret.EagleRunnable;
import com.eagle.math.EagleArray;
import com.eagle.math.EagleValue;
import com.eagle.programmar.Java.Java_Expression;
import com.eagle.programmar.Java.Terminals.Java_Keyword;
import com.eagle.tokens.PrecedenceOperator;
import com.eagle.tokens.punctuation.PunctuationPeriod;

public class Java_ArrayLengthExpression extends PrecedenceOperator
		implements EagleRunnable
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
}
