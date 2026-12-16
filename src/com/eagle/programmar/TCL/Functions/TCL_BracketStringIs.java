// Copyright Eagle Legacy Modernization LLC, 2010-date
// Added on the shane branch, Dec 2026: [string is class ?-strict? str].

package com.eagle.programmar.TCL.Functions;

import com.eagle.interpret.EagleInterpreter;
import com.eagle.interpret.EagleRunnable;
import com.eagle.programmar.TCL.TCL_Expression;
import com.eagle.programmar.TCL.TCL_Word;
import com.eagle.programmar.TCL.Terminals.TCL_Keyword;
import com.eagle.programmar.TCL.Terminals.TCL_KeywordChoice;
import com.eagle.programmar.TCL.Terminals.TCL_Punctuation;
import com.eagle.tokens.PrimaryOperator;
import com.eagle.tokens.TokenSequence;
import com.eagle.tokens.punctuation.PunctuationLeftBracket;
import com.eagle.tokens.punctuation.PunctuationRightBracket;

public class TCL_BracketStringIs extends PrimaryOperator implements EagleRunnable
{
	public @S(10) PunctuationLeftBracket leftBracket;
	public @S(20) @DOC("TclCmd/string.html") TCL_Keyword STRING = new TCL_Keyword("string");
	public @S(30) TCL_Keyword IS = new TCL_Keyword("is");
	public @S(40) TCL_KeywordChoice charClass = new TCL_KeywordChoice(
			"integer", "wideinteger", "entier", "double", "boolean", "true", "false",
			"digit", "alpha", "alnum", "upper", "lower", "space");
	public @S(50) @OPT TCL_StrictOption strict;
	public @S(60) TCL_Word str;
	public @S(70) PunctuationRightBracket rightBracket;

	public static class TCL_StrictOption extends TokenSequence
	{
		public @S(10) TCL_Punctuation dash = new TCL_Punctuation('-');
		public @S(20) TCL_Keyword STRICT = new TCL_Keyword("strict");
	}

	@Override
	public void interpret(EagleInterpreter interpreter)
	{
		String s = interpreter.getStrValue(str);
		boolean isStrict = strict != null && strict.isPresent();
		if (s.length() == 0)
		{
			// The empty string is any class, unless -strict
			interpreter.pushBool(!isStrict);
			return;
		}

		String cls = charClass.toString().toLowerCase();
		interpreter.pushBool(isClass(cls, s));
	}

	private static boolean isClass(String cls, String s)
	{
		String t = s.trim();
		switch (cls)
		{
		case "integer", "wideinteger", "entier":
			return t.matches("[+-]?(0[xX][0-9a-fA-F]+|0[oO][0-7]+|0[bB][01]+|[0-9]+)");
		case "double":
			return t.matches("[+-]?(0[xX][0-9a-fA-F]+|([0-9]+\\.?[0-9]*|\\.[0-9]+)([eE][+-]?[0-9]+)?)");
		case "boolean":
			return TCL_Expression.booleanWord(t) != null;
		case "true":
			return TCL_Expression.booleanWord(t) == Boolean.TRUE;
		case "false":
			return TCL_Expression.booleanWord(t) == Boolean.FALSE;
		default:
			break;
		}

		// The character classes test every character, without trimming
		for (int i = 0; i < s.length(); i++)
		{
			char ch = s.charAt(i);
			boolean ok;
			switch (cls)
			{
			case "digit":
				ok = Character.isDigit(ch);
				break;
			case "alpha":
				ok = Character.isLetter(ch);
				break;
			case "alnum":
				ok = Character.isLetterOrDigit(ch);
				break;
			case "upper":
				ok = Character.isUpperCase(ch);
				break;
			case "lower":
				ok = Character.isLowerCase(ch);
				break;
			case "space":
				ok = Character.isWhitespace(ch);
				break;
			default:
				throw new RuntimeException("Unexpected string class: " + cls);
			}
			if (!ok) return false;
		}
		return true;
	}
}
