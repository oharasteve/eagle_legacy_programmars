// Copyright Eagle Legacy Modernization, 2010-date
// Original author: Steven A. O'Hara, Mar 31, 2024

package com.eagle.programmar.AWK.Functions;

import com.eagle.generate.EagleGenerator;
import com.eagle.generate.SubstringECEnum;
import com.eagle.generate.SubstringSCEnum;
import com.eagle.interpret.EagleInterpreter;
import com.eagle.interpret.EagleRunnable;
import com.eagle.programmar.AWK.AWK_Expression;
import com.eagle.programmar.AWK.Terminals.AWK_Keyword;
import com.eagle.programmar.AWK.Values.AWK_Value;
import com.eagle.tokens.PrimaryOperator;
import com.eagle.tokens.interfaces.AbstractExpression;
import com.eagle.tokens.interfaces.AbstractStatement;
import com.eagle.tokens.interfaces.AbstractType;
import com.eagle.tokens.interfaces.AbstractVariable;
import com.eagle.tokens.punctuation.PunctuationComma;
import com.eagle.tokens.punctuation.PunctuationLeftParen;
import com.eagle.tokens.punctuation.PunctuationRightParen;
import com.eagle.transform.EagleTransformableExpression;
import com.eagle.transform.EagleTransformer;

public class AWK_SubstrFunction extends PrimaryOperator
		implements EagleRunnable, EagleTransformableExpression
{
	public @S(10) AWK_Keyword SUBSTR = new AWK_Keyword("substr");
	public @S(20) PunctuationLeftParen leftParen;
	public @S(30) AWK_Expression expr;
	public @S(40) PunctuationComma comma1;
	public @S(50) AWK_Expression scExpr;
	public @S(60) @OPT PunctuationComma comma2;
	public @S(70) @OPT AWK_Expression ncExpr;
	public @S(80) PunctuationRightParen rightParen;

	@Override
	public void interpret(EagleInterpreter interpreter)
	{
		// As mawk computes it: positions count from 1 and are truncated, not rounded;
		// a start before 1 is moved to 1 and the length grows by 1 for each place moved past 0
		String strArg = AWK_Value.toStr(interpreter.getEagleValue(expr));
		int len = strArg.length();
		long sc = truncate(AWK_Value.toNumber(interpreter.getEagleValue(scExpr))) - 1;
		long nc = Integer.MAX_VALUE;
		if (ncExpr != null && ncExpr.isPresent())
		{
			nc = truncate(AWK_Value.toNumber(interpreter.getEagleValue(ncExpr)));
		}
		if (sc < 0)
		{
			nc -= sc + 1;
			sc = 0;
		}
		if (sc >= len || nc <= 0)
		{
			interpreter.pushStr("");
			return;
		}
		if (nc > len - sc) nc = len - sc;
		interpreter.pushStr(strArg.substring((int) sc, (int) (sc + nc))); // AWK substr() starts with 1, not 0
	}

	private static long truncate(double d)
	{
		if (Double.isNaN(d)) return 0;
		if (d > Integer.MAX_VALUE) return Integer.MAX_VALUE;
		if (d < Integer.MIN_VALUE) return Integer.MIN_VALUE;
		return (long) d;
	}

	@Override
	public AbstractExpression transformExpression(EagleTransformer transformer,
			EagleGenerator<AbstractStatement, AbstractExpression, AbstractVariable, AbstractType> generator)
	{
		AbstractExpression theExpr = transformer.transformExpression(generator, expr);
		AbstractExpression sc = transformer.transformExpression(generator, scExpr);
		AbstractExpression nc = transformer.transformExpression(generator, ncExpr);
		return generator.newSubstringFunction(theExpr, sc, SubstringSCEnum.FIRST_CHAR_IS_ONE,
				SubstringECEnum.GIVEN_NC, nc, true, this);
	}
}
