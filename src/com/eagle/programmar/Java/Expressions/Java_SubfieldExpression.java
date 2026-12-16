// Copyright Eagle Legacy Modernization, 2010-date
// Original author: Steven A. O'Hara, Mar 31, 2024

package com.eagle.programmar.Java.Expressions;

import com.eagle.interpret.EagleInterpreter;
import com.eagle.interpret.EagleRunnable;
import com.eagle.math.EagleValue;
import com.eagle.programmar.Java.Java_Expression;
import com.eagle.programmar.Java.Java_Generator;
import com.eagle.programmar.Java.Java_Type.Java_GenericType;
import com.eagle.programmar.Java.Values.Java_MethodValue;
import com.eagle.tokens.AbstractToken;
import com.eagle.tokens.PrecedenceOperator;
import com.eagle.tokens.punctuation.PunctuationPeriod;

public class Java_SubfieldExpression extends PrecedenceOperator implements EagleRunnable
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
