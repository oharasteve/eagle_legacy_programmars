// Copyright Eagle Legacy Modernization, 2010-date
// Original author: Steven A. O'Hara, Jul 10, 2011

package com.eagle.programmar.Javascript.Statements;

import com.eagle.generate.AssignmentEnum;
import com.eagle.interpret.EagleRunnableWithResult.Eagle_Statement_Result;
import com.eagle.programmar.Javascript.Javascript_Data;
import com.eagle.programmar.Javascript.Runtime.JsValues;
import com.eagle.programmar.Javascript.Runtime.JsRuntime;
import com.eagle.generate.EagleGenerator;
import com.eagle.generate.SubscriptEnum;
import com.eagle.interpret.EagleInterpreter;
import com.eagle.interpret.EagleRunnableWithResult;
import com.eagle.math.EagleValue;
import com.eagle.metrics.ForLoopMetric;
import com.eagle.metrics.ForLoopMetrics;
import com.eagle.programmar.Javascript.Javascript_Data.Javascript_More_Variables;
import com.eagle.programmar.Javascript.Javascript_Element;
import com.eagle.programmar.Javascript.Javascript_Expression;
import com.eagle.programmar.Javascript.Javascript_Type;
import com.eagle.programmar.Javascript.Javascript_Variable;
import com.eagle.programmar.Javascript.Expressions.Javascript_PostIncrementExpression;
import com.eagle.programmar.Javascript.Expressions.Javascript_PreIncrementExpression;
import com.eagle.programmar.Javascript.Expressions.Javascript_RelationalExpression;
import com.eagle.programmar.Javascript.Symbols.Javascript_Identifier_Reference;
import com.eagle.programmar.Javascript.Terminals.Javascript_Comment;
import com.eagle.programmar.Javascript.Terminals.Javascript_Keyword;
import com.eagle.programmar.Javascript.Terminals.Javascript_Punctuation;
import com.eagle.tokens.AbstractToken;
import com.eagle.tokens.TokenChooser;
import com.eagle.tokens.TokenList;
import com.eagle.tokens.TokenSequence;
import com.eagle.tokens.interfaces.AbstractExpression;
import com.eagle.tokens.interfaces.AbstractStatement;
import com.eagle.tokens.interfaces.AbstractType;
import com.eagle.tokens.interfaces.AbstractVariable;
import com.eagle.tokens.punctuation.PunctuationComma;
import com.eagle.tokens.punctuation.PunctuationLeftParen;
import com.eagle.tokens.punctuation.PunctuationRightParen;
import com.eagle.tokens.punctuation.PunctuationSemicolon;
import com.eagle.transform.EagleTransformableStatement;
import com.eagle.transform.EagleTransformer;
import com.eagle.programmar.Javascript.TypeScript.TypeScript_Generator;
import com.eagle.programmar.Javascript.Javascript_Statement;
import java.util.ArrayList;
import com.eagle.generate.TypeEnum;
import com.eagle.metrics.Operator2Metrics.Oper2Types;
import com.eagle.generate.IncrementEnum;
import com.eagle.generate.RelationalEnum;
import com.eagle.programmar.Javascript.Terminals.Javascript_KeywordChoice;
import com.eagle.programmar.Javascript.Expressions.Javascript_AssignmentExpression;
import com.eagle.programmar.Javascript.Expressions.Javascript_VariableExpression;

