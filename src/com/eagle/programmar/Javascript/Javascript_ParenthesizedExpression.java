// Copyright Eagle Legacy Modernization, LLC, 2010-date
// Original author: Steven A. O'Hara, Aug 22, 2016

package com.eagle.programmar.Javascript;

import com.eagle.interpret.EagleInterpreter;
import com.eagle.interpret.EagleRunnable;
import com.eagle.tokens.SeparatedList;
import com.eagle.tokens.TokenSequence;
import com.eagle.tokens.punctuation.PunctuationComma;
import com.eagle.tokens.punctuation.PunctuationLeftParen;
import com.eagle.tokens.punctuation.PunctuationRightParen;
import java.util.ArrayList;

public class Javascript_ParenthesizedExpression extends TokenSequence implements EagleRunnable
{
	public @S(10) PunctuationLeftParen leftParen;
	public @S(20) @OPT @NOSPACE SeparatedList<Javascript_Expression, PunctuationComma> expressions;
	public @S(30) @OPT @NOSPACE PunctuationComma comma;
	public @S(40) @NOSPACE PunctuationRightParen rightParen;

	@Override
	public void interpret(EagleInterpreter interpreter)
	{
		interpreter.tryToInterpret(expressions.first());
	}

	// Added on the shane branch, Dec 2026: the arguments of a call, for the TypeScript_Generator
	public static Javascript_ParenthesizedExpression generateArguments(ArrayList<Javascript_Expression> args)
	{
		Javascript_ParenthesizedExpression parens = new Javascript_ParenthesizedExpression();
		parens.leftParen = new PunctuationLeftParen();
		parens.rightParen = new PunctuationRightParen();
		if (args != null && args.size() > 0)
		{
			parens.expressions = new SeparatedList<Javascript_Expression, PunctuationComma>();
			parens.expressions.setPresent(true);
			for (int i = 0; i < args.size(); i++)
			{
				if (i > 0)
				{
					parens.expressions.addSecondaryElement(new PunctuationComma());
				}
				parens.expressions.addPrimaryElement(args.get(i));
			}
		}
		return parens;
	}
}
