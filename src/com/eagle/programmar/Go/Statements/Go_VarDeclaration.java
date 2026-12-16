// Copyright Eagle Legacy Modernization LLC, 2010-date
// Added on the shane branch, Dec 2026: var declarations beyond var X = []T {...}: a parenthesised
// block of them, a type and/or an initial value, several names at once (var a, b = 1, 2).

package com.eagle.programmar.Go.Statements;

import java.util.ArrayList;

import com.eagle.interpret.EagleInterpreter;
import com.eagle.interpret.EagleRunnable;
import com.eagle.math.EagleValue;
import com.eagle.programmar.Go.Go_CommentEoln;
import com.eagle.programmar.Go.Go_Expression;
import com.eagle.programmar.Go.Go_Type;
import com.eagle.programmar.Go.Symbols.Go_Variable_Definition;
import com.eagle.programmar.Go.Terminals.Go_EOLN;
import com.eagle.programmar.Go.Terminals.Go_Keyword;
import com.eagle.tokens.SeparatedList;
import com.eagle.tokens.TokenChooser;
import com.eagle.tokens.TokenList;
import com.eagle.tokens.TokenSequence;
import com.eagle.tokens.interfaces.AbstractStatement;
import com.eagle.tokens.punctuation.PunctuationComma;
import com.eagle.tokens.punctuation.PunctuationEquals;
import com.eagle.tokens.punctuation.PunctuationLeftParen;
import com.eagle.tokens.punctuation.PunctuationRightParen;

public class Go_VarDeclaration extends TokenSequence implements AbstractStatement, EagleRunnable
{
	public @S(10) @DOC("#Variable_declarations") Go_Keyword VAR = new Go_Keyword("var");
	public @S(20) Go_VarWhat what;

	public static class Go_VarWhat extends TokenChooser
	{
		public @CHOICE static class Go_VarBlock extends TokenSequence implements EagleRunnable
		{
			public @S(10) PunctuationLeftParen leftParen;
			public @S(20) Go_EOLN eoln1;
			public @S(30) TokenList<Go_VarBlockLine> lines;
			public @S(40) PunctuationRightParen rightParen;
			public @S(50) Go_EOLN eoln2;

			@Override
			public void interpret(EagleInterpreter interpreter)
			{
				for (Go_VarBlockLine line : lines._elements)
				{
					interpreter.tryToInterpret(line);
				}
			}
		}

		public @CHOICE Go_VarSpec XXspec;
	}

	public static class Go_VarBlockLine extends TokenChooser
	{
		public @CHOICE Go_CommentEoln XXcomment;
		public @CHOICE Go_VarSpec XXspec;
	}

	public static class Go_VarSpec extends TokenSequence implements EagleRunnable
	{
		public @S(10) SeparatedList<Go_Variable_Definition, PunctuationComma> names;
		public @S(20) @OPT Go_Type type;
		public @S(30) @OPT Go_VarInit init;
		public @S(40) Go_EOLN eoln;

		public static class Go_VarInit extends TokenSequence
		{
			public @S(10) PunctuationEquals equals;
			public @S(20) SeparatedList<Go_Expression, PunctuationComma> values;
		}

		@Override
		public void interpret(EagleInterpreter interpreter)
		{
			int count = names.getPrimaryCount();
			ArrayList<EagleValue> vals = new ArrayList<EagleValue>();
			if (init != null && init.isPresent())
			{
				if (init.values.getPrimaryCount() != count)
				{
					throw new RuntimeException("Declared " + count + " variables but given "
							+ init.values.getPrimaryCount() + " values");
				}
				for (int i = 0; i < count; i++)
				{
					vals.add(interpreter.getEagleValue(init.values.getPrimaryElement(i)));
				}
			}
			else
			{
				if (type == null || !type.isPresent())
				{
					throw new RuntimeException("A var declaration needs a type or a value");
				}
				for (int i = 0; i < count; i++)
				{
					vals.add(type.zeroValue());
				}
			}

			for (int i = 0; i < count; i++)
			{
				Go_Variable_Definition name = names.getPrimaryElement(i);
				interpreter.defineSymbol(name, name.getValue(), vals.get(i));
			}
		}
	}

	@Override
	public void interpret(EagleInterpreter interpreter)
	{
		interpreter.tryToInterpret(what);
	}
}
