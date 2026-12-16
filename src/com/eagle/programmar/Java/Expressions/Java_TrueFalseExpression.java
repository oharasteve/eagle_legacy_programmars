// Copyright Eagle Legacy Modernization, 2010-date
// Original author: Steven A. O'Hara, Mar 31, 2024

package com.eagle.programmar.Java.Expressions;

import com.eagle.generate.EagleGenerator;
import com.eagle.interpret.EagleInterpreter;
import com.eagle.interpret.EagleRunnable;
import com.eagle.programmar.Generate.ModernGenerator;
import com.eagle.programmar.Java.Java_Expression;
import com.eagle.programmar.Java.Java_Generator;
import com.eagle.programmar.Java.Terminals.Java_Punctuation;
import com.eagle.tokens.AbstractToken;
import com.eagle.tokens.PrecedenceOperator;
import com.eagle.tokens.interfaces.AbstractExpression;
import com.eagle.tokens.interfaces.AbstractStatement;
import com.eagle.tokens.interfaces.AbstractType;
import com.eagle.tokens.interfaces.AbstractVariable;
import com.eagle.tokens.punctuation.PunctuationColon;
import com.eagle.transform.EagleTransformableExpression;
import com.eagle.transform.EagleTransformer;

public class Java_TrueFalseExpression extends PrecedenceOperator
		implements EagleRunnable, EagleTransformableExpression
{
	public @S(10) Java_Expression left = new Java_Expression(this, AllowedPrecedence.HIGHER);
	public @S(20) Java_Punctuation questionMark = new Java_Punctuation('?');
	public @S(30) Java_Expression middle = new Java_Expression(this, AllowedPrecedence.ATLEAST);
	public @S(40) PunctuationColon colon;
	public @S(50) Java_Expression right = new Java_Expression(this, AllowedPrecedence.ATLEAST);

	// Added on the shane branch, Dec 2026: run only the branch the condition picks
	@Override
	public void interpret(EagleInterpreter interpreter)
	{
		if (interpreter.getBoolValue(left))
		{
			interpreter.pushEagleValue(interpreter.getEagleValue(middle));
		}
		else
		{
			interpreter.pushEagleValue(interpreter.getEagleValue(right));
		}
	}

	@Override
	public AbstractExpression transformExpression(EagleTransformer transformer,
			EagleGenerator<AbstractStatement, AbstractExpression, AbstractVariable, AbstractType> generator)
	{
		return ModernGenerator.of(generator, "a conditional expression (?:)").newConditionalExpression(
				transformer.transformExpression(generator, left),
				transformer.transformExpression(generator, middle),
				transformer.transformExpression(generator, right), this);
	}

	// Added on the shane branch, Dec 2026: cond ? whenTrue : whenFalse, for ModernGenerator
	public static Java_Expression generateConditional(Java_Expression cond, Java_Expression whenTrue,
			Java_Expression whenFalse, AbstractToken source)
	{
		Java_TrueFalseExpression expr = new Java_TrueFalseExpression();
		expr.left = cond;
		expr.middle = whenTrue;
		expr.colon = new PunctuationColon();
		expr.right = whenFalse;
		expr.setTransformationSource(source);
		return Java_Generator.wrapExpression(expr);
	}
}
