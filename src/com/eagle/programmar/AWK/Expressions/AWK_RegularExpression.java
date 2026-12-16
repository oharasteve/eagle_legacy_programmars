// Copyright Eagle Legacy Modernization, 2010-date
// Original author: Steven A. O'Hara, Mar 31, 2024

package com.eagle.programmar.AWK.Expressions;

import com.eagle.interpret.EagleInterpreter;
import com.eagle.interpret.EagleRunnable;
import com.eagle.programmar.AWK.AWK_Expression;
import com.eagle.programmar.AWK.Terminals.AWK_PunctuationChoice;
import com.eagle.programmar.AWK.Values.AWK_Regex;
import com.eagle.programmar.AWK.Values.AWK_Value;
import com.eagle.tokens.PrecedenceOperator;

public class AWK_RegularExpression extends PrecedenceOperator implements EagleRunnable
{
	public @S(10) AWK_Expression left = new AWK_Expression(this, AllowedPrecedence.ATLEAST);
	public @S(20) AWK_PunctuationChoice operator = new AWK_PunctuationChoice("~", "!~");
	public @S(30) AWK_Expression right = new AWK_Expression(this, AllowedPrecedence.HIGHER);

	// Added on the shane branch, Dec 2026: s ~ re is 1 if re matches anywhere in s; !~ the opposite
	@Override
	public void interpret(EagleInterpreter interpreter)
	{
		String str = AWK_Value.toStr(interpreter.getEagleValue(left));
		boolean found = AWK_Regex.fromArgument(interpreter, right).matcher(str).find();
		interpreter.pushBool(operator.getValue().equals("~") ? found : !found);
	}
}
