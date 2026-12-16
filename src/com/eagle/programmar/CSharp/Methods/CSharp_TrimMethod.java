// Copyright Eagle Legacy Modernization, 2010-date
// Original author: Steven A. O'Hara, Jun 8, 2025

package com.eagle.programmar.CSharp.Methods;

import com.eagle.interpret.EagleInterpreter;
import com.eagle.interpret.EagleRunnable;
import com.eagle.programmar.CSharp.CSharp_Expression;
import com.eagle.programmar.CSharp.CSharp_Generator;
import com.eagle.programmar.CSharp.Terminals.CSharp_Keyword;
import com.eagle.tokens.AbstractToken;
import com.eagle.tokens.PrecedenceOperator;
import com.eagle.tokens.punctuation.PunctuationLeftParen;
import com.eagle.tokens.punctuation.PunctuationPeriod;
import com.eagle.tokens.punctuation.PunctuationRightParen;

public class CSharp_TrimMethod extends PrecedenceOperator
		implements EagleRunnable
{
	public @S(10) CSharp_Expression expression = new CSharp_Expression(this, AllowedPrecedence.ATLEAST);
	public @S(20) @NOSPACE PunctuationPeriod dot;
	public @S(30) @NOSPACE CSharp_Keyword TRIM = new CSharp_Keyword("Trim");
	public @S(40) @NOSPACE PunctuationLeftParen leftParen;
	public @S(50) @NOSPACE PunctuationRightParen rightParen;

	@Override
	public void interpret(EagleInterpreter interpreter)
	{
		// Changed on the shane branch, Dec 2026: was the length, not the trimmed string
		String leftStr = interpreter.getStrValue(expression);
		interpreter.pushStr(CSharp_TrimEndMethod.trim(leftStr, null, true, true));
	}

	public static CSharp_Expression generateTrim(CSharp_Expression expr, AbstractToken source)
	{
		CSharp_TrimMethod trimMethod = new CSharp_TrimMethod();
		trimMethod.expression = expr;
		trimMethod.dot = new PunctuationPeriod();
		trimMethod.leftParen = new PunctuationLeftParen();
		trimMethod.rightParen = new PunctuationRightParen();

		trimMethod.setTransformationSource(source);
		return CSharp_Generator.wrapExpression(trimMethod);
	}
}
