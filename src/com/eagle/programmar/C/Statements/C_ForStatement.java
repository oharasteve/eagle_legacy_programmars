// Copyright Eagle Legacy Modernization, 2010-date
// Original author: Steven A. O'Hara, Aug 8, 2011

package com.eagle.programmar.C.Statements;

import com.eagle.generate.AssignmentEnum;
import com.eagle.generate.EagleGenerator;
import com.eagle.generate.SubscriptEnum;
import com.eagle.interpret.EagleInterpreter;
import com.eagle.interpret.EagleRunnableWithResult;
import com.eagle.math.EagleValue;
import com.eagle.metrics.ForLoopMetric;
import com.eagle.metrics.ForLoopMetrics;
import com.eagle.programmar.C.C_Expression;
import com.eagle.programmar.C.C_Statement;
import com.eagle.programmar.C.C_Syntax;
import com.eagle.programmar.C.C_Type;
import com.eagle.programmar.C.C_Variable;
import com.eagle.programmar.C.Expressions.C_PostIncrementVariable;
import com.eagle.programmar.C.Expressions.C_PreIncrementExpression;
import com.eagle.programmar.C.Expressions.C_RelationalExpression;
import com.eagle.programmar.C.Runtime.C_Indeterminate;
import com.eagle.programmar.C.Runtime.C_Runtime;
import com.eagle.programmar.C.Runtime.C_Runtime.C_Lvalue;
import com.eagle.programmar.C.Runtime.C_TypeInfo;
import com.eagle.programmar.C.Statements.C_ForStatement.C_ForLoopStatement.C_MoreLoopIncrements;
import com.eagle.programmar.C.Symbols.C_Identifier_Reference;
import com.eagle.programmar.C.Symbols.C_Variable_Definition;
import com.eagle.programmar.C.Terminals.C_Comment;
import com.eagle.programmar.C.Terminals.C_Keyword;
import com.eagle.programmar.C.Terminals.C_PunctuationChoice;
import com.eagle.scope.EagleScope;
import com.eagle.scope.EagleScope.EagleScopeInterface;
import com.eagle.tokens.AbstractToken;
import com.eagle.tokens.SeparatedList;
import com.eagle.tokens.TokenChooser;
import com.eagle.tokens.TokenList;
import com.eagle.tokens.TokenSequence;
import com.eagle.tokens.interfaces.AbstractExpression;
import com.eagle.tokens.interfaces.AbstractStatement;
import com.eagle.tokens.interfaces.AbstractType;
import com.eagle.tokens.interfaces.AbstractVariable;
import com.eagle.tokens.punctuation.PunctuationColon;
import com.eagle.tokens.punctuation.PunctuationComma;
import com.eagle.tokens.punctuation.PunctuationEquals;
import com.eagle.tokens.punctuation.PunctuationLeftParen;
import com.eagle.tokens.punctuation.PunctuationRightParen;
import com.eagle.tokens.punctuation.PunctuationSemicolon;
import com.eagle.transform.EagleTransformableStatement;
import com.eagle.transform.EagleTransformer;

