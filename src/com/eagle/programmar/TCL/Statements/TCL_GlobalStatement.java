// Copyright Eagle Legacy Modernization LLC, 2010-date
// Added on the shane branch, Dec 2026: global a b, anywhere in a proc.

package com.eagle.programmar.TCL.Statements;

import com.eagle.interpret.EagleInterpreter;
import com.eagle.interpret.EagleRunnable;
import com.eagle.programmar.TCL.TCL_Frame;
import com.eagle.programmar.TCL.Symbols.TCL_Identifier_Reference;
import com.eagle.programmar.TCL.Terminals.TCL_Keyword;
import com.eagle.tokens.TokenList;
import com.eagle.tokens.TokenSequence;
import com.eagle.tokens.interfaces.AbstractStatement;

public class TCL_GlobalStatement extends TokenSequence
		implements AbstractStatement, EagleRunnable
{
	public @S(10) @DOC("TclCmd/global.html") TCL_Keyword GLOBAL = new TCL_Keyword("global");
	public @S(20) TokenList<TCL_Identifier_Reference> names;

	@Override
	public void interpret(EagleInterpreter interpreter)
	{
		for (TCL_Identifier_Reference name : names._elements)
		{
			TCL_Frame.linkVariable(interpreter, name.getValue(), name.getValue(),
					TCL_Frame.globalScope(interpreter));
		}
	}
}
