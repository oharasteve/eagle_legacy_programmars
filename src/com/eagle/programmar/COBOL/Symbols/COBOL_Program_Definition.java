// Copyright Eagle Legacy Modernization, 2010-date
// Original author: Steven A. O'Hara, Aug 1, 2011

package com.eagle.programmar.COBOL.Symbols;

import com.eagle.parsers.EagleFileReader;

public class COBOL_Program_Definition extends COBOL_Identifier_Definition
{
	// Program names may be reserved words (PROGRAM-ID. ASSIGN.), unlike other identifiers
	@Override
	public boolean parse(EagleFileReader lines)
	{
		return genericIdentifier(lines, ALPHAS + DIGITS, ALPHAS + DIGITS + "-_", true, true);
	}

	@Override
	public DefinitionType getType()
	{
		return DefinitionType.PROGRAM;
	}
}
