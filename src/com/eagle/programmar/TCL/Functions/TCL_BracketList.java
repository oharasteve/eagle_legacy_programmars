// Copyright Eagle Legacy Modernization LLC, 2010-date
// Added on the shane branch, Dec 2026: [list a b c] builds a list.

package com.eagle.programmar.TCL.Functions;

import java.util.ArrayList;

import com.eagle.interpret.EagleInterpreter;
import com.eagle.interpret.EagleRunnable;
import com.eagle.math.EagleValue;
import com.eagle.programmar.TCL.TCL_Expression;
import com.eagle.programmar.TCL.TCL_List;
import com.eagle.programmar.TCL.TCL_Word;
import com.eagle.programmar.TCL.Terminals.TCL_Keyword;
import com.eagle.tokens.PrimaryOperator;
import com.eagle.tokens.TokenList;
import com.eagle.tokens.punctuation.PunctuationLeftBracket;
import com.eagle.tokens.punctuation.PunctuationRightBracket;

public class TCL_BracketList extends PrimaryOperator implements EagleRunnable
{
	public @S(10) PunctuationLeftBracket leftBracket;
	public @S(20) @DOC("TclCmd/list.html") TCL_Keyword LIST = new TCL_Keyword("list");
	public @S(30) @OPT TokenList<TCL_Word> elements;
	public @S(40) PunctuationRightBracket rightBracket;

	@Override
	public void interpret(EagleInterpreter interpreter)
	{
		ArrayList<EagleValue> vals = new ArrayList<EagleValue>();
		if (elements != null && elements.isPresent())
		{
			for (TCL_Expression expr : elements._elements)
			{
				vals.add(interpreter.getEagleValue(expr));
			}
		}
		interpreter.pushEagleValue(TCL_List.toArray(vals));
	}
}
