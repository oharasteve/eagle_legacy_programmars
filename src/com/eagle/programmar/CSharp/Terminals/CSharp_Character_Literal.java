// Copyright Eagle Legacy Modernization, 2010-date
// Original author: Steven A. O'Hara, Jul 6, 2015

package com.eagle.programmar.CSharp.Terminals;

import com.eagle.interpret.EagleInterpreter;
import com.eagle.tokens.AbstractToken;
import com.eagle.tokens.terminals.TerminalLiteralToken;

public class CSharp_Character_Literal extends TerminalLiteralToken
{
	public CSharp_Character_Literal()
	{
		super("'", true, '\\', false, false);
	}

	// Added on the shane branch, Dec 2026: '\n', '\\', '\'' mean what they mean in C#
	@Override
	public void interpret(EagleInterpreter interpreter)
	{
		String txt = toString();
		if (txt != null && txt.length() >= 2 && txt.charAt(0) == '\'' && txt.charAt(txt.length() - 1) == '\'')
		{
			interpreter.pushStr(CSharp_LiteralExpression.unescape(txt.substring(1, txt.length() - 1)));
			return;
		}
		super.interpret(interpreter);
	}

	public CSharp_Character_Literal generateCharLiteral(String value, AbstractToken source)
	{
		this.setValue(value);
		this.setTransformationSource(source);
		return this;
	}
}