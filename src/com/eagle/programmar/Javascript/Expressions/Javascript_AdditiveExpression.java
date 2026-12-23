// Copyright Eagle Legacy Modernization, 2010-date
// Original author: Steven A. O'Hara, Apr 1, 2024

package com.eagle.programmar.Javascript.Expressions;

import com.eagle.generate.AdditiveEnum;
import com.eagle.tokens.AbstractToken;
import com.eagle.programmar.Javascript.Runtime.JsValues;
import com.eagle.programmar.Javascript.Runtime.JsRuntime;
import com.eagle.generate.EagleGenerator;
import com.eagle.interpret.EagleInterpreter;
import com.eagle.interpret.EagleRunnable;
import com.eagle.math.EagleValue;
import com.eagle.metrics.Operator2Metrics;
import com.eagle.metrics.Operator2Metrics.Oper2Types;
import com.eagle.programmar.Javascript.Javascript_Expression;
import com.eagle.programmar.Javascript.Terminals.Javascript_PunctuationChoice;
import com.eagle.tokens.PrecedenceOperator;
import com.eagle.tokens.interfaces.AbstractExpression;
import com.eagle.tokens.interfaces.AbstractStatement;
import com.eagle.tokens.interfaces.AbstractType;
import com.eagle.tokens.interfaces.AbstractVariable;
import com.eagle.transform.EagleTransformableExpression;
import com.eagle.transform.EagleTransformer;
import com.eagle.programmar.Javascript.TypeScript.TypeScript_Generator;
import com.eagle.programmar.Javascript.Terminals.Javascript_Number;

public class Javascript_AdditiveExpression extends PrecedenceOperator
		implements EagleRunnable, EagleTransformableExpression
{
	public @S(10) Javascript_Expression left = new Javascript_Expression(this, AllowedPrecedence.ATLEAST);
	public @S(20) Javascript_PunctuationChoice operator = new Javascript_PunctuationChoice("+", "-");
	public @S(30) Javascript_Expression right = new Javascript_Expression(this, AllowedPrecedence.HIGHER);

	private @SKIP Operator2Metrics _metrics = null;

	@Override
	public AbstractExpression transformExpression(EagleTransformer transformer,
			EagleGenerator<AbstractStatement, AbstractExpression, AbstractVariable, AbstractType> generator)
	{
		AbstractExpression leftExpr = transformer.transformExpression(generator, left);
		AbstractExpression rightExpr = transformer.transformExpression(generator, right);
		Oper2Types types = transformer.findOperator2Metric(operator);

		switch (operator.toString())
		{
		case "+":
			return generator.newAdditiveExpression(types, leftExpr, AdditiveEnum.PLUS, rightExpr, this);
		case "-":
			return generator.newAdditiveExpression(types, leftExpr, AdditiveEnum.MINUS, rightExpr, this);
		default:
			throw new RuntimeException("Unexpected additive operator: " + operator);
		}
	}

	@Override
	public void interpret(EagleInterpreter interpreter)
	{
		JsRuntime rt = JsRuntime.of(interpreter);
		EagleValue a = rt.eval(left);
		EagleValue b = rt.eval(right);
		String oper = operator.getValue();
		if (_metrics == null) _metrics = new Operator2Metrics(interpreter._metrics, operator, oper);
		_metrics.operated(a.getType(), b.getType());
		interpreter.pushEagleValue(Javascript_AssignmentExpression.combine(oper, a, b));
	}

	// Added on the shane branch, Dec 2026: + and -, for the TypeScript_Generator
	// Does this operator bind less tightly than + does?
	private static boolean isLooser(Javascript_Expression expr)
	{
		AbstractToken which = expr.getWhich();
		return which instanceof Javascript_TrueFalseExpression || which instanceof Javascript_AssignmentExpression
				|| which instanceof Javascript_RelationalExpression || which instanceof Javascript_EqualityExpression
				|| which instanceof Javascript_LogicalAndExpression || which instanceof Javascript_LogicalOrExpression
				|| which instanceof Javascript_BitwiseAndExpression || which instanceof Javascript_BitwiseOrExpression
				|| which instanceof Javascript_LogicalXorExpression || which instanceof Javascript_ShiftExpression
				|| which instanceof Javascript_NullishExpression;
	}

	public static Javascript_Expression generateAdditive(Oper2Types types, Javascript_Expression leftExpr,
			AdditiveEnum oper, Javascript_Expression rightExpr, AbstractToken source)
	{
		// Don't bother if both are constants, just use the sum (or difference) directly
		AbstractToken whichLeft = leftExpr.getWhich();
		AbstractToken whichRight = rightExpr.getWhich();
		if (whichLeft instanceof Javascript_Number && whichRight instanceof Javascript_Number)
		{
			try
			{
				int left = Integer.parseInt(((Javascript_Number) whichLeft).getValue());
				int right = Integer.parseInt(((Javascript_Number) whichRight).getValue());
				int result = (oper == AdditiveEnum.PLUS) ? left + right : left - right;
				return Javascript_Number.generateNumberExpression(Integer.toString(result), source);
			}
			catch (Exception ex)
			{
				// Ignore errors
			}
		}

		Javascript_AdditiveExpression addExpr = new Javascript_AdditiveExpression();
		addExpr.left = isLooser(leftExpr) ? Javascript_Parenthesized_Expression.generateParentheses(leftExpr, source) : leftExpr;
		// "at " + (n + 1): without them the number is joined to the text before the 1 is added
		addExpr.right = isLooser(rightExpr) || whichRight instanceof Javascript_AdditiveExpression
				? Javascript_Parenthesized_Expression.generateParentheses(rightExpr, source) : rightExpr;
		switch (oper)
		{
		case PLUS:
			addExpr.operator.setValue("+");
			break;
		case MINUS:
			addExpr.operator.setValue("-");
			// a - (b + c) and a - (b - c) keep their parentheses
			addExpr.right = Javascript_Parenthesized_Expression.generateParenthesesIfNeeded(rightExpr, source);
			break;
		}
		addExpr.setTransformationSource(source);
		return TypeScript_Generator.wrapExpression(addExpr);
	}
}
