// Copyright Eagle Legacy Modernization LLC, 2010-date
// Added on the shane branch, Dec 2026: reads no text; it decides whether (name) begins a cast.
// (x) + 1, (x) - 1, (x) * y and (x) & y are casts when x is a type and binary operators when x is a
// variable. A C compiler knows its typedefs; this looks for one in the file being parsed, and
// takes names ending in _t (size_t, int32_t ...) and a few standard ones as types.

package com.eagle.programmar.C.Terminals;

import java.util.HashSet;
import java.util.Map;
import java.util.WeakHashMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import com.eagle.parsers.EagleFileReader;
import com.eagle.parsers.EagleLineReader;
import com.eagle.programmar.C.C_Type;
import com.eagle.programmar.C.Expressions.C_CastExpression;
import com.eagle.programmar.C.Types.C_TypeUserDefined;
import com.eagle.tokens.AbstractToken;
import com.eagle.tokens.TerminalToken;

public class C_CastLookahead extends TerminalToken
{
	private static Map<EagleFileReader, HashSet<String>> _typedefs = new WeakHashMap<EagleFileReader, HashSet<String>>();
	private static Pattern IDENTIFIER = Pattern.compile("[A-Za-z_][A-Za-z_0-9]*");

	@Override
	public boolean parse(EagleFileReader lines)
	{
		if (findStart(lines) != FOUND.GOOD) return false;
		AbstractToken parent = getParent();
		if (parent instanceof C_CastExpression)
		{
			String name = loneName(((C_CastExpression) parent).ctype);
			if (name != null && !isTypeName(lines, name))
			{
				char ch = lines.get(_currentLine).charAt(_currentChar);
				if (ch == '+' || ch == '-' || ch == '*' || ch == '&') return false;
			}
		}
		foundIt(_currentLine, _currentChar - 1);
		return true;
	}

	// The x in (x), when the type is nothing but a name
	private static String loneName(C_Type ctype)
	{
		if (ctype == null || ctype.base == null) return null;
		if (ctype.modifiers != null && ctype.modifiers.size() > 0) return null;
		if (ctype.afterStars != null && ctype.afterStars.size() > 0) return null;
		if (ctype.function != null && ctype.function.isPresent()) return null;
		if (ctype.CONST != null && ctype.CONST.isPresent()) return null;
		if (!(ctype.base.getWhich() instanceof C_TypeUserDefined)) return null;
		C_TypeUserDefined user = (C_TypeUserDefined) ctype.base.getWhich();
		if (user.STRUCT != null && user.STRUCT.isPresent()) return null;
		if (user.stars != null && user.stars.size() > 0) return null;
		return user.typeName.getValue();
	}

	private static boolean isTypeName(EagleFileReader lines, String name)
	{
		if (name.endsWith("_t")) return true;
		switch (name)
		{
		case "FILE":
		case "bool":
		case "va_list":
		case "jmp_buf":
			return true;
		}
		return typedefs(lines).contains(name);
	}

	// Every name in a typedef of the file (over-generous: the types inside one count too)
	private static synchronized HashSet<String> typedefs(EagleFileReader lines)
	{
		HashSet<String> names = _typedefs.get(lines);
		if (names != null) return names;
		names = new HashSet<String>();
		StringBuffer sb = new StringBuffer();
		for (EagleLineReader line : lines.lines())
		{
			sb.append(line.toString());
			sb.append('\n');
		}
		String text = sb.toString();
		int at = 0;
		while ((at = text.indexOf("typedef", at)) >= 0)
		{
			int depth = 0;
			int end = at;
			int afterBody = at + 7;
			while (end < text.length())
			{
				char ch = text.charAt(end);
				if (ch == '{') depth++;
				else if (ch == '}')
				{
					depth--;
					afterBody = end + 1;
				}
				else if (ch == ';' && depth <= 0) break;
				end++;
			}
			Matcher m = IDENTIFIER.matcher(text.substring(afterBody, end));
			while (m.find())
			{
				names.add(m.group());
			}
			at = end;
		}
		_typedefs.put(lines, names);
		return names;
	}

	@Override
	public String toString()
	{
		return "";
	}

	@Override
	public DisplayStyle getDisplayStyle()
	{
		return DisplayStyle.PUNCTUATION;
	}

	@Override
	public void setValue(String val)
	{
		// Reads no text
	}

	@Override
	public String showString()
	{
		return "CastLookahead";
	}

	@Override
	public String description()
	{
		return "Whether (name) begins a cast";
	}
}
