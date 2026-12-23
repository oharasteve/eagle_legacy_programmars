// Copyright Eagle Legacy Modernization, 2010-date
// Original author: Steven A. O'Hara, Aug 8, 2011

package com.eagle.programmar.C.Statements;

import com.eagle.interpret.EagleInterpreter;
import com.eagle.interpret.EagleRunnableWithResult;
import com.eagle.programmar.C.C_Expression;
import com.eagle.programmar.C.C_Program.C_StatementOrComment;
import com.eagle.programmar.C.Runtime.C_Runtime;
import com.eagle.programmar.C.Terminals.C_Comment;
import com.eagle.programmar.C.Terminals.C_Keyword;
import com.eagle.tokens.AbstractToken;
import com.eagle.tokens.TokenChooser;
import com.eagle.tokens.TokenList;
import com.eagle.tokens.TokenSequence;
import com.eagle.tokens.interfaces.AbstractStatement;
import com.eagle.tokens.punctuation.PunctuationColon;
import com.eagle.tokens.punctuation.PunctuationLeftBrace;
import com.eagle.tokens.punctuation.PunctuationLeftParen;
import com.eagle.tokens.punctuation.PunctuationRightBrace;
import com.eagle.tokens.punctuation.PunctuationRightParen;

public class C_SwitchStatement extends TokenSequence
		implements EagleRunnableWithResult, AbstractStatement
{
	public @S(10) @DOC("#The-switch-Statement") C_Keyword SWITCH = new C_Keyword("switch");
	public @S(20) PunctuationLeftParen leftParen;
	public @S(30) C_Expression val;
	public @S(40) PunctuationRightParen rightParen;
	public @S(50) @OPT C_Comment comment;
	public @S(60) PunctuationLeftBrace leftBrace;
	public @S(70) @OPT TokenList<C_SwitchClause> switchClause;
	public @S(80) PunctuationRightBrace rightBrace;

	public static class C_SwitchClause extends TokenChooser
	{
		public @CHOICE C_Comment XXcomment;
		public @CHOICE C_CaseClause XXcaseClause;
		public @CHOICE C_DefaultClause XXdefaultClause;
	}

	public static class C_CaseClause extends TokenSequence
	{
		public @S(10) C_Keyword CASE = new C_Keyword("case");
		public @S(20) C_Expression expr;
		public @S(30) PunctuationColon colon;
		public @S(40) @OPT TokenList<C_StatementOrComment> statements;
	}

	public static class C_DefaultClause extends TokenSequence
	{
		public @S(10) C_Keyword DEFAULT = new C_Keyword("default");
		public @S(20) PunctuationColon colon;
		public @S(30) @OPT TokenList<C_StatementOrComment> statements;
	}

	// Jumps to the matching case (or default) and falls through until a break
	@Override
	public Eagle_Statement_Result interpretStatement(EagleInterpreter interpreter)
	{
		int value = C_Runtime.toInt(interpreter.getEagleValue(val));
		if (switchClause == null || switchClause.size() == 0) return Eagle_Statement_Result.NORMAL;

		int start = -1;
		int defaultAt = -1;
		for (int i = 0; i < switchClause.size() && start < 0; i++)
		{
			AbstractToken clause = switchClause._elements.get(i).getWhich();
			if (clause instanceof C_CaseClause)
			{
				if (C_Runtime.toInt(interpreter.getEagleValue(((C_CaseClause) clause).expr)) == value) start = i;
			}
			else if (clause instanceof C_DefaultClause)
			{
				defaultAt = i;
			}
		}
		if (start < 0) start = defaultAt;
		if (start < 0) return Eagle_Statement_Result.NORMAL;

		for (int i = start; i < switchClause.size(); i++)
		{
			AbstractToken clause = switchClause._elements.get(i).getWhich();
			TokenList<C_StatementOrComment> statements = null;
			if (clause instanceof C_CaseClause) statements = ((C_CaseClause) clause).statements;
			else if (clause instanceof C_DefaultClause) statements = ((C_DefaultClause) clause).statements;
			if (statements == null) continue;
			for (C_StatementOrComment stmt : statements._elements)
			{
				Eagle_Statement_Result result = interpreter.tryToInterpret(stmt);
				if (result == Eagle_Statement_Result.BREAK) return Eagle_Statement_Result.NORMAL;
				if (result != Eagle_Statement_Result.NORMAL) return result; // continue, return
			}
		}
		return Eagle_Statement_Result.NORMAL;
	}
}
