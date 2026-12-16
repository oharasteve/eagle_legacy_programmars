// Copyright Eagle Legacy Modernization, 2010-date
// Original author: Steven A. O'Hara, Apr 1, 2024

package com.eagle.programmar.CSharp.Expressions;

import com.eagle.generate.AssignmentEnum;
import com.eagle.generate.EagleGenerator;
import com.eagle.generate.SubscriptEnum;
import com.eagle.interpret.EagleInterpreter;
import com.eagle.interpret.EagleRunnable;
import com.eagle.math.EagleArray;
import com.eagle.math.EagleDouble;
import com.eagle.math.EagleInteger;
import com.eagle.math.EagleString;
import com.eagle.math.EagleValue;
import com.eagle.programmar.CSharp.CSharp_Expression;
import com.eagle.programmar.CSharp.CSharp_Generator;
import com.eagle.programmar.CSharp.CSharp_Variable;
import com.eagle.programmar.CSharp.Symbols.CSharp_Identifier_Reference;
import com.eagle.programmar.CSharp.Terminals.CSharp_PunctuationChoice;
import com.eagle.programmar.CSharp.Values.CSharp_ValueText;
import com.eagle.tokens.AbstractToken;
import com.eagle.tokens.PrecedenceOperator;
import com.eagle.tokens.interfaces.AbstractExpression;
import com.eagle.tokens.interfaces.AbstractStatement;
import com.eagle.tokens.interfaces.AbstractType;
import com.eagle.tokens.interfaces.AbstractVariable;
import com.eagle.transform.EagleTransformableExpression;
import com.eagle.transform.EagleTransformer;

