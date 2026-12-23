// Copyright Eagle Legacy Modernization LLC, 2010-date
// Original author: Steven A. O'Hara, Dec 8, 2013

package com.eagle.programmar.Python.Statements;

import java.util.ArrayList;
import java.util.HashSet;

import com.eagle.generate.AdditiveEnum;
import com.eagle.generate.EagleGenerator;
import com.eagle.generate.RelationalEnum;
import com.eagle.generate.TypeEnum;
import com.eagle.interpret.EagleInterpreter;
import com.eagle.interpret.EagleRunnableWithResult;
import com.eagle.math.EagleArray;
import com.eagle.math.EagleInteger;
import com.eagle.math.EagleString;
import com.eagle.math.EagleValue;
import com.eagle.metrics.ForLoopMetric;
import com.eagle.metrics.ForLoopMetrics;
import com.eagle.metrics.Operator2Metrics.Oper2Types;
import com.eagle.programmar.Generate.ModernGenerator;
import com.eagle.programmar.Python.Python_ComplexStatement;
import com.eagle.programmar.Python.Python_Expression;
import com.eagle.programmar.Python.Python_ExpressionList;
import com.eagle.programmar.Python.Python_Generator;
import com.eagle.programmar.Python.Python_List;
import com.eagle.programmar.Python.Python_List.Python_MoreListItem;
import com.eagle.programmar.Python.Python_Variable;
import com.eagle.programmar.Python.Python_VariableList;
import com.eagle.programmar.Python.Python_VariableList.Python_Just_Var;
import com.eagle.programmar.Python.Python_VariableList.Python_Var_List;
import com.eagle.programmar.Python.Python_VariableList.Python_VariableAndSubscript;
import com.eagle.programmar.Python.Python_VariableList.Python_VariableOrList;
import com.eagle.programmar.Python.Expressions.Python_Additive_Expression;
import com.eagle.programmar.Python.Expressions.Python_Assignment_Expression;
import com.eagle.programmar.Python.Expressions.Python_Brackets;
import com.eagle.programmar.Python.Expressions.Python_Function_Call;
import com.eagle.programmar.Python.Expressions.Python_Logical_Not_Expression;
import com.eagle.programmar.Python.Expressions.Python_Negative_Expression;
import com.eagle.programmar.Python.Expressions.Python_Parenthesized_Expression;
import com.eagle.programmar.Python.Expressions.Python_RangeExpression;
import com.eagle.programmar.Python.Expressions.Python_Relational_Expression;
import com.eagle.programmar.Python.Expressions.Python_VariableExpression;
import com.eagle.programmar.Python.Statements.Python_StatementBlock.Python_MultilineStatement;
import com.eagle.programmar.Python.Symbols.Python_Identifier_Reference;
import com.eagle.programmar.Python.Terminals.Python_Comment;
import com.eagle.programmar.Python.Terminals.Python_ElseStartOfLine;
import com.eagle.programmar.Python.Terminals.Python_EndOfLine;
import com.eagle.programmar.Python.Terminals.Python_Keyword;
import com.eagle.programmar.Python.Terminals.Python_Number;
import com.eagle.programmar.Python.Terminals.Python_PunctuationChoice;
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
import com.eagle.tokens.punctuation.PunctuationLeftBracket;
import com.eagle.tokens.punctuation.PunctuationLeftParen;
import com.eagle.tokens.punctuation.PunctuationPeriod;
import com.eagle.tokens.punctuation.PunctuationRightBracket;
import com.eagle.tokens.punctuation.PunctuationRightParen;
import com.eagle.transform.EagleTransformableStatement;
import com.eagle.transform.EagleTransformer;

