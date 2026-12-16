// Copyright Eagle Legacy Modernization LLC, 2010-date
// Added on the shane branch, Dec 2026: for &(a, b) in list.iter() { ... }, for the generator.
// The & pattern copies each element out (strings slices, numbers and fn pointers are Copy).

package com.eagle.programmar.Rust.Statements;

import java.util.ArrayList;

import com.eagle.programmar.Rust.Rust_Expression;
import com.eagle.programmar.Rust.Rust_Generator;
import com.eagle.programmar.Rust.Rust_Statement;
import com.eagle.programmar.Rust.Rust_Variable;
import com.eagle.programmar.Rust.Terminals.Rust_Keyword;
import com.eagle.programmar.Rust.Terminals.Rust_Punctuation;
import com.eagle.tokens.AbstractToken;
import com.eagle.tokens.SeparatedList;
import com.eagle.tokens.TokenSequence;
import com.eagle.tokens.punctuation.PunctuationComma;
import com.eagle.tokens.punctuation.PunctuationLeftParen;
import com.eagle.tokens.punctuation.PunctuationPeriod;
import com.eagle.tokens.punctuation.PunctuationRightParen;

public class Rust_ForEachStatement extends TokenSequence
{
	public @S(10) @NEWLINE Rust_Keyword FOR = new Rust_Keyword("for");
	public @S(20) Rust_Punctuation ampersand = new Rust_Punctuation("&");
	public @S(30) @OPT @NOSPACE PunctuationLeftParen leftParen;
	public @S(40) @NOSPACE SeparatedList<Rust_Variable, PunctuationComma> names;
	public @S(50) @OPT @NOSPACE PunctuationRightParen rightParen;
	public @S(60) Rust_Keyword IN = new Rust_Keyword("in");
	public @S(70) Rust_Expression collection;
	public @S(80) @NOSPACE PunctuationPeriod dot;
	public @S(90) @NOSPACE Rust_Keyword ITER = new Rust_Keyword("iter");
	public @S(100) @NOSPACE PunctuationLeftParen iterLeftParen;
	public @S(110) @NOSPACE PunctuationRightParen iterRightParen;
	public @S(120) Rust_Statement statement;

	public static Rust_Statement generateForEach(ArrayList<String> names, Rust_Expression collection,
			ArrayList<Rust_Statement> actions, AbstractToken source)
	{
		Rust_ForEachStatement forStmt = new Rust_ForEachStatement();
		forStmt.names = new SeparatedList<Rust_Variable, PunctuationComma>();
		forStmt.names.setPresent(true);
		for (int i = 0; i < names.size(); i++)
		{
			if (i > 0) forStmt.names.addSecondaryElement(new PunctuationComma());
			forStmt.names.addPrimaryElement(Rust_Variable.generateVariable(names.get(i)));
		}
		if (names.size() > 1)
		{
			forStmt.leftParen = new PunctuationLeftParen();
			forStmt.leftParen.setPresent(true);
			forStmt.rightParen = new PunctuationRightParen();
			forStmt.rightParen.setPresent(true);
		}
		forStmt.collection = collection;
		forStmt.dot = new PunctuationPeriod();
		forStmt.iterLeftParen = new PunctuationLeftParen();
		forStmt.iterRightParen = new PunctuationRightParen();
		forStmt.statement = Rust_Block_Statement.generateBlock(actions, source);
		forStmt.setTransformationSource(source);
		return Rust_Generator.wrapStatement(forStmt);
	}
}
