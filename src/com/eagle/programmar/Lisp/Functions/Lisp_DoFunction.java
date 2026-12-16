// Copyright Eagle Legacy Modernization, 2010-date
// Original author: Steven A. O'Hara, Jul 28, 2024

package com.eagle.programmar.Lisp.Functions;

import java.util.ArrayList;

import com.eagle.generate.AssignmentEnum;
import com.eagle.generate.EagleGenerator;
import com.eagle.generate.SubscriptEnum;
import com.eagle.interpret.EagleInterpreter;
import com.eagle.interpret.EagleRunnableWithResult;
import com.eagle.math.EagleValue;
import com.eagle.metrics.ForLoopMetric;
import com.eagle.metrics.ForLoopMetrics;
import com.eagle.programmar.Lisp.Lisp_Expression;
import com.eagle.programmar.Lisp.Lisp_Transform;
import com.eagle.programmar.Lisp.Symbols.Lisp_Variable_Definition;
import com.eagle.programmar.Lisp.Terminals.Lisp_Keyword;
import com.eagle.tokens.PrimaryOperator;
import com.eagle.tokens.TokenList;
import com.eagle.tokens.TokenSequence;
import com.eagle.tokens.interfaces.AbstractExpression;
import com.eagle.tokens.interfaces.AbstractStatement;
import com.eagle.tokens.interfaces.AbstractType;
import com.eagle.tokens.interfaces.AbstractVariable;
import com.eagle.tokens.punctuation.PunctuationLeftParen;
import com.eagle.tokens.punctuation.PunctuationRightParen;
import com.eagle.transform.EagleTransformableStatementList;
import com.eagle.transform.EagleTransformer;

public class Lisp_DoFunction extends PrimaryOperator
		implements AbstractStatement, EagleRunnableWithResult, EagleTransformableStatementList
{
	public @S(10) PunctuationLeftParen leftParen1;
	public @S(20) @DOC("s_do.htm") Lisp_Keyword DO = new Lisp_Keyword("do");
	public @S(30) PunctuationLeftParen leftParen2;
	public @S(40) @OPT Lisp_DoVariables variables;
	public @S(50) PunctuationRightParen rightParen2;
	public @S(60) PunctuationLeftParen leftParen3;
	public @S(70) Lisp_Expression terminateCondition;
	public @S(80) PunctuationRightParen rightParen3;
	public @S(90) TokenList<Lisp_Expression> actions;
	public @S(100) PunctuationRightParen rightParen1;

	public static class Lisp_DoVariables extends TokenSequence
	{
		public @S(10) PunctuationLeftParen leftParen;
		public @S(20) Lisp_Variable_Definition var;
		public @S(30) Lisp_Expression initialValue;
		public @S(40) @OPT Lisp_Expression increment;
		public @S(50) PunctuationRightParen rightParen;
	}

	private @SKIP ForLoopMetrics _metrics = null;

	@Override
	public Eagle_Statement_Result interpretStatement(EagleInterpreter interpreter)
	{
		if (_metrics == null)
		{
			_metrics = new ForLoopMetrics(interpreter._metrics, DO);
		}
		ForLoopMetric metric = new ForLoopMetric();

		EagleValue val = null;
		if (variables != null && variables.isPresent())
		{
			val = interpreter.getEagleValue(variables.initialValue);
			interpreter.setSymbol(variables.var, variables.var.getValue(), val);
		}

		Eagle_Statement_Result result = Eagle_Statement_Result.NORMAL;
		while (true)
		{
			boolean done = interpreter.getBoolValue(terminateCondition);
			if (done) break;

			metric.iterate();

			for (Lisp_Expression action : actions._elements)
			{
				result = interpreter.tryToInterpret(action);

				if (result == Eagle_Statement_Result.RETURN)
				{
					metric.broke();
				}

				if (result != Eagle_Statement_Result.NORMAL) break;
			}
			if (result != Eagle_Statement_Result.NORMAL) break;

			if (variables.initialValue != null && variables.increment != null)
			{
				val = interpreter.getEagleValue(variables.increment);
				interpreter.setSymbol(variables.increment, variables.var.getValue(), val);
			}
		}

		boolean backwards = false; // TODO -- this might be true in some cases
		_metrics.completedLoop(metric, backwards);

		if (variables != null && variables.var != null)
		{
			interpreter.removeSymbol(variables.var.getValue());
		}

		return Eagle_Statement_Result.NORMAL;
	}

	// (DO ((var init step)) (end-test) actions) is
	// var = init; while (!end-test) { actions; var = step; }
	@Override
	public ArrayList<AbstractStatement> transformStatement(EagleTransformer transformer,
			EagleGenerator<AbstractStatement, AbstractExpression, AbstractVariable, AbstractType> generator)
	{
		ArrayList<AbstractStatement> stmts = new ArrayList<AbstractStatement>();
		boolean hasVariable = variables != null && variables.isPresent();
		if (hasVariable)
		{
			AbstractExpression initExpr = transformer.transformExpression(generator, variables.initialValue);
			AbstractExpression asgExpr = generator.newAssignmentExpression(variables.var.getValue(),
					SubscriptEnum.FIRST_IS_ZERO, null, AssignmentEnum.EQUALS, initExpr, variables);
			stmts.add(generator.newExpressionStatement(asgExpr, variables));
		}

		AbstractExpression endTest = transformer.transformExpression(generator, terminateCondition);
		AbstractExpression whileCond = generator.newLogicalNotExpression(
				generator.newParenthesizedExpression(endTest, terminateCondition), terminateCondition);

		ArrayList<AbstractStatement> whileTrue = Lisp_Transform.transformBody(transformer, generator,
				actions, false);
		if (hasVariable && variables.increment != null && variables.increment.isPresent())
		{
			AbstractExpression stepExpr = transformer.transformExpression(generator, variables.increment);
			AbstractExpression asgExpr = generator.newAssignmentExpression(variables.var.getValue(),
					SubscriptEnum.FIRST_IS_ZERO, null, AssignmentEnum.EQUALS, stepExpr, variables.increment);
			whileTrue.add(generator.newExpressionStatement(asgExpr, variables.increment));
		}

		stmts.add(generator.newWhileStatement(whileCond, whileTrue, this));
		return stmts;
	}
}
