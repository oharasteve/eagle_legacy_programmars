// Copyright Eagle Legacy Modernization LLC, 2010-date
// Original author: Steven A. O'Hara, Mar 26, 2014

package com.eagle.programmar.TCL.Terminals;

import com.eagle.interpret.EagleInterpreter;
import com.eagle.interpret.EagleRunnable;
import com.eagle.tokens.terminals.TerminalHexNumberToken;

public class TCL_HexNumber extends TerminalHexNumberToken implements EagleRunnable
{
	public TCL_HexNumber()
	{
		super("0x", null, false);
	}

	// Shane branch, Dec 2026: a hex number in an expression, like 0x1F
	@Override
	public void interpret(EagleInterpreter interpreter)
	{
		interpreter.pushInt(Integer.parseInt(getValue().substring(2), 16));
	}
}
