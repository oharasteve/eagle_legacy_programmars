// Copyright Eagle Legacy Modernization, 2010-date
// Original author: Steven A. O'Hara, Sep 30, 2015

package com.eagle.programmar.AWK.Statements;

import com.eagle.interpret.EagleInterpreter;
import com.eagle.interpret.EagleRunnable;
import com.eagle.programmar.AWK.AWK_ArgumentList;
import com.eagle.programmar.AWK.Functions.AWK_SubFunction;
import com.eagle.programmar.AWK.Terminals.AWK_KeywordChoice;
import com.eagle.tokens.TokenSequence;
import com.eagle.tokens.interfaces.AbstractStatement;
import com.eagle.tokens.punctuation.PunctuationLeftParen;
import com.eagle.tokens.punctuation.PunctuationRightParen;

public class AWK_SubStatement extends TokenSequence implements AbstractStatement, EagleRunnable
{
	public @S(10) @DOC("#index-sub_0028_0029-function-1") AWK_KeywordChoice SUB = new AWK_KeywordChoice("gsub", "sub");
	public @S(20) PunctuationLeftParen leftParen;
	public @S(30) AWK_ArgumentList argList;
	public @S(40) PunctuationRightParen rightParen;

	// Added on the shane branch, Dec 2026: runs as the function does, the result discarded
	@Override
	public void interpret(EagleInterpreter interpreter)
	{
		AWK_SubFunction.substitute(interpreter, SUB.getValue().equalsIgnoreCase("gsub"), argList);
	}
}
