// Copyright Eagle Legacy Modernization LLC, 2010-date
// Added on the shane branch, Dec 2026: a function used as a value (stored in a tuple, passed, called later).

package com.eagle.programmar.Python.Values;

import com.eagle.math.EagleToken;
import com.eagle.programmar.Python.Statements.Python_Function;
import com.eagle.programmar.Python.Symbols.Python_Function_Definition;

public class Python_FunctionValue extends EagleToken
{
	public Python_FunctionValue(Python_Function function)
	{
		super(function);
	}

	public Python_Function getFunction()
	{
		return (Python_Function) getTokenValue();
	}

	@Override
	public String forceStringValue()
	{
		Python_Function_Definition id = (Python_Function_Definition) getFunction().fnName.getWhich();
		return "<function " + id.getValue() + ">";
	}
}
