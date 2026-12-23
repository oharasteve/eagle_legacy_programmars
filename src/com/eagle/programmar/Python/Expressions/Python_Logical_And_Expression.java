// Copyright Eagle Legacy Modernization LLC, 2010-date
// Original author: Steven A. O'Hara, Apr 1, 2024

package com.eagle.programmar.Python.Expressions;

import com.eagle.generate.EagleGenerator;
import com.eagle.interpret.EagleInterpreter;
import com.eagle.interpret.EagleRunnable;
import com.eagle.math.EagleValue;
import com.eagle.programmar.Python.Python_Expression;
import com.eagle.programmar.Python.Python_Generator;
import com.eagle.programmar.Python.Terminals.Python_Comment;
import com.eagle.programmar.Python.Terminals.Python_Keyword;
import com.eagle.tokens.AbstractToken;
import com.eagle.tokens.PrecedenceOperator;
import com.eagle.tokens.TokenList;
import com.eagle.tokens.interfaces.AbstractExpression;
import com.eagle.tokens.interfaces.AbstractStatement;
import com.eagle.tokens.interfaces.AbstractType;
import com.eagle.tokens.interfaces.AbstractVariable;
import com.eagle.transform.EagleTransformableExpression;
import com.eagle.transform.EagleTransformer;

public class Python_Logical_And_Expression extends PrecedenceOperator
		implements EagleRunnable, EagleTransformableExpression
{
	public @S(10) Python_Expression left = new Python_Expression(this, AllowedPrecedence.ATLEAST);
	public @S(20) Python_Keyword AND = new Python_Keyword("and");
	public @S(30) @OPT TokenList<Python_Comment> comment;
	public @S(40) Python_Expression right = new Python_Expression(this, AllowedPrecedence.HIGHER);

	@Override
	public void interpret(EagleInterpreter interpreter)
	{
		// Changed on the shane branch, Dec 2026: the value is an operand, so 0 and x is 0
		EagleValue first = interpreter.getEagleValue(left);
		if (Python_Expression.isTrue(first))
		{
			interpreter.tryToInterpret(right);
		}
		else
		{
			// Short circuit, don't bother with RHS
			interpreter.pushEagleValue(first);
		}
	}

	@Override
	public AbstractExpression transformExpression(EagleTransformer transformer,
			EagleGenerator<AbstractStatement, AbstractExpression, AbstractVariable, AbstractType> generator)
	{
		AbstractExpression leftExpr = transformer.transformExpression(generator, left);
		AbstractExpression rightExpr = transformer.transformExpression(generator, right);
		return generator.newLogicalAndExpression(leftExpr, rightExpr, this);
	}

	public static Python_Expression generateLogicalAnd(Python_Expression leftExpr,
			Python_Expression rightExpr, AbstractToken source)
	{
		Python_Logical_And_Expression andExpr = new Python_Logical_And_Expression();
		andExpr.left = leftExpr;
		andExpr.right = rightExpr;
		andExpr.setTransformationSource(source);
		return Python_Generator.wrapExpression(andExpr);
	}
}
