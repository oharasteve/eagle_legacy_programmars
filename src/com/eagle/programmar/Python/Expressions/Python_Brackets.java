// Copyright Eagle Legacy Modernization LLC, 2010-date
// Original author: Steven A. O'Hara, Apr 1, 2024

package com.eagle.programmar.Python.Expressions;

import java.util.ArrayList;

import com.eagle.generate.EagleGenerator;
import com.eagle.interpret.EagleInterpreter;
import com.eagle.interpret.EagleRunnable;
import com.eagle.math.EagleArray;
import com.eagle.programmar.Python.Python_Expression;
import com.eagle.programmar.Python.Python_Generator;
import com.eagle.programmar.Python.Python_List;
import com.eagle.programmar.Python.Python_List.Python_MoreListItem;
import com.eagle.programmar.Python.Python_Syntax.Python_Multiline_Syntax;
import com.eagle.programmar.Python.Terminals.Python_Comment;
import com.eagle.programmar.Python.Terminals.Python_EndOfLine;
import com.eagle.tokens.AbstractToken;
import com.eagle.tokens.PrimaryOperator;
import com.eagle.tokens.TokenList;
import com.eagle.tokens.interfaces.AbstractExpression;
import com.eagle.tokens.interfaces.AbstractStatement;
import com.eagle.tokens.interfaces.AbstractType;
import com.eagle.tokens.interfaces.AbstractVariable;
import com.eagle.tokens.punctuation.PunctuationComma;
import com.eagle.tokens.punctuation.PunctuationLeftBracket;
import com.eagle.tokens.punctuation.PunctuationRightBracket;
import com.eagle.transform.EagleTransformableExpression;
import com.eagle.transform.EagleTransformer;

public class Python_Brackets extends PrimaryOperator
		implements EagleRunnable, EagleTransformableExpression
{
	public @S(10) PunctuationLeftBracket leftBracket;
	public @S(20) @OPT Python_EndOfLine eoln1;
	public @S(30) @OPT TokenList<Python_Comment> comment;
	public @S(40) @OPT Python_EndOfLine eoln2;
	public @S(50) @OPT @NOSPACE @SYNTAX(Python_Multiline_Syntax.class) Python_List list;
	public @S(60) @NOSPACE PunctuationRightBracket rightBracket;

	// A list display, like ["", "I", "II"]
	@Override
	public void interpret(EagleInterpreter interpreter)
	{
		EagleArray values = new EagleArray();
		values.setValues(new ArrayList<>());
		if (list != null && list.isPresent())
		{
			values.addValue(interpreter.getEagleValue(list.expr));
			if (list.moreItems != null && list.moreItems.isPresent())
			{
				for (Python_MoreListItem item : list.moreItems._elements)
				{
					values.addValue(interpreter.getEagleValue(item.expr));
				}
			}
		}
		interpreter.pushEagleValue(values);
	}

	@Override
	public AbstractExpression transformExpression(EagleTransformer transformer,
			EagleGenerator<AbstractStatement, AbstractExpression, AbstractVariable, AbstractType> generator)
	{
		ArrayList<AbstractExpression> exprs = new ArrayList<AbstractExpression>();
		if (list != null && list.isPresent())
		{
			exprs.add(transformer.transformExpression(generator, list.expr));
			if (list.moreItems != null && list.moreItems.isPresent())
			{
				for (Python_MoreListItem more : list.moreItems._elements)
				{
					exprs.add(transformer.transformExpression(generator, more.expr));
				}
			}
		}
		return generator.newArrayExpression(exprs, this);
	}

	public static Python_Expression generateArray(ArrayList<AbstractExpression> exprs,
			AbstractToken source)
	{
		Python_Brackets brack = new Python_Brackets();
		brack.leftBracket = new PunctuationLeftBracket();
		brack.rightBracket = new PunctuationRightBracket();
		brack.list = new Python_List();
		brack.list.setPresent(true);

		for (int i = 0; i < exprs.size(); i++)
		{
			if (i == 0)
			{
				brack.list.expr = (Python_Expression) exprs.get(0);
			}
			else
			{
				if (brack.list.moreItems == null)
				{
					brack.list.moreItems = new TokenList<Python_MoreListItem>();
					brack.list.moreItems.setPresent(true);
				}
				Python_MoreListItem more = new Python_MoreListItem();
				more.comma = new PunctuationComma();
				more.expr = (Python_Expression) exprs.get(i);
				brack.list.moreItems.addToken(more);
			}
		}

		brack.setTransformationSource(source);
		return Python_Generator.wrapExpression(brack);
	}
}
