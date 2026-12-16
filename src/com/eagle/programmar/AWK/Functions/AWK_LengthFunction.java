// Copyright Eagle Legacy Modernization, 2010-date
// Original author: Steven A. O'Hara, Mar 31, 2024

package com.eagle.programmar.AWK.Functions;

import com.eagle.generate.EagleGenerator;
import com.eagle.interpret.EagleInterpreter;
import com.eagle.interpret.EagleRunnable;
import com.eagle.math.EagleValue;
import com.eagle.programmar.AWK.AWK_Expression;
import com.eagle.programmar.AWK.Expressions.AWK_VariableExpression;
import com.eagle.programmar.AWK.Terminals.AWK_Keyword;
import com.eagle.programmar.AWK.Values.AWK_Array;
import com.eagle.programmar.AWK.Values.AWK_Uninitialized;
import com.eagle.programmar.AWK.Values.AWK_Value;
import com.eagle.tokens.PrimaryOperator;
import com.eagle.tokens.interfaces.AbstractExpression;
import com.eagle.tokens.interfaces.AbstractStatement;
import com.eagle.tokens.interfaces.AbstractType;
import com.eagle.tokens.interfaces.AbstractVariable;
import com.eagle.tokens.punctuation.PunctuationLeftParen;
import com.eagle.tokens.punctuation.PunctuationRightParen;
import com.eagle.transform.EagleTransformableExpression;
import com.eagle.transform.EagleTransformer;

public class AWK_LengthFunction extends PrimaryOperator
		implements EagleRunnable, EagleTransformableExpression
{
	public @S(10) AWK_Keyword LENGTH = new AWK_Keyword("length");
	public @S(20) PunctuationLeftParen leftParen;
	public @S(30) @OPT AWK_Expression expr; // length() is the length of $0
	public @S(40) PunctuationRightParen rightParen;

	@Override
	public void interpret(EagleInterpreter interpreter)
	{
		// The number of characters, or of elements for an array
		if (expr == null || !expr.isPresent())
		{
			// $0, which is always empty: records are not read (rules that need them are refused)
			interpreter.pushInt(0);
			return;
		}
		EagleValue val;
		if (expr.getWhich() instanceof AWK_VariableExpression
				&& !((AWK_VariableExpression) expr.getWhich()).variable.hasSubscript())
		{
			val = ((AWK_VariableExpression) expr.getWhich()).variable.fetch(interpreter);
		}
		else
		{
			val = interpreter.getEagleValue(expr);
		}
		if (val instanceof AWK_Array)
		{
			interpreter.pushInt(((AWK_Array) val).size());
		}
		else if (val instanceof AWK_Uninitialized && AWK_Value.isArray(val))
		{
			interpreter.pushInt(((AWK_Uninitialized) val).getArray().size());
		}
		else
		{
			interpreter.pushInt(AWK_Value.toStr(val).length());
		}
	}

	@Override
	public AbstractExpression transformExpression(EagleTransformer transformer,
			EagleGenerator<AbstractStatement, AbstractExpression, AbstractVariable, AbstractType> generator)
	{
		AbstractExpression theExpr = transformer.transformExpression(generator, expr);
		return generator.newLengthFunction(theExpr, this);
	}
}
