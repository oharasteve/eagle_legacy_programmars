// Copyright Eagle Legacy Modernization, 2010-date
// Original author: Steven A. O'Hara, Apr 1, 2024

package com.eagle.programmar.CSharp.Expressions;

import java.util.ArrayList;

import com.eagle.generate.EagleGenerator;
import com.eagle.interpret.EagleInterpreter;
import com.eagle.interpret.EagleRunnable;
import com.eagle.math.EagleArray;
import com.eagle.programmar.CSharp.CSharp_ArgumentList;
import com.eagle.programmar.CSharp.CSharp_ArgumentList.CSharp_MoreArguments;
import com.eagle.programmar.CSharp.Terminals.CSharp_Comment;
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

public class CSharp_ExpressionList extends PrimaryOperator
		implements EagleRunnable, EagleTransformableExpression
{
	public @S(10) PunctuationLeftBrace leftBrace;
	public @S(20) @OPT TokenList<CSharp_Comment> comment;
	public @S(30) @NOSPACE CSharp_ArgumentList valueList;
	public @S(40) @NOSPACE PunctuationRightBrace rightBrace;

	// Added on the shane branch, Dec 2026: an array initializer, string[] a = { "x", "y" };
	@Override
	public void interpret(EagleInterpreter interpreter)
	{
		EagleArray array = new EagleArray();
		array.setValues(valueList.interpretValues(interpreter));
		interpreter.pushEagleValue(array);
	}

	// Added on the shane branch, Dec 2026
	@Override
	public AbstractExpression transformExpression(EagleTransformer transformer,
			EagleGenerator<AbstractStatement, AbstractExpression, AbstractVariable, AbstractType> generator)
	{
		ArrayList<AbstractExpression> exprs = new ArrayList<AbstractExpression>();
		if (valueList.arg != null && valueList.arg.isPresent())
		{
			exprs.add(transformer.transformExpression(generator, valueList.arg.getExpression()));
		}
		if (valueList.moreArgs != null && valueList.moreArgs.isPresent())
		{
			for (CSharp_MoreArguments more : valueList.moreArgs._elements)
			{
				if (more.arg != null && more.arg.isPresent())
				{
					exprs.add(transformer.transformExpression(generator, more.arg.getExpression()));
				}
			}
		}
		return generator.newArrayExpression(exprs, this);
	}
}
