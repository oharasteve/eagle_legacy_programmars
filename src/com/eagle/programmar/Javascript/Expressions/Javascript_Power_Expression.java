// Copyright Eagle Legacy Modernization, 2010-date
// Original author: Steven A. O'Hara, Apr 1, 2024

package com.eagle.programmar.Javascript.Expressions;

import com.eagle.programmar.Javascript.Javascript_Expression;
import com.eagle.interpret.EagleInterpreter;
import com.eagle.interpret.EagleRunnable;
import com.eagle.tokens.AbstractToken;
import com.eagle.math.EagleValue;
import com.eagle.programmar.Javascript.Runtime.JsValues;
import com.eagle.programmar.Javascript.Runtime.JsRuntime;
import com.eagle.programmar.Javascript.Terminals.Javascript_Punctuation;
import com.eagle.tokens.PrecedenceOperator;
import com.eagle.programmar.Javascript.TypeScript.TypeScript_Generator;

public class Javascript_Power_Expression extends PrecedenceOperator implements EagleRunnable
{
	public @S(10) Javascript_Expression left = new Javascript_Expression(this, AllowedPrecedence.HIGHER);
	public @S(20) Javascript_Punctuation stars = new Javascript_Punctuation("**");
	public @S(30) Javascript_Expression right = new Javascript_Expression(this, AllowedPrecedence.ATLEAST);

	@Override
	public void interpret(EagleInterpreter interpreter)
	{
		JsRuntime rt = JsRuntime.of(interpreter);
		EagleValue a = rt.eval(left);
		EagleValue b = rt.eval(right);
		String oper = "**";
		interpreter.pushEagleValue(Javascript_AssignmentExpression.combine(oper, a, b));
	}

	// Added on the shane branch, Dec 2026: a ** b, for the TypeScript_Generator
	public static Javascript_Expression generatePower(Javascript_Expression leftExpr, Javascript_Expression rightExpr,
			AbstractToken source)
	{
		Javascript_Power_Expression power = new Javascript_Power_Expression();
		power.left = Javascript_Parenthesized_Expression.generateParenthesesIfNeeded(leftExpr, source);
		power.right = Javascript_Parenthesized_Expression.generateParenthesesIfNeeded(rightExpr, source);
		power.setTransformationSource(source);
		return TypeScript_Generator.wrapExpression(power);
	}
}
