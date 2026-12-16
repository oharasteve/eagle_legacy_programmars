// Copyright Eagle Legacy Modernization LLC, 2010-date
// Original author: Steven A. O'Hara, May 17, 2024

package com.eagle.programmar.AWK.Expressions;

import com.eagle.generate.EagleGenerator;
import com.eagle.generate.NegativeEnum;
import com.eagle.interpret.EagleInterpreter;
import com.eagle.interpret.EagleRunnable;
import com.eagle.math.EagleValue;
import com.eagle.metrics.Operator1Metrics;
import com.eagle.programmar.AWK.AWK_Expression;
import com.eagle.programmar.AWK.Terminals.AWK_Number;
import com.eagle.programmar.AWK.Terminals.AWK_PunctuationChoice;
import com.eagle.programmar.AWK.Values.AWK_Value;
import com.eagle.tokens.PrecedenceOperator.AllowedPrecedence;
import com.eagle.tokens.PrimaryOperator;
import com.eagle.tokens.interfaces.AbstractExpression;
import com.eagle.tokens.interfaces.AbstractStatement;
import com.eagle.tokens.interfaces.AbstractType;
import com.eagle.tokens.interfaces.AbstractVariable;
import com.eagle.transform.EagleTransformableExpression;
import com.eagle.transform.EagleTransformer;

public class AWK_NegativeExpression extends PrimaryOperator
		implements EagleRunnable, EagleTransformableExpression
{
	public @S(10) AWK_PunctuationChoice operator = new AWK_PunctuationChoice("-");
	public @S(20) AWK_Expression expr = new AWK_Expression(AWK_MultiplicativeExpression.class,
			AllowedPrecedence.HIGHER); // -2^2 is -(2^2); -3 + 5 is (-3) + 5

	private @SKIP Operator1Metrics _metrics = null;

	@Override
	public void interpret(EagleInterpreter interpreter)
	{
		EagleValue value = interpreter.getEagleValue(expr);
		String oper = operator.getValue();
		if (_metrics == null)
		{
			_metrics = new Operator1Metrics(interpreter._metrics, operator, oper);
		}
		_metrics.operated(value.getType());
		switch (oper)
		{
		case "-":
			interpreter.pushEagleValue(AWK_Value.number(-AWK_Value.toNumber(value)));
			break;
		default:
			throw new RuntimeException("Unexpected negation operator: " + oper);
		}
	}

	@Override
	public AbstractExpression transformExpression(EagleTransformer transformer,
			EagleGenerator<AbstractStatement, AbstractExpression, AbstractVariable, AbstractType> generator)
	{
		if (expr.getWhich() instanceof AWK_Number && operator.toString().equals("-"))
		{
			// The sign is an operator in the grammar since Dec 2026; -5 is still the number -5
			AWK_Number number = (AWK_Number) expr.getWhich();
			return generator.newNumberExpression("-" + number.getValue(), this);
		}
		AbstractExpression theExpr = transformer.transformExpression(generator, expr);
		switch (operator.toString())
		{
		case "-":
			return generator.newNegativeExpression(NegativeEnum.NEGATIVE, theExpr, this);
		default:
			throw new RuntimeException("Unexpected negation operator: " + operator);
		}
	}
}
