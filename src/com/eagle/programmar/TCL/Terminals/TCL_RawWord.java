// Copyright Eagle Legacy Modernization LLC, 2010-date
// Added on the shane branch, Dec 2026: a word of any characters up to white space, like a* or [a-z]?.

package com.eagle.programmar.TCL.Terminals;

import com.eagle.interpret.EagleInterpreter;
import com.eagle.interpret.EagleRunnable;
import com.eagle.parsers.EagleFileReader;
import com.eagle.parsers.EagleLineReader;
import com.eagle.programmar.TCL.TCL_List;
import com.eagle.tokens.terminals.TerminalLiteralToken;

// Where Tcl takes words as they are, as the patterns of a braced switch
public class TCL_RawWord extends TerminalLiteralToken implements EagleRunnable
{
	@Override
	public boolean parse(EagleFileReader lines)
	{
		if (findStart(lines) == FOUND.EOF) return false;

		EagleLineReader rec = lines.get(_currentLine);
		int recLen = rec.length();
		if (_currentChar >= recLen) return false;
		if ("{}\"".indexOf(rec.charAt(_currentChar)) >= 0) return false;

		int endChar = _currentChar;
		while (endChar < recLen && !Character.isWhitespace(rec.charAt(endChar)))
		{
			if (rec.charAt(endChar) == '\\') endChar++;
			endChar++;
		}
		if (endChar > recLen) endChar = recLen;
		foundIt(_currentLine, endChar - 1);
		_txt = rec.substring(_currentChar, endChar);
		return true;
	}

	@Override
	public String description()
	{
		return "word";
	}

	@Override
	public void interpret(EagleInterpreter interpreter)
	{
		StringBuffer sb = new StringBuffer();
		for (int i = 0; i < _txt.length(); i++)
		{
			char ch = _txt.charAt(i);
			if (ch == '\\' && i + 1 < _txt.length())
			{
				i++;
				ch = TCL_List.backslash(_txt.charAt(i));
			}
			sb.append(ch);
		}
		interpreter.pushStr(sb.toString());
	}
}
