// Copyright Eagle Legacy Modernization LLC, 2010-date
// Added on the shane branch, Dec 2026: a {braced} word, taken as it is, like {{} I II III}.

package com.eagle.programmar.TCL.Terminals;

import com.eagle.generate.EagleGenerator;
import com.eagle.interpret.EagleInterpreter;
import com.eagle.interpret.EagleRunnable;
import com.eagle.parsers.EagleFileReader;
import com.eagle.parsers.EagleLineReader;
import com.eagle.programmar.TCL.Statements.TCL_ExpressionStatement;
import com.eagle.tokens.AbstractToken;
import com.eagle.tokens.interfaces.AbstractExpression;
import com.eagle.tokens.interfaces.AbstractStatement;
import com.eagle.tokens.interfaces.AbstractType;
import com.eagle.tokens.interfaces.AbstractVariable;
import com.eagle.tokens.terminals.TerminalLiteralToken;
import com.eagle.transform.EagleTransformableExpression;
import com.eagle.transform.EagleTransformer;

// Braces quote a word: no substitution, nested braces balance, and the word may span lines.
// Used where a {list} is not a list of expressions, for example {} or {{} I II}.
public class TCL_BraceWord extends TerminalLiteralToken
		implements EagleRunnable, EagleTransformableExpression
{
	@Override
	public boolean parse(EagleFileReader lines)
	{
		if (findStart(lines) == FOUND.EOF) return false;

		// A braced word is never a command on its own; that is a block
		for (AbstractToken parent = getParent(); parent != null; parent = parent.getParent())
		{
			if (parent instanceof TCL_ExpressionStatement) return false;
			if (parent instanceof AbstractStatement) break;
		}

		EagleLineReader rec = lines.get(_currentLine);
		if (_currentChar >= rec.length() || rec.charAt(_currentChar) != '{') return false;

		StringBuffer sb = new StringBuffer();
		int depth = 0;
		int line = _currentLine;
		int sc = _currentChar;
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
				if (ch == '{')
				{
					depth++;
					if (depth == 1)
					{
						sc++;
						continue;
					}
				}
				else if (ch == '}')
				{
					depth--;
					if (depth == 0)
					{
						foundIt(line, sc);
						_txt = sb.toString();
						return true;
					}
				}
				sb.append(ch);
				sc++;
			}
			sb.append('\n');
			line++;
			sc = 0;
		}
		return false; // No closing brace
	}

	@Override
	public String description()
	{
		return "{braced word}";
	}

	@Override
	public void interpret(EagleInterpreter interpreter)
	{
		interpreter.pushStr(_txt);
	}

	@Override
	public AbstractExpression transformExpression(EagleTransformer transformer,
			EagleGenerator<AbstractStatement, AbstractExpression, AbstractVariable, AbstractType> generator)
	{
		return generator.newLiteralExpression(_txt, this);
	}
}
