// Copyright Eagle Legacy Modernization LLC, 2010-date
// Added on the shane branch, Dec 2026: a method used as a value (Class::method), stored and called later.

package com.eagle.programmar.Java.Values;

import com.eagle.math.EagleToken;
import com.eagle.programmar.Java.Java_Method;
import com.eagle.programmar.Java.Java_Method.Java_MethodType;

public class Java_MethodValue extends EagleToken
{
	public Java_MethodValue(Java_Method method)
	{
		super(method);
	}

	public Java_Method getMethod()
	{
		return (Java_Method) getTokenValue();
	}

	public String getMethodName()
	{
		return ((Java_MethodType) getMethod().typeAndName.getWhich()).methodName.getValue();
	}

	@Override
	public String forceStringValue()
	{
		return getMethodName();
	}
}
