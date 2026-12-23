// Copyright Eagle Legacy Modernization, 2010-date
// Original author: Steven A. O'Hara, Jul 1, 2022

package com.eagle.programmar.Rust;

import com.eagle.interpret.EagleInterpreter;
import com.eagle.interpret.EagleRunnable;
import com.eagle.math.EagleValue;
import com.eagle.programmar.Rust.Symbols.Rust_Identifier_Reference;
import com.eagle.tokens.TokenSequence;
import com.eagle.tokens.interfaces.AbstractVariable;

public class Rust_Variable extends TokenSequence
		implements AbstractVariable, EagleRunnable
{
	public @S(10) Rust_Identifier_Reference var;

	@Override
	public void interpret(EagleInterpreter interpreter)
	{
		EagleValue value = interpreter.findSymbol(var.getValue());
		interpreter.pushEagleValue(value);
	}

	public static Rust_Variable generateVariable(String name)
	{
		Rust_Variable var = new Rust_Variable();
		var.var = new Rust_Identifier_Reference();
		var.var.setValue(rustName(name));
		return var;
	}

	/**
	 * The name a variable or a function has in the generated Rust; definitions and references must agree.
	 * No two names become one. Not to be applied to a name that has been through it.
	 */
	public static String rustName(String name)
	{
		int dot = name.indexOf('.');
		if (dot > 0) return rustName(name.substring(0, dot)) + name.substring(dot); // hm.get

		// Rust does not like single letter variable names
		if (name.length() == 1) return name + name;

		String word = name.replaceAll("_+$", "");
		if (RESERVED.contains(word)) return name + "_"; // A name elsewhere, a word of the language here
		return name.matches("([A-Za-z_])\\1_*") ? name + "_" : name; // cc, now that c is called that
	}

	/** The name of a method: one letter will do, but it must not be one that every Rc has */
	public static String rustMethodName(String name)
	{
		String word = name.replaceAll("_+$", "");
		return RESERVED.contains(word) || OF_EVERY_RC.contains(word) ? name + "_" : name;
	}

	private static final java.util.Set<String> OF_EVERY_RC = new java.util.HashSet<String>(java.util.Arrays.asList(
			"clone", "to_owned", "into", "try_into", "eq", "ne", "cmp", "partial_cmp", "hash", "borrow", "borrow_mut", "as_ref", "deref", "type_id"));

	private static final java.util.Set<String> RESERVED = new java.util.HashSet<String>(java.util.Arrays.asList(
			"Self", "abstract", "as", "async", "await", "become", "box", "const", "crate", "do", "dyn", "enum", "extern", "final", "fn", "impl",
			"in", "let", "loop", "macro", "match", "mod", "move", "mut", "override", "priv", "pub", "ref", "self", "static", "struct",
			"trait", "try", "type", "typeof", "unsafe", "unsized", "use", "virtual", "where", "yield",
			// What the generated code calls its own functions and variables
			"split_of", "words_of", "attempt", "problem", "first_turn", "object", "run_main"));
	static
	{
		RESERVED.addAll(java.util.Arrays.asList(com.eagle.programmar.Rust.Terminals.Rust_Support.NAMES));
	}
}
