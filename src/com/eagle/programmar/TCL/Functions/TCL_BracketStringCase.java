// Copyright Eagle Legacy Modernization LLC, 2010-date
// Added on the shane branch, Dec 2026: [string toupper|tolower str].

package com.eagle.programmar.TCL.Functions;

import com.eagle.interpret.EagleInterpreter;
import com.eagle.interpret.EagleRunnable;
import com.eagle.programmar.TCL.TCL_Word;
import com.eagle.programmar.TCL.Terminals.TCL_Keyword;
import com.eagle.programmar.TCL.Terminals.TCL_KeywordChoice;
import com.eagle.tokens.PrimaryOperator;
import com.eagle.tokens.punctuation.PunctuationLeftBracket;
import com.eagle.tokens.punctuation.PunctuationRightBracket;

public class TCL_BracketStringCase extends PrimaryOperator implements EagleRunnable
{
	public @S(10) PunctuationLeftBracket leftBracket;
	public @S(20) @DOC("TclCmd/string.html") TCL_Keyword STRING = new TCL_Keyword("string");
	public @S(30) TCL_KeywordChoice CASE = new TCL_KeywordChoice("toupper", "tolower");
	public @S(40) TCL_Word str;
	public @S(50) PunctuationRightBracket rightBracket;

	@Override
	public void interpret(EagleInterpreter interpreter)
	{
		String s = interpreter.getStrValue(str);
		if (CASE.toString().equalsIgnoreCase("toupper"))
		{
			interpreter.pushStr(s.toUpperCase());
		}
		else
		{
			interpreter.pushStr(s.toLowerCase());
		}
	}
}
