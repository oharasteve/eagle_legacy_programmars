// Copyright Eagle Legacy Modernization LLC, 2010-date
// Added on the shane branch, Dec 2026: the C library functions a small program calls,
// from <string.h>, <stdio.h>, <stdlib.h> and <ctype.h>, with C's meaning.

package com.eagle.programmar.C.Runtime;

import java.util.ArrayList;
import java.util.List;

import com.eagle.math.EagleInteger;
import com.eagle.math.EagleString;
import com.eagle.math.EagleValue;

public class C_Library
{
	public static boolean isLibraryFunction(String name)
	{
		switch (name)
		{
		case "strlen": case "strcmp": case "strncmp": case "strcpy": case "strncpy":
		case "strcat": case "strncat": case "strstr": case "strchr": case "strrchr": case "strdup":
		case "memcpy": case "memmove": case "memset": case "memcmp":
		case "printf": case "sprintf": case "snprintf": case "puts": case "putchar":
		case "abs": case "labs": case "atoi":
		case "toupper": case "tolower": case "isdigit": case "isalpha": case "isalnum":
		case "isspace": case "isupper": case "islower":
			return true;
		default:
			return false;
		}
	}

	// null for a function that returns nothing
	public static EagleValue call(String name, List<EagleValue> args)
	{
		switch (name)
		{
		case "strlen":
			count(name, args, 1);
			return new EagleInteger(string(args.get(0)).length());
		case "strcmp":
			count(name, args, 2);
			return new EagleInteger(strncmp(args.get(0), args.get(1), -1));
		case "strncmp":
			count(name, args, 3);
			return new EagleInteger(strncmp(args.get(0), args.get(1), C_Runtime.toInt(args.get(2))));
		case "strcpy":
		{
			count(name, args, 2);
			String src = string(args.get(1));
			buffer(args.get(0)).store(0, src, -1);
			return args.get(0);
		}
		case "strncpy":
		{
			// Copies at most n chars, pads with NULs to n, and does not terminate a long source
			count(name, args, 3);
			C_CharPointer dst = buffer(args.get(0));
			int n = C_Runtime.toInt(args.get(2));
			String src = prefix(args.get(1), n);
			for (int i = 0; i < n; i++) dst.setChar(i, i < src.length() ? src.charAt(i) : 0);
			return args.get(0);
		}
		case "strcat":
		{
			count(name, args, 2);
			C_CharPointer dst = buffer(args.get(0));
			String old = dst.readString(-1);
			dst.store(old.length(), string(args.get(1)), -1);
			return args.get(0);
		}
		case "strncat":
		{
			count(name, args, 3);
			C_CharPointer dst = buffer(args.get(0));
			String old = dst.readString(-1);
			dst.store(old.length(), prefix(args.get(1), C_Runtime.toInt(args.get(2))), -1);
			return args.get(0);
		}
		case "strstr":
		{
			count(name, args, 2);
			C_CharPointer hay = pointer(args.get(0));
			int at = hay.readString(-1).indexOf(string(args.get(1)));
			return at < 0 ? C_CharPointer.NULL : hay.plus(at);
		}
		case "strchr":
		case "strrchr":
		{
			count(name, args, 2);
			C_CharPointer s = pointer(args.get(0));
			String str = s.readString(-1);
			char c = (char) (C_Runtime.toInt(args.get(1)) & 0xFF);
			if (c == 0) return s.plus(str.length()); // The NUL itself
			int at = name.equals("strchr") ? str.indexOf(c) : str.lastIndexOf(c);
			return at < 0 ? C_CharPointer.NULL : s.plus(at);
		}
		case "strdup":
		{
			count(name, args, 1);
			String s = string(args.get(0));
			C_CharPointer copy = C_CharPointer.newArray(s.length() + 1, true);
			copy.store(0, s, -1);
			return copy.decay();
		}
		case "memcpy":
		case "memmove":
		{
			count(name, args, 3);
			C_CharPointer dst = buffer(args.get(0));
			C_CharPointer src = pointer(args.get(1));
			int n = C_Runtime.toInt(args.get(2));
			if (name.equals("memcpy") && dst.sameArray(src) && Math.abs(dst.offsetFrom(src)) < n)
			{
				throw new RuntimeException("memcpy between overlapping chars: undefined in C");
			}
			int[] chars = new int[n];
			for (int i = 0; i < n; i++) chars[i] = src.charAt(i);
			for (int i = 0; i < n; i++) dst.setChar(i, chars[i]);
			return args.get(0);
		}
		case "memset":
		{
			count(name, args, 3);
			C_CharPointer dst = buffer(args.get(0));
			int c = C_Runtime.toInt(args.get(1));
			int n = C_Runtime.toInt(args.get(2));
			for (int i = 0; i < n; i++) dst.setChar(i, c);
			return args.get(0);
		}
		case "memcmp":
		{
			count(name, args, 3);
			C_CharPointer a = pointer(args.get(0));
			C_CharPointer b = pointer(args.get(1));
			int n = C_Runtime.toInt(args.get(2));
			for (int i = 0; i < n; i++)
			{
				int d = (a.charAt(i) & 0xFF) - (b.charAt(i) & 0xFF);
				if (d != 0) return new EagleInteger(d < 0 ? -1 : 1);
			}
			return new EagleInteger(0);
		}
		case "printf":
		{
			String text = C_Format.format(string(args.get(0)), args.subList(1, args.size()), null);
			System.out.print(text);
			return new EagleInteger(text.length());
		}
		case "sprintf":
		{
			String text = C_Format.format(string(args.get(1)), args.subList(2, args.size()), null);
			buffer(args.get(0)).store(0, text, -1);
			return new EagleInteger(text.length());
		}
		case "snprintf":
		{
			String text = C_Format.format(string(args.get(2)), args.subList(3, args.size()), null);
			snprintf(args.get(0), C_Runtime.toInt(args.get(1)), text);
			return new EagleInteger(text.length());
		}
		case "puts":
			count(name, args, 1);
			System.out.println(string(args.get(0)));
			return new EagleInteger(1);
		case "putchar":
			count(name, args, 1);
			System.out.print((char) (C_Runtime.toInt(args.get(0)) & 0xFF));
			return args.get(0);
		case "abs":
		case "labs":
			count(name, args, 1);
			return new EagleInteger(Math.abs(C_Runtime.toInt(args.get(0))));
		case "atoi":
		{
			count(name, args, 1);
			String s = string(args.get(0)).trim();
			int i = 0;
			if (i < s.length() && (s.charAt(i) == '-' || s.charAt(i) == '+')) i++;
			while (i < s.length() && Character.isDigit(s.charAt(i))) i++;
			String digits = s.substring(0, i);
			if (digits.isEmpty() || digits.equals("-") || digits.equals("+")) return new EagleInteger(0);
			return new EagleInteger(Integer.parseInt(digits));
		}
		case "toupper":
		{
			int c = C_Runtime.toInt(args.get(0));
			return new EagleInteger(c >= 'a' && c <= 'z' ? c - 32 : c);
		}
		case "tolower":
		{
			int c = C_Runtime.toInt(args.get(0));
			return new EagleInteger(c >= 'A' && c <= 'Z' ? c + 32 : c);
		}
		case "isdigit":
		case "isalpha":
		case "isalnum":
		case "isspace":
		case "isupper":
		case "islower":
		{
			int c = C_Runtime.toInt(args.get(0));
			boolean r;
			switch (name)
			{
			case "isdigit": r = c >= '0' && c <= '9'; break;
			case "isalpha": r = (c >= 'a' && c <= 'z') || (c >= 'A' && c <= 'Z'); break;
			case "isalnum": r = (c >= 'a' && c <= 'z') || (c >= 'A' && c <= 'Z') || (c >= '0' && c <= '9'); break;
			case "isspace": r = c == ' ' || (c >= 9 && c <= 13); break;
			case "isupper": r = c >= 'A' && c <= 'Z'; break;
			default: r = c >= 'a' && c <= 'z'; break;
			}
			return new EagleInteger(r ? 1 : 0);
		}
		default:
			throw new RuntimeException("Unable to find a function named " + name);
		}
	}

