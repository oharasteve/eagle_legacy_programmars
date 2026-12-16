// Copyright Eagle Legacy Modernization LLC, 2010-date
// Added on the shane branch, Dec 2026: upvar ?level? otherVar myVar ?otherVar myVar ...?

package com.eagle.programmar.TCL.Statements;

import com.eagle.interpret.EagleInterpreter;
import com.eagle.interpret.EagleRunnable;
import com.eagle.programmar.TCL.TCL_Frame;
import com.eagle.programmar.TCL.TCL_Word;
import com.eagle.programmar.TCL.Symbols.TCL_Identifier_Reference;
import com.eagle.programmar.TCL.Terminals.TCL_Keyword;
import com.eagle.programmar.TCL.Terminals.TCL_Number;
import com.eagle.programmar.TCL.Terminals.TCL_Punctuation;
import com.eagle.scope.EagleScope;
import com.eagle.tokens.TokenList;
import com.eagle.tokens.TokenSequence;
import com.eagle.tokens.interfaces.AbstractStatement;

// A local name for a variable of the caller (level 1, the default), of a caller further up, or #0 global
public class TCL_UpvarStatement extends TokenSequence
		implements AbstractStatement, EagleRunnable
{
	public @S(10) @DOC("TclCmd/upvar.html") TCL_Keyword UPVAR = new TCL_Keyword("upvar");
	public @S(20) @OPT TCL_UpvarLevel level;
	public @S(30) TokenList<TCL_UpvarPair> pairs;

	public static class TCL_UpvarLevel extends TokenSequence
	{
		public @S(10) @OPT TCL_Punctuation hash = new TCL_Punctuation('#');
		public @S(20) TCL_Number number;
	}

	public static class TCL_UpvarPair extends TokenSequence
	{
		public @S(10) TCL_Word otherVar;
		public @S(20) TCL_Identifier_Reference myVar;
	}

	@Override
	public void interpret(EagleInterpreter interpreter)
	{
		String levelStr = "1";
		if (level != null && level.isPresent())
		{
			levelStr = level.number.getValue();
			if (level.hash != null && level.hash.isPresent()) levelStr = "#" + levelStr;
		}
		EagleScope otherScope = TCL_Frame.levelScope(interpreter, levelStr);

		for (TCL_UpvarPair pair : pairs._elements)
		{
			String otherName = interpreter.getStrValue(pair.otherVar);
			TCL_Frame.linkVariable(interpreter, pair.myVar.getValue(), otherName, otherScope);
		}
	}
}
