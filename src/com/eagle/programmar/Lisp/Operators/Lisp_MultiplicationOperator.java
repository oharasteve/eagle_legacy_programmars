// Copyright Eagle Legacy Modernization LLC, 2010-date
// Original author: Steven A. O'Hara, May 31, 2024

package com.eagle.programmar.Lisp.Operators;

import com.eagle.generate.EagleGenerator;
import com.eagle.generate.MultiplicativeEnum;
import com.eagle.interpret.EagleInterpreter;
import com.eagle.interpret.EagleRunnable;
import com.eagle.programmar.Lisp.Lisp_Expression;
import com.eagle.programmar.Lisp.Lisp_Transform;
import com.eagle.programmar.Lisp.Terminals.Lisp_PunctuationChoice;
import com.eagle.tokens.PrimaryOperator;
import com.eagle.tokens.TokenList;
import com.eagle.tokens.interfaces.AbstractExpression;
import com.eagle.tokens.interfaces.AbstractStatement;
import com.eagle.tokens.interfaces.AbstractType;
import com.eagle.tokens.interfaces.AbstractVariable;
import com.eagle.tokens.punctuation.PunctuationLeftParen;
import com.eagle.tokens.punctuation.PunctuationRightParen;
import com.eagle.transform.EagleTransformableExpression;
import com.eagle.transform.EagleTransformer;

public class Lisp_MultiplicationOperator extends PrimaryOperator
		implements EagleRunnable, EagleTransformableExpression
{
	public @S(10) PunctuationLeftParen leftParen;
	public @S(20) Lisp_PunctuationChoice TIMES = new Lisp_PunctuationChoice("*", "**", "***", "/", "//", "///");
	public @S(30) TokenList<Lisp_Expression> exprs;
	public @S(40) PunctuationRightParen rightParen;

	@Override
	public void interpret(EagleInterpreter interpreter)
	{
		switch (TIMES.getValue())
		{
		case "*":
			int product = 1;
			for (Lisp_Expression expr : exprs._elements)
			{
				product *= interpreter.getIntValue(expr);
			}
			interpreter.pushInt(product);
			return;
		case "/":
			int quotient = 0;
			boolean first = true;
			for (Lisp_Expression expr : exprs._elements)
			{
				if (first)
				{
					quotient = interpreter.getIntValue(expr);
					first = false;
				}
				else
				{
					quotient /= interpreter.getIntValue(expr);
				}
			}
			interpreter.pushInt(quotient);
			return;
		default:
			throw new RuntimeException("Unable to handle operator: " + TIMES.getValue());
		}
	}

	@Override
	public AbstractExpression transformExpression(EagleTransformer transformer,
			EagleGenerator<AbstractStatement, AbstractExpression, AbstractVariable, AbstractType> generator)
	{
		MultiplicativeEnum oper;
		switch (TIMES.getValue())
		{
		case "*":
			oper = MultiplicativeEnum.TIMES;
			break;
		case "/":
			oper = MultiplicativeEnum.DIVIDE_TRUNCATE; // The interpreter divides integers
			break;
		default:
			throw new RuntimeException("Unable to handle operator: " + TIMES.getValue());
		}

		AbstractExpression result = null;
		for (Lisp_Expression expr : exprs._elements)
		{
			AbstractExpression operand = Lisp_Transform.transformOperand(transformer, generator, expr);
			if (result == null)
			{
				result = operand;
			}
			else
			{
				result = generator.newMultiplicativeExpression(result, oper, operand, this);
			}
		}
		return result;
	}
}
