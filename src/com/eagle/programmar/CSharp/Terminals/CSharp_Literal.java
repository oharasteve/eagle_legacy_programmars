// Copyright Eagle Legacy Modernization, 2010-date
// Original author: Steven A. O'Hara, Dec 18, 2010

package com.eagle.programmar.CSharp.Terminals;

import com.eagle.generate.EagleGenerator;
import com.eagle.interpret.EagleInterpreter;
import com.eagle.parsers.EagleFileReader;
import com.eagle.parsers.EagleLineReader;
import com.eagle.programmar.CSharp.CSharp_Expression;
import com.eagle.programmar.CSharp.CSharp_Generator;
import com.eagle.tokens.AbstractToken;
import com.eagle.tokens.interfaces.AbstractExpression;
import com.eagle.tokens.interfaces.AbstractStatement;
import com.eagle.tokens.interfaces.AbstractType;
import com.eagle.tokens.interfaces.AbstractVariable;
import com.eagle.tokens.terminals.TerminalLiteralToken;
import com.eagle.transform.EagleTransformer;

public class CSharp_Literal extends TerminalLiteralToken
{
	public CSharp_Literal()
	{
		super("\"", true, '\\', false, false);
	}

	// Added on the shane branch, Dec 2026: what the prefix said, for the interpreter
	private @SKIP boolean _verbatim = false;
	private @SKIP boolean _interpolated = false;
	private @SKIP CSharp_LiteralExpression _pieces = null;
	
	@Override
	public boolean parse(EagleFileReader lines)
	{
		if (findStart(lines) == FOUND.EOF) return false;

		EagleLineReader rec = lines.get(_currentLine);
		if (rec.charAt(_currentChar) == '@')
		{
			lines.setCurrentChar(_currentChar + 1);
			super._hasEscape = false;	// Smash these temporarily
			super._allowDoubled = true; // @"..." is an odd beast
			super._allowMultiline = true;
			_verbatim = true;
			if (super.parse(lines)) return true;
			_verbatim = false;
			super._hasEscape = true;    // Restore these
			super._allowDoubled = false;
			super._allowMultiline = false;
			lines.setCurrentChar(_currentChar);
			return false;
		}

		// An "interpolated" string can have {{ and }} in it
		if (rec.charAt(_currentChar) == '$')
		{
			// Changed on the shane branch, Dec 2026: a {expr} may have quotes of its own, $"{(ok ? "yes" : "no")}"
			int quote = _currentChar + 1;
			int endChar = endOfInterpolated(rec.toString(), quote);
			if (endChar < 0) return false;
			_interpolated = true;
			_txt = rec.substring(quote, endChar + 1);
			foundIt(_currentLine, endChar);
			return true;
		}

		return super.parse(lines);
	}

	// Added on the shane branch, Dec 2026: where the closing quote of $"..." is, or -1.
	// Text has \ escapes and {{ }}; inside { } an expression can have strings of its own.
	private static int endOfInterpolated(String line, int quote)
	{
		if (quote >= line.length() || line.charAt(quote) != '"') return -1;
		int depth = 0;
		int sc = quote + 1;
		while (sc < line.length())
		{
			char ch = line.charAt(sc);
			if (depth == 0)
			{
				if (ch == '\\') sc++;
				else if (ch == '"') return sc;
				else if (ch == '{' && sc + 1 < line.length() && line.charAt(sc + 1) == '{') sc++;
				else if (ch == '{') depth = 1;
			}
			else if (ch == '"' || ch == '\'')
			{
				// A string or char inside the expression
				sc++;
				while (sc < line.length() && line.charAt(sc) != ch)
				{
					if (line.charAt(sc) == '\\') sc++;
					sc++;
				}
			}
			else if (ch == '{')
			{
				depth++;
			}
			else if (ch == '}')
			{
				depth--;
			}
			sc++;
		}
		return -1;
	}

	// Added on the shane branch, Dec 2026: the escapes (\n, \t, \\ ...) mean what they mean in C#,
	// and $"...{expr}..." has its expressions evaluated
	@Override
	public void interpret(EagleInterpreter interpreter)
	{
		String txt = toString();
		if (txt == null || txt.length() < 2 || txt.charAt(0) != '"' || txt.charAt(txt.length() - 1) != '"')
		{
			super.interpret(interpreter);
			return;
		}

		String body = txt.substring(1, txt.length() - 1);
		if (_verbatim)
		{
			interpreter.pushStr(body.replace("\"\"", "\""));
			return;
		}
		if (!_interpolated)
		{
			interpreter.pushStr(CSharp_LiteralExpression.unescape(body));
			return;
		}

		if (_pieces == null)
		{
			_pieces = new CSharp_LiteralExpression(body, this);
		}
		interpreter.pushStr(_pieces.evaluate(interpreter));
	}

	// Added on the shane branch, Dec 2026: $"a {x} b" is the concatenation of its pieces;
	// other literals transform as before
	@Override
	public AbstractExpression transformExpression(EagleTransformer transformer,
			EagleGenerator<AbstractStatement, AbstractExpression, AbstractVariable, AbstractType> generator)
	{
		if (!_interpolated)
		{
			return super.transformExpression(transformer, generator);
		}
		if (_pieces == null)
		{
			throw new RuntimeException("Need to implement: an interpolated string that never ran: " + this);
		}
		return _pieces.transform(transformer, generator, this);
	}

	public static CSharp_Literal generateLiteral(String value, AbstractToken source)
	{
		CSharp_Literal lit = new CSharp_Literal();
		String val = '"' + value
				.replaceAll("\\\\", "\\\\\\\\")
				.replaceAll("\\\\\\\\n", "\\\\n")
				.replaceAll("\"", "\\\\\"")
				+ '"';
		lit.setValue(val);
		lit.setTransformationSource(source);
		return lit;
	}

	public static CSharp_Expression generateLiteralExpression(String value, AbstractToken source)
	{
		CSharp_Literal lit = CSharp_Literal.generateLiteral(value, source);
		return CSharp_Generator.wrapExpression(lit);
	}
}
