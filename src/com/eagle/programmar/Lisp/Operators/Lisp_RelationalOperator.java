// Copyright Eagle Legacy Modernization LLC, 2010-date
// Original author: Steven A. O'Hara, May 31, 2024

package com.eagle.programmar.Lisp.Operators;

import com.eagle.generate.EagleGenerator;
import com.eagle.generate.RelationalEnum;
import com.eagle.interpret.EagleInterpreter;
import com.eagle.interpret.EagleRunnable;
import com.eagle.math.EagleValue;
import com.eagle.metrics.Operator2Metrics;
import com.eagle.metrics.Operator2Metrics.Oper2Types;
import com.eagle.programmar.Lisp.Lisp_Expression;
import com.eagle.programmar.Lisp.Lisp_Transform;
import com.eagle.programmar.Lisp.Terminals.Lisp_KeywordChoice;
import com.eagle.programmar.Lisp.Terminals.Lisp_PunctuationChoice;
import com.eagle.tokens.PrimaryOperator;
import com.eagle.tokens.TokenChooser;
import com.eagle.tokens.TokenList;
import com.eagle.tokens.interfaces.AbstractExpression;
import com.eagle.tokens.interfaces.AbstractStatement;
import com.eagle.tokens.interfaces.AbstractType;
import com.eagle.tokens.interfaces.AbstractVariable;
import com.eagle.tokens.punctuation.PunctuationLeftParen;
import com.eagle.tokens.punctuation.PunctuationRightParen;
import com.eagle.transform.EagleTransformableExpression;
import com.eagle.transform.EagleTransformer;

public class Lisp_RelationalOperator extends PrimaryOperator
		implements EagleRunnable, EagleTransformableExpression
{
	public @S(10) PunctuationLeftParen leftParen;
	public @S(20) Lisp_RelOp relOp;
	public @S(30) TokenList<Lisp_Expression> exprs;
	public @S(40) PunctuationRightParen rightParen;

	public static class Lisp_RelOp extends TokenChooser
	{
		public @CHOICE Lisp_PunctuationChoice XXLESS = new Lisp_PunctuationChoice(">", ">=", "=", "/=", "<", "<=");
		public @CHOICE Lisp_KeywordChoice XXEQUAL = new Lisp_KeywordChoice("EQ", "EQUAL");
	}

	private @SKIP Operator2Metrics _metrics = null;

	@Override
	public void interpret(EagleInterpreter interpreter)
	{
		EagleValue firstValue = interpreter.getEagleValue(exprs._elements.get(0));
		boolean first = true;

		if (_metrics == null)
		{
			_metrics = new Operator2Metrics(interpreter._metrics, relOp, relOp.getWhich().toString());
		}

		// String compare
		if (firstValue.isString())
		{
			String prevStr = firstValue.forceStringValue();
			for (Lisp_Expression expr : exprs._elements)
			{
				if (first)
				{
					first = false;
				}
				else
				{
					EagleValue currValue = interpreter.getEagleValue(expr);
					_metrics.operated(firstValue.getType(), currValue.getType());
					String currStr = currValue.forceStringValue();
					switch (relOp.getWhich().toString())
					{
					case "=", "EQ", "EQUAL":
						if (!currStr.equals(prevStr))
						{
							interpreter.pushBool(false);
							return;
						}
						break;
					default:
						throw new RuntimeException("Unable to handle string operator: " + relOp.getWhich());
					}
					prevStr = currStr;
				}
			}
			interpreter.pushBool(true);
			return;
		}

		// Integer compare
		int previous = firstValue.forceIntegerValue();
		for (Lisp_Expression expr : exprs._elements)
		{
			if (first)
			{
				first = false;
			}
			else
			{
				EagleValue currValue = interpreter.getEagleValue(expr);
				_metrics.operated(firstValue.getType(), currValue.getType());
				int current = currValue.forceIntegerValue();
				boolean test;
				switch (relOp.getWhich().toString())
				{
				case "<":
					test = previous < current;
					break;
				case "<=":
					test = previous <= current;
					break;
				case "=", "EQ", "EQUAL":
					test = previous == current;
					break;
				case "/=":
					test = previous != current;
					break;
				case ">=":
					test = previous >= current;
					break;
				case ">":
					test = previous > current;
					break;
				default:
					throw new RuntimeException("Unable to handle int operator: " + relOp.getWhich());
				}

				if (!test)
				{
					interpreter.pushBool(false);
					return;
				}
				previous = current;
			}
		}
		interpreter.pushBool(true);
	}

	@Override
	public AbstractExpression transformExpression(EagleTransformer transformer,
			EagleGenerator<AbstractStatement, AbstractExpression, AbstractVariable, AbstractType> generator)
	{
		RelationalEnum oper;
		switch (relOp.getWhich().toString().toUpperCase())
		{
		case "<":
			oper = RelationalEnum.LESS_THAN;
			break;
		case "<=":
			oper = RelationalEnum.LESS_EQUALS;
			break;
		case "=", "EQ", "EQUAL":
			oper = RelationalEnum.EQUALS;
			break;
		case "/=":
			oper = RelationalEnum.NOT_EQUALS;
			break;
		case ">=":
			oper = RelationalEnum.GREATER_EQUALS;
			break;
		case ">":
			oper = RelationalEnum.GREATER_THAN;
			break;
		default:
			throw new RuntimeException("Unable to handle operator: " + relOp.getWhich());
		}

		// (< a b c) is a < b and b < c
		Oper2Types types = transformer.findOperator2Metric(relOp);
		AbstractExpression result = null;
		AbstractExpression previous = Lisp_Transform.transformOperand(transformer, generator, exprs.first());
		for (int i = 1; i < exprs.size(); i++)
		{
			AbstractExpression current = Lisp_Transform.transformOperand(transformer, generator,
					exprs._elements.get(i));
			AbstractExpression test = generator.newRelationalExpression(types, previous, oper, current, this);
			if (result == null)
			{
				result = test;
			}
			else
			{
				result = generator.newLogicalAndExpression(result, test, this);
			}
			previous = current;
		}
		return result;
	}
}
