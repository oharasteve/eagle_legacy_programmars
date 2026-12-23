// Copyright Eagle Legacy Modernization LLC, 2010-date
// Added on the shane branch, Dec 2026: a call through a function value, funcs[k](i).
// Generated so far; a Rust source that uses it parses, but does not run yet.

package com.eagle.programmar.Rust.Expressions;

import java.util.ArrayList;

import com.eagle.programmar.Rust.Rust_Expression;
import com.eagle.programmar.Rust.Rust_Generator;
import com.eagle.tokens.AbstractToken;
import com.eagle.tokens.PrecedenceOperator;
import com.eagle.tokens.SeparatedList;
import com.eagle.tokens.punctuation.PunctuationComma;
import com.eagle.tokens.punctuation.PunctuationLeftParen;
import com.eagle.tokens.punctuation.PunctuationRightParen;

public class Rust_CallExpression extends PrecedenceOperator
{
	public @S(10) Rust_Expression function = new Rust_Expression(this, AllowedPrecedence.ATLEAST);
	public @S(20) @NOSPACE PunctuationLeftParen leftParen;
	public @S(30) @OPT @NOSPACE SeparatedList<Rust_Expression, PunctuationComma> argList;
	public @S(40) @NOSPACE PunctuationRightParen rightParen;

	public static Rust_Expression generateCall(Rust_Expression function, ArrayList<Rust_Expression> args,
			AbstractToken source)
	{
		Rust_CallExpression call = new Rust_CallExpression();
		call.function = function;
		call.leftParen = new PunctuationLeftParen();
		call.argList = new SeparatedList<Rust_Expression, PunctuationComma>();
		for (int i = 0; i < args.size(); i++)
		{
			if (i > 0)
			{
				call.argList.addSecondaryElement(new PunctuationComma());
			}
			call.argList.addPrimaryElement(args.get(i));
		}
		call.argList.setPresent(!args.isEmpty());
		call.rightParen = new PunctuationRightParen();
		call.setTransformationSource(source);
		return Rust_Generator.wrapExpression(call);
	}
}
