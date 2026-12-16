// Copyright Eagle Legacy Modernization LLC, 2010-date
// Added on the shane branch, Dec 2026: f-strings, like f"Converted {num} to {rom}", split into text and expressions.

package com.eagle.programmar.Python.Terminals;

import java.util.ArrayList;

import com.eagle.core.AbstractLanguage;
import com.eagle.generate.EagleGenerator;
import com.eagle.interpret.EagleInterpreter;
import com.eagle.parsers.ParserManager;
import com.eagle.programmar.Python.Python_Expression;
import com.eagle.tokens.AbstractToken;
import com.eagle.tokens.interfaces.AbstractExpression;
import com.eagle.tokens.interfaces.AbstractStatement;
import com.eagle.tokens.interfaces.AbstractType;
import com.eagle.tokens.interfaces.AbstractVariable;
import com.eagle.tokens.terminals.TerminalLiteralExpression;
import com.eagle.transform.EagleTransformer;

public class Python_LiteralExpression extends TerminalLiteralExpression
{
	// The text and {expression} parts of an f-string body, {{ and }} being plain braces.
	// Each expression is parsed once; a !conversion or :format is not handled yet.
	public static ArrayList<LiteralPiece> parseFormatted(Python_Literal literal, ParserManager parser)
	{
		AbstractToken root = literal;
		while (root.getParent() != null) root = root.getParent();
		AbstractLanguage lang = (root instanceof AbstractLanguage) ? (AbstractLanguage) root : null;

		String body = literal.quotedBody();
		boolean raw = literal.isRaw();
		ArrayList<LiteralPiece> pieces = new ArrayList<LiteralPiece>();
		StringBuilder text = new StringBuilder();
		int nc = body.length();
		int sc = 0;
		while (sc < nc)
		{
			char ch = body.charAt(sc);
			if ((ch == '{' || ch == '}') && sc + 1 < nc && body.charAt(sc + 1) == ch)
			{
				text.append(ch);
				sc += 2;
				continue;
			}
			if (ch == '}')
			{
				throw new RuntimeException("Single '}' is not allowed in f-string: " + literal.getValue());
			}
			if (ch != '{')
			{
				text.append(ch);
				sc++;
				continue;
			}

			// Find the matching }, skipping nested brackets and quoted strings
			int depth = 0;
			int ec = sc + 1;
			char quote = 0;
			for (; ec < nc; ec++)
			{
				char ch2 = body.charAt(ec);
				if (quote != 0)
				{
					if (ch2 == quote) quote = 0;
				}
				else if (ch2 == '\'' || ch2 == '"')
				{
					quote = ch2;
				}
				else if (ch2 == '(' || ch2 == '[' || ch2 == '{')
				{
					depth++;
				}
				else if (ch2 == ')' || ch2 == ']' || (ch2 == '}' && depth > 0))
				{
					depth--;
				}
				else if (ch2 == '}')
				{
					break;
				}
				else if (depth == 0 && (ch2 == ':' || (ch2 == '!' && ec + 1 < nc && body.charAt(ec + 1) != '=')))
				{
					throw new RuntimeException("f-string conversions and formats are not handled yet: " + literal.getValue());
				}
			}
			if (ec >= nc)
			{
				throw new RuntimeException("Missing } in f-string: " + literal.getValue());
			}

			if (text.length() > 0)
			{
				pieces.add(LiteralPiece.addText(raw ? text.toString() : Python_Literal.decodeEscapes(text.toString())));
				text.setLength(0);
			}
			String source = body.substring(sc + 1, ec).trim();
			Python_Expression expr = new Python_Expression();
			if (!parser.parseLine(source, lang, expr))
			{
				throw new RuntimeException("Unable to parse f-string expression " + source);
			}
			pieces.add(LiteralPiece.addExpr(expr));
			sc = ec + 1;
		}
		if (text.length() > 0 || pieces.isEmpty())
		{
			pieces.add(LiteralPiece.addText(raw ? text.toString() : Python_Literal.decodeEscapes(text.toString())));
		}
		return pieces;
	}

	public static String interpret(EagleInterpreter interpreter, ArrayList<LiteralPiece> pieces)
	{
		return evaluateLiteral(interpreter, null, Python_Expression.class, pieces);
	}

	public static AbstractExpression transform(EagleTransformer transformer,
		EagleGenerator<AbstractStatement, AbstractExpression, AbstractVariable, AbstractType> generator,
		ArrayList<LiteralPiece> pieces, AbstractToken source)
	{
		return compileLiteral(transformer, generator, null, Python_Expression.class, pieces, source);
	}
}
