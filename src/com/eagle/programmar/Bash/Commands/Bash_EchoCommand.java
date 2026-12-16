// Copyright Eagle Legacy Modernization LLC, 2010-date
// Original author: Steven A. O'Hara, Jul 18, 2022

package com.eagle.programmar.Bash.Commands;

import java.util.ArrayList;

import com.eagle.generate.AssignmentEnum;
import com.eagle.generate.EagleGenerator;
import com.eagle.generate.SubscriptEnum;
import com.eagle.generate.TypeEnum;
import com.eagle.interpret.EagleInterpreter;
import com.eagle.interpret.EagleRunnable;
import com.eagle.metrics.ArgumentsMetrics;
import com.eagle.programmar.Bash.Bash_Expression;
import com.eagle.programmar.Bash.Bash_Program;
import com.eagle.programmar.Bash.Commands.Bash_Function.Bash_Function_Explicit;
import com.eagle.programmar.Bash.Terminals.Bash_Argument;
import com.eagle.programmar.Bash.Terminals.Bash_Keyword;
import com.eagle.programmar.Bash.Terminals.Bash_Literal;
import com.eagle.programmar.Bash.Terminals.Bash_LiteralExpression;
import com.eagle.tokens.AbstractToken;
import com.eagle.tokens.TokenChooser;
import com.eagle.tokens.TokenList;
import com.eagle.tokens.TokenSequence;
import com.eagle.tokens.interfaces.AbstractExpression;
import com.eagle.tokens.interfaces.AbstractStatement;
import com.eagle.tokens.interfaces.AbstractType;
import com.eagle.tokens.interfaces.AbstractVariable;
import com.eagle.transform.EagleTransformableStatement;
import com.eagle.transform.EagleTransformer;

public class Bash_EchoCommand extends TokenSequence
		implements EagleRunnable, AbstractStatement, EagleTransformableStatement
{
	public @S(10) @DOC("#index-echo") Bash_Keyword ECHO = new Bash_Keyword("echo");
	public @S(20) @OPT TokenList<Bash_EchoOption> options;
	public @S(30) @OPT Bash_EchoWhat what;

	public static class Bash_EchoWhat extends TokenChooser
	{
		public @FIRST Bash_Expression XXexpr;
		public @CHOICE Bash_Argument XXargument;
	}
	
	public static class Bash_EchoOption extends TokenChooser
	{
		public @CHOICE Bash_Keyword XXopt = new Bash_Keyword("-n");
	}

	@Override
	public void interpret(EagleInterpreter interpreter)
	{
		ArgumentsMetrics metrics = null;
		String fmt;
		AbstractToken which = what.getWhich();
		if (which instanceof Bash_Expression)
		{
			Bash_Expression expr = (Bash_Expression) which;
			fmt = interpreter.getStrValue(expr);
			if (expr.getWhich() instanceof Bash_Literal && ((Bash_Literal) expr.getWhich()).getValue().startsWith("'"))
			{
				fmt = "'" + fmt + "'"; // No variables inside single quotes
			}
		}
		else if (which instanceof Bash_Argument)
		{
			Bash_Argument arg = (Bash_Argument) which;
			fmt = arg.getValue();
		}
		else
		{
			throw new RuntimeException("Unexpected echo value: " + which);
		}
		String value = Bash_LiteralExpression.interpret(interpreter, fmt, metrics);

		// if we are in a Function, it goes into a string and does not get printed
		Bash_Function_Explicit func = (Bash_Function_Explicit) interpreter.getCurrentFunction();
		if (func == null)
		{
			if (hasNewLine())
			{
				System.out.println(value);
			}
			else
			{
				System.out.print(value);
			}
		}
		else
		{
			if (func._echoOutputs == null)
			{
				func._echoOutputs = value;
			}
			else
			{
				func._echoOutputs += "\n" + value;
			}
		}
	}

	private boolean hasNewLine()
	{
		if (options != null)
		{
			for (Bash_EchoOption opt : options._elements)
			{
				if (opt.getWhich() instanceof Bash_Keyword)
				{
					Bash_Keyword kw = (Bash_Keyword) opt.getWhich();
					if (kw.getValue().equals("-n"))
					{
						return false;
					}
				}
			}
		}
		return true;
	}

	@Override
	public AbstractStatement transformStatement(EagleTransformer transformer,
			EagleGenerator<AbstractStatement, AbstractExpression, AbstractVariable, AbstractType> generator)
	{
		AbstractExpression line;
		if (what == null || !what.isPresent())
		{
			line = generator.newLiteralExpression("", this);
		}
		else if (what.getWhich() instanceof Bash_Expression)
		{
			line = transformer.transformExpression(generator, (Bash_Expression) what.getWhich());
		}
		else
		{
			throw new RuntimeException("Unexpected echo value: " + what.getWhich());
		}

		// In a function, the output goes to a string that $(...) can capture
		if (Bash_Function_Explicit.findFunction(this) != null)
		{
			ArrayList<AbstractExpression> pieces = new ArrayList<AbstractExpression>();
			pieces.add(generator.newVariableExpression(Bash_Program.STDOUT, SubscriptEnum.FIRST_IS_ZERO, null, this));
			pieces.add(line);
			if (hasNewLine())
			{
				pieces.add(generator.newLiteralExpression("\\n", this));
			}
			AbstractExpression output = generator.newConcatExpression(pieces, this);
			AbstractExpression asgExpr = generator.newAssignmentExpression(Bash_Program.STDOUT,
					SubscriptEnum.FIRST_IS_ZERO, null, AssignmentEnum.EQUALS, output, this);
			return generator.newExpressionStatement(asgExpr, this);
		}
		return generator.newPrintStatement1(line, TypeEnum.STRING, hasNewLine(), false, this);
	}
}
