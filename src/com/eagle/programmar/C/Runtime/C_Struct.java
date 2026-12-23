// Copyright Eagle Legacy Modernization LLC, 2010-date
// Added on the shane branch, Dec 2026: a struct value, its fields by name.

package com.eagle.programmar.C.Runtime;

import java.util.LinkedHashMap;
import java.util.Map.Entry;

import com.eagle.generate.TypeEnum;
import com.eagle.math.EagleValue;
import com.eagle.programmar.C.Types.C_TypeStruct.C_StructBody;

public class C_Struct extends EagleValue
{
	private C_StructBody _body;
	private LinkedHashMap<String, EagleValue> _fields = new LinkedHashMap<String, EagleValue>();

	public C_Struct(C_StructBody body)
	{
		_body = body;
	}

	public C_StructBody getBody()
	{
		return _body;
	}

	public void define(String name, EagleValue value)
	{
		_fields.put(name, value);
	}

	public EagleValue get(String name)
	{
		if (!_fields.containsKey(name))
		{
			throw new RuntimeException("The struct has no field named " + name);
		}
		return _fields.get(name);
	}

	public void set(String name, EagleValue value)
	{
		if (!_fields.containsKey(name))
		{
			throw new RuntimeException("The struct has no field named " + name);
		}
		_fields.put(name, value);
	}

	// Struct assignment copies every field (arrays inside it too)
	public C_Struct copyStruct()
	{
		C_Struct copy = new C_Struct(_body);
		for (Entry<String, EagleValue> entry : _fields.entrySet())
		{
			copy._fields.put(entry.getKey(), C_Runtime.copyAggregate(entry.getValue()));
		}
		return copy;
	}

	@Override
	public TypeEnum getType()
	{
		return TypeEnum.OTHER;
	}

	@Override
	public String toString()
	{
		return "struct" + _fields.keySet();
	}
}
