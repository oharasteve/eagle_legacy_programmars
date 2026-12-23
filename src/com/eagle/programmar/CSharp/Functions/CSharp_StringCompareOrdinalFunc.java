// Copyright Eagle Legacy Modernization LLC, 2010-date
// Added on the shane branch, Dec 2026: string.CompareOrdinal(strA, strB) and
// string.CompareOrdinal(strA, indexA, strB, indexB, length)

package com.eagle.programmar.CSharp.Functions;

import com.eagle.generate.EagleGenerator;
import com.eagle.interpret.EagleInterpreter;
import com.eagle.interpret.EagleRunnable;
import com.eagle.programmar.CSharp.CSharp_Expression;
import com.eagle.programmar.CSharp.Terminals.CSharp_Keyword;
import com.eagle.programmar.Generate.ModernGenerator;
import com.eagle.tokens.SeparatedList;
import com.eagle.tokens.TokenSequence;
import com.eagle.tokens.interfaces.AbstractExpression;
import com.eagle.tokens.interfaces.AbstractStatement;
import com.eagle.tokens.interfaces.AbstractType;
import com.eagle.tokens.interfaces.AbstractVariable;
import com.eagle.tokens.punctuation.PunctuationComma;
import com.eagle.tokens.punctuation.PunctuationLeftParen;
import com.eagle.tokens.punctuation.PunctuationRightParen;
import com.eagle.transform.EagleTransformableExpression;
import com.eagle.transform.EagleTransformer;

public class CSharp_StringCompareOrdinalFunc extends TokenSequence
		implements EagleRunnable, EagleTransformableExpression
{
	public @S(10) CSharp_Keyword COMPAREORDINAL = new CSharp_Keyword("CompareOrdinal");
	public @S(20) @NOSPACE PunctuationLeftParen leftParen;
	public @S(30) @NOSPACE SeparatedList<CSharp_Expression, PunctuationComma> args;
	public @S(40) @NOSPACE PunctuationRightParen rightParen;

	@Override
	public void interpret(EagleInterpreter interpreter)
	{
		int nArgs = args.getPrimaryCount();
		if (nArgs == 2)
		{
			String strA = interpreter.getStrValue(args.getPrimaryElement(0));
			String strB = interpreter.getStrValue(args.getPrimaryElement(1));
			interpreter.pushInt(strA.compareTo(strB));
			return;
		}
		if (nArgs != 5)
		{
			throw new RuntimeException("string.CompareOrdinal takes 2 or 5 arguments, not " + nArgs);
		}

		String strA = interpreter.getStrValue(args.getPrimaryElement(0));
		int indexA = interpreter.getIntValue(args.getPrimaryElement(1));
		String strB = interpreter.getStrValue(args.getPrimaryElement(2));
		int indexB = interpreter.getIntValue(args.getPrimaryElement(3));
		int length = interpreter.getIntValue(args.getPrimaryElement(4));

		// The pieces compared are at most length long, and stop at the end of each string
		int lengthA = Math.min(length, strA.length() - indexA);
		int lengthB = Math.min(length, strB.length() - indexB);
		if (length < 0 || indexA < 0 || indexB < 0 || lengthA < 0 || lengthB < 0)
		{
			throw new RuntimeException("ArgumentOutOfRangeException in string.CompareOrdinal");
		}
		String pieceA = strA.substring(indexA, indexA + lengthA);
		String pieceB = strB.substring(indexB, indexB + lengthB);
		interpreter.pushInt(pieceA.compareTo(pieceB));
	}

	// The five-argument form; the two-argument one is the same with index 0 and the longer length
	@Override
	public AbstractExpression transformExpression(EagleTransformer transformer,
			EagleGenerator<AbstractStatement, AbstractExpression, AbstractVariable, AbstractType> generator)
	{
		if (args.getPrimaryCount() != 5)
		{
			throw new RuntimeException("Need to implement: string.CompareOrdinal with " + args.getPrimaryCount()
					+ " arguments");
		}
		AbstractExpression strA = transformer.transformExpression(generator, args.getPrimaryElement(0));
		AbstractExpression indexA = transformer.transformExpression(generator, args.getPrimaryElement(1));
		AbstractExpression strB = transformer.transformExpression(generator, args.getPrimaryElement(2));
		AbstractExpression indexB = transformer.transformExpression(generator, args.getPrimaryElement(3));
		AbstractExpression length = transformer.transformExpression(generator, args.getPrimaryElement(4));
		return ModernGenerator.of(generator, "string.CompareOrdinal").newCompareOrdinal(strA, indexA, strB, indexB,
				length, this);
	}
}
