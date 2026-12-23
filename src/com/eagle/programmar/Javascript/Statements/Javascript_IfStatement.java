// Copyright Eagle Legacy Modernization, 2010-date
// Original author: Steven A. O'Hara, Jul 10, 2011

package com.eagle.programmar.Javascript.Statements;

import java.util.ArrayList;
import com.eagle.programmar.Javascript.Runtime.JsValues;
import com.eagle.programmar.Javascript.Runtime.JsRuntime;

import com.eagle.generate.EagleGenerator;
import com.eagle.interpret.EagleInterpreter;
import com.eagle.interpret.EagleRunnableWithResult;
import com.eagle.metrics.IfCondMetrics;
import com.eagle.programmar.Javascript.Javascript_Element;
import com.eagle.programmar.Javascript.Javascript_Expression;
import com.eagle.programmar.Javascript.Terminals.Javascript_Comment;
import com.eagle.programmar.Javascript.Terminals.Javascript_Keyword;
import com.eagle.tokens.SeparatedList;
import com.eagle.tokens.TokenList;
import com.eagle.tokens.TokenSequence;
import com.eagle.tokens.interfaces.AbstractExpression;
import com.eagle.tokens.interfaces.AbstractStatement;
import com.eagle.tokens.interfaces.AbstractType;
import com.eagle.tokens.interfaces.AbstractVariable;
import com.eagle.tokens.punctuation.PunctuationComma;
import com.eagle.tokens.punctuation.PunctuationLeftParen;
import com.eagle.tokens.punctuation.PunctuationRightParen;
import com.eagle.transform.EagleTransformableStatement;
import com.eagle.transform.EagleTransformer;
import com.eagle.programmar.Javascript.TypeScript.TypeScript_Generator;
import com.eagle.programmar.Javascript.Javascript_Statement;
import com.eagle.tokens.AbstractToken;
import com.eagle.programmar.Javascript.Expressions.Javascript_Parenthesized_Expression;

