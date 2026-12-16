// Copyright Eagle Legacy Modernization, LLC, 2010-date
// Original author: Steven A. O'Hara, Jul 15, 2022

package com.eagle.programmar.Bash.Commands;

import com.eagle.generate.AssignmentEnum;
import com.eagle.generate.EagleGenerator;
import com.eagle.generate.SubscriptEnum;
import com.eagle.generate.TypeEnum;
import com.eagle.interpret.EagleInterpreter;
import com.eagle.interpret.EagleRunnable;
import com.eagle.math.EagleValue;
import com.eagle.programmar.Bash.Bash_Expression;
import com.eagle.programmar.Bash.Bash_Program;
import com.eagle.programmar.Bash.Bash_Variable;
import com.eagle.programmar.Bash.Terminals.Bash_Filename;
import com.eagle.programmar.Bash.Terminals.Bash_Keyword;
import com.eagle.programmar.Bash.Terminals.Bash_Number;
import com.eagle.programmar.Bash.Terminals.Bash_PunctuationChoice;
import com.eagle.tokens.AbstractToken;
import com.eagle.tokens.TokenChooser;
import com.eagle.tokens.TokenSequence;
import com.eagle.tokens.interfaces.AbstractExpression;
import com.eagle.tokens.interfaces.AbstractStatement;
import com.eagle.tokens.interfaces.AbstractType;
import com.eagle.tokens.interfaces.AbstractVariable;
import com.eagle.transform.EagleTransformableStatement;
import com.eagle.transform.EagleTransformer;

public class Bash_Assignment extends TokenSequence
		implements EagleRunnable, AbstractStatement, EagleTransformableStatement
{
	public @S(10) @OPT Bash_Keyword LOCAL = new Bash_Keyword("local");
	public @S(20) @DOC("#Shell-Arithmetic") @OPT Bash_Keyword LET = new Bash_Keyword("let");
	public @S(30) Bash_Variable variable;
	public @S(40) Bash_PunctuationChoice equals = new Bash_PunctuationChoice("=", "+=", "-=");
	public @S(50) @OPT Bash_AssignWhat what;

	// name=$1 at the start of a function, which names the parameter instead
	public @SKIP boolean _isParameter = false;

	public static class Bash_AssignWhat extends TokenChooser
	{
		public @CHOICE Bash_Expression XXvalue;
		public @LAST Bash_Filename XXfname;
	}

	@Override
	public void interpret(EagleInterpreter interpreter)
	{
		if (!(what.getWhich() instanceof Bash_Expression))
		{
			throw new RuntimeException("Unexpected assignment variable: " + what.getWhich());
		}
		Bash_Expression expr = (Bash_Expression) what.getWhich();

		switch (equals.getValue())
		{
		case "=":
			EagleValue val = interpreter.getEagleValue(expr);
			interpreter.setSymbol(variable, variable.id.getValue(), val);
			break;
		default:
			throw new RuntimeException("Unexpected assignment operator: " + equals.getValue());
		}
	}

	// Shared with 'export': a Bash word is a string, so x=0 stores "0" when x holds strings
	public static AbstractStatement transformAssignment(EagleTransformer transformer,
			EagleGenerator<AbstractStatement, AbstractExpression, AbstractVariable, AbstractType> generator,
			Bash_Variable variable, Bash_Expression expr, AbstractToken source)
	{
		String name = variable.id.getValue();
		if (Bash_Program.isTrueOrFalse(name))
		{
			return null; // Sorry, cannot redefine true or false
		}

		AbstractExpression value;
		TypeEnum varType = Bash_Program.findVariableType(transformer, source, name);
		if (varType == TypeEnum.STRING && expr.getWhich() instanceof Bash_Number)
		{
			value = generator.newLiteralExpression(((Bash_Number) expr.getWhich()).getValue(), expr);
		}
		else
		{
			value = transformer.transformExpression(generator, expr);
		}

		AbstractExpression asgExpr = generator.newAssignmentExpression(Bash_Program.targetName(name),
				SubscriptEnum.FIRST_IS_ZERO, null, AssignmentEnum.EQUALS, value, source);
		return generator.newExpressionStatement(asgExpr, source);
	}

	@Override
	public AbstractStatement transformStatement(EagleTransformer transformer,
			EagleGenerator<AbstractStatement, AbstractExpression, AbstractVariable, AbstractType> generator)
	{
		if (_isParameter)
		{
			return null;
		}
		if (!(what.getWhich() instanceof Bash_Expression))
		{
			throw new RuntimeException("Unexpected assignment variable: " + what.getWhich());
		}
		if (!equals.getValue().equals("="))
		{
			throw new RuntimeException("Unexpected assignment operator: " + equals.getValue());
		}
		return transformAssignment(transformer, generator, variable, (Bash_Expression) what.getWhich(), this);
	}
}
