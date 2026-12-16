// Copyright Eagle Legacy Modernization LLC, 2010-date
// Added on the shane branch, Dec 2026: sizeof applied to an expression without parentheses.

package com.eagle.programmar.C.Functions;

import com.eagle.interpret.EagleInterpreter;
import com.eagle.interpret.EagleRunnable;
import com.eagle.programmar.C.C_Expression;
import com.eagle.programmar.C.Expressions.C_MultiplicativeExpression;
import com.eagle.programmar.C.Runtime.C_Runtime;
import com.eagle.programmar.C.Terminals.C_Keyword;
import com.eagle.tokens.PrecedenceOperator.AllowedPrecedence;
import com.eagle.tokens.PrimaryOperator;

// sizeof buf, sizeof table / sizeof table[0]
public class C_SizeOfUnary extends PrimaryOperator
		implements EagleRunnable
{
	public @S(10) C_Keyword SIZEOF = new C_Keyword("sizeof");
	public @S(20) C_Expression expr = new C_Expression(C_MultiplicativeExpression.class,
			AllowedPrecedence.HIGHER); // -a * b is (-a) * b; (int) x + 1 is ((int) x) + 1

	@Override
	public void interpret(EagleInterpreter interpreter)
	{
		interpreter.pushInt(C_Runtime.of(interpreter).sizeOfOperand(expr));
	}
}
