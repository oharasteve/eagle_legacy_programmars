// Copyright Eagle Legacy Modernization LLC, 2010-date
// Original author: Steven A. O'Hara, Aug 19, 2025

package com.eagle.programmar.Python.Methods;

import com.eagle.generate.EagleGenerator;
import com.eagle.generate.SubscriptEnum;
import com.eagle.generate.SubstringSCEnum;
import com.eagle.interpret.EagleInterpreter;
import com.eagle.interpret.EagleRunnable;
import com.eagle.programmar.Python.Python_Expression;
import com.eagle.programmar.Python.Python_Generator;
import com.eagle.programmar.Python.Python_Variable;
import com.eagle.programmar.Python.Expressions.Python_VariableExpression;
import com.eagle.programmar.Python.Terminals.Python_Keyword;
import com.eagle.tokens.AbstractToken;
import com.eagle.tokens.PrimaryOperator;
import com.eagle.tokens.TokenSequence;
import com.eagle.tokens.interfaces.AbstractExpression;
import com.eagle.tokens.interfaces.AbstractStatement;
import com.eagle.tokens.interfaces.AbstractType;
import com.eagle.tokens.interfaces.AbstractVariable;
import com.eagle.tokens.punctuation.PunctuationComma;
import com.eagle.tokens.punctuation.PunctuationLeftParen;
import com.eagle.tokens.punctuation.PunctuationPeriod;
import com.eagle.tokens.punctuation.PunctuationRightParen;
import com.eagle.transform.EagleTransformableExpression;
import com.eagle.transform.EagleTransformer;

public class Python_StartsWith_Method extends PrimaryOperator
		implements EagleRunnable, EagleTransformableExpression
{
	public @S(10) Python_Variable string;
	public @S(20) @NOSPACE PunctuationPeriod dot;
	public @S(30) @NOSPACE Python_Keyword STARTSWITH = new Python_Keyword("startswith");
	public @S(40) @NOSPACE PunctuationLeftParen leftParen;
	public @S(50) @NOSPACE Python_Expression pattern;
	public @S(60) @OPT @NOSPACE Python_Index_SC scExpr;
	public @S(70) @NOSPACE PunctuationRightParen rightParen;

	public static class Python_Index_SC extends TokenSequence
	{
		public @S(10) PunctuationComma comma;
		public @S(20) Python_Expression start;
	}

	@Override
	public void interpret(EagleInterpreter interpreter)
	{
		String str = interpreter.getStrValue(string);
		String patt = interpreter.getStrValue(pattern);
		if (scExpr != null && scExpr.isPresent())
		{
			// Fixed on the shane branch, Dec 2026: the start is scExpr.start; a negative one counts from the end
			int sc = Python_Find_Method.startIndex(interpreter.getIntValue(scExpr.start), str.length());
			interpreter.pushBool(sc <= str.length() && str.startsWith(patt, sc));
		}
		else
		{
			interpreter.pushBool(str.startsWith(patt));
		}
	}

	@Override
	public AbstractExpression transformExpression(EagleTransformer transformer,
			EagleGenerator<AbstractStatement, AbstractExpression, AbstractVariable, AbstractType> generator)
	{
		AbstractExpression theExpr = generator.newVariableExpression(string.var.getWhich().toString(),
				SubscriptEnum.FIRST_IS_ZERO, null, this);
		AbstractExpression thePattern = transformer.transformExpression(generator, pattern);
		AbstractExpression theSC = null;
		if (scExpr != null && scExpr.isPresent())
		{
			theSC = transformer.transformExpression(generator, scExpr.start);
		}

		return generator.newStartsWithFunction(theExpr, thePattern, theSC,
				SubstringSCEnum.FIRST_CHAR_IS_ZERO, this);
	}

	public static Python_Expression generateStartsWith(Python_Expression expr, Python_Expression patt,
			Python_Expression sc, SubstringSCEnum whichSC, AbstractToken source)
	{
		Python_StartsWith_Method startsFunc = new Python_StartsWith_Method();
		AbstractToken token = expr.getWhich();
		if (!(token instanceof Python_VariableExpression))
		{
			throw new RuntimeException("Python startswith must be a variable, not " + token);
		}

		Python_VariableExpression varExpr = (Python_VariableExpression) token;
		startsFunc.string = varExpr.variable;
		startsFunc.dot = new PunctuationPeriod();
		startsFunc.leftParen = new PunctuationLeftParen();
		startsFunc.pattern = patt;
		if (sc != null)
		{
			startsFunc.scExpr = new Python_Index_SC();
			startsFunc.scExpr.setPresent(true);
			startsFunc.scExpr.comma = new PunctuationComma();
			startsFunc.scExpr.start = sc;
		}
		startsFunc.rightParen = new PunctuationRightParen();

		startsFunc.setTransformationSource(source);
		return Python_Generator.wrapExpression(startsFunc);
	}
}
