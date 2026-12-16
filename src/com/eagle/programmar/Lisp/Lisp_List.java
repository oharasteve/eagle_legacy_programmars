// Copyright Eagle Legacy Modernization LLC, 2010-date
// Original author: Steven A. O'Hara, May 31, 2024

package com.eagle.programmar.Lisp;

import java.util.ArrayList;

import com.eagle.generate.EagleGenerator;
import com.eagle.generate.TypeEnum;
import com.eagle.interpret.EagleInterpreter;
import com.eagle.interpret.EagleRunnable;
import com.eagle.interpret.EagleRunnableWithResult.Eagle_Statement_Result;
import com.eagle.math.EagleValue;
import com.eagle.programmar.Lisp.Functions.Lisp_CondFunction.Lisp_CondPair;
import com.eagle.programmar.Lisp.Functions.Lisp_DefunFunction;
import com.eagle.programmar.Lisp.Functions.Lisp_DefunFunction.Lisp_ParamDef;
import com.eagle.programmar.Lisp.Functions.Lisp_DoFunction;
import com.eagle.programmar.Lisp.Functions.Lisp_LetFunction;
import com.eagle.tokens.AbstractFunction;
import com.eagle.tokens.AbstractToken;
import com.eagle.tokens.PrimaryOperator;
import com.eagle.tokens.TokenList;
import com.eagle.tokens.interfaces.AbstractExpression;
import com.eagle.tokens.interfaces.AbstractStatement;
import com.eagle.tokens.interfaces.AbstractType;
import com.eagle.tokens.interfaces.AbstractVariable;
import com.eagle.tokens.punctuation.PunctuationLeftParen;
import com.eagle.tokens.punctuation.PunctuationRightParen;
import com.eagle.transform.EagleTransformableExpression;
import com.eagle.transform.EagleTransformableStatement;
import com.eagle.transform.EagleTransformer;

public class Lisp_List extends PrimaryOperator
		implements EagleRunnable, EagleTransformableExpression, EagleTransformableStatement
{
	public @S(10) PunctuationLeftParen leftParen;
	public @S(20) @OPT TokenList<Lisp_Expression> exprs;
	public @S(30) PunctuationRightParen rightParen;

	@Override
	public void interpret(EagleInterpreter interpreter)
	{
		Lisp_Expression first = exprs.first();
		String name = first.showText();

		// See if it is one of the user defun's
		AbstractFunction fn = interpreter.findFunction(name);
		if (fn == null)
		{
			throw new RuntimeException("Please implement " + name);
		}
		Lisp_DefunFunction func = (Lisp_DefunFunction) fn;

		int argCount = exprs.size() - 1; // Minus 1 for the function name
		int paramCount = func.parameters.size();

		if (argCount != paramCount)
		{
			throw new RuntimeException(
					"Function " + name + " expects #args = " + paramCount + ", but was given " + argCount);
		}

		// Now assign all the parameters
		ArrayList<TypeEnum> argTypes = new ArrayList<TypeEnum>();
		if (argCount > 0)
		{
			for (int i = 0; i < argCount; i++)
			{
				Lisp_Expression expr = exprs._elements.get(i + 1);
				Lisp_ParamDef param = func.parameters._elements.get(i);
				EagleValue val = interpreter.getEagleValue(expr);
				interpreter.setSymbol(param, param.parameter.getValue(), val);
				argTypes.add(val.getType());
			}
		}

		// Prepare to evaluate the method
		long startTime = System.nanoTime();

		// And transfer control to the method
		interpreter.callingFunction(name, func);
		Eagle_Statement_Result result = Eagle_Statement_Result.NORMAL;
		for (Lisp_Expression stmt : func.body._elements)
		{
			result = interpreter.tryToInterpret(stmt);
			if (result != Eagle_Statement_Result.NORMAL) break;
		}

		// The result was already put on the runtime stack
		if (isValueWanted())
		{
			EagleValue returned = interpreter.popEagleValue();
			func._returnMetrics.returned(returned.getType());
			interpreter.pushEagleValue(returned);
		}

		long elapsedTime = System.nanoTime() - startTime;
		func._callMetrics.addCallFrom(this, elapsedTime);
		func._argumentsMetrics.calledWith(argTypes);

		// Now remove all those parameters
		interpreter.completedFunction(name, func);
	}

	// A call whose value is used, rather than one in a list of forms run for their effect
	private boolean isValueWanted()
	{
		AbstractToken expr = this.getParent();
		if (expr == null) return false;
		AbstractToken parent = expr.getParent();
		if (parent instanceof Lisp_SExprOrComment) return false;
		if (parent instanceof TokenList)
		{
			AbstractToken owner = parent.getParent();
			if (owner instanceof Lisp_DefunFunction || owner instanceof Lisp_CondPair
					|| owner instanceof Lisp_LetFunction || owner instanceof Lisp_DoFunction)
			{
				return false;
			}
		}
		return true;
	}

	@Override
	public AbstractExpression transformExpression(EagleTransformer transformer,
			EagleGenerator<AbstractStatement, AbstractExpression, AbstractVariable, AbstractType> generator)
	{
		String name = exprs.first().showText();
		ArrayList<TypeEnum> types = transformer.findArgumentsMetricForFunction(name);
		ArrayList<AbstractExpression> args = new ArrayList<AbstractExpression>();
		for (int i = 1; i < exprs.size(); i++)
		{
			args.add(transformer.transformExpression(generator, exprs._elements.get(i)));
		}

		AbstractVariable var = generator.newVariable(name);
		return generator.newMethodInvocation(var, args, types, this);
	}

	@Override
	public AbstractStatement transformStatement(EagleTransformer transformer,
			EagleGenerator<AbstractStatement, AbstractExpression, AbstractVariable, AbstractType> generator)
	{
		AbstractExpression call = transformExpression(transformer, generator);
		return generator.newExpressionStatement(call, this);
	}
}
