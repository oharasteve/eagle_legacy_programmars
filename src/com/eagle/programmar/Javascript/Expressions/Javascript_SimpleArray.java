// Copyright Eagle Legacy Modernization, 2010-date
// Original author: Steven A. O'Hara, Apr 1, 2024

package com.eagle.programmar.Javascript.Expressions;

import java.util.ArrayList;

import com.eagle.generate.EagleGenerator;
import com.eagle.interpret.EagleInterpreter;
import com.eagle.interpret.EagleRunnable;
import com.eagle.math.EagleArray;
import com.eagle.math.EagleValue;
import com.eagle.programmar.Javascript.Javascript_Expression;
import com.eagle.programmar.Javascript.Runtime.JsValues;
import com.eagle.tokens.PrimaryOperator;
import com.eagle.tokens.TokenList;
import com.eagle.tokens.TokenSequence;
import com.eagle.tokens.interfaces.AbstractExpression;
import com.eagle.tokens.interfaces.AbstractStatement;
import com.eagle.tokens.interfaces.AbstractType;
import com.eagle.tokens.interfaces.AbstractVariable;
import com.eagle.tokens.punctuation.PunctuationComma;
import com.eagle.tokens.punctuation.PunctuationLeftBracket;
import com.eagle.tokens.punctuation.PunctuationRightBracket;
import com.eagle.transform.EagleTransformableExpression;
import com.eagle.transform.EagleTransformer;

public class Javascript_SimpleArray extends PrimaryOperator
		implements EagleRunnable, EagleTransformableExpression
{
	public @S(10) PunctuationLeftBracket leftBracket;
	public @S(20) @OPT Javascript_Expression expr;
	public @S(30) @OPT TokenList<Javascript_MoreArray> more;
	public @S(40) PunctuationRightBracket rightBracket;

	public static class Javascript_MoreArray extends TokenSequence
	{
		public @S(10) PunctuationComma comma;
		public @S(20) @OPT Javascript_Expression expr;
	}

	@Override
	public void interpret(EagleInterpreter interpreter)
	{
		// A missing element is a hole (undefined); one comma at the end adds nothing.
		EagleArray array = new EagleArray();
		ArrayList<Javascript_Expression> slots = elementSlots();
		for (Javascript_Expression slot : slots)
		{
			EagleValue val = slot == null ? JsValues.undefined() : interpreter.getEagleValue(slot);
			array.addValue(val);
		}
		interpreter.pushEagleValue(array);
	}

	/** The elements in order, null for a hole; the empty slot after a trailing comma is dropped. */
	private ArrayList<Javascript_Expression> elementSlots()
	{
		ArrayList<Javascript_Expression> slots = new ArrayList<Javascript_Expression>();
		boolean hasMore = more != null && !more._elements.isEmpty();
		if (!hasMore && !present(expr)) return slots;
		slots.add(present(expr) ? expr : null);
		if (hasMore)
		{
			for (Javascript_MoreArray nxt : more._elements)
			{
				slots.add(present(nxt.expr) ? nxt.expr : null);
			}
			if (slots.get(slots.size() - 1) == null) slots.remove(slots.size() - 1);
		}
		return slots;
	}

	private static boolean present(Javascript_Expression e)
	{
		return e != null && e.isPresent();
	}

	@Override
	public AbstractExpression transformExpression(EagleTransformer transformer,
			EagleGenerator<AbstractStatement, AbstractExpression, AbstractVariable, AbstractType> generator)
	{
		ArrayList<AbstractExpression> exprs = new ArrayList<AbstractExpression>();
		for (Javascript_Expression slot : elementSlots())
		{
			AbstractExpression newExpr = transformer.transformExpression(generator, slot);
			exprs.add(newExpr);
		}
		return generator.newArrayExpression(exprs, this);
	}
}
