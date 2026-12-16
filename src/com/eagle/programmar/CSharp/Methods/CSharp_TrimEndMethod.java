// Copyright Eagle Legacy Modernization LLC, 2010-date
// Added on the shane branch, Dec 2026: str.TrimEnd(), str.TrimStart(), and with the characters to trim, TrimEnd(' ', '.')

package com.eagle.programmar.CSharp.Methods;


import com.eagle.interpret.EagleInterpreter;
import com.eagle.interpret.EagleRunnable;
import com.eagle.programmar.CSharp.CSharp_Expression;
import com.eagle.programmar.CSharp.Terminals.CSharp_KeywordChoice;
import com.eagle.tokens.PrecedenceOperator;
import com.eagle.tokens.SeparatedList;
import com.eagle.tokens.TokenSequence;
import com.eagle.tokens.punctuation.PunctuationComma;
import com.eagle.tokens.punctuation.PunctuationLeftParen;
import com.eagle.tokens.punctuation.PunctuationPeriod;
import com.eagle.tokens.punctuation.PunctuationRightParen;

public class CSharp_TrimEndMethod extends PrecedenceOperator implements EagleRunnable
{
	public @S(10) CSharp_Expression expression = new CSharp_Expression(this, AllowedPrecedence.ATLEAST);
	public @S(20) @NOSPACE PunctuationPeriod dot;
	public @S(30) @NOSPACE CSharp_KeywordChoice TRIM = new CSharp_KeywordChoice("TrimEnd", "TrimStart");
	public @S(40) @NOSPACE PunctuationLeftParen leftParen;
	public @S(50) @OPT @NOSPACE CSharp_TrimChars trimChars;
	public @S(60) @NOSPACE PunctuationRightParen rightParen;

	// In a sequence of its own, so the expressions are not limited by this operator's precedence
	public static class CSharp_TrimChars extends TokenSequence
	{
		public @S(10) SeparatedList<CSharp_Expression, PunctuationComma> chars;
	}

	@Override
	public void interpret(EagleInterpreter interpreter)
	{
		String str = interpreter.getStrValue(expression);
		String chars = null; // White space
		if (trimChars != null && trimChars.isPresent())
		{
			StringBuffer sb = new StringBuffer();
			for (int i = 0; i < trimChars.chars.getPrimaryCount(); i++)
			{
				sb.append(interpreter.getStrValue(trimChars.chars.getPrimaryElement(i)));
			}
			chars = sb.toString();
		}

		boolean atEnd = TRIM.getValue().equals("TrimEnd");
		interpreter.pushStr(trim(str, chars, !atEnd, atEnd));
	}

	// chars null means white space, as C# String.Trim() has it
	public static String trim(String str, String chars, boolean atStart, boolean atEnd)
	{
		int sc = 0;
		int ec = str.length();
		if (atStart)
		{
			while (sc < ec && isTrimmed(str.charAt(sc), chars)) sc++;
		}
		if (atEnd)
		{
			while (ec > sc && isTrimmed(str.charAt(ec - 1), chars)) ec--;
		}
		return str.substring(sc, ec);
	}

	private static boolean isTrimmed(char ch, String chars)
	{
		if (chars == null)
		{
			return Character.isWhitespace(ch) || Character.isSpaceChar(ch);
		}
		return chars.indexOf(ch) >= 0;
	}
}
