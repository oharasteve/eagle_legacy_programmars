// Copyright Eagle Legacy Modernization, 2010-date
// Original author: Steven A. O'Hara, Aug 8, 2011

package com.eagle.programmar.C.Statements;

import com.eagle.interpret.EagleInterpreter;
import com.eagle.interpret.EagleRunnableWithResult;
import com.eagle.programmar.C.C_Expression;
import com.eagle.programmar.C.C_Statement;
import com.eagle.programmar.C.Terminals.C_Comment;
import com.eagle.programmar.C.Terminals.C_Keyword;
import com.eagle.tokens.TokenSequence;
import com.eagle.tokens.interfaces.AbstractStatement;
import com.eagle.tokens.punctuation.PunctuationLeftParen;
import com.eagle.tokens.punctuation.PunctuationRightParen;
import com.eagle.tokens.punctuation.PunctuationSemicolon;

public class C_DoStatement extends TokenSequence
		implements EagleRunnableWithResult, AbstractStatement
{
	public @S(10) @DOC("#The-do-Statement") C_Keyword DO = new C_Keyword("do");
	public @S(20) @OPT C_Comment comment;
	public @S(30) C_Statement doStatement;
	public @S(40) C_Keyword WHILE = new C_Keyword("while");
	public @S(50) PunctuationLeftParen leftParen;
	public @S(60) C_Expression condition;
	public @S(70) PunctuationRightParen rightParen;
	public @S(80) PunctuationSemicolon semicolon;

	// The body runs once before the condition is first tested
	@Override
	public Eagle_Statement_Result interpretStatement(EagleInterpreter interpreter)
	{
		Eagle_Statement_Result result = Eagle_Statement_Result.NORMAL;
		while (true)
		{
			result = interpreter.tryToInterpret(doStatement);
			if (result == Eagle_Statement_Result.BREAK)
			{
				result = Eagle_Statement_Result.NORMAL;
				break;
			}
			else if (result == Eagle_Statement_Result.CONTINUE)
			{
				result = Eagle_Statement_Result.NORMAL;
			}
			else if (result == Eagle_Statement_Result.RETURN || result == Eagle_Statement_Result.THROW)
			{
				break;
			}
			if (!interpreter.getBoolValue(condition)) break;
		}
		return result;
	}
}
