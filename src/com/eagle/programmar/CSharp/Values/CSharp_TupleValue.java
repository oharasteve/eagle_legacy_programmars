// Copyright Eagle Legacy Modernization LLC, 2010-date
// Added on the shane branch, Dec 2026: the value of a C# tuple, (a, b, ...), its elements in order.

package com.eagle.programmar.CSharp.Values;

import java.util.ArrayList;

import com.eagle.generate.TypeEnum;
import com.eagle.math.EagleValue;

public class CSharp_TupleValue extends EagleValue
{
	private ArrayList<EagleValue> _elements = new ArrayList<EagleValue>();

	public void addElement(EagleValue value)
	{
		_elements.add(value);
	}

	public int size()
	{
		return _elements.size();
	}

	public EagleValue getElement(int index)
	{
		return _elements.get(index);
	}

	@Override
	public TypeEnum getType()
	{
		return TypeEnum.OTHER;
	}

	// Like ValueTuple.ToString(): (1, abc)
	@Override
	public String forceStringValue()
	{
		StringBuffer sb = new StringBuffer("(");
		String sep = "";
		for (EagleValue value : _elements)
		{
			sb.append(sep);
			sb.append(CSharp_ValueText.toText(value));
			sep = ", ";
		}
		sb.append(")");
		return sb.toString();
	}

	@Override
	public String toString()
	{
		return forceStringValue();
	}
}
