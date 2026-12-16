// Copyright Eagle Legacy Modernization, 2010-date
// Original author: Steven A. O'Hara, Sep 30, 2015

package com.eagle.programmar.AWK.Terminals;

import com.eagle.interpret.EagleInterpreter;
import com.eagle.parsers.EagleFileReader;
import com.eagle.parsers.EagleLineReader;
import com.eagle.programmar.AWK.Values.AWK_Value;
import com.eagle.tokens.terminals.TerminalNumberToken;

public class AWK_Number extends TerminalNumberToken
{
	public AWK_Number()
	{
		super("eE", null, true, false, '?'); // Exponents added on the shane branch, Dec 2026
	}

	// Added on the shane branch, Dec 2026: a sign is an operator, so -2^2 is -(2^2)
	@Override
	public boolean parse(EagleFileReader lines)
	{
		if (findStart(lines) == FOUND.EOF) return false;
		EagleLineReader rec = lines.get(_currentLine);
		if (_currentChar < rec.length())
		{
			char ch = rec.charAt(_currentChar);
			if (ch == '-' || ch == '+') return false;
		}
		return super.parse(lines);
	}

	// Added on the shane branch, Dec 2026: 1e30, and integers too big for an int, are numbers too
	@Override
	public void interpret(EagleInterpreter interpreter)
	{
		String text = getValue();
		if (text.indexOf('e') >= 0 || text.indexOf('E') >= 0 || (text.indexOf('.') < 0 && text.length() > 9))
		{
			interpreter.pushEagleValue(AWK_Value.number(Double.parseDouble(text)));
			return;
		}
		super.interpret(interpreter);
	}
}
