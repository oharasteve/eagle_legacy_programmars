// Copyright Eagle Legacy Modernization LLC, 2010-date
// Added on the shane branch, Dec 2026: the parts of Go's standard library the interpreter knows
// (strings, strconv), and Go's string rules: len, indexes and slices count bytes of UTF-8.

package com.eagle.programmar.Go.Functions;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import com.eagle.math.EagleArray;
import com.eagle.math.EagleBoolean;
import com.eagle.math.EagleInteger;
import com.eagle.math.EagleString;
import com.eagle.math.EagleValue;
import com.eagle.programmar.Go.Values.Go_StructValue;

public class Go_Library
{
	public static boolean isPackage(String name)
	{
		switch (name)
		{
		case "strings":
		case "strconv":
			return true;
		}
		return false;
	}

	public static EagleValue call(String pkg, String name, List<EagleValue> args)
	{
		String fn = pkg + "." + name;
		switch (fn)
		{
		case "strings.TrimRight":
			checkArgs(fn, args, 2);
			return new EagleString(trimRight(str(args, 0), str(args, 1)));
		case "strings.TrimLeft":
			checkArgs(fn, args, 2);
			return new EagleString(trimLeft(str(args, 0), str(args, 1)));
		case "strings.Trim":
			checkArgs(fn, args, 2);
			return new EagleString(trimLeft(trimRight(str(args, 0), str(args, 1)), str(args, 1)));
		case "strings.TrimSpace":
			checkArgs(fn, args, 1);
			return new EagleString(trimLeft(trimRight(str(args, 0), " \t\n\r\u000b\f"), " \t\n\r\u000b\f"));
		case "strings.TrimSuffix":
			checkArgs(fn, args, 2);
			String s1 = str(args, 0);
			return new EagleString(s1.endsWith(str(args, 1)) ? s1.substring(0, s1.length() - str(args, 1).length()) : s1);
		case "strings.TrimPrefix":
			checkArgs(fn, args, 2);
			String s2 = str(args, 0);
			return new EagleString(s2.startsWith(str(args, 1)) ? s2.substring(str(args, 1).length()) : s2);
		case "strings.HasPrefix":
			checkArgs(fn, args, 2);
			return new EagleBoolean(str(args, 0).startsWith(str(args, 1)));
		case "strings.HasSuffix":
			checkArgs(fn, args, 2);
			return new EagleBoolean(str(args, 0).endsWith(str(args, 1)));
		case "strings.Contains":
			checkArgs(fn, args, 2);
			return new EagleBoolean(str(args, 0).contains(str(args, 1)));
		case "strings.Index":
			checkArgs(fn, args, 2);
			return new EagleInteger(byteIndex(str(args, 0), str(args, 0).indexOf(str(args, 1))));
		case "strings.LastIndex":
			checkArgs(fn, args, 2);
			return new EagleInteger(byteIndex(str(args, 0), str(args, 0).lastIndexOf(str(args, 1))));
		case "strings.Repeat":
			checkArgs(fn, args, 2);
			int count = args.get(1).forceIntegerValue();
			if (count < 0) throw new RuntimeException("strings: negative Repeat count");
			return new EagleString(str(args, 0).repeat(count));
		case "strings.ToUpper":
			checkArgs(fn, args, 1);
			return new EagleString(str(args, 0).toUpperCase());
		case "strings.ToLower":
			checkArgs(fn, args, 1);
			return new EagleString(str(args, 0).toLowerCase());
		case "strconv.Itoa":
			checkArgs(fn, args, 1);
			return new EagleString(Integer.toString(args.get(0).forceIntegerValue()));
		}
		throw new RuntimeException("Unable to handle library function " + fn);
	}

	private static void checkArgs(String fn, List<EagleValue> args, int count)
	{
		if (args.size() != count)
		{
			throw new RuntimeException(fn + " expects " + count + " arguments, but was given " + args.size());
		}
	}

