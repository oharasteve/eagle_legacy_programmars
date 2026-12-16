// Copyright Eagle Legacy Modernization LLC, 2010-date
// Original author: Steven A. O'Hara, Apr 1, 2024

package com.eagle.programmar.Python.Expressions;

import com.eagle.generate.EagleGenerator;
import com.eagle.generate.RelationalEnum;
import com.eagle.interpret.EagleInterpreter;
import com.eagle.interpret.EagleRunnable;
import com.eagle.math.EagleValue;
import com.eagle.metrics.Operator2Metrics;
import com.eagle.metrics.Operator2Metrics.Oper2Types;
import com.eagle.programmar.Python.Python_Expression;
import com.eagle.programmar.Python.Python_Generator;
import com.eagle.programmar.Python.Terminals.Python_Keyword;
import com.eagle.programmar.Python.Terminals.Python_PunctuationChoice;
import com.eagle.tokens.AbstractToken;
import com.eagle.tokens.PrecedenceOperator;
import com.eagle.tokens.TokenChooser;
import com.eagle.tokens.TokenSequence;
import com.eagle.tokens.interfaces.AbstractExpression;
import com.eagle.tokens.interfaces.AbstractStatement;
import com.eagle.tokens.interfaces.AbstractType;
import com.eagle.tokens.interfaces.AbstractVariable;
import com.eagle.transform.EagleTransformableExpression;
import com.eagle.transform.EagleTransformer;

