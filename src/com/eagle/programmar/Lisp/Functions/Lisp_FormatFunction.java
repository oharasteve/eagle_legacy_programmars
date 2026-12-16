// Copyright Eagle Legacy Modernization LLC, 2010-date
// Original author: Steven A. O'Hara, Jul 27, 2024

package com.eagle.programmar.Lisp.Functions;

import java.util.ArrayList;

import com.eagle.generate.EagleGenerator;
import com.eagle.generate.TypeEnum;
import com.eagle.interpret.EagleInterpreter;
import com.eagle.interpret.EagleRunnable;
import com.eagle.metrics.ArgumentsMetrics;
import com.eagle.programmar.Lisp.Lisp_Expression;
import com.eagle.programmar.Lisp.Terminals.Lisp_Keyword;
import com.eagle.programmar.Lisp.Terminals.Lisp_LiteralExpression;
import com.eagle.tokens.PrimaryOperator;
import com.eagle.tokens.TokenList;
import com.eagle.tokens.interfaces.AbstractExpression;
import com.eagle.tokens.interfaces.AbstractStatement;
import com.eagle.tokens.interfaces.AbstractType;
import com.eagle.tokens.interfaces.AbstractVariable;
import com.eagle.tokens.punctuation.PunctuationLeftParen;
import com.eagle.tokens.punctuation.PunctuationRightParen;
import com.eagle.transform.EagleTransformableStatement;
import com.eagle.transform.EagleTransformer;

public class Lisp_FormatFunction extends PrimaryOperator
		implements EagleRunnable, AbstractStatement, EagleTransformableStatement
{
	public @S(10) PunctuationLeftParen leftParen;
	public @S(20) @DOC("s_format.htm") Lisp_Keyword FORMAT = new Lisp_Keyword("format");
	public @S(30) Lisp_Keyword T = new Lisp_Keyword("T");
	public @S(40) TokenList<Lisp_Expression> argList;
	public @S(50) PunctuationRightParen rightParen;

	private @SKIP ArgumentsMetrics _metrics = null;

	@Override
	public void interpret(EagleInterpreter interpreter)
	{
		if (_metrics == null)
		{
			_metrics = new ArgumentsMetrics(interpreter._metrics, FORMAT.getValue(), FORMAT);
		}
		String value = Lisp_LiteralExpression.interpret(interpreter, argList, _metrics);
		System.out.println(value);
	}

	@Override
	public AbstractStatement transformStatement(EagleTransformer transformer,
			EagleGenerator<AbstractStatement, AbstractExpression, AbstractVariable, AbstractType> generator)
	{
		ArrayList<TypeEnum> metrics = transformer.findArgumentsMetric(FORMAT);
		AbstractExpression line = Lisp_LiteralExpression.transform(transformer, generator, argList, metrics, this);
		return generator.newPrintStatement1(line, TypeEnum.STRING, true, false, this);
	}
}
