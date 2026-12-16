// Copyright Eagle Legacy Modernization LLC, 2010-date
// Original author: Steven A. O'Hara, Aug 14, 2026

package com.eagle.programmar.Lisp.Terminals;

import java.util.ArrayList;

import com.eagle.generate.EagleGenerator;
import com.eagle.generate.TypeEnum;
import com.eagle.interpret.EagleInterpreter;
import com.eagle.math.EagleValue;
import com.eagle.metrics.ArgumentsMetrics;
import com.eagle.programmar.Lisp.Lisp_Expression;
import com.eagle.programmar.Lisp.Lisp_Transform;
import com.eagle.tokens.AbstractToken;
import com.eagle.tokens.TokenList;
import com.eagle.tokens.interfaces.AbstractExpression;
import com.eagle.tokens.interfaces.AbstractStatement;
import com.eagle.tokens.interfaces.AbstractType;
import com.eagle.tokens.interfaces.AbstractVariable;
import com.eagle.tokens.terminals.TerminalLiteralExpression;
import com.eagle.transform.EagleTransformer;

public class Lisp_LiteralExpression extends TerminalLiteralExpression
{
	// The FORMAT directives handled here: ~A (aesthetic), ~D (decimal), ~S (standard, strings in quotes)
	private static final String CODES = "AaDdSs";

	// One piece of a FORMAT control string: either text, or a directive and its argument
	public static class Lisp_FormatPiece
	{
		public String _text = null;
		public char _code = 0;
		public Lisp_Expression _arg = null;

		public boolean isQuoted()
		{
			return _code == 'S' || _code == 's';
		}
	}

	// Same rules as parsePercent(), but remembering which directive each argument had
	public static ArrayList<Lisp_FormatPiece> parseFormat(String fmt, TokenList<Lisp_Expression> argList)
	{
		ArrayList<Lisp_FormatPiece> pieces = new ArrayList<Lisp_FormatPiece>();
		StringBuffer text = new StringBuffer();
		int argIndex = 1; // The first one is the control string itself
		int nc = fmt.length();
		for (int i = 0; i < nc; i++)
		{
			char ch = fmt.charAt(i);
			if (ch != '~' || i + 1 >= nc)
			{
				text.append(ch);
				continue;
			}

			char nextCh = fmt.charAt(i + 1);
			if (nextCh == '~')
			{
				text.append('~');
				i++;
			}
			else if (CODES.indexOf(nextCh) >= 0)
			{
				if (text.length() > 0)
				{
					Lisp_FormatPiece textPiece = new Lisp_FormatPiece();
					textPiece._text = text.toString();
					pieces.add(textPiece);
					text.setLength(0);
				}
				if (argIndex < argList.size())
				{
					Lisp_FormatPiece argPiece = new Lisp_FormatPiece();
					argPiece._code = nextCh;
					argPiece._arg = argList._elements.get(argIndex);
					pieces.add(argPiece);
				}
				argIndex++;
				i++;
			}
			else
			{
				text.append(ch); // Just a single floating ~, keep it
			}
		}

		if (text.length() > 0)
		{
			Lisp_FormatPiece textPiece = new Lisp_FormatPiece();
			textPiece._text = text.toString();
			pieces.add(textPiece);
		}
		return pieces;
	}

	public static String interpret(EagleInterpreter interpreter, TokenList<Lisp_Expression> argList,
			ArgumentsMetrics metrics)
	{
		String fmt = interpreter.getStrValue(argList.first());
		fmt = fmt.replaceAll("~%", "");

		StringBuffer sb = new StringBuffer();
		ArrayList<TypeEnum> argTypes = new ArrayList<TypeEnum>();
		for (Lisp_FormatPiece piece : parseFormat(fmt, argList))
		{
			if (piece._text != null)
			{
				sb.append(piece._text);
				continue;
			}

			EagleValue val = interpreter.getEagleValue(piece._arg);
			argTypes.add(val.getType());
			if (piece.isQuoted() && val.isString())
			{
				sb.append('"' + val.forceStringValue() + '"');
			}
			else
			{
				sb.append(val.forceStringValue());
			}
		}

		if (metrics != null)
		{
			metrics.calledWith(argTypes);
		}
		return sb.toString();
	}

	public static AbstractExpression transform(EagleTransformer transformer,
			EagleGenerator<AbstractStatement, AbstractExpression, AbstractVariable, AbstractType> generator,
			TokenList<Lisp_Expression> argList, ArrayList<TypeEnum> metrics, AbstractToken source)
	{
		Lisp_Expression expr = argList.first();
		AbstractToken which = expr.getWhich();
		if (!(which instanceof Lisp_Literal))
		{
			throw new RuntimeException("Format must be a literal, not " + which);
		}
		Lisp_Literal str = (Lisp_Literal) which;
		String fmt = str.removeQuotes();
		fmt = fmt.replaceAll("~%", "");

		ArrayList<AbstractExpression> pieces = new ArrayList<AbstractExpression>();
		int argIndex = 0;
		for (Lisp_FormatPiece piece : parseFormat(fmt, argList))
		{
			if (piece._text != null)
			{
				pieces.add(generator.newLiteralExpression(piece._text, null));
				continue;
			}

			// ~S shows a string in quotes. If this FORMAT never ran, the type is unknown: show it like ~A
			boolean quoted = piece.isQuoted() && metrics != null && argIndex < metrics.size()
					&& metrics.get(argIndex) == TypeEnum.STRING;
			if (quoted) pieces.add(generator.newLiteralExpression("\"", null));
			pieces.add(Lisp_Transform.transformOperand(transformer, generator, piece._arg));
			if (quoted) pieces.add(generator.newLiteralExpression("\"", null));
			argIndex++;
		}

		AbstractExpression result = generator.newConcatExpression(pieces, source);
		return result;
	}
}