public class Javascript_IfStatement extends TokenSequence
		implements AbstractStatement, EagleRunnableWithResult,
		EagleTransformableStatement
{
	public @S(10) @DOC("js_if_else.asp") Javascript_Keyword IF = new Javascript_Keyword("if");
	public @S(20) PunctuationLeftParen leftParen;
	public @S(30) @NOSPACE SeparatedList<Javascript_Expression, PunctuationComma> conditions;
	public @S(40) @OPT TokenList<Javascript_Comment> comment1;
	public @S(50) @NOSPACE PunctuationRightParen rightParen;
	public @S(60) @OPT TokenList<Javascript_Comment> comments2;
	public @S(70) Javascript_Element thenStatement;
	public @S(80) @OPT TokenList<Javascript_Comment> comments3;
	public @S(90) @OPT Javascript_IfElseClause elseClause;

	private @SKIP ArrayList<IfCondMetrics> _metrics = null;

	public static class Javascript_IfElseClause extends TokenSequence
	{
		public @S(10) @NEWLINE Javascript_Keyword ELSE = new Javascript_Keyword("else");
		public @S(20) @OPT Javascript_Comment comment;
		public @S(30) Javascript_Element elseStatement;
	}

	@Override
	public Eagle_Statement_Result interpretStatement(EagleInterpreter interpreter)
	{
		Eagle_Statement_Result result = Eagle_Statement_Result.NORMAL;
		Javascript_Element todo = null;

		if (_metrics == null)
		{
			// Had to delay to make sure line number etc are all set
			_metrics = new ArrayList<IfCondMetrics>();
			_metrics.add(new IfCondMetrics(interpreter._metrics, IF));
			if (elseClause != null && elseClause.isPresent())
			{
				_metrics.add(new IfCondMetrics(interpreter._metrics, elseClause.ELSE));
			}
		}

		Javascript_Expression condition = conditions.first();
		boolean cond = JsValues.truthy(JsRuntime.of(interpreter).eval(condition));
		_metrics.get(0).completedIf(cond);
		if (cond)
		{
			todo = thenStatement;
		}
		else
		{
			// Check for 'else'
			if (elseClause != null && elseClause.isPresent())
			{
				_metrics.get(1).completedIf(true);
				todo = elseClause.elseStatement;
			}
		}

		if (todo != null)
		{
			result = interpreter.tryToInterpret(todo);
		}

		return result;
	}

	@Override
	public AbstractStatement transformStatement(EagleTransformer transformer,
			EagleGenerator<AbstractStatement, AbstractExpression, AbstractVariable, AbstractType> generator)
	{
		AbstractExpression cond = transformer.transformExpression(generator,
				conditions.first());
		AbstractStatement thenPart = Javascript_StatementBlock.collectStatements(
				transformer, generator, thenStatement.statement);

		AbstractStatement elsePart = null;
		if (elseClause != null && elseClause.isPresent())
		{
			elsePart = Javascript_StatementBlock.collectStatements(transformer,
					generator, elseClause.elseStatement.statement);
		}

		return generator.newIfStatement1(cond, thenPart, elsePart, this);
	}

	// Added on the shane branch, Dec 2026: if and else, for the TypeScript_Generator
	public static Javascript_Statement generateIfElseOne(Javascript_Expression cond,
			Javascript_Statement thenStmt, Javascript_Statement elseStmt, AbstractToken source)
	{
		Javascript_IfStatement ifStmt = new Javascript_IfStatement();
		ifStmt.leftParen = new PunctuationLeftParen();
		ifStmt.rightParen = new PunctuationRightParen();

		// Remove redundant parens
		ifStmt.conditions = new SeparatedList<Javascript_Expression, PunctuationComma>();
		ifStmt.conditions.addPrimaryElement(Javascript_Parenthesized_Expression.removeParentheses(cond));

		ifStmt.thenStatement = Javascript_Element.generateElement(thenStmt);

		if (elseStmt != null)
		{
			ifStmt.elseClause = new Javascript_IfElseClause();
			ifStmt.elseClause.setPresent(true);
			ifStmt.elseClause.elseStatement = Javascript_Element.generateElement(elseStmt);
		}

		ifStmt.setTransformationSource(source);
		return TypeScript_Generator.wrapStatement(ifStmt);
	}

	public static Javascript_Statement generateIfElseMany(Javascript_Expression cond,
			ArrayList<Javascript_Statement> thenStatements,
			ArrayList<Javascript_Statement> elseStatements, AbstractToken source)
	{
		Javascript_Statement thenBlock = Javascript_StatementBlock.generateBlock(thenStatements, source);

		Javascript_Statement elseBlock = null;
		if (elseStatements != null && elseStatements.size() > 0)
		{
			elseBlock = Javascript_StatementBlock.generateBlock(elseStatements, source);
		}

		return generateIfElseOne(cond, thenBlock, elseBlock, source);
	}

	public static Javascript_Statement generateIfElseIfMany(Javascript_Expression cond,
			ArrayList<Javascript_Statement> ifTrue, ArrayList<Javascript_Expression> elseIfConds,
			ArrayList<ArrayList<Javascript_Statement>> elseIfParts,
			ArrayList<Javascript_Statement> ifFalse, AbstractToken source)
	{
		Javascript_Statement thenBlock;
		Javascript_Statement currElse = null;
		if (ifFalse != null)
		{
			currElse = Javascript_StatementBlock.generateBlock(ifFalse, source);
		}

		// Work from the bottom (last else) up to the top (first condition)
		if (elseIfConds != null)
		{
			int countElIfs = elseIfConds.size();
			for (int i = countElIfs-1; i >= 0; i--)
			{
				Javascript_Expression currCond = elseIfConds.get(i);
				ArrayList<Javascript_Statement> currThen = elseIfParts.get(i);
				thenBlock = Javascript_StatementBlock.generateBlock(currThen, source);
				currElse = generateIfElseOne(currCond, thenBlock, currElse, source);
			}
		}

		thenBlock = Javascript_StatementBlock.generateBlock(ifTrue, source);
		return generateIfElseOne(cond, thenBlock, currElse, source);
	}
}
