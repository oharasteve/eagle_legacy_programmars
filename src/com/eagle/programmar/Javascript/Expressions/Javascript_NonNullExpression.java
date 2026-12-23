// Copyright Eagle Legacy Modernization LLC, 2010-date
// Added on the shane branch, Oct 2, 2026: TypeScript's non-null assertion, x!

package com.eagle.programmar.Javascript.Expressions;

import com.eagle.programmar.Javascript.TypeScript.TypeScript_Generator;
import com.eagle.programmar.Javascript.Javascript_Expression;
import com.eagle.interpret.EagleInterpreter;
import com.eagle.interpret.EagleRunnable;
import com.eagle.tokens.AbstractToken;
import com.eagle.math.EagleValue;
import com.eagle.programmar.Javascript.Runtime.JsValues;
import com.eagle.programmar.Javascript.Runtime.JsRuntime;
import com.eagle.programmar.Javascript.Terminals.Javascript_Punctuation;
import com.eagle.tokens.PrecedenceOperator;

public class Javascript_NonNullExpression extends PrecedenceOperator implements EagleRunnable
{
	public @S(10) Javascript_Expression left = new Javascript_Expression(this, AllowedPrecedence.ATLEAST);
	public @S(20) @NOSPACE Javascript_Punctuation bang = new Javascript_Punctuation("!");

	@Override
	public void interpret(EagleInterpreter interpreter)
	{
		interpreter.pushEagleValue(JsRuntime.of(interpreter).eval(left));
	}

	// Added on the shane branch, Dec 2026: value!, for the TypeScript_Generator
	public static Javascript_Expression generateNonNull(Javascript_Expression value, AbstractToken source)
	{
		Javascript_NonNullExpression nonNull = new Javascript_NonNullExpression();
		nonNull.left = value;
		nonNull.setTransformationSource(source);
		return TypeScript_Generator.wrapExpression(nonNull);
	}
}
