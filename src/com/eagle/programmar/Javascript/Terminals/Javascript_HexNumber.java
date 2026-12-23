// Copyright Eagle Legacy Modernization LLC, 2010-date
// Original author: Steven A. O'Hara, Nov 15, 2014

package com.eagle.programmar.Javascript.Terminals;

import com.eagle.tokens.terminals.TerminalHexNumberToken;
import com.eagle.tokens.AbstractToken;

public class Javascript_HexNumber extends TerminalHexNumberToken
{
	public Javascript_HexNumber()
	{
		super("0x", "Lln", false);
	}

	// Added on the shane branch, Dec 2026: for the TypeScript_Generator
	public static Javascript_HexNumber generateHexNumber(String value, AbstractToken source)
	{
		Javascript_HexNumber hex = new Javascript_HexNumber();
		hex.setValue(value);
		hex.setTransformationSource(source);
		return hex;
	}
}
