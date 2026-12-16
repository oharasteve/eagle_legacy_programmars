// Copyright Eagle Legacy Modernization, 2010-date
// Original author: Steven A. O'Hara, Jul 28, 2024

package com.eagle.programmar.Lisp.Functions;

import com.eagle.generate.EagleGenerator;
import com.eagle.interpret.EagleInterpreter;
import com.eagle.interpret.EagleRunnableWithResult;
import com.eagle.math.EagleValue;
import com.eagle.programmar.Lisp.Lisp_Expression;
import com.eagle.programmar.Lisp.Terminals.Lisp_Keyword;
import com.eagle.tokens.AbstractToken;
import com.eagle.tokens.PrimaryOperator;
import com.eagle.tokens.TokenList;
import com.eagle.tokens.interfaces.AbstractExpression;
import com.eagle.tokens.interfaces.AbstractStatement;
import com.eagle.tokens.interfaces.AbstractType;
import com.eagle.tokens.interfaces.AbstractVariable;
import com.eagle.tokens.punctuation.PunctuationLeftParen;
import com.eagle.tokens.punctuation.PunctuationRightParen;
import com.eagle.transform.EagleTransformableStatement;
import com.eagle.transform.EagleTransformer;

public class Lisp_ReturnFunction extends PrimaryOperator
		implements AbstractStatement, EagleRunnableWithResult, EagleTransformableStatement
{
	public @S(10) PunctuationLeftParen leftParen;
	public @S(20) @DOC("s_return.htm") Lisp_Keyword RETURN = new Lisp_Keyword("return");
	public @S(30) @OPT Lisp_Expression expr;
	public @S(40) PunctuationRightParen rightParen;

	@Override
	public Eagle_Statement_Result interpretStatement(EagleInterpreter interpreter)
	{
		if (expr != null && expr.isPresent())
		{
			EagleValue val = interpreter.getEagleValue(expr);
			interpreter.pushEagleValue(val);
		}
		return Eagle_Statement_Result.RETURN;
	}

	// RETURN leaves the closest DO or PROG
	@Override
	public AbstractStatement transformStatement(EagleTransformer transformer,
			EagleGenerator<AbstractStatement, AbstractExpression, AbstractVariable, AbstractType> generator)
	{
		boolean hasValue = expr != null && expr.isPresent();
		AbstractToken parent = this.getParent();
		while (parent != null)
		{
			if (parent instanceof Lisp_DoFunction)
			{
				if (hasValue)
				{
					throw new RuntimeException("Unable to transform a RETURN with a value from a DO");
				}
				return generator.newBreakStatement(this);
			}
			if (parent instanceof Lisp_LetFunction && ((Lisp_LetFunction) parent).isProg())
			{
				if (!isFunctionBody(parent))
				{
					throw new RuntimeException("Unable to transform a RETURN from a PROG that is not a function body");
				}
				AbstractExpression retExpr = null;
				if (hasValue)
				{
					retExpr = transformer.transformExpression(generator, expr);
				}
				return generator.newReturnStatement(retExpr, this);
			}
			if (parent instanceof Lisp_DefunFunction) break;
			parent = parent.getParent();
		}
		throw new RuntimeException("RETURN must be inside a DO or a PROG");
	}

	// Is this PROG the last form of a DEFUN? Then leaving it leaves the function.
	private static boolean isFunctionBody(AbstractToken prog)
	{
		AbstractToken expr = prog.getParent();
		if (expr == null) return false;
		AbstractToken list = expr.getParent();
		if (!(list instanceof TokenList) || !(list.getParent() instanceof Lisp_DefunFunction)) return false;
		Lisp_DefunFunction func = (Lisp_DefunFunction) list.getParent();
		return func.body._elements.get(func.body.size() - 1) == expr;
	}
}
