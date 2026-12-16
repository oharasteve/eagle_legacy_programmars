// Copyright Eagle Legacy Modernization LLC, 2010-date
// Added on the shane branch, Dec 2026: a char array, or a pointer into one, as C means it.

package com.eagle.programmar.C.Runtime;

import com.eagle.math.EagleString;

// The chars are shared: a buffer written through a pointer in one function is seen by
// every other pointer into the same array. A string ends at its NUL. The value is still
// a string to the rest of the engine (and to the runtime profile), read up to the NUL.
public class C_CharPointer extends EagleString
{
	private char[] _chars;			// null is the null pointer
	private boolean[] _written;		// false while a char is indeterminate (a local never written)
	private boolean _readOnly;		// a string literal
	private int _offset;
	private boolean _isArray;		// the array itself (sizeof is its length), not a pointer into it

	private C_CharPointer(char[] chars, boolean[] written, boolean readOnly, int offset, boolean isArray)
	{
		super("");
		_chars = chars;
		_written = written;
		_readOnly = readOnly;
		_offset = offset;
		_isArray = isArray;
	}

	public static final C_CharPointer NULL = new C_CharPointer(null, null, false, 0, false);

	// char buf[size]; zeroed when static or global, indeterminate when local
	public static C_CharPointer newArray(int size, boolean zeroed)
	{
		if (size <= 0) throw new RuntimeException("A char array needs a positive size, not " + size);
		boolean[] written = new boolean[size];
		if (zeroed) java.util.Arrays.fill(written, true);
		return new C_CharPointer(new char[size], written, false, 0, true);
	}

	// A string literal: its own read-only array with the NUL at the end
	public static C_CharPointer literal(String s)
	{
		C_CharPointer ptr = newArray(s.length() + 1, true);
		ptr.store(0, s, -1);
		ptr._readOnly = true;
		ptr._isArray = false;
		return ptr;
	}

	// char name[size] = "text": an array of its own initialized from the literal
	public static C_CharPointer arrayFrom(String s, int size)
	{
		int n = (size > 0) ? size : s.length() + 1;
		if (s.length() > n)
		{
			throw new RuntimeException("Initializer string \"" + s + "\" is longer than char[" + n + "]");
		}
		C_CharPointer ptr = newArray(n, true);
		for (int i = 0; i < s.length(); i++) ptr._chars[i] = s.charAt(i);
		return ptr;
	}

	public boolean isNull()
	{
		return _chars == null;
	}

	public boolean isArray()
	{
		return _isArray;
	}

	// An array used as a value becomes a pointer to its first char
	public C_CharPointer decay()
	{
		if (!_isArray) return this;
		return new C_CharPointer(_chars, _written, _readOnly, _offset, false);
	}

	public C_CharPointer copyArray()
	{
		C_CharPointer copy = new C_CharPointer(_chars.clone(), _written.clone(), false, 0, true);
		return copy;
	}

	public int sizeOf()
	{
		return _isArray ? _chars.length : C_TypeInfo.POINTER_SIZE;
	}

	public C_CharPointer plus(int delta)
	{
		checkNotNull("pointer arithmetic");
		int newOffset = _offset + delta;
		if (newOffset < 0 || newOffset > _chars.length)
		{
			throw new RuntimeException("Pointer moved outside its array of " + _chars.length
					+ " chars (to " + newOffset + "): undefined in C");
		}
		return new C_CharPointer(_chars, _written, _readOnly, newOffset, false);
	}

	public boolean sameArray(C_CharPointer other)
	{
		return _chars == other._chars;
	}

	public int offsetFrom(C_CharPointer other)
	{
		checkNotNull("pointer subtraction");
		if (!sameArray(other))
		{
			throw new RuntimeException("Subtracting pointers into different arrays: undefined in C");
		}
		return _offset - other._offset;
	}

	public int compareTo(C_CharPointer other)
	{
		if (!sameArray(other))
		{
			throw new RuntimeException("Comparing pointers into different arrays: undefined in C");
		}
		return Integer.compare(_offset, other._offset);
	}

	public boolean samePointer(C_CharPointer other)
	{
		return _chars == other._chars && (_chars == null || _offset == other._offset);
	}

	// The char at ptr[index], as a (signed) C char
	public int charAt(int index)
	{
		int pos = checkIndex(index, "read");
		if (!_written[pos])
		{
			throw new RuntimeException("Reading char " + pos + " of an array that was never written: "
					+ "indeterminate in C");
		}
		return (byte) _chars[pos];
	}

	public void setChar(int index, int ch)
	{
		int pos = checkIndex(index, "write");
		if (_readOnly)
		{
			throw new RuntimeException("Writing into a string literal: undefined in C");
		}
		_chars[pos] = (char) (ch & 0xFF);
		_written[pos] = true;
	}

	// Room from the pointer to the end of its array
	public int capacity()
	{
		checkNotNull("write");
		return _chars.length - _offset;
	}

	// Writes s and its NUL at ptr[index]; maxChars < 0 means no limit but the array's end
	public void store(int index, String s, int maxChars)
	{
		int n = s.length();
		if (maxChars >= 0 && n > maxChars) n = maxChars;
		for (int i = 0; i < n; i++) setChar(index + i, s.charAt(i));
		setChar(index + n, 0);
	}

	// The string from the pointer to its NUL, or at most maxChars chars (no NUL needed then)
	public String readString(int maxChars)
	{
		checkNotNull("read");
		StringBuffer sb = new StringBuffer();
		int pos = _offset;
		while (maxChars < 0 || sb.length() < maxChars)
		{
			if (pos >= _chars.length)
			{
				throw new RuntimeException("String runs past the end of its array of " + _chars.length
						+ " chars without a NUL: undefined in C");
			}
			if (!_written[pos])
			{
				throw new RuntimeException("Reading a string from chars that were never written: "
						+ "indeterminate in C");
			}
			char ch = _chars[pos];
			if (ch == 0) break;
			sb.append(ch);
			pos++;
		}
		return sb.toString();
	}

	private int checkIndex(int index, String what)
	{
		checkNotNull(what);
		int pos = _offset + index;
		if (pos < 0 || pos >= _chars.length)
		{
			throw new RuntimeException("Index " + pos + " is outside the array of " + _chars.length
					+ " chars (" + what + "): undefined in C");
		}
		return pos;
	}

	private void checkNotNull(String what)
	{
		if (_chars == null)
		{
			throw new RuntimeException("Null pointer used for " + what + ": undefined in C");
		}
	}

	@Override
	public String forceStringValue()
	{
		return readString(-1);
	}

	@Override
	public boolean forceBooleanValue()
	{
		return _chars != null;
	}

	@Override
	public int forceIntegerValue()
	{
		throw new RuntimeException("A pointer cannot be used as an integer here");
	}

	@Override
	public double forceDoubleValue()
	{
		throw new RuntimeException("A pointer cannot be used as a number");
	}

	@Override
	public String toString()
	{
		if (_chars == null) return "NULL";
		try
		{
			return readString(-1);
		}
		catch (RuntimeException ex)
		{
			return "char[" + _chars.length + "]+" + _offset; // Not (yet) a string
		}
	}
}
