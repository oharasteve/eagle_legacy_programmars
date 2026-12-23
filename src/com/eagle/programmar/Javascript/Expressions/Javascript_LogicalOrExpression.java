// Copyright Eagle Legacy Modernization, 2010-date
// Original author: Steven A. O'Hara, Apr 1, 2024

package com.eagle.programmar.Javascript.Expressions;

import com.eagle.generate.EagleGenerator;
import com.eagle.tokens.AbstractToken;
import com.eagle.math.EagleValue;
import com.eagle.programmar.Javascript.Runtime.JsValues;
import com.eagle.programmar.Javascript.Runtime.JsRuntime;
import com.eagle.generate.LogicalOrEnum;
import com.eagle.interpret.EagleInterpreter;
import com.eagle.interpret.EagleRunnable;
import com.eagle.programmar.Javascript.Javascript_Expression;
import com.eagle.programmar.Javascript.Terminals.Javascript_Punctuation;
import com.eagle.tokens.PrecedenceOperator;
import com.eagle.tokens.interfaces.AbstractExpression;
import com.eagle.tokens.interfaces.AbstractStatement;
import com.eagle.tokens.interfaces.AbstractType;
import com.eagle.tokens.interfaces.AbstractVariable;
import com.eagle.transform.EagleTransformableExpression;
import com.eagle.transform.EagleTransformer;
import com.eagle.programmar.Javascript.TypeScript.TypeScript_Generator;

public class Javascript_LogicalOrExpression extends PrecedenceOperator
		implements EagleRunnable, EagleTransformableExpression
{
	public @S(10) Javascript_Expression left = new Javascript_Expression(this, AllowedPrecedence.ATLEAST);
	public @S(20) Javascript_Punctuation orOperator = new Javascript_Punctuation("||");
	public @S(30) Javascript_Expression right = new Javascript_Expression(this, AllowedPrecedence.HIGHER);

	@Override
	public AbstractExpression transformExpression(EagleTransformer transformer,
			EagleGenerator<AbstractStatement, AbstractExpression, AbstractVariable, AbstractType> generator)
	{
		AbstractExpression leftExpr = transformer.transformExpression(generator, left);
		AbstractExpression rightExpr = transformer.transformExpression(generator, right);
		return generator.newLogicalOrExpression(leftExpr, LogicalOrEnum.OR, rightExpr, this);
	}

	@Override
	public void interpret(EagleInterpreter interpreter)
	{
		JsRuntime rt = JsRuntime.of(interpreter);
		EagleValue a = rt.eval(left);
		interpreter.pushEagleValue(JsValues.truthy(a) ? a : rt.eval(right));
	}

	// Added on the shane branch, Dec 2026: for the TypeScript_Generator
	public static Javascript_Expression generateLogicalOr(Javascript_Expression leftExpr, LogicalOrEnum oper,
			Javascript_Expression rightExpr, AbstractToken source)
	{
		if (oper == LogicalOrEnum.XOR)
		{
			// TypeScript has no ^ for booleans: two booleans differ
			Javascript_Expression differ = Javascript_EqualityExpression.generateEquality(
					leftExpr, "!==", rightExpr, source);
			return Javascript_Parenthesized_Expression.generateParentheses(differ, source);
		}

		Javascript_LogicalOrExpression orExpr = new Javascript_LogicalOrExpression();
		orExpr.left = leftExpr;
		orExpr.right = rightExpr;
		orExpr.setTransformationSource(source);
		return TypeScript_Generator.wrapExpression(orExpr);
	}
}
