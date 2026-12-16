// Copyright Eagle Legacy Modernization LLC, 2010-date
// Original author: Steven A. O'Hara, Jul 8, 2022

package com.eagle.programmar.Go.Statements;

import java.util.ArrayList;

import com.eagle.generate.EagleGenerator;
import com.eagle.interpret.EagleInterpreter;
import com.eagle.interpret.EagleRunnableWithResult;
import com.eagle.math.EagleValue;
import com.eagle.programmar.Go.Go_Statement;
import com.eagle.programmar.Go.Go_Syntax;
import com.eagle.programmar.Go.Terminals.Go_EOLN;
import com.eagle.scope.EagleScope;
import com.eagle.tokens.AbstractToken;
import com.eagle.tokens.TokenList;
import com.eagle.tokens.TokenSequence;
import com.eagle.tokens.interfaces.AbstractExpression;
import com.eagle.tokens.interfaces.AbstractStatement;
import com.eagle.tokens.interfaces.AbstractType;
import com.eagle.tokens.interfaces.AbstractVariable;
import com.eagle.tokens.punctuation.PunctuationLeftBrace;
import com.eagle.tokens.punctuation.PunctuationRightBrace;
import com.eagle.transform.EagleTransformableStatement;
import com.eagle.transform.EagleTransformer;

public class Go_BlockStatement extends TokenSequence
		implements EagleRunnableWithResult, AbstractStatement,
		EagleTransformableStatement
{
	public @S(10) PunctuationLeftBrace leftBrace;
	public @S(20) @OPT Go_EOLN eoln1;
	public @S(30) @OPT TokenList<Go_Statement> statements;
	public @S(40) PunctuationRightBrace rightBrace;
	public @S(50) @OPT Go_EOLN eoln2;

	@Override
	public Eagle_Statement_Result interpretStatement(EagleInterpreter interpreter)
	{
		// Changed on the shane branch, Dec 2026: a block is a scope, so x := 2 inside it is a new x
		EagleScope block = enterBlock(interpreter, this);
		Eagle_Statement_Result result = Eagle_Statement_Result.NORMAL;
		for (Go_Statement stmt : statements._elements)
		{
			result = interpreter.tryToInterpret(stmt);
			if (result != Eagle_Statement_Result.NORMAL) break;
		}
		leaveBlock(interpreter, block);
		return result;
	}

	// Added on the shane branch, Dec 2026: a new scope for one run of a block (or a for statement).
	// It is named after the enclosing function, as the metrics expect of every local variable.
	public static EagleScope enterBlock(EagleInterpreter interpreter, AbstractToken token)
	{
		AbstractToken owner = token;
		for (AbstractToken parent = token; parent != null; parent = parent.getParent())
		{
			if (parent instanceof Go_Function)
			{
				owner = parent;
				break;
			}
		}
		EagleScope block = new Go_BlockScope(owner, interpreter._symbolTable.getScope());
		interpreter._symbolTable.enterScope(block);
		return block;
	}

	public static void leaveBlock(EagleInterpreter interpreter, EagleScope block)
	{
		interpreter._symbolTable.leaveScope(block);
	}

	public static class Go_BlockScope extends EagleScope
	{
		public EagleScope _outer;

		public Go_BlockScope(AbstractToken owner, EagleScope outer)
		{
			super(owner, Go_Syntax.IS_CASE_SENSITIVE);
			_outer = outer;
		}
	}

	// x = 1 for an x never declared is not Go, but the generated statement tests rely on it:
	// x then belongs to the function, not to the block it was first assigned in
	public static void setUndeclared(EagleInterpreter interpreter, AbstractToken token, String name, EagleValue val)
	{
		EagleScope current = interpreter._symbolTable.getScope();
		EagleScope outer = current;
		while (outer instanceof Go_BlockScope)
		{
			outer = ((Go_BlockScope) outer)._outer;
		}
		interpreter._symbolTable.setScope(outer);
		interpreter.setSymbol(token, name, val);
		interpreter._symbolTable.setScope(current);
	}

	@Override
	public AbstractStatement transformStatement(EagleTransformer transformer,
			EagleGenerator<AbstractStatement, AbstractExpression, AbstractVariable, AbstractType> generator)
	{
		ArrayList<AbstractStatement> result = new ArrayList<AbstractStatement>();
		for (Go_Statement statement : statements._elements)
		{
			ArrayList<AbstractStatement> stmts = transformer.transformStatement(generator, statement.getWhich());
			if (stmts != null)
			{
				for (AbstractStatement stmt : stmts)
				{
					result.add(stmt);
				}
			}
		}

		return generator.newBlockStatement(result, this);
	}

	public static ArrayList<AbstractStatement> collectStatements(EagleTransformer transformer,
			EagleGenerator<AbstractStatement, AbstractExpression, AbstractVariable, AbstractType> generator, Go_Statement statement)
	{
		// Lots of extra work here to avoid duplicated braces; {{stmts}} is not nice.
		ArrayList<AbstractStatement> newStmts;
		if (statement.getWhich() instanceof Go_BlockStatement)
		{
			Go_BlockStatement block = (Go_BlockStatement) statement.getWhich();
			newStmts = new ArrayList<AbstractStatement>();
			for (Go_Statement blockStmt : block.statements._elements)
			{
				ArrayList<AbstractStatement> oneStmt = transformer.transformStatement(generator, blockStmt.getWhich());
				if (oneStmt != null)
				{
					for (AbstractStatement newStmt : oneStmt)
					{
						newStmts.add(newStmt);
					}
				}
			}
		}
		else
		{
			// Rare case I think, def fn = stmt, with no braces
			newStmts = transformer.transformStatement(generator, statement.getWhich());
		}
		return newStmts;
	}
}
