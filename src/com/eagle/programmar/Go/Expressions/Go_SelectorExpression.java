// Copyright Eagle Legacy Modernization LLC, 2010-date
// Added on the shane branch, Dec 2026: a field of a struct that is not a plain variable, as in
// items[1].label or makeItem().label

package com.eagle.programmar.Go.Expressions;

import com.eagle.interpret.EagleInterpreter;
import com.eagle.interpret.EagleRunnable;
import com.eagle.math.EagleValue;
import com.eagle.programmar.Go.Go_Expression;
import com.eagle.programmar.Go.Symbols.Go_Identifier_Reference;
import com.eagle.programmar.Go.Values.Go_StructValue;
import com.eagle.tokens.PrecedenceOperator;
import com.eagle.tokens.punctuation.PunctuationPeriod;

public class Go_SelectorExpression extends PrecedenceOperator implements EagleRunnable
{
	public @S(10) Go_Expression expr = new Go_Expression(this, AllowedPrecedence.ATLEAST);
	public @S(20) @DOC("#Selectors") PunctuationPeriod dot;
	public @S(30) Go_Identifier_Reference field;

	@Override
	public void interpret(EagleInterpreter interpreter)
	{
		EagleValue value = interpreter.getEagleValue(expr);
		if (!(value instanceof Go_StructValue))
		{
			throw new RuntimeException("Unable to select ." + field.getValue() + " from " + value);
		}
		interpreter.pushEagleValue(((Go_StructValue) value).getField(field.getValue()));
	}
}
