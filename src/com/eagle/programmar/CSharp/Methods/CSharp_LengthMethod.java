// Copyright Eagle Legacy Modernization, 2010-date
// Original author: Steven A. O'Hara, Jul 2, 2024

package com.eagle.programmar.CSharp.Methods;

import java.util.ArrayList;

import com.eagle.generate.EagleGenerator;
import com.eagle.interpret.EagleInterpreter;
import com.eagle.interpret.EagleRunnable;
import com.eagle.math.EagleArray;
import com.eagle.math.EagleValue;
import com.eagle.programmar.CSharp.CSharp_Expression;
import com.eagle.programmar.CSharp.CSharp_Generator;
import com.eagle.programmar.CSharp.Terminals.CSharp_Keyword;
import com.eagle.tokens.AbstractToken;
import com.eagle.tokens.PrecedenceOperator;
import com.eagle.tokens.interfaces.AbstractExpression;
import com.eagle.tokens.interfaces.AbstractStatement;
import com.eagle.tokens.interfaces.AbstractType;
import com.eagle.tokens.interfaces.AbstractVariable;
import com.eagle.tokens.punctuation.PunctuationPeriod;
import com.eagle.transform.EagleTransformableExpression;
import com.eagle.transform.EagleTransformer;

public class CSharp_LengthMethod extends PrecedenceOperator
		implements EagleRunnable, EagleTransformableExpression
{
	public @S(10) CSharp_Expression expression = new CSharp_Expression(this, AllowedPrecedence.ATLEAST);
	public @S(20) @NOSPACE PunctuationPeriod dot;
	public @S(30) @NOSPACE CSharp_Keyword LENGTH = new CSharp_Keyword("Length");

	@Override
	public void interpret(EagleInterpreter interpreter)
	{
		// Changed on the shane branch, Dec 2026: an array's Length as well as a string's
		EagleValue value = interpreter.getEagleValue(expression);
		if (value.isArray())
		{
			ArrayList<EagleValue> values = ((EagleArray) value).getArrayValue();
			interpreter.pushInt(values == null ? 0 : values.size());
			return;
		}
		String leftStr = value.forceStringValue();
		interpreter.pushInt(leftStr.length());
	}

	@Override
	public AbstractExpression transformExpression(EagleTransformer transformer,
			EagleGenerator<AbstractStatement, AbstractExpression, AbstractVariable, AbstractType> generator)
	{
		AbstractExpression theExpr = transformer.transformExpression(generator, expression);
		return generator.newLengthFunction(theExpr, this);
	}

	public static CSharp_Expression generateLength(CSharp_Expression expr, AbstractToken source)
	{
		CSharp_LengthMethod lenMeth = new CSharp_LengthMethod();
		lenMeth.dot = new PunctuationPeriod();
		lenMeth.expression = expr;
		lenMeth.setTransformationSource(source);
		return CSharp_Generator.wrapExpression(lenMeth);
	}
}
