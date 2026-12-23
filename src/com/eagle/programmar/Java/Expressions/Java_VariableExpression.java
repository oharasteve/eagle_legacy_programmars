// Copyright Eagle Legacy Modernization, 2010-date
// Original author: Steven A. O'Hara, Mar 31, 2024

package com.eagle.programmar.Java.Expressions;

import java.util.ArrayList;

import com.eagle.generate.AdditiveEnum;
import com.eagle.generate.EagleGenerator;
import com.eagle.generate.SubscriptEnum;
import com.eagle.generate.TypeEnum;
import com.eagle.interpret.EagleInterpreter;
import com.eagle.interpret.EagleRunnable;
import com.eagle.metrics.Operator2Metrics.Oper2Types;
import com.eagle.programmar.Generate.ModernGenerator;
import com.eagle.programmar.Java.Java_Data;
import com.eagle.programmar.Java.Java_Expression;
import com.eagle.programmar.Java.Java_Generator;
import com.eagle.programmar.Java.Java_ParameterList.Java_MethodParameter;
import com.eagle.programmar.Java.Java_Subscript;
import com.eagle.programmar.Java.Java_Type;
import com.eagle.programmar.Java.Java_Variable;
import com.eagle.programmar.Java.Symbols.Java_Identifier_Reference;
import com.eagle.programmar.Java.Terminals.Java_Number;
import com.eagle.tokens.AbstractToken;
import com.eagle.tokens.DefinitionInterface;
import com.eagle.tokens.PrimaryOperator;
import com.eagle.tokens.TokenList;
import com.eagle.tokens.interfaces.AbstractExpression;
import com.eagle.tokens.interfaces.AbstractStatement;
import com.eagle.tokens.interfaces.AbstractType;
import com.eagle.tokens.interfaces.AbstractVariable;
import com.eagle.tokens.punctuation.PunctuationLeftBracket;
import com.eagle.tokens.punctuation.PunctuationRightBracket;
import com.eagle.transform.EagleTransformableExpression;
import com.eagle.transform.EagleTransformer;

public class Java_VariableExpression extends PrimaryOperator
		implements EagleRunnable, EagleTransformableExpression
{
	public @S(10) Java_Variable variable;

	@Override
	public void interpret(EagleInterpreter interpreter)
	{
		interpreter.tryToInterpret(variable);
	}

	@Override
	public AbstractExpression transformExpression(EagleTransformer transformer,
			EagleGenerator<AbstractStatement, AbstractExpression, AbstractVariable, AbstractType> generator)
	{
		AbstractExpression subscript = null;
		if (variable.subscript != null && variable.subscript.size() > 0)
		{
			if (variable.subscript.size() > 1)
			{
				throw new RuntimeException("Please make " + this + " with more than one subscript transformable");
			}
			Java_Subscript first = variable.subscript.first();
			subscript = transformer.transformExpression(generator, first.expr);
		}
		AbstractToken which = variable.firstId.getWhich();
		if (!(which instanceof Java_Identifier_Reference))
		{
			throw new RuntimeException("Cannot handle variable: " + which);
		}
		Java_Identifier_Reference id = (Java_Identifier_Reference) which;

		// Shane branch, Dec 2026: an element of an array of numbers, arrays or method values
		if (subscript != null)
		{
			Java_Type type = declaredType(id);
			if (type != null && type.arrayTypes != null
					&& (type.arrayTypes.size() > 1 || !type.isPrimitive("String")))
			{
				return ModernGenerator.of(generator, "an element of an array of " + type.typeName.getWhich())
						.newArrayElement(id.getValue(), subscript, this);
			}
		}
		return generator.newVariableExpression(id.getValue(),
				SubscriptEnum.FIRST_IS_ZERO, subscript, this);
	}

	// Added on the shane branch, Dec 2026: the type a variable was declared with, if it can be found
	public static Java_Type declaredType(Java_Identifier_Reference id)
	{
		DefinitionInterface def = id.searchForDefinition();
		if (!(def instanceof AbstractToken)) return null;
		for (AbstractToken parent = (AbstractToken) def; parent != null; parent = parent.getParent())
		{
			if (parent instanceof Java_Data) return ((Java_Data) parent).jtype;
			if (parent instanceof Java_MethodParameter) return ((Java_MethodParameter) parent).jtype;
		}
		return null;
	}

	public static Java_Expression generateVariableExpression(String name, SubscriptEnum offset,
			Java_Expression subscrExpr, AbstractToken source)
	{
		Java_VariableExpression varExp = new Java_VariableExpression();
		varExp.variable = Java_Variable.newVariable(name);
		varExp.setTransformationSource(source);

		if (subscrExpr != null)
		{
			if (offset == SubscriptEnum.IT_IS_A_HASHMAP)
			{
				Java_Variable var = Java_Variable.newVariable(name + ".get");
				ArrayList<Java_Expression> args = new ArrayList<Java_Expression>();
				ArrayList<TypeEnum> types = new ArrayList<TypeEnum>();
				args.add(subscrExpr);
				types.add(TypeEnum.INTEGER);
				return Java_MethodInvocation.generateInvocation(var, args, types, source);
			}

			Java_Subscript subscript = new Java_Subscript();
			subscript.leftBracket = new PunctuationLeftBracket();
			subscript.rightBracket = new PunctuationRightBracket();

			if (offset == SubscriptEnum.FIRST_IS_ONE)
			{
				Java_Expression one = Java_Number.generateNumberExpression("1", source);
				Oper2Types types = new Oper2Types(TypeEnum.INTEGER, TypeEnum.INTEGER);
				Java_Expression minusOne = Java_AdditiveExpression.generateAdditive(types, subscrExpr,
						AdditiveEnum.MINUS, one, source);
				subscript.expr = minusOne;
			}
			else
			{
				subscript.expr = subscrExpr;
			}
			subscript.expr.setPresent(true);

			varExp.variable.subscript = new TokenList<Java_Subscript>();
			varExp.variable.subscript.addToken(subscript);
		}

		return Java_Generator.wrapExpression(varExp);
	}
}
