// Copyright Eagle Legacy Modernization LLC, 2010-date
// Original author: Steven A. O'Hara, Apr 1, 2024

package com.eagle.programmar.Python.Expressions;

import com.eagle.generate.EagleGenerator;
import com.eagle.interpret.EagleInterpreter;
import com.eagle.interpret.EagleRunnable;
import com.eagle.programmar.Generate.ModernGenerator;
import com.eagle.programmar.Python.Python_Expression;
import com.eagle.programmar.Python.Python_Generator;
import com.eagle.programmar.Python.Terminals.Python_Keyword;
import com.eagle.tokens.AbstractToken;
import com.eagle.tokens.PrecedenceOperator;
import com.eagle.tokens.interfaces.AbstractExpression;
import com.eagle.tokens.interfaces.AbstractStatement;
import com.eagle.tokens.interfaces.AbstractType;
import com.eagle.tokens.interfaces.AbstractVariable;
import com.eagle.transform.EagleTransformableExpression;
import com.eagle.transform.EagleTransformer;

public class Python_If_Else_Expression extends PrecedenceOperator
		implements EagleRunnable, EagleTransformableExpression
{
	public @S(10) Python_Expression left = new Python_Expression(this, AllowedPrecedence.ATLEAST);
	public @S(20) Python_Keyword IF = new Python_Keyword("if");
	public @S(30) Python_Expression middle = new Python_Expression(this, AllowedPrecedence.HIGHER);
	public @S(40) Python_Keyword ELSE = new Python_Keyword("else");
	public @S(50) Python_Expression right = new Python_Expression(this, AllowedPrecedence.HIGHER);

	// Added on the shane branch, Dec 2026: only the chosen arm is evaluated
	@Override
	public void interpret(EagleInterpreter interpreter)
	{
		if (Python_Expression.isTrue(interpreter, middle))
		{
			interpreter.tryToInterpret(left);
		}
		else
		{
			interpreter.tryToInterpret(right);
		}
	}

	@Override
	public AbstractExpression transformExpression(EagleTransformer transformer,
			EagleGenerator<AbstractStatement, AbstractExpression, AbstractVariable, AbstractType> generator)
	{
		AbstractExpression cond = transformer.transformExpression(generator, middle);
		AbstractExpression whenTrue = transformer.transformExpression(generator, left);
		AbstractExpression whenFalse = transformer.transformExpression(generator, right);
		return ModernGenerator.of(generator, "a conditional expression (if else)")
				.newConditionalExpression(cond, whenTrue, whenFalse, this);
	}

	// Added on the shane branch, Dec 2026: whenTrue if cond else whenFalse, for ModernGenerator.
	// An arm that is itself conditional gets parentheses, since Python reads a if b else c if d else e
	// as a if b else (c if d else e).
	public static Python_Expression generateConditional(Python_Expression cond, Python_Expression whenTrue,
			Python_Expression whenFalse, AbstractToken source)
	{
		Python_If_Else_Expression expr = new Python_If_Else_Expression();
		expr.left = parenthesizeConditional(whenTrue, source);
		expr.IF = new Python_Keyword("if");
		expr.middle = cond;
		expr.ELSE = new Python_Keyword("else");
		expr.right = parenthesizeConditional(whenFalse, source);
		expr.setTransformationSource(source);
		return Python_Generator.wrapExpression(expr);
	}

	private static Python_Expression parenthesizeConditional(Python_Expression arm, AbstractToken source)
	{
		if (arm.getWhich() instanceof Python_If_Else_Expression)
		{
			return Python_Parenthesized_Expression.generateParentheses(arm, source);
		}
		return arm;
	}
}
