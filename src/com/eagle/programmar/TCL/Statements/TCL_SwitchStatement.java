// Copyright Eagle Legacy Modernization LLC, 2010-date
// Added on the shane branch, Dec 2026: switch ?options? string {pattern body ...}

package com.eagle.programmar.TCL.Statements;

import java.util.ArrayList;

import com.eagle.interpret.EagleInterpreter;
import com.eagle.interpret.EagleRunnableWithResult;
import com.eagle.programmar.TCL.TCL_List;
import com.eagle.programmar.TCL.TCL_Word;
import com.eagle.programmar.TCL.Terminals.TCL_BraceWord;
import com.eagle.programmar.TCL.Terminals.TCL_EndOfLine;
import com.eagle.programmar.TCL.Terminals.TCL_Keyword;
import com.eagle.programmar.TCL.Terminals.TCL_KeywordChoice;
import com.eagle.programmar.TCL.Terminals.TCL_Literal;
import com.eagle.programmar.TCL.Terminals.TCL_Punctuation;
import com.eagle.programmar.TCL.Terminals.TCL_PunctuationChoice;
import com.eagle.programmar.TCL.Terminals.TCL_RawWord;
import com.eagle.tokens.TokenChooser;
import com.eagle.tokens.TokenList;
import com.eagle.tokens.TokenSequence;
import com.eagle.tokens.interfaces.AbstractStatement;
import com.eagle.tokens.punctuation.PunctuationLeftBrace;
import com.eagle.tokens.punctuation.PunctuationRightBrace;

