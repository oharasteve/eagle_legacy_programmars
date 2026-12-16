// Copyright Eagle Legacy Modernization LLC, 2010-date
// Original author: Steven A. O'Hara, May 31, 2024

package com.eagle.programmar.Lisp.Operators;

import com.eagle.generate.AdditiveEnum;
import com.eagle.generate.EagleGenerator;
import com.eagle.interpret.EagleInterpreter;
import com.eagle.interpret.EagleRunnable;
import com.eagle.programmar.Lisp.Lisp_Expression;
import com.eagle.programmar.Lisp.Lisp_Transform;
import com.eagle.programmar.Lisp.Terminals.Lisp_PunctuationChoice;
import com.eagle.tokens.PrimaryOperator;
import com.eagle.tokens.interfaces.AbstractExpression;
import com.eagle.tokens.interfaces.AbstractStatement;
import com.eagle.tokens.interfaces.AbstractType;
import com.eagle.tokens.interfaces.AbstractVariable;
import com.eagle.tokens.punctuation.PunctuationLeftParen;
import com.eagle.tokens.punctuation.PunctuationRightParen;
import com.eagle.transform.EagleTransformableExpression;
import com.eagle.transform.EagleTransformer;

public class Lisp_IncrementOperator extends PrimaryOperator
		implements EagleRunnable, EagleTransformableExpression
{
	public @S(10) PunctuationLeftParen leftParen;
	public @S(20) Lisp_PunctuationChoice INCR = new Lisp_PunctuationChoice("1+", "1-");
	public @S(30) Lisp_Expression expr;
	public @S(40) PunctuationRightParen rightParen;

	@Override
	public void interpret(EagleInterpreter interpreter)
	{
		switch (INCR.getValue())
		{
		case "1+":
			int sum = interpreter.getIntValue(expr) + 1;
			interpreter.pushInt(sum);
			return;
		case "1-":
			int diff = interpreter.getIntValue(expr) - 1;
			interpreter.pushInt(diff);
			return;
		default:
			throw new RuntimeException("Unable to handle operator: " + INCR.getValue());
		}
	}

	@Override
	public AbstractExpression transformExpression(EagleTransformer transformer,
			EagleGenerator<AbstractStatement, AbstractExpression, AbstractVariable, AbstractType> generator)
	{
		AbstractExpression operand = Lisp_Transform.transformOperand(transformer, generator, expr);
		AbstractExpression one = generator.newNumberExpression("1", this);
		switch (INCR.getValue())
		{
		case "1+":
			return generator.newAdditiveExpression(null, operand, AdditiveEnum.PLUS, one, this);
		case "1-":
			return generator.newAdditiveExpression(null, operand, AdditiveEnum.MINUS, one, this);
		default:
			throw new RuntimeException("Unable to handle operator: " + INCR.getValue());
		}
	}
}
