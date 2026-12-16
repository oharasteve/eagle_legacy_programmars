// Copyright Eagle Legacy Modernization, 2010-date
// Original author: Steven A. O'Hara, Jul 10, 2011

package com.eagle.programmar.Javascript.Statements;

import com.eagle.programmar.Javascript.Javascript_Element;
import com.eagle.interpret.EagleInterpreter;
import com.eagle.interpret.EagleRunnableWithResult.Eagle_Statement_Result;
import com.eagle.interpret.EagleRunnableWithResult;
import com.eagle.tokens.AbstractToken;
import com.eagle.math.EagleValue;
import com.eagle.programmar.Javascript.Runtime.JsValues;
import com.eagle.programmar.Javascript.Runtime.JsRuntime;
import com.eagle.programmar.Javascript.Javascript_Expression;
import com.eagle.programmar.Javascript.Terminals.Javascript_Keyword;
import com.eagle.tokens.TokenSequence;
import com.eagle.tokens.interfaces.AbstractStatement;
import com.eagle.tokens.punctuation.PunctuationLeftParen;
import com.eagle.tokens.punctuation.PunctuationRightParen;
import com.eagle.tokens.punctuation.PunctuationSemicolon;
import com.eagle.programmar.Javascript.TypeScript.TypeScript_Generator;
import com.eagle.programmar.Javascript.Javascript_Statement;
import java.util.ArrayList;
import com.eagle.programmar.Javascript.Expressions.Javascript_LogicalNotExpression;
import com.eagle.programmar.Javascript.Expressions.Javascript_Parenthesized_Expression;

public class Javascript_DoStatement extends TokenSequence implements AbstractStatement, EagleRunnableWithResult
{
	public @S(10) @DOC("js_loop_while.asp") Javascript_Keyword DO = new Javascript_Keyword("do");
	public @S(20) Javascript_Element doStatement;
	public @S(30) Javascript_Keyword WHILE = new Javascript_Keyword("while");
	public @S(40) PunctuationLeftParen leftParen;
	public @S(50) @NOSPACE Javascript_Expression condition;
	public @S(60) @NOSPACE PunctuationRightParen rightParen;
	public @S(70) @OPT @NOSPACE PunctuationSemicolon semicolon;

	@Override
	public Eagle_Statement_Result interpretStatement(EagleInterpreter interpreter)
	{
		JsRuntime rt = JsRuntime.of(interpreter);
		while (true)
		{
			Eagle_Statement_Result result = interpreter.tryToInterpret(doStatement);
			if (result == Eagle_Statement_Result.BREAK) return Eagle_Statement_Result.NORMAL;
			if (result == Eagle_Statement_Result.RETURN) return result;
			if (!JsValues.truthy(rt.eval(condition))) return Eagle_Statement_Result.NORMAL;
		}
	}

	// Added on the shane branch, Dec 2026: do ... until, for the TypeScript_Generator
	public static Javascript_Statement generateDoUntilOne(Javascript_Expression cond,
			Javascript_Statement action, AbstractToken source)
	{
		Javascript_DoStatement doStmt = new Javascript_DoStatement();
		doStmt.doStatement = Javascript_Element.generateElement(action);
		doStmt.leftParen = new PunctuationLeftParen();
		doStmt.rightParen = new PunctuationRightParen();
		doStmt.semicolon = new PunctuationSemicolon();
		doStmt.semicolon.setPresent(true);

		Javascript_Expression parens = Javascript_Parenthesized_Expression.generateParenthesesIfNeeded(cond, source);
		doStmt.condition = Javascript_LogicalNotExpression.generateLogicalNot(parens, source);

		doStmt.setTransformationSource(source);
		return TypeScript_Generator.wrapStatement(doStmt);
	}

	public static Javascript_Statement generateDoUntilMany(Javascript_Expression cond,
			ArrayList<Javascript_Statement> actions, AbstractToken source)
	{
		Javascript_Statement body = Javascript_StatementBlock.generateBlock(actions, source);
		return generateDoUntilOne(cond, body, source);
	}
}
