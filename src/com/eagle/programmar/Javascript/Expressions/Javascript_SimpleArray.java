// Copyright Eagle Legacy Modernization, 2010-date
// Original author: Steven A. O'Hara, Apr 1, 2024

package com.eagle.programmar.Javascript.Expressions;

import java.util.ArrayList;

import com.eagle.generate.EagleGenerator;
import com.eagle.generate.TypeEnum;
import com.eagle.programmar.Generate.ModernGenerator;
import com.eagle.programmar.Javascript.Javascript_FunctionValues;
import com.eagle.programmar.Javascript.Javascript_Transform;
import com.eagle.programmar.Javascript.Javascript_Variable;
import com.eagle.programmar.Javascript.Functions.Javascript_FunctionExpr;
import com.eagle.programmar.Javascript.Functions.Javascript_LambdaFunction;
import com.eagle.programmar.Javascript.Symbols.Javascript_Function_Definition;
import com.eagle.programmar.Javascript.Symbols.Javascript_Identifier_Reference;
import com.eagle.programmar.Javascript.Terminals.Javascript_HexNumber;
import com.eagle.programmar.Javascript.Terminals.Javascript_Literal;
import com.eagle.programmar.Javascript.Terminals.Javascript_Number;
import com.eagle.tokens.AbstractToken;
import com.eagle.tokens.DefinitionInterface;
import com.eagle.interpret.EagleInterpreter;
import com.eagle.interpret.EagleRunnable;
import com.eagle.math.EagleArray;
import com.eagle.math.EagleValue;
import com.eagle.programmar.Javascript.Javascript_Expression;
import com.eagle.programmar.Javascript.Runtime.JsValues;
import com.eagle.tokens.PrimaryOperator;
import com.eagle.tokens.TokenList;
import com.eagle.tokens.TokenSequence;
import com.eagle.tokens.interfaces.AbstractExpression;
import com.eagle.tokens.interfaces.AbstractStatement;
import com.eagle.tokens.interfaces.AbstractType;
import com.eagle.tokens.interfaces.AbstractVariable;
import com.eagle.tokens.punctuation.PunctuationComma;
import com.eagle.tokens.punctuation.PunctuationLeftBracket;
import com.eagle.tokens.punctuation.PunctuationRightBracket;
import com.eagle.transform.EagleTransformableExpression;
import com.eagle.transform.EagleTransformer;
import com.eagle.programmar.Javascript.TypeScript.TypeScript_Generator;
import com.eagle.tokens.AbstractToken;
import com.eagle.programmar.Javascript.Terminals.Javascript_Number;

