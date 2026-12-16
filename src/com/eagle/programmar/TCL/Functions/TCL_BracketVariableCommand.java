// Copyright Eagle Legacy Modernization LLC, 2010-date
// Added on the shane branch, Dec 2026: [$cmd args], a command whose name is in a variable.

package com.eagle.programmar.TCL.Functions;

import java.util.ArrayList;

import com.eagle.interpret.EagleInterpreter;
import com.eagle.interpret.EagleRunnable;
import com.eagle.math.EagleValue;
import com.eagle.programmar.TCL.TCL_Expression;
import com.eagle.programmar.TCL.TCL_Frame;
import com.eagle.programmar.TCL.TCL_List;
import com.eagle.programmar.TCL.TCL_Procedure;
import com.eagle.programmar.TCL.TCL_Word;
import com.eagle.programmar.TCL.Symbols.TCL_Identifier_Reference;
import com.eagle.programmar.TCL.Terminals.TCL_Punctuation;
import com.eagle.tokens.AbstractFunction;
import com.eagle.tokens.PrimaryOperator;
import com.eagle.tokens.TokenList;
import com.eagle.tokens.punctuation.PunctuationLeftBracket;
import com.eagle.tokens.punctuation.PunctuationRightBracket;

public class TCL_BracketVariableCommand extends PrimaryOperator implements EagleRunnable
{
	public @S(10) PunctuationLeftBracket leftBracket;
	public @S(20) TCL_Punctuation dollar = new TCL_Punctuation('$');
	public @S(25) TCL_Identifier_Reference command;
	public @S(30) @OPT TokenList<TCL_Word> callArguments;
	public @S(40) PunctuationRightBracket rightBracket;

	@Override
	public void interpret(EagleInterpreter interpreter)
	{
		String name = TCL_List.toStr(TCL_Frame.getVariable(interpreter, command.getValue()));

		// The variable holds the name of a proc
		AbstractFunction fn = interpreter.findFunction(name);
		if (fn == null)
		{
			throw new RuntimeException("invalid command name \"" + name + "\"");
		}

		ArrayList<EagleValue> args = new ArrayList<EagleValue>();
		if (callArguments != null && callArguments.isPresent())
		{
			for (TCL_Expression expr : callArguments._elements)
			{
				args.add(interpreter.getEagleValue(expr));
			}
		}

		((TCL_Procedure) fn).call(interpreter, args, this);
	}
}
