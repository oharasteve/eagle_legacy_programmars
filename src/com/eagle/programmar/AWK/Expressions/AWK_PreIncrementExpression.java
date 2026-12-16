// Copyright Eagle Legacy Modernization, 2010-date
// Original author: Steven A. O'Hara, Mar 31, 2024

package com.eagle.programmar.AWK.Expressions;

import com.eagle.interpret.EagleInterpreter;
import com.eagle.interpret.EagleRunnable;
import com.eagle.math.EagleInteger;
import com.eagle.math.EagleValue;
import com.eagle.programmar.AWK.AWK_Expression;
import com.eagle.programmar.AWK.AWK_Variable;
import com.eagle.programmar.AWK.Terminals.AWK_PunctuationChoice;
import com.eagle.programmar.AWK.Values.AWK_Value;
import com.eagle.tokens.PrimaryOperator;

public class AWK_PreIncrementExpression extends PrimaryOperator implements EagleRunnable
{
	public @S(10) AWK_PunctuationChoice operator = new AWK_PunctuationChoice("++", "--");
	public @S(20) AWK_Expression expr;

	@Override
	public void interpret(EagleInterpreter interpreter)
	{
		if (!(expr.getWhich() instanceof AWK_VariableExpression))
		{
			throw new RuntimeException("Cannot increment " + expr);
		}

		// The value is the number after the change
		AWK_Variable var = ((AWK_VariableExpression) expr.getWhich()).variable;
		String oper = operator.getValue().equals("++") ? "+" : "-";
		String key = var.key(interpreter);
		EagleValue curr = AWK_Value.arithmetic(oper, var.fetchAt(interpreter, key), new EagleInteger(1));
		var.storeAt(interpreter, var, key, curr);
		interpreter.pushEagleValue(curr);
	}
}
