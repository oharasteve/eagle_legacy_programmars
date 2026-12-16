// Copyright Eagle Legacy Modernization, 2010-date
// Original author: Steven A. O'Hara, Mar 31, 2024

package com.eagle.programmar.C.Expressions;

import com.eagle.interpret.EagleInterpreter;
import com.eagle.interpret.EagleRunnable;
import com.eagle.math.EagleValue;
import com.eagle.programmar.C.C_Expression;
import com.eagle.programmar.C.Runtime.C_Runtime;
import com.eagle.programmar.C.Terminals.C_PunctuationChoice;
import com.eagle.tokens.PrecedenceOperator;

public class C_ShiftExpression extends PrecedenceOperator
		implements EagleRunnable
{
	public @S(10) C_Expression left = new C_Expression(this, AllowedPrecedence.ATLEAST);
	public @S(20) C_PunctuationChoice operator = new C_PunctuationChoice("<<", ">>", ">>>");
	public @S(30) C_Expression rightShift = new C_Expression(this, AllowedPrecedence.HIGHER);

	// a << n and a >> n
	@Override
	public void interpret(EagleInterpreter interpreter)
	{
		EagleValue a = interpreter.getEagleValue(left);
		EagleValue b = interpreter.getEagleValue(rightShift);
		interpreter.pushEagleValue(C_Runtime.bitwise(a, operator.getValue(), b));
	}
}