public class Python_Relational_Expression extends PrecedenceOperator
		implements EagleRunnable, EagleTransformableExpression
{
	public @S(10) Python_Expression left = new Python_Expression(this, AllowedPrecedence.ATLEAST);
	public @S(20) Python_Relational_Operator operator;
	public @S(30) Python_Expression right = new Python_Expression(this, AllowedPrecedence.HIGHER);

	public static class Python_IN_Operator extends TokenSequence
	{
		public @S(10) @OPT Python_Keyword NOT = new Python_Keyword("not");
		public @S(20) Python_Keyword IN = new Python_Keyword("in");
	}

	public static class Python_IS_Operator extends TokenSequence
	{
		public @S(10) Python_Keyword IS = new Python_Keyword("is");
		public @S(20) @OPT Python_Keyword NOT = new Python_Keyword("not");
	}

	public static class Python_Relational_Operator extends TokenChooser
	{
		public @CHOICE Python_PunctuationChoice XXoperatorSymbol = new Python_PunctuationChoice("==", "!=", "<>", "<=",
				">=", "<", ">");
		public @CHOICE Python_IN_Operator XXinOperator;
		public @CHOICE Python_IS_Operator XXisOperator;
	}

	private @SKIP Operator2Metrics _metrics = null;

	@Override
	public void interpret(EagleInterpreter interpreter)
	{
		interpreter.pushBool(compareChain(interpreter) != null);
	}

	// Added on the shane branch, Dec 2026: a < b <= c means a < b and b <= c, with b evaluated once
	// and c not evaluated at all when a < b is false.
	// Returns the right operand's value when the comparison holds, null when it does not.
	private EagleValue compareChain(EagleInterpreter interpreter)
	{
		EagleValue leftValue;
		if (left.getWhich() instanceof Python_Relational_Expression)
		{
			Python_Relational_Expression leftRel = (Python_Relational_Expression) left.getWhich();
			leftValue = leftRel.compareChain(interpreter);
			if (leftValue == null) return null;
		}
		else
		{
			leftValue = interpreter.getEagleValue(left);
		}
		EagleValue rightValue = interpreter.getEagleValue(right);
		if (compare(interpreter, leftValue, rightValue)) return rightValue;
		return null;
	}

	private boolean compare(EagleInterpreter interpreter, EagleValue leftValue, EagleValue rightValue)
	{
		String oper = operator.getWhich().toString();

		if (_metrics == null)
		{
			_metrics = new Operator2Metrics(interpreter._metrics, operator.getWhich(), oper);
		}
		_metrics.operated(leftValue.getType(), rightValue.getType());

		if (leftValue.isString() && rightValue.isString())
		{
			// Strings compare by character codes
			return compared(oper, leftValue.forceStringValue().compareTo(rightValue.forceStringValue()));
		}
		else if (leftValue.isString() || rightValue.isString())
		{
			// A string is never equal to a number, and they cannot be ordered
			switch (oper)
			{
			case "==":
				return false;
			case "!=", "<>":
				return true;
			default:
				throw new RuntimeException("TypeError: '" + oper + "' not supported between " +
						leftValue.getType() + " and " + rightValue.getType());
			}
		}
		else if (leftValue.isDouble() || rightValue.isDouble())
		{
			return compared(oper, Double.compare(leftValue.forceDoubleValue(), rightValue.forceDoubleValue()));
		}
		else if (leftValue.isBoolean() && rightValue.isBoolean())
		{
			return compared(oper, Boolean.compare(leftValue.forceBooleanValue(), rightValue.forceBooleanValue()));
		}
		else
		{
			return compared(oper, Integer.compare(leftValue.forceIntegerValue(), rightValue.forceIntegerValue()));
		}
	}

	private static boolean compared(String oper, int cmp)
	{
		switch (oper)
		{
		case "==":
			return cmp == 0;
		case "!=", "<>":
			return cmp != 0;
		case "<":
			return cmp < 0;
		case "<=":
			return cmp <= 0;
		case ">":
			return cmp > 0;
		case ">=":
			return cmp >= 0;
		default:
			throw new RuntimeException("Unable to handle operator: " + oper);
		}
	}

	@Override
	public AbstractExpression transformExpression(EagleTransformer transformer,
			EagleGenerator<AbstractStatement, AbstractExpression, AbstractVariable, AbstractType> generator)
	{
		AbstractExpression rightExpr = transformer.transformExpression(generator, right);
		if (left.getWhich() instanceof Python_Relational_Expression)
		{
			// Added on the shane branch, Dec 2026: a < b <= c becomes a < b && b <= c
			Python_Relational_Expression leftRel = (Python_Relational_Expression) left.getWhich();
			AbstractExpression firstExpr = leftRel.transformExpression(transformer, generator);
			AbstractExpression middleExpr = transformer.transformExpression(generator, leftRel.right);
			AbstractExpression secondExpr = transformOne(transformer, generator, middleExpr, rightExpr);
			return generator.newLogicalAndExpression(firstExpr, secondExpr, this);
		}
		AbstractExpression leftExpr = transformer.transformExpression(generator, left);
		return transformOne(transformer, generator, leftExpr, rightExpr);
	}

	private AbstractExpression transformOne(EagleTransformer transformer,
			EagleGenerator<AbstractStatement, AbstractExpression, AbstractVariable, AbstractType> generator,
			AbstractExpression leftExpr, AbstractExpression rightExpr)
	{
		Oper2Types types = transformer.findOperator2Metric(operator.getWhich());

		switch (operator.getWhich().toString())
		{
		case "==":
			return generator.newRelationalExpression(types, leftExpr,
					RelationalEnum.EQUALS, rightExpr, this);
		case "!=", "<>":
			return generator.newRelationalExpression(types, leftExpr,
					RelationalEnum.NOT_EQUALS, rightExpr, this);
		case "<":
			return generator.newRelationalExpression(types, leftExpr,
					RelationalEnum.LESS_THAN, rightExpr, this);
		case "<=":
			return generator.newRelationalExpression(types, leftExpr,
					RelationalEnum.LESS_EQUALS, rightExpr, this);
		case ">":
			return generator.newRelationalExpression(types, leftExpr,
					RelationalEnum.GREATER_THAN, rightExpr, this);
		case ">=":
			return generator.newRelationalExpression(types, leftExpr,
					RelationalEnum.GREATER_EQUALS, rightExpr, this);
		}
		throw new RuntimeException("Unexpected relational operator: " + operator.getWhich());
	}

	public static Python_Expression generateRelational(Oper2Types types, Python_Expression leftExpr,
			RelationalEnum relOp, Python_Expression rightExpr, AbstractToken source)
	{
		Python_Relational_Expression relExp = new Python_Relational_Expression();
		relExp.left = leftExpr;
		relExp.right = rightExpr;

		Python_PunctuationChoice oper = null;
		switch (relOp)
		{
		case EQUALS:
			oper = new Python_PunctuationChoice("==");
			break;
		case NOT_EQUALS:
			oper = new Python_PunctuationChoice("!=");
			break;
		case LESS_THAN:
			oper = new Python_PunctuationChoice("<");
			break;
		case LESS_EQUALS:
			oper = new Python_PunctuationChoice("<=");
			break;
		case GREATER_THAN:
			oper = new Python_PunctuationChoice(">");
			break;
		case GREATER_EQUALS:
			oper = new Python_PunctuationChoice(">=");
			break;
		}
		relExp.operator = new Python_Relational_Operator();
		relExp.operator.setWhich(oper);
		relExp.setTransformationSource(source);
		return Python_Generator.wrapExpression(relExp);
	}
}
