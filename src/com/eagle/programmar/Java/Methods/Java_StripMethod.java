// Copyright Eagle Legacy Modernization LLC, 2010-date
// Added on the shane branch, Dec 2026: s.strip(), s.stripLeading(), s.stripTrailing() (Java 11).

package com.eagle.programmar.Java.Methods;

import com.eagle.generate.EagleGenerator;
import com.eagle.interpret.EagleInterpreter;
import com.eagle.interpret.EagleRunnable;
import com.eagle.programmar.Generate.ModernGenerator;
import com.eagle.programmar.Java.Java_Expression;
import com.eagle.programmar.Java.Java_Generator;
import com.eagle.programmar.Java.Terminals.Java_KeywordChoice;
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

public class Java_StripMethod extends PrecedenceOperator
		implements EagleRunnable, EagleTransformableExpression
{
	public @S(10) Java_Expression expression = new Java_Expression(this, AllowedPrecedence.ATLEAST);
	public @S(20) @NOSPACE PunctuationPeriod dot;
	public @S(30) @NOSPACE Java_KeywordChoice STRIP = new Java_KeywordChoice("strip", "stripLeading", "stripTrailing");
	public @S(40) @NOSPACE PunctuationLeftParen leftParen;
	public @S(50) @NOSPACE PunctuationRightParen rightParen;

	@Override
	public void interpret(EagleInterpreter interpreter)
	{
		String str = interpreter.getStrValue(expression);
		switch (STRIP.getValue())
		{
		case "strip":
			interpreter.pushStr(str.strip());
			return;
		case "stripLeading":
			interpreter.pushStr(str.stripLeading());
			return;
		case "stripTrailing":
			interpreter.pushStr(str.stripTrailing());
			return;
		}
		throw new RuntimeException("Unexpected method: " + STRIP);
	}

	@Override
	public AbstractExpression transformExpression(EagleTransformer transformer,
			EagleGenerator<AbstractStatement, AbstractExpression, AbstractVariable, AbstractType> generator)
	{
		AbstractExpression theExpr = transformer.transformExpression(generator, expression);
		String which = STRIP.getValue();
		return ModernGenerator.of(generator, "strip").newStripFunction(theExpr,
				!which.equals("stripTrailing"), !which.equals("stripLeading"), this);
	}

	public static Java_Expression generateStrip(Java_Expression expr, String which, AbstractToken source)
	{
		Java_StripMethod stripMeth = new Java_StripMethod();
		stripMeth.expression = expr;
		stripMeth.dot = new PunctuationPeriod();
		stripMeth.STRIP.setValue(which);
		stripMeth.leftParen = new PunctuationLeftParen();
		stripMeth.rightParen = new PunctuationRightParen();

		stripMeth.setTransformationSource(source);
		return Java_Generator.wrapExpression(stripMeth);
	}
}
