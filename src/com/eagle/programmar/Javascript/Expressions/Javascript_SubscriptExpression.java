// Copyright Eagle Legacy Modernization, 2010-date
// Original author: Steven A. O'Hara, Apr 1, 2024

package com.eagle.programmar.Javascript.Expressions;

import com.eagle.programmar.Javascript.TypeScript.TypeScript_Generator;
import com.eagle.tokens.AbstractToken;
import com.eagle.programmar.Javascript.Javascript_Expression;
import com.eagle.tokens.PrecedenceOperator;
import com.eagle.tokens.punctuation.PunctuationLeftBracket;
import com.eagle.tokens.punctuation.PunctuationRightBracket;

public class Javascript_SubscriptExpression extends PrecedenceOperator
{
	public @S(10) Javascript_Expression expr = new Javascript_Expression(this, AllowedPrecedence.ATLEAST);
	public @S(20) PunctuationLeftBracket leftBracket;
	public @S(30) Javascript_Expression subscr = new Javascript_Expression(this, AllowedPrecedence.HIGHER);
	public @S(40) PunctuationRightBracket rightBracket;

	// Added on the shane branch, Dec 2026: list[index], for the TypeScript_Generator
	public static Javascript_Expression generateSubscript(Javascript_Expression list, Javascript_Expression index, AbstractToken source)
	{
		Javascript_SubscriptExpression sub = new Javascript_SubscriptExpression();
		sub.expr = Javascript_Parenthesized_Expression.generateParenthesesIfNeeded(list, source);
		sub.leftBracket = new PunctuationLeftBracket();
		sub.subscr = index;
		sub.rightBracket = new PunctuationRightBracket();
		sub.setTransformationSource(source);
		return TypeScript_Generator.wrapExpression(sub);
	}
}
