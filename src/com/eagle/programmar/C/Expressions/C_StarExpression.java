// Copyright Eagle Legacy Modernization, 2010-date
// Original author: Steven A. O'Hara, Mar 31, 2024

package com.eagle.programmar.C.Expressions;

import com.eagle.interpret.EagleInterpreter;
import com.eagle.interpret.EagleRunnable;
import com.eagle.math.EagleValue;
import com.eagle.programmar.C.C_Expression;
import com.eagle.programmar.C.Runtime.C_Runtime;
import com.eagle.tokens.PrecedenceOperator.AllowedPrecedence;
import com.eagle.tokens.PrimaryOperator;
import com.eagle.tokens.punctuation.PunctuationStar;

public class C_StarExpression extends PrimaryOperator
		implements EagleRunnable
{
	public @S(10) PunctuationStar star;
	public @S(20) C_Expression expr = new C_Expression(C_MultiplicativeExpression.class,
			AllowedPrecedence.HIGHER); // -a * b is (-a) * b; (int) x + 1 is ((int) x) + 1

	@Override
	public void interpret(EagleInterpreter interpreter)
	{
		EagleValue pointer = interpreter.getEagleValue(expr);
		interpreter.pushEagleValue(C_Runtime.decay(C_Runtime.of(interpreter).derefValue(pointer)));
	}
}
