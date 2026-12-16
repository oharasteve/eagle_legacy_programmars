// Copyright Eagle Legacy Modernization, 2010-date
// Original author: Steven A. O'Hara, Mar 31, 2024

package com.eagle.programmar.C.Expressions;

import com.eagle.interpret.EagleInterpreter;
import com.eagle.interpret.EagleRunnable;
import com.eagle.programmar.C.C_Expression;
import com.eagle.programmar.C.Runtime.C_Runtime;
import com.eagle.programmar.C.Runtime.C_Runtime.C_Lvalue;
import com.eagle.programmar.C.Terminals.C_PunctuationChoice;
import com.eagle.tokens.PrecedenceOperator.AllowedPrecedence;
import com.eagle.tokens.PrimaryOperator;

public class C_PreIncrementExpression extends PrimaryOperator
		implements EagleRunnable
{
	public @S(10) C_PunctuationChoice operator = new C_PunctuationChoice("++", "--");
	public @S(20) C_Expression expr = new C_Expression(C_MultiplicativeExpression.class,
			AllowedPrecedence.HIGHER); // -a * b is (-a) * b; (int) x + 1 is ((int) x) + 1

	@Override
	public void interpret(EagleInterpreter interpreter)
	{
		C_Runtime runtime = C_Runtime.of(interpreter);
		C_Lvalue target = runtime.lvalue(expr, expr);
		int delta = operator.getValue().equals("++") ? 1 : -1;
		interpreter.pushEagleValue(runtime.assign(target, C_Runtime.step(target.get(), delta)));
	}
}
