// Copyright Eagle Legacy Modernization LLC, 2010-date
// Added on the shane branch, Dec 2026: AWK's rules for turning values into numbers, strings and truth.

package com.eagle.programmar.AWK.Values;

import java.math.BigDecimal;

import com.eagle.interpret.EagleInterpreter;
import com.eagle.math.EagleDouble;
import com.eagle.math.EagleHash;
import com.eagle.math.EagleInteger;
import com.eagle.math.EagleString;
import com.eagle.math.EagleValue;
import com.eagle.tokens.AbstractToken;

// Every AWK number is a double. A result that is a whole number in int range is kept as an
// EagleInteger, so the runtime profile still says Integer where the program only counts.
public class AWK_Value
{
	public static final String CONVFMT = "%.6g";
	public static final String OFMT = "%.6g";

	public static EagleValue number(double d)
	{
		if (d == Math.rint(d) && d >= Integer.MIN_VALUE && d <= Integer.MAX_VALUE)
		{
			return new EagleInteger((int) d);
		}
		return new EagleDouble(d);
	}

	public static boolean isArray(EagleValue val)
	{
		if (val instanceof EagleHash) return true;
		if (val instanceof AWK_Uninitialized) return ((AWK_Uninitialized) val).getArray() != null;
		return false;
	}

	private static void notScalar(EagleValue val)
	{
		if (isArray(val))
		{
			throw new RuntimeException("Cannot use an array in a scalar context");
		}
	}

	public static double toNumber(EagleValue val)
	{
		if (val == null || val instanceof AWK_Uninitialized)
		{
			notScalar(val);
			return 0.0;
		}
		notScalar(val);
		if (val.isBoolean()) return val.forceBooleanValue() ? 1.0 : 0.0;
		if (val.isInteger() || val.isDouble()) return val.forceDoubleValue();
		return toNumber(val.forceStringValue());
	}

	// Like C's strtod: the longest leading prefix that is a number; nothing numeric gives 0
	public static double toNumber(String s)
	{
		int nc = s.length();
		int i = 0;
		while (i < nc && isBlank(s.charAt(i))) i++;
		int start = i;
		if (i < nc && (s.charAt(i) == '+' || s.charAt(i) == '-')) i++;
		boolean negative = (i > start && s.charAt(start) == '-');

		// Hexadecimal, infinity and nan, as strtod reads them
		if (i + 1 < nc && s.charAt(i) == '0' && (s.charAt(i + 1) == 'x' || s.charAt(i + 1) == 'X'))
		{
			int j = i + 2;
			long hex = 0;
			while (j < nc && Character.digit(s.charAt(j), 16) >= 0)
			{
				hex = hex * 16 + Character.digit(s.charAt(j), 16);
				j++;
			}
			if (j > i + 2) return negative ? -hex : hex;
		}
		String rest = s.substring(i).toLowerCase();
		if (rest.startsWith("inf")) return negative ? Double.NEGATIVE_INFINITY : Double.POSITIVE_INFINITY;
		if (rest.startsWith("nan")) return Double.NaN;

		int digits = 0;
		while (i < nc && Character.isDigit(s.charAt(i)))
		{
			i++;
			digits++;
		}
		if (i < nc && s.charAt(i) == '.')
		{
			i++;
			while (i < nc && Character.isDigit(s.charAt(i)))
			{
				i++;
				digits++;
			}
		}
		if (digits == 0) return 0.0;
		int end = i;
		if (i < nc && (s.charAt(i) == 'e' || s.charAt(i) == 'E'))
		{
			int j = i + 1;
			if (j < nc && (s.charAt(j) == '+' || s.charAt(j) == '-')) j++;
			if (j < nc && Character.isDigit(s.charAt(j)))
			{
				while (j < nc && Character.isDigit(s.charAt(j))) j++;
				end = j;
			}
		}
		return Double.parseDouble(s.substring(start, end));
	}

	// POSIX: a numeric string is a number with optional blanks around it, and nothing else
	public static boolean looksNumeric(String s)
	{
		int nc = s.length();
		int i = 0;
		while (i < nc && isBlank(s.charAt(i))) i++;
		if (i < nc && (s.charAt(i) == '+' || s.charAt(i) == '-')) i++;
		int digits = 0;
		while (i < nc && Character.isDigit(s.charAt(i)))
		{
			i++;
			digits++;
		}
		if (i < nc && s.charAt(i) == '.')
		{
			i++;
			while (i < nc && Character.isDigit(s.charAt(i)))
			{
				i++;
				digits++;
			}
		}
		if (digits == 0) return false;
		if (i < nc && (s.charAt(i) == 'e' || s.charAt(i) == 'E'))
		{
			i++;
			if (i < nc && (s.charAt(i) == '+' || s.charAt(i) == '-')) i++;
			int expDigits = 0;
			while (i < nc && Character.isDigit(s.charAt(i)))
			{
				i++;
				expDigits++;
			}
			if (expDigits == 0) return false;
		}
		while (i < nc && isBlank(s.charAt(i))) i++;
		return i == nc;
	}