// The first pattern that matches runs its body; a body of - falls through to the next one.
// A last pattern of 'default' matches anything. -exact is the default, -glob uses * ? and [chars].
public class TCL_SwitchStatement extends TokenSequence
		implements AbstractStatement, EagleRunnableWithResult
{
	public @S(10) @DOC("TclCmd/switch.html") TCL_Keyword SWITCH = new TCL_Keyword("switch");
	public @S(20) @OPT TokenList<TCL_SwitchOption> options;
	public @S(30) TCL_Word value;
	public @S(40) TCL_SwitchArms arms;

	public static class TCL_SwitchOption extends TokenChooser
	{
		public @CHOICE TCL_PunctuationChoice XXendOfOptions = new TCL_PunctuationChoice("--");
		public @CHOICE TCL_SwitchFlag XXflag;
	}

	public static class TCL_SwitchFlag extends TokenSequence
	{
		public @S(10) TCL_Punctuation dash = new TCL_Punctuation('-');
		public @S(20) TCL_KeywordChoice flag = new TCL_KeywordChoice("exact", "glob", "nocase");
	}

	public static class TCL_SwitchArms extends TokenChooser
	{
		public @CHOICE TCL_SwitchBracedArms XXbraced;
		public @CHOICE TCL_SwitchInlineArms XXinline;
	}

	public static class TCL_SwitchBracedArms extends TokenSequence
	{
		public @S(10) PunctuationLeftBrace leftBrace;
		public @S(20) @OPT TCL_EndOfLine endOfLine;
		public @S(30) TokenList<TCL_SwitchLine> arms;
		public @S(40) PunctuationRightBrace rightBrace;
	}

	public static class TCL_SwitchLine extends TokenSequence
	{
		public @S(10) TCL_SwitchArm arm;
		public @S(20) @OPT TCL_EndOfLine endOfLine;
	}

	public static class TCL_SwitchInlineArms extends TokenSequence
	{
		public @S(10) TokenList<TCL_SwitchArm> arms;
	}

	public static class TCL_SwitchArm extends TokenSequence
	{
		public @S(10) TCL_SwitchPattern pattern;
		public @S(20) TCL_SwitchBody body;
	}

	public static class TCL_SwitchPattern extends TokenChooser
	{
		public @CHOICE TCL_Literal XXquoted;
		public @CHOICE TCL_BraceWord XXbraced;
		public @CHOICE TCL_RawWord XXword;
	}

	public static class TCL_SwitchBody extends TokenChooser
	{
		public @CHOICE TCL_BlockStatement XXblock;
		public @CHOICE TCL_Punctuation XXfallThrough = new TCL_Punctuation('-');
	}

	@Override
	public Eagle_Statement_Result interpretStatement(EagleInterpreter interpreter)
	{
		boolean glob = false;
		boolean nocase = false;
		if (options != null && options.isPresent())
		{
			for (TCL_SwitchOption option : options._elements)
			{
				if (option.getWhich() instanceof TCL_SwitchFlag)
				{
					String flag = ((TCL_SwitchFlag) option.getWhich()).flag.toString().toLowerCase();
					if (flag.equals("glob")) glob = true;
					if (flag.equals("exact")) glob = false;
					if (flag.equals("nocase")) nocase = true;
				}
			}
		}

		ArrayList<TCL_SwitchArm> armList = new ArrayList<TCL_SwitchArm>();
		if (arms.getWhich() instanceof TCL_SwitchBracedArms)
		{
			for (TCL_SwitchLine line : ((TCL_SwitchBracedArms) arms.getWhich()).arms._elements)
			{
				armList.add(line.arm);
			}
		}
		else
		{
			armList.addAll(((TCL_SwitchInlineArms) arms.getWhich()).arms._elements);
		}

		String str = TCL_List.toStr(interpreter.getEagleValue(value));
		int nArms = armList.size();
		for (int i = 0; i < nArms; i++)
		{
			TCL_SwitchArm arm = armList.get(i);
			String pattern = interpreter.getStrValue(arm.pattern);
			boolean matched;
			if (i == nArms - 1 && pattern.equals("default"))
			{
				matched = true;
			}
			else if (nocase)
			{
				matched = glob ? globMatch(pattern.toLowerCase(), str.toLowerCase())
						: pattern.equalsIgnoreCase(str);
			}
			else
			{
				matched = glob ? globMatch(pattern, str) : pattern.equals(str);
			}
			if (!matched) continue;

			// A body of - means use the body of the next pattern
			for (int j = i; j < nArms; j++)
			{
				TCL_SwitchBody body = armList.get(j).body;
				if (body.getWhich() instanceof TCL_BlockStatement)
				{
					return interpreter.tryToInterpret(body.getWhich());
				}
			}
			throw new RuntimeException("no body specified for pattern \"" + pattern + "\"");
		}
		return Eagle_Statement_Result.NORMAL;
	}

	// Tcl's string match: * any characters, ? one character, [abc] or [a-z] one of them, \x is x
	public static boolean globMatch(String pattern, String str)
	{
		return globMatch(pattern, 0, str, 0);
	}

	private static boolean globMatch(String p, int pi, String s, int si)
	{
		while (pi < p.length())
		{
			char pc = p.charAt(pi);
			if (pc == '*')
			{
				for (int k = si; k <= s.length(); k++)
				{
					if (globMatch(p, pi + 1, s, k)) return true;
				}
				return false;
			}
			if (si >= s.length()) return false;

			char sc = s.charAt(si);
			if (pc == '?')
			{
				// Any one character
			}
			else if (pc == '[')
			{
				int end = p.indexOf(']', pi + 1);
				if (end < 0) return false;
				boolean found = false;
				for (int k = pi + 1; k < end; k++)
				{
					if (k + 2 < end && p.charAt(k + 1) == '-')
					{
						if (sc >= p.charAt(k) && sc <= p.charAt(k + 2)) found = true;
						k += 2;
					}
					else if (p.charAt(k) == sc)
					{
						found = true;
					}
				}
				if (!found) return false;
				pi = end;
			}
			else
			{
				if (pc == '\\' && pi + 1 < p.length())
				{
					pi++;
					pc = p.charAt(pi);
				}
				if (pc != sc) return false;
			}
			pi++;
			si++;
		}
		return si == s.length();
	}
}
