// Copyright Eagle Legacy Modernization, 2010-date
// Original author: Steven A. O'Hara, Mar 31, 2024

package com.eagle.programmar.AWK.Expressions;

import java.util.ArrayList;

import com.eagle.generate.EagleGenerator;
import com.eagle.generate.TypeEnum;
import com.eagle.interpret.EagleInterpreter;
import com.eagle.interpret.EagleRunnable;
import com.eagle.interpret.EagleRunnableWithResult.Eagle_Statement_Result;
import com.eagle.math.EagleValue;
import com.eagle.programmar.AWK.AWK_Action.AWK_StatementOrComment;
import com.eagle.programmar.AWK.AWK_ArgumentList;
import com.eagle.programmar.AWK.AWK_ArgumentList.AWK_MoreArguments;
import com.eagle.programmar.AWK.AWK_Expression;
import com.eagle.programmar.AWK.AWK_Function;
import com.eagle.programmar.AWK.AWK_Variable;
import com.eagle.programmar.AWK.Symbols.AWK_Identifier_Reference;
import com.eagle.programmar.AWK.Symbols.AWK_Parameter_Definition;
import com.eagle.programmar.AWK.Values.AWK_Uninitialized;
import com.eagle.tokens.AbstractFunction;
import com.eagle.tokens.PrimaryOperator;
import com.eagle.tokens.interfaces.AbstractExpression;
import com.eagle.tokens.interfaces.AbstractStatement;
import com.eagle.tokens.interfaces.AbstractType;
import com.eagle.tokens.interfaces.AbstractVariable;
import com.eagle.tokens.punctuation.PunctuationLeftParen;
import com.eagle.tokens.punctuation.PunctuationRightParen;
import com.eagle.transform.EagleTransformableExpression;
import com.eagle.transform.EagleTransformer;

public class AWK_CallFunction extends PrimaryOperator
		implements EagleRunnable, EagleTransformableExpression
{
	public @S(10) AWK_Identifier_Reference functionName;
	public @S(20) PunctuationLeftParen leftParen;
	public @S(30) @OPT AWK_ArgumentList argList;
	public @S(40) PunctuationRightParen rightParen;

	@Override
	public void interpret(EagleInterpreter interpreter)
	{
		// Have to search for the FUNCTION definition
		AbstractFunction fn = interpreter.findFunction(functionName.getValue());
		String name = functionName.getValue();
		if (fn == null)
		{
			throw new RuntimeException("Unable to find a function named " + name);
		}
		AWK_Function func = (AWK_Function) fn;

		// Doesn't do much, just set metrics
		func.prepareMetrics(interpreter);

		// Evaluate the arguments here, in the caller's scope, before any parameter is set
		ArrayList<AWK_Expression> argExprs = new ArrayList<AWK_Expression>();
		if (argList != null && argList.isPresent())
		{
			argExprs.add(argList.expr);
			if (argList.more != null)
			{
				for (AWK_MoreArguments more : argList.more._elements)
				{
					argExprs.add(more.expr);
				}
			}
		}
		int paramCount = 0;
		if (func.parameters.params != null && func.parameters.params.isPresent())
		{
			paramCount = func.parameters.params.getPrimaryCount();
		}
		int argCount = argExprs.size();
		if (argCount > paramCount)
		{
			throw new RuntimeException(
					"Function " + name + " expects #args = " + paramCount + ", but was given " + argCount);
		}
		ArrayList<TypeEnum> argTypes = new ArrayList<TypeEnum>();
		ArrayList<EagleValue> argValues = new ArrayList<EagleValue>();
		for (AWK_Expression arg : argExprs)
		{
			EagleValue val = argumentValue(interpreter, arg);
			argValues.add(val);
			argTypes.add(val.getType());
		}

		// Parameters past the arguments are the function's local variables, and start out untyped.
		// A function without parameters has no scope of its own.
		if (paramCount > 0)
		{
			interpreter.callingFunction(name, func);
			for (int i = 0; i < paramCount; i++)
			{
				AWK_Parameter_Definition param = func.parameters.params.getPrimaryElement(i);
				EagleValue val = (i < argCount) ? argValues.get(i) : new AWK_Uninitialized();
				interpreter.setSymbol(param, param.getValue(), val);
			}
		}

		// Prepare to evaluate the function
		long startTime = System.nanoTime();

		// And transfer control to the function
		Eagle_Statement_Result result = Eagle_Statement_Result.NORMAL;
		try
		{
			for (AWK_StatementOrComment stmt : func.body.elements._elements)
			{
				result = interpreter.tryToInterpret(stmt);
				if (result != Eagle_Statement_Result.NORMAL) break;
			}
		}
		finally
		{
			// Now remove all those parameters, even when exit stops the program
			if (paramCount > 0)
			{
				interpreter.completedFunction(name, func);
			}
		}

		// A return statement put the result on the runtime stack; falling off the end returns nothing
		if (result != Eagle_Statement_Result.RETURN)
		{
			interpreter.pushEagleValue(new AWK_Uninitialized());
		}

		long elapsedTime = System.nanoTime() - startTime;
		func._callMetrics.addCallFrom(this, elapsedTime);
		func._argumentsMetrics.calledWith(argTypes);
	}

	// Scalars are passed by value. An array is passed by reference, and so is a variable that
	// is still untyped: if the function makes it an array, the caller's variable is that array.
	private static EagleValue argumentValue(EagleInterpreter interpreter, AWK_Expression arg)
	{
		if (arg.getWhich() instanceof AWK_VariableExpression)
		{
			AWK_Variable var = ((AWK_VariableExpression) arg.getWhich()).variable;
			String varName = var.id.getValue();
			if (!var.hasSubscript() && !varName.equalsIgnoreCase("true") && !varName.equalsIgnoreCase("false"))
			{
				EagleValue val = interpreter.findSymbol(varName);
				if (val == null)
				{
					val = new AWK_Uninitialized();
					interpreter.setSymbol(var, varName, val);
				}
				return val; // The same object, so an array or an untyped variable is shared
			}
		}
		EagleValue val = interpreter.getEagleValue(arg);
		if (val instanceof AWK_Uninitialized) return new AWK_Uninitialized();
		return val;
	}

	@Override
	public AbstractExpression transformExpression(EagleTransformer transformer,
			EagleGenerator<AbstractStatement, AbstractExpression, AbstractVariable, AbstractType> generator)
	{
		String name = functionName.getValue();
		ArrayList<AbstractExpression> args = new ArrayList<AbstractExpression>();
		ArrayList<TypeEnum> types = transformer.findArgumentsMetricForFunction(name);
		if (argList != null && argList.isPresent())
		{
			args.add(transformer.transformExpression(generator, argList.expr));
			for (AWK_MoreArguments more : argList.more._elements)
			{
				args.add(transformer.transformExpression(generator, more.expr));
			}
		}

		AbstractVariable var = generator.newVariable(name);
		return generator.newMethodInvocation(var, args, types, this);
	}
}
