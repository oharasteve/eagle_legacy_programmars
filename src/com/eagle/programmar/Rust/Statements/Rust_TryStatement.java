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
	private @SKIP String _returnType;
	private @SKIP String _onReturn;
	private @SKIP boolean _flow = false; // A break or continue leaves the body
	private @SKIP boolean _inTry = false; // This statement is itself in the body of a try, with no loop between

	/** returnType: of the function this is in, () if none. onReturn: what passes a returned value on. */
	public static Rust_Statement generateTry(Rust_Statement body, String returnType, String onReturn,
			String caught, Rust_Statement handler, AbstractToken source)
	{
		Rust_TryStatement stmt = new Rust_TryStatement();
		stmt._returnType = returnType;
		stmt.setOpen();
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

	private void setOpen()
	{
		open = new Rust_GeneratedText("let attempt = (|| -> Result<Option<" + (_flow ? "Flow<" + _returnType + ">" : _returnType) + ">, Thrown>");
	}

	public void setOnReturn(String onReturn)
	{
		_onReturn = onReturn;
		String then = _flow ? "Ok(Some(Flow::Return(value))) => " + onReturn
				+ ",\nOk(Some(Flow::Break)) => " + (_inTry ? "return Ok(Some(Flow::Break))" : "break")
				+ ",\nOk(Some(Flow::Continue)) => " + (_inTry ? "return Ok(Some(Flow::Continue))" : "continue")
				: "Ok(Some(value)) => " + onReturn;
		ends = new Rust_GeneratedText("match attempt {\n" + then + ",\nOk(None) => { }\nErr(" + _caught + ") =>");
	}

	/** The body has a break or continue for a loop this try is in */
	public void setFlow()
	{
		_flow = true;
		setOpen();
		setOnReturn(_onReturn);
	}

	public boolean hasFlow()
	{
		return _flow;
	}

	/** This try has no loop between it and the one it is in */
	public void setInTry()
	{
		_inTry = true;
		setOnReturn(_onReturn);
	}
}
