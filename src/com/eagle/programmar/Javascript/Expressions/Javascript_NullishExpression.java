// Copyright Eagle Legacy Modernization, 2010-date
// Original author: Steven A. O'Hara, Sep 26, 2026
// Interpretation added on the shane branch, Oct 2026: a ?? b evaluates b only when a is null or undefined.

package com.eagle.programmar.Javascript.Expressions;

import com.eagle.programmar.Javascript.TypeScript.TypeScript_Generator;
import com.eagle.tokens.AbstractToken;
import com.eagle.interpret.EagleInterpreter;
import com.eagle.interpret.EagleRunnable;
import com.eagle.math.EagleValue;
import com.eagle.programmar.Javascript.Javascript_Expression;
import com.eagle.programmar.Javascript.Runtime.JsRuntime;
import com.eagle.programmar.Javascript.Runtime.JsValues;
import com.eagle.programmar.Javascript.Terminals.Javascript_Punctuation;
import com.eagle.tokens.PrecedenceOperator;

public class Javascript_NullishExpression extends PrecedenceOperator implements EagleRunnable
{
	public @S(10) Javascript_Expression left = new Javascript_Expression(this, AllowedPrecedence.ATLEAST);
	public @S(20) Javascript_Punctuation questions = new Javascript_Punctuation("??");
	public @S(30) Javascript_Expression right = new Javascript_Expression(this, AllowedPrecedence.HIGHER);

	@Override
	public void interpret(EagleInterpreter interpreter)
	{
		JsRuntime rt = JsRuntime.of(interpreter);
		EagleValue a = rt.eval(left);
		interpreter.pushEagleValue(JsValues.isNullish(a) ? rt.eval(right) : a);
	}

	// Added on the shane branch, Dec 2026: (value ?? otherwise), for the TypeScript_Generator
	public static Javascript_Expression generateNullish(Javascript_Expression value, Javascript_Expression otherwise, AbstractToken source)
	{
		Javascript_NullishExpression nullish = new Javascript_NullishExpression();
		nullish.left = value;
		nullish.right = Javascript_Parenthesized_Expression.generateParenthesesIfNeeded(otherwise, source);
		nullish.setTransformationSource(source);
		return Javascript_Parenthesized_Expression.generateParentheses(TypeScript_Generator.wrapExpression(nullish), source);
	}
}
