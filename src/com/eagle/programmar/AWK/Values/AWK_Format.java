// Copyright Eagle Legacy Modernization LLC, 2010-date
// Added on the shane branch, Dec 2026: printf and sprintf formats, as C's printf formats them.

package com.eagle.programmar.AWK.Values;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.math.MathContext;
import java.math.RoundingMode;

import com.eagle.math.EagleValue;

// Java's String.format rounds half up from the shortest decimal and does not strip %g zeros;
// C rounds the exact binary value half to even. Numbers are formatted here from BigDecimal.
public class AWK_Format
{
	public static String sprintf(String fmt, EagleValue[] args)
	{
		StringBuilder sb = new StringBuilder();
		int argNum = 0;
		int nc = fmt.length();
		int i = 0;
		while (i < nc)
		{
			char ch = fmt.charAt(i);
			if (ch != '%')
			{
				sb.append(ch);
				i++;
				continue;
			}
			int specStart = i;
			i++;
			if (i >= nc)
			{
				sb.append('%');
				break;
			}

			// Flags
			boolean left = false, plus = false, space = false, alt = false, zero = false;
			while (i < nc && "-+ #0".indexOf(fmt.charAt(i)) >= 0)
			{
				switch (fmt.charAt(i))
				{
				case '-':
					left = true;
					break;
				case '+':
					plus = true;
					break;
				case ' ':
					space = true;
					break;
				case '#':
					alt = true;
					break;
				default:
					zero = true;
					break;
				}
				i++;
			}

			// Width
			int width = 0;
			if (i < nc && fmt.charAt(i) == '*')
			{
				width = (int) AWK_Value.toNumber(nextArg(args, argNum++, fmt));
				if (width < 0)
				{
					left = true;
					width = -width;
				}
				i++;
			}
			else
			{
				while (i < nc && Character.isDigit(fmt.charAt(i)))
				{
					width = width * 10 + (fmt.charAt(i) - '0');
					i++;
				}
			}

			// Precision
			int precision = -1;
			if (i < nc && fmt.charAt(i) == '.')
			{
				i++;
				precision = 0;
				if (i < nc && fmt.charAt(i) == '*')
				{
					precision = (int) AWK_Value.toNumber(nextArg(args, argNum++, fmt));
					if (precision < 0) precision = -1;
					i++;
				}
				else
				{
					while (i < nc && Character.isDigit(fmt.charAt(i)))
					{
						precision = precision * 10 + (fmt.charAt(i) - '0');
						i++;
					}
				}
			}

			// Length modifiers mean nothing in AWK
			while (i < nc && "hlLqjzt".indexOf(fmt.charAt(i)) >= 0) i++;
			if (i >= nc)
			{
				sb.append(fmt.substring(specStart));
				break;
			}

			char conv = fmt.charAt(i);
			i++;
			String body;
			boolean numeric = true;
			switch (conv)
			{
			case '%':
				sb.append('%');
				continue;
			case 'd':
			case 'i':
				body = formatInteger(AWK_Value.toNumber(nextArg(args, argNum++, fmt)), precision, plus, space);
				if (precision >= 0) zero = false;
				break;
			case 'o':
			case 'u':
			case 'x':
			case 'X':
				body = formatUnsigned(AWK_Value.toNumber(nextArg(args, argNum++, fmt)), conv, precision, alt);
				if (precision >= 0) zero = false;
				break;
			case 'e':
			case 'E':
			case 'f':
			case 'F':
			case 'g':
			case 'G':
				body = formatDouble(AWK_Value.toNumber(nextArg(args, argNum++, fmt)), conv, precision, plus, space,
						alt);
				break;
			case 'c':
			{
				numeric = false;
				EagleValue arg = nextArg(args, argNum++, fmt);
				if (arg.isInteger() || arg.isDouble() || arg.isBoolean())
				{
					int code = (int) AWK_Value.toNumber(arg);
					body = String.valueOf((char) (code & 0xFF));
				}
				else
				{
					String s = AWK_Value.toStr(arg);
					body = s.length() > 0 ? s.substring(0, 1) : "";
				}
				break;
			}
			case 's':
			{
				numeric = false;
				String s = AWK_Value.toStr(nextArg(args, argNum++, fmt));
				if (precision >= 0 && precision < s.length()) s = s.substring(0, precision);
				body = s;
				break;
			}
			default:
				// Not a conversion C knows: printed as it was written
				sb.append(fmt, specStart, i);
				continue;
			}
			sb.append(pad(body, width, left, zero && numeric));
		}
		return sb.toString();
	}

	private static EagleValue nextArg(EagleValue[] args, int argNum, String fmt)
	{
		if (argNum >= args.length)
		{
			throw new RuntimeException("not enough arguments passed to printf(\"" + fmt + "\")");
		}
		return args[argNum];
	}

	private static String pad(String body, int width, boolean left, boolean zero)
	{
		int len = body.length();
		if (len >= width) return body;
		StringBuilder sb = new StringBuilder();
		if (left)
		{
			sb.append(body);
			for (int i = len; i < width; i++) sb.append(' ');
			return sb.toString();
		}
		if (zero && !body.endsWith("inf") && !body.endsWith("nan"))
		{
			// Zeros go after the sign and any 0x prefix
			int prefix = 0;
			if (body.startsWith("-") || body.startsWith("+") || body.startsWith(" ")) prefix = 1;
			if (body.startsWith("0x", prefix) || body.startsWith("0X", prefix)) prefix += 2;
			sb.append(body, 0, prefix);
			for (int i = len; i < width; i++) sb.append('0');
			sb.append(body.substring(prefix));
			return sb.toString();
		}
		for (int i = len; i < width; i++) sb.append(' ');
		sb.append(body);
		return sb.toString();
	}

