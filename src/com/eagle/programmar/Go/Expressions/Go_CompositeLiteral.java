// Copyright Eagle Legacy Modernization LLC, 2010-date
// Added on the shane branch, Dec 2026: composite literals, []string{"a", "b"} and
// []struct{ name string; n int }{{"a", 1}, {name: "b", n: 2}}, possibly spread over several lines.

package com.eagle.programmar.Go.Expressions;

import java.util.ArrayList;
import java.util.LinkedHashMap;

import com.eagle.interpret.EagleInterpreter;
import com.eagle.interpret.EagleRunnable;
import com.eagle.math.EagleArray;
import com.eagle.math.EagleValue;
import com.eagle.programmar.Go.Go_Expression;
import com.eagle.programmar.Go.Go_Syntax.Go_Multiline_Syntax;
import com.eagle.programmar.Go.Go_Type;
import com.eagle.programmar.Go.Symbols.Go_Identifier_Reference;
import com.eagle.programmar.Go.Values.Go_StructValue;
import com.eagle.tokens.PrimaryOperator;
import com.eagle.tokens.SeparatedList;
import com.eagle.tokens.TokenChooser;
import com.eagle.tokens.TokenSequence;
import com.eagle.tokens.punctuation.PunctuationColon;
import com.eagle.tokens.punctuation.PunctuationComma;
import com.eagle.tokens.punctuation.PunctuationLeftBrace;
import com.eagle.tokens.punctuation.PunctuationRightBrace;

public class Go_CompositeLiteral extends PrimaryOperator implements EagleRunnable
{
	public @S(10) @DOC("#Composite_literals") Go_Type type;
	public @S(20) Go_CompositeBody body;

	public static class Go_CompositeBody extends TokenSequence
	{
		public @S(10) PunctuationLeftBrace leftBrace;
		public @S(20) @OPT @SYNTAX(Go_Multiline_Syntax.class) SeparatedList<Go_CompositeElement, PunctuationComma> elements;
		public @S(30) @OPT @SYNTAX(Go_Multiline_Syntax.class) PunctuationComma trailingComma;
		public @S(40) PunctuationRightBrace rightBrace;
	}

	public static class Go_CompositeElement extends TokenSequence
	{
		public @S(10) @OPT Go_CompositeKey key;
		public @S(20) Go_CompositeValue value;
	}

	public static class Go_CompositeKey extends TokenSequence
	{
		public @S(10) Go_Identifier_Reference field;
		public @S(20) PunctuationColon colon;
	}

	public static class Go_CompositeValue extends TokenChooser
	{
		// {..} inside a literal: the element's type is left out
		public @CHOICE Go_CompositeBody XXbody;
		public @CHOICE Go_Expression XXexpr;
	}

	@Override
	public void interpret(EagleInterpreter interpreter)
	{
		interpreter.pushEagleValue(build(interpreter, type, body));
	}

	public static EagleValue build(EagleInterpreter interpreter, Go_Type type, Go_CompositeBody body)
	{
		ArrayList<Go_CompositeElement> elts = new ArrayList<Go_CompositeElement>();
		if (body.elements != null && body.elements.isPresent())
		{
			for (int i = 0; i < body.elements.getPrimaryCount(); i++)
			{
				elts.add(body.elements.getPrimaryElement(i));
			}
		}

		if (type.isSlice())
		{
			// The element type is the same type without the []
			Go_Type eltType = new Go_Type();
			eltType.setParent(type);
			eltType.star = type.star;
			eltType.what = type.what;

			EagleArray array = new EagleArray();
			array.setValues(new ArrayList<EagleValue>());
			for (Go_CompositeElement elt : elts)
			{
				if (elt.key != null && elt.key.isPresent())
				{
					throw new RuntimeException("Unable to handle indexed slice elements: " + elt);
				}
				array.addValue(value(interpreter, eltType, elt.value));
			}
			return array;
		}

		LinkedHashMap<String, Go_Type> fields = type.structFields();
		if (fields == null)
		{
			throw new RuntimeException("Unable to handle a composite literal of type " + type);
		}

		Go_StructValue struct = new Go_StructValue();
		for (String name : fields.keySet())
		{
			struct.setField(name, null);
		}

		ArrayList<String> names = new ArrayList<String>(fields.keySet());
		boolean keyed = elts.size() > 0 && elts.get(0).key != null && elts.get(0).key.isPresent();
		if (!keyed && elts.size() > 0 && elts.size() != names.size())
		{
			throw new RuntimeException("Too few or too many values in struct literal: " + elts.size() + " for "
					+ names.size() + " fields");
		}
		for (int i = 0; i < elts.size(); i++)
		{
			Go_CompositeElement elt = elts.get(i);
			String name = keyed ? elt.key.field.getValue() : names.get(i);
			if (!fields.containsKey(name))
			{
				throw new RuntimeException("Unknown field " + name + " in struct literal");
			}
			struct.setField(name, value(interpreter, fields.get(name), elt.value));
		}

		// Fields left out of a keyed literal hold their zero value
		for (String name : names)
		{
			if (struct.getField(name) == null)
			{
				struct.setField(name, fields.get(name).zeroValue());
			}
		}
		return struct;
	}

	private static EagleValue value(EagleInterpreter interpreter, Go_Type type, Go_CompositeValue value)
	{
		if (value.getWhich() instanceof Go_CompositeBody)
		{
			return build(interpreter, type, (Go_CompositeBody) value.getWhich());
		}
		return interpreter.getEagleValue(value.getWhich());
	}
}
