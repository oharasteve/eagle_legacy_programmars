// Copyright Eagle Legacy Modernization LLC, 2010-date
// Original author: Steven A. O'Hara, Aug 14, 2026

package com.eagle.programmar.Lisp.Specials;

import java.util.ArrayList;

import com.eagle.generate.EagleGenerator;
import com.eagle.interpret.EagleInterpreter;
import com.eagle.interpret.EagleRunnable;
import com.eagle.math.EagleArray;
import com.eagle.math.EagleString;
import com.eagle.programmar.Lisp.Lisp_Expression;
import com.eagle.programmar.Lisp.Lisp_List;
import com.eagle.programmar.Lisp.Terminals.Lisp_Punctuation;
import com.eagle.tokens.PrimaryOperator;
import com.eagle.tokens.interfaces.AbstractExpression;
import com.eagle.tokens.interfaces.AbstractStatement;
import com.eagle.tokens.interfaces.AbstractType;
import com.eagle.tokens.interfaces.AbstractVariable;
import com.eagle.transform.EagleTransformableExpression;
import com.eagle.transform.EagleTransformer;

public class Lisp_QuoteList extends PrimaryOperator
		implements EagleRunnable, EagleTransformableExpression
{
	public @S(10) Lisp_Punctuation quote = new Lisp_Punctuation('\'');
	public @S(20) Lisp_Expression expr;

	@Override
	public void interpret(EagleInterpreter interpreter)
	{
		if (expr.getWhich() instanceof Lisp_List)
		{
			EagleArray array = new EagleArray();
			Lisp_List list = (Lisp_List) expr.getWhich();
			for (Lisp_Expression item : list.exprs._elements)
			{
				String value = interpreter.getStrValue(item);
				array.addValue(new EagleString(value));
			}

			interpreter.pushEagleValue(array);
		}
	}

	@Override
	public AbstractExpression transformExpression(EagleTransformer transformer,
			EagleGenerator<AbstractStatement, AbstractExpression, AbstractVariable, AbstractType> generator)
	{
		if (expr.getWhich() instanceof Lisp_List)
		{
			Lisp_List list = (Lisp_List) expr.getWhich();
			ArrayList<AbstractExpression> items = new ArrayList<AbstractExpression>();
			for (Lisp_Expression item : list.exprs._elements)
			{
				items.add(transformer.transformExpression(generator, item));
			}
			return generator.newArrayExpression(items, this);
		}
		throw new RuntimeException("Can only transform a quoted list, not " + expr.getWhich());
	}
}
