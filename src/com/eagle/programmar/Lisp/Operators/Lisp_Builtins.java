// Copyright Eagle Legacy Modernization LLC, 2010-date
// Original author: Steven A. O'Hara, May 31, 2024

package com.eagle.programmar.Lisp.Operators;

import com.eagle.generate.BuiltInEnum;
import com.eagle.generate.EagleGenerator;
import com.eagle.interpret.EagleInterpreter;
import com.eagle.interpret.EagleRunnable;
import com.eagle.programmar.Lisp.Terminals.Lisp_KeywordChoice;
import com.eagle.tokens.PrimaryOperator;
import com.eagle.tokens.interfaces.AbstractExpression;
import com.eagle.tokens.interfaces.AbstractStatement;
import com.eagle.tokens.interfaces.AbstractType;
import com.eagle.tokens.interfaces.AbstractVariable;
import com.eagle.transform.EagleTransformableExpression;
import com.eagle.transform.EagleTransformer;

public class Lisp_Builtins extends PrimaryOperator
		implements EagleRunnable, EagleTransformableExpression
{
	public @S(10) Lisp_KeywordChoice builtins = new Lisp_KeywordChoice("T", "NIL");

	@Override
	public void interpret(EagleInterpreter interpreter)
	{
		switch (builtins.toString().toUpperCase())
		{
		case "NIL":
			interpreter.pushBool(false);
			return;
		case "T":
			interpreter.pushBool(true);
			return;
		}
		throw new RuntimeException("Can't handle BuiltIn's other than T/NIL: " + builtins);
	}

	@Override
	public AbstractExpression transformExpression(EagleTransformer transformer,
			EagleGenerator<AbstractStatement, AbstractExpression, AbstractVariable, AbstractType> generator)
	{
		switch (builtins.toString().toUpperCase())
		{
		case "NIL":
			return generator.newBuiltInExpression(BuiltInEnum.FALSE, this);
		case "T":
			return generator.newBuiltInExpression(BuiltInEnum.TRUE, this);
		}
		throw new RuntimeException("Can't handle BuiltIn's other than T/NIL: " + builtins);
	}
}
