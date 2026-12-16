// Copyright Eagle Legacy Modernization LLC, 2010-date
// Added on the shane branch, Dec 2026: a, b := 1, 2 and a, b = b, a; every value is computed
// before any variable changes, and _ throws its value away.

package com.eagle.programmar.Go.Statements;

import java.util.ArrayList;

import com.eagle.interpret.EagleInterpreter;
import com.eagle.interpret.EagleRunnable;
import com.eagle.math.EagleValue;
import com.eagle.programmar.Go.Go_Expression;
import com.eagle.programmar.Go.Symbols.Go_Identifier_Reference;
import com.eagle.programmar.Go.Terminals.Go_EOLN;
import com.eagle.programmar.Go.Terminals.Go_PunctuationChoice;
import com.eagle.tokens.SeparatedList;
import com.eagle.tokens.TokenSequence;
import com.eagle.tokens.interfaces.AbstractStatement;
import com.eagle.tokens.punctuation.PunctuationComma;

public class Go_MultipleAssignment extends TokenSequence implements AbstractStatement, EagleRunnable
{
	public @S(10) @DOC("#Assignment_statements") Go_Identifier_Reference first;
	public @S(20) PunctuationComma comma;
	public @S(30) SeparatedList<Go_Identifier_Reference, PunctuationComma> others;
	public @S(40) Go_PunctuationChoice equals = new Go_PunctuationChoice("=", ":=");
	public @S(50) SeparatedList<Go_Expression, PunctuationComma> values;
	public @S(60) Go_EOLN eoln;

	@Override
	public void interpret(EagleInterpreter interpreter)
	{
		ArrayList<Go_Identifier_Reference> vars = new ArrayList<Go_Identifier_Reference>();
		vars.add(first);
		for (int i = 0; i < others.getPrimaryCount(); i++)
		{
			vars.add(others.getPrimaryElement(i));
		}

		if (values.getPrimaryCount() != vars.size())
		{
			throw new RuntimeException("Assigning " + values.getPrimaryCount() + " values to " + vars.size()
					+ " variables");
		}

		ArrayList<EagleValue> vals = new ArrayList<EagleValue>();
		for (int i = 0; i < vars.size(); i++)
		{
			vals.add(interpreter.getEagleValue(values.getPrimaryElement(i)));
		}

		boolean declare = equals.getValue().equals(":=");
		for (int i = 0; i < vars.size(); i++)
		{
			Go_Identifier_Reference var = vars.get(i);
			String name = var.getValue();
			if (name.equals("_")) continue;
			if (declare)
			{
				interpreter.defineSymbol(var, name, vals.get(i));
			}
			else if (interpreter.findSymbol(name) == null)
			{
				Go_BlockStatement.setUndeclared(interpreter, var, name, vals.get(i));
			}
			else
			{
				interpreter.setSymbol(var, name, vals.get(i));
			}
		}
	}
}
