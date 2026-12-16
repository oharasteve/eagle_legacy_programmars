// Copyright Eagle Legacy Modernization LLC, 2010-date
// Original author: Steven A. O'Hara, Jun 2, 2026

package com.eagle.programmar.Haskell.Statements;

import com.eagle.generate.EagleGenerator;
import com.eagle.generate.TypeEnum;
import com.eagle.interpret.EagleInterpreter;
import com.eagle.interpret.EagleRunnable;
import com.eagle.programmar.Haskell.Haskell_Expression;
import com.eagle.programmar.Haskell.Functions.Haskell_UnlinesFunction;
import com.eagle.programmar.Haskell.Terminals.Haskell_KeywordChoice;
import com.eagle.programmar.Haskell.Terminals.Haskell_Punctuation;
import com.eagle.tokens.TokenSequence;
import com.eagle.tokens.interfaces.AbstractExpression;
import com.eagle.tokens.interfaces.AbstractStatement;
import com.eagle.tokens.interfaces.AbstractType;
import com.eagle.tokens.interfaces.AbstractVariable;
import com.eagle.transform.EagleTransformableStatement;
import com.eagle.transform.EagleTransformer;

public class Haskell_PutStrStatement extends TokenSequence
		implements EagleRunnable, EagleTransformableStatement
{
	public @S(10) Haskell_KeywordChoice PUTSTR = new Haskell_KeywordChoice("putStr", "putStrLn");
	public @S(20) @OPT Haskell_Punctuation dollar = new Haskell_Punctuation("$");
	public @S(30) Haskell_Expression expression;
	
	@Override
	public void interpret(EagleInterpreter interpreter)
	{
		String txt = interpreter.getStrValue(expression);
		System.out.println(txt);
	}

	// Added on the shane branch, Dec 2026: putStr and putStrLn
	@Override
	public AbstractStatement transformStatement(EagleTransformer transformer,
			EagleGenerator<AbstractStatement, AbstractExpression, AbstractVariable, AbstractType> generator)
	{
		boolean newLine = PUTSTR.getValue().equals("putStrLn");
		if (expression.getWhich() instanceof Haskell_UnlinesFunction)
		{
			Haskell_UnlinesFunction unlines = (Haskell_UnlinesFunction) expression.getWhich();
			return unlines.transformPrint(transformer, generator, newLine, this);
		}
		AbstractExpression line = transformer.transformExpression(generator, expression);
		return generator.newPrintStatement1(line, TypeEnum.STRING, newLine, false, this);
	}
}
