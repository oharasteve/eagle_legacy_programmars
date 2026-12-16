// Copyright Eagle Legacy Modernization LLC, 2010-date
// Added on the shane branch, Dec 2026: Tcl lists are strings, and the other way around.

package com.eagle.programmar.TCL;

import java.util.ArrayList;

import com.eagle.math.EagleArray;
import com.eagle.math.EagleString;
import com.eagle.math.EagleValue;

// A list literal like {"" I II} is kept as an EagleArray, but any string can be used as a list
// and any list as a string, so the list commands accept both.
public class TCL_List
{
	public static ArrayList<EagleValue> toList(EagleValue value)
	{
		if (value.isArray())
		{
			ArrayList<EagleValue> vals = ((EagleArray) value).getArrayValue();
			if (vals == null) return new ArrayList<EagleValue>();
			return vals;
		}

		ArrayList<EagleValue> vals = new ArrayList<EagleValue>();
		for (String element : split(toStr(value)))
		{
			vals.add(new EagleString(element));
		}
		return vals;
	}

	public static EagleArray toArray(ArrayList<EagleValue> vals)
	{
		EagleArray array = new EagleArray();
		array.setValues(vals);
		return array;
	}

	// The string form of any value; a list is its elements separated by spaces, braced as needed
	public static String toStr(EagleValue value)
	{
		if (!value.isArray()) return value.forceStringValue();

		StringBuffer sb = new StringBuffer();
		for (EagleValue element : toList(value))
		{
			if (sb.length() > 0) sb.append(' ');
			sb.append(quoteElement(toStr(element)));
		}
		return sb.toString();
	}

	private static String quoteElement(String element)
	{
		if (element.length() == 0) return "{}";
		for (int i = 0; i < element.length(); i++)
		{
			char ch = element.charAt(i);
			if (Character.isWhitespace(ch) || "{}[]$\";\\".indexOf(ch) >= 0)
			{
				return "{" + element + "}";
			}
		}
		return element;
	}

	// Split a string into list elements: words separated by white space, {braced} or "quoted"
	public static ArrayList<String> split(String str)
	{
		ArrayList<String> elements = new ArrayList<String>();
		int nc = str.length();
		int sc = 0;
		while (true)
		{
			while (sc < nc && Character.isWhitespace(str.charAt(sc))) sc++;
			if (sc >= nc) break;

			char ch = str.charAt(sc);
			StringBuffer element = new StringBuffer();
			if (ch == '{')
			{
				int depth = 1;
				sc++;
				while (sc < nc)
				{
					ch = str.charAt(sc);
					if (ch == '\\' && sc + 1 < nc)
					{
						element.append(ch);
						element.append(str.charAt(sc + 1));
						sc += 2;
						continue;
					}
					if (ch == '{') depth++;
					if (ch == '}' && --depth == 0) break;
					element.append(ch);
					sc++;
				}
				if (depth != 0) throw new RuntimeException("unmatched open brace in list");
				sc++;
			}
			else if (ch == '"')
			{
				sc++;
				while (sc < nc && str.charAt(sc) != '"')
				{
					ch = str.charAt(sc);
					if (ch == '\\' && sc + 1 < nc)
					{
						sc++;
						ch = backslash(str.charAt(sc));
					}
					element.append(ch);
					sc++;
				}
				if (sc >= nc) throw new RuntimeException("unmatched open quote in list");
				sc++;
			}
			else
			{
				while (sc < nc && !Character.isWhitespace(str.charAt(sc)))
				{
					ch = str.charAt(sc);
					if (ch == '\\' && sc + 1 < nc)
					{
						sc++;
						ch = backslash(str.charAt(sc));
					}
					element.append(ch);
					sc++;
				}
			}
			elements.add(element.toString());
		}
		return elements;
	}

	// The character a backslash sequence like \n stands for
	public static char backslash(char ch)
	{
		switch (ch)
		{
		case 'n':
			return '\n';
		case 't':
			return '\t';
		case 'r':
			return '\r';
		case 'a':
			return '\007';
		case 'b':
			return '\b';
		case 'f':
			return '\f';
		case 'v':
			return '\013';
		default:
			return ch;
		}
	}

	// An index into a list or string: an integer, end, end-N, end+N, M+N or M-N
	public static int index(String str, int length)
	{
		String s = str.trim();
		int base = 0;
		if (s.startsWith("end"))
		{
			base = length - 1;
			s = s.substring(3);
			if (s.length() == 0) return base;
		}
		else
		{
			int op = Math.max(s.lastIndexOf('+'), s.lastIndexOf('-'));
			if (op <= 0) return Integer.parseInt(s);
			base = Integer.parseInt(s.substring(0, op));
			s = s.substring(op);
		}

		if (s.startsWith("+")) return base + Integer.parseInt(s.substring(1));
		if (s.startsWith("-")) return base - Integer.parseInt(s.substring(1));
		throw new RuntimeException("bad index \"" + str + "\": must be integer?[+-]integer? or end?[+-]integer?");
	}
}
