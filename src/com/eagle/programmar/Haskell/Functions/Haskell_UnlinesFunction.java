// Copyright Eagle Legacy Modernization LLC, 2010-date
// Original author: Steven A. O'Hara, Jun 6, 2026

package com.eagle.programmar.Haskell.Functions;

import com.eagle.generate.EagleGenerator;
import com.eagle.interpret.EagleInterpreter;
import com.eagle.interpret.EagleRunnable;
import com.eagle.math.EagleArray;
import com.eagle.math.EagleValue;
import com.eagle.programmar.Haskell.Haskell_Expression;
import com.eagle.programmar.Haskell.Expressions.Haskell_ParenthesizedExpression;
import com.eagle.programmar.Haskell.Terminals.Haskell_Keyword;
import com.eagle.tokens.AbstractToken;
import com.eagle.tokens.PrimaryOperator;
import com.eagle.tokens.interfaces.AbstractExpression;
import com.eagle.tokens.interfaces.AbstractStatement;
import com.eagle.tokens.interfaces.AbstractType;
import com.eagle.tokens.interfaces.AbstractVariable;
import com.eagle.transform.EagleTransformer;

public class Haskell_UnlinesFunction extends PrimaryOperator implements EagleRunnable
{
	public @S(10) Haskell_Keyword UNLINES = new Haskell_Keyword("unlines");
	public @S(20) Haskell_Expression expr;
	
	@Override
	public void interpret(EagleInterpreter interpreter)
	{
		EagleValue value = interpreter.getEagleValue(expr);
		if (value.isArray())
		{
			EagleArray array = (EagleArray) value;
			StringBuffer sb = new StringBuffer();
			for (EagleValue val : array.getArrayValue())
			{
				if (!sb.isEmpty()) sb.append("\n");
				sb.append(val.forceStringValue());
			}
			interpreter.pushStr(sb.toString());
		}
		else
		{
			interpreter.pushEagleValue(value);
		}
	}

	// Added on the shane branch, Dec 2026: printing unlines of a list prints each element on its own line
	public AbstractStatement transformPrint(EagleTransformer transformer,
			EagleGenerator<AbstractStatement, AbstractExpression, AbstractVariable, AbstractType> generator,
			boolean newLine, AbstractToken source)
	{
		AbstractToken which = expr.getWhich();
		if (which instanceof Haskell_ParenthesizedExpression)
		{
			Haskell_ParenthesizedExpression paren = (Haskell_ParenthesizedExpression) which;
			if (paren.expressions != null && paren.expressions.size() == 1)
			{
				which = paren.expressions.first().getWhich();
			}
		}
		if (which instanceof Haskell_MapFunction)
		{
			Haskell_MapFunction map = (Haskell_MapFunction) which;
			return map.transformPrintEach(transformer, generator, newLine, source);
		}
		throw new RuntimeException("Unable to print the lines of " + which);
	}
}
