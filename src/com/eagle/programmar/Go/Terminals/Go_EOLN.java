// Copyright Eagle Legacy Modernization LLC, 2010-date
// Original author: Steven A. O'Hara, Jul 4, 2022

package com.eagle.programmar.Go.Terminals;

import com.eagle.parsers.EagleFileReader;
import com.eagle.tokens.terminals.TerminalEndOfLine;

public class Go_EOLN extends TerminalEndOfLine
{
	// Added on the shane branch, Dec 2026: as in Go's own semicolon rule, a statement also ends
	// just before a closing ) or } on the same line, as in: func f() int { return 1 }
	private boolean _beforeClose = false;

	@Override
	public boolean parse(EagleFileReader lines)
	{
		_beforeClose = false;
		if (super.parse(lines)) return true;
		if (findStart(lines) != FOUND.GOOD) return false;
		char ch = lines.get(_currentLine).charAt(_currentChar);
		if (ch != '}' && ch != ')') return false;
		_beforeClose = true;
		foundIt(_currentLine, _currentChar - 1);
		return true;
	}

	@Override
	public String toString()
	{
		return _beforeClose ? "" : super.toString();
	}
}
