// Copyright Eagle Legacy Modernization LLC, 2010-date
// Added on the shane branch, Dec 2026: do statement while (condition), which runs at least once.

package com.eagle.programmar.AWK.Statements;

import com.eagle.interpret.EagleInterpreter;
import com.eagle.interpret.EagleRunnableWithResult;
import com.eagle.metrics.ForLoopMetric;
import com.eagle.metrics.ForLoopMetrics;
import com.eagle.programmar.AWK.AWK_Expression;
import com.eagle.programmar.AWK.Statements.AWK_WhileStatement.AWK_WhileBlock;
import com.eagle.programmar.AWK.Terminals.AWK_EndOfLine;
import com.eagle.programmar.AWK.Terminals.AWK_Keyword;
import com.eagle.programmar.AWK.Values.AWK_Value;
import com.eagle.tokens.TokenSequence;
import com.eagle.tokens.interfaces.AbstractStatement;
import com.eagle.tokens.punctuation.PunctuationLeftParen;
import com.eagle.tokens.punctuation.PunctuationRightParen;
import com.eagle.tokens.punctuation.PunctuationSemicolon;

public class AWK_DoStatement extends TokenSequence implements AbstractStatement, EagleRunnableWithResult
{
	public @S(10) @DOC("#Do-Statement") AWK_Keyword DO = new AWK_Keyword("do");
	public @S(20) @OPT AWK_EndOfLine eoln1;
	public @S(30) AWK_WhileBlock block;
	public @S(40) @OPT PunctuationSemicolon semicolon;
	public @S(50) @OPT AWK_EndOfLine eoln2;
	public @S(60) AWK_Keyword WHILE = new AWK_Keyword("while");
	public @S(70) PunctuationLeftParen leftParen;
	public @S(80) AWK_Expression condition;
	public @S(90) PunctuationRightParen rightParen;

	private @SKIP ForLoopMetrics _metrics = null;

	@Override
	public Eagle_Statement_Result interpretStatement(EagleInterpreter interpreter)
	{
		if (_metrics == null)
		{
			_metrics = new ForLoopMetrics(interpreter._metrics, DO);
		}
		ForLoopMetric metric = new ForLoopMetric();
		Eagle_Statement_Result result = Eagle_Statement_Result.NORMAL;
		do
		{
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
		while (AWK_Value.getBool(interpreter, condition));
		_metrics.completedLoop(metric, false);
		return result;
	}
}
