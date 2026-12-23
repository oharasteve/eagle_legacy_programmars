// Copyright Eagle Legacy Modernization LLC, 2010-date
// Added on the shane branch, Dec 2026: &object for an object that is not a char, such as a struct.

package com.eagle.programmar.C.Runtime;

import com.eagle.generate.TypeEnum;
import com.eagle.math.EagleValue;

public class C_Address extends EagleValue
{
	private C_Runtime.C_Lvalue _target;

	public C_Address(C_Runtime.C_Lvalue target)
	{
		_target = target;
	}

	public C_Runtime.C_Lvalue getTarget()
	{
		return _target;
	}

	public boolean samePointer(C_Address other)
	{
		return _target.sameObject(other._target);
	}

	@Override
	public boolean forceBooleanValue()
	{
		return true; // Never the null pointer
	}

	@Override
	public TypeEnum getType()
	{
		return TypeEnum.OTHER;
	}

	@Override
	public String toString()
	{
		return "&" + _target;
	}
}
