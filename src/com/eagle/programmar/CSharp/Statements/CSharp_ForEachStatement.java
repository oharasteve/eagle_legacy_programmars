// Copyright Eagle Legacy Modernization LLC, 2010-date
// Original author: Steven A. O'Hara, Oct 6, 2011

package com.eagle.programmar.CSharp.Statements;

import java.util.ArrayList;

import com.eagle.generate.EagleGenerator;
import com.eagle.interpret.EagleInterpreter;
import com.eagle.interpret.EagleRunnableWithResult;
import com.eagle.math.EagleArray;
import com.eagle.math.EagleString;
import com.eagle.math.EagleValue;
import com.eagle.programmar.CSharp.CSharp_Expression;
import com.eagle.programmar.CSharp.CSharp_Statement;
import com.eagle.programmar.CSharp.CSharp_Syntax;
import com.eagle.programmar.CSharp.CSharp_Type;
import com.eagle.programmar.CSharp.Statements.CSharp_ForEachStatement.CSharp_ForEachVariables.CSharp_ForEachDeconstruction;
import com.eagle.programmar.CSharp.Statements.CSharp_ForEachStatement.CSharp_ForEachVariables.CSharp_ForEachTypedVariable;
import com.eagle.programmar.CSharp.Symbols.CSharp_Variable_Definition;
import com.eagle.programmar.CSharp.Terminals.CSharp_Comment;
import com.eagle.programmar.CSharp.Terminals.CSharp_Keyword;
import com.eagle.programmar.CSharp.Values.CSharp_TupleValue;
import com.eagle.programmar.Generate.ModernGenerator;
import com.eagle.scope.EagleScope;
import com.eagle.scope.EagleScope.EagleScopeInterface;
import com.eagle.tokens.AbstractToken;
import com.eagle.tokens.SeparatedList;
import com.eagle.tokens.TokenChooser;
import com.eagle.tokens.TokenSequence;
import com.eagle.tokens.interfaces.AbstractExpression;
import com.eagle.tokens.interfaces.AbstractStatement;
import com.eagle.tokens.interfaces.AbstractType;
import com.eagle.tokens.interfaces.AbstractVariable;
import com.eagle.tokens.punctuation.PunctuationComma;
import com.eagle.tokens.punctuation.PunctuationLeftParen;
import com.eagle.tokens.punctuation.PunctuationRightParen;
import com.eagle.transform.EagleTransformableStatement;
import com.eagle.transform.EagleTransformer;

