// Copyright Eagle Legacy Modernization LLC, 2010-date
// Added on the shane branch, Dec 2026: [lindex list ?index ...?] for any list, like [lindex [list a b] 1].

package com.eagle.programmar.TCL.Functions;

import com.eagle.interpret.EagleInterpreter;
import com.eagle.interpret.EagleRunnable;
import com.eagle.math.EagleValue;
import com.eagle.programmar.TCL.TCL_Expression;
import com.eagle.programmar.TCL.TCL_Word;
import com.eagle.programmar.TCL.Terminals.TCL_Keyword;
import com.eagle.tokens.PrimaryOperator;
import com.eagle.tokens.TokenList;
import com.eagle.tokens.punctuation.PunctuationLeftBracket;
import com.eagle.tokens.punctuation.PunctuationRightBracket;

// Several indexes reach into nested lists: [lindex {{a b} {c d}} 1 0] is c
public class TCL_BracketLindexList extends PrimaryOperator implements EagleRunnable
{
	public @S(10) PunctuationLeftBracket leftBracket;
	public @S(20) @DOC("TclCmd/lindex.html") TCL_Keyword LINDEX = new TCL_Keyword("lindex");
	public @S(30) TCL_Word list;
	public @S(40) @OPT TokenList<TCL_Word> indexes;
	public @S(50) PunctuationRightBracket rightBracket;

	@Override
	public void interpret(EagleInterpreter interpreter)
	{
		EagleValue value = interpreter.getEagleValue(list);
		if (indexes != null && indexes.isPresent())
		{
			for (TCL_Expression index : indexes._elements)
			{
				value = TCL_BracketLindex.element(value, interpreter.getStrValue(index));
			}
		}
		interpreter.pushEagleValue(value);
	}
}
