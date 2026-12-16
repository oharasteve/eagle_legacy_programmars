// Copyright Eagle Legacy Modernization LLC, 2010-date
// Original author: Steven A. O'Hara, Jul 5, 2022

package com.eagle.programmar.Go;

import com.eagle.interpret.EagleInterpreter;
import com.eagle.interpret.EagleRunnable;
import com.eagle.math.EagleValue;
import com.eagle.programmar.Go.Functions.Go_Library;
import com.eagle.programmar.Go.Statements.Go_Function;
import com.eagle.programmar.Go.Symbols.Go_Identifier_Reference;
import com.eagle.programmar.Go.Values.Go_FunctionValue;
import com.eagle.programmar.Go.Values.Go_StructValue;
import com.eagle.tokens.AbstractFunction;
import com.eagle.tokens.SeparatedList;
import com.eagle.tokens.TokenSequence;
import com.eagle.tokens.punctuation.PunctuationLeftBracket;
import com.eagle.tokens.punctuation.PunctuationPeriod;
import com.eagle.tokens.punctuation.PunctuationRightBracket;

public class Go_Variable extends TokenSequence implements EagleRunnable
{
	public @S(10) SeparatedList<Go_Identifier_Reference, PunctuationPeriod> vars;
	public @S(20) @OPT Go_Subscript subscript;

	public static class Go_Subscript extends TokenSequence
	{
		public @S(10) PunctuationLeftBracket leftBracket;
		public @S(20) Go_Expression expr;
		public @S(30) PunctuationRightBracket rightBracket;
	}

	@Override
	public void interpret(EagleInterpreter interpreter)
	{
		Go_Identifier_Reference first = vars.first();
		EagleValue value = interpreter.findSymbol(first.toString());

		// Added on the shane branch, Dec 2026: a function name used as a value, struct fields
		// (a.b.c), and a subscript only when there is one
		if (value == null)
		{
			AbstractFunction fn = interpreter.findFunction(first.getValue());
			if (!(fn instanceof Go_Function))
			{
				throw new RuntimeException("Undefined: " + first.getValue());
			}
			value = new Go_FunctionValue((Go_Function) fn);
		}

		for (int i = 1; i < vars.getPrimaryCount(); i++)
		{
			String field = vars.getPrimaryElement(i).getValue();
			if (!(value instanceof Go_StructValue))
			{
				throw new RuntimeException("Unable to select ." + field + " from " + value);
			}
			value = ((Go_StructValue) value).getField(field);
		}

		if (subscript != null && subscript.isPresent())
		{
			int subscr = interpreter.getIntValue(subscript.expr);
			value = Go_Library.index(value, subscr);
		}

		interpreter.pushEagleValue(value);
	}
}
