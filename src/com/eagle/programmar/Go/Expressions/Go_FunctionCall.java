// Copyright Eagle Legacy Modernization LLC, 2010-date
// Original author: Steven A. O'Hara, Jul 8, 2022

package com.eagle.programmar.Go.Expressions;

import java.util.ArrayList;

import com.eagle.generate.EagleGenerator;
import com.eagle.generate.SubscriptEnum;
import com.eagle.generate.TypeEnum;
import com.eagle.interpret.EagleInterpreter;
import com.eagle.interpret.EagleRunnable;
import com.eagle.math.EagleValue;
import com.eagle.programmar.Go.Go_Expression;
import com.eagle.programmar.Go.Go_Variable;
import com.eagle.programmar.Go.Functions.Go_Library;
import com.eagle.programmar.Go.Statements.Go_Function;
import com.eagle.programmar.Go.Statements.Go_Function.Go_FunctionParameter;
import com.eagle.programmar.Go.Values.Go_FunctionValue;
import com.eagle.scope.EagleScope.EagleScopeInterface;
import com.eagle.tokens.AbstractFunction;
import com.eagle.tokens.AbstractToken;
import com.eagle.tokens.PrimaryOperator;
import com.eagle.tokens.SeparatedList;
import com.eagle.tokens.interfaces.AbstractExpression;
import com.eagle.tokens.interfaces.AbstractStatement;
import com.eagle.tokens.interfaces.AbstractType;
import com.eagle.tokens.interfaces.AbstractVariable;
import com.eagle.tokens.punctuation.PunctuationComma;
import com.eagle.tokens.punctuation.PunctuationLeftParen;
import com.eagle.tokens.punctuation.PunctuationRightParen;
import com.eagle.transform.EagleTransformableExpression;
import com.eagle.transform.EagleTransformer;

public class Go_FunctionCall extends PrimaryOperator
		implements EagleRunnable, AbstractStatement, EagleTransformableExpression
{
	public @S(10) Go_Variable funcName;
	public @S(20) PunctuationLeftParen leftParen;
	public @S(30) @OPT SeparatedList<Go_Expression, PunctuationComma> arguments;
	public @S(40) PunctuationRightParen rightParen;

	@Override
	public void interpret(EagleInterpreter interpreter)
	{
		// Changed on the shane branch, Dec 2026: the arguments are evaluated before the call starts and
		// each parameter is a new variable of the callee, so f(x) never changes a caller's variable of
		// the same name; library functions (strings.HasPrefix); calls through function values (g.fn(1))
		String fnName = funcName.vars.first().getValue();
		boolean simpleName = funcName.vars.getPrimaryCount() == 1
				&& (funcName.subscript == null || !funcName.subscript.isPresent());

		ArrayList<EagleValue> args = new ArrayList<EagleValue>();
		if (arguments != null && arguments.isPresent())
		{
			for (int i = 0; i < arguments.getPrimaryCount(); i++)
			{
				args.add(interpreter.getEagleValue(arguments.getPrimaryElement(i)));
			}
		}

		if (funcName.vars.getPrimaryCount() == 2 && Go_Library.isPackage(fnName)
				&& interpreter.findSymbol(fnName) == null)
		{
			String name = funcName.vars.getPrimaryElement(1).getValue();
			interpreter.pushEagleValue(Go_Library.call(fnName, name, args));
			return;
		}

		Go_Function func = null;
		if (simpleName && interpreter.findSymbol(fnName) == null)
		{
			AbstractFunction fn = interpreter.findFunction(fnName);
			if (fn == null)
			{
				throw new RuntimeException("Unable to find a function named " + fnName);
			}
			func = (Go_Function) fn;
		}
		else
		{
			EagleValue value = interpreter.getEagleValue(funcName);
			if (!(value instanceof Go_FunctionValue))
			{
				throw new RuntimeException("Unable to call " + funcName + ", it is not a function: " + value);
			}
			func = ((Go_FunctionValue) value).getFunction();
		}

		call(interpreter, func, args, this);
	}

	public static void call(EagleInterpreter interpreter, Go_Function func, ArrayList<EagleValue> args,
			AbstractToken caller)
	{
		String fnName = func.id.getValue();

		// Make sure the function args match up
		int argCount = args.size();

		int paramCount = 0;
		if (func.funcParamDefs != null && func.funcParamDefs.isPresent())
		{
			paramCount = func.funcParamDefs.getPrimaryCount();
		}

		if (argCount != paramCount)
		{
			throw new RuntimeException(
					"Function " + fnName + " expects #args = " + paramCount + ", but was given " + argCount);
		}

		func.prepareMetrics(interpreter);
		EagleScopeInterface activation = func.newActivation();
		interpreter.callingFunction(fnName, activation);

		// Now assign all the parameters
		ArrayList<TypeEnum> argTypes = new ArrayList<TypeEnum>();
		for (int i = 0; i < argCount; i++)
		{
			Go_FunctionParameter param = func.funcParamDefs.getPrimaryElement(i);
			EagleValue val = args.get(i);
			interpreter.defineSymbol(param, param.var.getValue(), val);
			argTypes.add(val.getType());
		}

		// Prepare to evaluate the function
		long startTime = System.nanoTime();

		// And transfer control to the function
		interpreter.tryToInterpret(func.stmt);

		long elapsedTime = System.nanoTime() - startTime;
		func._callMetrics.addCallFrom(caller, elapsedTime);
		func._argumentsMetrics.calledWith(argTypes);

		// Now remove all those parameters
		interpreter.completedFunction(fnName, activation);
	}

	@Override
	public AbstractExpression transformExpression(EagleTransformer transformer,
			EagleGenerator<AbstractStatement, AbstractExpression, AbstractVariable, AbstractType> generator)
	{
		String name = funcName.vars.first().getValue();
		if (generator.isKnownMethod(name))
		{
			ArrayList<AbstractExpression> args = new ArrayList<AbstractExpression>();
			ArrayList<TypeEnum> types = transformer.findArgumentsMetricForFunction(name);
			int argCount = arguments.getPrimaryCount();
			for (int i = 0; i < argCount; i++)
			{
				Go_Expression arg = arguments.getPrimaryElement(i);
				AbstractExpression newArg = transformer.transformExpression(generator, arg);
				args.add(newArg);
			}

			AbstractVariable var = generator.newVariable(name);
			return generator.newMethodInvocation(var, args, types, funcName);
		}

		// Dang. Go uses () for both arrays and function calls
		// It is not a function, so must be an array
		AbstractExpression index = transformer.transformExpression(generator,
				arguments.first());
		return generator.newVariableExpression(name, SubscriptEnum.FIRST_IS_ZERO, index, this);
	}
}
