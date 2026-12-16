// Copyright Eagle Legacy Modernization, 2010-date
// Original author: Steven A. O'Hara, Mar 31, 2024

package com.eagle.programmar.Java.Expressions;

import java.util.ArrayList;

import com.eagle.generate.EagleGenerator;
import com.eagle.interpret.EagleInterpreter;
import com.eagle.interpret.EagleRunnable;
import com.eagle.math.EagleArray;
import com.eagle.programmar.Java.Java_ArgumentList;
import com.eagle.programmar.Java.Java_ArgumentList.Java_MoreArguments;
import com.eagle.programmar.Java.Terminals.Java_Comment;
import com.eagle.tokens.PrimaryOperator;
import com.eagle.tokens.TokenList;
import com.eagle.tokens.interfaces.AbstractExpression;
import com.eagle.tokens.interfaces.AbstractStatement;
import com.eagle.tokens.interfaces.AbstractType;
import com.eagle.tokens.interfaces.AbstractVariable;
import com.eagle.tokens.punctuation.PunctuationLeftBrace;
import com.eagle.tokens.punctuation.PunctuationRightBrace;
import com.eagle.transform.EagleTransformableExpression;
import com.eagle.transform.EagleTransformer;

public class Java_ExpressionList extends PrimaryOperator
		implements EagleRunnable, EagleTransformableExpression
{
	public @S(10) PunctuationLeftBrace leftBrace;
	public @S(20) @OPT TokenList<Java_Comment> comment;
	public @S(30) @OPT @NOSPACE Java_ArgumentList valueList;
	public @S(40) @NOSPACE PunctuationRightBrace rightBrace;

	// Shane branch, Dec 2026: an array initializer, int[] x = {1, 2, 3};
	@Override
	public void interpret(EagleInterpreter interpreter)
	{
		EagleArray array = new EagleArray();

		if (valueList != null && valueList.isPresent())
		{
			array.addValue(interpreter.getEagleValue(valueList.arg));

			if (valueList.moreArgs != null && valueList.moreArgs.isPresent())
			{
				for (Java_MoreArguments more : valueList.moreArgs._elements)
				{
					array.addValue(interpreter.getEagleValue(more.arg));
				}
			}
		}

		interpreter.pushEagleValue(array);
	}

	@Override
	public AbstractExpression transformExpression(EagleTransformer transformer,
			EagleGenerator<AbstractStatement, AbstractExpression, AbstractVariable, AbstractType> generator)
	{
		ArrayList<AbstractExpression> exprs = new ArrayList<AbstractExpression>();

		if (valueList != null && valueList.isPresent())
		{
			exprs.add(transformer.transformExpression(generator, valueList.arg));

			if (valueList.moreArgs != null && valueList.moreArgs.isPresent())
			{
				for (Java_MoreArguments more : valueList.moreArgs._elements)
				{
					exprs.add(transformer.transformExpression(generator, more.arg));
				}
			}
		}

		return generator.newArrayExpression(exprs, this);
	}
}
