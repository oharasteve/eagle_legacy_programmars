// Copyright Eagle Legacy Modernization LLC, 2010-date
// Added on the shane branch, Dec 2026: the type of a tuple, (&'static [&'static str], i32), for the generator

package com.eagle.programmar.Rust;

import java.util.ArrayList;

import com.eagle.tokens.SeparatedList;
import com.eagle.tokens.TokenSequence;
import com.eagle.tokens.punctuation.PunctuationComma;
import com.eagle.tokens.punctuation.PunctuationLeftParen;
import com.eagle.tokens.punctuation.PunctuationRightParen;

public class Rust_TupleType extends TokenSequence
{
	public @S(10) PunctuationLeftParen leftParen;
	public @S(20) @NOSPACE SeparatedList<Rust_Type, PunctuationComma> elements;
	public @S(30) @NOSPACE PunctuationRightParen rightParen;

	public static Rust_Type generateTupleType(ArrayList<Rust_Type> types)
	{
		Rust_TupleType tuple = new Rust_TupleType();
		tuple.leftParen = new PunctuationLeftParen();
		tuple.elements = new SeparatedList<Rust_Type, PunctuationComma>();
		tuple.elements.setPresent(true);
		for (int i = 0; i < types.size(); i++)
		{
			if (i > 0) tuple.elements.addSecondaryElement(new PunctuationComma());
			tuple.elements.addPrimaryElement(types.get(i));
		}
		tuple.rightParen = new PunctuationRightParen();

		Rust_Type type = new Rust_Type();
		type.setWhich(tuple);
		return type;
	}
}
