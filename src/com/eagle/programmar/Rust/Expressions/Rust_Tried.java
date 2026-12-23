// Copyright Eagle Legacy Modernization, 2010-date
// value?: the value, or the exception passed on to the caller (Dec 2026); written by the Rust_Generator

package com.eagle.programmar.Rust.Expressions;

import com.eagle.programmar.Rust.Rust_Expression;
import com.eagle.programmar.Rust.Terminals.Rust_GeneratedText;
import com.eagle.tokens.PrimaryOperator;

public class Rust_Tried extends PrimaryOperator
{
	public @S(5) Rust_GeneratedText never = new Rust_GeneratedText(); // Matches nothing, so this is never parsed
	public @S(10) Rust_Expression value;
	public @S(20) @NOSPACE Rust_GeneratedText question = new Rust_GeneratedText("?");

	public Rust_Tried()
	{
	}

	public Rust_Tried(Rust_Expression expr)
	{
		value = expr;
	}
}
