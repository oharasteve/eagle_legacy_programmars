// Copyright Eagle Legacy Modernization LLC, 2010-date
// Added on the shane branch, Dec 2026: s.rstrip() and s.lstrip(), whitespace (or the given characters) off one end.

package com.eagle.programmar.Python.Methods;

import com.eagle.generate.EagleGenerator;
import com.eagle.generate.TypeEnum;
import com.eagle.interpret.EagleInterpreter;
import com.eagle.interpret.EagleRunnable;
import com.eagle.programmar.Generate.ModernGenerator;
import com.eagle.programmar.Python.Python_Expression;
import com.eagle.programmar.Python.Terminals.Python_KeywordChoice;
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

public class Python_LRStrip_Method extends PrecedenceOperator
		implements EagleRunnable, EagleTransformableExpression
{
	public @S(10) Python_Expression expression = new Python_Expression(this, AllowedPrecedence.ATLEAST);
	public @S(20) @NOSPACE PunctuationPeriod dot;
	public @S(30) @NOSPACE Python_KeywordChoice STRIP = new Python_KeywordChoice("rstrip", "lstrip");
	public @S(40) @NOSPACE PunctuationLeftParen leftParen;
	public @S(50) @OPT @NOSPACE Python_Expression chars;
	public @S(60) @NOSPACE PunctuationRightParen rightParen;

	@Override
	public void interpret(EagleInterpreter interpreter)
	{
		String line = interpreter.getStrValue(expression);
		String charSet = null;
		if (chars != null && chars.isPresent())
		{
			charSet = interpreter.getStrValue(chars);
		}
		boolean left = STRIP.getValue().equals("lstrip");
		interpreter.pushStr(Python_Strip_Method.strip(line, charSet, left, !left));
	}
	@Override
	public AbstractExpression transformExpression(EagleTransformer transformer,
			EagleGenerator<AbstractStatement, AbstractExpression, AbstractVariable, AbstractType> generator)
	{
		if (chars != null && chars.isPresent())
		{
			throw new RuntimeException("Unable to transform " + STRIP.getValue() + "() of given characters yet");
		}
		if (!STRIP.getValue().equals("rstrip"))
		{
			throw new RuntimeException("Unable to transform " + STRIP.getValue() + "() yet");
		}
		AbstractExpression theExpr = transformer.transformExpression(generator, expression);
		AbstractExpression trimmed = ModernGenerator.of(generator, "rstrip()").newTrimEndFunction(theExpr, this);
		return generator.newStringFunction(TypeEnum.STRING, trimmed, this);
	}

}
