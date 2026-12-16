// Copyright Eagle Legacy Modernization LLC, 2010-date
// Added on the shane branch, Dec 2026: [string first|last needle haystack ?start?] for any strings.

package com.eagle.programmar.TCL.Functions;

import com.eagle.interpret.EagleInterpreter;
import com.eagle.interpret.EagleRunnable;
import com.eagle.programmar.TCL.TCL_List;
import com.eagle.programmar.TCL.TCL_Word;
import com.eagle.programmar.TCL.Terminals.TCL_Keyword;
import com.eagle.programmar.TCL.Terminals.TCL_KeywordChoice;
import com.eagle.tokens.PrimaryOperator;
import com.eagle.tokens.punctuation.PunctuationLeftBracket;
import com.eagle.tokens.punctuation.PunctuationRightBracket;

// The index of the first (or last) place the needle occurs, or -1.
// For first, the search starts at start; for last, the match must begin at or before start.
public class TCL_BracketStringFind extends PrimaryOperator implements EagleRunnable
{
	public @S(10) PunctuationLeftBracket leftBracket;
	public @S(20) @DOC("TclCmd/string.html") TCL_Keyword STRING = new TCL_Keyword("string");
	public @S(30) TCL_KeywordChoice FIND = new TCL_KeywordChoice("first", "last");
	public @S(40) TCL_Word needle;
	public @S(50) TCL_Word haystack;
	public @S(60) @OPT TCL_Word start;
	public @S(70) PunctuationRightBracket rightBracket;

	@Override
	public void interpret(EagleInterpreter interpreter)
	{
		String patt = interpreter.getStrValue(needle);
		String str = interpreter.getStrValue(haystack);
		boolean first = FIND.toString().equalsIgnoreCase("first");
		if (start != null && start.isPresent())
		{
			int sc = TCL_List.index(interpreter.getStrValue(start), str.length());
			if (first)
			{
				interpreter.pushInt(str.indexOf(patt, Math.max(sc, 0)));
			}
			else
			{
				interpreter.pushInt(sc < 0 ? -1 : str.lastIndexOf(patt, sc));
			}
		}
		else
		{
			interpreter.pushInt(first ? str.indexOf(patt) : str.lastIndexOf(patt));
		}
	}
}
