// Copyright Eagle Legacy Modernization LLC, 2010-date
// Added on the shane branch, Dec 2026: an AWK associative array.

package com.eagle.programmar.AWK.Values;

import java.util.ArrayList;
import java.util.LinkedHashMap;

import com.eagle.math.EagleHash;
import com.eagle.math.EagleValue;

// AWK subscripts are strings: a[1] and a["1"] are the same element.
// Numbers become subscripts the way they become strings (integers as integers, others by CONVFMT).
public class AWK_Array extends EagleHash
{
	private LinkedHashMap<String, EagleValue> _elements = new LinkedHashMap<String, EagleValue>();

	public EagleValue get(String key)
	{
		return _elements.get(key);
	}

	public void put(String key, EagleValue value)
	{
		_elements.put(key, value);
	}

	public boolean contains(String key)
	{
		return _elements.containsKey(key);
	}

	public void remove(String key)
	{
		_elements.remove(key);
	}

	public void clear()
	{
		_elements.clear();
	}

	public int size()
	{
		return _elements.size();
	}

	public ArrayList<String> keys()
	{
		return new ArrayList<String>(_elements.keySet());
	}

	@Override
	public void putValue(Integer key, EagleValue value)
	{
		put(key.toString(), value);
	}

	@Override
	public EagleValue getValue(Integer key)
	{
		return get(key.toString());
	}

	@Override
	public String toString()
	{
		return "array[" + _elements.size() + "]";
	}
}
