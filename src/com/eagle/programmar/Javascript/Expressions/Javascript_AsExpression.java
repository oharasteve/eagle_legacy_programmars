// Copyright Eagle Legacy Modernization LLC, 2010-date
// Added on the shane branch, Oct 2, 2026: TypeScript casts, x as T and x satisfies T.

package com.eagle.programmar.Javascript.Expressions;

import com.eagle.programmar.Javascript.TypeScript.TypeScript_Generator;
import com.eagle.programmar.Javascript.Javascript_Expression;
import com.eagle.interpret.EagleInterpreter;
import com.eagle.interpret.EagleRunnable;
import com.eagle.tokens.AbstractToken;
import com.eagle.math.EagleValue;
import com.eagle.programmar.Javascript.Runtime.JsValues;
import com.eagle.programmar.Javascript.Runtime.JsRuntime;
import com.eagle.programmar.Javascript.Terminals.Javascript_KeywordChoice;
import com.eagle.programmar.Javascript.TypeScript.TS_Type;
import com.eagle.tokens.PrecedenceOperator;

public class Javascript_AsExpression extends PrecedenceOperator implements EagleRunnable
{
	public @S(10) Javascript_Expression left = new Javascript_Expression(this, AllowedPrecedence.ATLEAST);
	public @S(20) Javascript_KeywordChoice AS = new Javascript_KeywordChoice("as", "satisfies");
	public @S(30) TS_Type type;

	@Override
	public void interpret(EagleInterpreter interpreter)
	{
		interpreter.pushEagleValue(JsRuntime.of(interpreter).eval(left));
	}

	// Added on the shane branch, Dec 2026: 'x as T', for the TypeScript_Generator
	public static Javascript_Expression generateAs(Javascript_Expression expr, TS_Type type, AbstractToken source)
	{
		Javascript_AsExpression as = new Javascript_AsExpression();
		as.left = expr;
		as.AS.setValue("as");
		as.type = type;
		as.setTransformationSource(source);
		return TypeScript_Generator.wrapExpression(as);
	}
}
