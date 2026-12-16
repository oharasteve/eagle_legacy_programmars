// Copyright Eagle Legacy Modernization LLC, 2010-date
// Added on the shane branch, Dec 2026: a function used as a value (a function pointer).

package com.eagle.programmar.C.Runtime;

import com.eagle.generate.TypeEnum;
import com.eagle.math.EagleValue;
import com.eagle.programmar.C.C_Function;

public class C_FunctionValue extends EagleValue
{
	private C_Function _function;
	private String _name;

	public C_FunctionValue(String name, C_Function function)
	{
		_name = name;
		_function = function;
	}

	public C_Function getFunction()
	{
		return _function;
	}

	public String getName()
	{
		return _name;
	}

	@Override
	public boolean forceBooleanValue()
	{
		return true;
	}

	@Override
	public TypeEnum getType()
	{
		return TypeEnum.OTHER;
	}

	@Override
	public String toString()
	{
		return _name;
	}
}
