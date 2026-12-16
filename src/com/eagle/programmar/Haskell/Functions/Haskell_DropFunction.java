// Copyright Eagle Legacy Modernization LLC, 2010-date
// Original author: Steven A. O'Hara, Jun 12, 2026

package com.eagle.programmar.Haskell.Functions;

import com.eagle.generate.EagleGenerator;
import com.eagle.generate.SubstringECEnum;
import com.eagle.generate.SubstringSCEnum;
import com.eagle.interpret.EagleInterpreter;
import com.eagle.interpret.EagleRunnable;
import com.eagle.programmar.Haskell.Haskell_Expression;
import com.eagle.programmar.Haskell.Terminals.Haskell_Keyword;
import com.eagle.tokens.PrimaryOperator;
import com.eagle.tokens.interfaces.AbstractExpression;
import com.eagle.tokens.interfaces.AbstractStatement;
import com.eagle.tokens.interfaces.AbstractType;
import com.eagle.tokens.interfaces.AbstractVariable;
import com.eagle.transform.EagleTransformableExpression;
import com.eagle.transform.EagleTransformer;

public class Haskell_DropFunction extends PrimaryOperator
		implements EagleRunnable, EagleTransformableExpression
{
	public @S(10) Haskell_Keyword DROP = new Haskell_Keyword("drop");
	public @S(20) Haskell_Expression scExpr;
	public @S(30) Haskell_Expression strExpr;

	@Override
	public void interpret(EagleInterpreter interpreter)
	{
		int sc = interpreter.getIntValue(scExpr);
		String str = interpreter.getStrValue(strExpr);
		interpreter.pushStr(str.substring(sc));
	}

	// Added on the shane branch, Dec 2026: drop n s is the rest of s after its first n characters
	@Override
	public AbstractExpression transformExpression(EagleTransformer transformer,
			EagleGenerator<AbstractStatement, AbstractExpression, AbstractVariable, AbstractType> generator)
	{
		AbstractExpression sc = transformer.transformExpression(generator, scExpr);
		AbstractExpression str = transformer.transformExpression(generator, strExpr);
		return generator.newSubstringFunction(str, sc, SubstringSCEnum.FIRST_CHAR_IS_ZERO,
				SubstringECEnum.TO_END, null, false, this);
	}
}
