// Copyright Eagle Legacy Modernization, 2010-date
// Original author: Steven A. O'Hara, Mar 31, 2024

package com.eagle.programmar.C.Expressions;

import com.eagle.interpret.EagleInterpreter;
import com.eagle.interpret.EagleRunnable;
import com.eagle.math.EagleValue;
import com.eagle.programmar.C.C_Expression;
import com.eagle.programmar.C.Runtime.C_Address;
import com.eagle.programmar.C.Runtime.C_Array;
import com.eagle.programmar.C.Runtime.C_CharPointer;
import com.eagle.programmar.C.Runtime.C_FunctionValue;
import com.eagle.programmar.C.Runtime.C_Runtime;
import com.eagle.programmar.C.Runtime.C_Runtime.C_CharLvalue;
import com.eagle.programmar.C.Runtime.C_Runtime.C_ElementLvalue;
import com.eagle.programmar.C.Runtime.C_Runtime.C_Lvalue;
import com.eagle.programmar.C.Terminals.C_Punctuation;
import com.eagle.tokens.PrecedenceOperator.AllowedPrecedence;
import com.eagle.tokens.PrimaryOperator;

public class C_AddressOfVariable extends PrimaryOperator
		implements EagleRunnable
{
	public @S(10) C_Punctuation ampersand = new C_Punctuation('&');
	public @S(20) C_Expression expr = new C_Expression(C_MultiplicativeExpression.class,
			AllowedPrecedence.HIGHER); // -a * b is (-a) * b; (int) x + 1 is ((int) x) + 1

	@Override
	public void interpret(EagleInterpreter interpreter)
	{
		C_Runtime runtime = C_Runtime.of(interpreter);
		C_Lvalue target = runtime.lvalue(expr, expr);
		if (target instanceof C_CharLvalue)
		{
			// &buf[i] is buf + i
			interpreter.pushEagleValue(((C_CharLvalue) target).address());
			return;
		}
		if (target instanceof C_ElementLvalue)
		{
			interpreter.pushEagleValue(((C_ElementLvalue) target).address());
			return;
		}
		EagleValue value = target.get();
		if (value instanceof C_FunctionValue || value instanceof C_CharPointer && ((C_CharPointer) value).isArray()
				|| value instanceof C_Array && ((C_Array) value).isArrayItself())
		{
			// &f is f; &array is where the array starts
			interpreter.pushEagleValue(C_Runtime.decay(value));
			return;
		}
		interpreter.pushEagleValue(new C_Address(target));
	}
}
