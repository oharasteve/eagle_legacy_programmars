// Copyright Eagle Legacy Modernization, 2010-date
// Original author: Steven A. O'Hara, Dec 18, 2010

package com.eagle.programmar.CSharp.Terminals;

import com.eagle.interpret.EagleInterpreter;
import com.eagle.programmar.CSharp.CSharp_Expression;
import com.eagle.programmar.CSharp.CSharp_Generator;
import com.eagle.tokens.AbstractToken;
import com.eagle.tokens.terminals.TerminalNumberToken;

public class CSharp_Number extends TerminalNumberToken
{
	public CSharp_Number()
	{
		super("Ee", "LlFfDdUuMm", true, false, '?');
	}

	// Added on the shane branch, Dec 2026: 1e20, 1_000, 2.5f, 10L as C# reads them
	@Override
	public void interpret(EagleInterpreter interpreter)
	{
		String txt = _numberAsText.replace("_", "");
		String lower = txt.toLowerCase();
		if (lower.endsWith("f") || lower.endsWith("d") || lower.endsWith("m"))
		{
			interpreter.pushDouble(Double.parseDouble(txt.substring(0, txt.length() - 1)));
			return;
		}
		while (lower.endsWith("l") || lower.endsWith("u"))
		{
			txt = txt.substring(0, txt.length() - 1);
			lower = lower.substring(0, lower.length() - 1);
		}
		if (lower.indexOf('.') >= 0 || lower.indexOf('e') >= 0)
		{
			interpreter.pushDouble(Double.parseDouble(txt));
			return;
		}
		interpreter.pushInt(Integer.parseInt(txt));
	}

	public static CSharp_Number createNumber(int value)
	{
		return generateNumber(Integer.toString(value), null);
	}
	
	public static CSharp_Number generateNumber(String value, AbstractToken source)
	{
		CSharp_Number num = new CSharp_Number();
		num.setValue(value);
		num.setTransformationSource(source);
		return num;
	}

	public static CSharp_Expression generateNumberExpression(String value, AbstractToken source)
	{
		return CSharp_Generator.wrapExpression(generateNumber(value, source));
	}
}
