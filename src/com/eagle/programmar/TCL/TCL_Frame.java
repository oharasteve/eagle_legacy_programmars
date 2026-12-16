// Copyright Eagle Legacy Modernization LLC, 2010-date
// Added on the shane branch, Dec 2026: one call of a proc, with Tcl's variable rules.

package com.eagle.programmar.TCL;

import java.util.HashMap;

import com.eagle.interpret.EagleInterpreter;
import com.eagle.math.EagleString;
import com.eagle.math.EagleValue;
import com.eagle.scope.EagleScope;
import com.eagle.scope.EagleScope.EagleScopeInterface;
import com.eagle.tokens.AbstractToken;

// In Tcl a variable set inside a proc belongs to that call of the proc,
// unless 'global' or 'upvar' links the name to a variable somewhere else.
// Each call gets its own frame, so recursion keeps its variables apart.
public class TCL_Frame extends EagleScope implements EagleScopeInterface
{
	private EagleScope _caller;	// Where the proc was called from, null is global
	private HashMap<String, Link> _links = new HashMap<String, Link>();

	// The result of the last command, which is the proc's value if it has no 'return'
	public EagleValue _result = null;

	private static class Link
	{
		String _name;
		EagleScope _scope;
	}

	public TCL_Frame(TCL_Procedure proc, EagleScope caller)
	{
		super(proc, TCL_Syntax.IS_CASE_SENSITIVE);
		_caller = caller;
	}

	@Override
	public EagleScope getScope()
	{
		return this;
	}

	private static String key(String name)
	{
		if (TCL_Syntax.IS_CASE_SENSITIVE) return name;
		return name.toUpperCase();
	}

	// The variable a name refers to in the current scope: its own name and scope, or a link
	private static Link resolve(EagleInterpreter interpreter, String name)
	{
		EagleScope scope = interpreter._symbolTable.getScope();
		if (scope instanceof TCL_Frame)
		{
			Link link = ((TCL_Frame) scope)._links.get(key(name));
			if (link != null) return link;
		}
		Link self = new Link();
		self._name = name;
		self._scope = scope;
		return self;
	}

	public static EagleValue findVariable(EagleInterpreter interpreter, String name)
	{
		Link link = resolve(interpreter, name);
		return interpreter.findSymbolInScope(link._name, link._scope);
	}

	public static EagleValue getVariable(EagleInterpreter interpreter, String name)
	{
		EagleValue value = findVariable(interpreter, name);
		if (value == null)
		{
			throw new RuntimeException("can't read \"" + name + "\": no such variable");
		}
		return value;
	}

	public static void setVariable(EagleInterpreter interpreter, AbstractToken token, String name, EagleValue value)
	{
		Link link = resolve(interpreter, name);
		interpreter.setSymbolInScope(token, link._name, link._scope, value);
	}

	// 'global name' and 'upvar level other name'
	public static void linkVariable(EagleInterpreter interpreter, String name, String otherName, EagleScope otherScope)
	{
		EagleScope scope = interpreter._symbolTable.getScope();
		if (!(scope instanceof TCL_Frame)) return; // At the top level, a name is already global

		// The other variable may itself be a link, as for upvar to a caller's global
		Link link = null;
		if (otherScope instanceof TCL_Frame)
		{
			link = ((TCL_Frame) otherScope)._links.get(key(otherName));
		}
		if (link == null)
		{
			link = new Link();
			link._name = otherName;
			link._scope = otherScope;
		}
		((TCL_Frame) scope)._links.put(key(name), link);
	}

	// The program's own scope, where global variables live
	public static EagleScope globalScope(EagleInterpreter interpreter)
	{
		EagleScope scope = interpreter._symbolTable.getScope();
		while (scope instanceof TCL_Frame)
		{
			scope = ((TCL_Frame) scope)._caller;
		}
		return scope;
	}

	// The scope for an upvar/uplevel level: 1 is the caller, 2 its caller, #0 global
	public static EagleScope levelScope(EagleInterpreter interpreter, String level)
	{
		EagleScope scope = interpreter._symbolTable.getScope();
		if (level.startsWith("#"))
		{
			int absolute = Integer.parseInt(level.substring(1));
			int depth = 0;
			for (EagleScope s = scope; s instanceof TCL_Frame; s = ((TCL_Frame) s)._caller)
			{
				depth++;
			}
			for (int i = absolute; i < depth; i++)
			{
				scope = ((TCL_Frame) scope)._caller;
			}
			return scope;
		}

		int relative = Integer.parseInt(level);
		for (int i = 0; i < relative; i++)
		{
			if (!(scope instanceof TCL_Frame))
			{
				throw new RuntimeException("bad level \"" + level + "\"");
			}
			scope = ((TCL_Frame) scope)._caller;
		}
		return scope;
	}

	// Remember the result of a command, for a proc that ends without 'return'
	public static void setResult(EagleInterpreter interpreter, EagleValue value)
	{
		EagleScope scope = interpreter._symbolTable.getScope();
		if (scope instanceof TCL_Frame)
		{
			((TCL_Frame) scope)._result = value;
		}
	}

	public EagleValue getResult()
	{
		if (_result == null) return new EagleString("");
		return _result;
	}
}
