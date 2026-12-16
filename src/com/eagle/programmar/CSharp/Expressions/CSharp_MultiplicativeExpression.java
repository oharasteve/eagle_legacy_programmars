// Copyright Eagle Legacy Modernization, 2010-date
// Original author: Steven A. O'Hara, Apr 1, 2024

package com.eagle.programmar.CSharp.Expressions;

import com.eagle.generate.AdditiveEnum;
import com.eagle.generate.EagleGenerator;
import com.eagle.generate.MultiplicativeEnum;
import com.eagle.interpret.EagleInterpreter;
import com.eagle.interpret.EagleRunnable;
import com.eagle.math.EagleValue;
import com.eagle.metrics.Operator2Metrics;
import com.eagle.programmar.CSharp.CSharp_Expression;
import com.eagle.programmar.CSharp.CSharp_Generator;
import com.eagle.programmar.CSharp.CSharp_Type;
import com.eagle.programmar.CSharp.Terminals.CSharp_PunctuationChoice;
import com.eagle.tokens.AbstractToken;
import com.eagle.tokens.PrecedenceOperator;
import com.eagle.tokens.interfaces.AbstractExpression;
import com.eagle.tokens.interfaces.AbstractStatement;
import com.eagle.tokens.interfaces.AbstractType;
import com.eagle.tokens.interfaces.AbstractVariable;
import com.eagle.transform.EagleTransformableExpression;
import com.eagle.transform.EagleTransformer;

public class CSharp_MultiplicativeExpression extends PrecedenceOperator
		implements EagleRunnable, EagleTransformableExpression
{
	public @S(10) CSharp_Expression left = new CSharp_Expression(this, AllowedPrecedence.ATLEAST);
	public @S(20) @DOC("operators/arithmetic-operators") CSharp_PunctuationChoice operator = new CSharp_PunctuationChoice(
			"*", "/", "%");
	public @S(30) CSharp_Expression right = new CSharp_Expression(this, AllowedPrecedence.HIGHER);

	private @SKIP Operator2Metrics _metrics = null;

	@Override
	public void interpret(EagleInterpreter interpreter)
	{
		EagleValue leftValue = interpreter.getEagleValue(left);
		EagleValue rightValue = interpreter.getEagleValue(right);
		String oper = operator.toString();

		if (_metrics == null)
		{
			_metrics = new Operator2Metrics(interpreter._metrics, operator, oper);
		}
		_metrics.operated(leftValue.getType(), rightValue.getType());

		// Added on the shane branch, Dec 2026: a double on either side makes it double arithmetic
		if (leftValue.isDouble() || rightValue.isDouble())
		{
			double leftDbl = leftValue.forceDoubleValue();
			double rightDbl = rightValue.forceDoubleValue();
			switch (oper)
			{
			case "*":
				interpreter.pushDouble(leftDbl * rightDbl);
				return;
			case "/":
				interpreter.pushDouble(leftDbl / rightDbl);
				return;
			case "%":
				interpreter.pushDouble(leftDbl % rightDbl);
				return;
			}
		}

		int leftInt = leftValue.forceIntegerValue();
		int rightInt = rightValue.forceIntegerValue();
		switch (oper)
		{
		case "*":
			interpreter.pushInt(leftInt * rightInt);
			return;
		case "/":
			interpreter.pushInt(leftInt / rightInt);
			return;
		case "%":
			interpreter.pushInt(leftInt % rightInt);
			return;
		}
		throw new RuntimeException("Unexpected multiplicative operator: " + oper);
	}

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

	public static CSharp_Expression generateMultiplicative(
			CSharp_Expression leftExpr, MultiplicativeEnum oper,
			CSharp_Expression rightExpr, AbstractToken source)
	{
		CSharp_MultiplicativeExpression multExpr = new CSharp_MultiplicativeExpression();
		multExpr.left = leftExpr;
		multExpr.right = rightExpr;
		switch (oper)
		{
		case TIMES:
			multExpr.operator.setValue("*");
			break;
		case DIVIDE_TRUNCATE:
			multExpr.operator.setValue("/");
			break;
		case DIVIDE_NO_TRUNCATE:
			multExpr.operator.setValue("/");
			CSharp_Type type = CSharp_Type.newPrimitiveType("double");
			multExpr.right = CSharp_CastExpression.newCastExpression(type, rightExpr, source);
			break;
		case MODULUS:
			// Not the same as % which is Remainder. Differs for negative numbers.
			// a mod b = (a rem b + b) rem b
			CSharp_Expression aRemb = generateMultiplicative(leftExpr, MultiplicativeEnum.REMAINDER, rightExpr, source);
			CSharp_Expression aRembPlusb = CSharp_AdditiveExpression.generateAdditive(null, aRemb, AdditiveEnum.PLUS, rightExpr, source);
			multExpr.left = CSharp_ParenthesizedExpression.generateParentheses(aRembPlusb, source);
			multExpr.operator.setValue("%");
			break;
		case REMAINDER:
			multExpr.operator.setValue("%");
			break;
		default:
			throw new RuntimeException("Unable to handle: " + oper);
		}
		multExpr.setTransformationSource(source);
		return CSharp_Generator.wrapExpression(multExpr);
	}
}
