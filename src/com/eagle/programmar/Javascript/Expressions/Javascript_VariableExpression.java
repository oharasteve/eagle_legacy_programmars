// Copyright Eagle Legacy Modernization, 2010-date
// Original author: Steven A. O'Hara, Apr 1, 2024

package com.eagle.programmar.Javascript.Expressions;

import com.eagle.generate.EagleGenerator;
import com.eagle.generate.SubscriptEnum;
import com.eagle.interpret.EagleInterpreter;
import com.eagle.interpret.EagleRunnable;
import com.eagle.programmar.Javascript.Javascript_Subscript;
import com.eagle.programmar.Javascript.Javascript_Transform;
import com.eagle.programmar.Javascript.Javascript_Variable;
import com.eagle.programmar.Javascript.Javascript_Variable.Javascript_VariableQualifier;
import com.eagle.programmar.Javascript.Symbols.Javascript_Identifier_Reference;
import com.eagle.tokens.AbstractToken;
import com.eagle.tokens.PrimaryOperator;
import com.eagle.tokens.interfaces.AbstractExpression;
import com.eagle.tokens.interfaces.AbstractStatement;
import com.eagle.tokens.interfaces.AbstractType;
import com.eagle.tokens.interfaces.AbstractVariable;
import com.eagle.transform.EagleTransformableExpression;
import com.eagle.transform.EagleTransformer;
import com.eagle.programmar.Javascript.TypeScript.TypeScript_Generator;
import java.util.ArrayList;
import com.eagle.metrics.Operator2Metrics.Oper2Types;
import com.eagle.generate.TypeEnum;
import com.eagle.generate.AdditiveEnum;
import com.eagle.tokens.TokenList;
import com.eagle.programmar.Javascript.Javascript_Expression;
import com.eagle.programmar.Javascript.Terminals.Javascript_Number;
import com.eagle.tokens.punctuation.PunctuationLeftBracket;
import com.eagle.tokens.punctuation.PunctuationRightBracket;

public class Javascript_VariableExpression extends PrimaryOperator
		implements EagleRunnable, EagleTransformableExpression
{
	public @S(10) Javascript_Variable variable;

	@Override
	public void interpret(EagleInterpreter interpreter)
	{
		interpreter.tryToInterpret(variable);
	}

	@Override
	public AbstractExpression transformExpression(EagleTransformer transformer,
			EagleGenerator<AbstractStatement, AbstractExpression, AbstractVariable, AbstractType> generator)
	{
		// A name, a name[i], or a .length; anything else stops by name rather than being dropped.
		return Javascript_Transform.variable(transformer, generator, variable,
				Javascript_Transform.qualifierCount(variable), this);
	}

	// Added on the shane branch, Dec 2026: names and subscripts, for the TypeScript_Generator
	public static Javascript_VariableExpression generateVariable(Javascript_Variable var, AbstractToken source)
	{
		Javascript_VariableExpression varExp = new Javascript_VariableExpression();
		varExp.variable = var;
		varExp.setTransformationSource(source);
		return varExp;
	}

	public static Javascript_Expression generateVariableExpression(String name, SubscriptEnum offset,
			Javascript_Expression subscrExpr, AbstractToken source)
	{
		return generateVariableExpression(Javascript_Variable.newVariable(name), offset, subscrExpr, source);
	}

	public static Javascript_Expression generateVariableExpression(Javascript_Variable var, SubscriptEnum offset,
			Javascript_Expression subscrExpr, AbstractToken source)
	{
		if (subscrExpr != null)
		{
			if (offset == SubscriptEnum.IT_IS_A_HASHMAP)
			{
				Javascript_Variable getVar = Javascript_Variable.newWrittenVariable(Javascript_Variable.dottedName(var) + ".get");
				ArrayList<Javascript_Expression> args = new ArrayList<Javascript_Expression>();
				args.add(subscrExpr);
				return Javascript_FunctionCall.generateInvocation(getVar, args, null, source);
			}

			Javascript_Subscript subscript = new Javascript_Subscript();
			subscript.leftBracket = new PunctuationLeftBracket();
			subscript.rightBracket = new PunctuationRightBracket();
			if (offset == SubscriptEnum.FIRST_IS_ONE)
			{
				Javascript_Expression one = Javascript_Number.generateNumberExpression("1", source);
				Oper2Types types = new Oper2Types(TypeEnum.INTEGER, TypeEnum.INTEGER);
				subscript.expr = Javascript_AdditiveExpression.generateAdditive(types, subscrExpr,
						AdditiveEnum.MINUS, one, source);
			}
			else
			{
				subscript.expr = subscrExpr;
			}

			Javascript_VariableQualifier qualifier = new Javascript_VariableQualifier();
			qualifier.setWhich(subscript);
			Javascript_Variable subscripted = Javascript_Variable.newWrittenVariable(Javascript_Variable.dottedName(var));
			subscripted.qualifiers.addToken(qualifier);
			return TypeScript_Generator.wrapExpression(generateVariable(subscripted, source));
		}

		return TypeScript_Generator.wrapExpression(generateVariable(var, source));
	}
}
