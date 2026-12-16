// Copyright Eagle Legacy Modernization LLC, 2010-date
// Added on the shane branch, Dec 2026: receiver.method(args), for the generator's library calls
// (trim_end_matches, chars, take, cmp) that have no token of their own. It comes last in
// Rust_Expression, so Rust that parsed before parses the same way.

package com.eagle.programmar.Rust.Expressions;

import java.util.ArrayList;

import com.eagle.programmar.Rust.Rust_Expression;
import com.eagle.programmar.Rust.Rust_Generator;
import com.eagle.programmar.Rust.Symbols.Rust_Identifier_Reference;
import com.eagle.tokens.AbstractToken;
import com.eagle.tokens.SeparatedList;
import com.eagle.tokens.PrecedenceOperator;
import com.eagle.tokens.punctuation.PunctuationComma;
import com.eagle.tokens.punctuation.PunctuationLeftParen;
import com.eagle.tokens.punctuation.PunctuationPeriod;
import com.eagle.tokens.punctuation.PunctuationRightParen;

public class Rust_MethodCall extends PrecedenceOperator
{
	public @S(10) Rust_Expression receiver = new Rust_Expression(this, AllowedPrecedence.ATLEAST);
	public @S(20) @NOSPACE PunctuationPeriod dot;
	public @S(30) @NOSPACE Rust_Identifier_Reference method;
	public @S(40) @NOSPACE PunctuationLeftParen leftParen;
	public @S(50) @OPT @NOSPACE SeparatedList<Rust_Expression, PunctuationComma> args;
	public @S(60) @NOSPACE PunctuationRightParen rightParen;

	public static Rust_Expression generateCall(Rust_Expression receiver, String method,
			ArrayList<Rust_Expression> args, AbstractToken source)
	{
		Rust_MethodCall call = new Rust_MethodCall();
		call.receiver = receiver;
		call.dot = new PunctuationPeriod();
		call.method = new Rust_Identifier_Reference();
		call.method.setValue(method);
		call.leftParen = new PunctuationLeftParen();
		call.args = new SeparatedList<Rust_Expression, PunctuationComma>();
		call.args.setPresent(args != null && !args.isEmpty());
		if (args != null)
		{
			for (int i = 0; i < args.size(); i++)
			{
				if (i > 0) call.args.addSecondaryElement(new PunctuationComma());
				call.args.addPrimaryElement(args.get(i));
			}
		}
		call.rightParen = new PunctuationRightParen();
		call.setTransformationSource(source);
		return Rust_Generator.wrapExpression(call);
	}

	public static Rust_Expression generateCall(Rust_Expression receiver, String method, AbstractToken source)
	{
		return generateCall(receiver, method, (ArrayList<Rust_Expression>) null, source);
	}

	public static Rust_Expression generateCall(Rust_Expression receiver, String method, Rust_Expression arg,
			AbstractToken source)
	{
		ArrayList<Rust_Expression> args = new ArrayList<Rust_Expression>();
		args.add(arg);
		return generateCall(receiver, method, args, source);
	}
}
