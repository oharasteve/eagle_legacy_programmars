// Copyright Eagle Legacy Modernization, 2010-date
// Original author: Steven A. O'Hara, Apr 1, 2024

package com.eagle.programmar.Javascript.Expressions;

import com.eagle.generate.EagleGenerator;
import com.eagle.tokens.AbstractToken;
import com.eagle.programmar.Javascript.Runtime.JsValues;
import com.eagle.programmar.Javascript.Runtime.JsRuntime;
import com.eagle.generate.MultiplicativeEnum;
import com.eagle.interpret.EagleInterpreter;
import com.eagle.interpret.EagleRunnable;
import com.eagle.math.EagleValue;
import com.eagle.metrics.Operator2Metrics;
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
import java.util.ArrayList;
import com.eagle.generate.AdditiveEnum;
import com.eagle.programmar.Javascript.Javascript_Variable;

public class Javascript_MultiplicativeExpression extends PrecedenceOperator
		implements EagleRunnable, EagleTransformableExpression
{
	public @S(10) Javascript_Expression left = new Javascript_Expression(this, AllowedPrecedence.ATLEAST);
	public @S(20) Javascript_PunctuationChoice operator = new Javascript_PunctuationChoice("*", "/", "%");
	public @S(30) Javascript_Expression right = new Javascript_Expression(this, AllowedPrecedence.HIGHER);

	private @SKIP Operator2Metrics _metrics = null;

	@Override
	public AbstractExpression transformExpression(EagleTransformer transformer,
			EagleGenerator<AbstractStatement, AbstractExpression, AbstractVariable, AbstractType> generator)
	{
		AbstractExpression leftExpr = transformer.transformExpression(generator, left);
		AbstractExpression rightExpr = transformer.transformExpression(generator, right);
		switch (operator.toString())
		{
		case "*":
			return generator.newMultiplicativeExpression(leftExpr, MultiplicativeEnum.TIMES, rightExpr, this);
		case "/":
			return generator.newMultiplicativeExpression(leftExpr, MultiplicativeEnum.DIVIDE_TRUNCATE, rightExpr, this);
		case "%":
			return generator.newMultiplicativeExpression(leftExpr, MultiplicativeEnum.REMAINDER, rightExpr, this);
		default:
			throw new RuntimeException("Unexpected multiplicative operator: " + operator);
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

	// Added on the shane branch, Dec 2026: *, / and %, for the TypeScript_Generator
	public static Javascript_Expression generateMultiplicative(Javascript_Expression leftExpr, MultiplicativeEnum oper,
			Javascript_Expression rightExpr, AbstractToken source)
	{
		switch (oper)
		{
		case TIMES:
			return newMultiplicative(leftExpr, "*", rightExpr, source);
		case DIVIDE_NO_TRUNCATE:
			return newMultiplicative(leftExpr, "/", rightExpr, source);
		case DIVIDE_TRUNCATE:
			// A number has no integer division: Math.trunc(a / b), as Java and C divide integers
			ArrayList<Javascript_Expression> args = new ArrayList<Javascript_Expression>();
			args.add(newMultiplicative(leftExpr, "/", rightExpr, source));
			return Javascript_FunctionCall.generateInvocation(Javascript_Variable.newWrittenVariable("Math.trunc"),
					args, null, source);
		case REMAINDER:
			return newMultiplicative(leftExpr, "%", rightExpr, source);
		case MODULUS:
			// Not the same as % which is Remainder. Differs for negative numbers: ((a % b) + b) % b
			Javascript_Expression left = Javascript_Parenthesized_Expression.generateParenthesesIfNeeded(leftExpr, source);
			Javascript_Expression right = Javascript_Parenthesized_Expression.generateParenthesesIfNeeded(rightExpr, source);
			Javascript_Expression rem = Javascript_Parenthesized_Expression.generateParentheses(
					newMultiplicative(left, "%", right, source), source);
			Javascript_Expression plus = Javascript_Parenthesized_Expression.generateParentheses(
					Javascript_AdditiveExpression.generateAdditive(null, rem, AdditiveEnum.PLUS, right, source), source);
			return newMultiplicative(plus, "%", right, source);
		default:
			throw new RuntimeException("Unable to handle: " + oper.toString());
		}
	}

	private static Javascript_Expression newMultiplicative(Javascript_Expression leftExpr, String oper,
			Javascript_Expression rightExpr, AbstractToken source)
	{
		Javascript_MultiplicativeExpression mulExp = new Javascript_MultiplicativeExpression();
		mulExp.left = leftExpr;
		mulExp.operator.setValue(oper);
		// a / (b * c) keeps its parentheses
		mulExp.right = Javascript_Parenthesized_Expression.generateParenthesesIfNeeded(rightExpr, source);
		mulExp.setTransformationSource(source);
		return TypeScript_Generator.wrapExpression(mulExp);
	}
}
