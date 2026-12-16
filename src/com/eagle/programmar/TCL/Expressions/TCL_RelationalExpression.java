// Copyright Eagle Legacy Modernization LLC, 2010-date
// Original author: Steven A. O'Hara, Apr 1, 2024

package com.eagle.programmar.TCL.Expressions;

import java.math.BigDecimal;
import java.math.BigInteger;

import com.eagle.generate.EagleGenerator;
import com.eagle.generate.RelationalEnum;
import com.eagle.interpret.EagleInterpreter;
import com.eagle.interpret.EagleRunnable;
import com.eagle.math.EagleValue;
import com.eagle.metrics.Operator2Metrics;
import com.eagle.metrics.Operator2Metrics.Oper2Types;
import com.eagle.programmar.TCL.TCL_Expression;
import com.eagle.programmar.TCL.TCL_List;
import com.eagle.programmar.TCL.Terminals.TCL_KeywordChoice;
import com.eagle.programmar.TCL.Terminals.TCL_PunctuationChoice;
import com.eagle.tokens.PrecedenceOperator;
import com.eagle.tokens.TokenChooser;
import com.eagle.tokens.interfaces.AbstractExpression;
import com.eagle.tokens.interfaces.AbstractStatement;
import com.eagle.tokens.interfaces.AbstractType;
import com.eagle.tokens.interfaces.AbstractVariable;
import com.eagle.transform.EagleTransformableExpression;
import com.eagle.transform.EagleTransformer;

public class TCL_RelationalExpression extends PrecedenceOperator
		implements EagleRunnable, EagleTransformableExpression
{
	public @S(10) TCL_Expression left = new TCL_Expression(this, AllowedPrecedence.ATLEAST);
	public @S(20) TCL_RelOperator operator;
	public @S(30) TCL_Expression right = new TCL_Expression(this, AllowedPrecedence.HIGHER);

	public static class TCL_RelOperator extends TokenChooser
	{
		public @CHOICE TCL_KeywordChoice XXEQ = new TCL_KeywordChoice(
				"lt", "le", "eq", "ne", "gt", "ge");
		public @CHOICE TCL_PunctuationChoice XXoperator = new TCL_PunctuationChoice(
				"<", ">", "<=", ">=", "==", "<>", "!=");
	}

	private @SKIP Operator2Metrics _metrics = null;

	@Override
	public void interpret(EagleInterpreter interpreter)
	{
		EagleValue leftValue = interpreter.getEagleValue(left);
		EagleValue rightValue = interpreter.getEagleValue(right);
		String oper = operator.getWhich().toString();

		if (_metrics == null)
		{
			_metrics = new Operator2Metrics(interpreter._metrics, operator.getWhich(), oper);
		}
		_metrics.operated(leftValue.getType(), rightValue.getType());

		// eq ne lt le gt ge always compare strings.
		// The other operators compare numbers when both sides are numbers, else strings.
		String op = oper.toLowerCase();
		int cmp;
		if (op.matches("[a-z]+") || !isNumber(leftValue) || !isNumber(rightValue))
		{
			cmp = TCL_List.toStr(leftValue).compareTo(TCL_List.toStr(rightValue));
		}
		else
		{
			cmp = toNumber(leftValue).compareTo(toNumber(rightValue));
		}

		switch (op)
		{
		case "==", "eq":
			interpreter.pushBool(cmp == 0);
			return;
		case "<>", "!=", "ne":
			interpreter.pushBool(cmp != 0);
			return;
		case "<", "lt":
			interpreter.pushBool(cmp < 0);
			return;
		case "<=", "le":
			interpreter.pushBool(cmp <= 0);
			return;
		case ">", "gt":
			interpreter.pushBool(cmp > 0);
			return;
		case ">=", "ge":
			interpreter.pushBool(cmp >= 0);
			return;
		}

		throw new RuntimeException("Unexpected relational operator: " + oper);
	}

	private static boolean isNumber(EagleValue value)
	{
		if (value.isInteger() || value.isDouble() || value.isBoolean()) return true;
		if (value.isArray()) return false;
		return toNumber(value) != null;
	}

	// A string that Tcl would read as a number, allowing white space around it
	private static BigDecimal toNumber(EagleValue value)
	{
		if (value.isInteger() || value.isBoolean()) return BigDecimal.valueOf(value.forceIntegerValue());
		if (value.isDouble()) return BigDecimal.valueOf(value.forceDoubleValue());

		String s = value.forceStringValue().trim();
		if (s.matches("[+-]?0[xX][0-9a-fA-F]+"))
		{
			BigInteger hex = new BigInteger(s.replaceFirst("^[+-]?0[xX]", ""), 16);
			return new BigDecimal(s.startsWith("-") ? hex.negate() : hex);
		}
		if (s.matches("[+-]?([0-9]+\\.?[0-9]*|\\.[0-9]+)([eE][+-]?[0-9]+)?"))
		{
			return new BigDecimal(s);
		}
		return null;
	}

	@Override
	public AbstractExpression transformExpression(EagleTransformer transformer,
			EagleGenerator<AbstractStatement, AbstractExpression, AbstractVariable, AbstractType> generator)
	{
		AbstractExpression leftExpr = transformer.transformExpression(generator, left);
		AbstractExpression rightExpr = transformer.transformExpression(generator, right);
		Oper2Types types = transformer.findOperator2Metric(operator.getWhich());

		switch (operator.getWhich().toString())
		{
		case "==", "eq":
			return generator.newRelationalExpression(types, leftExpr, RelationalEnum.EQUALS, rightExpr, this);
		case "<>", "!=", "ne":
			return generator.newRelationalExpression(types, leftExpr, RelationalEnum.NOT_EQUALS, rightExpr, this);
		case "<", "lt":
			return generator.newRelationalExpression(types, leftExpr, RelationalEnum.LESS_THAN, rightExpr, this);
		case "<=", "le":
			return generator.newRelationalExpression(types, leftExpr, RelationalEnum.LESS_EQUALS, rightExpr, this);
		case ">", "gt":
			return generator.newRelationalExpression(types, leftExpr, RelationalEnum.GREATER_THAN, rightExpr, this);
		case ">=", "ge":
			return generator.newRelationalExpression(types, leftExpr, RelationalEnum.GREATER_EQUALS, rightExpr, this);
		default:
			throw new RuntimeException("Unexpected relational operator: " + operator);
		}
	}
}
