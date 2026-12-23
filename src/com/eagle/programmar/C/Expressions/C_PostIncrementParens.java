// Copyright Eagle Legacy Modernization, 2010-date
// Original author: Steven A. O'Hara, Mar 31, 2026

package com.eagle.programmar.C.Expressions;

import com.eagle.interpret.EagleInterpreter;
import com.eagle.interpret.EagleRunnable;
import com.eagle.math.EagleValue;
import com.eagle.programmar.C.Runtime.C_Runtime;
import com.eagle.programmar.C.Runtime.C_Runtime.C_Lvalue;
import com.eagle.programmar.C.Terminals.C_PunctuationChoice;
import com.eagle.tokens.PrimaryOperator;

public class C_PostIncrementParens extends PrimaryOperator
		implements EagleRunnable
{
	public @S(10) C_Parenthesized_Expression expr; // Cannot be just C_Expression -- infinite loop
	public @S(20) C_PunctuationChoice operator = new C_PunctuationChoice("++", "--");

	@Override
	public void interpret(EagleInterpreter interpreter)
	{
		C_Runtime runtime = C_Runtime.of(interpreter);
		if (expr.exprs.expression.size() != 1) throw new RuntimeException("(a, b)++ is not valid C");
		C_Lvalue target = runtime.lvalue(expr.exprs.expression.first(), expr);
		EagleValue prev = target.get();
		int delta = operator.getValue().equals("++") ? 1 : -1;
		runtime.assign(target, C_Runtime.step(prev, delta));
		interpreter.pushEagleValue(prev);
	}
}