public class Javascript_ForStatement extends TokenSequence
		implements EagleRunnableWithResult, AbstractStatement, EagleTransformableStatement
{
	public @S(10) @DOC("js_loop_for.asp") Javascript_Keyword FOR = new Javascript_Keyword("for");
	public @S(20) PunctuationLeftParen leftParen;
	public @S(30) @NOSPACE Javascript_ForLoopStatement forLoop;
	public @S(40) @NOSPACE PunctuationRightParen rightParen;
	public @S(50) @OPT TokenList<Javascript_Comment> comments;
	public @S(60) Javascript_Element action;

	private @SKIP ForLoopMetrics _metrics = null;

	public static class Javascript_ForLoopStatement extends TokenSequence
	{
		public @S(10) @OPT Javascript_ForLoopVariable loopVar;
		public @S(20) @OPT Javascript_Punctuation equals = new Javascript_Punctuation("=");
		public @S(30) @OPT Javascript_Expression initialize;
		public @S(40) @OPT TokenList<Javascript_More_Variables> moreVariables;
		public @S(50) @NOSPACE PunctuationSemicolon semicolon1;
		public @S(60) @OPT Javascript_Expression terminateCondition;
		public @S(70) @NOSPACE PunctuationSemicolon semicolon2;
		public @S(80) @OPT Javascript_Expression increment;
		public @S(90) @OPT PunctuationComma comma;
		public @S(100) @OPT Javascript_Expression extraIncrement;

		public static class Javascript_ForLoopVariable extends TokenChooser
		{
			public @FIRST Javascript_ForLoopVariableWithType XXwithType;
			public @CHOICE Javascript_ForLoopVariableNoType XXnoType;
		}
	}

	public static class Javascript_ForLoopVariableWithType extends TokenSequence
	{
		public @S(10) Javascript_Type varType;
		public @S(20) Javascript_Variable forVar;
	}

	public static class Javascript_ForLoopVariableNoType extends TokenSequence
	{
		public @S(10) Javascript_Variable forVar;
	}

	private static boolean guessDirection(Javascript_Expression testExpr, Javascript_Expression incrExpr)
	{
		AbstractToken which1 = incrExpr.getWhich();
		if (which1 instanceof Javascript_PostIncrementExpression)
		{
			Javascript_PostIncrementExpression post = (Javascript_PostIncrementExpression) which1;
			return post.operator.getValue().equals("--");
		}
		if (which1 instanceof Javascript_PreIncrementExpression)
		{
			Javascript_PreIncrementExpression pre = (Javascript_PreIncrementExpression) which1;
			return pre.operator.getValue().equals("--");
		}

		AbstractToken which2 = testExpr.getWhich();
		if (which2 instanceof Javascript_RelationalExpression)
		{
			Javascript_RelationalExpression rel = (Javascript_RelationalExpression) which2;
			String oper = rel.operator.getValue();
			if (oper.equals(">") || oper.equals(">="))
			{
				return true;
			}
		}

		return false; // Just don't know :(
	}

	@Override
	public AbstractStatement transformStatement(EagleTransformer transformer,
			EagleGenerator<AbstractStatement, AbstractExpression, AbstractVariable, AbstractType> generator)
	{
		AbstractToken which1 = forLoop.loopVar.getWhich();
		Javascript_Variable forVar;
		if (which1 instanceof Javascript_ForLoopVariableWithType)
		{
			Javascript_ForLoopVariableWithType withType = (Javascript_ForLoopVariableWithType) which1;
			forVar = withType.forVar;
		}
		else
		{
			Javascript_ForLoopVariableNoType noType = (Javascript_ForLoopVariableNoType) which1;
			forVar = noType.forVar;
		}

		AbstractToken whichName = forVar.firstId.getWhich();
		if (!(whichName instanceof Javascript_Identifier_Reference))
		{
			throw new RuntimeException("Javascript FOR must use a variable");
		}
		Javascript_Identifier_Reference id = (Javascript_Identifier_Reference) whichName;
		String varName = id.getValue();

		AbstractExpression fromExpr = transformer.transformExpression(generator, forLoop.initialize);
		AbstractExpression asgExpr = generator.newAssignmentExpression(varName,
				SubscriptEnum.FIRST_IS_ZERO, null, AssignmentEnum.EQUALS, fromExpr, null);

		AbstractExpression termExpr = transformer.transformExpression(generator, forLoop.terminateCondition);
		AbstractExpression delta = transformer.transformExpression(generator,
				forLoop.increment);
		AbstractStatement newAction = transformer.transformStatement1(generator, this.action.statement);
		return generator.newForLoopStatement1(asgExpr, null, termExpr, delta, newAction, this);
	}

	@Override
	public Eagle_Statement_Result interpretStatement(EagleInterpreter interpreter)
	{
		JsRuntime rt = JsRuntime.of(interpreter);
		if (forLoop.loopVar != null && forLoop.loopVar.isPresent())
		{
			AbstractToken which = forLoop.loopVar.getWhich();
			Javascript_Variable forVar = which instanceof Javascript_ForLoopVariableWithType ? ((Javascript_ForLoopVariableWithType) which).forVar : ((Javascript_ForLoopVariableNoType) which).forVar;
			EagleValue init = forLoop.initialize != null && forLoop.initialize.isPresent() ? rt.eval(forLoop.initialize) : JsValues.undefined();
			if (which instanceof Javascript_ForLoopVariableWithType) rt.declare(this, Javascript_Variable.firstName(forVar), init);
			else rt.assign(this, Javascript_Variable.firstName(forVar), init);
			if (JsRuntime.has(forLoop.moreVariables))
				for (Javascript_Data.Javascript_More_Variables more : forLoop.moreVariables._elements)
					rt.bindPattern(more.target.getWhich(), more.init != null && more.init.isPresent() ? rt.eval(more.init.expr) : JsValues.undefined(), true);
		}
		if (_metrics == null) _metrics = new ForLoopMetrics(interpreter._metrics, FOR);
		ForLoopMetric metric = new ForLoopMetric();
		Eagle_Statement_Result result = Eagle_Statement_Result.NORMAL;
		while (true)
		{
			if (forLoop.terminateCondition != null && forLoop.terminateCondition.isPresent() && !JsValues.truthy(rt.eval(forLoop.terminateCondition))) break;
			metric.iterate();
			result = interpreter.tryToInterpret(action);
			if (result == Eagle_Statement_Result.BREAK) { metric.broke(); result = Eagle_Statement_Result.NORMAL; break; }
			else if (result == Eagle_Statement_Result.CONTINUE) { metric.continued(); result = Eagle_Statement_Result.NORMAL; }
			else if (result == Eagle_Statement_Result.RETURN) break;
			if (forLoop.increment != null && forLoop.increment.isPresent()) rt.eval(forLoop.increment);
			if (forLoop.extraIncrement != null && forLoop.extraIncrement.isPresent()) rt.eval(forLoop.extraIncrement);
		}
		boolean backwards = guessDirection(forLoop.terminateCondition, forLoop.increment);
		_metrics.completedLoop(metric, backwards);
		return result;
	}

	// Added on the shane branch, Dec 2026: for loops, for the TypeScript_Generator
	public static Javascript_Statement generateForLoopOne(Javascript_Expression initExpression, TypeEnum type,
			Javascript_Expression condExpression, Javascript_Expression incrExpression,
			Javascript_Statement act, AbstractToken source)
	{
		Javascript_ForLoopStatement forLoop = new Javascript_ForLoopStatement();
		if (type == null)
		{
			forLoop.initialize = initExpression;
			forLoop.initialize.setPresent(true);
		}
		else
		{
			if (!(initExpression.getWhich() instanceof Javascript_AssignmentExpression))
			{
				throw new RuntimeException("Unexpected for initializer: " + initExpression);
			}
			Javascript_AssignmentExpression asg = (Javascript_AssignmentExpression) initExpression.getWhich();
			if (!(asg.var.getWhich() instanceof Javascript_VariableExpression))
			{
				throw new RuntimeException("Unexpected for variable: " + asg.var);
			}
			Javascript_VariableExpression varExp = (Javascript_VariableExpression) asg.var.getWhich();
			setLoopVariable(forLoop, varExp.variable, asg.expr);
		}

		return generateFor(forLoop, condExpression, incrExpression, act, source);
	}

	public static Javascript_Statement generateForLoopMany(Javascript_Expression initExpression, TypeEnum type,
			Javascript_Expression condExpression, Javascript_Expression incrExpression,
			ArrayList<Javascript_Statement> actions, AbstractToken source)
	{
		Javascript_Statement block = Javascript_StatementBlock.generateBlock(actions, source);
		return generateForLoopOne(initExpression, type, condExpression, incrExpression,
				block, source);
	}

	public static Javascript_Statement generateForRangeOne(Javascript_Variable var, TypeEnum type,
			Javascript_Expression fromExpression, RelationalEnum relOp, Javascript_Expression toExpression,
			Javascript_Expression delta, Javascript_Statement act, AbstractToken source)
	{
		Javascript_ForLoopStatement forLoop = new Javascript_ForLoopStatement();
		if (type == TypeEnum.INTEGER)
		{
			setLoopVariable(forLoop, var, fromExpression);
		}
		else
		{
			forLoop.initialize = Javascript_AssignmentExpression.generateAssignment(
					var, null, AssignmentEnum.EQUALS, fromExpression, fromExpression);
			forLoop.initialize.setPresent(true);
		}

		Javascript_Expression loopIncr;
		if (delta == null)
		{
			loopIncr = Javascript_PostIncrementExpression.generateIncrement(var, IncrementEnum.INCREMENT, source);
		}
		else
		{
			loopIncr = Javascript_AssignmentExpression.generateAssignment(
					var, null, AssignmentEnum.PLUS_EQUALS, delta, source);
		}

		Javascript_Expression varExpr = TypeScript_Generator.wrapExpression(
				Javascript_VariableExpression.generateVariable(var, source));
		Oper2Types types = new Oper2Types(TypeEnum.INTEGER, TypeEnum.INTEGER);
		Javascript_Expression loopTest = Javascript_RelationalExpression.generateRelational(
				types, varExpr, relOp, toExpression, toExpression);

		return generateFor(forLoop, loopTest, loopIncr, act, source);
	}

	public static Javascript_Statement generateForRangeMany(Javascript_Variable var, TypeEnum type,
			Javascript_Expression fromExpression, RelationalEnum relOper, Javascript_Expression toExpression,
			Javascript_Expression delta, ArrayList<Javascript_Statement> actions, AbstractToken source)
	{
		Javascript_Statement block = Javascript_StatementBlock.generateBlock(actions, source);
		return generateForRangeOne(var, type, fromExpression, relOper, toExpression,
				delta, block, source);
	}

	// let i = first: the type of i is the type of its first value
	private static void setLoopVariable(Javascript_ForLoopStatement forLoop, Javascript_Variable var,
			Javascript_Expression first)
	{
		Javascript_ForLoopVariableWithType withType = new Javascript_ForLoopVariableWithType();
		withType.varType = new Javascript_Type();
		withType.varType.setWhich(new Javascript_KeywordChoice("let"));
		withType.forVar = var;
		forLoop.loopVar = new Javascript_ForLoopStatement.Javascript_ForLoopVariable();
		forLoop.loopVar.setPresent(true);
		forLoop.loopVar.setWhich(withType);
		forLoop.equals.setPresent(true);
		forLoop.initialize = first;
		forLoop.initialize.setPresent(true);
	}

	private static Javascript_Statement generateFor(Javascript_ForLoopStatement forLoop,
			Javascript_Expression condExpression, Javascript_Expression incrExpression,
			Javascript_Statement act, AbstractToken source)
	{
		forLoop.semicolon1 = new PunctuationSemicolon();
		if (condExpression != null)
		{
			forLoop.terminateCondition = condExpression;
			forLoop.terminateCondition.setPresent(true);
		}
		forLoop.semicolon2 = new PunctuationSemicolon();
		if (incrExpression != null)
		{
			forLoop.increment = incrExpression;
			forLoop.increment.setPresent(true);
		}

		Javascript_ForStatement forStmt = new Javascript_ForStatement();
		forStmt.leftParen = new PunctuationLeftParen();
		forStmt.forLoop = forLoop;
		forStmt.rightParen = new PunctuationRightParen();
		forStmt.action = Javascript_Element.generateElement(act);
		forStmt.setTransformationSource(source);
		return TypeScript_Generator.wrapStatement(forStmt);
	}
}
