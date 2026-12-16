// Copyright Eagle Legacy Modernization LLC, 2010-date
// Added on the shane branch, Dec 2026: [string range str first last], indexes from 0, last included.

package com.eagle.programmar.TCL.Functions;

import com.eagle.interpret.EagleInterpreter;
import com.eagle.interpret.EagleRunnable;
import com.eagle.programmar.TCL.TCL_List;
import com.eagle.programmar.TCL.TCL_Word;
import com.eagle.programmar.TCL.Terminals.TCL_Keyword;
import com.eagle.tokens.PrimaryOperator;
import com.eagle.tokens.punctuation.PunctuationLeftBracket;
import com.eagle.tokens.punctuation.PunctuationRightBracket;

public class TCL_BracketStringRange extends PrimaryOperator implements EagleRunnable
{
	public @S(10) PunctuationLeftBracket leftBracket;
	public @S(20) @DOC("TclCmd/string.html") TCL_Keyword STRING = new TCL_Keyword("string");
	public @S(30) TCL_Keyword RANGE = new TCL_Keyword("range");
	public @S(40) TCL_Word str;
	public @S(50) TCL_Word first;
	public @S(60) TCL_Word last;
	public @S(70) PunctuationRightBracket rightBracket;

	@Override
	public void interpret(EagleInterpreter interpreter)
	{
		String s = interpreter.getStrValue(str);
		int len = s.length();
		int sc = TCL_List.index(interpreter.getStrValue(first), len);
		int ec = TCL_List.index(interpreter.getStrValue(last), len);

		// Out of range indexes are clipped; an empty range is an empty string
		if (sc < 0) sc = 0;
		if (ec >= len) ec = len - 1;
		if (sc > ec)
		{
			interpreter.pushStr("");
			return;
		}
		interpreter.pushStr(s.substring(sc, ec + 1));
	}
}
