// Copyright Eagle Legacy Modernization, 2010-date
// Original author: Steven A. O'Hara, Sep 30, 2015

package com.eagle.programmar.AWK;

import com.eagle.core.EagleSyntax;

public class AWK_Syntax extends EagleSyntax
{
	public static final boolean IS_CASE_SENSITIVE = true; // x and X are two variables (true since Dec 2026)

	@Override
	public String syntaxId()
	{
		return "AWK";
	}

	public AWK_Syntax()
	{
		_isCaseSensitive = IS_CASE_SENSITIVE;
		_extraCharacters = "";
		_autoAdvance = false;
		_continuationChar = "\\"; // A backslash at the end of a line continues the statement
		_punctuationExceptions = new String[] {
				"==", "!=", "<=", ">=", "++", "--", "+=", "!~", "**"
		};

		addReservedWords(AWK_Reserved_Words.RESERVED_WORDS);
	}
}
