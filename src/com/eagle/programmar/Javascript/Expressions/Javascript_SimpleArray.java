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
import com.eagle.programmar.Javascript.TypeScript.TypeScript_Generator;
import com.eagle.tokens.AbstractToken;
import com.eagle.programmar.Javascript.Terminals.Javascript_Number;

public class Javascript_SimpleArray extends PrimaryOperator
		implements EagleRunnable, EagleTransformableExpression
{
	public @S(10) PunctuationLeftBracket leftBracket;
	public @S(20) @OPT @NOSPACE Javascript_Expression expr;
	public @S(30) @OPT TokenList<Javascript_MoreArray> more;
	public @S(40) @NOSPACE PunctuationRightBracket rightBracket;

	public static class Javascript_MoreArray extends TokenSequence
	{
		public @S(10) @NOSPACE PunctuationComma comma;
		public @S(20) @OPT Javascript_Expression expr;
	}

	@Override
	public void interpret(EagleInterpreter interpreter)
	{
		EagleArray array = new EagleArray();
		if (expr != null && expr.isPresent())
		{
			EagleValue val = interpreter.getEagleValue(expr);
			array.addValue(val);
			for (Javascript_MoreArray nxt : more._elements)
			{
				val = interpreter.getEagleValue(nxt.expr);
				array.addValue(val);
			}
		}
		interpreter.pushEagleValue(array);
	}

	@Override
	public AbstractExpression transformExpression(EagleTransformer transformer,
			EagleGenerator<AbstractStatement, AbstractExpression, AbstractVariable, AbstractType> generator)
	{
		ArrayList<AbstractExpression> exprs = new ArrayList<AbstractExpression>();
		AbstractExpression newExpr1 = transformer.transformExpression(generator, expr);
		exprs.add(newExpr1);
		for (Javascript_MoreArray next : more._elements)
		{
			AbstractExpression newExpr2 = transformer.transformExpression(generator, next.expr);
			exprs.add(newExpr2);
		}
		return generator.newArrayExpression(exprs, this);
	}

	// Added on the shane branch, Dec 2026: [a, b, c], for the TypeScript_Generator
	public static Javascript_Expression generateArray(ArrayList<AbstractExpression> exprs, AbstractToken source)
	{
		Javascript_SimpleArray array = new Javascript_SimpleArray();
		array.leftBracket = new PunctuationLeftBracket();
		array.rightBracket = new PunctuationRightBracket();
		for (int i = 0; i < exprs.size(); i++)
		{
			Javascript_Expression expr = (Javascript_Expression) exprs.get(i);
			if (i == 0)
			{
				array.expr = expr;
				array.expr.setPresent(true);
				array.more = new TokenList<Javascript_MoreArray>();
				array.more.setPresent(true);
			}
			else
			{
				Javascript_MoreArray more = new Javascript_MoreArray();
				more.comma = new PunctuationComma();
				more.expr = expr;
				more.expr.setPresent(true);
				array.more.addToken(more);
			}
		}
		array.setTransformationSource(source);
		return TypeScript_Generator.wrapExpression(array);
	}

	// Is every element of this array a number? Then it is a number[], not a string[]
	public static boolean holdsNumbers(Javascript_Expression expr)
	{
		if (expr == null || !(expr.getWhich() instanceof Javascript_SimpleArray)) return false;
		Javascript_SimpleArray array = (Javascript_SimpleArray) expr.getWhich();
		if (array.expr == null || !(array.expr.getWhich() instanceof Javascript_Number)) return false;
		if (array.more != null)
		{
			for (Javascript_MoreArray more : array.more._elements)
			{
				if (more.expr == null || !(more.expr.getWhich() instanceof Javascript_Number)) return false;
			}
		}
		return true;
	}
}