public class CSharp_ForEachStatement extends TokenSequence
		implements EagleRunnableWithResult, AbstractStatement, EagleScopeInterface, EagleTransformableStatement
{
	public @S(10) @NEWLINE @DOC("statements/iteration-statements") CSharp_Keyword FOREACH = new CSharp_Keyword(
			"foreach");
	public @S(20) @NOSPACE PunctuationLeftParen leftParen;
	public @S(30) CSharp_ForEachVariables forVars;
	public @S(50) CSharp_Keyword IN = new CSharp_Keyword("in");
	public @S(60) CSharp_Expression collection;
	public @S(70) @NOSPACE PunctuationRightParen rightParen;
	public @S(80) @OPT CSharp_Comment comment;
	public @S(90) CSharp_Statement action;

	// Changed on the shane branch, Dec 2026: the loop variable is defined here, and a tuple can be
	// taken apart: foreach (var (table, scale) in places)
	public static class CSharp_ForEachVariables extends TokenChooser
	{
		public @CHOICE static class CSharp_ForEachDeconstruction extends TokenSequence
		{
			public @S(10) @OPT CSharp_Keyword VAR = new CSharp_Keyword("var");
			public @S(20) PunctuationLeftParen leftParen;
			public @S(30) @NOSPACE SeparatedList<CSharp_ForEachElement, PunctuationComma> elements;
			public @S(40) @NOSPACE PunctuationRightParen rightParen;
		}

		public @CHOICE static class CSharp_ForEachTypedVariable extends TokenSequence
		{
			public @S(10) CSharp_Type varType;
			public @S(20) CSharp_Variable_Definition forVar;
		}
	}

	public static class CSharp_ForEachElement extends TokenChooser
	{
		public @CHOICE static class CSharp_ForEachTypedElement extends TokenSequence
		{
			public @S(10) CSharp_Type elementType;
			public @S(20) CSharp_Variable_Definition element;
		}

		public @CHOICE CSharp_Variable_Definition XXelement;

		public CSharp_Variable_Definition getDefinition()
		{
			AbstractToken which = getWhich();
			if (which instanceof CSharp_ForEachTypedElement)
			{
				return ((CSharp_ForEachTypedElement) which).element;
			}
			return (CSharp_Variable_Definition) which;
		}
	}

	private @SKIP EagleScope _scope = new EagleScope(this, CSharp_Syntax.IS_CASE_SENSITIVE);

	@Override
	public EagleScope getScope()
	{
		return _scope;
	}

	// Added on the shane branch, Dec 2026
	@Override
	public Eagle_Statement_Result interpretStatement(EagleInterpreter interpreter)
	{
		EagleValue coll = interpreter.getEagleValue(collection);
		ArrayList<EagleValue> items = new ArrayList<EagleValue>();
		if (coll instanceof EagleArray)
		{
			if (((EagleArray) coll).getArrayValue() != null)
			{
				items.addAll(((EagleArray) coll).getArrayValue());
			}
		}
		else if (coll != null && coll.isString())
		{
			String str = coll.forceStringValue();
			for (int i = 0; i < str.length(); i++)
			{
				items.add(new EagleString(str.substring(i, i + 1)));
			}
		}
		else
		{
			throw new RuntimeException("foreach cannot go through " + coll);
		}

		Eagle_Statement_Result result = Eagle_Statement_Result.NORMAL;
		for (EagleValue item : items)
		{
			setLoopVariables(interpreter, item);
			result = interpreter.tryToInterpret(action);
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
		return result;
	}

	// Each time round, the loop variables are this scope's own, replacing last time's
	private void setLoopVariables(EagleInterpreter interpreter, EagleValue item)
	{
		AbstractToken which = forVars.getWhich();
		if (which instanceof CSharp_ForEachTypedVariable)
		{
			CSharp_Variable_Definition var = ((CSharp_ForEachTypedVariable) which).forVar;
			interpreter.defineSymbol(var, var.getValue(), item);
			return;
		}

		CSharp_ForEachDeconstruction parts = (CSharp_ForEachDeconstruction) which;
		int nParts = parts.elements.getPrimaryCount();
		if (!(item instanceof CSharp_TupleValue) || ((CSharp_TupleValue) item).size() != nParts)
		{
			throw new RuntimeException("Cannot take " + item + " apart into " + nParts + " variables");
		}
		CSharp_TupleValue tuple = (CSharp_TupleValue) item;
		for (int i = 0; i < nParts; i++)
		{
			CSharp_Variable_Definition var = parts.elements.getPrimaryElement(i).getDefinition();
			interpreter.defineSymbol(var, var.getValue(), tuple.getElement(i));
		}
	}

	@Override
	public AbstractStatement transformStatement(EagleTransformer transformer,
			EagleGenerator<AbstractStatement, AbstractExpression, AbstractVariable, AbstractType> generator)
	{
		ArrayList<String> names = new ArrayList<String>();
		AbstractToken which = forVars.getWhich();
		if (which instanceof CSharp_ForEachDeconstruction)
		{
			SeparatedList<CSharp_ForEachElement, PunctuationComma> elements = ((CSharp_ForEachDeconstruction) which).elements;
			for (int i = 0; i < elements.getPrimaryCount(); i++)
			{
				names.add(elements.getPrimaryElement(i).getDefinition().getValue());
			}
		}
		else
		{
			names.add(((CSharp_ForEachTypedVariable) which).forVar.getValue());
		}

		AbstractExpression newCollection = transformer.transformExpression(generator, collection);
		ArrayList<AbstractStatement> body = transformer.transformStatement(generator, action);
		return ModernGenerator.of(generator, "foreach").newForEachElementStatement(names, newCollection, body, this);
	}
}
