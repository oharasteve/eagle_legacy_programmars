// Copyright Eagle Legacy Modernization LLC, 2010-date
// Added on the shane branch, Dec 2026: the value of a Go struct, its fields by name in declared order.

package com.eagle.programmar.Go.Values;

import java.util.Collection;
import java.util.LinkedHashMap;

import com.eagle.generate.TypeEnum;
import com.eagle.math.EagleValue;

public class Go_StructValue extends EagleValue
{
	private LinkedHashMap<String, EagleValue> _fields = new LinkedHashMap<String, EagleValue>();

	public void setField(String name, EagleValue value)
	{
		_fields.put(name, value);
	}

	public Collection<EagleValue> getFields()
	{
		return _fields.values();
	}

	public boolean hasField(String name)
	{
		return _fields.containsKey(name);
	}

	public EagleValue getField(String name)
	{
		if (!_fields.containsKey(name))
		{
			throw new RuntimeException("Struct has no field named " + name);
		}
		return _fields.get(name);
	}

	@Override
	public TypeEnum getType()
	{
		return TypeEnum.OTHER;
	}

	// Like fmt's %v: {field1 field2 ...}
	@Override
	public String forceStringValue()
	{
		StringBuffer sb = new StringBuffer("{");
		String sep = "";
		for (EagleValue value : _fields.values())
		{
			sb.append(sep);
			sb.append(value.forceStringValue());
			sep = " ";
		}
		sb.append("}");
		return sb.toString();
	}

	@Override
	public String toString()
	{
		return forceStringValue();
	}
}
