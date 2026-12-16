// Copyright Eagle Legacy Modernization LLC, 2010-date
// Original author: Steven A. O'Hara, Mar 31, 2024

package com.eagle.programmar.Bash.Expressions;

import com.eagle.generate.EagleGenerator;
import com.eagle.generate.TypeEnum;
import com.eagle.interpret.EagleInterpreter;
import com.eagle.interpret.EagleRunnable;
import com.eagle.programmar.Bash.Bash_Element;
import com.eagle.programmar.Bash.Commands.Bash_FunctionCall;
import com.eagle.programmar.Bash.Terminals.Bash_Punctuation;
import com.eagle.tokens.AbstractToken;
import com.eagle.tokens.PrimaryOperator;
import com.eagle.tokens.interfaces.AbstractExpression;
import com.eagle.tokens.interfaces.AbstractStatement;
import com.eagle.tokens.interfaces.AbstractType;
import com.eagle.tokens.interfaces.AbstractVariable;
import com.eagle.tokens.punctuation.PunctuationLeftParen;
import com.eagle.tokens.punctuation.PunctuationRightParen;
import com.eagle.transform.EagleTransformableExpression;
import com.eagle.transform.EagleTransformer;

public class Bash_Evaluate1 extends PrimaryOperator implements EagleRunnable, EagleTransformableExpression
{
	public @S(10) Bash_Punctuation dollar = new Bash_Punctuation("$");
	public @S(20) PunctuationLeftParen leftParen;
	public @S(30) Bash_Element stmt;
	public @S(40) PunctuationRightParen rightParen;

	@Override
	public void interpret(EagleInterpreter interpreter)
	{
		interpreter.tryToInterpret(stmt.element);
	}

	// $(fn args) captures what the function wrote; Bash drops the trailing newline
	@Override
	public AbstractExpression transformExpression(EagleTransformer transformer,
			EagleGenerator<AbstractStatement, AbstractExpression, AbstractVariable, AbstractType> generator)
	{
		AbstractToken which = stmt.element.getWhich();
		if (!(which instanceof Bash_FunctionCall))
		{
			throw new RuntimeException("Unable to capture the output of " + which);
		}
		AbstractExpression call = ((Bash_FunctionCall) which).transformCall(transformer, generator);
		AbstractExpression trimmed = generator.newTrimFunction(call, this);
		return generator.newStringFunction(TypeEnum.STRING, trimmed, this);
	}
}
