// Copyright Eagle Legacy Modernization, 2010-date
// Original author: Steven A. O'Hara, May 17, 2024

package com.eagle.programmar.AWK.Statements;

import com.eagle.generate.AssignmentEnum;
import com.eagle.generate.EagleGenerator;
import com.eagle.generate.SubscriptEnum;
import com.eagle.interpret.EagleInterpreter;
import com.eagle.interpret.EagleRunnable;
import com.eagle.math.EagleValue;
import com.eagle.programmar.AWK.AWK_Expression;
import com.eagle.programmar.AWK.AWK_Variable;
import com.eagle.programmar.AWK.AWK_Variable.AWK_VarSubscript;
import com.eagle.programmar.AWK.Terminals.AWK_PunctuationChoice;
import com.eagle.programmar.AWK.Values.AWK_Value;
import com.eagle.tokens.TokenSequence;
import com.eagle.tokens.interfaces.AbstractExpression;
import com.eagle.tokens.interfaces.AbstractStatement;
import com.eagle.tokens.interfaces.AbstractType;
import com.eagle.tokens.interfaces.AbstractVariable;
import com.eagle.transform.EagleTransformableStatement;
import com.eagle.transform.EagleTransformer;

public class AWK_Assignment extends TokenSequence
		implements EagleRunnable, AbstractStatement, EagleTransformableStatement
{
	public @S(10) AWK_Variable variable;
	public @S(20) AWK_PunctuationChoice equals = new AWK_PunctuationChoice("=", "+=", "-=", "*=", "/=", "%=", "^=", "**=");
	public @S(30) AWK_Expression expr;

	@Override
	public void interpret(EagleInterpreter interpreter)
	{
		String key = variable.key(interpreter);
		EagleValue val = interpreter.getEagleValue(expr);
		String oper = equals.getValue();
		if (!oper.equals("="))
		{
			// x += y is x = x + y
			EagleValue var = variable.fetchAt(interpreter, key);
			val = AWK_Value.arithmetic(oper.substring(0, oper.length() - 1), var, val);
		}
		variable.storeAt(interpreter, variable, key, val);
	}

	@Override
	public AbstractStatement transformStatement(EagleTransformer transformer,
			EagleGenerator<AbstractStatement, AbstractExpression, AbstractVariable, AbstractType> generator)
	{
		AssignmentEnum asg;
		switch (equals.getValue())
		{
		case "=":
			asg = AssignmentEnum.EQUALS;
			break;
		case "+=":
			asg = AssignmentEnum.PLUS_EQUALS;
			break;
		case "-=":
			asg = AssignmentEnum.MINUS_EQUALS;
			break;
		default:
			throw new RuntimeException("Unexpected assignment operator: " + equals.getValue());
		}

		String varName = variable.id.getValue();
		if (varName.equals("true") || varName.equals("false"))
		{
			// Sorry, cannot redefine true or false
			return null;
		}

		AbstractExpression value = transformer.transformExpression(generator, expr);
		if (variable.subscripts != null && variable.subscripts.size() == 1)
		{
			AWK_VarSubscript varSub = variable.subscripts.first();
			AbstractExpression subscrExpr = transformer.transformExpression(generator, varSub.expr);
			AbstractExpression hashExpr = generator.newHashAssignment(varName, subscrExpr, value, this);
			return generator.newExpressionStatement(hashExpr, this);
		}

		AbstractExpression asgExpr = generator.newAssignmentExpression(varName,
				SubscriptEnum.FIRST_IS_ZERO, null, asg, value, this);
		return generator.newExpressionStatement(asgExpr, this);
	}
}