public class CSharp_AssignmentExpression extends PrecedenceOperator
		implements EagleRunnable, EagleTransformableExpression
{
	public @S(10) CSharp_Expression var = new CSharp_Expression(this, AllowedPrecedence.HIGHER);
	public @S(20) CSharp_PunctuationChoice operator = new CSharp_PunctuationChoice(
			"=", "*=", "/=", "%=", "+=", "-=",
			"<<=", ">>=", ">>>=", "&=", "^=", "|=");
	public @S(30) CSharp_Expression expr;

	@Override
	public void interpret(EagleInterpreter interpreter)
	{
		if (!(var.getWhich() instanceof CSharp_VariableExpression))
		{
			throw new RuntimeException("Unexpected assignment variable: " + var.getWhich());
		}

		CSharp_VariableExpression varExpr = (CSharp_VariableExpression) var.getWhich();
		AbstractToken token = varExpr.variable.firstId.getWhich();
		if (token instanceof CSharp_Identifier_Reference && varExpr.variable.subscript != null
				&& varExpr.variable.subscript.size() > 0)
		{
			// Added on the shane branch, Dec 2026: a[i] = v and a[i] op= v set one element
			CSharp_Identifier_Reference id = (CSharp_Identifier_Reference) token;
			EagleValue array = interpreter.findSymbol(id.toString());
			if (!(array instanceof EagleArray))
			{
				throw new RuntimeException("Cannot assign to an element of " + id.toString());
			}
			int sub = interpreter.getIntValue(varExpr.variable.subscript.first().expr);
			EagleValue oldVal = ((EagleArray) array).getValue(sub); // Out of range throws, as in C#
			EagleValue newVal = interpreter.getEagleValue(expr);
			if (!operator.getValue().equals("="))
			{
				newVal = compound(operator.getValue(), oldVal, newVal);
			}
			((EagleArray) array).setValue(sub, newVal);
		}
		else if (token instanceof CSharp_Identifier_Reference)
		{
			CSharp_Identifier_Reference id = (CSharp_Identifier_Reference) token;
			switch (operator.getValue())
			{
			case "=":
				EagleValue val = interpreter.getEagleValue(expr);
				interpreter.setSymbol(var, id.getValue(), val);
				break;
			case "+=":
			case "-=":
			case "*=":
			case "/=":
			case "%=":
				// Changed on the shane branch, Dec 2026: += on strings and doubles, and *= /= %=;
				// the variable is read before the right side is evaluated, as C# does
				EagleValue oldVar = interpreter.findSymbol(id.toString());
				EagleValue newVal = interpreter.getEagleValue(expr);
				interpreter.setSymbol(var, id.getValue(), compound(operator.getValue(), oldVar, newVal));
				break;
			default:
				throw new RuntimeException("Unexpected assignment operator: " + operator.getValue());
			}
		}
	}

	@Override
	public AbstractExpression transformExpression(EagleTransformer transformer,
			EagleGenerator<AbstractStatement, AbstractExpression, AbstractVariable, AbstractType> generator)
	{
		AssignmentEnum asg;
		switch (operator.getValue())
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
			throw new RuntimeException("Unexpected assignment operator: " + operator.getValue());
		}

		if (!(var.getWhich() instanceof CSharp_VariableExpression))
		{
			throw new RuntimeException("Can only assign variables");
		}
		CSharp_VariableExpression variableExpr = (CSharp_VariableExpression) var.getWhich();
		CSharp_Variable theVar = variableExpr.variable;

		AbstractExpression subscrExpr = null;
		if (theVar.subscript != null && theVar.subscript.size() > 0)
		{
			subscrExpr = transformer.transformExpression(generator, theVar.subscript.first().expr);
		}

		AbstractExpression value = transformer.transformExpression(generator, expr);
		AbstractToken which = theVar.firstId.getWhich();
		if (!(which instanceof CSharp_Identifier_Reference))
		{
			throw new RuntimeException("Have to assign to a regular variable");
		}
		CSharp_Identifier_Reference id = (CSharp_Identifier_Reference) which;

		AbstractExpression asgExpr = generator.newAssignmentExpression(id.getValue(),
				SubscriptEnum.FIRST_IS_ZERO, subscrExpr, asg, value, this);
		return asgExpr;
	}

	public static CSharp_Expression generateAssignment(CSharp_Variable variable,
			CSharp_Expression subscript, AssignmentEnum oper,
			CSharp_Expression expression, AbstractToken source)
	{
		CSharp_AssignmentExpression asgExpr = new CSharp_AssignmentExpression();
		
		String punct;
		switch (oper)
		{
		case EQUALS:
			punct = "=";
			break;
		case PLUS_EQUALS:
			punct = "+=";
			break;
		case MINUS_EQUALS:
			punct = "-=";
			break;
		default:
			throw new RuntimeException("Unexpected assignment operator: " + oper);
		}

		AbstractToken which = variable.firstId.getWhich();
		if (!(which instanceof CSharp_Identifier_Reference))
		{
			throw new RuntimeException("Unable to handle " + which);
		}
		CSharp_Identifier_Reference id = (CSharp_Identifier_Reference) which;

		asgExpr.var = CSharp_VariableExpression.generateVarExpr(id.getValue(),
				SubscriptEnum.FIRST_IS_ZERO, subscript, source);
		asgExpr.operator.setValue(punct);
		asgExpr.expr = expression;
		asgExpr.setTransformationSource(source);
		return CSharp_Generator.wrapExpression(asgExpr);
	}

	// Added on the shane branch, Dec 2026: x op= y
	private static EagleValue compound(String oper, EagleValue oldVal, EagleValue newVal)
	{
		if (oper.equals("+=") && (oldVal.isString() || newVal.isString()))
		{
			return new EagleString(CSharp_ValueText.toText(oldVal) + CSharp_ValueText.toText(newVal));
		}
		if (oldVal.isDouble() || newVal.isDouble())
		{
			double left = oldVal.forceDoubleValue();
			double right = newVal.forceDoubleValue();
			switch (oper)
			{
			case "+=":
				return new EagleDouble(left + right);
			case "-=":
				return new EagleDouble(left - right);
			case "*=":
				return new EagleDouble(left * right);
			case "/=":
				return new EagleDouble(left / right);
			default:
				return new EagleDouble(left % right);
			}
		}

		int left = oldVal.forceIntegerValue();
		int right = newVal.forceIntegerValue();
		switch (oper)
		{
		case "+=":
			return new EagleInteger(left + right);
		case "-=":
			return new EagleInteger(left - right);
		case "*=":
			return new EagleInteger(left * right);
		case "/=":
			if (right == 0) throw new RuntimeException("DivideByZeroException");
			return new EagleInteger(left / right);
		default:
			if (right == 0) throw new RuntimeException("DivideByZeroException");
			return new EagleInteger(left % right);
		}
	}
}
