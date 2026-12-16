// Copyright Eagle Legacy Modernization, 2010-date
// Original author: Steven A. O'Hara, Mar 31, 2024

package com.eagle.programmar.Java.Expressions;

import com.eagle.generate.EagleGenerator;
import com.eagle.interpret.EagleInterpreter;
import com.eagle.interpret.EagleRunnable;
import com.eagle.programmar.Java.Java_Expression;
import com.eagle.programmar.Java.Java_Generator;
import com.eagle.programmar.Java.Java_Type;
import com.eagle.programmar.Java.Java_Type.Java_IdList;
import com.eagle.programmar.Java.Terminals.Java_KeywordChoice;
import com.eagle.tokens.AbstractToken;
import com.eagle.tokens.PrimaryOperator;
import com.eagle.tokens.SeparatedList;
import com.eagle.tokens.interfaces.AbstractExpression;
import com.eagle.tokens.interfaces.AbstractStatement;
import com.eagle.tokens.interfaces.AbstractType;
import com.eagle.tokens.interfaces.AbstractVariable;
import com.eagle.tokens.punctuation.PunctuationAmpersand;
import com.eagle.tokens.punctuation.PunctuationLeftParen;
import com.eagle.tokens.punctuation.PunctuationRightParen;
import com.eagle.transform.EagleTransformableExpression;
import com.eagle.transform.EagleTransformer;

public class Java_CastExpression extends PrimaryOperator
		implements EagleRunnable, EagleTransformableExpression
{
	public @S(10) PunctuationLeftParen leftParen;
	public @S(20) @NOSPACE SeparatedList<Java_Type, PunctuationAmpersand> types;
	public @S(30) @NOSPACE PunctuationRightParen rightParen;
	public @S(40) Java_Expression expr;

	@Override
	public void interpret(EagleInterpreter interpreter)
	{
		if (types.size() == 1)
		{
			Java_Type typ = types.first();
			if (typ.typeName.getWhich() instanceof Java_KeywordChoice)
			{
				Java_KeywordChoice kw = (Java_KeywordChoice) typ.typeName.getWhich();
				if (kw.getValue().equals("int"))
				{
					double val = interpreter.getDoubleValue(expr);
					interpreter.pushInt((int) val);
					return;
				}
			}
		}

		// Shane branch, Dec 2026: a cast to a class or interface type, (IntFunction<String>) f,
		// leaves the value as it is
		if (types.size() == 1 && types.first().typeName.getWhich() instanceof Java_IdList)
		{
			interpreter.pushEagleValue(interpreter.getEagleValue(expr));
			return;
		}
		throw new RuntimeException("Unexpected cast type: " + types.first());
	}

	@Override
	public AbstractExpression transformExpression(EagleTransformer transformer,
			EagleGenerator<AbstractStatement, AbstractExpression, AbstractVariable, AbstractType> generator)
	{
		// Shane branch, Dec 2026: only the casts interpret understands that leave the value as it is
		if (types.size() == 1 && types.first().typeName.getWhich() instanceof Java_IdList)
		{
			return transformer.transformExpression(generator, expr);
		}
		throw new RuntimeException("Please make the cast " + this + " transformable");
	}

	public static Java_Expression newCastExpression(Java_Type type,
			Java_Expression expr, AbstractToken source)
	{
		Java_CastExpression cast = new Java_CastExpression();
		cast.leftParen = new PunctuationLeftParen();
		cast.types = new SeparatedList<Java_Type, PunctuationAmpersand>();
		cast.types.addPrimaryElement(type);
		cast.rightParen = new PunctuationRightParen();

		if (expr.getWhich() instanceof Java_ParenthesizedExpression)
		{
			cast.expr = expr;
		}
		else
		{
			cast.expr = Java_ParenthesizedExpression.generateParentheses(expr, expr);
		}

		cast.setTransformationSource(source);
		return Java_Generator.wrapExpression(cast);
	}
}
