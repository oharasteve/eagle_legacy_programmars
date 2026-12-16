// Copyright Eagle Legacy Modernization LLC, 2010-date
// Added on the shane branch, Dec 2026: printf formats as the C library reads them.

package com.eagle.programmar.C.Runtime;

import java.util.ArrayList;
import java.util.List;

import com.eagle.generate.TypeEnum;
import com.eagle.math.EagleValue;

// %[flags][width][.precision][length]conversion with flags -+ #0, * for width and precision,
// the length modifiers hh h l ll z j t L, and the conversions d i u o x X c s f F e E g G %.
// A conversion C does not define (as in "5 % 3)") is copied as it stands, as glibc prints it.
public class C_Format
{
	private List<EagleValue> _args;
	private int _next = 0;
	private ArrayList<TypeEnum> _types = new ArrayList<TypeEnum>();

	private C_Format(List<EagleValue> args)
	{
		_args = args;
	}

	// The types of the arguments the format used, in order, for the runtime profile
	public static String format(String fmt, List<EagleValue> args, ArrayList<TypeEnum> typesOut)
	{
		C_Format f = new C_Format(args);
		String result = f.run(fmt);
		if (f._next < args.size())
		{
			// More arguments than conversions is allowed in C; they are evaluated and ignored
			for (int i = f._next; i < args.size(); i++) f._types.add(args.get(i).getType());
		}
		if (typesOut != null) typesOut.addAll(f._types);
		return result;
	}

	private EagleValue nextArg(String spec)
	{
		if (_next >= _args.size())
		{
			throw new RuntimeException("printf format " + spec + " has no argument left: undefined in C");
		}
		EagleValue value = _args.get(_next++);
		if (value instanceof C_Indeterminate) throw ((C_Indeterminate) value).error();
		_types.add(value.getType());
		return value;
	}

	private String run(String fmt)
	{
		StringBuffer sb = new StringBuffer();
		int n = fmt.length();
		int i = 0;
		while (i < n)
		{
			char ch = fmt.charAt(i);
			if (ch != '%')
			{
				sb.append(ch);
				i++;
				continue;
			}
			int start = i;
			i++;
			if (i < n && fmt.charAt(i) == '%')
			{
				sb.append('%');
				i++;
				continue;
			}

			// Flags
			boolean left = false, plus = false, space = false, alt = false, zero = false;
			while (i < n && "-+ #0".indexOf(fmt.charAt(i)) >= 0)
			{
				switch (fmt.charAt(i))
				{
				case '-': left = true; break;
				case '+': plus = true; break;
				case ' ': space = true; break;
				case '#': alt = true; break;
				case '0': zero = true; break;
				}
				i++;
			}

			// Width
			int width = -1;
			if (i < n && fmt.charAt(i) == '*')
			{
				width = intArg(nextArg("*"));
				if (width < 0)
				{
					left = true;
					width = -width;
				}
				i++;
			}
			else
			{
				int w = 0;
				boolean any = false;
				while (i < n && Character.isDigit(fmt.charAt(i)))
				{
					w = w * 10 + (fmt.charAt(i) - '0');
					any = true;
					i++;
				}
				if (any) width = w;
			}

			// Precision
			int precision = -1;
			if (i < n && fmt.charAt(i) == '.')
			{
				i++;
				if (i < n && fmt.charAt(i) == '*')
				{
					precision = intArg(nextArg(".*"));
					if (precision < 0) precision = -1; // A negative precision is taken as if omitted
					i++;
				}
				else
				{
					int p = 0;
					while (i < n && Character.isDigit(fmt.charAt(i)))
					{
						p = p * 10 + (fmt.charAt(i) - '0');
						i++;
					}
					precision = p;
				}
			}

			// Length
			String length = "";
			while (i < n && "hlzjtLq".indexOf(fmt.charAt(i)) >= 0)
			{
				length += fmt.charAt(i);
				i++;
			}

			if (i >= n)
			{
				sb.append(fmt.substring(start));
				break;
			}
			char conv = fmt.charAt(i);
			i++;
			String spec = fmt.substring(start, i);
			String body;
			switch (conv)
			{
			case 'd':
			case 'i':
				body = signedInt(nextArg(spec), length, spec, precision, plus, space);
				break;
			case 'u':
				body = digits(unsignedArg(nextArg(spec), length, spec), 10, precision);
				break;
			case 'o':
				body = digits(unsignedArg(nextArg(spec), length, spec), 8, precision);
				if (alt && !body.startsWith("0")) body = "0" + body;
				break;
			case 'x':
			case 'X':
			{
				long v = unsignedArg(nextArg(spec), length, spec);
				body = digits(v, 16, precision);
				if (alt && v != 0) body = "0x" + body;
				if (conv == 'X') body = body.toUpperCase();
				break;
			}
			case 'c':
				body = Character.toString((char) (intArg(nextArg(spec)) & 0xFF));
				zero = false;
				break;
			case 's':
				body = stringArg(nextArg(spec), precision, spec);
				zero = false;
				break;
			case 'f':
			case 'F':
			case 'e':
			case 'E':
			case 'g':
			case 'G':
				body = floating(doubleArg(nextArg(spec), spec), conv, precision, plus, space, alt);
				break;
			default:
				// Not a conversion C defines: glibc prints it as it stands
				sb.append(spec);
				continue;
			}

			// Pad to the width
			if (width > body.length())
			{
				int pad = width - body.length();
				if (left)
				{
					sb.append(body);
					for (int k = 0; k < pad; k++) sb.append(' ');
				}
				else if (zero && precision < 0 || zero && "fFeEgG".indexOf(conv) >= 0)
				{
					int signLen = 0;
					if (body.startsWith("-") || body.startsWith("+") || body.startsWith(" ")) signLen = 1;
					if (body.startsWith("0x") || body.startsWith("0X")) signLen = 2;
					sb.append(body, 0, signLen);
					for (int k = 0; k < pad; k++) sb.append('0');
					sb.append(body.substring(signLen));
				}
				else
				{
					for (int k = 0; k < pad; k++) sb.append(' ');
					sb.append(body);
				}
			}
			else
			{
				sb.append(body);
			}
		}
		return sb.toString();
	}

