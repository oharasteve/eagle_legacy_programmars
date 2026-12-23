// Copyright Eagle Legacy Modernization, 2010-date
// Original author: Steven A. O'Hara, Mar 31, 2024

package com.eagle.programmar.Java.Expressions;

import java.util.ArrayList;

import com.eagle.generate.EagleGenerator;
import com.eagle.interpret.EagleInterpreter;
import com.eagle.interpret.EagleRunnable;
import com.eagle.math.EagleValue;
import com.eagle.programmar.Generate.ModernGenerator;
import com.eagle.programmar.Java.Java_ArgumentList.Java_MoreArguments;
import com.eagle.programmar.Java.Java_Expression;
import com.eagle.programmar.Java.Java_Generator;
import com.eagle.programmar.Java.Java_Type.Java_GenericType;
import com.eagle.programmar.Java.Symbols.Java_Identifier_Reference;
import com.eagle.programmar.Java.Values.Java_MethodValue;
import com.eagle.tokens.AbstractToken;
import com.eagle.tokens.PrecedenceOperator;
import com.eagle.tokens.interfaces.AbstractExpression;
import com.eagle.tokens.interfaces.AbstractStatement;
import com.eagle.tokens.interfaces.AbstractType;
import com.eagle.tokens.interfaces.AbstractVariable;
import com.eagle.tokens.punctuation.PunctuationPeriod;
import com.eagle.transform.EagleTransformableExpression;
import com.eagle.transform.EagleTransformer;

public class Java_SubfieldExpression extends PrecedenceOperator
		implements EagleRunnable, EagleTransformableExpression
{
	public @S(10) Java_Expression left = new Java_Expression(this, AllowedPrecedence.ATLEAST);
	public @S(20) @NOSPACE PunctuationPeriod dot;
	public @S(30) @OPT @NOSPACE Java_GenericType genericType;
	public @S(40) @NOSPACE Java_Expression right = new Java_Expression(this, AllowedPrecedence.HIGHER);

	// Shane branch, Dec 2026: calling a method value through its functional interface, f.apply(x).
	// A functional interface has one abstract method, so whatever its name, the call reaches
	// the method the value refers to.
	@Override
	public void interpret(EagleInterpreter interpreter)
	{
		if (right.getWhich() instanceof Java_MethodInvocation)
		{
			EagleValue leftValue = interpreter.getEagleValue(left);
			if (leftValue instanceof Java_MethodValue)
			{
				Java_MethodValue method = (Java_MethodValue) leftValue;
				Java_MethodInvocation invoke = (Java_MethodInvocation) right.getWhich();
				Java_MethodInvocation.callMethod(interpreter, method.getMethodName(), method.getMethod(),
						invoke.argList, this);
				return;
			}
		}
		throw new RuntimeException("Unable to run " + this);
	}

	@Override
	public AbstractExpression transformExpression(EagleTransformer transformer,
			EagleGenerator<AbstractStatement, AbstractExpression, AbstractVariable, AbstractType> generator)
	{
		// As in interpret: only a call through a method value is understood so far
		if (right.getWhich() instanceof Java_MethodInvocation)
		{
			Java_MethodInvocation invoke = (Java_MethodInvocation) right.getWhich();
			String name = ((Java_Identifier_Reference) invoke.methodName.firstId.getWhich()).getValue();
			ArrayList<AbstractExpression> args = new ArrayList<AbstractExpression>();
			if (invoke.argList != null && invoke.argList.isPresent())
			{
				args.add(transformer.transformExpression(generator, invoke.argList.arg));
				if (invoke.argList.moreArgs != null && invoke.argList.moreArgs.isPresent())
				{
					for (Java_MoreArguments more : invoke.argList.moreArgs._elements)
					{
						args.add(transformer.transformExpression(generator, more.arg));
					}
				}
			}
			return ModernGenerator.of(generator, "a call through a method value").newFunctionValueCall(
					transformer.transformExpression(generator, left), name, args, this);
		}
		throw new RuntimeException("Unable to transform " + this);
	}

	public Java_Expression generateSubfield(Java_Expression leftExpr,
			Java_Expression rightExpr, AbstractToken source)
	{
		this.left = leftExpr;
		this.dot = new PunctuationPeriod();
		this.right = rightExpr;
		this.setTransformationSource(source);
		return Java_Generator.wrapExpression(this);
	}
}
