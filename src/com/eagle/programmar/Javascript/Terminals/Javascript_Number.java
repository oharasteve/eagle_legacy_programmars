// Copyright Eagle Legacy Modernization, 2010-date
// Original author: Steven A. O'Hara, Jul 10, 2011

package com.eagle.programmar.Javascript.Terminals;

import com.eagle.interpret.EagleInterpreter;
import com.eagle.tokens.terminals.TerminalNumberToken;
import com.eagle.programmar.Javascript.TypeScript.TypeScript_Generator;
import com.eagle.tokens.AbstractToken;
import com.eagle.programmar.Javascript.Javascript_Expression;

public class Javascript_Number extends TerminalNumberToken
{
	public Javascript_Number()
	{
		super("eE", "n", true, true, '_'); // the underscore is ignorable: 60_000 (Oct 2026, shane branch)
	}

	/** 1e21 and 3000000000 are numbers too: what an int cannot hold is read as a double (Dec 2026, shane branch) */
	@Override
	public void interpret(EagleInterpreter interpreter)
	{
		if (_numberAsText.indexOf('.') < 0)
		{
			try
			{
				interpreter.pushInt(Integer.parseInt(_numberAsText));
				return;
			}
			catch (NumberFormatException ex)
			{
				try
				{
					interpreter.pushDouble(Double.parseDouble(_numberAsText));
					return;
				}
				catch (NumberFormatException ex2)
				{
					// fall through to the engine's own message
				}
			}
		}
		super.interpret(interpreter);
	}

	// Added on the shane branch, Dec 2026: for the TypeScript_Generator
	public static Javascript_Number generateNumber(String value, AbstractToken source)
	{
		Javascript_Number num = new Javascript_Number();
		num.setValue(value);
		num.setTransformationSource(source);
		return num;
	}

	public static Javascript_Expression generateNumberExpression(String value, AbstractToken source)
	{
		return TypeScript_Generator.wrapExpression(generateNumber(value, source));
	}
}
