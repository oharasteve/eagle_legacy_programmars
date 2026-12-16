// Copyright Eagle Legacy Modernization LLC, 2010-date
// Original author: Steven A. O'Hara, Jul 6, 2015

package com.eagle.programmar.C.Terminals;

import com.eagle.interpret.EagleInterpreter;
import com.eagle.programmar.C.Runtime.C_Runtime;
import com.eagle.tokens.terminals.TerminalLiteralToken;

public class C_Character_Literal extends TerminalLiteralToken
{
	public C_Character_Literal()
	{
		super("'", true, '\\', false, false);
	}

	// 'A' is the int 65 in C, '\\0' is 0
	@Override
	public void interpret(EagleInterpreter interpreter)
	{
		String chars = C_Runtime.unescape(removeQuotes());
		if (chars.length() != 1)
		{
			throw new RuntimeException("The character constant " + this + " is not one char");
		}
		interpreter.pushInt((byte) chars.charAt(0));
	}
}
