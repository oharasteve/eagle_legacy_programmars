// Copyright Eagle Legacy Modernization, 2010-date
// Original author: Steven A. O'Hara, Apr 1, 2024

package com.eagle.programmar.Javascript.Expressions;

import com.eagle.generate.EagleGenerator;
import com.eagle.interpret.EagleInterpreter;
import com.eagle.interpret.EagleRunnable;
import com.eagle.programmar.Javascript.Javascript_ParenthesizedExpression;
import com.eagle.tokens.PrimaryOperator;
import com.eagle.tokens.interfaces.AbstractExpression;
import com.eagle.tokens.interfaces.AbstractStatement;
import com.eagle.tokens.interfaces.AbstractType;
import com.eagle.tokens.interfaces.AbstractVariable;
import com.eagle.transform.EagleTransformableExpression;
import com.eagle.transform.EagleTransformer;
import com.eagle.programmar.Javascript.TypeScript.TypeScript_Generator;
import com.eagle.tokens.AbstractToken;
import java.util.ArrayList;
import com.eagle.programmar.Javascript.Functions.Javascript_StringFunction;
import com.eagle.programmar.Javascript.Terminals.Javascript_Literal;
import com.eagle.programmar.Javascript.Terminals.Javascript_Number;
import com.eagle.programmar.Javascript.Terminals.Javascript_HexNumber;
import com.eagle.programmar.Javascript.Javascript_Expression;

public class Javascript_Parenthesized_Expression extends PrimaryOperator
		implements EagleRunnable, EagleTransformableExpression
{
	public @S(10) Javascript_ParenthesizedExpression expression;

	@Override
	public void interpret(EagleInterpreter interpreter)
	{
		interpreter.tryToInterpret(expression);
	}

	@Override
	public AbstractExpression transformExpression(EagleTransformer transformer,
			EagleGenerator<AbstractStatement, AbstractExpression, AbstractVariable, AbstractType> generator)
	{
		AbstractExpression theExpr = transformer.transformExpression(generator,
				expression.expressions.first());
		return generator.newParenthesizedExpression(theExpr, this);
	}

	// Added on the shane branch, Dec 2026: parentheses, for the TypeScript_Generator
	public static Javascript_Expression generateParentheses(Javascript_Expression expr, AbstractToken source)
	{
		if (expr.getWhich() instanceof Javascript_Parenthesized_Expression) return expr;

		ArrayList<Javascript_Expression> exprs = new ArrayList<Javascript_Expression>();
		exprs.add(expr);
		Javascript_Parenthesized_Expression parensExpr = new Javascript_Parenthesized_Expression();
		parensExpr.expression = Javascript_ParenthesizedExpression.generateArguments(exprs);
		parensExpr.setTransformationSource(source);
		return TypeScript_Generator.wrapExpression(parensExpr);
	}

	// Parentheses around an operand the generator puts under a new operator, unless it is a single thing already
	public static Javascript_Expression generateParenthesesIfNeeded(Javascript_Expression expr, AbstractToken source)
	{
		AbstractToken which = expr.getWhich();
		if (which instanceof Javascript_VariableExpression || which instanceof Javascript_FunctionCall
				|| which instanceof Javascript_Parenthesized_Expression || which instanceof Javascript_Literal
				|| which instanceof Javascript_HexNumber || which instanceof Javascript_SimpleArray
				|| which instanceof Javascript_BuiltInVar || which instanceof Javascript_StringFunction
				|| which instanceof Javascript_Subfield)
		{
			return expr;
		}
		if (which instanceof Javascript_Number && !((Javascript_Number) which).getValue().startsWith("-"))
		{
			return expr;
		}
		return generateParentheses(expr, source);
	}

	// The expression inside, when the parentheses add nothing (around a whole condition)
	public static Javascript_Expression removeParentheses(Javascript_Expression expr)
	{
		AbstractToken which = expr.getWhich();
		if (which instanceof Javascript_Parenthesized_Expression)
		{
			Javascript_Parenthesized_Expression parens = (Javascript_Parenthesized_Expression) which;
			if (parens.expression.expressions != null && parens.expression.expressions.getPrimaryCount() == 1)
			{
				return (Javascript_Expression) parens.expression.expressions.getPrimaryElement(0);
			}
		}
		return expr;
	}
}
