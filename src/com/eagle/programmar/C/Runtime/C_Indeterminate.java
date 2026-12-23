// Copyright Eagle Legacy Modernization LLC, 2010-date
// Added on the shane branch, Dec 2026: a local variable declared without a value.

package com.eagle.programmar.C.Runtime;

import com.eagle.generate.TypeEnum;
import com.eagle.math.EagleValue;

// Reading it is undefined in C, so the interpreter stops rather than inventing a value.
public class C_Indeterminate extends EagleValue
{
	private String _name;

	public C_Indeterminate(String name)
	{
		_name = name;
	}

	public RuntimeException error()
	{
		return new RuntimeException("Reading " + _name + " before it was given a value: undefined in C");
	}

	@Override
	public boolean forceBooleanValue()
	{
		throw error();
	}

	@Override
	public int forceIntegerValue()
	{
		throw error();
	}

	@Override
	public double forceDoubleValue()
	{
		throw error();
	}

	@Override
	public String forceStringValue()
	{
		throw error();
	}

	@Override
	public TypeEnum getType()
	{
		return TypeEnum.OTHER;
	}

	@Override
	public String toString()
	{
		return "(indeterminate " + _name + ")";
	}
}
