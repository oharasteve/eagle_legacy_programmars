// Copyright Eagle Legacy Modernization LLC, 2010-date
// Added on the shane branch, Dec 2026: an interpolated string, $"text {expr,alignment:format} text",
// split into its pieces once and evaluated each time it is run; and C#'s escapes in a string.

package com.eagle.programmar.CSharp.Terminals;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.ArrayList;
import java.util.Locale;

import com.eagle.generate.EagleGenerator;
import com.eagle.interpret.EagleInterpreter;
import com.eagle.math.EagleValue;
import com.eagle.parsers.EagleFileReader;
import com.eagle.programmar.CSharp.CSharp_Expression;
import com.eagle.programmar.CSharp.Values.CSharp_ValueText;
import com.eagle.tokens.AbstractToken;
import com.eagle.tokens.interfaces.AbstractExpression;
import com.eagle.tokens.interfaces.AbstractStatement;
import com.eagle.tokens.interfaces.AbstractType;
import com.eagle.tokens.interfaces.AbstractVariable;
import com.eagle.transform.EagleTransformer;

public class CSharp_LiteralExpression
{
	private static class Piece
	{
		String text;		// Plain text, or else
		String exprText;	// the expression,
		int exprStart;		// where it starts in the body,
		CSharp_Expression expr;
		int alignment;		// its alignment (negative is left aligned)
		String format;		// and its format, or null
	}

	private ArrayList<Piece> _pieces = new ArrayList<Piece>();
	private AbstractToken _literal;	// The $"..." it came from, for where its expressions are

	// body is the text between the quotes, escapes still in it
	public CSharp_LiteralExpression(String body, AbstractToken literal)
	{
		_literal = literal;
		StringBuffer text = new StringBuffer();
		int sc = 0;
		int nc = body.length();
		while (sc < nc)
		{
			char ch = body.charAt(sc);
			if (ch == '\\' && sc + 1 < nc)
			{
				text.append(ch);
				text.append(body.charAt(sc + 1));
				sc += 2;
			}
			else if ((ch == '{' || ch == '}') && sc + 1 < nc && body.charAt(sc + 1) == ch)
			{
				text.append(ch); // {{ and }}
				sc += 2;
			}
			else if (ch == '{')
			{
				addText(text);
				sc = addExpression(body, sc + 1);
			}
			else if (ch == '}')
			{
				throw new RuntimeException("Unmatched } in interpolated string: " + body);
			}
			else
			{
				text.append(ch);
				sc++;
			}
		}
		addText(text);
	}

	private void addText(StringBuffer text)
	{
		if (text.length() == 0) return;
		Piece piece = new Piece();
		piece.text = unescape(text.toString());
		_pieces.add(piece);
		text.setLength(0);
	}

	// From just after the {, find the expression, the alignment and the format; return where to go on
	private int addExpression(String body, int start)
	{
		int nc = body.length();
		int depth = 0;
		int comma = -1;
		int colon = -1;
		int sc = start;
		while (sc < nc)
		{
			char ch = body.charAt(sc);
			if (colon >= 0)
			{
				if (ch == '}') break; // The format is plain text up to the }
			}
			else if (ch == '"' || ch == '\'')
			{
				sc = skipQuoted(body, sc);
				continue;
			}
			else if (ch == '(' || ch == '[' || ch == '{')
			{
				depth++;
			}
			else if (ch == ')' || ch == ']' || (ch == '}' && depth > 0))
			{
				depth--;
			}
			else if (ch == '}')
			{
				break;
			}
			else if (depth == 0 && ch == ',' && comma < 0)
			{
				comma = sc;
			}
			else if (depth == 0 && ch == ':')
			{
				colon = sc;
			}
			sc++;
		}
		if (sc >= nc)
		{
			throw new RuntimeException("Missing } in interpolated string: " + body);
		}

		int exprEnd = comma >= 0 ? comma : (colon >= 0 ? colon : sc);
		Piece piece = new Piece();
		piece.exprText = body.substring(start, exprEnd).trim();
		piece.exprStart = start + body.substring(start, exprEnd).indexOf(piece.exprText);
		if (comma >= 0)
		{
			String align = body.substring(comma + 1, colon >= 0 ? colon : sc).trim();
			piece.alignment = Integer.parseInt(align);
		}
		if (colon >= 0)
		{
			piece.format = body.substring(colon + 1, sc);
		}
		_pieces.add(piece);
		return sc + 1;
	}

	// A "..." or '...' inside an expression; return the index after its closing quote
	private static int skipQuoted(String body, int sc)
	{
		char quote = body.charAt(sc);
		int ec = sc + 1;
		while (ec < body.length())
		{
			char ch = body.charAt(ec);
			if (ch == '\\') ec++;
			else if (ch == quote) return ec + 1;
			ec++;
		}
		return ec;
	}

	public String evaluate(EagleInterpreter interpreter)
	{
		StringBuffer sb = new StringBuffer();
		for (Piece piece : _pieces)
		{
			if (piece.text != null)
			{
				sb.append(piece.text);
				continue;
			}

			if (piece.expr == null)
			{
				piece.expr = parseExpression(interpreter, piece);
			}
			EagleValue value = interpreter.getEagleValue(piece.expr);
			sb.append(align(format(value, piece.format), piece.alignment));
		}
		return sb.toString();
	}

