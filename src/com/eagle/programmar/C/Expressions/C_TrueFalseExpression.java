// Copyright Eagle Legacy Modernization, 2010-date
// Original author: Steven A. O'Hara, Mar 31, 2024

package com.eagle.programmar.C.Expressions;

import com.eagle.interpret.EagleInterpreter;
import com.eagle.interpret.EagleRunnable;
import com.eagle.programmar.C.C_Expression;
import com.eagle.programmar.C.Terminals.C_Punctuation;
import com.eagle.tokens.PrecedenceOperator;
import com.eagle.tokens.punctuation.PunctuationColon;

public class C_TrueFalseExpression extends PrecedenceOperator
		implements EagleRunnable
{
	public @S(10) C_Expression left = new C_Expression(this, AllowedPrecedence.HIGHER);
	public @S(20) C_Punctuation questionMark = new C_Punctuation('?');
	public @S(30) C_Expression middle = new C_Expression(this, AllowedPrecedence.ATLEAST);
	public @S(40) PunctuationColon colon;
	public @S(50) C_Expression rightTF = new C_Expression(this, AllowedPrecedence.ATLEAST);

	@Override
	public void interpret(EagleInterpreter interpreter)
	{
		// Only the chosen operand is evaluated
		boolean cond = interpreter.getBoolValue(left);
		interpreter.pushEagleValue(interpreter.getEagleValue(cond ? middle : rightTF));
	}
}
