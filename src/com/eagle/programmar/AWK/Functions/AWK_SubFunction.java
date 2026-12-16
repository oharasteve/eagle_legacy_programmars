// Copyright Eagle Legacy Modernization LLC, 2010-date
// Added on the shane branch, Dec 2026: sub() and gsub() as expressions, giving the number of replacements.

package com.eagle.programmar.AWK.Functions;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

import com.eagle.interpret.EagleInterpreter;
import com.eagle.interpret.EagleRunnable;
import com.eagle.math.EagleString;
import com.eagle.programmar.AWK.AWK_ArgumentList;
import com.eagle.programmar.AWK.AWK_Expression;
import com.eagle.programmar.AWK.AWK_Variable;
import com.eagle.programmar.AWK.Expressions.AWK_VariableExpression;
import com.eagle.programmar.AWK.Terminals.AWK_KeywordChoice;
import com.eagle.programmar.AWK.Values.AWK_Regex;
import com.eagle.programmar.AWK.Values.AWK_Value;
import com.eagle.tokens.PrimaryOperator;
import com.eagle.tokens.punctuation.PunctuationLeftParen;
import com.eagle.tokens.punctuation.PunctuationRightParen;

public class AWK_SubFunction extends PrimaryOperator implements EagleRunnable
{
	public @S(10) @DOC("#index-sub_0028_0029-function-1") AWK_KeywordChoice SUB = new AWK_KeywordChoice("gsub", "sub");
	public @S(20) PunctuationLeftParen leftParen;
	public @S(30) AWK_ArgumentList argList;
	public @S(40) PunctuationRightParen rightParen;

	@Override
	public void interpret(EagleInterpreter interpreter)
	{
		interpreter.pushInt(substitute(interpreter, SUB.getValue().equalsIgnoreCase("gsub"), argList));
	}

	// sub(re, repl, target) replaces the first match in target, gsub every match;
	// in repl, & is the matched text and \& a literal &
	public static int substitute(EagleInterpreter interpreter, boolean global, AWK_ArgumentList argList)
	{
		int numArgs = (argList.more == null) ? 1 : argList.more.size() + 1;
		if (numArgs == 2)
		{
			throw new RuntimeException("sub() and gsub() without a target change $0; input records are not supported");
		}
		if (numArgs != 3)
		{
			throw new RuntimeException("sub() and gsub() take 2 or 3 arguments, not " + numArgs);
		}
		Pattern pattern = AWK_Regex.fromArgument(interpreter, argList.expr);
		String repl = AWK_Value.toStr(interpreter.getEagleValue(argList.more._elements.get(0).expr));
		AWK_Expression targetArg = argList.more._elements.get(1).expr;
		if (!(targetArg.getWhich() instanceof AWK_VariableExpression))
		{
			throw new RuntimeException("The target of sub() or gsub() must be a variable: " + targetArg);
		}
		AWK_Variable target = ((AWK_VariableExpression) targetArg.getWhich()).variable;
		String str = AWK_Value.toStr(target.fetch(interpreter));

		StringBuilder sb = new StringBuilder();
		Matcher m = pattern.matcher(str);
		int count = 0;
		int pos = 0; // Copied up to here
		int lastMatchEnd = -1;
		int from = 0;
		while (from <= str.length() && m.find(from))
		{
			int start = m.start();
			int end = m.end();
			if (start == end && start == lastMatchEnd)
			{
				// No empty match right after a match
				if (start >= str.length()) break;
				from = start + 1;
				continue;
			}
			sb.append(str, pos, start);
			appendReplacement(sb, repl, str.substring(start, end));
			count++;
			pos = end;
			lastMatchEnd = end;
			if (!global) break;
			if (start == end)
			{
				// An empty match: copy one character and move on
				if (end < str.length()) sb.append(str.charAt(end));
				pos = end + 1;
				from = end + 1;
			}
			else
			{
				from = end;
			}
		}
		if (count == 0) return 0;
		if (pos < str.length()) sb.append(str.substring(pos));
		target.store(interpreter, target, new EagleString(sb.toString()));
		return count;
	}

	// As mawk reads it: n backslashes before & give n/2 backslashes, then a literal & if n is odd
	// or the matched text if it is even; backslashes before anything else stay as they are
	private static void appendReplacement(StringBuilder sb, String repl, String matched)
	{
		int nc = repl.length();
		int i = 0;
		while (i < nc)
		{
			char ch = repl.charAt(i);
			if (ch == '\\')
			{
				int j = i;
				while (j < nc && repl.charAt(j) == '\\') j++;
				int n = j - i;
				if (j < nc && repl.charAt(j) == '&')
				{
					for (int k = 0; k < n / 2; k++) sb.append('\\');
					sb.append((n % 2 == 1) ? "&" : matched);
					i = j + 1;
				}
				else
				{
					sb.append(repl, i, j);
					i = j;
				}
			}
			else if (ch == '&')
			{
				sb.append(matched);
				i++;
			}
			else
			{
				sb.append(ch);
				i++;
			}
		}
	}
}
