// Copyright Eagle Legacy Modernization, LLC, 2010-date
// Original author: Steven A. O'Hara, Dec 1, 2014

package com.eagle.programmar.Bash;

import java.util.ArrayList;
import java.util.Collection;

import com.eagle.core.AbstractLanguage;
import com.eagle.generate.EagleGenerator;
import com.eagle.generate.StaticEnum;
import com.eagle.generate.TypeEnum;
import com.eagle.interpret.EagleInterpreter;
import com.eagle.interpret.EagleRunnable;
import com.eagle.metrics.AssignMetrics;
import com.eagle.programmar.Bash.Commands.Bash_Function;
import com.eagle.programmar.Bash.Commands.Bash_Function.Bash_Function_Explicit;
import com.eagle.tokens.AbstractToken;
import com.eagle.tokens.TokenList;
import com.eagle.tokens.interfaces.AbstractExpression;
import com.eagle.tokens.interfaces.AbstractStatement;
import com.eagle.tokens.interfaces.AbstractType;
import com.eagle.tokens.interfaces.AbstractVariable;
import com.eagle.transform.EagleTransformableFunction;
import com.eagle.transform.EagleTransformableProgram;
import com.eagle.transform.EagleTransformer;

public class Bash_Program extends AbstractLanguage
		implements EagleRunnable, EagleTransformableProgram
{
	public static final String BASH = "Bash";

	public Bash_Program()
	{
		super(BASH, new Bash_Syntax());
	}

	@Override
	public String getDocRoot()
	{
		return "https://www.gnu.org/savannah-checkouts/gnu/bash/manual/bash.html";
	}

	public @S(10) TokenList<Bash_Element> statements;

	@Override
	public void interpret(EagleInterpreter interpreter)
	{
		// First pass, just collect all the FUNCTION definitions
		for (Bash_Element stmt : statements._elements)
		{
			AbstractToken which = stmt.element.getWhich();
			if (which instanceof Bash_Function)
			{
				Bash_Function fn = (Bash_Function) which;
				if (fn.getWhich() instanceof Bash_Function_Explicit)
				{
					Bash_Function_Explicit func = (Bash_Function_Explicit) fn.getWhich();
					interpreter.addFunction(func.id.getValue(), func);
				}
			}
		}

		// Second pass, execute the program
		for (Bash_Element stmt : statements._elements)
		{
			interpreter.tryToInterpret(stmt.element);
		}
	}

	// Bash also records $1, $2 and $? as variables; true and false cannot be names elsewhere
	public static boolean isDeclaredVariable(String name)
	{
		if (name.equals("true") || name.equals("false")) return false;
		return Character.isLetter(name.charAt(0)) || name.charAt(0) == '_';
	}

	@Override
	public AbstractLanguage transformProgram(EagleTransformer transformer,
			EagleGenerator<AbstractStatement, AbstractExpression, AbstractVariable, AbstractType> generator)
	{
		// First pass, transform all the Function definitions
		for (Bash_Element stmt : statements._elements)
		{
			AbstractToken which = stmt.element.getWhich();
			if (which instanceof Bash_Function)
			{
				AbstractToken fn = ((Bash_Function) which).getWhich();
				if (fn instanceof EagleTransformableFunction)
				{
					((EagleTransformableFunction) fn).transformFunction(transformer, generator);
				}
			}
		}

		// Are there any global variables we need to declare?
		String scopeStr = this._currentLine + "-" + this._endLine;
		ArrayList<AssignMetrics> asgMetrics = transformer._metrics.findVarsInScope(scopeStr);
		for (AssignMetrics met : asgMetrics)
		{
			String name = met._symbolName;
			TypeEnum typE = met.uniqueType();
			if (typE != TypeEnum.VOID && isDeclaredVariable(name) && !generator.isKnownConstant(name))
			{
				AbstractType abstrType = generator.transformType(typE, null, this);
				AbstractStatement dataStmt = generator.newDataDeclaration(StaticEnum.NONE, name,
						null, abstrType, null, this);
				generator.addStatement(dataStmt, this);
			}
		}

		// Second pass, transform all the data and logic
		for (Bash_Element stmt : statements._elements)
		{
			AbstractToken which = stmt.element.getWhich();
			if (!(which instanceof Bash_Function))
			{
				Collection<AbstractStatement> newStmts = transformer.transformStatement(generator, which);
				if (newStmts != null)
				{
					for (AbstractStatement newStmt : newStmts)
					{
						generator.addStatement(newStmt, stmt);
					}
				}
			}
		}

		return generator.getTransformedProgram();
	}
}
