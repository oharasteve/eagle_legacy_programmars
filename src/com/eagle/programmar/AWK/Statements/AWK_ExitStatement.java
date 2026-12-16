// Copyright Eagle Legacy Modernization, 2010-date
// Original author: Steven A. O'Hara, Aug 9, 2022

package com.eagle.programmar.AWK.Statements;

import com.eagle.interpret.EagleInterpreter;
import com.eagle.interpret.EagleRunnable;
import com.eagle.programmar.AWK.AWK_Expression;
import com.eagle.programmar.AWK.Terminals.AWK_Keyword;
import com.eagle.programmar.AWK.Values.AWK_Value;
import com.eagle.tokens.TokenSequence;
import com.eagle.tokens.interfaces.AbstractStatement;

public class AWK_ExitStatement extends TokenSequence implements AbstractStatement, EagleRunnable
{
	public @S(10) @DOC("#Exit-Statement") AWK_Keyword EXIT = new AWK_Keyword("exit");
	public @S(20) @OPT AWK_Expression code; // Added on the shane branch, Dec 2026

	// Added on the shane branch, Dec 2026: exit stops the program from wherever it is, even inside
	// a function; AWK_Program catches it and runs the END actions (unless it came from one)
	public static class AWK_ExitException extends RuntimeException
	{
		private static final long serialVersionUID = 1L;

		public final Integer _exitCode;

		public AWK_ExitException(Integer exitCode)
		{
			super("exit");
			_exitCode = exitCode;
		}
	}

	@Override
	public void interpret(EagleInterpreter interpreter)
	{
		Integer exitCode = null;
		if (code != null && code.isPresent())
		{
			exitCode = Integer.valueOf((int) AWK_Value.toNumber(interpreter.getEagleValue(code)));
		}
		throw new AWK_ExitException(exitCode);
	}
}
