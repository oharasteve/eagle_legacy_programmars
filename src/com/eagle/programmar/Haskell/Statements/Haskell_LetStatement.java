// Copyright Eagle Legacy Modernization LLC, 2010-date
// Original author: Steven A. O'Hara, May 18, 2026

package com.eagle.programmar.Haskell.Statements;

import java.util.ArrayList;

import com.eagle.generate.AssignmentEnum;
import com.eagle.generate.EagleGenerator;
import com.eagle.generate.SubscriptEnum;
import com.eagle.interpret.EagleInterpreter;
import com.eagle.interpret.EagleRunnable;
import com.eagle.math.EagleArray;
import com.eagle.math.EagleValue;
import com.eagle.programmar.Haskell.Expressions.Haskell_TupleExpression;
import com.eagle.programmar.Haskell.Haskell_Expression;
import com.eagle.programmar.Haskell.Haskell_Syntax.Haskell_Multiline_Syntax;
import com.eagle.programmar.Haskell.Haskell_Variable;
import com.eagle.programmar.Haskell.Terminals.Haskell_Keyword;
import com.eagle.tokens.AbstractToken;
import com.eagle.tokens.SeparatedList;
import com.eagle.tokens.TokenChooser;
import com.eagle.tokens.TokenSequence;
import com.eagle.tokens.interfaces.AbstractExpression;
import com.eagle.tokens.interfaces.AbstractStatement;
import com.eagle.tokens.interfaces.AbstractType;
import com.eagle.tokens.interfaces.AbstractVariable;
import com.eagle.tokens.punctuation.PunctuationComma;
import com.eagle.tokens.punctuation.PunctuationEquals;
import com.eagle.tokens.punctuation.PunctuationLeftParen;
import com.eagle.tokens.punctuation.PunctuationRightParen;
import com.eagle.transform.EagleTransformableStatementList;
import com.eagle.transform.EagleTransformer;

public class Haskell_LetStatement extends TokenSequence
		implements EagleRunnable, EagleTransformableStatementList
{
	public @S(10) Haskell_Keyword LET = new Haskell_Keyword("let");
	public @S(20) Haskell_LetVariable letVariables;
	public @S(30) PunctuationEquals equals;
	public @S(40) @SYNTAX(Haskell_Multiline_Syntax.class) Haskell_Expression expression;
	
	public static class Haskell_LetVariable extends TokenChooser
	{
		public @CHOICE Haskell_Variable XXvariable;
		public @CHOICE Haskell_LetMultiple XXmultipleVars;
	}
	
	public static class Haskell_LetMultiple extends TokenSequence
	{
		public @S(10) PunctuationLeftParen leftParen;
		public @S(20) SeparatedList<Haskell_Variable,PunctuationComma> variables;
		public @S(30) PunctuationRightParen rightParen;
	}

	@Override
	public void interpret(EagleInterpreter interpreter)
	{
		EagleValue value = interpreter.getEagleValue(expression);
		AbstractToken which = letVariables.getWhich();
		if (which instanceof Haskell_Variable)
		{
			Haskell_Variable variable = (Haskell_Variable) which;
			interpreter.setSymbol(variable.id, variable.id.getValue(), value);
		}
		else if (value.isArray())
		{
			EagleArray array = (EagleArray) value;
			ArrayList<EagleValue> values = array.getArrayValue();
			Haskell_LetMultiple mult = (Haskell_LetMultiple) which;
			int nVars = mult.variables.getPrimaryCount();
			if (nVars != values.size())
			{
				throw new RuntimeException("#Values=" + values.size() + " but #Variables=" + nVars);
			}
			for (int i = 0; i < nVars; i++)
			{
				Haskell_Variable var = mult.variables.getPrimaryElement(i);
				interpreter.setSymbol(var.id, var.id.getValue(), values.get(i));
			}
		}
		else
		{
			throw new RuntimeException("Unable to handle multiple variables");
		}
	}

	// Added on the shane branch, Dec 2026: let x = value becomes an assignment
	@Override
	public ArrayList<AbstractStatement> transformStatement(EagleTransformer transformer,
			EagleGenerator<AbstractStatement, AbstractExpression, AbstractVariable, AbstractType> generator)
	{
		ArrayList<AbstractStatement> result = new ArrayList<AbstractStatement>();
		AbstractToken which = letVariables.getWhich();
		if (which instanceof Haskell_Variable)
		{
			Haskell_Variable variable = (Haskell_Variable) which;
			AbstractExpression value = transformer.transformExpression(generator, expression);
			AbstractExpression asgExpr = generator.newAssignmentExpression(variable.id.getValue(),
					SubscriptEnum.FIRST_IS_ZERO, null, AssignmentEnum.EQUALS, value, this);
			result.add(generator.newExpressionStatement(asgExpr, this));
			return result;
		}
		// let (a, b) = f x assigns each element of the tuple (see Haskell_TupleExpression)
		Haskell_LetMultiple mult = (Haskell_LetMultiple) which;
		for (int i = 0; i < mult.variables.getPrimaryCount(); i++)
		{
			Haskell_Variable variable = mult.variables.getPrimaryElement(i);
			AbstractExpression value = Haskell_TupleExpression.transformElement(transformer, generator,
					expression, i + 1);
			AbstractExpression asgExpr = generator.newAssignmentExpression(variable.id.getValue(),
					SubscriptEnum.FIRST_IS_ZERO, null, AssignmentEnum.EQUALS, value, this);
			result.add(generator.newExpressionStatement(asgExpr, this));
		}
		return result;
	}
}
