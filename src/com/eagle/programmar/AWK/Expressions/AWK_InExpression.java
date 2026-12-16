// Copyright Eagle Legacy Modernization, 2010-date
// Original author: Steven A. O'Hara, Mar 31, 2024

package com.eagle.programmar.AWK.Expressions;

import com.eagle.interpret.EagleInterpreter;
import com.eagle.interpret.EagleRunnable;
import com.eagle.programmar.AWK.AWK_Expression;
import com.eagle.programmar.AWK.AWK_Variable;
import com.eagle.programmar.AWK.Terminals.AWK_Keyword;
import com.eagle.programmar.AWK.Values.AWK_Array;
import com.eagle.programmar.AWK.Values.AWK_Value;
import com.eagle.tokens.PrecedenceOperator;

public class AWK_InExpression extends PrecedenceOperator implements EagleRunnable
{
	public @S(10) AWK_Expression left = new AWK_Expression(this, AllowedPrecedence.ATLEAST);
	public @S(20) AWK_Keyword IN = new AWK_Keyword("in");
	public @S(30) AWK_Expression right = new AWK_Expression(this, AllowedPrecedence.HIGHER);

	// Added on the shane branch, Dec 2026: (k in a) is 1 if a has that subscript, without creating it
	@Override
	public void interpret(EagleInterpreter interpreter)
	{
		if (!(right.getWhich() instanceof AWK_VariableExpression))
		{
			throw new RuntimeException("(... in ...) needs an array: " + right);
		}
		String key = AWK_Value.subscript(interpreter.getEagleValue(left));
		AWK_Variable arrayVar = ((AWK_VariableExpression) right.getWhich()).variable;
		AWK_Array array = arrayVar.arrayFor(interpreter, arrayVar);
		interpreter.pushBool(array.contains(key));
	}
}
