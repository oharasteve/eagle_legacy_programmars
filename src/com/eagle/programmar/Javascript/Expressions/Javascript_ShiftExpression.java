// Copyright Eagle Legacy Modernization, 2010-date
// Original author: Steven A. O'Hara, Apr 1, 2024

package com.eagle.programmar.Javascript.Expressions;

import com.eagle.programmar.Javascript.Javascript_Expression;
import com.eagle.interpret.EagleInterpreter;
import com.eagle.interpret.EagleRunnable;
import com.eagle.tokens.AbstractToken;
import com.eagle.math.EagleValue;
import com.eagle.programmar.Javascript.Runtime.JsValues;
import com.eagle.programmar.Javascript.Runtime.JsRuntime;
import com.eagle.programmar.Javascript.Terminals.Javascript_PunctuationChoice;
import com.eagle.tokens.PrecedenceOperator;
import com.eagle.programmar.Javascript.TypeScript.TypeScript_Generator;
import com.eagle.generate.ShiftEnum;

public class Javascript_ShiftExpression extends PrecedenceOperator implements EagleRunnable
{
	public @S(10) Javascript_Expression left = new Javascript_Expression(this, AllowedPrecedence.ATLEAST);
	public @S(20) Javascript_PunctuationChoice operator = new Javascript_PunctuationChoice(">>>", "<<", ">>");
	public @S(30) Javascript_Expression right = new Javascript_Expression(this, AllowedPrecedence.HIGHER);

	@Override
	public void interpret(EagleInterpreter interpreter)
	{
		JsRuntime rt = JsRuntime.of(interpreter);
		EagleValue a = rt.eval(left);
		EagleValue b = rt.eval(right);
		String oper = operator.getValue();
		interpreter.pushEagleValue(Javascript_AssignmentExpression.combine(oper, a, b));
	}

	// Added on the shane branch, Dec 2026: for the TypeScript_Generator
	public static Javascript_Expression generateShift(Javascript_Expression leftExpr, ShiftEnum shift,
			Javascript_Expression rightExpr, AbstractToken source)
	{
		Javascript_ShiftExpression shiftExpr = new Javascript_ShiftExpression();
		shiftExpr.left = leftExpr;
		switch (shift)
		{
		case LEFT:
			shiftExpr.operator.setValue("<<");
			break;
		case RIGHT:
			shiftExpr.operator.setValue(">>");
			break;
		case RIGHTSIGNEXTEND:
			shiftExpr.operator.setValue(">>>");
			break;
		}
		shiftExpr.right = rightExpr;
		shiftExpr.setTransformationSource(source);
		return TypeScript_Generator.wrapExpression(shiftExpr);
	}
}
