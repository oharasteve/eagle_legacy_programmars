// Copyright Eagle Legacy Modernization LLC, 2010-date
// Original author: Steven A. O'Hara, Mar 31, 2024

package com.eagle.programmar.Bash.Expressions;

import com.eagle.generate.EagleGenerator;
import com.eagle.generate.SubscriptEnum;
import com.eagle.interpret.EagleInterpreter;
import com.eagle.interpret.EagleRunnable;
import com.eagle.math.EagleValue;
import com.eagle.programmar.Bash.Bash_Program;
import com.eagle.programmar.Bash.Commands.Bash_Function.Bash_Function_Explicit;
import com.eagle.programmar.Bash.Terminals.Bash_Number;
import com.eagle.programmar.Bash.Terminals.Bash_Punctuation;
import com.eagle.tokens.PrimaryOperator;
import com.eagle.tokens.interfaces.AbstractExpression;
import com.eagle.tokens.interfaces.AbstractStatement;
import com.eagle.tokens.interfaces.AbstractType;
import com.eagle.tokens.interfaces.AbstractVariable;
import com.eagle.transform.EagleTransformableExpression;
import com.eagle.transform.EagleTransformer;

public class Bash_DollarNumber extends PrimaryOperator implements EagleRunnable, EagleTransformableExpression
{
	public @S(10) Bash_Punctuation dollar = new Bash_Punctuation("$");
	public @S(20) Bash_Number number;

	@Override
	public void interpret(EagleInterpreter interpreter)
	{
		String name = dollar.getValue() + number.toString();
		EagleValue value = interpreter.findSymbol(name);
		interpreter.pushEagleValue(value);
	}

	@Override
	public AbstractExpression transformExpression(EagleTransformer transformer,
			EagleGenerator<AbstractStatement, AbstractExpression, AbstractVariable, AbstractType> generator)
	{
		String name = Bash_Program.targetName(number.getValue());
		Bash_Function_Explicit func = Bash_Function_Explicit.findFunction(this);
		if (func != null)
		{
			name = func.paramName(Integer.parseInt(number.getValue()));
		}
		return generator.newVariableExpression(name, SubscriptEnum.FIRST_IS_ZERO, null, this);
	}
}
