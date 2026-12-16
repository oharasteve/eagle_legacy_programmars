// Copyright Eagle Legacy Modernization LLC, 2010-date
// Original author: Steven A. O'Hara, Jun 12, 2026

package com.eagle.programmar.Haskell.Functions;

import com.eagle.generate.AdditiveEnum;
import com.eagle.generate.EagleGenerator;
import com.eagle.interpret.EagleInterpreter;
import com.eagle.interpret.EagleRunnable;
import com.eagle.programmar.Haskell.Haskell_Expression;
import com.eagle.programmar.Haskell.Expressions.Haskell_BracketsExpression;
import com.eagle.programmar.Haskell.Terminals.Haskell_Keyword;
import com.eagle.tokens.PrimaryOperator;
import com.eagle.tokens.interfaces.AbstractExpression;
import com.eagle.tokens.interfaces.AbstractStatement;
import com.eagle.tokens.interfaces.AbstractType;
import com.eagle.tokens.interfaces.AbstractVariable;
import com.eagle.transform.EagleTransformableExpression;
import com.eagle.transform.EagleTransformer;

public class Haskell_SumFunction extends PrimaryOperator
		implements EagleRunnable, EagleTransformableExpression
{
	public @S(10) Haskell_Keyword SUM = new Haskell_Keyword("sum");
	public @S(20) Haskell_BracketsExpression values;

	@Override
	public void interpret(EagleInterpreter interpreter)
	{
		int sum = 0;
		int nValues = values.values.getPrimaryCount();
		for (int i = 0; i < nValues; i++)
		{
			Haskell_Expression expr = values.values.getPrimaryElement(i);
			sum += interpreter.getIntValue(expr);
		}
		interpreter.pushInt(sum);
	}

	// Added on the shane branch, Dec 2026: sum [a, b, c] is (a + b + c)
	@Override
	public AbstractExpression transformExpression(EagleTransformer transformer,
			EagleGenerator<AbstractStatement, AbstractExpression, AbstractVariable, AbstractType> generator)
	{
		int nValues = values.values.getPrimaryCount();
		AbstractExpression total = transformer.transformExpression(generator, values.values.getPrimaryElement(0));
		for (int i = 1; i < nValues; i++)
		{
			AbstractExpression next = transformer.transformExpression(generator, values.values.getPrimaryElement(i));
			total = generator.newAdditiveExpression(null, total, AdditiveEnum.PLUS, next, this);
		}
		return generator.newParenthesizedExpression(total, this);
	}
}
