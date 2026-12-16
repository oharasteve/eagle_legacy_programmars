// Copyright Eagle Legacy Modernization LLC, 2010-date
// Added on the shane branch, Dec 2026: the string methods called as str.Name(args) that have no
// grammar class of their own (IndexOf on a variable, Contains, Replace, PadLeft, ToUpper ...)

package com.eagle.programmar.CSharp.Methods;

import java.util.ArrayList;

import com.eagle.interpret.EagleInterpreter;
import com.eagle.programmar.CSharp.CSharp_Expression;

public class CSharp_StringMethods
{
	// Push the result and return true, or return false if this is not a string method we know
	public static boolean call(EagleInterpreter interpreter, String str, String name, ArrayList<CSharp_Expression> args)
	{
		// A trailing StringComparison says how to compare, it is not an argument
		boolean ignoreCase = false;
		int nArgs = args.size();
		if (nArgs > 0 && CSharp_StringComparison.isComparison(args.get(nArgs - 1)))
		{
			ignoreCase = CSharp_StringComparison.ignoresCase(args.get(nArgs - 1));
			nArgs--;
		}

		switch (name + "/" + nArgs)
		{
		case "IndexOf/1":
		case "IndexOf/2":
		case "LastIndexOf/1":
		{
			String patt = interpreter.getStrValue(args.get(0));
			String in = ignoreCase ? str.toLowerCase() : str;
			String find = ignoreCase ? patt.toLowerCase() : patt;
			if (name.equals("LastIndexOf"))
			{
				interpreter.pushInt(in.lastIndexOf(find));
				return true;
			}
			int start = 0;
			if (nArgs == 2)
			{
				start = interpreter.getIntValue(args.get(1));
				if (start < 0 || start > str.length())
				{
					throw new RuntimeException("ArgumentOutOfRangeException: IndexOf start " + start);
				}
			}
			interpreter.pushInt(in.indexOf(find, start));
			return true;
		}
		case "Contains/1":
		{
			String patt = interpreter.getStrValue(args.get(0));
			if (ignoreCase) interpreter.pushBool(str.toLowerCase().contains(patt.toLowerCase()));
			else interpreter.pushBool(str.contains(patt));
			return true;
		}
		case "StartsWith/1":
		case "EndsWith/1":
		case "Equals/1":
		{
			String patt = interpreter.getStrValue(args.get(0));
			String in = ignoreCase ? str.toLowerCase() : str;
			String find = ignoreCase ? patt.toLowerCase() : patt;
			if (name.equals("StartsWith")) interpreter.pushBool(in.startsWith(find));
			else if (name.equals("EndsWith")) interpreter.pushBool(in.endsWith(find));
			else interpreter.pushBool(in.equals(find));
			return true;
		}
		case "ToUpper/0":
		case "ToUpperInvariant/0":
			interpreter.pushStr(str.toUpperCase());
			return true;
		case "ToLower/0":
		case "ToLowerInvariant/0":
			interpreter.pushStr(str.toLowerCase());
			return true;
		case "ToString/0":
			interpreter.pushStr(str);
			return true;
		case "Replace/2":
		{
			String from = interpreter.getStrValue(args.get(0));
			String to = interpreter.getStrValue(args.get(1));
			if (from.isEmpty()) throw new RuntimeException("ArgumentException: Replace of an empty string");
			interpreter.pushStr(str.replace(from, to));
			return true;
		}
		case "PadLeft/1":
		case "PadLeft/2":
		case "PadRight/1":
		case "PadRight/2":
		{
			int width = interpreter.getIntValue(args.get(0));
			String pad = nArgs == 2 ? interpreter.getStrValue(args.get(1)) : " ";
			StringBuffer sb = new StringBuffer();
			for (int i = str.length(); i < width; i++) sb.append(pad);
			interpreter.pushStr(name.equals("PadLeft") ? sb + str : str + sb);
			return true;
		}
		case "Substring/1":
		case "Substring/2":
		{
			int sc = interpreter.getIntValue(args.get(0));
			int nc = nArgs == 2 ? interpreter.getIntValue(args.get(1)) : str.length() - sc;
			if (sc < 0 || nc < 0 || sc + nc > str.length())
			{
				throw new RuntimeException("ArgumentOutOfRangeException: Substring(" + sc + ", " + nc + ")");
			}
			interpreter.pushStr(str.substring(sc, sc + nc));
			return true;
		}
		}
		return false;
	}
}
