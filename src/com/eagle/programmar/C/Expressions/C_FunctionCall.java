// Copyright Eagle Legacy Modernization, 2010-date
// Original author: Steven A. O'Hara, Mar 31, 2024

package com.eagle.programmar.C.Expressions;

import java.util.ArrayList;

import com.eagle.generate.EagleGenerator;
import com.eagle.generate.TypeEnum;
import com.eagle.interpret.EagleInterpreter;
import com.eagle.interpret.EagleRunnable;
import com.eagle.math.EagleValue;
import com.eagle.programmar.C.C_ArgumentList;
import com.eagle.programmar.C.C_ArgumentList.C_MoreArgument;
import com.eagle.programmar.C.C_Expression;
import com.eagle.programmar.C.C_Function;
import com.eagle.programmar.C.C_Generic;
import com.eagle.programmar.C.C_Variable;
import com.eagle.programmar.C.Runtime.C_FunctionValue;
import com.eagle.programmar.C.Runtime.C_Library;
import com.eagle.programmar.C.Runtime.C_Runtime;
import com.eagle.programmar.C.Symbols.C_Function_Definition;
import com.eagle.programmar.C.Symbols.C_Identifier_Reference;
import com.eagle.programmar.CPlus.CPlus_Namespace.CPlus_NamespaceList;
import com.eagle.tokens.AbstractFunction;
import com.eagle.tokens.AbstractToken;
import com.eagle.tokens.DefinitionInterface;
import com.eagle.tokens.PrimaryOperator;
import com.eagle.tokens.interfaces.AbstractExpression;
import com.eagle.tokens.interfaces.AbstractStatement;
import com.eagle.tokens.interfaces.AbstractType;
import com.eagle.tokens.interfaces.AbstractVariable;
import com.eagle.tokens.punctuation.PunctuationLeftParen;
import com.eagle.tokens.punctuation.PunctuationRightParen;
import com.eagle.transform.EagleTransformableExpression;
import com.eagle.transform.EagleTransformer;

public class C_FunctionCall extends PrimaryOperator
		implements EagleRunnable, EagleTransformableExpression
{
	public @S(10) @OPT CPlus_NamespaceList namespace;
	public @S(20) C_Variable functionName;
	public @S(30) @OPT C_Generic generic;
	public @S(40) PunctuationLeftParen leftParen;
	public @S(50) @OPT C_ArgumentList argList;
	public @S(60) PunctuationRightParen rightParen;

	@Override
	public void interpret(EagleInterpreter interpreter)
	{
		C_Runtime runtime = C_Runtime.of(interpreter);
		AbstractToken token = functionName.firstId.getWhich();
		boolean simple = (functionName.moreIds == null || functionName.moreIds.size() == 0)
				&& (functionName.subscript == null || functionName.subscript.size() == 0);
		if (!(token instanceof C_Identifier_Reference) || !simple)
		{
			// (s.fp)(x) or p->fp(x): call through the pointer the variable holds
			EagleValue callee = runtime.readVariable(functionName, true);
			pushResult(interpreter, callValue(interpreter, callee, argList, this));
			return;
		}

		C_Identifier_Reference id = (C_Identifier_Reference) token;
		String fnName = id.getValue();

		// A macro is replaced before anything else sees the name
		if (runtime.isFunctionMacro(fnName))
		{
			interpreter.pushEagleValue(runtime.expandFunctionMacro(fnName, argList));
			return;
		}

		// A variable holding a function pointer, then a function, then the C library
		DefinitionInterface def = id.searchForDefinition();
		AbstractFunction fn = interpreter.findFunction(fnName);
		EagleValue value = interpreter.findSymbol(fnName);
		if (value instanceof C_FunctionValue && (fn == null || !(def instanceof C_Function_Definition)))
		{
			pushResult(interpreter, callValue(interpreter, value, argList, this));
			return;
		}
		if (fn instanceof C_Function)
		{
			ArrayList<EagleValue> args = evaluateArguments(interpreter, argList);
			pushResult(interpreter, runtime.callFunction(fnName, (C_Function) fn, args, this));
			return;
		}
		if (C_Library.isLibraryFunction(fnName))
		{
			ArrayList<EagleValue> args = evaluateArguments(interpreter, argList);
			pushResult(interpreter, C_Library.call(fnName, args));
			return;
		}
		throw new RuntimeException("Unable to find a function named " + fnName);
	}

	// The arguments are values in the caller's scope, left to right; arrays become pointers
	public static ArrayList<EagleValue> evaluateArguments(EagleInterpreter interpreter, C_ArgumentList argList)
	{
		ArrayList<EagleValue> args = new ArrayList<EagleValue>();
		for (AbstractToken arg : C_Runtime.argumentTokens(argList))
		{
			args.add(interpreter.getEagleValue(arg));
		}
		return args;
	}

	// Calls the function a function pointer points to
	public static EagleValue callValue(EagleInterpreter interpreter, EagleValue callee, C_ArgumentList argList,
			AbstractToken caller)
	{
		if (!(callee instanceof C_FunctionValue))
		{
			throw new RuntimeException("Calling " + callee + ", which is not a function: undefined in C");
		}
		C_FunctionValue fv = (C_FunctionValue) callee;
		ArrayList<EagleValue> args = evaluateArguments(interpreter, argList);
		return C_Runtime.of(interpreter).callFunction(fv.getName(), fv.getFunction(), args, caller);
	}

	// A void function leaves nothing; an expression statement drops what a call leaves
	public static void pushResult(EagleInterpreter interpreter, EagleValue result)
	{
		if (result != null) interpreter.pushEagleValue(result);
	}

	@Override
	public AbstractExpression transformExpression(EagleTransformer transformer,
			EagleGenerator<AbstractStatement, AbstractExpression, AbstractVariable, AbstractType> generator)
	{
		AbstractToken which0 = functionName.firstId.getWhich();
		if (!(which0 instanceof C_Identifier_Reference))
		{
			throw new RuntimeException("Unable to handle " + which0);
		}
		C_Identifier_Reference id = (C_Identifier_Reference) which0;
		String name = id.getValue();
		ArrayList<AbstractExpression> args = new ArrayList<AbstractExpression>();
		ArrayList<TypeEnum> types = transformer.findArgumentsMetricForFunction(name);

		if (argList != null && argList.isPresent())
		{
			AbstractToken which1 = argList.arg.getWhich();
			if (which1 instanceof C_Expression)
			{
				C_Expression arg1 = (C_Expression) which1;
				AbstractExpression newArg1 = transformer.transformExpression(generator, arg1);
				args.add(newArg1);

				if (argList.moreArgs != null)
				{
					for (C_MoreArgument more : argList.moreArgs._elements)
					{
						AbstractToken which2 = more.arg.getWhich();
						if (which2 instanceof C_Expression)
						{
							C_Expression arg2 = (C_Expression) which2;
							AbstractExpression newArg2 = transformer.transformExpression(generator, arg2);
							args.add(newArg2);
						}
					}
				}
			}
		}

		AbstractVariable var = generator.newVariable(name);
		return generator.newMethodInvocation(var, args, types, id);
	}
}
