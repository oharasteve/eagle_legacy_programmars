// Copyright Eagle Legacy Modernization, LLC, 2010-date
// Added on the shane branch, Dec 12, 2026: pseudo-text for COPY ... REPLACING ==a== BY ==b==

package com.eagle.programmar.COBOL.Terminals;

import com.eagle.core.EagleSyntax;
import com.eagle.parsers.EagleFileReader;
import com.eagle.parsers.EagleLineReader;
import com.eagle.tokens.TerminalToken;

/** Text between == delimiters, possibly empty (====), on one line. */
public class COBOL_PseudoText extends TerminalToken
{
	private String _text = "";

	@Override
	public boolean parse(EagleFileReader lines)
	{
		if (findStart(lines) == FOUND.EOF) return false;
		EagleSyntax syntax = getSyntax();
		EagleLineReader rec = lines.get(_currentLine);
		int recLen = syntax.recLen(lines, _currentLine);
		if (_currentChar + 1 >= recLen) return false;
		if (rec.charAt(_currentChar) != '=' || rec.charAt(_currentChar + 1) != '=') return false;
		int at = rec.indexOf("==", _currentChar + 2);
		if (at < 0 || at + 1 >= recLen) return false;
		_text = rec.substring(_currentChar, at + 2);
		foundIt(_currentLine, at + 1);
		return true;
	}

	@Override
	public String toString()
	{
		return _text;
	}

	@Override
	public void setValue(String val)
	{
		_text = val;
	}

	@Override
	public String showString()
	{
		return "==pseudo-text==";
	}

	@Override
	public String description()
	{
		return "COPY REPLACING pseudo-text between == delimiters";
	}

	@Override
	public DisplayStyle getDisplayStyle()
	{
		return DisplayStyle.LITERAL;
	}
}
