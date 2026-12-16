// Copyright Eagle Legacy Modernization LLC, 2010-date
// Original author: Steven A. O'Hara, Jul 29, 2024

package com.eagle.programmar.Bash.Commands;

import java.util.ArrayList;

import com.eagle.generate.AssignmentEnum;
import com.eagle.generate.EagleGenerator;
import com.eagle.generate.SubscriptEnum;
import com.eagle.interpret.EagleInterpreter;
import com.eagle.interpret.EagleRunnableWithResult;
import com.eagle.programmar.Bash.Bash_Expression;
import com.eagle.programmar.Bash.Bash_Program;
import com.eagle.programmar.Bash.Commands.Bash_Function.Bash_Function_Explicit;
import com.eagle.programmar.Bash.Terminals.Bash_Keyword;
import com.eagle.tokens.AbstractToken;
import com.eagle.tokens.TokenSequence;
import com.eagle.tokens.interfaces.AbstractExpression;
import com.eagle.tokens.interfaces.AbstractStatement;
import com.eagle.tokens.interfaces.AbstractType;
import com.eagle.tokens.interfaces.AbstractVariable;
import com.eagle.transform.EagleTransformableStatementList;
import com.eagle.transform.EagleTransformer;

public class Bash_ReturnCommand extends TokenSequence
		implements EagleRunnableWithResult, AbstractStatement, EagleTransformableStatementList
{
	public @S(10) @DOC("#index-return") Bash_Keyword RETURN = new Bash_Keyword("return");
	public @S(20) @OPT Bash_Expression expr;

	@Override
	public Eagle_Statement_Result interpretStatement(EagleInterpreter interpreter)
	{
		Bash_Function_Explicit func = (Bash_Function_Explicit) interpreter.getCurrentFunction();
		if (func != null)
		{
			int code = interpreter.getIntValue(expr);
			func._exitStatus = code;
		}
		return Eagle_Statement_Result.RETURN;
	}

	// Set the exit status, then return what 'echo' wrote
	public static ArrayList<AbstractStatement> transformReturn(
			EagleGenerator<AbstractStatement, AbstractExpression, AbstractVariable, AbstractType> generator,
			AbstractExpression code, AbstractToken source)
	{
		if (code == null)
		{
			code = generator.newNumberExpression("0", source);
		}
		ArrayList<AbstractStatement> stmts = new ArrayList<AbstractStatement>();
		AbstractExpression asgExpr = generator.newAssignmentExpression(Bash_Program.EXIT_STATUS,
				SubscriptEnum.FIRST_IS_ZERO, null, AssignmentEnum.EQUALS, code, source);
		stmts.add(generator.newExpressionStatement(asgExpr, source));
		AbstractExpression output = generator.newVariableExpression(Bash_Program.STDOUT,
				SubscriptEnum.FIRST_IS_ZERO, null, source);
		stmts.add(generator.newReturnStatement(output, source));
		return stmts;
	}

	@Override
	public ArrayList<AbstractStatement> transformStatement(EagleTransformer transformer,
			EagleGenerator<AbstractStatement, AbstractExpression, AbstractVariable, AbstractType> generator)
	{
		AbstractExpression code = null;
		if (expr != null && expr.isPresent())
		{
			code = transformer.transformExpression(generator, expr);
		}
		return transformReturn(generator, code, this);
	}
}