public class Python_ForStatement extends TokenSequence
		implements AbstractStatement, EagleRunnableWithResult,
		EagleTransformableStatement
{
	public @S(10) @OPT Python_Keyword ASYNC = new Python_Keyword("async");
	public @S(20) @DOC("compound_stmts.html#the-for-statement") @NOSPACE Python_Keyword FOR = new Python_Keyword("for");
	public @S(30) Python_ForWhat what;
	public @S(40) Python_Keyword IN = new Python_Keyword("in");
	public @S(50) Python_ExpressionList expressionList;
	public @S(60) @NOSPACE PunctuationColon colon;
	public @S(70) @OPT Python_Comment comment;
	public @S(80) @PYDENT Python_StatementBlock forBlock;
	public @S(90) @OPT Python_ForElse forElseStatement;

	public static class Python_ForWhat extends TokenChooser
	{
		public @CHOICE Python_VariableList XXvarList;

		public @CHOICE static class Python_ForList extends TokenSequence
		{
			public @S(10) PunctuationLeftBracket leftBracket;
			public @S(20) Python_VariableList varList;
			public @S(30) PunctuationRightBracket rightBracket;
		}
	}

	public static class Python_ForElse extends TokenSequence
	{
		public @S(10) @OPT Python_EndOfLine eoln;
		public @S(20) Python_ElseStartOfLine soln = new Python_ElseStartOfLine();
		public @S(30) Python_Keyword ELSE = new Python_Keyword("else");
		public @S(40) PunctuationColon colon;
		public @S(50) Python_StatementBlock doWhat;
	}

	private @SKIP ForLoopMetrics _metrics = null;

	@Override
	public Eagle_Statement_Result interpretStatement(EagleInterpreter interpreter)
	{
		Python_RangeExpression rangeExpr = null;
		if (expressionList.expressions.getPrimaryCount() == 1)
		{
			Python_Expression expr = expressionList.expressions.first();
			if (expr.getWhich() instanceof Python_RangeExpression)
			{
				rangeExpr = (Python_RangeExpression) expr.getWhich();
			}
		}

		if (rangeExpr == null)
		{
			return interpretIterable(interpreter);
		}

		int start = interpreter.getIntValue(rangeExpr.start);
		int stop = interpreter.getIntValue(rangeExpr.stop);
		int incr = 1;
		if (rangeExpr.increment != null && rangeExpr.increment.isPresent())
		{
			incr = interpreter.getIntValue(rangeExpr.increment.incr);
		}

		if (_metrics == null)
		{
			_metrics = new ForLoopMetrics(interpreter._metrics, FOR);
		}
		ForLoopMetric metric = new ForLoopMetric();

		Eagle_Statement_Result result = Eagle_Statement_Result.NORMAL;

		int i = start;
		while (true)
		{
			if (incr > 0 && i >= stop) break;
			if (incr < 0 && i <= stop) break;

			Python_Variable var = null;
			String varName = "unknown";
			if (what.getWhich() instanceof Python_VariableList)
			{
				Python_VariableList varList = (Python_VariableList) what.getWhich();
				Python_VariableOrList varOrList = varList.vars.first();
				if (varOrList.getWhich() instanceof Python_Just_Var)
				{
					Python_Just_Var justVar = (Python_Just_Var) varOrList.getWhich();
					var = justVar.variable.first().variable;
					if (var.var.getWhich() instanceof Python_Identifier_Reference)
					{
						Python_Identifier_Reference id = (Python_Identifier_Reference) var.var.getWhich();
						varName = id.getValue();
					}
				}
			}

			metric.iterate();
			Python_Variable.assign(interpreter, var, varName, new EagleInteger(i));

			result = interpreter.tryToInterpret(forBlock);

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

			i += incr;
		}

		_metrics.completedLoop(metric, incr < 0);
		return result;
	}

	// Added on the shane branch, Dec 2026: for x in a list, tuple or string, and
	// for a, b in pairs (each item unpacked into the variables)
	private Eagle_Statement_Result interpretIterable(EagleInterpreter interpreter)
	{
		EagleValue iterable;
		if (expressionList.expressions.getPrimaryCount() == 1 &&
				(expressionList.comma == null || !expressionList.comma.isPresent()))
		{
			iterable = interpreter.getEagleValue(expressionList.expressions.first());
		}
		else
		{
			EagleArray tuple = new EagleArray();
			tuple.setValues(new ArrayList<EagleValue>());
			for (int i = 0; i < expressionList.expressions.getPrimaryCount(); i++)
			{
				tuple.addValue(interpreter.getEagleValue(expressionList.expressions.getPrimaryElement(i)));
			}
			iterable = tuple;
		}

		ArrayList<EagleValue> items = new ArrayList<EagleValue>();
		if (iterable.isArray())
		{
			ArrayList<EagleValue> values = ((EagleArray) iterable).getArrayValue();
			if (values != null) items.addAll(values);
		}
		else if (iterable.isString())
		{
			String str = iterable.forceStringValue();
			for (int i = 0; i < str.length(); i++)
			{
				items.add(new EagleString(str.substring(i, i + 1)));
			}
		}
		else
		{
			throw new RuntimeException("TypeError: " + iterable.getType() + " object is not iterable");
		}

		if (_metrics == null)
		{
			_metrics = new ForLoopMetrics(interpreter._metrics, FOR);
		}
		ForLoopMetric metric = new ForLoopMetric();

		Eagle_Statement_Result result = Eagle_Statement_Result.NORMAL;
		for (EagleValue item : items)
		{
			metric.iterate();
			if (!(what.getWhich() instanceof Python_VariableList))
			{
				throw new RuntimeException("Unable to handle FOR target " + what.getWhich());
			}
			assignTarget(interpreter, (Python_VariableList) what.getWhich(), item);

			result = interpreter.tryToInterpret(forBlock);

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

	// a = item, or a, b = item (which must have exactly that many values)
	public static void assignTarget(EagleInterpreter interpreter, Python_VariableList varList, EagleValue value)
	{
		int count = varList.vars.getPrimaryCount();
		boolean isTuple = count > 1 || (varList.comma != null && varList.comma.isPresent());
		if (!isTuple)
		{
			assignOne(interpreter, varList.vars.first(), value);
			return;
		}

		if (!value.isArray())
		{
			throw new RuntimeException("TypeError: cannot unpack " + value.getType() + " into " + count + " variables");
		}
		ArrayList<EagleValue> values = ((EagleArray) value).getArrayValue();
		int size = (values == null) ? 0 : values.size();
		if (size != count)
		{
			throw new RuntimeException("ValueError: expected " + count + " values to unpack, got " + size);
		}
		for (int i = 0; i < count; i++)
		{
			assignOne(interpreter, varList.vars.getPrimaryElement(i), values.get(i));
		}
	}

	private static void assignOne(EagleInterpreter interpreter, Python_VariableOrList target, EagleValue value)
	{
		AbstractToken which = target.getWhich();
		if (which instanceof Python_Var_List)
		{
			Python_Var_List inner = (Python_Var_List) which;
			assignTarget(interpreter, inner.more, value);
			return;
		}

		Python_Just_Var justVar = (Python_Just_Var) which;
		if (justVar.variable.getPrimaryCount() != 1)
		{
			throw new RuntimeException("Unable to assign to " + justVar);
		}
		Python_VariableAndSubscript varAndSub = justVar.variable.first();
		if ((varAndSub.subscript != null && varAndSub.subscript.isPresent()) ||
				!(varAndSub.variable.var.getWhich() instanceof Python_Identifier_Reference))
		{
			throw new RuntimeException("Unable to assign to " + justVar);
		}
		Python_Identifier_Reference id = (Python_Identifier_Reference) varAndSub.variable.var.getWhich();
		Python_Variable.assign(interpreter, varAndSub.variable, id.getValue(), value);
	}

	@Override
	public AbstractStatement transformStatement(EagleTransformer transformer,
			EagleGenerator<AbstractStatement, AbstractExpression, AbstractVariable, AbstractType> generator)
	{
		Python_RangeExpression rangeExpr = null;
		if (expressionList.expressions.getPrimaryCount() == 1)
		{
			Python_Expression expr = expressionList.expressions.first();
			if (expr.getWhich() instanceof Python_RangeExpression)
			{
				rangeExpr = (Python_RangeExpression) expr.getWhich();
			}
		}

		if (rangeExpr == null)
		{
			return transformForEach(transformer, generator);
		}

		AbstractExpression initExpr = transformer.transformExpression(generator, rangeExpr.start);
		AbstractExpression termExpr = transformer.transformExpression(generator, rangeExpr.stop);
		AbstractExpression incrExpr = null;
		RelationalEnum relOp = RelationalEnum.LESS_THAN;
		if (rangeExpr.increment != null && rangeExpr.increment.isPresent())
		{
			incrExpr = transformer.transformExpression(generator, rangeExpr.increment.incr);
			AbstractToken whichIncr = rangeExpr.increment.incr.getWhich();
			if (whichIncr instanceof Python_Negative_Expression)
			{
				relOp = RelationalEnum.GREATER_THAN;
			}
			else if (whichIncr instanceof Python_Number)
			{
				Python_Number num = (Python_Number) whichIncr;
				if (num.getValue().startsWith("-"))
				{
					relOp = RelationalEnum.GREATER_THAN;
				}
			}
		}

		ArrayList<AbstractStatement> newStmts = forBlock.transformStatement(transformer, generator);
		ArrayList<AbstractStatement> actionList = new ArrayList<AbstractStatement>();
		if (newStmts != null)
		{
			for (AbstractStatement stmt : newStmts)
			{
				actionList.add(stmt);
			}
		}

		AbstractVariable newVar = null;
		if (what.getWhich() instanceof Python_VariableList)
		{
			Python_VariableList varList = (Python_VariableList) what.getWhich();
			Python_VariableOrList varOrList = varList.vars.first();
			if (varOrList.getWhich() instanceof Python_Just_Var)
			{
				Python_Just_Var justVar = (Python_Just_Var) varOrList.getWhich();
				Python_Variable pyVar = justVar.variable.first().variable;
				AbstractToken whichVar = pyVar.var.getWhich();
				if (whichVar instanceof Python_Identifier_Reference)
				{
					Python_Identifier_Reference id = (Python_Identifier_Reference) whichVar;
					newVar = generator.newVariable(id.getValue());
				}
			}
		}

		return generator.newForRangeStatement(newVar, TypeEnum.VOID, initExpr,
				relOp, termExpr, incrExpr, actionList, this);
	}

	// Added on the shane branch, Dec 2026: for a, b in ((x, 1), (y, 2)) becomes a for-each loop
	// over an array of tuples, each tuple taken apart into the loop's names
	private AbstractStatement transformForEach(EagleTransformer transformer,
			EagleGenerator<AbstractStatement, AbstractExpression, AbstractVariable, AbstractType> generator)
	{
		ModernGenerator<AbstractStatement, AbstractExpression, AbstractVariable, AbstractType> mg =
				ModernGenerator.of(generator, "a for-each loop");

		ArrayList<String> names = forEachNames();
		if (names == null)
		{
			throw new RuntimeException("Unable to transform the FOR target " + what);
		}

		// The items, when they are written out right here
		ArrayList<Python_Expression> items = null;
		if (expressionList.expressions.getPrimaryCount() > 1 ||
				(expressionList.comma != null && expressionList.comma.isPresent()))
		{
			items = new ArrayList<Python_Expression>();
			for (int i = 0; i < expressionList.expressions.getPrimaryCount(); i++)
			{
				items.add(expressionList.expressions.getPrimaryElement(i));
			}
		}
		else
		{
			items = listItems(expressionList.expressions.first());
		}

		AbstractExpression collection;
		if (items != null && names.size() > 1)
		{
			ArrayList<ArrayList<AbstractExpression>> rows = new ArrayList<ArrayList<AbstractExpression>>();
			for (Python_Expression item : items)
			{
				ArrayList<Python_Expression> fields = listItems(item);
				if (fields == null || fields.size() != names.size())
				{
					throw new RuntimeException("Each item needs " + names.size() + " values: " + item);
				}
				ArrayList<AbstractExpression> row = new ArrayList<AbstractExpression>();
				for (Python_Expression field : fields)
				{
					row.add(transformer.transformExpression(generator, field));
				}
				rows.add(row);
			}
			collection = mg.newTupleArray(rows, this);
		}
		else if (items != null)
		{
			ArrayList<AbstractExpression> exprs = new ArrayList<AbstractExpression>();
			for (Python_Expression item : items)
			{
				exprs.add(transformer.transformExpression(generator, item));
			}
			collection = generator.newArrayExpression(exprs, this);
		}
		else
		{
			collection = transformer.transformExpression(generator, expressionList.expressions.first());
		}

		ArrayList<AbstractStatement> actions = new ArrayList<AbstractStatement>();
		ArrayList<AbstractStatement> newStmts = forBlock.transformStatement(transformer, generator);
		if (newStmts != null)
		{
			actions.addAll(newStmts);
		}
		return mg.newForEachStatement(names, collection, actions, this);
	}

	// The loop's names, like a or a, b; null when it is not that simple
	private ArrayList<String> forEachNames()
	{
		if (!(what.getWhich() instanceof Python_VariableList))
		{
			return null;
		}
		ArrayList<String> names = new ArrayList<String>();
		Python_VariableList varList = (Python_VariableList) what.getWhich();
		for (int i = 0; i < varList.vars.getPrimaryCount(); i++)
		{
			Python_VariableOrList varOrList = varList.vars.getPrimaryElement(i);
			if (!(varOrList.getWhich() instanceof Python_Just_Var)) return null;
			Python_Just_Var justVar = (Python_Just_Var) varOrList.getWhich();
			if (justVar.variable.getPrimaryCount() != 1) return null;
			Python_VariableAndSubscript varAndSub = justVar.variable.first();
			if (varAndSub.subscript != null && varAndSub.subscript.isPresent()) return null;
			AbstractToken which = varAndSub.variable.var.getWhich();
			if (!(which instanceof Python_Identifier_Reference)) return null;
			names.add(((Python_Identifier_Reference) which).getValue());
		}
		return names;
	}

	// The items of a tuple or list written out, like (a, 1) or [a, b]; null for anything else
	private static ArrayList<Python_Expression> listItems(Python_Expression expr)
	{
		AbstractToken which = expr.getWhich();
		Python_List list = null;
		if (which instanceof Python_Parenthesized_Expression)
		{
			Python_Parenthesized_Expression parens = (Python_Parenthesized_Expression) which;
			boolean isTuple = (parens.list.moreItems != null && parens.list.moreItems.isPresent() &&
					parens.list.moreItems._elements.size() > 0) ||
					(parens.list.comma != null && parens.list.comma.isPresent());
			if (!isTuple) return null;
			list = parens.list;
		}
		else if (which instanceof Python_Brackets)
		{
			Python_Brackets brackets = (Python_Brackets) which;
			if (brackets.list == null || !brackets.list.isPresent()) return new ArrayList<Python_Expression>();
			list = brackets.list;
		}
		else
		{
			return null;
		}

		ArrayList<Python_Expression> items = new ArrayList<Python_Expression>();
		items.add(list.expr);
		if (list.moreItems != null && list.moreItems.isPresent())
		{
			for (Python_MoreListItem more : list.moreItems._elements)
			{
				items.add(more.expr);
			}
		}
		return items;
	}

	// Added on the shane branch, Dec 2026: the names that for-each loops bind in these statements
	// (not inside nested functions). Such a loop declares its own names.
	public static void collectForEachNames(AbstractToken token, HashSet<String> names)
	{
		ArrayList<Python_ForStatement> loops = new ArrayList<Python_ForStatement>();
		Python_Function.collectTokens(token, Python_ForStatement.class, loops);
		for (Python_ForStatement forStmt : loops)
		{
			boolean isRange = forStmt.expressionList.expressions.getPrimaryCount() == 1 &&
					forStmt.expressionList.expressions.first().getWhich() instanceof Python_RangeExpression;
			ArrayList<String> loopNames = forStmt.forEachNames();
			if (!isRange && loopNames != null)
			{
				names.addAll(loopNames);
			}
		}
	}

	public static Python_ComplexStatement generateForLoopOne(Python_Expression initExpression, TypeEnum type,
			Python_Expression condExpression, Python_Expression incrExpression,
			Python_ComplexStatement action, AbstractToken source)
	{
		ArrayList<Python_ComplexStatement> actions = new ArrayList<Python_ComplexStatement>();
		actions.add(action);
		return generateForLoopMany(initExpression, type, condExpression, incrExpression,
				actions, source);
	}

	public static Python_ComplexStatement generateForLoopMany(Python_Expression initExpression, TypeEnum type,
			Python_Expression condExpression, Python_Expression incrExpression,
			ArrayList<Python_ComplexStatement> actions, AbstractToken source)
	{
		// Condition might be "! (x < 10)" or something. Oof.
		Python_Expression condition = condExpression;
		if (condExpression.getWhich() instanceof Python_Logical_Not_Expression)
		{
			Python_Logical_Not_Expression notExpr = (Python_Logical_Not_Expression) condExpression.getWhich();
			if (notExpr.expr.getWhich() instanceof Python_Parenthesized_Expression)
			{
				Python_Parenthesized_Expression parens = (Python_Parenthesized_Expression) notExpr.expr.getWhich();
				if (parens.list.expr.getWhich() instanceof Python_Relational_Expression)
				{
					// Ok, it matches, now reverse the relational operator. '<' becomes '>=' etc
					Python_Relational_Expression rel = (Python_Relational_Expression) parens.list.expr.getWhich();
					if (rel.operator.getWhich() instanceof Python_PunctuationChoice)
					{
						Python_PunctuationChoice punct = (Python_PunctuationChoice) rel.operator.getWhich();
						Python_PunctuationChoice newPunct = null;
						switch (punct.getValue())
						{
						case "<":
							newPunct = new Python_PunctuationChoice(">=");
							break;
						case "<=":
							newPunct = new Python_PunctuationChoice(">");
							break;
						case "==":
							newPunct = new Python_PunctuationChoice("!=");
							break;
						case "!=", "<>":
							newPunct = new Python_PunctuationChoice("==");
							break;
						case ">=":
							newPunct = new Python_PunctuationChoice("<");
							break;
						case ">":
							newPunct = new Python_PunctuationChoice("<=");
							break;
						}
						// Switch to this new inverted condition
						rel.operator.setWhich(newPunct);
						condition = Python_Generator.wrapExpression(rel);
					}
				}
			}
		}

		// Let's just deal with easy case: for (i=0; i<10; i++) etc.
		if (!(initExpression.getWhich() instanceof Python_Assignment_Expression) ||
				!(condition.getWhich() instanceof Python_Relational_Expression) ||
				!(incrExpression.getWhich() instanceof Python_Assignment_Expression))
		{
			throw new RuntimeException("Need to implement");
		}

		Python_Assignment_Expression init = (Python_Assignment_Expression) initExpression.getWhich();
		if (!init.operator.getValue().equals("=") ||
				!(init.left.getWhich() instanceof Python_VariableExpression))
		{
			throw new RuntimeException("Assignment part too complicated for now.");
		}

		Python_Assignment_Expression incr = (Python_Assignment_Expression) incrExpression.getWhich();
		if (!(incr.left.getWhich() instanceof Python_VariableExpression) ||
				!(incr.right.getWhich() instanceof Python_Number))
		{
			throw new RuntimeException("Increment part too complicated for now.");
		}
		String incrOper = incr.operator.getValue();
		Python_Number number = (Python_Number) incr.right.getWhich();
		int delta = Integer.parseInt(number.getValue());
		switch (incrOper)
		{
		case "+=":
			break;
		case "-=":
			delta = -delta;
			break;
		default:
			throw new RuntimeException("Unexpected operator: " + incrOper);
		}

		Python_Relational_Expression cond = (Python_Relational_Expression) condition.getWhich();
		if (!(cond.operator.getWhich() instanceof Python_PunctuationChoice) ||
				!(cond.left.getWhich() instanceof Python_VariableExpression))
		{
			throw new RuntimeException("Condition part too complicated for now.");
		}
		Python_PunctuationChoice condOper = (Python_PunctuationChoice) cond.operator.getWhich();
		RelationalEnum relOper;
		switch (condOper.getValue())
		{
		case "==":
			relOper = RelationalEnum.EQUALS;
			break;
		case "<>", "!=":
			relOper = RelationalEnum.NOT_EQUALS;
			break;
		case "<":
			relOper = RelationalEnum.LESS_THAN;
			break;
		case "<=":
			relOper = RelationalEnum.LESS_EQUALS;
			break;
		case ">=":
			relOper = RelationalEnum.GREATER_EQUALS;
			break;
		case ">":
			relOper = RelationalEnum.GREATER_THAN;
			break;
		default:
			throw new RuntimeException("Unexpected operator: " + condOper.getValue());
		}

		Python_VariableExpression initVarExp = (Python_VariableExpression) init.left.getWhich();
		Python_VariableExpression condVarExp = (Python_VariableExpression) cond.left.getWhich();
		Python_VariableExpression incrVarExp = (Python_VariableExpression) incr.left.getWhich();

		AbstractToken initWhich = initVarExp.variable.var.getWhich();
		AbstractToken condWhich = condVarExp.variable.var.getWhich();
		AbstractToken incrWhich = incrVarExp.variable.var.getWhich();
		if (!(initWhich instanceof Python_Identifier_Reference) ||
				!(condWhich instanceof Python_Identifier_Reference) ||
				!(incrWhich instanceof Python_Identifier_Reference))
		{
			throw new RuntimeException("Must use variables in all parts");
		}

		Python_Identifier_Reference initId = (Python_Identifier_Reference) initWhich;
		Python_Identifier_Reference condId = (Python_Identifier_Reference) condWhich;
		Python_Identifier_Reference incrId = (Python_Identifier_Reference) incrWhich;
		String id = initId.getValue();
		if (!condId.getValue().equals(id) || !incrId.getValue().equals(id))
		{
			throw new RuntimeException("Must use the same variable in all parts: cond=" +
					condId.getValue() + " incr=" + incrId.getValue() + " init=" + id);
		}

		// Ok, made it through the gauntlet ....
		Python_Number numb = Python_Number.createNumber(delta);
		Python_Expression deltaExp = new Python_Expression();
		deltaExp.setWhich(numb);
		return generateForRangeMany(initVarExp.variable, init.right, relOper, cond.right, deltaExp, actions, source);
	}

	public static Python_ComplexStatement generateForRangeOne(Python_Variable var, Python_Expression fromExpression,
			RelationalEnum relOp, Python_Expression toExpression, Python_Expression delta,
			Python_ComplexStatement action, AbstractToken source)
	{
		ArrayList<Python_ComplexStatement> actions = new ArrayList<Python_ComplexStatement>();
		actions.add(action);
		return generateForRangeMany(var, fromExpression, relOp, toExpression, delta, actions, source);
	}

	public static Python_ComplexStatement generateForRangeMany(Python_Variable var, Python_Expression fromExpression,
			RelationalEnum relOper, Python_Expression toExpression, Python_Expression delta,
			ArrayList<Python_ComplexStatement> actions, AbstractToken source)
	{
		Python_ForStatement forStmt = new Python_ForStatement();
		forStmt.colon = new PunctuationColon();
		forStmt.forBlock = new Python_StatementBlock();
		Python_MultilineStatement multi = new Python_MultilineStatement();
		multi.statements = new TokenList<Python_ComplexStatement>();
		forStmt.forBlock.setWhich(multi);

		forStmt.what = new Python_ForWhat();
		Python_VariableList varList = new Python_VariableList();
		varList.vars = new SeparatedList<Python_VariableOrList, PunctuationComma>();
		Python_VariableOrList varOrList = new Python_VariableOrList();
		Python_Just_Var justVar = new Python_Just_Var();
		justVar.variable = new SeparatedList<Python_VariableAndSubscript, PunctuationPeriod>();
		Python_VariableAndSubscript varAndSub = new Python_VariableAndSubscript();
		varAndSub.variable = var;
		justVar.variable.addPrimaryElement(varAndSub);
		varOrList.setWhich(justVar);
		varList.vars.addPrimaryElement(varOrList);
		forStmt.what.setWhich(varList);

		for (Python_ComplexStatement stmt : actions)
		{
			if (stmt != null)
			{
				multi.statements.addToken(stmt);
	
				// If the parent block gets the 'while' as the parent, line numbers in the
				// side-by-side will pick up the 'while' instead of the first statement.
				if (forStmt.getTransformationSource() == null)
				{
					forStmt.setTransformationSource(stmt.getTransformationSource());
				}
			}
		}

		SeparatedList<Python_Expression, PunctuationComma> argList = new SeparatedList<Python_Expression, PunctuationComma>();
		argList.addPrimaryElement(fromExpression);

		// range(3,6,1) generates 3,4,5
		// range(6,3,-1) generates 6,5,4
		// Need to add 1 if delta > 0 or delta = null, subtract 1 if delta < 0
		Python_Expression high = toExpression;
		switch (relOper)
		{
		case LESS_EQUALS:
		case GREATER_EQUALS:
			// Have to switch to x+1 or x-1
			AdditiveEnum oper = AdditiveEnum.PLUS;
			if (delta != null)
			{
				AbstractToken whichDelta = delta.getWhich();
				if (whichDelta instanceof Python_Number)
				{
					Python_Number num = (Python_Number) whichDelta; // It is still a string
					if (num.getValue().trim().startsWith("-")) oper = AdditiveEnum.MINUS;
				}
				else
				{
					throw new RuntimeException("need to implement");
				}
			}

			Python_Expression oneExpr = Python_Number.generateNumberExpression("1", null);
			Python_Expression parenExpr = Python_Parenthesized_Expression.generateParentheses(
					toExpression, null);
			Oper2Types types = new Oper2Types(TypeEnum.INTEGER, TypeEnum.INTEGER);
			high = Python_Additive_Expression.generateAdditive(types, parenExpr, oper, oneExpr, null);
			break;
		default:
			// No change needed for =, <>, <= or >=
		}
		argList.addSecondaryElement(new PunctuationComma());
		argList.addPrimaryElement(high);

		if (delta != null)
		{
			argList.addSecondaryElement(new PunctuationComma());
			argList.addPrimaryElement(delta);
		}

		Python_Function_Call fnCall = new Python_Function_Call();
		fnCall.fnName = Python_Variable.newVariable("range");
		fnCall.leftParen = new PunctuationLeftParen();
		fnCall.argList = argList;
		fnCall.rightParen = new PunctuationRightParen();

		Python_Expression rangeExpr = new Python_Expression();
		rangeExpr.setWhich(fnCall);

		forStmt.expressionList = new Python_ExpressionList();
		forStmt.expressionList.expressions = new SeparatedList<Python_Expression, PunctuationComma>();
		forStmt.expressionList.expressions.addPrimaryElement(rangeExpr);

		forStmt.setTransformationSource(source);
		return Python_Generator.wrapStatement(forStmt);
	}
}
