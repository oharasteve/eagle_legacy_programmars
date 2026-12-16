// Copyright Eagle Legacy Modernization, 2010-date
// Original author: Steven A. O'Hara, Mar 31, 2024

package com.eagle.programmar.AWK.Functions;

import java.util.ArrayList;
import java.util.regex.Matcher;

import com.eagle.interpret.EagleInterpreter;
import com.eagle.interpret.EagleRunnable;
import com.eagle.programmar.AWK.AWK_ArgumentList;
import com.eagle.programmar.AWK.AWK_ArgumentList.AWK_MoreArguments;
import com.eagle.programmar.AWK.AWK_Expression;
import com.eagle.programmar.AWK.Terminals.AWK_KeywordChoice;
import com.eagle.programmar.AWK.Values.AWK_Regex;
import com.eagle.programmar.AWK.Values.AWK_Value;
import com.eagle.tokens.PrimaryOperator;
import com.eagle.tokens.punctuation.PunctuationLeftParen;
import com.eagle.tokens.punctuation.PunctuationRightParen;

public class AWK_BuiltinFunction extends PrimaryOperator implements EagleRunnable
{
	public @S(10) AWK_KeywordChoice function = new AWK_KeywordChoice("index", "match", "strftime", "tolower",
			"toupper", "atan2", "cos", "exp", "log", "sin", "sqrt");
	public @S(20) PunctuationLeftParen leftParen;
	public @S(30) @OPT AWK_ArgumentList argList;
	public @S(40) PunctuationRightParen rightParen;

	// Added on the shane branch, Dec 2026: index, match, tolower, toupper and the arithmetic functions run
	@Override
	public void interpret(EagleInterpreter interpreter)
	{
		ArrayList<AWK_Expression> args = new ArrayList<AWK_Expression>();
		if (argList != null && argList.isPresent())
		{
			args.add(argList.expr);
			if (argList.more != null)
			{
				for (AWK_MoreArguments more : argList.more._elements)
				{
					args.add(more.expr);
				}
			}
		}

		String fn = function.getValue().toLowerCase();
		switch (fn)
		{
		case "index":
		{
			// The position of t in s, counting from 1; 0 if it is not there
			checkArgs(fn, args, 2);
			String s = AWK_Value.toStr(interpreter.getEagleValue(args.get(0)));
			String t = AWK_Value.toStr(interpreter.getEagleValue(args.get(1)));
			if (t.length() == 0)
			{
				interpreter.pushInt(1); // mawk finds the empty string at 1, even in ""
				return;
			}
			interpreter.pushInt(s.indexOf(t) + 1);
			return;
		}
		case "match":
		{
			// Sets RSTART and RLENGTH; gives RSTART
			checkArgs(fn, args, 2);
			String s = AWK_Value.toStr(interpreter.getEagleValue(args.get(0)));
			Matcher m = AWK_Regex.fromArgument(interpreter, args.get(1)).matcher(s);
			int rstart = 0;
			int rlength = -1;
			if (m.find())
			{
				rstart = m.start() + 1;
				rlength = m.end() - m.start();
			}
			interpreter.setGlobalSymbol(this, "RSTART", AWK_Value.number(rstart));
			interpreter.setGlobalSymbol(this, "RLENGTH", AWK_Value.number(rlength));
			interpreter.pushInt(rstart);
			return;
		}
		case "tolower":
			checkArgs(fn, args, 1);
			interpreter.pushStr(changeCase(AWK_Value.toStr(interpreter.getEagleValue(args.get(0))), false));
			return;
		case "toupper":
			checkArgs(fn, args, 1);
			interpreter.pushStr(changeCase(AWK_Value.toStr(interpreter.getEagleValue(args.get(0))), true));
			return;
		case "atan2":
		{
			checkArgs(fn, args, 2);
			double y = AWK_Value.toNumber(interpreter.getEagleValue(args.get(0)));
			double x = AWK_Value.toNumber(interpreter.getEagleValue(args.get(1)));
			interpreter.pushEagleValue(AWK_Value.number(Math.atan2(y, x)));
			return;
		}
		case "cos":
		case "exp":
		case "log":
		case "sin":
		case "sqrt":
		{
			checkArgs(fn, args, 1);
			double x = AWK_Value.toNumber(interpreter.getEagleValue(args.get(0)));
			double result;
			switch (fn)
			{
			case "cos":
				result = Math.cos(x);
				break;
			case "exp":
				result = Math.exp(x);
				break;
			case "log":
				result = Math.log(x);
				break;
			case "sin":
				result = Math.sin(x);
				break;
			default:
				result = Math.sqrt(x);
				break;
			}
			interpreter.pushEagleValue(AWK_Value.number(result));
			return;
		}
		default:
			throw new RuntimeException(fn + "() is not supported");
		}
	}

	// Only the ASCII letters change, as in the C locale
	private static String changeCase(String s, boolean upper)
	{
		StringBuilder sb = new StringBuilder(s);
		for (int i = 0; i < sb.length(); i++)
		{
			char ch = sb.charAt(i);
			if (upper && ch >= 'a' && ch <= 'z') sb.setCharAt(i, (char) (ch - 'a' + 'A'));
			if (!upper && ch >= 'A' && ch <= 'Z') sb.setCharAt(i, (char) (ch - 'A' + 'a'));
		}
		return sb.toString();
	}

	private static void checkArgs(String fn, ArrayList<AWK_Expression> args, int expected)
	{
		if (args.size() != expected)
		{
			throw new RuntimeException(fn + "() takes " + expected + " arguments, not " + args.size());
		}
	}
}
