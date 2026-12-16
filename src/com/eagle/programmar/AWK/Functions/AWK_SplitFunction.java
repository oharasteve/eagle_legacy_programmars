// Copyright Eagle Legacy Modernization LLC, 2010-date
// Added on the shane branch, Dec 2026: split(s, a [, fs]) as an expression, giving the number of pieces.

package com.eagle.programmar.AWK.Functions;

import java.util.ArrayList;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import com.eagle.interpret.EagleInterpreter;
import com.eagle.interpret.EagleRunnable;
import com.eagle.math.EagleString;
import com.eagle.math.EagleValue;
import com.eagle.programmar.AWK.AWK_ArgumentList;
import com.eagle.programmar.AWK.AWK_Expression;
import com.eagle.programmar.AWK.AWK_Variable;
import com.eagle.programmar.AWK.Expressions.AWK_PatternExpression;
import com.eagle.programmar.AWK.Expressions.AWK_VariableExpression;
import com.eagle.programmar.AWK.Terminals.AWK_KeywordChoice;
import com.eagle.programmar.AWK.Values.AWK_Array;
import com.eagle.programmar.AWK.Values.AWK_Regex;
import com.eagle.programmar.AWK.Values.AWK_StrNum;
import com.eagle.programmar.AWK.Values.AWK_Value;
import com.eagle.tokens.PrimaryOperator;
import com.eagle.tokens.punctuation.PunctuationLeftParen;
import com.eagle.tokens.punctuation.PunctuationRightParen;

public class AWK_SplitFunction extends PrimaryOperator implements EagleRunnable
{
	public @S(10) @DOC("#index-split_0028_0029-function-1") AWK_KeywordChoice SPLIT = new AWK_KeywordChoice("split");
	public @S(20) PunctuationLeftParen leftParen;
	public @S(30) AWK_ArgumentList argList;
	public @S(40) PunctuationRightParen rightParen;

	@Override
	public void interpret(EagleInterpreter interpreter)
	{
		interpreter.pushInt(split(interpreter, argList));
	}

	// The array is cleared and gets elements 1..n; a piece that looks like a number is a numeric string
	public static int split(EagleInterpreter interpreter, AWK_ArgumentList argList)
	{
		int numArgs = (argList.more == null) ? 1 : argList.more.size() + 1;
		if (numArgs < 2 || numArgs > 3)
		{
			throw new RuntimeException("split() takes 2 or 3 arguments, not " + numArgs);
		}
		String str = AWK_Value.toStr(interpreter.getEagleValue(argList.expr));
		AWK_Expression arrayArg = argList.more._elements.get(0).expr;
		if (!(arrayArg.getWhich() instanceof AWK_VariableExpression))
		{
			throw new RuntimeException("The second argument of split() must be an array: " + arrayArg);
		}
		AWK_Variable arrayVar = ((AWK_VariableExpression) arrayArg.getWhich()).variable;
		if (arrayVar.hasSubscript())
		{
			throw new RuntimeException("The second argument of split() must be an array: " + arrayArg);
		}

		ArrayList<String> pieces;
		if (numArgs == 3)
		{
			AWK_Expression fsArg = argList.more._elements.get(1).expr;
			if (fsArg.getWhich() instanceof AWK_PatternExpression)
			{
				pieces = splitRegex(str, AWK_Regex.fromArgument(interpreter, fsArg));
			}
			else
			{
				pieces = splitFS(str, AWK_Value.toStr(interpreter.getEagleValue(fsArg)));
			}
		}
		else
		{
			EagleValue fs = interpreter.findGlobalSymbol("FS");
			pieces = splitFS(str, (fs == null) ? " " : AWK_Value.toStr(fs));
		}

		AWK_Array array = arrayVar.arrayFor(interpreter, arrayVar);
		array.clear();
		for (int i = 0; i < pieces.size(); i++)
		{
			String piece = pieces.get(i);
			EagleValue val = AWK_Value.looksNumeric(piece) ? new AWK_StrNum(piece) : new EagleString(piece);
			array.put(Integer.toString(i + 1), val);
		}
		return pieces.size();
	}

	// FS " " means runs of blanks and newlines, with leading and trailing ones ignored;
	// any other single character is itself; "" splits into characters; longer is a regex
	private static ArrayList<String> splitFS(String str, String fs)
	{
		ArrayList<String> pieces = new ArrayList<String>();
		if (fs.equals(" "))
		{
			for (String piece : str.split("[ \t\n]+"))
			{
				if (piece.length() > 0) pieces.add(piece);
			}
			return pieces;
		}
		if (str.length() == 0) return pieces;
		if (fs.length() == 0)
		{
			for (int i = 0; i < str.length(); i++)
			{
				pieces.add(str.substring(i, i + 1));
			}
			return pieces;
		}
		if (fs.length() == 1)
		{
			return splitRegex(str, Pattern.compile(Pattern.quote(fs)));
		}
		return splitRegex(str, AWK_Regex.compile(fs));
	}

	private static ArrayList<String> splitRegex(String str, Pattern pattern)
	{
		ArrayList<String> pieces = new ArrayList<String>();
		if (str.length() == 0) return pieces;
		Matcher m = pattern.matcher(str);
		int start = 0;
		while (m.find())
		{
			if (m.end() == m.start()) continue; // An empty match does not separate anything
			pieces.add(str.substring(start, m.start()));
			start = m.end();
		}
		pieces.add(str.substring(start));
		return pieces;
	}
}
