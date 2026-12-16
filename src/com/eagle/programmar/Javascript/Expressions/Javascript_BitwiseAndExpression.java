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
import com.eagle.generate.BitwiseEnum;

public class Javascript_BitwiseAndExpression extends PrecedenceOperator implements EagleRunnable
{
	public @S(10) Javascript_Expression left = new Javascript_Expression(this, AllowedPrecedence.ATLEAST);
	public @S(20) Javascript_Punctuation bitwiseAndOperator = new Javascript_Punctuation('&');
	public @S(30) Javascript_Expression right = new Javascript_Expression(this, AllowedPrecedence.HIGHER);

	@Override
	public void interpret(EagleInterpreter interpreter)
	{
		JsRuntime rt = JsRuntime.of(interpreter);
		EagleValue a = rt.eval(left);
		EagleValue b = rt.eval(right);
		String oper = "&";
		interpreter.pushEagleValue(Javascript_AssignmentExpression.combine(oper, a, b));
	}

	// Added on the shane branch, Dec 2026: &, | and ^, for the TypeScript_Generator
	public static Javascript_Expression generateBitwise(Javascript_Expression leftExpr, BitwiseEnum oper,
			Javascript_Expression rightExpr, AbstractToken source)
	{
		switch (oper)
		{
		case AND:
			Javascript_BitwiseAndExpression andExpr = new Javascript_BitwiseAndExpression();
			andExpr.left = leftExpr;
			andExpr.right = rightExpr;
			andExpr.setTransformationSource(source);
			return TypeScript_Generator.wrapExpression(andExpr);
		case OR:
			Javascript_BitwiseOrExpression orExpr = new Javascript_BitwiseOrExpression();
			orExpr.left = leftExpr;
			orExpr.right = rightExpr;
			orExpr.setTransformationSource(source);
			return TypeScript_Generator.wrapExpression(orExpr);
		case XOR:
			Javascript_LogicalXorExpression xorExpr = new Javascript_LogicalXorExpression();
			xorExpr.left = leftExpr;
			xorExpr.right = rightExpr;
			xorExpr.setTransformationSource(source);
			return TypeScript_Generator.wrapExpression(xorExpr);
		default:
			throw new RuntimeException("Unexpected bitwise operator: " + oper);
		}
	}
}
