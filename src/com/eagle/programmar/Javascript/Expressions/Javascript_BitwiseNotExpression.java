// Copyright Eagle Legacy Modernization, 2010-date
// Original author: Steven A. O'Hara, Apr 1, 2024

package com.eagle.programmar.Javascript.Expressions;

import com.eagle.generate.EagleGenerator;
import com.eagle.tokens.AbstractToken;
import com.eagle.math.EagleValue;
import com.eagle.programmar.Javascript.Runtime.JsValues;
import com.eagle.programmar.Javascript.Runtime.JsRuntime;
import com.eagle.interpret.EagleInterpreter;
import com.eagle.interpret.EagleRunnable;
import com.eagle.programmar.Javascript.Javascript_Expression;
import com.eagle.programmar.Javascript.Terminals.Javascript_Punctuation;
import com.eagle.tokens.PrimaryOperator;
import com.eagle.tokens.interfaces.AbstractExpression;
import com.eagle.tokens.interfaces.AbstractStatement;
import com.eagle.tokens.interfaces.AbstractType;
import com.eagle.tokens.interfaces.AbstractVariable;
import com.eagle.transform.EagleTransformableExpression;
import com.eagle.transform.EagleTransformer;
import com.eagle.programmar.Javascript.TypeScript.TypeScript_Generator;

public class Javascript_BitwiseNotExpression extends PrimaryOperator
		implements EagleRunnable, EagleTransformableExpression
{
	public @S(10) Javascript_Punctuation logicalNotOperator = new Javascript_Punctuation('~');
	public @S(20) @NOSPACE Javascript_Expression expr;

	@Override
	public AbstractExpression transformExpression(EagleTransformer transformer,
			EagleGenerator<AbstractStatement, AbstractExpression, AbstractVariable, AbstractType> generator)
	{
		AbstractExpression theExpr = transformer.transformExpression(generator, expr);
		return generator.newLogicalNotExpression(theExpr, this);
	}

	@Override
	public void interpret(EagleInterpreter interpreter)
	{
		interpreter.pushEagleValue(JsValues.num(~(int) JsValues.toNumber(JsRuntime.of(interpreter).eval(expr))));
	}

	// Added on the shane branch, Dec 2026: for the TypeScript_Generator
	public static Javascript_Expression generateBitwiseNot(Javascript_Expression expr, AbstractToken source)
	{
		Javascript_BitwiseNotExpression notExpr = new Javascript_BitwiseNotExpression();
		notExpr.expr = Javascript_Parenthesized_Expression.generateParenthesesIfNeeded(expr, source);
		notExpr.setTransformationSource(source);
		return TypeScript_Generator.wrapExpression(notExpr);
	}
}
