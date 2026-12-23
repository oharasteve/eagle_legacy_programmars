// Copyright Eagle Legacy Modernization LLC, 2010-date
// for the generators; the author wrote its sibling, break (Dec 2026)

package com.eagle.programmar.Rust.Statements;

import com.eagle.generate.EagleGenerator;
import com.eagle.interpret.EagleInterpreter;
import com.eagle.interpret.EagleRunnableWithResult;
import com.eagle.programmar.Rust.Rust_Generator;
import com.eagle.programmar.Rust.Rust_Statement;
import com.eagle.programmar.Rust.Terminals.Rust_Keyword;
import com.eagle.tokens.AbstractToken;
import com.eagle.tokens.TokenSequence;
import com.eagle.tokens.interfaces.AbstractExpression;
import com.eagle.tokens.interfaces.AbstractStatement;
import com.eagle.tokens.interfaces.AbstractType;
import com.eagle.tokens.interfaces.AbstractVariable;
import com.eagle.tokens.punctuation.PunctuationSemicolon;
import com.eagle.transform.EagleTransformableStatement;
import com.eagle.transform.EagleTransformer;

public class Rust_ContinueStatement extends TokenSequence
		implements EagleRunnableWithResult, AbstractStatement, EagleTransformableStatement
{
	public @S(10) @DOC("expressions/loop-expr.html#continue-expressions") @NEWLINE Rust_Keyword CONTINUE =
			new Rust_Keyword("continue");
	public @S(20) @OPT @NOSPACE PunctuationSemicolon semicolon;

	@Override
	public Eagle_Statement_Result interpretStatement(EagleInterpreter interpreter)
	{
		return Eagle_Statement_Result.CONTINUE;
	}

	@Override
	public AbstractStatement transformStatement(EagleTransformer transformer,
			EagleGenerator<AbstractStatement, AbstractExpression, AbstractVariable, AbstractType> generator)
	{
		return com.eagle.programmar.Generate.ObjectGenerator.of(generator, "continue").newContinueStatement(CONTINUE);
	}

	public static Rust_Statement generateContinue(AbstractToken source)
	{
		Rust_ContinueStatement brk = new Rust_ContinueStatement();
		brk.semicolon = new PunctuationSemicolon();
		brk.semicolon.setPresent(true);
		brk.setTransformationSource(source);
		return Rust_Generator.wrapStatement(brk);
	}
}
