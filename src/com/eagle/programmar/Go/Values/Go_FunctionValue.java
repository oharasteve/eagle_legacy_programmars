// Copyright Eagle Legacy Modernization LLC, 2010-date
// Added on the shane branch, Dec 2026: a function used as a value (passed, stored in a struct field, called later).

package com.eagle.programmar.Go.Values;

import com.eagle.math.EagleToken;
import com.eagle.programmar.Go.Statements.Go_Function;

public class Go_FunctionValue extends EagleToken
{
	public Go_FunctionValue(Go_Function function)
	{
		super(function);
	}

	public Go_Function getFunction()
	{
		return (Go_Function) getTokenValue();
	}

	@Override
	public String forceStringValue()
	{
		return getFunction().id.getValue();
	}
}