	private static boolean isBlank(char ch)
	{
		return ch == ' ' || ch == '\t' || ch == '\n' || ch == '\r' || ch == '\f' || ch == '\u000b';
	}

	// Converting to a string, as for concatenation and subscripts (CONVFMT)
	public static String toStr(EagleValue val)
	{
		return toStr(val, CONVFMT);
	}

	// print uses OFMT for numbers that are not whole; both default to "%.6g"
	public static String toStr(EagleValue val, String fmt)
	{
		notScalar(val);
		if (val == null || val instanceof AWK_Uninitialized) return "";
		if (val.isBoolean()) return val.forceBooleanValue() ? "1" : "0";
		if (val.isInteger()) return Integer.toString(val.forceIntegerValue());
		if (val.isDouble()) return numberToStr(val.forceDoubleValue(), fmt);
		return val.forceStringValue();
	}

	private static final double TWO_63 = 9223372036854775808.0;
	private static final double TWO_64 = 18446744073709551616.0;

	public static String numberToStr(double d, String fmt)
	{
		if (d == Math.rint(d) && d >= -TWO_63 && d < TWO_64)
		{
			// Whole numbers print as integers
			return new BigDecimal(d).toPlainString();
		}
		return AWK_Format.sprintf(fmt, new EagleValue[] { new EagleDouble(d) });
	}

	public static boolean getBool(EagleInterpreter interpreter, AbstractToken expr)
	{
		return isTrue(interpreter.getEagleValue(expr));
	}

	// A number is true unless zero, a string unless empty: "0" is true, a numeric string 0 is not
	public static boolean isTrue(EagleValue val)
	{
		notScalar(val);
		if (val == null || val instanceof AWK_Uninitialized) return false;
		if (val.isBoolean()) return val.forceBooleanValue();
		if (val.isInteger() || val.isDouble()) return val.forceDoubleValue() != 0.0;
		if (val instanceof AWK_StrNum) return val.forceDoubleValue() != 0.0;
		return val.forceStringValue().length() > 0;
	}

	// Numbers, numeric strings and uninitialized values compare as numbers; anything else as strings
	private static boolean comparesAsNumber(EagleValue val)
	{
		if (val == null || val instanceof AWK_Uninitialized) return true;
		if (val instanceof AWK_StrNum) return true;
		return val.isBoolean() || val.isInteger() || val.isDouble();
	}

	public static int compare(EagleValue left, EagleValue right)
	{
		if (comparesAsNumber(left) && comparesAsNumber(right))
		{
			double l = toNumber(left);
			double r = toNumber(right);
			if (l < r) return -1;
			if (l > r) return 1;
			if (l == r) return 0;
			return 2; // NaN: unordered, nothing is equal to it
		}
		int cmp = toStr(left).compareTo(toStr(right));
		return Integer.signum(cmp);
	}

	public static String subscript(EagleValue val)
	{
		return toStr(val);
	}

	// The arithmetic operators, and the assignments made from them (+= and so on)
	public static EagleValue arithmetic(String oper, EagleValue left, EagleValue right)
	{
		double l = toNumber(left);
		double r = toNumber(right);
		switch (oper)
		{
		case "+":
			return number(l + r);
		case "-":
			return number(l - r);
		case "*":
			return number(l * r);
		case "/":
			if (r == 0.0) throw new RuntimeException("division by zero");
			return number(l / r);
		case "%":
			if (r == 0.0) throw new RuntimeException("division by zero in %");
			return number(l % r); // Java's % on doubles is C's fmod
		case "^":
		case "**":
			return number(Math.pow(l, r));
		default:
			throw new RuntimeException("Unexpected arithmetic operator: " + oper);
		}
	}

	// The built-in variables that have a value before the program sets them
	public static EagleValue builtinDefault(String name)
	{
		switch (name)
		{
		case "NR":
		case "NF":
		case "FNR":
			return new EagleInteger(0);
		case "FS":
		case "OFS":
			return new EagleString(" ");
		case "RS":
		case "ORS":
			return new EagleString("\n");
		case "SUBSEP":
			return new EagleString("\034");
		case "CONVFMT":
		case "OFMT":
			return new EagleString("%.6g");
		case "FILENAME":
			return new EagleString("");
		default:
			return null;
		}
	}

	// A built-in variable as the program has set it, or its initial value
	public static String builtinStr(EagleInterpreter interpreter, String name)
	{
		EagleValue val = interpreter.findGlobalSymbol(name);
		if (val == null) val = builtinDefault(name);
		return toStr(val);
	}
}
