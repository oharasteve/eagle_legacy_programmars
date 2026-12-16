// Copyright Eagle Legacy Modernization LLC, 2010-date
// Added on the shane branch, Dec 2026: expr is pattern, as in num is >= 0 and <= 9

package com.eagle.programmar.CSharp.Expressions;

import com.eagle.generate.EagleGenerator;
import com.eagle.interpret.EagleInterpreter;
import com.eagle.interpret.EagleRunnable;
import com.eagle.math.EagleValue;
import com.eagle.programmar.CSharp.CSharp_Expression;
import com.eagle.programmar.CSharp.Terminals.CSharp_Keyword;
import com.eagle.tokens.PrecedenceOperator;
import com.eagle.tokens.interfaces.AbstractExpression;
import com.eagle.tokens.interfaces.AbstractStatement;
import com.eagle.tokens.interfaces.AbstractType;
import com.eagle.tokens.interfaces.AbstractVariable;
import com.eagle.transform.EagleTransformableExpression;
import com.eagle.transform.EagleTransformer;

public class CSharp_IsPatternExpression extends PrecedenceOperator
		implements EagleRunnable, EagleTransformableExpression
{
	public @S(10) CSharp_Expression expr = new CSharp_Expression(this, AllowedPrecedence.ATLEAST);
	public @S(20) @DOC("operators/patterns") CSharp_Keyword IS = new CSharp_Keyword("is");
	public @S(30) CSharp_Pattern pattern;

	@Override
	public void interpret(EagleInterpreter interpreter)
	{
		EagleValue value = interpreter.getEagleValue(expr);
		interpreter.pushBool(pattern.matches(interpreter, value));
	}

	// x is >= 0 and <= 9 becomes x >= 0 && x <= 9, so x is tested more than once: it must be a name
	@Override
	public AbstractExpression transformExpression(EagleTransformer transformer,
			EagleGenerator<AbstractStatement, AbstractExpression, AbstractVariable, AbstractType> generator)
	{
		if (!(expr.getWhich() instanceof CSharp_VariableExpression))
		{
			throw new RuntimeException("Need to implement: an is-pattern on " + expr + ", which is not a variable");
		}
		AbstractExpression test = pattern.transform(transformer, generator, expr);
		if (pattern.isCompound())
		{
			test = generator.newParenthesizedExpression(test, this);
		}
		return test;
	}
}
