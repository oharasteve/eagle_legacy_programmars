// Copyright Eagle Legacy Modernization, 2010-date
// Original author: Steven A. O'Hara, Sep 30, 2015

package com.eagle.programmar.AWK.Terminals;

import com.eagle.interpret.EagleInterpreter;
import com.eagle.tokens.terminals.TerminalLiteralToken;

public class AWK_Literal extends TerminalLiteralToken
{
	public AWK_Literal()
	{
		super("'\"", true, '\\', false, false);
	}

	// Added on the shane branch, Dec 2026: the escape sequences in a string mean their characters
	@Override
	public void interpret(EagleInterpreter interpreter)
	{
		if (_txt.length() < 2 || _txt.charAt(0) != '"')
		{
			super.interpret(interpreter);
			return;
		}
		interpreter.pushStr(unescape(_txt.substring(1, _txt.length() - 1)));
	}

	// As mawk reads them: an unknown escape keeps its backslash
	public static String unescape(String s)
	{
		StringBuilder sb = new StringBuilder();
		int nc = s.length();
		int i = 0;
		while (i < nc)
		{
			char ch = s.charAt(i++);
			if (ch != '\\' || i >= nc)
			{
				sb.append(ch);
				continue;
			}
			char next = s.charAt(i++);
			switch (next)
			{
			case '"':
				sb.append('"');
				break;
			case '\\':
				sb.append('\\');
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
			case 'n':
				sb.append('\n');
				break;
			case 'r':
				sb.append('\r');
				break;
			case 't':
				sb.append('\t');
				break;
			case 'v':
				sb.append('\u000b');
				break;
			case 'x':
			{
				int code = 0;
				int digits = 0;
				while (i < nc && digits < 2 && Character.digit(s.charAt(i), 16) >= 0)
				{
					code = code * 16 + Character.digit(s.charAt(i++), 16);
					digits++;
				}
				if (digits == 0)
				{
					sb.append("\\x");
				}
				else
				{
					sb.append((char) code);
				}
				break;
			}
			default:
				if (next >= '0' && next <= '7')
				{
					int code = next - '0';
					int digits = 1;
					while (i < nc && digits < 3 && s.charAt(i) >= '0' && s.charAt(i) <= '7')
					{
						code = code * 8 + (s.charAt(i++) - '0');
						digits++;
					}
					sb.append((char) code);
				}
				else
				{
					sb.append('\\').append(next);
				}
				break;
			}
		}
		return sb.toString();
	}
}
