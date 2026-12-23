// Copyright Eagle Legacy Modernization, 2010-date
// Statements, then a value, where an expression stands (Dec 2026); written by the Rust_Generator

package com.eagle.programmar.Rust.Expressions;

import java.util.ArrayList;

import com.eagle.programmar.Rust.Rust_Expression;
import com.eagle.programmar.Rust.Rust_Statement;
import com.eagle.programmar.Rust.Terminals.Rust_GeneratedText;
import com.eagle.tokens.PrimaryOperator;
import com.eagle.tokens.TokenList;

/** ({ statements; value }): in parentheses, since a block at the start of a statement is a statement */
public class Rust_BlockExpression extends PrimaryOperator
{
	public @S(5) Rust_GeneratedText never = new Rust_GeneratedText(); // Matches nothing, so this is never parsed
	public @S(10) @INDENT Rust_GeneratedText open = new Rust_GeneratedText("({");
	public @S(20) TokenList<Rust_Statement> statements;
	public @S(30) @NEWLINE Rust_Expression value;
	public @S(40) @OUTDENT Rust_GeneratedText close = new Rust_GeneratedText("})");

	public Rust_BlockExpression()
	{
	}

	public Rust_BlockExpression(ArrayList<Rust_Statement> stmts, Rust_Expression last)
	{
		statements = new TokenList<Rust_Statement>();
		statements.setPresent(true);
		for (Rust_Statement stmt : stmts) if (stmt != null) statements.addToken(stmt);
		value = last;
	}
}
