// Copyright Eagle Legacy Modernization LLC, 2010-date
// Added on the shane branch, Dec 2026: a string from input or split() that looks like a number.

package com.eagle.programmar.AWK.Values;

import com.eagle.math.EagleString;

// POSIX calls this a "numeric string": it came from outside the program (a field, getline,
// split()) and looks like a number, so it compares as a number but prints as it was read.
public class AWK_StrNum extends EagleString
{
	public AWK_StrNum(String s)
	{
		super(s);
	}

	@Override
	public double forceDoubleValue()
	{
		return AWK_Value.toNumber(forceStringValue());
	}

	@Override
	public int forceIntegerValue()
	{
		return (int) forceDoubleValue();
	}

	@Override
	public boolean forceBooleanValue()
	{
		return forceDoubleValue() != 0.0;
	}
}
