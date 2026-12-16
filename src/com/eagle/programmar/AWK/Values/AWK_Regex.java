// Copyright Eagle Legacy Modernization LLC, 2010-date
// Added on the shane branch, Dec 2026: AWK (POSIX extended) regular expressions on java.util.regex.

package com.eagle.programmar.AWK.Values;

import java.util.HashMap;
import java.util.regex.Pattern;

import com.eagle.interpret.EagleInterpreter;
import com.eagle.programmar.AWK.AWK_Expression;
import com.eagle.programmar.AWK.Expressions.AWK_PatternExpression;

// Most of an ERE means the same to java.util.regex. What does not: bracket expressions
// ([:alpha:], a literal ] first, and characters Java treats specially inside [ ]), and
// a backslash before an ordinary character, which AWK takes as the character itself.
// Java matches leftmost-first, POSIX leftmost-longest; they differ only on alternations
// where an earlier branch is a prefix of a later one.
public class AWK_Regex
{
	private static HashMap<String, Pattern> _cache = new HashMap<String, Pattern>();

	// A regex argument: /re/ as written, or any other expression's string value (a dynamic regex)
	public static Pattern fromArgument(EagleInterpreter interpreter, AWK_Expression arg)
	{
		if (arg.getWhich() instanceof AWK_PatternExpression)
		{
			AWK_PatternExpression patt = (AWK_PatternExpression) arg.getWhich();
			return compile(patternText(patt.pattern.toString()));
		}
		return compile(AWK_Value.toStr(interpreter.getEagleValue(arg)));
	}

	// The text between the slashes, where \/ stands for /
	public static String patternText(String written)
	{
		String ere = written;
		if (ere.length() >= 2 && ere.startsWith("/") && ere.endsWith("/"))
		{
			ere = ere.substring(1, ere.length() - 1);
		}
		return ere.replace("\\/", "/");
	}

	public static Pattern compile(String ere)
	{
		Pattern pat = _cache.get(ere);
		if (pat == null)
		{
			pat = Pattern.compile(toJava(ere), Pattern.DOTALL); // In AWK . matches a newline too
			_cache.put(ere, pat);
		}
		return pat;
	}

	private static String toJava(String ere)
	{
		StringBuilder sb = new StringBuilder();
		int nc = ere.length();
		int i = 0;
		while (i < nc)
		{
			char ch = ere.charAt(i);
			if (ch == '\\' && i + 1 < nc)
			{
				char next = ere.charAt(i + 1);
				i += 2;
				switch (next)
				{
				case 'n':
					sb.append("\\n");
					break;
				case 't':
					sb.append("\\t");
					break;
				case 'r':
					sb.append("\\r");
					break;
				case 'f':
					sb.append("\\f");
					break;
				case 'v':
					sb.append("\\x0B");
					break;
				case 'a':
					sb.append("\\x07");
					break;
				case 'b':
					sb.append("\\x08");
					break;
				default:
					sb.append(Pattern.quote(String.valueOf(next)));
					break;
				}
				continue;
			}
			if (ch == '[')
			{
				i = bracket(ere, i, sb);
				continue;
			}
			if (ch == '$')
			{
				sb.append("\\z"); // Java's $ would also match before a final newline
				i++;
				continue;
			}
			if (ch == '{' && !isInterval(ere, i))
			{
				sb.append("\\{");
				i++;
				continue;
			}
			if (ch == '}' && !closesInterval(ere, i))
			{
				sb.append("\\}");
				i++;
				continue;
			}
			sb.append(ch);
			i++;
		}
		return sb.toString();
	}

	private static boolean isInterval(String ere, int i)
	{
		int j = i + 1;
		int nc = ere.length();
		if (j >= nc || !Character.isDigit(ere.charAt(j))) return false;
		while (j < nc && (Character.isDigit(ere.charAt(j)) || ere.charAt(j) == ',')) j++;
		return j < nc && ere.charAt(j) == '}';
	}

	private static boolean closesInterval(String ere, int i)
	{
		int j = i - 1;
		while (j >= 0 && (Character.isDigit(ere.charAt(j)) || ere.charAt(j) == ',')) j--;
		return j >= 0 && ere.charAt(j) == '{' && isInterval(ere, j);
	}

	private static int bracket(String ere, int start, StringBuilder sb)
	{
		int nc = ere.length();
		int i = start + 1;
		StringBuilder cls = new StringBuilder("[");
		if (i < nc && ere.charAt(i) == '^')
		{
			cls.append('^');
			i++;
		}
		boolean first = true;
		while (i < nc)
		{
			char ch = ere.charAt(i);
			if (ch == ']' && !first)
			{
				cls.append(']');
				sb.append(cls);
				return i + 1;
			}
			first = false;
			if (ch == '[' && i + 1 < nc && ere.charAt(i + 1) == ':')
			{
				int end = ere.indexOf(":]", i + 2);
				if (end > 0)
				{
					cls.append(posixClass(ere.substring(i + 2, end)));
					i = end + 2;
					continue;
				}
			}
			if (ch == '\\' && i + 1 < nc)
			{
				char next = ere.charAt(i + 1);
				switch (next)
				{
				case 'n':
					cls.append("\\n");
					break;
				case 't':
					cls.append("\\t");
					break;
				default:
					if (Character.isLetterOrDigit(next))
					{
						cls.append(next);
					}
					else
					{
						cls.append('\\').append(next);
					}
					break;
				}
				i += 2;
				continue;
			}
			if (ch == '[' || ch == '&' || ch == ']' || ch == '\\')
			{
				cls.append('\\');
			}
			cls.append(ch);
			i++;
		}
		throw new RuntimeException("Unterminated [ in regular expression: " + ere);
	}

	private static String posixClass(String name)
	{
		switch (name)
		{
		case "alpha":
			return "\\p{Alpha}";
		case "digit":
			return "\\p{Digit}";
		case "alnum":
			return "\\p{Alnum}";
		case "upper":
			return "\\p{Upper}";
		case "lower":
			return "\\p{Lower}";
		case "space":
			return "\\s\\x0B";
		case "blank":
			return " \\t";
		case "punct":
			return "\\p{Punct}";
		case "print":
			return "\\p{Print}";
		case "graph":
			return "\\p{Graph}";
		case "cntrl":
			return "\\p{Cntrl}";
		case "xdigit":
			return "\\p{XDigit}";
		default:
			throw new RuntimeException("Unknown character class [:" + name + ":]");
		}
	}
}
