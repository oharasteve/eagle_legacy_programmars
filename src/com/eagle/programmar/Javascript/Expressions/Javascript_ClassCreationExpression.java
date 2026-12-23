// Copyright Eagle Legacy Modernization, 2010-date
// Original author: Steven A. O'Hara, Apr 1, 2024

package com.eagle.programmar.Javascript.Expressions;

import com.eagle.programmar.Javascript.Javascript_ParenthesizedExpression;
import com.eagle.interpret.EagleInterpreter;
import com.eagle.interpret.EagleRunnable;
import com.eagle.tokens.AbstractToken;
import com.eagle.math.EagleValue;
import com.eagle.programmar.Javascript.Runtime.JsValues;
import com.eagle.programmar.Javascript.Runtime.JsRuntime;
import com.eagle.programmar.Javascript.Javascript_Type;
import com.eagle.programmar.Javascript.Terminals.Javascript_Keyword;
import com.eagle.tokens.PrimaryOperator;
import com.eagle.programmar.Javascript.TypeScript.TypeScript_Generator;
import java.util.ArrayList;
import com.eagle.programmar.Javascript.Javascript_Expression;
import com.eagle.programmar.Javascript.Javascript_Variable;
import com.eagle.programmar.Javascript.TypeScript.TS_Type;
import com.eagle.programmar.Javascript.TypeScript.TS_TypeReference;

public class Javascript_ClassCreationExpression extends PrimaryOperator implements EagleRunnable
{
	public @S(10) Javascript_Keyword NEW = new Javascript_Keyword("new");
	public @S(20) Javascript_Type jtype;
	public @S(25) @OPT @NOSPACE com.eagle.programmar.Javascript.TypeScript.TS_TypeArguments typeArguments;
	public @S(30) @NOSPACE Javascript_ParenthesizedExpression arguments;

	@Override
	public void interpret(EagleInterpreter interpreter)
	{
		JsRuntime rt = JsRuntime.of(interpreter);
		interpreter.pushEagleValue(Javascript_NewNoArgsExpression.construct(rt, jtype, arguments, this));
	}

	// Added on the shane branch, Dec 2026: new T(args), for the TypeScript_Generator
	public static Javascript_Expression generateCreation(TS_Type type, ArrayList<Javascript_Expression> args, AbstractToken source)
	{
		Javascript_ClassCreationExpression creation = new Javascript_ClassCreationExpression();
		creation.jtype = new Javascript_Type();
		TS_TypeReference reference = type.typeReference();
		if (reference == null)
		{
			throw new RuntimeException("Can only create a class, not " + type);
		}
		creation.jtype.setWhich(Javascript_Variable.newWrittenVariable(reference.name.getPrimaryElement(0).getValue()));
		if (reference.arguments != null && reference.arguments.isPresent())
		{
			creation.typeArguments = reference.arguments;
			creation.typeArguments.setPresent(true);
		}
		creation.arguments = Javascript_ParenthesizedExpression.generateArguments(args);
		creation.setTransformationSource(source);
		return TypeScript_Generator.wrapExpression(creation);
	}
}
