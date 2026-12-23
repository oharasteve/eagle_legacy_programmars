// Copyright Eagle Legacy Modernization LLC, 2010-date
// Original author: Steven A. O'Hara, Apr 1, 2024

package com.eagle.programmar.Python.Expressions;

import java.util.ArrayList;

import com.eagle.generate.EagleGenerator;
import com.eagle.interpret.EagleInterpreter;
import com.eagle.interpret.EagleRunnable;
import com.eagle.parsers.ParserManager;
import com.eagle.programmar.Python.Python_Expression;
import com.eagle.programmar.Python.Python_Generator;
import com.eagle.programmar.Python.Terminals.Python_Literal;
import com.eagle.programmar.Python.Terminals.Python_LiteralExpression;
import com.eagle.tokens.AbstractToken;
import com.eagle.tokens.PrimaryOperator;
import com.eagle.tokens.TokenList;
import com.eagle.tokens.interfaces.AbstractExpression;
import com.eagle.tokens.interfaces.AbstractStatement;
import com.eagle.tokens.interfaces.AbstractType;
import com.eagle.tokens.interfaces.AbstractVariable;
import com.eagle.tokens.terminals.TerminalLiteralExpression.LiteralPiece;
import com.eagle.transform.EagleTransformableExpression;
import com.eagle.transform.EagleTransformer;

public class Python_Literals extends PrimaryOperator
		implements EagleRunnable, EagleTransformableExpression
{
	public @S(10) TokenList<Python_Literal> literals;

	// Added on the shane branch, Dec 2026: f-strings, parsed once into text and expressions
	private @SKIP ArrayList<ArrayList<LiteralPiece>> _pieces = null;

	private ArrayList<LiteralPiece> formattedPieces(int i, ParserManager parser)
	{
		if (_pieces == null)
		{
			_pieces = new ArrayList<ArrayList<LiteralPiece>>();
			for (Python_Literal literal : literals._elements)
			{
				_pieces.add(literal.isFormatted() ? Python_LiteralExpression.parseFormatted(literal, parser) : null);
			}
		}
		return _pieces.get(i);
	}

	private boolean anyFormatted()
	{
		for (Python_Literal literal : literals._elements)
		{
			if (literal.isFormatted()) return true;
		}
		return false;
	}

	@Override
	public void interpret(EagleInterpreter interpreter)
	{
		if (literals._elements.size() == 1 && !anyFormatted())
		{
			Python_Literal literal = literals._elements.get(0);
			interpreter.pushStr(literal.removeQuotes());
		}
		else
		{
			// Adjacent literals are joined, like "abc" f"{x}"
			StringBuffer sb = new StringBuffer();
			for (int i = 0; i < literals._elements.size(); i++)
			{
				Python_Literal literal = literals._elements.get(i);
				ArrayList<LiteralPiece> pieces = formattedPieces(i, interpreter._parser);
				if (pieces != null)
				{
					sb.append(Python_LiteralExpression.interpret(interpreter, pieces));
				}
				else
				{
					sb.append(literal.removeQuotes());
				}
			}
			interpreter.pushStr(sb.toString());
		}
	}

	@Override
	public AbstractExpression transformExpression(EagleTransformer transformer,
			EagleGenerator<AbstractStatement, AbstractExpression, AbstractVariable, AbstractType> generator)
	{
		if (literals._elements.size() == 1 && !anyFormatted())
		{
			Python_Literal literal = literals._elements.get(0);
			return literal.transformExpression(transformer, generator);
		}

		// Added on the shane branch, Dec 2026: adjacent literals and f-strings become one concatenation
		ArrayList<LiteralPiece> all = new ArrayList<LiteralPiece>();
		for (int i = 0; i < literals._elements.size(); i++)
		{
			Python_Literal literal = literals._elements.get(i);
			ArrayList<LiteralPiece> pieces = formattedPieces(i, generator._parser);
			if (pieces != null)
			{
				all.addAll(pieces);
			}
			else
			{
				all.add(LiteralPiece.addText(literal.removeQuotes()));
			}
		}
		return Python_LiteralExpression.transform(transformer, generator, all, this);
	}

	public static Python_Literals generateLiterals(String txt, AbstractToken source)
	{
		String val = txt;
		Python_Literal lit1 = Python_Literal.generateLiteral(val, source);
		Python_Literals lits = new Python_Literals();
		lits.literals = new TokenList<Python_Literal>();
		lits.literals.addToken(lit1);
		lits.setTransformationSource(source);
		return lits;
	}

	public static Python_Expression generateLiteralsExpression(String txt, AbstractToken source)
	{
		Python_Literals lit = generateLiterals(txt, source);
		return Python_Generator.wrapExpression(lit);
	}
}
