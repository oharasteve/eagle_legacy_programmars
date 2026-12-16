// Copyright Eagle Legacy Modernization LLC, 2010-date
// Original author: Steven A. O'Hara, Apr 1, 2024

package com.eagle.programmar.Go.Expressions;

import com.eagle.generate.AssignmentEnum;
import com.eagle.generate.EagleGenerator;
import com.eagle.generate.SubscriptEnum;
import com.eagle.interpret.EagleInterpreter;
import com.eagle.interpret.EagleRunnable;
import com.eagle.math.EagleArray;
import com.eagle.math.EagleInteger;
import com.eagle.math.EagleString;
import com.eagle.math.EagleValue;
import com.eagle.programmar.Go.Go_Expression;
import com.eagle.programmar.Go.Go_Variable;
import com.eagle.programmar.Go.Functions.Go_Library;
import com.eagle.programmar.Go.Statements.Go_BlockStatement;
import com.eagle.programmar.Go.Symbols.Go_Identifier_Reference;
import com.eagle.programmar.Go.Terminals.Go_PunctuationChoice;
import com.eagle.programmar.Go.Values.Go_StructValue;
import com.eagle.tokens.PrecedenceOperator;
import com.eagle.tokens.interfaces.AbstractExpression;
import com.eagle.tokens.interfaces.AbstractStatement;
import com.eagle.tokens.interfaces.AbstractType;
import com.eagle.tokens.interfaces.AbstractVariable;
import com.eagle.transform.EagleTransformableExpression;
import com.eagle.transform.EagleTransformer;

public class Go_AssignmentExpression extends PrecedenceOperator
		implements EagleRunnable, EagleTransformableExpression
{
	public @S(10) Go_Expression varExpr = new Go_Expression(this, AllowedPrecedence.HIGHER);
	public @S(20) Go_PunctuationChoice equals = new Go_PunctuationChoice("=", ":=", "*=", "/=", "%=", "+=", "-=");
	public @S(30) Go_Expression expr = new Go_Expression(this, AllowedPrecedence.ATLEAST);

	@Override
	public void interpret(EagleInterpreter interpreter)
	{
		if (!(varExpr.getWhich() instanceof Go_VariableExpression))
		{
			throw new RuntimeException("Can only handle simple assignments, not  " + varExpr.getWhich());
		}

		Go_Variable variable = ((Go_VariableExpression) varExpr.getWhich()).variable;
		EagleValue val = interpreter.getEagleValue(expr);
		Go_Identifier_Reference id = variable.vars.first();
		if (variable.vars.getPrimaryCount() > 1 || (variable.subscript != null && variable.subscript.isPresent()))
		{
			assignElement(interpreter, variable, val);
			return;
		}

		// Changed on the shane branch, Dec 2026: := declares a new variable in the current scope;
		// += joins strings; *=, /= and %= as in Go (integer division truncates toward zero)
		if (equals.getValue().equals(":="))
		{
			interpreter.defineSymbol(id, id.toString(), val);
			return;
		}
		if (equals.getValue().equals("="))
		{
			if (interpreter.findSymbol(id.getValue()) == null)
			{
				Go_BlockStatement.setUndeclared(interpreter, id, id.toString(), val);
				return;
			}
			interpreter.setSymbol(id, id.toString(), val);
			return;
		}

		EagleValue oldValue = interpreter.findSymbol(id.getValue());
		if (oldValue == null)
		{
			throw new RuntimeException("Undefined: " + id.getValue());
		}
		if (equals.getValue().equals("+=") && oldValue.isString())
		{
			interpreter.setSymbol(id, id.toString(), new EagleString(oldValue.forceStringValue() + val.forceStringValue()));
			return;
		}

		int left = oldValue.forceIntegerValue();
		int right = val.forceIntegerValue();
		int newVal;
		switch (equals.getValue())
		{
		case "+=":
			newVal = left + right;
			break;
		case "-=":
			newVal = left - right;
			break;
		case "*=":
			newVal = left * right;
			break;
		case "/=":
			if (right == 0) throw new RuntimeException("integer divide by zero");
			newVal = left / right;
			break;
		case "%=":
			if (right == 0) throw new RuntimeException("integer divide by zero");
			newVal = left % right;
			break;
		default:
			throw new RuntimeException("Unable to handle assignment operator: " + equals.getValue());
		}
		interpreter.setSymbol(id, id.toString(), new EagleInteger(newVal));
	}

	// Added on the shane branch, Dec 2026: a[i] = v and s.f = v (only plain =)
	private void assignElement(EagleInterpreter interpreter, Go_Variable variable, EagleValue val)
	{
		if (!equals.getValue().equals("="))
		{
			throw new RuntimeException("Can only use = on an element or a field, not " + equals.getValue());
		}

		EagleValue target = interpreter.findSymbol(variable.vars.first().getValue());
		int last = variable.vars.getPrimaryCount() - 1;
		boolean hasSubscript = variable.subscript != null && variable.subscript.isPresent();
		for (int i = 1; i <= last; i++)
		{
			if (!(target instanceof Go_StructValue))
			{
				throw new RuntimeException("Unable to select a field from " + target);
			}
			Go_StructValue struct = (Go_StructValue) target;
			String field = variable.vars.getPrimaryElement(i).getValue();
			if (i == last && !hasSubscript)
			{
				struct.getField(field); // Must exist
				struct.setField(field, val);
				return;
			}
			target = struct.getField(field);
		}

		if (!(target instanceof EagleArray))
		{
			throw new RuntimeException("Unable to assign an element of " + target);
		}
		int index = interpreter.getIntValue(variable.subscript.expr);
		Go_Library.index(target, index); // Panics when out of range
		((EagleArray) target).setValue(index, val);
	}

	@Override
	public AbstractExpression transformExpression(EagleTransformer transformer,
			EagleGenerator<AbstractStatement, AbstractExpression, AbstractVariable, AbstractType> generator)
	{
		if (!(varExpr.getWhich() instanceof Go_VariableExpression))
		{
			throw new RuntimeException("Can only handle simple assignments, not  " + varExpr.getWhich());
		}

		Go_Variable variable = ((Go_VariableExpression) varExpr.getWhich()).variable;
		AssignmentEnum asg;
		switch (equals.getValue())
		{
		case "=", ":=":
			asg = AssignmentEnum.EQUALS;
			break;
		case "+=":
			asg = AssignmentEnum.PLUS_EQUALS;
			break;
		case "-=":
			asg = AssignmentEnum.MINUS_EQUALS;
			break;
		default:
			throw new RuntimeException("Unexpected assignment operator: " + equals);
		}

		AbstractExpression subscrExpr = null;
		if (variable.subscript != null && variable.subscript.isPresent())
		{
			subscrExpr = transformer.transformExpression(generator, variable.subscript.expr);
		}
		AbstractExpression value = transformer.transformExpression(generator, expr);
		AbstractExpression asgExpr = generator.newAssignmentExpression(variable.vars.first().getValue(),
				SubscriptEnum.FIRST_IS_ZERO, subscrExpr, asg, value, this);
		return asgExpr;
	}
}
