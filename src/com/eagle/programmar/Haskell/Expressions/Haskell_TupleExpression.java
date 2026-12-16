// Copyright Eagle Legacy Modernization LLC, 2010-date
// Original author: Steven A. O'Hara, Jun 13, 2026

package com.eagle.programmar.Haskell.Expressions;

import com.eagle.generate.EagleGenerator;
import com.eagle.interpret.EagleInterpreter;
import com.eagle.interpret.EagleRunnable;
import com.eagle.math.EagleArray;
import com.eagle.math.EagleValue;
import com.eagle.programmar.Haskell.Haskell_Expression;
import com.eagle.tokens.PrimaryOperator;
import com.eagle.tokens.SeparatedList;
import com.eagle.tokens.interfaces.AbstractExpression;
import com.eagle.tokens.interfaces.AbstractStatement;
import com.eagle.tokens.interfaces.AbstractType;
import com.eagle.tokens.interfaces.AbstractVariable;
import com.eagle.tokens.punctuation.PunctuationComma;
import com.eagle.tokens.punctuation.PunctuationLeftParen;
import com.eagle.tokens.punctuation.PunctuationRightParen;
import com.eagle.transform.EagleTransformableExpression;
import com.eagle.transform.EagleTransformer;

public class Haskell_TupleExpression extends PrimaryOperator
		implements EagleRunnable, EagleTransformableExpression
{
	public @S(10) PunctuationLeftParen leftParen;
	public @S(20) Haskell_Expression first;
	public @S(30) PunctuationComma comma;
	public @S(40) SeparatedList<Haskell_Expression,PunctuationComma> more;
	public @S(50) PunctuationRightParen rightParen;
	
	@Override
	public void interpret(EagleInterpreter interpreter)
	{
		EagleArray array = new EagleArray();
		EagleValue val = interpreter.getEagleValue(first);
		array.addValue(val);
		int nValues = more.getPrimaryCount();
		for (int i = 0; i < nValues; i++)
		{
			val = interpreter.getEagleValue(more.getPrimaryElement(i));
			array.addValue(val);
		}
		interpreter.pushEagleValue(array);
	}

	// Added on the shane branch, Dec 2026: the generators have no tuples. A function that returns
	// a tuple is written once for each element (toRoman1, toRoman2), and a tuple-valued
	// expression is transformed for the one element that is wanted: _element, counting from 1.
	public static int _element = 0;

	public static AbstractExpression transformElement(EagleTransformer transformer,
			EagleGenerator<AbstractStatement, AbstractExpression, AbstractVariable, AbstractType> generator,
			Haskell_Expression expr, int element)
	{
		int saved = _element;
		_element = element;
		try
		{
			return transformer.transformExpression(generator, expr);
		}
		finally
		{
			_element = saved;
		}
	}

	@Override
	public AbstractExpression transformExpression(EagleTransformer transformer,
			EagleGenerator<AbstractStatement, AbstractExpression, AbstractVariable, AbstractType> generator)
	{
		if (_element < 1)
		{
			throw new RuntimeException("A tuple can only be transformed one element at a time: " + this);
		}
		Haskell_Expression expr = first;
		if (_element > 1)
		{
			expr = more.getPrimaryElement(_element - 2);
		}
		return transformElement(transformer, generator, expr, 0);
	}
}