	private static int intArg(EagleValue value)
	{
		if (value.isDouble())
		{
			throw new RuntimeException("printf was given a double where it reads an int: undefined in C");
		}
		if (value.isBoolean()) return value.forceBooleanValue() ? 1 : 0;
		if (!value.isInteger())
		{
			throw new RuntimeException("printf was given " + value.getType() + " where it reads an integer: undefined in C");
		}
		return value.forceIntegerValue();
	}

	private static String signedInt(EagleValue value, String length, String spec, int precision,
			boolean plus, boolean space)
	{
		long v = intArg(value);
		if (length.equals("hh")) v = (byte) v;
		else if (length.equals("h")) v = (short) v;
		String body = digits(Math.abs(v), 10, precision);
		if (v < 0) return "-" + body;
		if (plus) return "+" + body;
		if (space) return " " + body;
		return body;
	}

	private static long unsignedArg(EagleValue value, String length, String spec)
	{
		long v = intArg(value);
		switch (length)
		{
		case "hh":
			return v & 0xFFL;
		case "h":
			return v & 0xFFFFL;
		case "":
			return v & 0xFFFFFFFFL;
		default:
			// l, ll, z, j, t: 64 bits; the engine's integers are 32-bit, so a negative one is
			// what C would print for that 64-bit value
			if (v < 0)
			{
				return v; // Shown below as the unsigned 64-bit value
			}
			return v;
		}
	}

	private static String digits(long v, int radix, int precision)
	{
		String s = (v < 0) ? Long.toUnsignedString(v, radix) : Long.toString(v, radix);
		if (precision == 0 && v == 0) return "";
		while (precision > s.length()) s = "0" + s;
		return s;
	}

	private static String stringArg(EagleValue value, int precision, String spec)
	{
		if (value instanceof C_CharPointer)
		{
			C_CharPointer ptr = (C_CharPointer) value;
			if (ptr.isNull()) throw new RuntimeException("printf " + spec + " was given a null pointer: undefined in C");
			return ptr.readString(precision);
		}
		if (!value.isString())
		{
			throw new RuntimeException("printf " + spec + " was given " + value.getType() + ", not a string: undefined in C");
		}
		String s = value.forceStringValue();
		if (precision >= 0 && s.length() > precision) s = s.substring(0, precision);
		return s;
	}

	private static double doubleArg(EagleValue value, String spec)
	{
		if (!value.isDouble())
		{
			throw new RuntimeException("printf " + spec + " was given " + value.getType() + ", not a double: undefined in C");
		}
		return value.forceDoubleValue();
	}

	private static String floating(double v, char conv, int precision, boolean plus, boolean space, boolean alt)
	{
		if (precision < 0) precision = 6;
		String body;
		if (Double.isNaN(v))
		{
			body = "nan";
		}
		else if (Double.isInfinite(v))
		{
			body = v > 0 ? "inf" : "-inf";
		}
		else
		{
			switch (Character.toLowerCase(conv))
			{
			case 'f':
				body = String.format(java.util.Locale.ROOT, "%." + precision + "f", v);
				break;
			case 'e':
				body = exponent(String.format(java.util.Locale.ROOT, "%." + precision + "e", v));
				break;
			default:
				body = general(v, precision, alt);
				break;
			}
		}
		if (Character.isUpperCase(conv)) body = body.toUpperCase();
		if (!body.startsWith("-"))
		{
			if (plus) body = "+" + body;
			else if (space) body = " " + body;
		}
		return body;
	}

	// Java writes e+5 where C writes e+05
	private static String exponent(String s)
	{
		int e = s.indexOf('e');
		if (e < 0) return s;
		String mant = s.substring(0, e + 2);
		String exp = s.substring(e + 2);
		while (exp.length() < 2) exp = "0" + exp;
		return mant + exp;
	}

	// %g: %e when the exponent is < -4 or >= the precision, else %f; trailing zeros removed
	private static String general(double v, int precision, boolean alt)
	{
		if (precision == 0) precision = 1;
		if (v == 0) return alt ? String.format(java.util.Locale.ROOT, "%." + (precision - 1) + "f", v) : (1 / v < 0 ? "-0" : "0");
		String e = String.format(java.util.Locale.ROOT, "%." + (precision - 1) + "e", v);
		int x = Integer.parseInt(e.substring(e.indexOf('e') + 1));
		String body;
		if (x < -4 || x >= precision)
		{
			body = exponent(e);
			if (!alt)
			{
				int ePos = body.indexOf('e');
				body = stripZeros(body.substring(0, ePos)) + body.substring(ePos);
			}
		}
		else
		{
			body = String.format(java.util.Locale.ROOT, "%." + (precision - 1 - x) + "f", v);
			if (!alt) body = stripZeros(body);
		}
		return body;
	}

	private static String stripZeros(String s)
	{
		if (s.indexOf('.') < 0) return s;
		int end = s.length();
		while (end > 0 && s.charAt(end - 1) == '0') end--;
		if (end > 0 && s.charAt(end - 1) == '.') end--;
		return s.substring(0, end);
	}
}
