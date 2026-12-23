// Copyright Eagle Legacy Modernization, 2010-date
// Original author: Steven A. O'Hara, Dec 18, 2010

package com.eagle.programmar.Java.Terminals;

import com.eagle.interpret.EagleInterpreter;
import com.eagle.programmar.Java.Java_Expression;
import com.eagle.programmar.Java.Java_Generator;
import com.eagle.tokens.AbstractToken;
import com.eagle.tokens.terminals.TerminalLiteralToken;

public class Java_Literal extends TerminalLiteralToken
{
	public Java_Literal()
	{
		super("\"", true, '\\', false, false);
	}

	// Shane branch, Dec 2026: the running value of "a\tb" has a tab in it, as in Java
	@Override
	public void interpret(EagleInterpreter interpreter)
	{
		String text = getValue();
		interpreter.pushStr(text.substring(1, text.length() - 1).translateEscapes());
	}

	public static Java_Literal generateLiteral(String value, AbstractToken source)
	{
		Java_Literal lit = new Java_Literal();
		String val = '"' + value
				.replaceAll("\\\\", "\\\\\\\\")
				.replaceAll("\\\\\\\\n", "\\\\n")
				.replaceAll("\"", "\\\\\"")
				+ '"';
		lit.setValue(val);
		lit.setTransformationSource(source);
		return lit;
	}

	public static Java_Expression generateLiteralExpression(String value, AbstractToken source)
	{
		return Java_Generator.wrapExpression(generateLiteral(value, source));
	}
}
