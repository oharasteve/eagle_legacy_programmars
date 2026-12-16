// Copyright Eagle Legacy Modernization, 2010-date
// Original author: Steven A. O'Hara, Mar 31, 2024

package com.eagle.programmar.Java.Expressions;

import com.eagle.generate.EagleGenerator;
import com.eagle.generate.SubscriptEnum;
import com.eagle.interpret.EagleInterpreter;
import com.eagle.interpret.EagleRunnable;
import com.eagle.programmar.Java.Java_Class;
import com.eagle.programmar.Java.Java_Expression;
import com.eagle.programmar.Java.Java_Method;
import com.eagle.programmar.Java.Java_Type;
import com.eagle.programmar.Java.Java_Type.Java_IdList;
import com.eagle.programmar.Java.Symbols.Java_Identifier_Reference;
import com.eagle.programmar.Java.Terminals.Java_Punctuation;
import com.eagle.programmar.Java.Values.Java_MethodValue;
import com.eagle.tokens.AbstractFunction;
import com.eagle.tokens.AbstractToken;
import com.eagle.tokens.PrimaryOperator;
import com.eagle.tokens.interfaces.AbstractExpression;
import com.eagle.tokens.interfaces.AbstractStatement;
import com.eagle.tokens.interfaces.AbstractType;
import com.eagle.tokens.interfaces.AbstractVariable;
import com.eagle.transform.EagleTransformableExpression;
import com.eagle.transform.EagleTransformer;

public class Java_ColonColonType extends PrimaryOperator
		implements EagleRunnable, EagleTransformableExpression
{
	public @S(10) Java_Type left;
	public @S(20) @NOSPACE Java_Punctuation colonColon = new Java_Punctuation("::");
	public @S(30) @NOSPACE Java_Expression right;

	// Shane branch, Dec 2026: Class::method, a reference to one of the program's own static methods
	@Override
	public void interpret(EagleInterpreter interpreter)
	{
		interpreter.pushEagleValue(new Java_MethodValue(findMethod(interpreter)));
	}

	@Override
	public AbstractExpression transformExpression(EagleTransformer transformer,
			EagleGenerator<AbstractStatement, AbstractExpression, AbstractVariable, AbstractType> generator)
	{
		// The method's own name, used as a value
		return generator.newVariableExpression(methodName(), SubscriptEnum.FIRST_IS_ZERO, null, this);
	}

	public Java_Method findMethod(EagleInterpreter interpreter)
	{
		String name = methodName();
		AbstractFunction fn = interpreter.findFunction(name);
		if (!(fn instanceof Java_Method))
		{
			throw new RuntimeException("Unable to find a method named " + name + " for " + this);
		}

		// The method must belong to the class named on the left
		if (!(left.typeName.getWhich() instanceof Java_IdList))
		{
			throw new RuntimeException("Unable to handle method reference " + this);
		}
		String className = ((Java_IdList) left.typeName.getWhich()).typeName.getValue();
		for (AbstractToken parent = ((Java_Method) fn).getParent(); parent != null; parent = parent.getParent())
		{
			if (parent instanceof Java_Class)
			{
				if (!((Java_Class) parent).className.getValue().equals(className))
				{
					throw new RuntimeException("Method " + name + " is not in class " + className);
				}
				break;
			}
		}
		return (Java_Method) fn;
	}

	public String methodName()
	{
		if (right.getWhich() instanceof Java_VariableExpression)
		{
			Java_VariableExpression varExpr = (Java_VariableExpression) right.getWhich();
			if (varExpr.variable.firstId.getWhich() instanceof Java_Identifier_Reference
					&& (varExpr.variable.subscript == null || varExpr.variable.subscript.size() == 0))
			{
				return ((Java_Identifier_Reference) varExpr.variable.firstId.getWhich()).getValue();
			}
		}
		throw new RuntimeException("Unable to handle method reference " + this);
	}
}
