// Copyright Eagle Legacy Modernization LLC, 2010-date
// Original author: Steven A. O'Hara, Nov 15, 2014

package com.eagle.programmar.TCL.Terminals;

import java.util.ArrayList;

import com.eagle.generate.EagleGenerator;
import com.eagle.interpret.EagleInterpreter;
import com.eagle.interpret.EagleRunnable;
import com.eagle.metrics.ArgumentsMetrics;
import com.eagle.parsers.EagleFileReader;
import com.eagle.parsers.EagleLineReader;
import com.eagle.programmar.TCL.TCL_Expression;
import com.eagle.tokens.interfaces.AbstractExpression;
import com.eagle.tokens.interfaces.AbstractStatement;
import com.eagle.tokens.interfaces.AbstractType;
import com.eagle.tokens.interfaces.AbstractVariable;
import com.eagle.tokens.terminals.TerminalLiteralExpression;
import com.eagle.tokens.terminals.TerminalLiteralExpression.LiteralPiece;
import com.eagle.tokens.terminals.TerminalLiteralToken;
import com.eagle.transform.EagleTransformableExpression;
import com.eagle.transform.EagleTransformer;

public class TCL_Literal extends TerminalLiteralToken
		implements EagleRunnable, EagleTransformableExpression
{
	public TCL_Literal()
	{
		super("\"", true, '\\', false, false);
	}

	// Shane branch, Dec 2026: a quote inside a [command] does not end the string,
	// as in "<[string trim "  x  "]>", and a string may continue on the next lines.
	@Override
	public boolean parse(EagleFileReader lines)
	{
		if (findStart(lines) == FOUND.EOF) return false;

		EagleLineReader rec = lines.get(_currentLine);
		if (_currentChar >= rec.length() || rec.charAt(_currentChar) != '"') return false;

		StringBuffer sb = new StringBuffer("\"");
		int depth = 0;
		int line = _currentLine;
		int sc = _currentChar + 1;
		while (line < lines.numberLines())
		{
			rec = lines.get(line);
			int recLen = rec.length();
			while (sc < recLen)
			{
				char ch = rec.charAt(sc);
				if (ch == '\\' && sc + 1 < recLen)
				{
					sb.append(ch);
					sb.append(rec.charAt(sc + 1));
					sc += 2;
					continue;
				}
				if (ch == '[')
				{
					depth++;
				}
				else if (ch == ']' && depth > 0)
				{
					depth--;
				}
				else if (ch == '"' && depth == 0)
				{
					sb.append(ch);
					foundIt(line, sc);
					_txt = sb.toString();
					return true;
				}
				sb.append(ch);
				sc++;
			}
			sb.append('\n');
			line++;
			sc = 0;
		}
		return false; // No closing quote
	}

	@Override
	public void interpret(EagleInterpreter interpreter)
	{
		String value = removeQuotes();
		if (value.indexOf('[') >= 0 || value.indexOf('$') >= 0 || value.indexOf('\\') >= 0)
		{
			ArgumentsMetrics metrics = null;
			ArrayList<LiteralPiece> pieces = TCL_LiteralExpression.parseBracketDollar(value);
			value = TerminalLiteralExpression.evaluateLiteral(interpreter, metrics, TCL_Expression.class, pieces);
		}
		interpreter.pushStr(value);
	}

	@Override
	public AbstractExpression transformExpression(EagleTransformer transformer,
			EagleGenerator<AbstractStatement, AbstractExpression, AbstractVariable, AbstractType> generator)
	{
		String value = removeQuotes();
		if (value.indexOf('[') < 0 && value.indexOf('$') < 0)
		{
			return generator.newLiteralExpression(value, this);
		}
		return TCL_LiteralExpression.transform(transformer, generator, value, this);
	}
}
