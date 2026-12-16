// Copyright Eagle Legacy Modernization, 2010-date
// Original author: Steven A. O'Hara, Jul 26, 2024

package com.eagle.programmar.Lisp.Functions;

import com.eagle.generate.AssignmentEnum;
import com.eagle.generate.EagleGenerator;
import com.eagle.generate.SubscriptEnum;
import com.eagle.interpret.EagleInterpreter;
import com.eagle.interpret.EagleRunnable;
import com.eagle.math.EagleValue;
import com.eagle.programmar.Lisp.Lisp_Expression;
import com.eagle.programmar.Lisp.Symbols.Lisp_Variable_Definition;
import com.eagle.programmar.Lisp.Terminals.Lisp_KeywordChoice;
import com.eagle.tokens.PrimaryOperator;
import com.eagle.tokens.interfaces.AbstractExpression;
import com.eagle.tokens.interfaces.AbstractStatement;
import com.eagle.tokens.interfaces.AbstractType;
import com.eagle.tokens.interfaces.AbstractVariable;
import com.eagle.tokens.punctuation.PunctuationLeftParen;
import com.eagle.tokens.punctuation.PunctuationRightParen;
import com.eagle.transform.EagleTransformableStatement;
import com.eagle.transform.EagleTransformer;

public class Lisp_SetfFunction extends PrimaryOperator
		implements EagleRunnable, AbstractStatement, EagleTransformableStatement
{
	public @S(10) PunctuationLeftParen leftParen;
	public @S(20) Lisp_KeywordChoice SETF = new Lisp_KeywordChoice("setf");
	public @S(30) Lisp_Variable_Definition variable;
	public @S(40) Lisp_Expression value;
	public @S(50) PunctuationRightParen rightParen;

	@Override
	public void interpret(EagleInterpreter interpreter)
	{
		EagleValue val = interpreter.getEagleValue(value);
		interpreter.setSymbol(variable, variable.getValue(), val);
	}

	@Override
	public AbstractStatement transformStatement(EagleTransformer transformer,
			EagleGenerator<AbstractStatement, AbstractExpression, AbstractVariable, AbstractType> generator)
	{
		AbstractExpression newValue = transformer.transformExpression(generator, value);
		AbstractExpression asgExpr = generator.newAssignmentExpression(variable.getValue(),
				SubscriptEnum.FIRST_IS_ZERO, null, AssignmentEnum.EQUALS, newValue, this);
		return generator.newExpressionStatement(asgExpr, this);
	}
}
