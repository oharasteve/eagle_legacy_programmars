// Copyright Eagle Legacy Modernization, 2010-date
// TypeScript the generator writes as it stands (Dec 2026)

package com.eagle.programmar.Javascript.TypeScript;

import com.eagle.parsers.EagleFileReader;
import com.eagle.tokens.TerminalToken;

/**
 * Text for the parts of a generated program that are not a translation of anything: support
 * functions, the Thrown class, global variables. Never parsed.
 */
public class TS_GeneratedText extends TerminalToken
{
	public TS_GeneratedText()
	{
		this("");
	}

	public TS_GeneratedText(String text)
	{
		setValue(text);
		setPresent(true);
	}

	private String _text = "";

	@Override
	public void setValue(String text)
	{
		_text = text;
	}

	@Override
	public String toString()
	{
		return _text;
	}

	@Override
	public String showString()
	{
		return _text;
	}

	@Override
	public DisplayStyle getDisplayStyle()
	{
		return DisplayStyle.KEYWORD;
	}

	@Override
	public boolean parse(EagleFileReader lines)
	{
		return false;
	}

	@Override
	public String description()
	{
		return "text written by the TypeScript_Generator";
	}

}
