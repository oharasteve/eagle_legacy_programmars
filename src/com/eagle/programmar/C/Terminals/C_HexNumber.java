// Copyright Eagle Legacy Modernization LLC, 2010-date
// Original author: Steven A. O'Hara, Aug 8, 2011

package com.eagle.programmar.C.Terminals;

import com.eagle.interpret.EagleInterpreter;
import com.eagle.interpret.EagleRunnable;
import com.eagle.programmar.C.Runtime.C_Runtime;
import com.eagle.tokens.terminals.TerminalHexNumberToken;

public class C_HexNumber extends TerminalHexNumberToken implements EagleRunnable
{
	public C_HexNumber()
	{
		super("0x", "LlUu", false);
	}

	// Added on the shane branch, Dec 2026: C's suffixes (10u, 10L, 1.5f), octal 017, and ints that
	// do not fit in the engine's 32 bits
	@Override
	public void interpret(EagleInterpreter interpreter)
	{
		interpreter.pushEagleValue(C_Runtime.number(getValue()));
	}
}
