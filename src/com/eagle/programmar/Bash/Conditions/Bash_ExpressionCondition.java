// Copyright Eagle Legacy Modernization LLC, 2010-date
// Original author: Steven A. O'Hara, Jul 29, 2024

package com.eagle.programmar.Bash.Conditions;

import com.eagle.generate.EagleGenerator;
import com.eagle.generate.RelationalEnum;
import com.eagle.generate.TypeEnum;
import com.eagle.interpret.EagleInterpreter;
import com.eagle.interpret.EagleRunnable;
import com.eagle.metrics.Operator2Metrics.Oper2Types;
import com.eagle.programmar.Bash.Bash_Expression;
import com.eagle.programmar.Bash.Bash_Program;
import com.eagle.programmar.Bash.Expressions.Bash_VariableExpression;
import com.eagle.tokens.PrimaryOperator;
import com.eagle.tokens.interfaces.AbstractExpression;
import com.eagle.tokens.interfaces.AbstractStatement;
import com.eagle.tokens.interfaces.AbstractType;
import com.eagle.tokens.interfaces.AbstractVariable;
import com.eagle.transform.EagleTransformableExpression;
import com.eagle.transform.EagleTransformer;

public class Bash_ExpressionCondition extends PrimaryOperator implements EagleRunnable, EagleTransformableExpression
{
	public @S(10) Bash_Expression expression;

	@Override
	public void interpret(EagleInterpreter interpreter)
	{
		interpreter.tryToInterpret(expression);
	}

	@Override
	public AbstractExpression transformExpression(EagleTransformer transformer,
			EagleGenerator<AbstractStatement, AbstractExpression, AbstractVariable, AbstractType> generator)
	{
		AbstractExpression theExpr = transformer.transformExpression(generator, expression);
		if (!(expression.getWhich() instanceof Bash_VariableExpression))
		{
			return theExpr;
		}

		// [[ $str ]] is true when the string is not empty
		Bash_VariableExpression varExpr = (Bash_VariableExpression) expression.getWhich();
		TypeEnum type = Bash_Program.findVariableType(transformer, varExpr, varExpr.variable.id.getValue());
		if (type == TypeEnum.BOOLEAN)
		{
			return theExpr;
		}
		if (type != TypeEnum.STRING)
		{
			theExpr = generator.newStringFunction(type, theExpr, this);
		}
		AbstractExpression empty = generator.newLiteralExpression("", this);
		Oper2Types types = new Oper2Types(TypeEnum.STRING, TypeEnum.STRING);
		return generator.newRelationalExpression(types, theExpr, RelationalEnum.NOT_EQUALS, empty, this);
	}
}
