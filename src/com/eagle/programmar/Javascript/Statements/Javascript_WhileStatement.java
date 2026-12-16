// Copyright Eagle Legacy Modernization, 2010-date
// Original author: Steven A. O'Hara, Jul 10, 2011

package com.eagle.programmar.Javascript.Statements;

import java.util.ArrayList;
import com.eagle.programmar.Javascript.Runtime.JsValues;
import com.eagle.programmar.Javascript.Runtime.JsRuntime;

import com.eagle.generate.EagleGenerator;
import com.eagle.interpret.EagleInterpreter;
import com.eagle.interpret.EagleRunnableWithResult;
import com.eagle.metrics.ForLoopMetric;
import com.eagle.metrics.ForLoopMetrics;
import com.eagle.programmar.Javascript.Javascript_Element;
import com.eagle.programmar.Javascript.Javascript_Expression;
import com.eagle.programmar.Javascript.Terminals.Javascript_Keyword;
import com.eagle.tokens.TokenSequence;
import com.eagle.tokens.interfaces.AbstractExpression;
import com.eagle.tokens.interfaces.AbstractStatement;
import com.eagle.tokens.interfaces.AbstractType;
import com.eagle.tokens.interfaces.AbstractVariable;
import com.eagle.tokens.punctuation.PunctuationLeftParen;
import com.eagle.tokens.punctuation.PunctuationRightParen;
import com.eagle.transform.EagleTransformableStatement;
import com.eagle.transform.EagleTransformer;
import com.eagle.programmar.Javascript.TypeScript.TypeScript_Generator;
import com.eagle.programmar.Javascript.Javascript_Statement;
import com.eagle.tokens.AbstractToken;
import com.eagle.programmar.Javascript.Expressions.Javascript_Parenthesized_Expression;

public class Javascript_WhileStatement extends TokenSequence
		implements AbstractStatement, EagleRunnableWithResult, EagleTransformableStatement
{
	public @S(10) @DOC("js_loop_while.asp") Javascript_Keyword WHILE = new Javascript_Keyword("while");
	public @S(20) PunctuationLeftParen leftParen;
	public @S(30) @NOSPACE Javascript_Expression condition;
	public @S(40) @NOSPACE PunctuationRightParen rightParen;
	public @S(50) Javascript_Element whileStatement;

	private @SKIP ForLoopMetrics _metrics = null;

	@Override
	public Eagle_Statement_Result interpretStatement(EagleInterpreter interpreter)
	{
		if (_metrics == null)
		{
			_metrics = new ForLoopMetrics(interpreter._metrics, WHILE);
		}
		ForLoopMetric metric = new ForLoopMetric();

		Eagle_Statement_Result result = Eagle_Statement_Result.NORMAL;
		while (true)
		{
			boolean keepGoing = JsValues.truthy(JsRuntime.of(interpreter).eval(condition));
			if (!keepGoing) break;

			metric.iterate();
			result = interpreter.tryToInterpret(whileStatement);
			if (result == Eagle_Statement_Result.BREAK)
			{
				metric.broke();
				result = Eagle_Statement_Result.NORMAL;
				break;
			}
			else if (result == Eagle_Statement_Result.CONTINUE)
			{
				metric.continued();
				result = Eagle_Statement_Result.NORMAL;
			}
			else if (result == Eagle_Statement_Result.RETURN)
			{
				break;
			}
		}

		_metrics.completedLoop(metric, false);
		return result;
	}

	@Override
	public AbstractStatement transformStatement(EagleTransformer transformer,
			EagleGenerator<AbstractStatement, AbstractExpression, AbstractVariable, AbstractType> generator)
	{
		AbstractExpression cond = transformer.transformExpression(generator, condition);
		ArrayList<AbstractStatement> action = transformer.transformStatement(generator,
				whileStatement.statement.getWhich());
		return generator.newWhileStatement(cond, action, this);
	}

	// Added on the shane branch, Dec 2026: while, for the TypeScript_Generator
	public static Javascript_Statement generateWhileOne(Javascript_Expression cond,
			Javascript_Statement action, AbstractToken source)
	{
		Javascript_WhileStatement whileStmt = new Javascript_WhileStatement();
		whileStmt.leftParen = new PunctuationLeftParen();
		whileStmt.condition = Javascript_Parenthesized_Expression.removeParentheses(cond);
		whileStmt.rightParen = new PunctuationRightParen();
		whileStmt.whileStatement = Javascript_Element.generateElement(action);
		whileStmt.setTransformationSource(source);
		return TypeScript_Generator.wrapStatement(whileStmt);
	}

	public static Javascript_Statement generateWhileMany(Javascript_Expression cond,
			ArrayList<Javascript_Statement> actions, AbstractToken source)
	{
		Javascript_Statement body = Javascript_StatementBlock.generateBlock(actions, source);
		return generateWhileOne(cond, body, source);
	}
}
