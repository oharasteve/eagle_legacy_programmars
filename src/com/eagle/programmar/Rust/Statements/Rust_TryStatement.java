// Copyright Eagle Legacy Modernization, 2010-date
// A try and its catches, as the Rust_Generator writes them (Dec 2026)

package com.eagle.programmar.Rust.Statements;

import com.eagle.programmar.Rust.Rust_Generator;
import com.eagle.programmar.Rust.Rust_Statement;
import com.eagle.programmar.Rust.Terminals.Rust_GeneratedText;
import com.eagle.tokens.AbstractToken;
import com.eagle.tokens.TokenSequence;
import com.eagle.tokens.interfaces.AbstractStatement;

/**
 * The body runs in a closure, where ? and return end the body and not the function; what it
 * ended with is then looked at: a return is passed on, an exception goes to the handler.
 */
public class Rust_TryStatement extends TokenSequence implements AbstractStatement
{
	public @S(10) @NEWLINE Rust_GeneratedText open;
	public @S(20) Rust_Statement body;
	public @S(30) @NOSPACE Rust_GeneratedText close;
	public @S(35) @OPT @NEWLINE Rust_Statement between; // finally
	public @S(40) @NEWLINE Rust_GeneratedText ends;
	public @S(50) Rust_Statement handler;
	public @S(60) @NEWLINE Rust_GeneratedText last;

	private @SKIP String _caught;

	/** returnType: of the function this is in, () if none. onReturn: what passes a returned value on. */
	public static Rust_Statement generateTry(Rust_Statement body, String returnType, String onReturn,
			String caught, Rust_Statement handler, AbstractToken source)
	{
		Rust_TryStatement stmt = new Rust_TryStatement();
		stmt.open = new Rust_GeneratedText("let attempt = (|| -> Result<Option<" + returnType + ">, Thrown>");
		stmt.body = body;
		stmt.close = new Rust_GeneratedText(")();");
		stmt._caught = caught;
		stmt.setOnReturn(onReturn);
		stmt.handler = handler;
		stmt.last = new Rust_GeneratedText("}");
		stmt.setTransformationSource(source);
		return Rust_Generator.wrapStatement(stmt);
	}

	public void setBetween(Rust_Statement last)
	{
		between = last;
		between.setPresent(true);
	}

	public void setOnReturn(String onReturn)
	{
		ends = new Rust_GeneratedText("match attempt {\nOk(Some(value)) => " + onReturn + ",\nOk(None) => { }\nErr(" + _caught + ") =>");
	}
}
