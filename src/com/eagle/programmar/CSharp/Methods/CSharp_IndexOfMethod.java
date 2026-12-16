// Copyright Eagle Legacy Modernization LLC, 2010-date
// Original author: Steven A. O'Hara, Jun 16, 2025

package com.eagle.programmar.CSharp.Methods;

import com.eagle.generate.SubstringSCEnum;
import com.eagle.interpret.EagleInterpreter;
import com.eagle.interpret.EagleRunnable;
import com.eagle.programmar.CSharp.CSharp_Expression;
import com.eagle.programmar.CSharp.CSharp_Generator;
import com.eagle.programmar.CSharp.CSharp_Variable;
import com.eagle.programmar.CSharp.Terminals.CSharp_Keyword;
import com.eagle.tokens.AbstractToken;
import com.eagle.tokens.PrimaryOperator;
import com.eagle.tokens.TokenSequence;
import com.eagle.tokens.punctuation.PunctuationComma;
import com.eagle.tokens.punctuation.PunctuationLeftParen;
import com.eagle.tokens.punctuation.PunctuationPeriod;
import com.eagle.tokens.punctuation.PunctuationRightParen;

public class CSharp_IndexOfMethod extends PrimaryOperator
		implements EagleRunnable
{
	public @S(10) CSharp_Variable string;
	public @S(20) @NOSPACE PunctuationPeriod dot;
	public @S(30) @NOSPACE CSharp_Keyword INDEXOF = new CSharp_Keyword("IndexOf");
	public @S(40) @NOSPACE PunctuationLeftParen leftParen;
	public @S(50) @NOSPACE CSharp_Expression pattern;
	public @S(60) @OPT @NOSPACE CSharp_Index_SC scExpr;
	public @S(70) @NOSPACE PunctuationRightParen rightParen;

	public static class CSharp_Index_SC extends TokenSequence
	{
		public @S(10) PunctuationComma comma;
		public @S(20) CSharp_Expression start;
	}

	@Override
	public void interpret(EagleInterpreter interpreter)
	{
		String str = interpreter.getStrValue(string);
		String patt = interpreter.getStrValue(pattern);
		if (scExpr != null && scExpr.isPresent() && CSharp_StringComparison.isComparison(scExpr.start))
		{
			// Added on the shane branch, Dec 2026: IndexOf(pattern, StringComparison.X)
			if (CSharp_StringComparison.ignoresCase(scExpr.start))
			{
				interpreter.pushInt(str.toLowerCase().indexOf(patt.toLowerCase()));
			}
			else
			{
				interpreter.pushInt(str.indexOf(patt));
			}
		}
		else if (scExpr != null && scExpr.isPresent())
		{
			int sc = interpreter.getIntValue(scExpr.start);
			interpreter.pushInt(str.indexOf(patt, sc));
		}
		else
		{
			interpreter.pushInt(str.indexOf(patt));
		}
	}

	public static CSharp_Expression generateIndexOf(CSharp_Variable str, CSharp_Expression patt,
			CSharp_Expression sc, SubstringSCEnum whichSC, AbstractToken source)
	{
		CSharp_IndexOfMethod indexMeth = new CSharp_IndexOfMethod();
		indexMeth.string = str;
		indexMeth.dot = new PunctuationPeriod();
		indexMeth.leftParen = new PunctuationLeftParen();
		indexMeth.pattern = patt;
		if (sc != null)
		{
			indexMeth.scExpr = new CSharp_Index_SC();
			indexMeth.scExpr.setPresent(true);
			indexMeth.scExpr.comma = new PunctuationComma();
			indexMeth.scExpr.start = sc;
		}
		indexMeth.rightParen = new PunctuationRightParen();

		indexMeth.setTransformationSource(source);
		return CSharp_Generator.wrapExpression(indexMeth);
	}
}