	private static String str(List<EagleValue> args, int i)
	{
		EagleValue val = args.get(i);
		if (!val.isString())
		{
			throw new RuntimeException("Expected a string, not " + val);
		}
		return val.forceStringValue();
	}

	// Remove trailing code points that appear in the cutset (not a suffix)
	private static String trimRight(String s, String cutset)
	{
		int end = s.length();
		while (end > 0)
		{
			int cp = s.codePointBefore(end);
			if (cutset.indexOf(cp) < 0) break;
			end -= Character.charCount(cp);
		}
		return s.substring(0, end);
	}

	private static String trimLeft(String s, String cutset)
	{
		int start = 0;
		while (start < s.length())
		{
			int cp = s.codePointAt(start);
			if (cutset.indexOf(cp) < 0) break;
			start += Character.charCount(cp);
		}
		return s.substring(start);
	}

	// A value as fmt's Println and %v show it: [a b] for a slice, {a 1} for a struct
	public static String format(EagleValue value)
	{
		if (value.isArray())
		{
			StringBuffer sb = new StringBuffer("[");
			ArrayList<EagleValue> vals = ((EagleArray) value).getArrayValue();
			if (vals != null)
			{
				for (int i = 0; i < vals.size(); i++)
				{
					if (i > 0) sb.append(' ');
					sb.append(format(vals.get(i)));
				}
			}
			sb.append(']');
			return sb.toString();
		}
		if (value instanceof Go_StructValue)
		{
			Go_StructValue struct = (Go_StructValue) value;
			StringBuffer sb = new StringBuffer("{");
			String sep = "";
			for (EagleValue field : struct.getFields())
			{
				sb.append(sep);
				sb.append(format(field));
				sep = " ";
			}
			sb.append('}');
			return sb.toString();
		}
		if (value.isBoolean())
		{
			return value.forceBooleanValue() ? "true" : "false";
		}
		return value.forceStringValue();
	}

	//
	// Strings are bytes in Go
	//

	private static byte[] bytes(String s)
	{
		return s.getBytes(StandardCharsets.UTF_8);
	}

	// A Java char index into s as a Go byte index; -1 stays -1
	private static int byteIndex(String s, int charIndex)
	{
		if (charIndex < 0) return -1;
		return bytes(s.substring(0, charIndex)).length;
	}

	public static int length(EagleValue value)
	{
		if (value.isString()) return bytes(value.forceStringValue()).length;
		if (value.isArray())
		{
			ArrayList<EagleValue> vals = ((EagleArray) value).getArrayValue();
			return vals == null ? 0 : vals.size();
		}
		throw new RuntimeException("Invalid argument for len: " + value);
	}

	// s[i] is a byte, a[i] an element
	public static EagleValue index(EagleValue value, int i)
	{
		int len = length(value);
		if (i < 0 || i >= len)
		{
			throw new RuntimeException("index out of range [" + i + "] with length " + len);
		}
		if (value.isString())
		{
			return new EagleInteger(bytes(value.forceStringValue())[i] & 0xff);
		}
		return ((EagleArray) value).getValue(i);
	}

	// s[lo:hi], either bound may be left out
	public static EagleValue slice(EagleValue value, Integer lo0, Integer hi0)
	{
		int len = length(value);
		int lo = lo0 == null ? 0 : lo0;
		int hi = hi0 == null ? len : hi0;
		if (lo < 0 || hi < lo || hi > len)
		{
			throw new RuntimeException("slice bounds out of range [" + lo + ":" + hi + "] with length " + len);
		}
		if (value.isString())
		{
			byte[] b = bytes(value.forceStringValue());
			return new EagleString(new String(Arrays.copyOfRange(b, lo, hi), StandardCharsets.UTF_8));
		}
		EagleArray result = new EagleArray();
		result.setValues(new ArrayList<EagleValue>(((EagleArray) value).getArrayValue().subList(lo, hi)));
		return result;
	}
}
