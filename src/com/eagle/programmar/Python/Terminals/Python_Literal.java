// Copyright Eagle Legacy Modernization LLC, 2010-date
// Original author: Steven A. O'Hara, Nov 17, 2013

package com.eagle.programmar.Python.Terminals;

import java.util.ArrayList;

import com.eagle.io.EaglePrinter;
import com.eagle.parsers.EagleFileReader;
import com.eagle.parsers.EagleLineReader;
import com.eagle.programmar.Python.Python_Expression;
import com.eagle.programmar.Python.Python_Generator;
import com.eagle.programmar.Python.Expressions.Python_Literals;
import com.eagle.tokens.AbstractToken;
import com.eagle.tokens.TokenList;
import com.eagle.tokens.terminals.TerminalLiteralToken;

public class Python_Literal extends TerminalLiteralToken
{
	private static final String PREFIXES = "bfru";

	public Python_Literal()
	{
		super("\"'", true, '\\', false, false);
	}
	
	@Override
	public boolean parse(EagleFileReader lines)
	{
		if (findStart(lines) == FOUND.EOF) return false;

		EagleLineReader rec = lines.get(_currentLine);
		int nc = rec.length();

		// Pick up the prefix(es), if they are present
		char pre1 = ' ';
		char pre2 = ' ';
		if (_currentChar < nc) pre1 = rec.charAt(_currentChar);
		if (_currentChar + 1 < nc) pre2 = rec.charAt(_currentChar + 1);

		int prefixLen = 0;
		if (PREFIXES.indexOf(pre1) >= 0)
		{
			prefixLen++;
			if (PREFIXES.indexOf(pre2) >= 0)
			{
				prefixLen++;
			}
		}
		_currentChar += prefixLen;

		// Pick up the next three characters, if they are present
		char ch1 = ' ';
		char ch2 = ' ';
		char ch3 = ' ';
		if (_currentChar < nc) ch1 = rec.charAt(_currentChar);
		if (_currentChar + 1 < nc) ch2 = rec.charAt(_currentChar + 1);
		if (_currentChar + 2 < nc) ch3 = rec.charAt(_currentChar + 2);

		boolean ok;
		if (ch1 == '\'' || ch1 == '"')
		{
			lines.setCurrentChar(_currentChar);
			lines.setCurrentLine(_currentLine);
			if (ch2 == ch1 && ch3 == ch1)
			{
				String triple = (ch1 == '"' ? "\"\"\"" : "'''"); // Either ''' or """
				ok = parseLiteral3(lines, rec, triple, triple);
			}
			else
			{
				ok = super.parse(lines);
			}
		}
		else
		{
			ok = false;
		}

		if (ok)
		{
			if (prefixLen == 1)
			{
				_txt = pre1 + _txt;
			}
			else if (prefixLen == 2)
			{
				_txt = pre1 + pre2 + _txt;
			}
		}
		_currentChar -= prefixLen;
		return ok;
	}

	@Override
	public String description()
	{
		return "python literal";
	}

	// Added on the shane branch, Dec 2026: the value of a literal, without its prefix (f, r, b, u),
	// its quotes (single or triple), and with its escapes decoded unless it is a raw string.
	@Override
	public String removeQuotes()
	{
		String body = quotedBody();
		if (body == null)
		{
			return super.removeQuotes();
		}
		if (isRaw())
		{
			return body;
		}
		return decodeEscapes(body);
	}

	// The quotes gone and an escaped quote unescaped, other escapes kept as written
	public String removeQuotesOnly()
	{
		return super.removeQuotes();
	}

	// What is between the quotes, escapes not yet decoded; null if not quoted
	public String quotedBody()
	{
		String txt = getValue();
		String body = txt.substring(prefixLength());
		int nc = body.length();
		if (nc >= 6 && (body.startsWith("\"\"\"") || body.startsWith("'''")) && body.endsWith(body.substring(0, 3)))
		{
			return body.substring(3, nc - 3);
		}
		if (nc >= 2 && (body.charAt(0) == '"' || body.charAt(0) == '\'') && body.charAt(nc - 1) == body.charAt(0))
		{
			return body.substring(1, nc - 1);
		}
		return null;
	}

	private int prefixLength()
	{
		String txt = getValue();
		int pre = 0;
		while (pre < txt.length() && PREFIXES.indexOf(txt.charAt(pre)) >= 0) pre++;
		return pre;
	}

	public boolean isFormatted()
	{
		return getValue().substring(0, prefixLength()).indexOf('f') >= 0;
	}

	public boolean isRaw()
	{
		return getValue().substring(0, prefixLength()).indexOf('r') >= 0;
	}

	// Python keeps the backslash of an escape it does not know, like \d
	public static String decodeEscapes(String str)
	{
		if (str.indexOf('\\') < 0) return str;
		StringBuilder sb = new StringBuilder();
		int nc = str.length();
		for (int i = 0; i < nc; i++)
		{
			char ch = str.charAt(i);
			if (ch != '\\' || i + 1 >= nc)
			{
				sb.append(ch);
				continue;
			}
			char next = str.charAt(++i);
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
			case '\\':
				sb.append('\\');
				break;
			case '\'':
				sb.append('\'');
				break;
			case '"':
				sb.append('"');
				break;
			case '\n':
				// A backslash at the end of a line continues the string
				break;
			default:
				sb.append('\\');
				sb.append(next);
			}
		}
		return sb.toString();
	}

	public static Python_Literal generateLiteral(String value, AbstractToken source)
	{
		Python_Literal lit = new Python_Literal();
		String val = '\"' + value
				.replaceAll("\\\\", "\\\\\\\\")
				.replaceAll("\\\\\\\\n", "\\\\n")
				.replaceAll("\"", "\\\\\"")
				// .replaceAll("'", "\\\\'")
				.replaceAll("\n", "\\n") + '\"';
		lit.setValue(val);
		lit.setTransformationSource(source);
		return lit;
	}

	public Python_Expression generateConcatLiteral(ArrayList<Python_Expression> pieces, AbstractToken source)
	{
		if (pieces.size() == 1)
		{
			return pieces.get(0);
		}
		
		StringBuffer sb = new StringBuffer();
		EaglePrinter prt = new EaglePrinter();
		for (Python_Expression piece : pieces)
		{
			AbstractToken which1 = piece.getWhich();
			if (which1 instanceof Python_Literals)
			{
				Python_Literals lits = (Python_Literals) which1;
				for (Python_Literal lit : lits.literals._elements)
				{
					String text = lit.getValue();
					if (text.startsWith("f'") && text.endsWith("'"))
					{
						// Already an f-string, so splice it in
						sb.append(text.substring(2, text.length() - 1));
					}
					else
					{
						// A quote inside would end the f'...' string
						sb.append(lit.removeQuotesOnly().replaceAll("(?<!\\\\)'", "\\\\'"));
					}
				}
			}
			else
			{
				sb.append("{");
				sb.append(prt.writeToken(which1));
				sb.append("}");
			}
		}
		
		Python_Literal lit = new Python_Literal();
		lit.setValue("f'" + sb.toString() + "'");
		Python_Literals lits = new Python_Literals();
		lits.literals = new TokenList<Python_Literal>();
		lits.literals.addToken(lit);
		lits.setTransformationSource(source);
		return Python_Generator.wrapExpression(lits);
	}
	
	public static Python_Expression generateLiteralExpression(String value, AbstractToken source)
	{
		Python_Literals literals = Python_Literals.generateLiterals(value, source);
		return Python_Generator.wrapExpression(literals);
	}
}
