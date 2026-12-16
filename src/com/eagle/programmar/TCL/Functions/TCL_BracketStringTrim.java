// Copyright Eagle Legacy Modernization LLC, 2010-date
// Added on the shane branch, Dec 2026: [string trim|trimleft|trimright str ?chars?].

package com.eagle.programmar.TCL.Functions;

import com.eagle.interpret.EagleInterpreter;
import com.eagle.interpret.EagleRunnable;
import com.eagle.programmar.TCL.TCL_Word;
import com.eagle.programmar.TCL.Terminals.TCL_Keyword;
import com.eagle.programmar.TCL.Terminals.TCL_KeywordChoice;
import com.eagle.tokens.PrimaryOperator;
import com.eagle.tokens.punctuation.PunctuationLeftBracket;
import com.eagle.tokens.punctuation.PunctuationRightBracket;

public class TCL_BracketStringTrim extends PrimaryOperator implements EagleRunnable
{
	public @S(10) PunctuationLeftBracket leftBracket;
	public @S(20) @DOC("TclCmd/string.html") TCL_Keyword STRING = new TCL_Keyword("string");
	public @S(30) TCL_KeywordChoice TRIM = new TCL_KeywordChoice("trim", "trimleft", "trimright");
	public @S(40) TCL_Word str;
	public @S(50) @OPT TCL_Word chars;
	public @S(60) PunctuationRightBracket rightBracket;

	// Without chars, Tcl trims white space, including newlines
	private static final String WHITE_SPACE = " \t\n\r\f\013\0";

	@Override
	public void interpret(EagleInterpreter interpreter)
	{
		String s = interpreter.getStrValue(str);
		String trimChars = WHITE_SPACE;
		if (chars != null && chars.isPresent())
		{
			trimChars = interpreter.getStrValue(chars);
		}

		String which = TRIM.toString().toLowerCase();
		int sc = 0;
		int ec = s.length();
		if (!which.equals("trimright"))
		{
			while (sc < ec && trimChars.indexOf(s.charAt(sc)) >= 0) sc++;
		}
		if (!which.equals("trimleft"))
		{
			while (ec > sc && trimChars.indexOf(s.charAt(ec - 1)) >= 0) ec--;
		}
		interpreter.pushStr(s.substring(sc, ec));
	}
}
