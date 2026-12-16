// Copyright Eagle Legacy Modernization, 2010-date
// Original author: Steven A. O'Hara, Jul 10, 2011

package com.eagle.programmar.Javascript.Terminals;

import com.eagle.tokens.terminals.TerminalLiteralToken;
import com.eagle.programmar.Javascript.TypeScript.TypeScript_Generator;
import com.eagle.tokens.AbstractToken;
import com.eagle.programmar.Javascript.Javascript_Expression;

public class Javascript_Literal extends TerminalLiteralToken
{
	public Javascript_Literal()
	{
		// Backtick strings are template literals (Javascript_TemplateLiteral, through
		// Javascript_TemplateExpr) since Oct 2026; matching them here as plain strings
		// ended a template at its first nested backtick.
		super("\"'", true, '\\', false, true);
	}
	
//	@Override
//	public boolean parse(EagleFileReader lines)
//	{
//		if (findStart(lines) == FOUND.EOF) return false;
//		EagleLineReader rec = lines.get(_currentLine);
//		char ch = rec.charAt(_currentChar);
//		if (ch == '`')
//		{
//			// backticks can span multiple lines, and can inject values with $(x) inside
//			return genericLiteral(lines, "`", true, '\\', false, true);
//		}
//
//		return genericLiteral(lines, "\"'", true, '\\', false, false);
//	}

	// Added on the shane branch, Dec 2026: string literals, for the TypeScript_Generator
	public static Javascript_Literal generateLiteral(String value, AbstractToken source)
	{
		Javascript_Literal lit = new Javascript_Literal();
		String val = '"' + value
				.replaceAll("\\\\", "\\\\\\\\")
				.replaceAll("\\\\\\\\n", "\\\\n")
				.replaceAll("\"", "\\\\\"")
				+ '"';
		lit.setValue(val);
		lit.setTransformationSource(source);
		return lit;
	}

	public static Javascript_Expression generateLiteralExpression(String value, AbstractToken source)
	{
		return TypeScript_Generator.wrapExpression(generateLiteral(value, source));
	}

	// TypeScript has no characters: 'c' is a string of one
	public static Javascript_Literal generateCharLiteral(String value, AbstractToken source)
	{
		Javascript_Literal lit = new Javascript_Literal();
		lit.setValue(value);
		lit.setTransformationSource(source);
		return lit;
	}
}
