// Copyright Eagle Legacy Modernization LLC, 2010-date
// Original author: Steven A. O'Hara, Mar 31, 2024

package com.eagle.programmar.Bash.Expressions;

import com.eagle.generate.EagleGenerator;
import com.eagle.generate.SubscriptEnum;
import com.eagle.interpret.EagleInterpreter;
import com.eagle.interpret.EagleRunnable;
import com.eagle.math.EagleValue;
import com.eagle.programmar.Bash.Bash_Program;
import com.eagle.programmar.Bash.Terminals.Bash_PunctuationChoice;
import com.eagle.tokens.PrimaryOperator;
import com.eagle.tokens.interfaces.AbstractExpression;
import com.eagle.tokens.interfaces.AbstractStatement;
import com.eagle.tokens.interfaces.AbstractType;
import com.eagle.tokens.interfaces.AbstractVariable;
import com.eagle.transform.EagleTransformableExpression;
import com.eagle.transform.EagleTransformer;

public class Bash_DollarPound extends PrimaryOperator implements EagleRunnable, EagleTransformableExpression
{
	public @S(10) Bash_PunctuationChoice dollarPound = new Bash_PunctuationChoice("$#", "$?", "$@", "$*");

	@Override
	public void interpret(EagleInterpreter interpreter)
	{
		switch (dollarPound.getValue())
		{
		case "$?":
			EagleValue val = interpreter.findSymbol("$?");
			int code = val.forceIntegerValue();
			interpreter.pushInt(code);
			break;
		default:
			throw new RuntimeException("Unable to handle variable: " + dollarPound.getValue());
		}
	}

	@Override
	public AbstractExpression transformExpression(EagleTransformer transformer,
			EagleGenerator<AbstractStatement, AbstractExpression, AbstractVariable, AbstractType> generator)
	{
		if (!dollarPound.getValue().equals("$?"))
		{
			throw new RuntimeException("Unable to handle variable: " + dollarPound.getValue());
		}
		return generator.newVariableExpression(Bash_Program.EXIT_STATUS, SubscriptEnum.FIRST_IS_ZERO, null, this);
	}
}
