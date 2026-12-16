// Copyright Eagle Legacy Modernization LLC, 2010-date
// Original author: Steven A. O'Hara, Nov 17, 2013

package com.eagle.programmar.Python;

import com.eagle.interpret.EagleInterpreter;
import com.eagle.interpret.EagleRunnable;
import com.eagle.math.EagleValue;
import com.eagle.programmar.Python.Statements.Python_Function;
import com.eagle.programmar.Python.Symbols.Python_Identifier_Reference;
import com.eagle.programmar.Python.Terminals.Python_Keyword;
import com.eagle.programmar.Python.Values.Python_FunctionValue;
import com.eagle.scope.EagleScope;
import com.eagle.tokens.AbstractFunction;
import com.eagle.tokens.AbstractToken;
import com.eagle.tokens.TokenChooser;
import com.eagle.tokens.TokenSequence;
import com.eagle.tokens.interfaces.AbstractVariable;

public class Python_Variable extends TokenSequence implements AbstractVariable, EagleRunnable
{
	public @S(10) Python_SelfOrVariable var;

	public static class Python_SelfOrVariable extends TokenChooser
	{
		public @CHOICE Python_Keyword XXSELF = new Python_Keyword("self");
		public @CHOICE Python_Identifier_Reference XXid;
	}

	@Override
	public void interpret(EagleInterpreter interpreter)
	{
		Python_Identifier_Reference which = (Python_Identifier_Reference) var.getWhich();
		EagleValue value = lookup(interpreter, which.toString());
		interpreter.pushEagleValue(value);
	}

	// Added on the shane branch, Dec 2026: Python's scoping. A name is the running function's
	// local if it has one, else the module's (global) one, never a caller's local. A function
	// name not assigned to is the function itself, as a value.
	public static EagleValue lookup(EagleInterpreter interpreter, String name)
	{
		EagleValue value = find(interpreter, name);
		if (value != null) return value;

		AbstractFunction fn = interpreter.findFunction(name);
		if (fn instanceof Python_Function)
		{
			return new Python_FunctionValue((Python_Function) fn);
		}
		throw new RuntimeException("NameError: name '" + name + "' is not defined");
	}

	// The local or global variable, or null
	public static EagleValue find(EagleInterpreter interpreter, String name)
	{
		EagleScope scope = interpreter._symbolTable.getScope();
		if (scope != null)
		{
			EagleValue local = interpreter.findSymbolInScope(name, scope);
			if (local != null) return local;
		}
		EagleScope module = interpreter._lang.getScope();
		if (module != scope)
		{
			EagleValue global = interpreter.findSymbolInScope(name, module);
			if (global != null) return global;
		}
		return interpreter.findGlobalSymbol(name);
	}

	// Assignment binds the name in the running function, or in the module outside any function
	public static void assign(EagleInterpreter interpreter, AbstractToken token, String name, EagleValue value)
	{
		interpreter.setSymbolInScope(token, name, interpreter._symbolTable.getScope(), value);
	}

	public static Python_Variable newVariable(String name)
	{
		Python_Variable var = new Python_Variable();
		var.var = new Python_SelfOrVariable();
		Python_Identifier_Reference id = new Python_Identifier_Reference();
		id.setValue(name);
		var.var.setWhich(id);
		return var;
	}
}