	// snprintf: at most n-1 chars and a NUL; nothing at all when n is 0
	public static void snprintf(EagleValue target, int n, String text)
	{
		if (n < 0) throw new RuntimeException("snprintf with a negative size");
		if (n == 0) return;
		buffer(target).store(0, text, n - 1);
	}

	// strcmp and strncmp (n < 0: no limit), comparing unsigned chars as C does
	public static int strncmp(EagleValue a, EagleValue b, int n)
	{
		String s1 = prefix(a, n);
		String s2 = prefix(b, n);
		int len = Math.min(s1.length(), s2.length());
		for (int i = 0; i < len; i++)
		{
			int d = (s1.charAt(i) & 0xFF) - (s2.charAt(i) & 0xFF);
			if (d != 0) return d;
		}
		return s1.length() - s2.length();
	}

	// At most n chars of a string, never reading past them (n < 0: to the NUL)
	private static String prefix(EagleValue value, int n)
	{
		if (value instanceof C_CharPointer) return pointer(value).readString(n);
		String s = string(value);
		return (n >= 0 && s.length() > n) ? s.substring(0, n) : s;
	}

	public static String string(EagleValue value)
	{
		if (value instanceof C_CharPointer) return pointer(value).readString(-1);
		if (value instanceof EagleString) return value.forceStringValue();
		if (value instanceof C_Indeterminate) throw ((C_Indeterminate) value).error();
		throw new RuntimeException("Not a string: " + value);
	}

	private static C_CharPointer pointer(EagleValue value)
	{
		if (value instanceof C_CharPointer)
		{
			C_CharPointer ptr = (C_CharPointer) value;
			if (ptr.isNull()) throw new RuntimeException("A null pointer passed as a string: undefined in C");
			return ptr;
		}
		if (value instanceof EagleString) return C_CharPointer.literal(value.forceStringValue());
		if (value instanceof C_Indeterminate) throw ((C_Indeterminate) value).error();
		throw new RuntimeException("Not a char pointer: " + value);
	}

	// Where a function writes: a char array, never a string literal
	public static C_CharPointer buffer(EagleValue value)
	{
		if (!(value instanceof C_CharPointer))
		{
			if (value instanceof C_Indeterminate) throw ((C_Indeterminate) value).error();
			throw new RuntimeException("Writing a string through " + value + ", which is not a char array");
		}
		return pointer(value);
	}

	private static void count(String name, List<EagleValue> args, int n)
	{
		if (args.size() != n) throw new RuntimeException(name + " takes " + n + " arguments, not " + args.size());
	}

	public static ArrayList<EagleValue> list(EagleValue... values)
	{
		ArrayList<EagleValue> result = new ArrayList<EagleValue>();
		for (EagleValue v : values) result.add(v);
		return result;
	}
}
