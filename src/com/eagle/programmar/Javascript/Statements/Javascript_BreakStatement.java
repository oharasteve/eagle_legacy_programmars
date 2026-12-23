// Copyright Eagle Legacy Modernization, 2010-date
// Original author: Steven A. O'Hara, Jul 10, 2011

package com.eagle.programmar.Javascript.Statements;

import com.eagle.generate.EagleGenerator;
import com.eagle.interpret.EagleInterpreter;
import com.eagle.interpret.EagleRunnableWithResult;
import com.eagle.programmar.Javascript.Symbols.Javascript_Identifier_Reference;
import com.eagle.programmar.Javascript.Terminals.Javascript_Keyword;
import com.eagle.tokens.TokenSequence;
import com.eagle.tokens.interfaces.AbstractExpression;
import com.eagle.tokens.interfaces.AbstractStatement;
import com.eagle.tokens.interfaces.AbstractType;
import com.eagle.tokens.interfaces.AbstractVariable;
import com.eagle.tokens.punctuation.PunctuationSemicolon;
import com.eagle.transform.EagleTransformableStatement;
import com.eagle.transform.EagleTransformer;
import com.eagle.programmar.Javascript.TypeScript.TypeScript_Generator;
import com.eagle.programmar.Javascript.Javascript_Statement;
import com.eagle.tokens.AbstractToken;

public class Javascript_BreakStatement extends TokenSequence
		implements AbstractStatement, EagleRunnableWithResult,
		EagleTransformableStatement
{
	public @S(10) @DOC("js_break.asp") Javascript_Keyword BREAK = new Javascript_Keyword("break");
	public @S(20) @OPT Javascript_Identifier_Reference label;
	public @S(30) @OPT @NOSPACE PunctuationSemicolon semicolon;

	@Override
	public Eagle_Statement_Result interpretStatement(EagleInterpreter interpreter)
	{
		return Eagle_Statement_Result.BREAK;
	}

	@Override
	public AbstractStatement transformStatement(EagleTransformer transformer,
			EagleGenerator<AbstractStatement, AbstractExpression, AbstractVariable, AbstractType> generator)
	{
		return generator.newBreakStatement(this);
	}

	// Added on the shane branch, Dec 2026: for the TypeScript_Generator
	public static Javascript_Statement generateBreak(AbstractToken source)
	{
		Javascript_BreakStatement breakStmt = new Javascript_BreakStatement();
		breakStmt.semicolon = new PunctuationSemicolon();
		breakStmt.semicolon.setPresent(true);
		breakStmt.setTransformationSource(source);
		return TypeScript_Generator.wrapStatement(breakStmt);
	}
}
