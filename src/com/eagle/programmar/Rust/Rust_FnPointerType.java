// Copyright Eagle Legacy Modernization LLC, 2010-date
// Added on the shane branch, Dec 2026: the type of a plain function, fn(i32) -> String, for the generator

package com.eagle.programmar.Rust;

import java.util.ArrayList;

import com.eagle.programmar.Rust.Rust_Type.Rust_TypePrimitive;
import com.eagle.programmar.Rust.Terminals.Rust_Keyword;
import com.eagle.programmar.Rust.Terminals.Rust_Punctuation;
import com.eagle.tokens.SeparatedList;
import com.eagle.tokens.TokenSequence;
import com.eagle.tokens.punctuation.PunctuationComma;
import com.eagle.tokens.punctuation.PunctuationLeftParen;
import com.eagle.tokens.punctuation.PunctuationRightParen;

public class Rust_FnPointerType extends TokenSequence
{
	public @S(10) Rust_Keyword FN = new Rust_Keyword("fn");
	public @S(20) @NOSPACE PunctuationLeftParen leftParen;
	public @S(30) @OPT @NOSPACE SeparatedList<Rust_Type, PunctuationComma> params;
	public @S(40) @NOSPACE PunctuationRightParen rightParen;
	public @S(50) @OPT Rust_FnPointerReturns returns;

	public static class Rust_FnPointerReturns extends TokenSequence
	{
		public @S(10) Rust_Punctuation arrow = new Rust_Punctuation("->");
		public @S(20) Rust_Type type;
	}

	// A string parameter is &str, as in a generated function's own parameters
	public static Rust_Type generateFnPointerType(ArrayList<Rust_Type> params, Rust_Type returns)
	{
		Rust_FnPointerType fn = new Rust_FnPointerType();
		fn.leftParen = new PunctuationLeftParen();
		fn.params = new SeparatedList<Rust_Type, PunctuationComma>();
		fn.params.setPresent(!params.isEmpty());
		for (int i = 0; i < params.size(); i++)
		{
			Rust_Type param = params.get(i);
			if (param.getWhich() instanceof Rust_TypePrimitive
					&& ((Rust_TypePrimitive) param.getWhich()).PRIMITIVE.getValue().equals("String"))
			{
				param = Rust_Type.newPrimitiveType("&str");
			}
			if (i > 0) fn.params.addSecondaryElement(new PunctuationComma());
			fn.params.addPrimaryElement(param);
		}
		fn.rightParen = new PunctuationRightParen();
		fn.returns = new Rust_FnPointerReturns();
		fn.returns.setPresent(returns != null);
		if (returns != null) fn.returns.type = returns;

		Rust_Type type = new Rust_Type();
		type.setWhich(fn);
		return type;
	}
}
