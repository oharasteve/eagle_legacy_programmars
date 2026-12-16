// Copyright Eagle Legacy Modernization, 2010-date
// Original author: Steven A. O'Hara, Mar 31, 2024

package com.eagle.programmar.Java.Expressions;

import com.eagle.generate.AdditiveEnum;
import com.eagle.generate.EagleGenerator;
import com.eagle.generate.TypeEnum;
import com.eagle.interpret.EagleInterpreter;
import com.eagle.interpret.EagleRunnable;
import com.eagle.math.EagleValue;
import com.eagle.metrics.Operator2Metrics;
import com.eagle.metrics.Operator2Metrics.Oper2Types;
import com.eagle.programmar.Java.Java_Expression;
import com.eagle.programmar.Java.Java_Generator;
import com.eagle.programmar.Java.Terminals.Java_Number;
import com.eagle.programmar.Java.Terminals.Java_PunctuationChoice;
import com.eagle.tokens.AbstractToken;
import com.eagle.tokens.PrecedenceOperator;
import com.eagle.tokens.interfaces.AbstractExpression;
import com.eagle.tokens.interfaces.AbstractStatement;
import com.eagle.tokens.interfaces.AbstractType;
import com.eagle.tokens.interfaces.AbstractVariable;
import com.eagle.transform.EagleTransformableExpression;
import com.eagle.transform.EagleTransformer;

public class Java_AdditiveExpression extends PrecedenceOperator
		implements EagleRunnable, EagleTransformableExpression
{
	public @S(10) Java_Expression left = new Java_Expression(this, AllowedPrecedence.ATLEAST);
	public @S(20) Java_PunctuationChoice operator = new Java_PunctuationChoice("+", "-");
	public @S(30) Java_Expression right = new Java_Expression(this, AllowedPrecedence.HIGHER);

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

		if (leftValue.isString() || rightValue.isString())
		{
			String leftStr = leftValue.forceStringValue();
			String rightStr = rightValue.forceStringValue();
			switch (oper)
			{
			case "+":
				interpreter.pushStr(leftStr + rightStr);
				return;
			default:
				throw new RuntimeException("Unexpected concatenation operator: " + oper);
			}
		}
		else if (leftValue.isDouble() || rightValue.isDouble())
		{
			double leftDbl = leftValue.forceDoubleValue();
			double rightDbl = rightValue.forceDoubleValue();
			switch (oper)
			{
			case "+":
				interpreter.pushDouble(leftDbl + rightDbl);
				return;
			case "-":
				interpreter.pushDouble(leftDbl - rightDbl);
				return;
			}
		}
		else
		{
			int leftInt = leftValue.forceIntegerValue();
			int rightInt = rightValue.forceIntegerValue();
			switch (oper)
			{
			case "+":
				interpreter.pushInt(leftInt + rightInt);
				return;
			case "-":
				interpreter.pushInt(leftInt - rightInt);
				return;
			}
		}
		throw new RuntimeException("Unexpected additive operator: " + oper);
	}

	@Override
	public AbstractExpression transformExpression(EagleTransformer transformer,
			EagleGenerator<AbstractStatement, AbstractExpression, AbstractVariable, AbstractType> generator)
	{
		AbstractExpression leftExpr = transformer.transformExpression(generator, left);
		AbstractExpression rightExpr = transformer.transformExpression(generator, right);
		Oper2Types types = transformer.findOperator2Metric(operator);

		// Shane branch, Dec 2026: "at " + (pos + 1) joins the text of a computed number
		if (types != null && types._type1 == TypeEnum.STRING
				&& (types._type2 == TypeEnum.INTEGER || types._type2 == TypeEnum.DOUBLE)
				&& right.getWhich() instanceof Java_ParenthesizedExpression)
		{
			rightExpr = generator.newStringFunction(types._type2, rightExpr, this);
		}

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

	public static Java_Expression generateAdditive(Oper2Types types, Java_Expression leftExpr, AdditiveEnum oper,
			Java_Expression rightExpr, AbstractToken source)
	{
		// Don't bother if both are constants, just use the sum (or difference) directly
		AbstractToken whichLeft = leftExpr.getWhich();
		if (whichLeft instanceof Java_Number)
		{
			AbstractToken whichRight = rightExpr.getWhich();
			if (whichRight instanceof Java_Number)
			{
				Java_Number leftNum = (Java_Number) whichLeft;
				Java_Number rightNum = (Java_Number) whichRight;
				try
				{
					int left = Integer.parseInt(leftNum.getValue());
					int right = Integer.parseInt(rightNum.getValue());
					switch (oper)
					{
					case PLUS:
						return Java_Generator.wrapExpression(Java_Number.createNumber(left + right));
					case MINUS:
						return Java_Generator.wrapExpression(Java_Number.createNumber(left - right));
					default:
						// Ignore this case
					}
				}
				catch (Exception ex)
				{
					// Ignore errors
				}
			}
		}

		Java_AdditiveExpression addExpr = new Java_AdditiveExpression();
		addExpr.left = leftExpr;
		addExpr.right = rightExpr;
		switch (oper)
		{
		case PLUS:
			addExpr.operator.setValue("+");
			break;
		case MINUS:
			addExpr.operator.setValue("-");
			break;
		}
		addExpr.setTransformationSource(source);
		return Java_Generator.wrapExpression(addExpr);
	}
}
