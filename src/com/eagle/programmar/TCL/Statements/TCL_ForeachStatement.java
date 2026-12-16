// Copyright Eagle Legacy Modernization LLC, 2010-date
// Added on the shane branch, Dec 2026: foreach varList list ?varList list ...? body

package com.eagle.programmar.TCL.Statements;

import java.util.ArrayList;

import com.eagle.interpret.EagleInterpreter;
import com.eagle.interpret.EagleRunnableWithResult;
import com.eagle.math.EagleString;
import com.eagle.math.EagleValue;
import com.eagle.programmar.TCL.TCL_Element.TCL_Statement;
import com.eagle.programmar.TCL.TCL_Frame;
import com.eagle.programmar.TCL.TCL_List;
import com.eagle.programmar.TCL.TCL_Word;
import com.eagle.programmar.TCL.Symbols.TCL_Identifier_Reference;
import com.eagle.programmar.TCL.Terminals.TCL_Keyword;
import com.eagle.tokens.TokenChooser;
import com.eagle.tokens.TokenList;
import com.eagle.tokens.TokenSequence;
import com.eagle.tokens.interfaces.AbstractStatement;
import com.eagle.tokens.punctuation.PunctuationLeftBrace;
import com.eagle.tokens.punctuation.PunctuationRightBrace;

// Each turn takes the next element of each list for each of its variables;
// the loop runs until the longest list is used up, and missing elements are empty.
public class TCL_ForeachStatement extends TokenSequence
		implements AbstractStatement, EagleRunnableWithResult
{
	public @S(10) @DOC("TclCmd/foreach.html") TCL_Keyword FOREACH = new TCL_Keyword("foreach");
	public @S(20) TokenList<TCL_ForeachClause> clauses;
	public @S(30) TCL_Statement body;

	public static class TCL_ForeachClause extends TokenSequence
	{
		public @S(10) TCL_ForeachVariables vars;
		public @S(20) TCL_Word list;
	}

	public static class TCL_ForeachVariables extends TokenChooser
	{
		public @CHOICE TCL_ForeachVariableList XXvariableList;
		public @CHOICE TCL_Identifier_Reference XXvariable;
	}

	public static class TCL_ForeachVariableList extends TokenSequence
	{
		public @S(10) PunctuationLeftBrace leftBrace;
		public @S(20) TokenList<TCL_Identifier_Reference> vars;
		public @S(30) PunctuationRightBrace rightBrace;
	}

	private static ArrayList<TCL_Identifier_Reference> variables(TCL_ForeachVariables vars)
	{
		ArrayList<TCL_Identifier_Reference> result = new ArrayList<TCL_Identifier_Reference>();
		if (vars.getWhich() instanceof TCL_ForeachVariableList)
		{
			result.addAll(((TCL_ForeachVariableList) vars.getWhich()).vars._elements);
		}
		else
		{
			result.add((TCL_Identifier_Reference) vars.getWhich());
		}
		return result;
	}

	@Override
	public Eagle_Statement_Result interpretStatement(EagleInterpreter interpreter)
	{
		// Evaluate all the lists first, and count the turns
		ArrayList<ArrayList<TCL_Identifier_Reference>> varLists = new ArrayList<ArrayList<TCL_Identifier_Reference>>();
		ArrayList<ArrayList<EagleValue>> lists = new ArrayList<ArrayList<EagleValue>>();
		int turns = 0;
		for (TCL_ForeachClause clause : clauses._elements)
		{
			ArrayList<TCL_Identifier_Reference> vars = variables(clause.vars);
			ArrayList<EagleValue> list = TCL_List.toList(interpreter.getEagleValue(clause.list));
			varLists.add(vars);
			lists.add(list);
			turns = Math.max(turns, (list.size() + vars.size() - 1) / vars.size());
		}

		Eagle_Statement_Result result = Eagle_Statement_Result.NORMAL;
		for (int turn = 0; turn < turns; turn++)
		{
			for (int c = 0; c < lists.size(); c++)
			{
				ArrayList<TCL_Identifier_Reference> vars = varLists.get(c);
				ArrayList<EagleValue> list = lists.get(c);
				for (int v = 0; v < vars.size(); v++)
				{
					int i = turn * vars.size() + v;
					EagleValue val = (i < list.size()) ? list.get(i) : new EagleString("");
					TCL_Identifier_Reference var = vars.get(v);
					TCL_Frame.setVariable(interpreter, var, var.getValue(), val);
				}
			}

			result = interpreter.tryToInterpret(body);
			if (result == Eagle_Statement_Result.BREAK)
			{
				result = Eagle_Statement_Result.NORMAL;
				break;
			}
			else if (result == Eagle_Statement_Result.CONTINUE)
			{
				result = Eagle_Statement_Result.NORMAL;
			}
			else if (result == Eagle_Statement_Result.RETURN)
			{
				break;
			}
		}

		TCL_Frame.setResult(interpreter, null);	// foreach itself has an empty result
		return result;
	}
}
