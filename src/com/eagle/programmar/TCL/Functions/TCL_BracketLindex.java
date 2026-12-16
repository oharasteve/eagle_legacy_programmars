// Copyright Eagle Legacy Modernization LLC, 2010-date
// Original author: Steven A. O'Hara, Apr 1, 2024

package com.eagle.programmar.TCL.Functions;

import java.util.ArrayList;

import com.eagle.generate.EagleGenerator;
import com.eagle.generate.SubscriptEnum;
import com.eagle.interpret.EagleInterpreter;
import com.eagle.interpret.EagleRunnable;
import com.eagle.math.EagleString;
import com.eagle.math.EagleValue;
import com.eagle.programmar.TCL.TCL_List;
import com.eagle.programmar.TCL.TCL_Variable;
import com.eagle.programmar.TCL.TCL_Word;
import com.eagle.programmar.TCL.Terminals.TCL_Keyword;
import com.eagle.tokens.PrimaryOperator;
import com.eagle.tokens.interfaces.AbstractExpression;
import com.eagle.tokens.interfaces.AbstractStatement;
import com.eagle.tokens.interfaces.AbstractType;
import com.eagle.tokens.interfaces.AbstractVariable;
import com.eagle.tokens.punctuation.PunctuationLeftBracket;
import com.eagle.tokens.punctuation.PunctuationRightBracket;
import com.eagle.transform.EagleTransformableExpression;
import com.eagle.transform.EagleTransformer;

public class TCL_BracketLindex extends PrimaryOperator
		implements EagleRunnable, EagleTransformableExpression
{
	public @S(10) PunctuationLeftBracket leftBracket;
	public @S(20) TCL_Keyword LINDEX = new TCL_Keyword("lindex");
	public @S(30) TCL_Variable arrayVar;
	public @S(40) TCL_Word index;
	public @S(50) PunctuationRightBracket rightBracket;

	@Override
	public void interpret(EagleInterpreter interpreter)
	{
		EagleValue list = interpreter.getEagleValue(arrayVar);
		interpreter.pushEagleValue(element(list, interpreter.getStrValue(index)));
	}

	// Any string is also a list; an index out of range gives an empty string
	public static EagleValue element(EagleValue listValue, String index)
	{
		ArrayList<EagleValue> list = TCL_List.toList(listValue);
		int i = TCL_List.index(index, list.size());
		if (i < 0 || i >= list.size())
		{
			return new EagleString("");
		}
		return list.get(i);
	}

	@Override
	public AbstractExpression transformExpression(EagleTransformer transformer,
			EagleGenerator<AbstractStatement, AbstractExpression, AbstractVariable, AbstractType> generator)
	{
		AbstractExpression indexExpr = transformer.transformExpression(generator, index);
		return generator.newVariableExpression(arrayVar.id.getValue(),
				SubscriptEnum.FIRST_IS_ZERO, indexExpr, this);
	}
}
