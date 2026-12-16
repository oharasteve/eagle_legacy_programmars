// Copyright Eagle Legacy Modernization LLC, 2010-date
// Original author: Steven A. O'Hara, Jun 8, 2025

package com.eagle.programmar.Python.Methods;

import com.eagle.generate.EagleGenerator;
import com.eagle.interpret.EagleInterpreter;
import com.eagle.interpret.EagleRunnable;
import com.eagle.programmar.Python.Python_Expression;
import com.eagle.programmar.Python.Python_Generator;
import com.eagle.programmar.Python.Terminals.Python_Keyword;
import com.eagle.tokens.AbstractToken;
import com.eagle.tokens.PrecedenceOperator;
import com.eagle.tokens.interfaces.AbstractExpression;
import com.eagle.tokens.interfaces.AbstractStatement;
import com.eagle.tokens.interfaces.AbstractType;
import com.eagle.tokens.interfaces.AbstractVariable;
import com.eagle.tokens.punctuation.PunctuationLeftParen;
import com.eagle.tokens.punctuation.PunctuationPeriod;
import com.eagle.tokens.punctuation.PunctuationRightParen;
import com.eagle.transform.EagleTransformableExpression;
import com.eagle.transform.EagleTransformer;

public class Python_Strip_Method extends PrecedenceOperator
		implements EagleRunnable, EagleTransformableExpression
{
	public @S(10) Python_Expression expression = new Python_Expression(this, AllowedPrecedence.ATLEAST);
	public @S(20) @NOSPACE PunctuationPeriod dot;
	public @S(30) @NOSPACE Python_Keyword STRIP = new Python_Keyword("strip");
	public @S(40) @NOSPACE PunctuationLeftParen leftParen;
	public @S(45) @OPT @NOSPACE Python_Expression chars;
	public @S(50) @NOSPACE PunctuationRightParen rightParen;

	// Fixed on the shane branch, Dec 2026: it pushed the length; strip() is the string without
	// leading and trailing whitespace (or without the given characters)
	@Override
	public void interpret(EagleInterpreter interpreter)
	{
		String line = interpreter.getStrValue(expression);
		String charSet = null;
		if (chars != null && chars.isPresent())
		{
			charSet = interpreter.getStrValue(chars);
		}
		interpreter.pushStr(strip(line, charSet, true, true));
	}

	// Added on the shane branch, Dec 2026
	@Override
	public AbstractExpression transformExpression(EagleTransformer transformer,
			EagleGenerator<AbstractStatement, AbstractExpression, AbstractVariable, AbstractType> generator)
	{
		if (chars != null && chars.isPresent())
		{
			throw new RuntimeException("Unable to transform strip() of given characters yet");
		}
		AbstractExpression theExpr = transformer.transformExpression(generator, expression);
		return generator.newTrimFunction(theExpr, this);
	}

	// Added on the shane branch, Dec 2026: charSet null means whitespace
	public static String strip(String line, String charSet, boolean left, boolean right)
	{
		int sc = 0;
		int ec = line.length();
		if (left)
		{
			while (sc < ec && isStripped(line.charAt(sc), charSet)) sc++;
		}
		if (right)
		{
			while (ec > sc && isStripped(line.charAt(ec - 1), charSet)) ec--;
		}
		return line.substring(sc, ec);
	}

	private static boolean isStripped(char ch, String charSet)
	{
		if (charSet == null) return Character.isWhitespace(ch) || Character.isSpaceChar(ch);
		return charSet.indexOf(ch) >= 0;
	}

	public static Python_Expression generateTrim(Python_Expression expr, AbstractToken source)
	{
		Python_Strip_Method stripMeth = new Python_Strip_Method();
		stripMeth.dot = new PunctuationPeriod();
		stripMeth.leftParen = new PunctuationLeftParen();
		stripMeth.expression = expr;
		stripMeth.rightParen = new PunctuationRightParen();

		stripMeth.setTransformationSource(source);
		return Python_Generator.wrapExpression(stripMeth);
	}
}