	// The pieces as one concatenation; alignment and formats are not done yet
	public AbstractExpression transform(EagleTransformer transformer,
			EagleGenerator<AbstractStatement, AbstractExpression, AbstractVariable, AbstractType> generator,
			AbstractToken source)
	{
		ArrayList<AbstractExpression> exprs = new ArrayList<AbstractExpression>();
		for (Piece piece : _pieces)
		{
			if (piece.text != null)
			{
				exprs.add(generator.newLiteralExpression(piece.text, source));
				continue;
			}
			if (piece.alignment != 0 || piece.format != null)
			{
				throw new RuntimeException("Need to implement: alignment or format in {" + piece.exprText + "}");
			}
			if (piece.expr == null)
			{
				throw new RuntimeException("Need to implement: {" + piece.exprText + "}, which never ran");
			}
			exprs.add(transformer.transformExpression(generator, piece.expr));
		}
		if (exprs.isEmpty())
		{
			return generator.newLiteralExpression("", source);
		}
		return generator.newConcatExpression(exprs, source);
	}

	// The expression is parsed where it is in the file, so its tokens have their own file, line and
	// column, as the metrics need (a call from an expression is recorded by where it is)
	private CSharp_Expression parseExpression(EagleInterpreter interpreter, Piece piece)
	{
		EagleFileReader lines = new EagleFileReader();
		lines.setFileName(_literal.getFileName());
		for (int i = 0; i < _literal.getStartLine(); i++)
		{
			lines.add("");
		}
		// $" is two characters before the body
		int column = _literal.getStartChar() + 2 + piece.exprStart;
		StringBuffer line = new StringBuffer();
		for (int i = 0; i < column; i++)
		{
			line.append(' ');
		}
		line.append(piece.exprText);
		lines.add(line.toString());

		CSharp_Expression expr = new CSharp_Expression();
		expr.setSyntax(interpreter._lang.getSyntax());
		if (!interpreter._parser.parseLines(lines, interpreter._lang, expr))
		{
			throw new RuntimeException("Unable to parse expression " + piece.exprText);
		}
		return expr;
	}

	private static String align(String str, int alignment)
	{
		int width = Math.abs(alignment);
		if (str.length() >= width) return str;
		StringBuffer pad = new StringBuffer();
		for (int i = str.length(); i < width; i++)
		{
			pad.append(' ');
		}
		return alignment < 0 ? str + pad : pad + str;
	}

	// The standard numeric formats D, F, N and X, with an optional precision
	public static String format(EagleValue value, String format)
	{
		if (format == null || format.isEmpty())
		{
			return CSharp_ValueText.toText(value);
		}

		char code = format.charAt(0);
		String digits = format.substring(1);
		if (!digits.matches("[0-9]*") || (!value.isInteger() && !value.isDouble()))
		{
			throw new RuntimeException("Unsupported format {:" + format + "} for " + value);
		}
		int precision = digits.isEmpty() ? -1 : Integer.parseInt(digits);

		switch (code)
		{
		case 'D':
		case 'd':
			if (!value.isInteger()) break;
			long n = value.forceIntegerValue();
			String abs = Long.toString(Math.abs(n));
			while (abs.length() < precision) abs = "0" + abs;
			return (n < 0 ? "-" : "") + abs;
		case 'X':
		case 'x':
			if (!value.isInteger()) break;
			String hex = Integer.toHexString(value.forceIntegerValue());
			if (code == 'X') hex = hex.toUpperCase();
			while (hex.length() < precision) hex = "0" + hex;
			return hex;
		case 'F':
		case 'f':
		case 'N':
		case 'n':
			int places = precision < 0 ? 2 : precision;
			BigDecimal big = value.isInteger() ? BigDecimal.valueOf(value.forceIntegerValue())
					: new BigDecimal(value.forceDoubleValue());
			big = big.setScale(places, RoundingMode.HALF_EVEN); // An exact half goes to even, as .NET formats 0.125 as 0.12
			if (code == 'F' || code == 'f')
			{
				return big.toPlainString();
			}
			StringBuffer pattern = new StringBuffer("#,##0");
			if (places > 0)
			{
				pattern.append('.');
				for (int i = 0; i < places; i++) pattern.append('0');
			}
			return new DecimalFormat(pattern.toString(), DecimalFormatSymbols.getInstance(Locale.US)).format(big);
		}
		throw new RuntimeException("Unsupported format {:" + format + "} for " + value);
	}

	// C#'s escapes in a regular "..." string
	public static String unescape(String str)
	{
		if (str.indexOf('\\') < 0) return str;

		StringBuffer sb = new StringBuffer();
		int nc = str.length();
		for (int sc = 0; sc < nc; sc++)
		{
			char ch = str.charAt(sc);
			if (ch != '\\' || sc + 1 >= nc)
			{
				sb.append(ch);
				continue;
			}

			char next = str.charAt(++sc);
			switch (next)
			{
			case 'n':
				sb.append('\n');
				break;
			case 't':
				sb.append('\t');
				break;
			case 'r':
				sb.append('\r');
				break;
			case '0':
				sb.append('\0');
				break;
			case 'a':
				sb.append('\u0007');
				break;
			case 'b':
				sb.append('\b');
				break;
			case 'f':
				sb.append('\f');
				break;
			case 'v':
				sb.append('\u000B');
				break;
			case 'e':
				sb.append('\u001B');
				break;
			case 'u':
				if (sc + 4 < nc)
				{
					sb.append((char) Integer.parseInt(str.substring(sc + 1, sc + 5), 16));
					sc += 4;
					break;
				}
				sb.append(next);
				break;
			default:
				sb.append(next); // \\ \" \' and anything else
				break;
			}
		}
		return sb.toString();
	}
}
