// Copyright Eagle Legacy Modernization, 2010-date
// Original author: Steven A. O'Hara, Apr 1, 2024

package com.eagle.programmar.CSharp.Expressions;

import com.eagle.generate.EagleGenerator;
import com.eagle.interpret.EagleInterpreter;
import com.eagle.interpret.EagleRunnable;
import com.eagle.programmar.CSharp.CSharp_Expression;
import com.eagle.programmar.CSharp.CSharp_Generator;
import com.eagle.programmar.CSharp.Terminals.CSharp_Punctuation;
import com.eagle.programmar.Generate.ModernGenerator;
import com.eagle.tokens.AbstractToken;
import com.eagle.tokens.PrecedenceOperator;
import com.eagle.tokens.interfaces.AbstractExpression;
import com.eagle.tokens.interfaces.AbstractStatement;
import com.eagle.tokens.interfaces.AbstractType;
import com.eagle.tokens.interfaces.AbstractVariable;
import com.eagle.tokens.punctuation.PunctuationColon;
import com.eagle.transform.EagleTransformableExpression;
import com.eagle.transform.EagleTransformer;

public class CSharp_TrueFalseExpression extends PrecedenceOperator
		implements EagleRunnable, EagleTransformableExpression
{
	public @S(10) CSharp_Expression left = new CSharp_Expression(this, AllowedPrecedence.HIGHER);
	public @S(20) CSharp_Punctuation questionMark = new CSharp_Punctuation('?');
	public @S(30) CSharp_Expression middle = new CSharp_Expression(this, AllowedPrecedence.ATLEAST);
	public @S(40) PunctuationColon colon;
	public @S(50) CSharp_Expression right = new CSharp_Expression(this, AllowedPrecedence.ATLEAST);

	// Added on the shane branch, Dec 2026: only the chosen branch is evaluated
	@Override
	public void interpret(EagleInterpreter interpreter)
	{
		if (interpreter.getBoolValue(left))
		{
			interpreter.tryToInterpret(middle);
		}
		else
		{
			interpreter.tryToInterpret(right);
		}
	}

	// Added on the shane branch, Dec 2026
	@Override
	public AbstractExpression transformExpression(EagleTransformer transformer,
			EagleGenerator<AbstractStatement, AbstractExpression, AbstractVariable, AbstractType> generator)
	{
		AbstractExpression cond = transformer.transformExpression(generator, left);
		AbstractExpression whenTrue = transformer.transformExpression(generator, middle);
		AbstractExpression whenFalse = transformer.transformExpression(generator, right);
		return ModernGenerator.of(generator, "a conditional expression (?:)").newConditionalExpression(
				cond, whenTrue, whenFalse, this);
	}

	// Added on the shane branch, Dec 2026: cond ? whenTrue : whenFalse, for ModernGenerator
	public static CSharp_Expression generateConditional(CSharp_Expression cond, CSharp_Expression whenTrue,
			CSharp_Expression whenFalse, AbstractToken source)
	{
		CSharp_TrueFalseExpression expr = new CSharp_TrueFalseExpression();
		expr.left = cond;
		expr.middle = whenTrue;
		expr.colon = new PunctuationColon();
		expr.right = whenFalse;
		expr.setTransformationSource(source);
		return CSharp_Generator.wrapExpression(expr);
	}
}
