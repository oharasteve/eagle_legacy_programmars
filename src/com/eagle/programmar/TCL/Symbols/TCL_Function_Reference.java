// Copyright Eagle Legacy Modernization LLC, 2010-date
// Original author: Steven A. O'Hara, Jun 30, 2022

package com.eagle.programmar.TCL.Symbols;

import java.util.Arrays;
import java.util.HashSet;

import com.eagle.parsers.EagleFileReader;

public class TCL_Function_Reference extends TCL_Identifier_Reference
{
	// Shane branch, Dec 2026: the commands the grammar has its own rules for are never calls of a proc,
	// so a line like 'switch' or 'proc' that does not parse is reported where it fails
	// instead of being taken as a call of a proc named switch or proc.
	private static final HashSet<String> GRAMMAR_COMMANDS = new HashSet<String>(Arrays.asList(
			"append", "break", "continue", "expr", "for", "foreach", "global", "if", "incr",
			"lindex", "list", "llength", "namespace", "proc", "puts", "return", "set", "string",
			"switch", "upvar", "variable", "while"));

	@Override
	public boolean parse(EagleFileReader lines)
	{
		if (!super.parse(lines)) return false;
		return !GRAMMAR_COMMANDS.contains(getValue());
	}
}
