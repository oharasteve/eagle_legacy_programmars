// Copyright Eagle Legacy Modernization LLC, 2010-date
// Added on the shane branch, Dec 2026: a for loop that takes each item of a collection (a tuple)
// apart into several names, as other languages' for-each loops need; one name is a Rust_ForStatement.

package com.eagle.programmar.Rust.Statements;

import java.util.ArrayList;

import com.eagle.programmar.Rust.Rust_Expression;
import com.eagle.programmar.Rust.Rust_Generator;
import com.eagle.programmar.Rust.Rust_Statement;
import com.eagle.programmar.Rust.Rust_Variable;
import com.eagle.programmar.Rust.Symbols.Rust_Variable_Definition;
import com.eagle.programmar.Rust.Terminals.Rust_Keyword;
import com.eagle.tokens.AbstractToken;
import com.eagle.tokens.SeparatedList;
import com.eagle.tokens.TokenSequence;
import com.eagle.tokens.interfaces.AbstractStatement;
import com.eagle.tokens.punctuation.PunctuationComma;
import com.eagle.tokens.punctuation.PunctuationLeftParen;
import com.eagle.tokens.punctuation.PunctuationRightParen;

public class Rust_ForEachStatement extends TokenSequence implements AbstractStatement
{
	public @S(10) @NEWLINE Rust_Keyword FOR = new Rust_Keyword("for");
	public @S(20) Rust_TuplePattern pattern;
	public @S(30) Rust_Keyword IN = new Rust_Keyword("in");
	public @S(40) Rust_Expression values;
	public @S(50) Rust_Statement statement;

	/** (a, b, c) */
	public static class Rust_TuplePattern extends TokenSequence
	{
		public @S(10) PunctuationLeftParen leftParen;
		public @S(20) @NOSPACE SeparatedList<Rust_Variable_Definition, PunctuationComma> names;
		public @S(30) @NOSPACE PunctuationRightParen rightParen;
	}

	public static Rust_Statement generateForEach(ArrayList<String> names, Rust_Expression values,
			ArrayList<Rust_Statement> actions, AbstractToken source)
	{
		if (names.size() == 1)
		{
			Rust_ForStatement one = new Rust_ForStatement();
			one.variable = Rust_Variable.generateVariable(names.get(0));
			one.values = values;
			one.statement = Rust_Block_Statement.generateBlock(actions, source);
			one.setTransformationSource(source);
			return Rust_Generator.wrapStatement(one);
		}
		Rust_ForEachStatement forStmt = new Rust_ForEachStatement();
		Rust_TuplePattern tuple = new Rust_TuplePattern();
		tuple.leftParen = new PunctuationLeftParen();
		tuple.names = new SeparatedList<Rust_Variable_Definition, PunctuationComma>();
		for (int i = 0; i < names.size(); i++)
		{
			if (i > 0) tuple.names.addSecondaryElement(new PunctuationComma());
			tuple.names.addPrimaryElement(definition(names.get(i)));
		}
		tuple.rightParen = new PunctuationRightParen();
		forStmt.pattern = tuple;
		forStmt.values = values;
		forStmt.statement = Rust_Block_Statement.generateBlock(actions, source);
		forStmt.setTransformationSource(source);
		return Rust_Generator.wrapStatement(forStmt);
	}

	private static Rust_Variable_Definition definition(String name)
	{
		Rust_Variable_Definition def = new Rust_Variable_Definition();
		def.setValue(Rust_Variable.rustName(name));
		return def;
	}
}
