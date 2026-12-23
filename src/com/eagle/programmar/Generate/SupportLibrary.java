// Copyright Eagle Legacy Modernization, 2010-date
// The parts of a target's support code, and which of them a program needs (Dec 2026)

package com.eagle.programmar.Generate;

import java.util.LinkedHashMap;
import java.util.LinkedHashSet;

public final class SupportLibrary
{
	public static final class Part
	{
		private final String[] _needs;
		private final StringBuilder _text = new StringBuilder();

		private Part(String[] needs)
		{
			_needs = needs;
		}

		public Part line(String line)
		{
			_text.append(line).append("\n");
			return this;
		}
	}

	private final LinkedHashMap<String, Part> _parts = new LinkedHashMap<String, Part>();
	private final LinkedHashSet<String> _used = new LinkedHashSet<String>();

	public Part add(String name, String... needs)
	{
		Part part = new Part(needs);
		if (_parts.put(name, part) != null) throw new RuntimeException("Two parts are called " + name);
		return part;
	}

	/** The program uses this part, and so those it stands on */
	public void need(String name)
	{
		Part part = _parts.get(name);
		if (part == null) throw new RuntimeException("There is no support for " + name);
		if (!_used.add(name)) return;
		for (String other : part._needs) need(other);
	}

	public boolean has(String name)
	{
		return _parts.containsKey(name);
	}

	/** The parts in use, in the order they were added */
	public String text()
	{
		StringBuilder sb = new StringBuilder();
		for (String name : _parts.keySet())
		{
			if (_used.contains(name)) sb.append(_parts.get(name)._text);
		}
		return sb.toString();
	}
}
