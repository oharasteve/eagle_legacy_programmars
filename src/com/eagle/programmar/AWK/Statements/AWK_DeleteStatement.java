// Copyright Eagle Legacy Modernization LLC, 2010-date
// Added on the shane branch, Dec 2026: delete a[k] removes one element, delete a all of them.

package com.eagle.programmar.AWK.Statements;

import com.eagle.interpret.EagleInterpreter;
import com.eagle.interpret.EagleRunnable;
import com.eagle.programmar.AWK.AWK_Variable;
import com.eagle.programmar.AWK.Terminals.AWK_Keyword;
import com.eagle.programmar.AWK.Values.AWK_Array;
import com.eagle.programmar.AWK.Values.AWK_Value;
import com.eagle.tokens.TokenSequence;
import com.eagle.tokens.interfaces.AbstractStatement;

public class AWK_DeleteStatement extends TokenSequence implements AbstractStatement, EagleRunnable
{
	public @S(10) @DOC("#Delete") AWK_Keyword DELETE = new AWK_Keyword("delete");
	public @S(20) AWK_Variable var;

	@Override
	public void interpret(EagleInterpreter interpreter)
	{
		AWK_Array array = var.arrayFor(interpreter, var);
		if (var.hasSubscript())
		{
			array.remove(AWK_Value.subscript(interpreter.getEagleValue(var.subscripts.first().expr)));
		}
		else
		{
			array.clear();
		}
	}
}
