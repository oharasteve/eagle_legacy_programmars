// Copyright Eagle Legacy Modernization, 2010-date
// Original author: Steven A. O'Hara, Apr 1, 2024

package com.eagle.programmar.Javascript.Expressions;

import java.util.ArrayList;

import com.eagle.generate.EagleGenerator;
import com.eagle.programmar.Javascript.Javascript_Transform;
import com.eagle.tokens.interfaces.AbstractExpression;
import com.eagle.tokens.interfaces.AbstractStatement;
import com.eagle.tokens.interfaces.AbstractType;
import com.eagle.tokens.interfaces.AbstractVariable;
import com.eagle.transform.EagleTransformableExpression;
import com.eagle.transform.EagleTransformer;
import com.eagle.programmar.Javascript.Javascript_Expression;
import com.eagle.interpret.EagleInterpreter;
import com.eagle.interpret.EagleRunnable;
import com.eagle.programmar.Javascript.Javascript_Variable;
import com.eagle.tokens.AbstractToken;
import com.eagle.math.EagleValue;
import com.eagle.programmar.Javascript.Runtime.JsValues;
import com.eagle.programmar.Javascript.Runtime.JsRuntime;
import com.eagle.programmar.Javascript.Terminals.Javascript_PunctuationChoice;
import com.eagle.tokens.PrecedenceOperator;
import com.eagle.programmar.Javascript.TypeScript.TypeScript_Generator;
import com.eagle.programmar.Javascript.Terminals.Javascript_Number;

public class Javascript_Subfield extends PrecedenceOperator implements EagleRunnable, EagleTransformableExpression
{
	public @S(10) Javascript_Expression left = new Javascript_Expression(this, AllowedPrecedence.ATLEAST);
	public @S(20) @NOSPACE Javascript_PunctuationChoice dot = new Javascript_PunctuationChoice(".", "?.");
	public @S(30) @NOSPACE Javascript_Expression right = new Javascript_Expression(this, AllowedPrecedence.HIGHER);

	@Override
	public void interpret(EagleInterpreter interpreter)
	{
		JsRuntime rt = JsRuntime.of(interpreter);
		EagleValue target = rt.eval(left);
		if ("?.".equals(dot.getValue()) && JsValues.isNullish(target)) { interpreter.pushEagleValue(JsValues.undefined()); return; }
		AbstractToken which = right.getWhich();
		if (which instanceof Javascript_FunctionCall)
		{
			Javascript_FunctionCall call = (Javascript_FunctionCall) which;
			interpreter.pushEagleValue(Javascript_FunctionCall.invoke(rt, call.functionName, call.arguments, target, this));
		}
		else if (which instanceof Javascript_VariableExpression)
		{
			interpreter.pushEagleValue(Javascript_Variable.evaluate(rt, ((Javascript_VariableExpression) which).variable, target, 0));
		}
		else if (which instanceof com.eagle.programmar.Javascript.Functions.Javascript_Length)
		{
			com.eagle.programmar.Javascript.Functions.Javascript_Length len = (com.eagle.programmar.Javascript.Functions.Javascript_Length) which;
			interpreter.pushEagleValue(rt.getProperty(Javascript_Variable.evaluate(rt, len.variableName, target, 0), "length", false));
		}
		else
		{
			throw new RuntimeException("Cannot read a " + which.getClass().getSimpleName() + " as a member");
		}
	}

	/** expression.method(args), as 'ab '.trimEnd(), and expression.length (Dec 2026) */
	@Override
	public AbstractExpression transformExpression(EagleTransformer transformer,
			EagleGenerator<AbstractStatement, AbstractExpression, AbstractVariable, AbstractType> generator)
	{
		if (!".".equals(dot.getValue())) throw new RuntimeException("Cannot translate ?. yet: " + this);
		AbstractExpression receiver = transformer.transformExpression(generator, left);
		AbstractToken which = right.getWhich();
		String name = null;
		boolean global = false;
		if (left.getWhich() instanceof Javascript_VariableExpression)
		{
			Javascript_Variable v = ((Javascript_VariableExpression) left.getWhich()).variable;
			if (Javascript_Transform.qualifierCount(v) == 0)
			{
				name = Javascript_Variable.firstName(v);
				global = Javascript_Transform.isGlobal(v);
			}
		}
		if (which instanceof Javascript_FunctionCall)
		{
			Javascript_FunctionCall call = (Javascript_FunctionCall) which;
			if (Javascript_Transform.qualifierCount(call.functionName) == 0 && !JsRuntime.has(call.moreCalls))
			{
				ArrayList<Javascript_Expression> args = new ArrayList<Javascript_Expression>();
				for (int i = 0; i < JsRuntime.count(call.arguments.expressions); i++) args.add(call.arguments.expressions.getPrimaryElement(i));
				return Javascript_Transform.methodOn(transformer, generator, receiver, name, global,
						Javascript_Variable.firstName(call.functionName), args, this);
			}
		}
		if (which instanceof Javascript_VariableExpression)
		{
			Javascript_Variable v = ((Javascript_VariableExpression) which).variable;
			if (Javascript_Transform.qualifierCount(v) == 0 && "length".equals(Javascript_Variable.firstName(v)))
			{
				return generator.newLengthFunction(receiver, this);
			}
		}
		throw new RuntimeException("Cannot translate the member " + right + " of an expression yet");
	}

	// Added on the shane branch, Dec 2026: a property or a method of a value, for the TypeScript_Generator
	public static Javascript_Expression generateProperty(Javascript_Expression expr, String name, AbstractToken source)
	{
		Javascript_Expression field = TypeScript_Generator.wrapExpression(
				Javascript_VariableExpression.generateVariable(Javascript_Variable.newWrittenVariable(name), source));
		return generateSubfield(expr, field, source);
	}

	public static Javascript_Expression generateMethodCall(Javascript_Expression expr, String name,
			ArrayList<Javascript_Expression> args, AbstractToken source)
	{
		Javascript_Expression call = Javascript_FunctionCall.generateInvocation(Javascript_Variable.newWrittenVariable(name),
				args, null, source);
		return generateSubfield(expr, call, source);
	}

	private static Javascript_Expression generateSubfield(Javascript_Expression expr, Javascript_Expression field,
			AbstractToken source)
	{
		Javascript_Subfield subfield = new Javascript_Subfield();
		// 5.toFixed(2) would be read as a decimal point
		if (expr.getWhich() instanceof Javascript_Number)
		{
			subfield.left = Javascript_Parenthesized_Expression.generateParentheses(expr, source);
		}
		else
		{
			subfield.left = Javascript_Parenthesized_Expression.generateParenthesesIfNeeded(expr, source);
		}
		subfield.dot.setValue(".");
		subfield.right = field;
		subfield.setTransformationSource(source);
		return TypeScript_Generator.wrapExpression(subfield);
	}
}
