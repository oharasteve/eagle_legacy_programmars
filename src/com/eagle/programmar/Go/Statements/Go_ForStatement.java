// Copyright Eagle Legacy Modernization LLC, 2010-date
// Original author: Steven A. O'Hara, Jul 8, 2022

package com.eagle.programmar.Go.Statements;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;

import com.eagle.generate.AssignmentEnum;
import com.eagle.generate.EagleGenerator;
import com.eagle.generate.SubscriptEnum;
import com.eagle.interpret.EagleInterpreter;
import com.eagle.interpret.EagleRunnableWithResult;
import com.eagle.math.EagleArray;
import com.eagle.math.EagleInteger;
import com.eagle.math.EagleValue;
import com.eagle.metrics.ForLoopMetric;
import com.eagle.metrics.ForLoopMetrics;
import com.eagle.programmar.Go.Go_Expression;
import com.eagle.programmar.Go.Go_Statement;
import com.eagle.programmar.Go.Expressions.Go_PostIncrementExpression;
import com.eagle.programmar.Go.Expressions.Go_PreIncrementExpression;
import com.eagle.programmar.Go.Expressions.Go_RelationalExpression;
import com.eagle.programmar.Go.Symbols.Go_Identifier_Reference;
import com.eagle.programmar.Go.Terminals.Go_Keyword;
import com.eagle.programmar.Go.Terminals.Go_Punctuation;
import com.eagle.scope.EagleScope;
import com.eagle.tokens.AbstractToken;
import com.eagle.tokens.TokenChooser;
import com.eagle.tokens.TokenSequence;
import com.eagle.tokens.interfaces.AbstractExpression;
import com.eagle.tokens.interfaces.AbstractStatement;
import com.eagle.tokens.interfaces.AbstractType;
import com.eagle.tokens.interfaces.AbstractVariable;
import com.eagle.tokens.punctuation.PunctuationComma;
import com.eagle.tokens.punctuation.PunctuationSemicolon;
import com.eagle.transform.EagleTransformableStatement;
import com.eagle.transform.EagleTransformer;