public class Javascript_SimpleArray extends PrimaryOperator
		implements EagleRunnable, EagleTransformableExpression
{
	public @S(10) PunctuationLeftBracket leftBracket;
	public @S(20) @OPT @NOSPACE Javascript_Expression expr;
	public @S(30) @OPT TokenList<Javascript_MoreArray> more;
	public @S(40) @NOSPACE PunctuationRightBracket rightBracket;

	public static class Javascript_MoreArray extends TokenSequence
	{
		public @S(10) @NOSPACE PunctuationComma comma;
		public @S(20) @OPT Javascript_Expression expr;
	}

	@Override
	public void interpret(EagleInterpreter interpreter)
	{
		// A missing element is a hole (undefined); one comma at the end adds nothing.
		EagleArray array = new EagleArray();
		ArrayList<Javascript_Expression> slots = elementSlots();
		for (Javascript_Expression slot : slots)
		{
			EagleValue val = slot == null ? JsValues.undefined() : interpreter.getEagleValue(slot);
			array.addValue(val);
		}
		interpreter.pushEagleValue(array);
	}

	/** The elements in order, null for a hole; the empty slot after a trailing comma is dropped. */
	private ArrayList<Javascript_Expression> elementSlots()
	{
		ArrayList<Javascript_Expression> slots = new ArrayList<Javascript_Expression>();
		boolean hasMore = more != null && !more._elements.isEmpty();
		if (!hasMore && !present(expr)) return slots;
		slots.add(present(expr) ? expr : null);
		if (hasMore)
		{
			for (Javascript_MoreArray nxt : more._elements)
			{
				slots.add(present(nxt.expr) ? nxt.expr : null);
			}
			if (slots.get(slots.size() - 1) == null) slots.remove(slots.size() - 1);
		}
		return slots;
	}

	/**
	 * The rows, when this is an array of arrays of one length whose columns hold different kinds
	 * of value (a function, a number, a table): a target with typed arrays needs tuples for them.
	 * Null otherwise, and whenever the kind of an item cannot be told.
	 */
	public ArrayList<ArrayList<Javascript_Expression>> tupleRows(EagleTransformer transformer)
	{
		ArrayList<ArrayList<Javascript_Expression>> rows = new ArrayList<ArrayList<Javascript_Expression>>();
		ArrayList<String> kinds = null;
		for (Javascript_Expression slot : elementSlots())
		{
			if (slot == null || !(slot.getWhich() instanceof Javascript_SimpleArray)) return null;
			ArrayList<Javascript_Expression> row = ((Javascript_SimpleArray) slot.getWhich()).elementSlots();
			if (row.size() < 2 || (kinds != null && row.size() != kinds.size())) return null;
			ArrayList<String> rowKinds = new ArrayList<String>();
			for (Javascript_Expression item : row)
			{
				String kind = item == null ? null : kindOf(transformer, item);
				if (kind == null) return null;
				rowKinds.add(kind);
			}
			if (kinds != null && !kinds.equals(rowKinds)) return null;
			kinds = rowKinds;
			rows.add(row);
		}
		if (kinds == null || new java.util.HashSet<String>(kinds).size() == 1) return null;
		return rows;
	}

	/** number, string, boolean, array or function; null when it cannot be told without running it. */
	private static String kindOf(EagleTransformer transformer, Javascript_Expression e)
	{
		AbstractToken w = e.getWhich();
		if (w instanceof Javascript_Number || w instanceof Javascript_HexNumber) return "number";
		if (w instanceof Javascript_Literal || w instanceof Javascript_TemplateExpr) return "string";
		if (w instanceof Javascript_SimpleArray) return "array";
		if (w instanceof Javascript_LambdaFunction || w instanceof Javascript_FunctionExpr) return "function";
		if (!(w instanceof Javascript_VariableExpression)) return null;
		Javascript_Variable v = ((Javascript_VariableExpression) w).variable;
		if (Javascript_Transform.qualifierCount(v) != 0 || !(v.firstId.getWhich() instanceof Javascript_Identifier_Reference)) return null;
		DefinitionInterface def = ((Javascript_Identifier_Reference) v.firstId.getWhich()).searchForDefinition();
		if (def instanceof Javascript_Function_Definition || Javascript_FunctionValues.namedArrowOf(def) != null) return "function";
		if (!(def instanceof AbstractToken)) return null;
		TypeEnum t = transformer.findAssignMetric((AbstractToken) def);
		if (t == null) return null;
		switch (t)
		{
		case INTEGER:
		case DOUBLE:
			return "number";
		case STRING:
		case CHAR:
			return "string";
		case BOOLEAN:
			return "boolean";
		case ARRAY:
		case MATRIX:
			return "array";
		default:
			return null;
		}
	}

	private static boolean present(Javascript_Expression e)
	{
		return e != null && e.isPresent();
	}

	@Override
	public AbstractExpression transformExpression(EagleTransformer transformer,
			EagleGenerator<AbstractStatement, AbstractExpression, AbstractVariable, AbstractType> generator)
	{
		ArrayList<ArrayList<Javascript_Expression>> rows = tupleRows(transformer);
		if (rows != null && generator instanceof ModernGenerator)
		{
			// [[f, 1000, 3], [g, 100, 9]]: each row a tuple (Dec 2026)
			ArrayList<ArrayList<AbstractExpression>> newRows = new ArrayList<ArrayList<AbstractExpression>>();
			for (ArrayList<Javascript_Expression> row : rows)
			{
				ArrayList<AbstractExpression> newRow = new ArrayList<AbstractExpression>();
				for (Javascript_Expression item : row) newRow.add(transformer.transformExpression(generator, item));
				newRows.add(newRow);
			}
			return ModernGenerator.of(generator, "an array of tuples").newTupleArray(newRows, this);
		}
		ArrayList<AbstractExpression> exprs = new ArrayList<AbstractExpression>();
		for (Javascript_Expression slot : elementSlots())
		{
			AbstractExpression newExpr = transformer.transformExpression(generator, slot);
			exprs.add(newExpr);
		}
		return generator.newArrayExpression(exprs, this);
	}

	// Added on the shane branch, Dec 2026: [a, b, c], for the TypeScript_Generator
	public static Javascript_Expression generateArray(ArrayList<AbstractExpression> exprs, AbstractToken source)
	{
		Javascript_SimpleArray array = new Javascript_SimpleArray();
		array.leftBracket = new PunctuationLeftBracket();
		array.rightBracket = new PunctuationRightBracket();
		for (int i = 0; i < exprs.size(); i++)
		{
			Javascript_Expression expr = (Javascript_Expression) exprs.get(i);
			if (i == 0)
			{
				array.expr = expr;
				array.expr.setPresent(true);
				array.more = new TokenList<Javascript_MoreArray>();
				array.more.setPresent(true);
			}
			else
			{
				Javascript_MoreArray more = new Javascript_MoreArray();
				more.comma = new PunctuationComma();
				more.expr = expr;
				more.expr.setPresent(true);
				array.more.addToken(more);
			}
		}
		array.setTransformationSource(source);
		return TypeScript_Generator.wrapExpression(array);
	}

	// Is every element of this array a number? Then it is a number[], not a string[]
	public static boolean holdsNumbers(Javascript_Expression expr)
	{
		if (expr == null || !(expr.getWhich() instanceof Javascript_SimpleArray)) return false;
		Javascript_SimpleArray array = (Javascript_SimpleArray) expr.getWhich();
		if (array.expr == null || !(array.expr.getWhich() instanceof Javascript_Number)) return false;
		if (array.more != null)
		{
			for (Javascript_MoreArray more : array.more._elements)
			{
				if (more.expr == null || !(more.expr.getWhich() instanceof Javascript_Number)) return false;
			}
		}
		return true;
	}
}
