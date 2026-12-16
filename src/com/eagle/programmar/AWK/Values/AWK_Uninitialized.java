// Copyright Eagle Legacy Modernization LLC, 2010-date
// Added on the shane branch, Dec 2026: the value of an AWK variable that was never assigned.

package com.eagle.programmar.AWK.Values;

import com.eagle.generate.TypeEnum;
import com.eagle.math.EagleValue;

// An AWK variable that was never assigned is both "" and 0. A missing function argument
// starts out this way too, and if the function uses it as an array, the array is created
// here, so a caller that passed the same untyped variable sees it.
public class AWK_Uninitialized extends EagleValue
{
	private AWK_Array _array = null;

	public AWK_Array asArray()
	{
		if (_array == null) _array = new AWK_Array();
		return _array;
	}

	public AWK_Array getArray()
	{
		return _array;
	}

	@Override
	public boolean forceBooleanValue()
	{
		return false;
	}

	@Override
	public int forceIntegerValue()
	{
		return 0;
	}

	@Override
	public double forceDoubleValue()
	{
		return 0.0;
	}

	@Override
	public String forceStringValue()
	{
		return "";
	}

	@Override
	public TypeEnum getType()
	{
		return TypeEnum.VOID;
	}

	@Override
	public String toString()
	{
		return "";
	}
}
