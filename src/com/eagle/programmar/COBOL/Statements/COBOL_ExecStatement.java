// Copyright Eagle Legacy Modernization, LLC, 2010-date
// Added on the shane branch, Dec 12, 2026: EXEC CICS / EXEC SQL / EXEC DLI blocks (CardDemo, Legacy-Bench)

package com.eagle.programmar.COBOL.Statements;

import com.eagle.core.EagleSyntax;
import com.eagle.interpret.EagleInterpreter;
import com.eagle.interpret.EagleRunnable;
import com.eagle.parsers.EagleFileReader;
import com.eagle.parsers.EagleLineReader;
import com.eagle.programmar.COBOL.COBOL_AbstractStatement;
import com.eagle.programmar.COBOL.Terminals.COBOL_Keyword;
import com.eagle.tokens.terminals.TerminalLiteralToken;

/**
 * EXEC CICS ... END-EXEC, EXEC SQL ... END-EXEC, EXEC DLI ... END-EXEC. The text between EXEC and
 * END-EXEC belongs to another language (the CICS command language, SQL, DL/I), so it is kept as one
 * opaque token: the program parses, the block is visible in the tree, and nothing pretends to know
 * what is inside it. Interpreting a program stops here with a clear message.
 */
public class COBOL_ExecStatement extends COBOL_AbstractStatement implements EagleRunnable
{
	public @S(10) COBOL_Keyword EXEC = new COBOL_Keyword("EXEC");
	public @S(20) COBOL_ExecBlock block;

	@Override
	public void interpret(EagleInterpreter interpreter)
	{
		throw new RuntimeException("EXEC " + block.getValue().split("\\s+")[0] + " ... END-EXEC is not interpreted");
	}

	/** Everything from the word after EXEC up to and including END-EXEC, across lines. */
	public static class COBOL_ExecBlock extends TerminalLiteralToken
	{
		private static final String END = "END-EXEC";

		@Override
		public boolean parse(EagleFileReader lines)
		{
			if (findStart(lines) == FOUND.EOF) return false;
			EagleSyntax syntax = getSyntax();
			int line = _currentLine;
			int startChar = _currentChar;
			StringBuilder text = new StringBuilder();
			while (line < lines.numberLines())
			{
				EagleLineReader rec = lines.get(line);
				int recLen = syntax.recLen(lines, line);
				String piece = startChar < recLen ? rec.substring(startChar, recLen) : "";
				int at = piece.toUpperCase().indexOf(END);
				if (at >= 0)
				{
					text.append(piece, 0, at + END.length());
					_txt = text.toString().trim();
					foundIt(line, startChar + at + END.length() - 1);
					return true;
				}
				text.append(piece).append('\n');
				line++;
				startChar = syntax._fixedStartColumn;
			}
			return false; // No END-EXEC: not an EXEC block
		}

		@Override
		public String description()
		{
			return "EXEC block up to END-EXEC";
		}
	}
}
