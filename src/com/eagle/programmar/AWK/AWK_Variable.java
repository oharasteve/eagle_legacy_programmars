// Copyright Eagle Legacy Modernization, 2010-date
// Original author: Steven A. O'Hara, Sep 30, 2015

package com.eagle.programmar.AWK;

import com.eagle.interpret.EagleInterpreter;
import com.eagle.interpret.EagleRunnable;
import com.eagle.math.EagleHash;
import com.eagle.math.EagleValue;
import com.eagle.programmar.AWK.Symbols.AWK_Identifier_Reference;
import com.eagle.programmar.AWK.Values.AWK_Array;
import com.eagle.programmar.AWK.Values.AWK_Uninitialized;
import com.eagle.programmar.AWK.Values.AWK_Value;
import com.eagle.tokens.AbstractToken;
import com.eagle.tokens.TokenList;
import com.eagle.tokens.TokenSequence;
import com.eagle.tokens.interfaces.AbstractVariable;
import com.eagle.tokens.punctuation.PunctuationLeftBracket;
import com.eagle.tokens.punctuation.PunctuationRightBracket;

public class AWK_Variable extends TokenSequence
		implements AbstractVariable, EagleRunnable
{
	public @S(10) AWK_Identifier_Reference id;
	public @S(20) @OPT TokenList<AWK_VarSubscript> subscripts;

	public static class AWK_VarSubscript extends TokenSequence
	{
		public @S(10) PunctuationLeftBracket leftBracket;
		public @S(20) AWK_Expression expr;
		public @S(30) PunctuationRightBracket rightBracket;
	}

	@Override
	public void interpret(EagleInterpreter interpreter)
	{
		String name = id.toString();
		if (name.equalsIgnoreCase("true"))
		{
			interpreter.pushBool(true);
		}
		else if (name.equalsIgnoreCase("false"))
		{
			interpreter.pushBool(false);
		}
		else
		{
			interpreter.pushEagleValue(fetch(interpreter));
		}
	}

	public boolean hasSubscript()
	{
		if (subscripts == null || !subscripts.isPresent() || subscripts.size() == 0) return false;
		if (subscripts.size() > 1)
		{
			throw new RuntimeException("Arrays of arrays are not supported: " + this);
		}
		return true;
	}

	// The subscript as a string, or null for a plain variable; evaluated once for a[i++] += 1
	public String key(EagleInterpreter interpreter)
	{
		if (!hasSubscript()) return null;
		return AWK_Value.subscript(interpreter.getEagleValue(subscripts.first().expr));
	}

	// The value of the variable, or of the array element; referring to an element creates it
	public EagleValue fetch(EagleInterpreter interpreter)
	{
		return fetchAt(interpreter, key(interpreter));
	}

	public EagleValue fetchAt(EagleInterpreter interpreter, String key)
	{
		if (key != null)
		{
			AWK_Array array = arrayFor(interpreter, this);
			EagleValue elt = array.get(key);
			if (elt == null)
			{
				elt = new AWK_Uninitialized();
				array.put(key, elt);
			}
			return elt;
		}
		EagleValue val = lookup(interpreter);
		if (val == null) return new AWK_Uninitialized();
		return val;
	}

	// Only the parameters of the function the variable is in are local; every other name is global
	private @SKIP Boolean _isLocal = null;

	public boolean isLocal()
	{
		if (_isLocal == null)
		{
			_isLocal = Boolean.FALSE;
			AbstractToken parent = getParent();
			while (parent != null && !(parent instanceof AWK_Function))
			{
				parent = parent.getParent();
			}
			if (parent != null)
			{
				_isLocal = Boolean.valueOf(((AWK_Function) parent).isFuncParam(id.getValue()));
			}
		}
		return _isLocal.booleanValue();
	}

	public EagleValue lookup(EagleInterpreter interpreter)
	{
		if (isLocal()) return interpreter.findSymbol(id.getValue());
		EagleValue val = interpreter.findGlobalSymbol(id.getValue());
		if (val == null) val = AWK_Value.builtinDefault(id.getValue()); // NR, FS, ...
		return val;
	}

	private void bind(EagleInterpreter interpreter, AbstractToken token, EagleValue val)
	{
		if (isLocal())
		{
			interpreter.setSymbol(token, id.getValue(), val);
		}
		else
		{
			interpreter.setGlobalSymbol(token, id.getValue(), val);
		}
	}

	// A variable that is not yet set: an untyped value, which an array argument can share
	public EagleValue untyped(EagleInterpreter interpreter, AbstractToken token)
	{
		EagleValue val = lookup(interpreter);
		if (val == null)
		{
			val = new AWK_Uninitialized();
			bind(interpreter, token, val);
		}
		return val;
	}

	// Assign to the variable, or to the array element; token is where the metrics record it
	public void store(EagleInterpreter interpreter, AbstractToken token, EagleValue value)
	{
		storeAt(interpreter, token, key(interpreter), value);
	}

	public void storeAt(EagleInterpreter interpreter, AbstractToken token, String key, EagleValue value)
	{
		EagleValue val = value;
		if (val instanceof AWK_Uninitialized)
		{
			if (AWK_Value.isArray(val))
			{
				throw new RuntimeException("Cannot assign an array to " + this);
			}
			val = new AWK_Uninitialized(); // A copy, not the same untyped variable
		}
		if (val instanceof EagleHash)
		{
			throw new RuntimeException("Cannot assign an array to " + this);
		}

		if (key != null)
		{
			arrayFor(interpreter, token).put(key, val);
			return;
		}
		if (AWK_Value.isArray(lookup(interpreter)))
		{
			throw new RuntimeException("Cannot assign to " + id.getValue() + ", it is an array");
		}
		bind(interpreter, token, val);
	}

	// The array this variable names, created if the variable is still untyped
	public AWK_Array arrayFor(EagleInterpreter interpreter, AbstractToken token)
	{
		EagleValue val = lookup(interpreter);
		if (val instanceof AWK_Array) return (AWK_Array) val;
		if (val instanceof AWK_Uninitialized) return ((AWK_Uninitialized) val).asArray();
		if (val == null)
		{
			AWK_Array array = new AWK_Array();
			bind(interpreter, token, array);
			return array;
		}
		throw new RuntimeException("Cannot use " + id.getValue() + " as an array, it is a scalar");
	}
}
