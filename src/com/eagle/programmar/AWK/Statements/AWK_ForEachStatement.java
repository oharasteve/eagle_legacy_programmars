// Copyright Eagle Legacy Modernization, LLC, 2010-date
// Original author: Steven A. O'Hara, Sep 22, 2025

package com.eagle.programmar.AWK.Statements;

import com.eagle.interpret.EagleInterpreter;
import com.eagle.interpret.EagleRunnableWithResult;
import com.eagle.math.EagleString;
import com.eagle.metrics.ForLoopMetric;
import com.eagle.metrics.ForLoopMetrics;
import com.eagle.programmar.AWK.AWK_Action;
import com.eagle.programmar.AWK.AWK_Expression;
import com.eagle.programmar.AWK.AWK_Statements.AWK_Statement;
import com.eagle.programmar.AWK.AWK_Variable;
import com.eagle.programmar.AWK.Expressions.AWK_VariableExpression;
import com.eagle.programmar.AWK.Terminals.AWK_EndOfLine;
import com.eagle.programmar.AWK.Terminals.AWK_Keyword;
import com.eagle.programmar.AWK.Values.AWK_Array;
import com.eagle.tokens.TokenChooser;
import com.eagle.tokens.TokenSequence;
import com.eagle.tokens.punctuation.PunctuationLeftParen;
import com.eagle.tokens.punctuation.PunctuationRightParen;

public class AWK_ForEachStatement extends TokenSequence implements EagleRunnableWithResult
{
	public @S(10) @DOC("#For-Statement") AWK_Keyword FOR = new AWK_Keyword("for");
	public @S(20) PunctuationLeftParen leftParen;
	public @S(30) AWK_Variable var;
	public @S(40) AWK_Keyword IN = new AWK_Keyword("in");
	public @S(50) AWK_Expression value;
	public @S(60) PunctuationRightParen rightParen;
	public @S(70) @OPT AWK_EndOfLine eoln;
	public @S(80) AWK_ForEachBlock block;

	private @SKIP ForLoopMetrics _metrics = null;

	public static class AWK_ForEachBlock extends TokenChooser
	{
		public @CHOICE AWK_Statement XXstmt;
		public @CHOICE AWK_Action XXactions;
	}

	// Added on the shane branch, Dec 2026: for (k in a) gives k each subscript of a, as a string,
	// in the order the elements were added (real AWK uses its hash order, which is unspecified)
	@Override
	public Eagle_Statement_Result interpretStatement(EagleInterpreter interpreter)
	{
		if (!(value.getWhich() instanceof AWK_VariableExpression))
		{
			throw new RuntimeException("for (... in ...) needs an array: " + value);
		}
		AWK_Variable arrayVar = ((AWK_VariableExpression) value.getWhich()).variable;
		AWK_Array array = arrayVar.arrayFor(interpreter, arrayVar);
		if (_metrics == null)
		{
			_metrics = new ForLoopMetrics(interpreter._metrics, FOR);
		}
		ForLoopMetric metric = new ForLoopMetric();

		Eagle_Statement_Result result = Eagle_Statement_Result.NORMAL;
		for (String key : array.keys())
		{
			if (!array.contains(key)) continue; // Deleted by the loop
			var.store(interpreter, this, new EagleString(key));
			metric.iterate();
			result = interpreter.tryToInterpret(block);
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
}