	private static String sign(boolean negative, boolean plus, boolean space)
	{
		if (negative) return "-";
		if (plus) return "+";
		if (space) return " ";
		return "";
	}

	private static BigInteger truncate(double d)
	{
		if (Double.isNaN(d) || Double.isInfinite(d)) return null;
		return new BigDecimal(d).toBigInteger();
	}

	private static String formatInteger(double d, int precision, boolean plus, boolean space)
	{
		BigInteger n = truncate(d);
		if (n == null) return formatSpecial(d, plus, space, false);
		String digits = n.abs().toString();
		if (precision == 0 && n.signum() == 0) digits = "";
		while (digits.length() < precision) digits = "0" + digits;
		return sign(n.signum() < 0, plus, space) + digits;
	}

	private static String formatUnsigned(double d, char conv, int precision, boolean alt)
	{
		BigInteger n = truncate(d);
		if (n == null) return formatSpecial(d, false, false, false);
		if (n.signum() < 0) n = n.add(BigInteger.ONE.shiftLeft(64)); // As C sees a negative unsigned long
		String digits;
		switch (conv)
		{
		case 'o':
			digits = n.toString(8);
			break;
		case 'x':
			digits = n.toString(16);
			break;
		case 'X':
			digits = n.toString(16).toUpperCase();
			break;
		default:
			digits = n.toString();
			break;
		}
		if (precision == 0 && n.signum() == 0) digits = "";
		while (digits.length() < precision) digits = "0" + digits;
		if (alt)
		{
			if (conv == 'o' && !digits.startsWith("0")) digits = "0" + digits;
			if (conv == 'x' && n.signum() != 0) digits = "0x" + digits;
			if (conv == 'X' && n.signum() != 0) digits = "0X" + digits;
		}
		return digits;
	}

	private static String formatSpecial(double d, boolean plus, boolean space, boolean upper)
	{
		String s;
		if (Double.isNaN(d))
		{
			s = sign(Double.doubleToRawLongBits(d) < 0, plus, space) + "nan";
		}
		else
		{
			s = sign(d < 0, plus, space) + "inf";
		}
		return upper ? s.toUpperCase() : s;
	}

	private static String formatDouble(double d, char conv, int precision, boolean plus, boolean space, boolean alt)
	{
		boolean upper = Character.isUpperCase(conv);
		if (Double.isNaN(d) || Double.isInfinite(d)) return formatSpecial(d, plus, space, upper);
		boolean negative = d < 0 || (d == 0.0 && 1.0 / d < 0);
		BigDecimal abs = new BigDecimal(Math.abs(d));
		int prec = (precision < 0) ? 6 : precision;
		String body;
		switch (Character.toLowerCase(conv))
		{
		case 'f':
			body = fixed(abs, prec, alt);
			break;
		case 'e':
			body = exponent(abs, prec, alt, upper);
			break;
		default:
			body = general(abs, prec, alt, upper);
			break;
		}
		return sign(negative, plus, space) + body;
	}

	private static String fixed(BigDecimal abs, int prec, boolean alt)
	{
		String s = abs.setScale(prec, RoundingMode.HALF_EVEN).toPlainString();
		if (alt && prec == 0) s = s + ".";
		return s;
	}

	// The decimal exponent of abs once rounded to the given number of significant digits
	private static int exponentOf(BigDecimal abs, int sigDigits)
	{
		if (abs.signum() == 0) return 0;
		BigDecimal rounded = abs.round(new MathContext(sigDigits, RoundingMode.HALF_EVEN));
		return rounded.precision() - rounded.scale() - 1;
	}

	private static String exponent(BigDecimal abs, int prec, boolean alt, boolean upper)
	{
		int exp = exponentOf(abs, prec + 1);
		BigDecimal mantissa = abs.movePointLeft(exp).setScale(prec, RoundingMode.HALF_EVEN);
		if (mantissa.compareTo(BigDecimal.TEN) >= 0)
		{
			// Rounding carried into another digit
			exp++;
			mantissa = abs.movePointLeft(exp).setScale(prec, RoundingMode.HALF_EVEN);
		}
		String m = mantissa.toPlainString();
		if (alt && prec == 0) m = m + ".";
		String e = Integer.toString(Math.abs(exp));
		if (e.length() < 2) e = "0" + e;
		return m + (upper ? "E" : "e") + (exp < 0 ? "-" : "+") + e;
	}

	private static String general(BigDecimal abs, int prec0, boolean alt, boolean upper)
	{
		int prec = (prec0 == 0) ? 1 : prec0;
		int exp = exponentOf(abs, prec);
		String s;
		if (exp < -4 || exp >= prec)
		{
			s = exponent(abs, prec - 1, alt, upper);
			if (!alt)
			{
				int ePos = s.indexOf(upper ? 'E' : 'e');
				s = stripZeros(s.substring(0, ePos)) + s.substring(ePos);
			}
		}
		else
		{
			s = fixed(abs, prec - 1 - exp, alt);
			if (!alt) s = stripZeros(s);
		}
		return s;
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
