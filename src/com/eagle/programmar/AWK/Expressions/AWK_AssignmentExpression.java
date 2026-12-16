// Copyright Eagle Legacy Modernization, 2010-date
// Original author: Steven A. O'Hara, Mar 31, 2024

package com.eagle.programmar.AWK.Expressions;

import com.eagle.interpret.EagleInterpreter;
import com.eagle.interpret.EagleRunnable;
import com.eagle.math.EagleValue;
import com.eagle.programmar.AWK.AWK_Expression;
import com.eagle.programmar.AWK.AWK_Variable;
import com.eagle.programmar.AWK.Terminals.AWK_PunctuationChoice;
import com.eagle.programmar.AWK.Values.AWK_Value;
import com.eagle.tokens.PrecedenceOperator;

public class AWK_AssignmentExpression extends PrecedenceOperator implements EagleRunnable
{
	public @S(10) AWK_Expression var = new AWK_Expression(this, AllowedPrecedence.ATLEAST);
	public @S(20) AWK_PunctuationChoice equals = new AWK_PunctuationChoice("=", "+=", "-=", "*=", "/=", "%=", "^=",
			"**=");
	public @S(30) AWK_Expression expr = new AWK_Expression(this, AllowedPrecedence.ATLEAST); // a = b = 0

	@Override
	public void interpret(EagleInterpreter interpreter)
	{
		if (!(var.getWhich() instanceof AWK_VariableExpression))
		{
			throw new RuntimeException("Unexpected assignment variable: " + var.getWhich());
		}

		AWK_Variable variable = ((AWK_VariableExpression) var.getWhich()).variable;
		String key = variable.key(interpreter);
		EagleValue val = interpreter.getEagleValue(expr);
		String oper = equals.getValue();
		if (!oper.equals("="))
		{
			val = AWK_Value.arithmetic(oper.substring(0, oper.length() - 1), variable.fetchAt(interpreter, key), val);
		}
		variable.storeAt(interpreter, var, key, val);

		// The value of an assignment is the value assigned
		interpreter.pushEagleValue(val);
	}
}
