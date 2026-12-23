// Copyright Eagle Legacy Modernization, 2010-date
// Which functions can end in an exception (Dec 2026)

package com.eagle.programmar.Generate;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Set;
import java.util.TreeSet;

/**
 * A language adds what each function does outside a catch-all: throws, or calls another. A
 * function that calls one that can throw can throw too. A call through an object is added once
 * for each class whose method it may reach.
 */
public final class ThrowAnalysis
{
	private final Set<String> _throws = new TreeSet<String>();
	private final HashMap<String, Set<String>> _callers = new HashMap<String, Set<String>>();

	public void addThrow(String function)
	{
		_throws.add(function);
	}

	public void addCall(String caller, String callee)
	{
		_callers.computeIfAbsent(callee, k -> new HashSet<String>()).add(caller);
	}

	public Set<String> findThrowing()
	{
		java.util.ArrayDeque<String> work = new java.util.ArrayDeque<String>(_throws);
		Set<String> result = new TreeSet<String>(_throws);
		while (!work.isEmpty())
		{
			for (String caller : _callers.getOrDefault(work.remove(), new HashSet<String>()))
			{
				if (result.add(caller)) work.add(caller);
			}
		}
		return result;
	}
}
