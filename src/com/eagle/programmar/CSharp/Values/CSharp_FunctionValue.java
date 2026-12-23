// Copyright Eagle Legacy Modernization LLC, 2010-date
// Added on the shane branch, Dec 2026: a method used as a value (a method group), stored and called later.

package com.eagle.programmar.CSharp.Values;

import com.eagle.math.EagleToken;
import com.eagle.programmar.CSharp.CSharp_Method;

public class CSharp_FunctionValue extends EagleToken
{
	public CSharp_FunctionValue(CSharp_Method method)
	{
		super(method);
	}

	public CSharp_Method getMethod()
	{
		return (CSharp_Method) getTokenValue();
	}

	// Like a delegate's ToString(), the delegate type
	@Override
	public String forceStringValue()
	{
		return "System.Func`" + getMethod().id.getValue();
	}
}
