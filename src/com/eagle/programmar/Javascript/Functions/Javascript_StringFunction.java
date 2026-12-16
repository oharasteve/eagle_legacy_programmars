// Copyright Eagle Legacy Modernization, 2010-date
// Original author: Steven A. O'Hara, Apr 1, 2024

package com.eagle.programmar.Javascript.Functions;

import com.eagle.programmar.Javascript.Javascript_Expression;
import com.eagle.interpret.EagleInterpreter;
import com.eagle.interpret.EagleRunnable;
import com.eagle.tokens.AbstractToken;
import com.eagle.math.EagleValue;
import com.eagle.programmar.Javascript.Runtime.JsValues;
import com.eagle.programmar.Javascript.Runtime.JsRuntime;
import com.eagle.programmar.Javascript.Terminals.Javascript_Keyword;
import com.eagle.tokens.PrimaryOperator;
import com.eagle.tokens.punctuation.PunctuationLeftParen;
import com.eagle.tokens.punctuation.PunctuationRightParen;
import com.eagle.programmar.Javascript.TypeScript.TypeScript_Generator;
import com.eagle.generate.TypeEnum;

public class Javascript_StringFunction extends PrimaryOperator implements EagleRunnable
{
	public @S(10) Javascript_Keyword STRING = new Javascript_Keyword("String");
	public @S(20) @NOSPACE PunctuationLeftParen leftParen;
	public @S(30) @NOSPACE Javascript_Expression expr;
	public @S(40) @NOSPACE PunctuationRightParen rightParen;

	@Override
	public void interpret(EagleInterpreter interpreter)
	{
		interpreter.pushEagleValue(JsValues.str(JsValues.toText(JsRuntime.of(interpreter).eval(expr))));
	}

	// Added on the shane branch, Dec 2026: String(x), for the TypeScript_Generator
	public static Javascript_Expression generateString(TypeEnum type, Javascript_Expression expr, AbstractToken source)
	{
		if (type == TypeEnum.STRING || type == TypeEnum.CHAR)
		{
			return expr;
		}

		Javascript_StringFunction strFunc = new Javascript_StringFunction();
		strFunc.leftParen = new PunctuationLeftParen();
		strFunc.expr = expr;
		strFunc.rightParen = new PunctuationRightParen();
		strFunc.setTransformationSource(source);
		return TypeScript_Generator.wrapExpression(strFunc);
	}
}