public class C_ForStatement extends TokenSequence
		implements EagleRunnableWithResult, AbstractStatement, EagleScopeInterface,
		EagleTransformableStatement
{
	public @S(10) @DOC("#The-for-Statement") C_Keyword FOR = new C_Keyword("for");
	public @S(20) C_ForLoopBody body;
	public @S(30) C_Statement action;

	public static class C_ForLoopBody extends TokenChooser
	{
		public @CHOICE C_ForLoopStatement XXloopStatement;
		public @CHOICE C_ForCollectionStatement XXcollectionStatement;
	}

	public static class C_ForLoopStatement extends TokenSequence
	{
		public @S(10) PunctuationLeftParen leftParen;
		public @S(20) @OPT SeparatedList<C_ForLoopVariable, PunctuationComma> loopVar;
		public @S(30) @OPT C_Comment comment1;
		public @S(40) PunctuationSemicolon semicolon1;
		public @S(50) @OPT C_Expression terminateCondition;
		public @S(60) @OPT C_Comment comment2;
		public @S(70) PunctuationSemicolon semicolon2;
		public @S(80) @OPT C_Expression increment;
		public @S(90) @OPT TokenList<C_MoreLoopIncrements> moreLoopIncrements;
		public @S(100) @OPT C_Comment comment3;
		public @S(110) PunctuationRightParen rightParen;
		public @S(120) @OPT C_Comment comment4;

		public static class C_ForLoopVariable extends TokenChooser
		{
			public @FIRST C_ForWithType XXforWithType;
			public @CHOICE C_ForWithoutType XXforWithoutType;
			public @CHOICE C_PostIncrementVariable XXforPostIncrement;
			public @CHOICE C_ForPreIncr XXpreIncr;
			public @CHOICE C_ForPostIncr XXpostIncr;
		}

		public static class C_MoreLoopIncrements extends TokenSequence
		{
			public @S(10) PunctuationComma comma;
			public @S(20) C_Expression increment;
		}
	}

	public static class C_ForCollectionStatement extends TokenSequence
	{
		public @S(10) PunctuationLeftParen leftParen;
		public @S(20) @OPT C_Keyword CONST = new C_Keyword("const");
		public @S(30) C_Type varType;
		public @S(40) C_Variable forVar;
		public @S(50) PunctuationColon colon;
		public @S(60) C_Expression collection;
		public @S(70) PunctuationRightParen rightParen;
	}

	public static class C_ForWithType extends TokenSequence
	{
		public @S(10) C_Type varType;
		public @S(20) C_Variable_Definition variable;
		public @S(30) @OPT C_ForTypeInit equalsInit;

		public static class C_ForTypeInit extends TokenSequence
		{
			public @S(10) PunctuationEquals equals;
			public @S(20) C_Expression initialExpr;
		}
	}

	public static class C_ForWithoutType extends TokenSequence
	{
		public @S(10) C_Variable variable;
		public @S(20) C_PunctuationChoice equals = new C_PunctuationChoice("=", "+=", "-=");
		public @S(30) C_Expression initialExpr;
	}
	
	public static class C_ForPreIncr extends TokenSequence
	{
		public @S(10) C_PunctuationChoice incr = new C_PunctuationChoice("++", "--");
		public @S(20) C_Variable variable;
	}
	
	public static class C_ForPostIncr extends TokenSequence
	{
		public @S(10) C_Variable variable;
		public @S(20) C_PunctuationChoice incr = new C_PunctuationChoice("++", "--");
	}
	
	private @SKIP ForLoopMetrics _metrics = null;

	private @SKIP EagleScope _scope = new EagleScope(this, C_Syntax.IS_CASE_SENSITIVE);

	@Override
	public EagleScope getScope()
	{
		return _scope;
	}

	@Override
	public Eagle_Statement_Result interpretStatement(EagleInterpreter interpreter)
	{
		if (body.getWhich() instanceof C_ForLoopStatement)
		{
			C_ForLoopStatement loop = (C_ForLoopStatement) body.getWhich();
			C_Runtime runtime = C_Runtime.of(interpreter);

			// Each part of for (init; condition; increment) may be left out
			if (loop.loopVar != null && loop.loopVar.isPresent())
			{
				for (int k = 0; k < loop.loopVar.getPrimaryCount(); k++)
				{
					initialize(interpreter, runtime, loop.loopVar.getPrimaryElement(k).getWhich());
				}
			}

			if (_metrics == null)
			{
				_metrics = new ForLoopMetrics(interpreter._metrics, FOR);
			}
			ForLoopMetric metric = new ForLoopMetric();

			Eagle_Statement_Result result = Eagle_Statement_Result.NORMAL;
			while (true)
			{
				if (loop.terminateCondition != null && loop.terminateCondition.isPresent())
				{
					boolean keepGoing = interpreter.getBoolValue(loop.terminateCondition);
					if (!keepGoing) break;
				}

				metric.iterate();

				result = interpreter.tryToInterpret(action);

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
				else if (result == Eagle_Statement_Result.RETURN || result == Eagle_Statement_Result.THROW)
				{
					break;
				}

				// The value of each increment is thrown away
				if (loop.increment != null && loop.increment.isPresent())
				{
					interpreter.getEagleValue(loop.increment);
				}
				if (loop.moreLoopIncrements != null && loop.moreLoopIncrements.isPresent())
				{
					for (C_MoreLoopIncrements more : loop.moreLoopIncrements._elements)
					{
						interpreter.getEagleValue(more.increment);
					}
				}
			}

			// Have to guess to see if it was backwards
			boolean backwards = loop.terminateCondition != null && loop.terminateCondition.isPresent()
					&& loop.increment != null && loop.increment.isPresent()
					&& guessDirection(loop.terminateCondition, loop.increment);

			_metrics.completedLoop(metric, backwards);
			return result;
		}

		throw new RuntimeException("Unexpected for loop construct: " + body.getWhich());
	}

	// The first part of the for: int i = 0, i = 0, i++, ++i
	private static void initialize(EagleInterpreter interpreter, C_Runtime runtime, AbstractToken which)
	{
		if (which instanceof C_ForWithType)
		{
			C_ForWithType withType = (C_ForWithType) which;
			C_TypeInfo type = C_TypeInfo.of(runtime, withType.varType, 0);
			EagleValue initial;
			if (withType.equalsInit != null && withType.equalsInit.isPresent())
			{
				initial = runtime.convert(interpreter.getEagleValue(withType.equalsInit.initialExpr), type);
			}
			else
			{
				initial = new C_Indeterminate(withType.variable.getValue());
			}
			runtime.declare(withType.variable, withType.variable.getValue(), initial);
		}
		else if (which instanceof C_ForWithoutType)
		{
			C_ForWithoutType noType = (C_ForWithoutType) which;
			C_Lvalue target = runtime.lvalueOf(noType.variable, noType.variable);
			EagleValue val = interpreter.getEagleValue(noType.initialExpr);
			String oper = noType.equals.getValue();
			if (!oper.equals("=")) val = C_Runtime.compound(target.get(), oper.substring(0, 1), val);
			runtime.assign(target, val);
		}
		else if (which instanceof C_PostIncrementVariable)
		{
			interpreter.getEagleValue(which);
		}
		else if (which instanceof C_ForPreIncr || which instanceof C_ForPostIncr)
		{
			C_Variable var = (which instanceof C_ForPreIncr) ? ((C_ForPreIncr) which).variable
					: ((C_ForPostIncr) which).variable;
			String incr = (which instanceof C_ForPreIncr) ? ((C_ForPreIncr) which).incr.getValue()
					: ((C_ForPostIncr) which).incr.getValue();
			C_Lvalue target = runtime.lvalueOf(var, var);
			runtime.assign(target, C_Runtime.step(target.get(), incr.equals("++") ? 1 : -1));
		}
		else
		{
			throw new RuntimeException("Cannot handle " + which);
		}
	}

	private static boolean guessDirection(C_Expression testExpr, C_Expression incrExpr)
	{
		AbstractToken which1 = incrExpr.getWhich();
		if (which1 instanceof C_PostIncrementVariable)
		{
			C_PostIncrementVariable post = (C_PostIncrementVariable) which1;
			return post.operator.getValue().equals("--");
		}
		if (which1 instanceof C_PreIncrementExpression)
		{
			C_PreIncrementExpression pre = (C_PreIncrementExpression) which1;
			return pre.operator.getValue().equals("--");
		}

		AbstractToken which2 = testExpr.getWhich();
		if (which2 instanceof C_RelationalExpression)
		{
			C_RelationalExpression rel = (C_RelationalExpression) which2;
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
		if (body.getWhich() instanceof C_ForLoopStatement)
		{
			C_ForLoopStatement loop = (C_ForLoopStatement) body.getWhich();
			String varName = null;
			C_Expression forInit = null;
			AbstractToken which = loop.loopVar.first().getWhich();
			if (which instanceof C_ForWithType)
			{
				C_ForWithType withType = (C_ForWithType) which;
				varName = withType.variable.getValue();
				forInit = withType.equalsInit.initialExpr;
			}
			else if (which instanceof C_ForWithoutType)
			{
				C_ForWithoutType noType = (C_ForWithoutType) which;
				
				C_Variable var = noType.variable;
				if (var.firstId.getWhich() instanceof C_Identifier_Reference)
				{
					C_Identifier_Reference id = (C_Identifier_Reference) var.firstId.getWhich();
					varName = id.getValue();
					forInit = noType.initialExpr;
				}
			}

			if (forInit != null)
			{
				AbstractExpression fromExpr = transformer.transformExpression(generator, forInit);
				AbstractExpression asgExpr = generator.newAssignmentExpression(varName,
						SubscriptEnum.FIRST_IS_ZERO, null, AssignmentEnum.EQUALS, fromExpr, null);

				AbstractExpression termExpr = transformer.transformExpression(generator, loop.terminateCondition);
				AbstractExpression delta = transformer.transformExpression(generator, loop.increment);
				AbstractStatement newAction = transformer.transformStatement1(generator, this.action);
				return generator.newForLoopStatement1(asgExpr, null, termExpr, delta, newAction, this);
			}
		}

		throw new RuntimeException("Unable to handle for loop: " + this);
	}
}
