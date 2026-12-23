// Copyright Eagle Legacy Modernization LLC, 2010-date
// Original author: Steven A. O'Hara, Jun 16, 2025

package com.eagle.programmar.Java.Methods;

import com.eagle.generate.EagleGenerator;
import com.eagle.generate.SubstringSCEnum;
import com.eagle.interpret.EagleInterpreter;
import com.eagle.interpret.EagleRunnable;
import com.eagle.programmar.Java.Java_Expression;
import com.eagle.programmar.Java.Java_Generator;
import com.eagle.programmar.Java.Java_Variable;
import com.eagle.programmar.Java.Symbols.Java_Identifier_Reference;
import com.eagle.programmar.Java.Terminals.Java_Keyword;
import com.eagle.tokens.AbstractToken;
import com.eagle.programmar.Java.Expressions.Java_VariableExpression;
import com.eagle.tokens.PrecedenceOperator;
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

// Shane branch, Dec 2026: a precedence operator now, as startsWith is; as a primary it never
// matched, because the plain variable before the dot is always matched first.
public class Java_IndexOfMethod extends PrecedenceOperator
		implements EagleRunnable, EagleTransformableExpression
{
	public @S(10) Java_Expression string = new Java_Expression(this, AllowedPrecedence.ATLEAST);
	public @S(20) @NOSPACE PunctuationPeriod dot;
	public @S(30) @NOSPACE Java_Keyword INDEXOF = new Java_Keyword("indexOf");
	public @S(40) @NOSPACE PunctuationLeftParen leftParen;
	public @S(50) @NOSPACE Java_Expression pattern;
	public @S(60) @OPT @NOSPACE Java_Index_SC scExpr;
	public @S(70) @NOSPACE PunctuationRightParen rightParen;

	public static class Java_Index_SC extends TokenSequence
	{
		public @S(10) PunctuationComma comma;
		public @S(20) Java_Expression start;
	}

	@Override
	public void interpret(EagleInterpreter interpreter)
	{
		String str = interpreter.getStrValue(string);
		String patt = interpreter.getStrValue(pattern);
		if (scExpr != null && scExpr.isPresent())
		{
			int sc = interpreter.getIntValue(scExpr.start);
			interpreter.pushInt(str.indexOf(patt, sc));
		}
		else
		{
			interpreter.pushInt(str.indexOf(patt));
		}
	}

	@Override
	public AbstractExpression transformExpression(EagleTransformer transformer,
			EagleGenerator<AbstractStatement, AbstractExpression, AbstractVariable, AbstractType> generator)
	{
		// The generators find a pattern in a named string variable
		if (!(string.getWhich() instanceof Java_VariableExpression))
		{
			throw new RuntimeException("Please make indexOf on " + string + " transformable");
		}
		Java_Variable var = ((Java_VariableExpression) string.getWhich()).variable;
		if (!(var.firstId.getWhich() instanceof Java_Identifier_Reference)
				|| (var.subscript != null && var.subscript.size() > 0))
		{
			throw new RuntimeException("Please make indexOf on " + string + " transformable");
		}
		String name = ((Java_Identifier_Reference) var.firstId.getWhich()).getValue();
		AbstractExpression thePattern = transformer.transformExpression(generator, pattern);
		AbstractExpression theSC = null;
		if (scExpr != null && scExpr.isPresent())
		{
			theSC = transformer.transformExpression(generator, scExpr.start);
		}
		return generator.newIndexOfFunction(generator.newVariable(name), thePattern, theSC,
				SubstringSCEnum.FIRST_CHAR_IS_ZERO, this);
	}

	public static Java_Expression generateIndexOf(Java_Variable str, Java_Expression patt,
			Java_Expression sc, SubstringSCEnum whichSC, AbstractToken source)
	{
		Java_IndexOfMethod indexMeth = new Java_IndexOfMethod();
		Java_VariableExpression varExpr = new Java_VariableExpression();
		varExpr.variable = str;
		indexMeth.string = Java_Generator.wrapExpression(varExpr);
		indexMeth.dot = new PunctuationPeriod();
		indexMeth.leftParen = new PunctuationLeftParen();
		indexMeth.pattern = patt;
		if (sc != null)
		{
			indexMeth.scExpr = new Java_Index_SC();
			indexMeth.scExpr.setPresent(true);
			indexMeth.scExpr.comma = new PunctuationComma();
			indexMeth.scExpr.start = sc;
		}
		indexMeth.rightParen = new PunctuationRightParen();

		indexMeth.setTransformationSource(source);
		return Java_Generator.wrapExpression(indexMeth);
	}
}
