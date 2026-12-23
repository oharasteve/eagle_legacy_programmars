// Copyright Eagle Legacy Modernization, 2010-date
// Original author: Steven A. O'Hara, Aug 8, 2011

package com.eagle.programmar.C.Statements;

import com.eagle.generate.EagleGenerator;
import com.eagle.interpret.EagleInterpreter;
import com.eagle.interpret.EagleRunnableWithResult;
import com.eagle.math.EagleValue;
import com.eagle.programmar.C.C_Expression;
import com.eagle.programmar.C.C_Function.C_Function_TypeAndName;
import com.eagle.programmar.C.C_Function;
import com.eagle.programmar.C.Runtime.C_Runtime;
import com.eagle.programmar.C.Terminals.C_Keyword;
import com.eagle.tokens.AbstractToken;
import com.eagle.tokens.TokenSequence;
import com.eagle.tokens.interfaces.AbstractExpression;
import com.eagle.tokens.interfaces.AbstractStatement;
import com.eagle.tokens.interfaces.AbstractType;
import com.eagle.tokens.interfaces.AbstractVariable;
import com.eagle.tokens.punctuation.PunctuationSemicolon;
import com.eagle.transform.EagleTransformableStatement;
import com.eagle.transform.EagleTransformer;

public class C_ReturnStatement extends TokenSequence
		implements EagleRunnableWithResult, AbstractStatement,
		EagleTransformableStatement
{
	public @S(10) @DOC("#The-return-Statement") C_Keyword RETURN = new C_Keyword("return");
	public @S(20) @OPT C_Expression expression;
	public @S(30) PunctuationSemicolon semicolon;

	@Override
	public Eagle_Statement_Result interpretStatement(EagleInterpreter interpreter)
	{
		if (expression != null && expression.isPresent())
		{
			EagleValue val = interpreter.getEagleValue(expression);

			AbstractToken parent = this.getParent();
			while (parent != null)
			{
				if (parent instanceof C_Function)
				{
					C_Function func = (C_Function) parent;
					// Converted to the type the function returns, as C does
					C_Runtime runtime = C_Runtime.of(interpreter);
					val = runtime.convert(val, runtime.returnType(func));
					if (func._returnMetrics != null) func._returnMetrics.returned(val.getType());
					break;
				}
				parent = parent.getParent();
			}

			C_Runtime.of(interpreter).setReturnValue(val);
		}
		return Eagle_Statement_Result.RETURN;
	}

	@Override
	public AbstractStatement transformStatement(EagleTransformer transformer,
			EagleGenerator<AbstractStatement, AbstractExpression, AbstractVariable, AbstractType> generator)
	{
		AbstractExpression retExpr = null;
		if (expression != null && expression.isPresent())
		{
			retExpr = transformer.transformExpression(generator, expression);

			// Added on the shane branch, Dec 2026: main is translated as a function with no result,
			// and return n from it is the program's exit status, as exit(n) is
			if (inMain()) return generator.newExitStatement(retExpr, this);
		}
		return generator.newReturnStatement(retExpr, this);
	}

	private boolean inMain()
	{
		AbstractToken token = getParent();
		while (token != null && !(token instanceof C_Function)) token = token.getParent();
		if (token == null) return false;
		AbstractToken which = ((C_Function) token).typeName.getWhich();
		return which instanceof C_Function_TypeAndName
				&& ((C_Function_TypeAndName) which).functionName.getValue().equals("main");
	}
}
