// Copyright Eagle Legacy Modernization LLC, 2010-date
// Added on the shane branch, Dec 2026: a tuple literal, (Thou, 1000)

package com.eagle.programmar.CSharp.Expressions;

import java.util.ArrayList;

import com.eagle.generate.EagleGenerator;
import com.eagle.interpret.EagleInterpreter;
import com.eagle.interpret.EagleRunnable;
import com.eagle.programmar.CSharp.CSharp_Expression;
import com.eagle.programmar.CSharp.Values.CSharp_TupleValue;
import com.eagle.programmar.Generate.ModernGenerator;
import com.eagle.tokens.PrimaryOperator;
import com.eagle.tokens.TokenList;
import com.eagle.tokens.TokenSequence;
import com.eagle.tokens.interfaces.AbstractExpression;
import com.eagle.tokens.interfaces.AbstractStatement;
import com.eagle.tokens.interfaces.AbstractType;
import com.eagle.tokens.interfaces.AbstractVariable;
import com.eagle.tokens.punctuation.PunctuationComma;
import com.eagle.tokens.punctuation.PunctuationLeftParen;
import com.eagle.tokens.punctuation.PunctuationRightParen;
import com.eagle.transform.EagleTransformableExpression;
import com.eagle.transform.EagleTransformer;

public class CSharp_TupleExpression extends PrimaryOperator
		implements EagleRunnable, EagleTransformableExpression
{
	public @S(10) PunctuationLeftParen leftParen;
	public @S(20) @NOSPACE CSharp_Expression first;
	public @S(30) TokenList<CSharp_MoreTupleElements> more;
	public @S(40) @NOSPACE PunctuationRightParen rightParen;

	public static class CSharp_MoreTupleElements extends TokenSequence
	{
		public @S(10) @NOSPACE PunctuationComma comma;
		public @S(20) CSharp_Expression element;
	}

	@Override
	public void interpret(EagleInterpreter interpreter)
	{
		CSharp_TupleValue tuple = new CSharp_TupleValue();
		tuple.addElement(interpreter.getEagleValue(first));
		for (CSharp_MoreTupleElements element : more._elements)
		{
			tuple.addElement(interpreter.getEagleValue(element.element));
		}
		interpreter.pushEagleValue(tuple);
	}

	@Override
	public AbstractExpression transformExpression(EagleTransformer transformer,
			EagleGenerator<AbstractStatement, AbstractExpression, AbstractVariable, AbstractType> generator)
	{
		ArrayList<AbstractExpression> elements = new ArrayList<AbstractExpression>();
		elements.add(transformer.transformExpression(generator, first));
		for (CSharp_MoreTupleElements element : more._elements)
		{
			elements.add(transformer.transformExpression(generator, element.element));
		}
		return ModernGenerator.of(generator, "a tuple").newTupleExpression(elements, this);
	}
}
