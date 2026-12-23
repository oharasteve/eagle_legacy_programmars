// Copyright Eagle Legacy Modernization LLC, 2010-date
// Added on the shane branch, Dec 2026: a value as C# prints it (Console.Write, string + value, $"{value}").

package com.eagle.programmar.CSharp.Values;

import java.math.BigDecimal;

import com.eagle.math.EagleArray;
import com.eagle.math.EagleValue;

public class CSharp_ValueText
{
	public static String toText(EagleValue value)
	{
		if (value == null)
		{
			return "";
		}
		if (value.isBoolean())
		{
			return value.forceBooleanValue() ? "True" : "False";
		}
		if (value.isDouble())
		{
			return doubleText(value.forceDoubleValue());
		}
		if (value.isArray())
		{
			return arrayText((EagleArray) value);
		}
		return value.forceStringValue();
	}

	// An array prints its type name
	private static String arrayText(EagleArray array)
	{
		String elementType = "System.Object";
		if (array.getArrayValue() != null && array.getArrayValue().size() > 0)
		{
			EagleValue first = array.getArrayValue().get(0);
			if (first.isString()) elementType = "System.String";
			else if (first.isInteger()) elementType = "System.Int32";
			else if (first.isDouble()) elementType = "System.Double";
			else if (first.isBoolean()) elementType = "System.Boolean";
		}
		return elementType + "[]";
	}

	// The shortest text that reads back as the same double, as .NET Core 3.0 and later print it:
	// 1 not 1.0, and E notation from 1E+17 up and from 1E-05 down
	public static String doubleText(double d)
	{
		if (Double.isNaN(d)) return "NaN";
		if (Double.isInfinite(d)) return d > 0 ? "∞" : "-∞";
		if (d == 0) return (1 / d < 0) ? "-0" : "0";

		BigDecimal big = new BigDecimal(Double.toString(Math.abs(d))).stripTrailingZeros();
		String digits = big.unscaledValue().toString();
		int exponent = digits.length() - 1 - big.scale(); // d.ddd x 10^exponent
		String sign = d < 0 ? "-" : "";

		if (exponent >= 17 || exponent < -4)
		{
			StringBuffer sb = new StringBuffer(sign);
			sb.append(digits.charAt(0));
			if (digits.length() > 1)
			{
				sb.append('.');
				sb.append(digits.substring(1));
			}
			sb.append(exponent < 0 ? "E-" : "E+");
			int abs = Math.abs(exponent);
			if (abs < 10) sb.append('0');
			sb.append(abs);
			return sb.toString();
		}
		return sign + big.toPlainString();
	}
}
