// Copyright Eagle Legacy Modernization, 2010-date
// Original author: Steven A. O'Hara, Mar 31, 2024

package com.eagle.programmar.C.Expressions;

import com.eagle.generate.EagleGenerator;
import com.eagle.interpret.EagleInterpreter;
import com.eagle.interpret.EagleRunnable;
import com.eagle.programmar.C.C_Expression;
import com.eagle.programmar.C.Terminals.C_Punctuation;
import com.eagle.programmar.Generate.ModernGenerator;
import com.eagle.tokens.PrecedenceOperator;
import com.eagle.tokens.interfaces.AbstractExpression;
import com.eagle.tokens.interfaces.AbstractStatement;
import com.eagle.tokens.interfaces.AbstractType;
import com.eagle.tokens.interfaces.AbstractVariable;
import com.eagle.tokens.punctuation.PunctuationColon;
import com.eagle.transform.EagleTransformableExpression;
import com.eagle.transform.EagleTransformer;

public class C_TrueFalseExpression extends PrecedenceOperator
		implements EagleRunnable, EagleTransformableExpression
{
	public @S(10) C_Expression left = new C_Expression(this, AllowedPrecedence.HIGHER);
	public @S(20) C_Punctuation questionMark = new C_Punctuation('?');
	public @S(30) C_Expression middle = new C_Expression(this, AllowedPrecedence.ATLEAST);
	public @S(40) PunctuationColon colon;
	public @S(50) C_Expression rightTF = new C_Expression(this, AllowedPrecedence.ATLEAST);

	@Override
	public void interpret(EagleInterpreter interpreter)
	{
		// Only the chosen operand is evaluated
		boolean cond = interpreter.getBoolValue(left);
		interpreter.pushEagleValue(interpreter.getEagleValue(cond ? middle : rightTF));
	}

	// Added on the shane branch, Dec 2026: c ? a : b, for targets that have a word for it
	@Override
	public AbstractExpression transformExpression(EagleTransformer transformer,
			EagleGenerator<AbstractStatement, AbstractExpression, AbstractVariable, AbstractType> generator)
	{
		return ModernGenerator.of(generator, "a conditional expression (?:)").newConditionalExpression(
				transformer.transformExpression(generator, left),
				transformer.transformExpression(generator, middle),
				transformer.transformExpression(generator, rightTF), this);
	}
}
