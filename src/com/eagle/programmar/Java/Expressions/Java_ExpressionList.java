// Copyright Eagle Legacy Modernization, 2010-date
// Original author: Steven A. O'Hara, Mar 31, 2024

package com.eagle.programmar.Java.Expressions;

import com.eagle.interpret.EagleInterpreter;
import com.eagle.interpret.EagleRunnable;
import com.eagle.math.EagleArray;
import com.eagle.programmar.Java.Java_ArgumentList;
import com.eagle.programmar.Java.Java_ArgumentList.Java_MoreArguments;
import com.eagle.programmar.Java.Terminals.Java_Comment;
import com.eagle.tokens.PrimaryOperator;
import com.eagle.tokens.TokenList;
import com.eagle.tokens.punctuation.PunctuationLeftBrace;
import com.eagle.tokens.punctuation.PunctuationRightBrace;

public class Java_ExpressionList extends PrimaryOperator implements EagleRunnable
{
	public @S(10) PunctuationLeftBrace leftBrace;
	public @S(20) @OPT TokenList<Java_Comment> comment;
	public @S(30) @OPT @NOSPACE Java_ArgumentList valueList;
	public @S(40) @NOSPACE PunctuationRightBrace rightBrace;

	// Shane branch, Dec 2026: an array initializer, int[] x = {1, 2, 3};
	@Override
	public void interpret(EagleInterpreter interpreter)
	{
		EagleArray array = new EagleArray();

		if (valueList != null && valueList.isPresent())
		{
			array.addValue(interpreter.getEagleValue(valueList.arg));

			if (valueList.moreArgs != null && valueList.moreArgs.isPresent())
			{
				for (Java_MoreArguments more : valueList.moreArgs._elements)
				{
					array.addValue(interpreter.getEagleValue(more.arg));
				}
			}
		}

		interpreter.pushEagleValue(array);
	}
}
