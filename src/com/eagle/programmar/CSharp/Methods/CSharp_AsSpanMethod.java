// Copyright Eagle Legacy Modernization LLC, 2010-date
// Added on the shane branch, Dec 2026: str.AsSpan(), str.AsSpan(start), str.AsSpan(start, length).
// A span of chars reads like the string it was taken from, so its value is that substring.

package com.eagle.programmar.CSharp.Methods;

import com.eagle.generate.EagleGenerator;
import com.eagle.generate.SubstringECEnum;
import com.eagle.generate.SubstringSCEnum;
import com.eagle.interpret.EagleInterpreter;
import com.eagle.interpret.EagleRunnable;
import com.eagle.programmar.CSharp.CSharp_Expression;
import com.eagle.programmar.CSharp.Terminals.CSharp_Keyword;
import com.eagle.tokens.PrecedenceOperator;
import com.eagle.tokens.TokenSequence;
import com.eagle.tokens.interfaces.AbstractExpression;
import com.eagle.tokens.interfaces.AbstractStatement;
import com.eagle.tokens.interfaces.AbstractType;
import com.eagle.tokens.interfaces.AbstractVariable;
import com.eagle.tokens.punctuation.PunctuationComma;
import com.eagle.tokens.punctuation.PunctuationLeftParen;
import com.eagle.tokens.punctuation.PunctuationPeriod;
import com.eagle.tokens.punctuation.PunctuationRightParen;
import com.eagle.transform.EagleTransformableExpression;
import com.eagle.transform.EagleTransformer;

public class CSharp_AsSpanMethod extends PrecedenceOperator
		implements EagleRunnable, EagleTransformableExpression
{
	public @S(10) CSharp_Expression left = new CSharp_Expression(this, AllowedPrecedence.ATLEAST);
	public @S(20) @NOSPACE PunctuationPeriod dot;
	public @S(30) @NOSPACE CSharp_Keyword ASSPAN = new CSharp_Keyword("AsSpan");
	public @S(40) @NOSPACE PunctuationLeftParen leftParen;
	public @S(50) @OPT @NOSPACE CSharp_AsSpanRange range;
	public @S(60) @NOSPACE PunctuationRightParen rightParen;

	public static class CSharp_AsSpanRange extends TokenSequence
	{
		public @S(10) CSharp_Expression scExpr;
		public @S(20) @OPT @NOSPACE PunctuationComma comma;
		public @S(30) @OPT CSharp_Expression ncExpr;
	}

	@Override
	public void interpret(EagleInterpreter interpreter)
	{
		String leftStr = interpreter.getStrValue(left);
		if (range == null || !range.isPresent())
		{
			interpreter.pushStr(leftStr);
			return;
		}

		int sc = interpreter.getIntValue(range.scExpr);
		int nc = leftStr.length() - sc;
		if (range.ncExpr != null && range.ncExpr.isPresent())
		{
			nc = interpreter.getIntValue(range.ncExpr);
		}
		if (sc < 0 || sc > leftStr.length() || nc < 0 || sc + nc > leftStr.length())
		{
			throw new RuntimeException("ArgumentOutOfRangeException: AsSpan(" + sc + ", " + nc
					+ ") of a string of length " + leftStr.length());
		}
		interpreter.pushStr(leftStr.substring(sc, sc + nc));
	}

	@Override
	public AbstractExpression transformExpression(EagleTransformer transformer,
			EagleGenerator<AbstractStatement, AbstractExpression, AbstractVariable, AbstractType> generator)
	{
		AbstractExpression theExpr = transformer.transformExpression(generator, left);
		if (range == null || !range.isPresent())
		{
			return theExpr;
		}

		AbstractExpression sc = transformer.transformExpression(generator, range.scExpr);
		AbstractExpression nc = null;
		SubstringECEnum given = SubstringECEnum.TO_END;
		if (range.ncExpr != null && range.ncExpr.isPresent())
		{
			nc = transformer.transformExpression(generator, range.ncExpr);
			given = SubstringECEnum.GIVEN_NC;
		}
		return generator.newSubstringFunction(theExpr, sc, SubstringSCEnum.FIRST_CHAR_IS_ZERO,
				given, nc, true, this);
	}
}
