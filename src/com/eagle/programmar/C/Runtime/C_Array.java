// Copyright Eagle Legacy Modernization LLC, 2010-date
// Added on the shane branch, Dec 2026: an array of anything but char, or a pointer to one.

package com.eagle.programmar.C.Runtime;

import java.util.ArrayList;

import com.eagle.math.EagleArray;
import com.eagle.math.EagleValue;

// The elements are shared between the array and every pointer to it.
public class C_Array extends EagleArray
{
	private C_TypeInfo _elementType;	// may be null when nothing declared it
	private boolean _isArray;			// the array itself, not a pointer to its first element
	private int _offset = 0;			// a pointer to element _offset

	public C_Array(ArrayList<EagleValue> values, C_TypeInfo elementType, boolean isArray)
	{
		setValues(values);
		_elementType = elementType;
		_isArray = isArray;
	}

	private C_Array(ArrayList<EagleValue> values, C_TypeInfo elementType, int offset)
	{
		this(values, elementType, false);
		_offset = offset;
	}

	// p + n: C allows pointing anywhere in the array and just past its end
	public C_Array plus(int delta)
	{
		int offset = _offset + delta;
		if (offset < 0 || offset > getArrayValue().size())
		{
			throw new RuntimeException("Pointer moved to element " + offset + " of an array of " + getArrayValue().size()
					+ ": undefined in C");
		}
		return new C_Array(getArrayValue(), _elementType, offset);
	}

	public boolean sameArray(C_Array other)
	{
		return getArrayValue() == other.getArrayValue();
	}

	// p - q, in elements; both must point into the same array
	public int offsetFrom(C_Array other)
	{
		if (!sameArray(other)) throw new RuntimeException("Subtracting pointers into different arrays: undefined in C");
		return _offset - other._offset;
	}

	public boolean samePointer(C_Array other)
	{
		return sameArray(other) && _offset == other._offset;
	}

	public int getOffset()
	{
		return _offset;
	}

	public boolean isArrayItself()
	{
		return _isArray;
	}

	public C_TypeInfo getElementType()
	{
		return _elementType;
	}

	// The elements from where this points to the end
	public int length()
	{
		return getArrayValue().size() - _offset;
	}

	public C_Array decay()
	{
		if (!_isArray) return this;
		return new C_Array(getArrayValue(), _elementType, false);
	}

	public EagleValue get(int index)
	{
		if (index < 0 || index >= length())
		{
			throw new RuntimeException("Index " + index + " is outside the array of " + length()
					+ " elements: undefined in C");
		}
		return getArrayValue().get(_offset + index);
	}

	public void set(int index, EagleValue value)
	{
		if (index < 0 || index >= length())
		{
			throw new RuntimeException("Index " + index + " is outside the array of " + length()
					+ " elements: undefined in C");
		}
		getArrayValue().set(_offset + index, value);
	}

	public C_Array copyArray()
	{
		ArrayList<EagleValue> copy = new ArrayList<EagleValue>();
		for (int i = _offset; i < getArrayValue().size(); i++) copy.add(C_Runtime.copyAggregate(getArrayValue().get(i)));
		return new C_Array(copy, _elementType, true);
	}

	public int sizeOf()
	{
		if (!_isArray) return C_TypeInfo.POINTER_SIZE;
		if (length() == 0) return 0;
		if (_elementType != null) return length() * _elementType.sizeOf();
		return length() * C_Runtime.sizeOfValue(get(0));
	}
}