public class Go_ForStatement extends TokenSequence
		implements EagleRunnableWithResult, AbstractStatement, EagleTransformableStatement
{
	public @S(10) @DOC("#For_statements") Go_Keyword FOR = new Go_Keyword("for");
	public @S(20) Go_Identifier_Reference var;
	public @S(25) @OPT Go_ForSecondVar secondVar;
	public @S(30) Go_Punctuation colonEquals = new Go_Punctuation(":=");
	public @S(40) Go_ForWhat forWhat;

	private @SKIP ForLoopMetrics _metrics = null;

	public static class Go_ForWhat extends TokenChooser
	{
		public @CHOICE Go_ForLoop XXforLoop;
		public @CHOICE Go_ForRange XXforRange;
	}

	public static class Go_ForLoop extends TokenSequence
	{
		public @S(10) Go_Expression initValue;
		public @S(20) PunctuationSemicolon semiColon1;
		public @S(30) Go_Expression condition;
		public @S(40) PunctuationSemicolon semiColon2;
		public @S(50) Go_Expression increment;
		public @S(60) Go_Statement statement;
	}

	// Added on the shane branch, Dec 2026: for i, v := range ...
	public static class Go_ForSecondVar extends TokenSequence
	{
		public @S(10) PunctuationComma comma;
		public @S(20) Go_Identifier_Reference var;
	}

	// Changed on the shane branch, Dec 2026: range over any expression, not only a variable
	public static class Go_ForRange extends TokenSequence
	{
		public @S(10) @DOC("#For_range") Go_Keyword RANGE = new Go_Keyword("range");
		public @S(20) Go_Expression expression;
		public @S(30) Go_Statement statement;
	}

	@Override
	public Eagle_Statement_Result interpretStatement(EagleInterpreter interpreter)
	{
		if (forWhat.getWhich() instanceof Go_ForLoop)
		{
			Go_ForLoop forLoop = (Go_ForLoop) forWhat.getWhich();

			if (_metrics == null)
			{
				_metrics = new ForLoopMetrics(interpreter._metrics, FOR);
			}
			ForLoopMetric metric = new ForLoopMetric();

			int current = interpreter.getIntValue(forLoop.initValue);

			// The loop variable belongs to the for statement (changed on the shane branch, Dec 2026)
			EagleScope forScope = Go_BlockStatement.enterBlock(interpreter, this);
			String loopVar = var.getValue();
			interpreter.defineSymbol(this, loopVar, new EagleInteger(current));

			Eagle_Statement_Result result = Eagle_Statement_Result.NORMAL;
			while (true)
			{
				boolean cond = interpreter.getBoolValue(forLoop.condition);
				if (!cond) break;

				metric.iterate();

				result = interpreter.tryToInterpret(forLoop.statement);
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

				interpreter.tryToInterpret(forLoop.increment);
			}

			// Have to guess to see if it was backwards
			boolean backwards = guessDirection(forLoop.condition, forLoop.increment);

			_metrics.completedLoop(metric, backwards);
			Go_BlockStatement.leaveBlock(interpreter, forScope);
			return result;
		}

		if (forWhat.getWhich() instanceof Go_ForRange)
		{
			return interpretRange(interpreter, (Go_ForRange) forWhat.getWhich());
		}

		throw new RuntimeException("Cannot handle this type of for loop (yet): " + forWhat);
	}

	// Added on the shane branch, Dec 2026: for i, v := range over a slice (index, element) or a
	// string (byte index, rune); the range is evaluated once, and _ throws a value away
	private Eagle_Statement_Result interpretRange(EagleInterpreter interpreter, Go_ForRange range)
	{
		if (_metrics == null)
		{
			_metrics = new ForLoopMetrics(interpreter._metrics, FOR);
		}
		ForLoopMetric metric = new ForLoopMetric();

		EagleValue over = interpreter.getEagleValue(range.expression);
		ArrayList<EagleValue> keys = new ArrayList<EagleValue>();
		ArrayList<EagleValue> values = new ArrayList<EagleValue>();
		if (over.isArray())
		{
			ArrayList<EagleValue> elts = ((EagleArray) over).getArrayValue();
			if (elts != null)
			{
				for (int i = 0; i < elts.size(); i++)
				{
					keys.add(new EagleInteger(i));
					values.add(elts.get(i));
				}
			}
		}
		else if (over.isString())
		{
			String str = over.forceStringValue();
			int byteIndex = 0;
			for (int i = 0; i < str.length(); )
			{
				int cp = str.codePointAt(i);
				keys.add(new EagleInteger(byteIndex));
				values.add(new EagleInteger(cp));
				String one = new String(Character.toChars(cp));
				byteIndex += one.getBytes(StandardCharsets.UTF_8).length;
				i += Character.charCount(cp);
			}
		}
		else
		{
			throw new RuntimeException("Cannot range over " + over);
		}

		String keyVar = var.getValue();
		String valueVar = null;
		if (secondVar != null && secondVar.isPresent())
		{
			valueVar = secondVar.var.getValue();
		}

		EagleScope forScope = Go_BlockStatement.enterBlock(interpreter, this);
		Eagle_Statement_Result result = Eagle_Statement_Result.NORMAL;
		for (int i = 0; i < keys.size(); i++)
		{
			if (!keyVar.equals("_"))
			{
				interpreter.defineSymbol(var, keyVar, keys.get(i));
			}
			if (valueVar != null && !valueVar.equals("_"))
			{
				interpreter.defineSymbol(secondVar.var, valueVar, values.get(i));
			}

			metric.iterate();

			result = interpreter.tryToInterpret(range.statement);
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
		Go_BlockStatement.leaveBlock(interpreter, forScope);
		return result;
	}

	private static boolean guessDirection(Go_Expression testExpr, Go_Expression incrExpr)
	{
		AbstractToken which1 = incrExpr.getWhich();
		if (which1 instanceof Go_PostIncrementExpression)
		{
			Go_PostIncrementExpression post = (Go_PostIncrementExpression) which1;
			return post.operator.getValue().equals("--");
		}
		if (which1 instanceof Go_PreIncrementExpression)
		{
			Go_PreIncrementExpression pre = (Go_PreIncrementExpression) which1;
			return pre.operator.getValue().equals("--");
		}

		AbstractToken which2 = testExpr.getWhich();
		if (which2 instanceof Go_RelationalExpression)
		{
			Go_RelationalExpression rel = (Go_RelationalExpression) which2;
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
		if (forWhat.getWhich() instanceof Go_ForLoop)
		{
			Go_ForLoop forLoop = (Go_ForLoop) forWhat.getWhich();
			AbstractExpression initExpr = transformer.transformExpression(generator, forLoop.initValue);
			AbstractExpression asgExpr = generator.newAssignmentExpression(var.getValue(),
					SubscriptEnum.FIRST_IS_ONE, null, AssignmentEnum.EQUALS, initExpr, forLoop.initValue);
			AbstractExpression termCond = transformer.transformExpression(generator, forLoop.condition);
			AbstractExpression incrExpr = transformer.transformExpression(generator, forLoop.increment);

			ArrayList<AbstractStatement> whileTrue = new ArrayList<AbstractStatement>();
			ArrayList<AbstractStatement> stmts = transformer.transformStatement(generator,
					forLoop.statement.getWhich());
			if (stmts != null)
			{
				for (AbstractStatement stmt : stmts)
				{
					whileTrue.add(stmt);
				}
			}

			return generator.newForLoopStatement(asgExpr, null, termCond, incrExpr, whileTrue, this);
		}

		throw new RuntimeException("Cannot handle this type of for loop (yet): " + forWhat);
	}
}