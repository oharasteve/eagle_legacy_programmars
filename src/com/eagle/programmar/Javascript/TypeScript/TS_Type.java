// Copyright Eagle Legacy Modernization LLC, 2010-date
// Added on the shane branch, Oct 2, 2026: TypeScript is JavaScript plus types. The type
// syntax lives here; the JavaScript rules carry optional hooks to it, so one grammar reads both.

package com.eagle.programmar.Javascript.TypeScript;

import java.util.ArrayList;
import com.eagle.programmar.Javascript.Terminals.Javascript_Punctuation;
import com.eagle.tokens.TokenList;
import com.eagle.tokens.TokenSequence;
import com.eagle.generate.TypeEnum;
import com.eagle.programmar.Javascript.Symbols.Javascript_Class_Reference;
import com.eagle.programmar.Javascript.Terminals.Javascript_KeywordChoice;
import com.eagle.programmar.Javascript.TypeScript.TS_PostfixType.TS_TypeSuffix;
import com.eagle.programmar.Javascript.TypeScript.TS_PostfixType.TS_TypeSuffix.TS_ArraySuffix;
import com.eagle.tokens.AbstractToken;
import com.eagle.tokens.SeparatedList;
import com.eagle.tokens.interfaces.AbstractType;
import com.eagle.tokens.punctuation.PunctuationComma;
import com.eagle.tokens.punctuation.PunctuationLeftBracket;
import com.eagle.tokens.punctuation.PunctuationPeriod;
import com.eagle.tokens.punctuation.PunctuationRightBracket;

/** A type: a union of intersections. `| A` may lead, as in a multi-line alias. */
public class TS_Type extends TokenSequence implements AbstractType
{
	public @S(5) @OPT Javascript_Punctuation leadingBar = new Javascript_Punctuation("|");
	public @S(10) TS_Intersection first;
	public @S(20) @OPT TokenList<TS_MoreUnion> more;

	public static class TS_MoreUnion extends TokenSequence
	{
		public @S(10) Javascript_Punctuation bar = new Javascript_Punctuation("|");
		public @S(20) TS_Intersection type;
	}

	public static class TS_Intersection extends TokenSequence
	{
		public @S(10) TS_PostfixType first;
		public @S(20) @OPT TokenList<TS_MoreIntersection> more;

		public static class TS_MoreIntersection extends TokenSequence
		{
			public @S(10) Javascript_Punctuation amp = new Javascript_Punctuation("&");
			public @S(20) TS_PostfixType type;
		}
	}

	// Added on the shane branch, Dec 2026: the types the TypeScript_Generator writes

	// Convert "number" to a TS_Type representing a number
	public static TS_Type newPrimitiveType(String name)
	{
		TS_PrimaryType primary = new TS_PrimaryType();
		primary.setWhich(new Javascript_KeywordChoice(name));
		return newType(primary);
	}

	// Convert "Foo" to a TS_Type representing the user class Foo
	public static TS_Type newIdentifierType(String name)
	{
		TS_TypeReference reference = new TS_TypeReference();
		reference.name = new SeparatedList<Javascript_Class_Reference, PunctuationPeriod>();
		Javascript_Class_Reference id = new Javascript_Class_Reference();
		id.setValue(name);
		reference.name.addPrimaryElement(id);
		TS_PrimaryType primary = new TS_PrimaryType();
		primary.setWhich(reference);
		return newType(primary);
	}

	private static TS_Type newType(TS_PrimaryType primary)
	{
		TS_PostfixType postfix = new TS_PostfixType();
		postfix.primary = primary;
		TS_Type type = new TS_Type();
		type.first = new TS_Intersection();
		type.first.first = postfix;
		return type;
	}

	public static TS_Type transformType(TypeEnum type, String typeName, AbstractToken source)
	{
		if (type == null)
		{
			return null;
		}

		switch (type)
		{
		case BOOLEAN:
			return newPrimitiveType("boolean");
		case INTEGER:
		case DOUBLE:
			return newPrimitiveType("number");
		case CHAR:
		case STRING:
			return newPrimitiveType("string");
		case ARRAY:
			return transformTypeArray(TypeEnum.STRING);
		case HASH:
			return transformTypeHash(TypeEnum.STRING);
		case VOID:
			return newPrimitiveType("void");
		case OTHER:
			return newIdentifierType(typeName);
		default:
			throw new RuntimeException("Can't transform type: " + type);
		}
	}

	// string[], number[]
	public static TS_Type transformTypeArray(TypeEnum type)
	{
		TS_Type newType = transformType(type, null, null);
		TS_ArraySuffix array = new TS_ArraySuffix();
		array.leftBracket = new PunctuationLeftBracket();
		array.rightBracket = new PunctuationRightBracket();
		TS_TypeSuffix suffix = new TS_TypeSuffix();
		suffix.setWhich(array);
		TS_PostfixType postfix = newType.first.first;
		postfix.suffixes = new TokenList<TS_TypeSuffix>();
		postfix.suffixes.setPresent(true);
		postfix.suffixes.addToken(suffix);
		return newType;
	}

	// Map<number, string>, as the Java generator writes HashMap<Integer, String>
	public static TS_Type transformTypeHash(TypeEnum type)
	{
		TS_Type newType = newIdentifierType("Map");
		TS_TypeReference reference = (TS_TypeReference) newType.first.first.primary.getWhich();
		reference.arguments = new TS_TypeArguments();
		reference.arguments.setPresent(true);
		reference.arguments.arguments = new SeparatedList<TS_Type, PunctuationComma>();
		reference.arguments.arguments.addPrimaryElement(newPrimitiveType("number"));
		reference.arguments.arguments.addSecondaryElement(new PunctuationComma());
		reference.arguments.arguments.addPrimaryElement(transformType(type, null, null));
		return newType;
	}

	// T[]: any element type; a function type needs parentheses, (() => T)[]
	public static TS_Type newArrayType(TS_Type element)
	{
		TS_Type newType = element;
		if (element.first.first.primary.getWhich() instanceof TS_FunctionType || element.more != null)
		{
			TS_PrimaryType primary = new TS_PrimaryType();
			primary.setWhich(TS_ParenType.generateParentheses(element));
			newType = newType(primary);
		}
		TS_PostfixType postfix = newType.first.first;
		if (postfix.suffixes == null)
		{
			postfix.suffixes = new TokenList<TS_TypeSuffix>();
		}
		postfix.suffixes.setPresent(true);
		TS_ArraySuffix array = new TS_ArraySuffix();
		array.leftBracket = new PunctuationLeftBracket();
		array.rightBracket = new PunctuationRightBracket();
		TS_TypeSuffix suffix = new TS_TypeSuffix();
		suffix.setWhich(array);
		postfix.suffixes.addToken(suffix);
		return newType;
	}

	// T | null
	public static TS_Type newNullableType(TS_Type type)
	{
		TS_Type newType = type;
		if (type.first.first.primary.getWhich() instanceof TS_FunctionType)
		{
			TS_PrimaryType primary = new TS_PrimaryType();
			primary.setWhich(TS_ParenType.generateParentheses(type));
			newType = newType(primary);
		}
		TS_MoreUnion orNull = new TS_MoreUnion();
		orNull.type = newPrimitiveType("null").first;
		newType.more = new TokenList<TS_MoreUnion>();
		newType.more.setPresent(true);
		newType.more.addToken(orNull);
		return newType;
	}

	// [T1, T2]
	public static TS_Type newTupleType(ArrayList<TS_Type> elements)
	{
		TS_PrimaryType primary = new TS_PrimaryType();
		primary.setWhich(TS_TupleType.generateTuple(elements));
		return newType(primary);
	}

	// (a: T1, b: T2) => R; the names say nothing, but TypeScript wants them
	public static TS_Type newFunctionType(ArrayList<TS_Type> params, TS_Type returns)
	{
		TS_PrimaryType primary = new TS_PrimaryType();
		primary.setWhich(TS_FunctionType.generateFunctionType(params, returns != null ? returns : newPrimitiveType("void")));
		return newType(primary);
	}

	// Is this the type of an array (it ends in [])?
	public boolean isArrayType()
	{
		TS_PostfixType postfix = first.first;
		return postfix.suffixes != null && postfix.suffixes.size() > 0;
	}

	// The class this type names, if it names one
	public TS_TypeReference typeReference()
	{
		AbstractToken which = first.first.primary.getWhich();
		return (which instanceof TS_TypeReference) ? (TS_TypeReference) which : null;
	}

	// Map<K, V> with any key and value type
	public static TS_Type newMapType(TS_Type key, TS_Type value)
	{
		TS_Type newType = newIdentifierType("Map");
		TS_TypeReference reference = newType.typeReference();
		reference.arguments = new TS_TypeArguments();
		reference.arguments.setPresent(true);
		reference.arguments.arguments = new SeparatedList<TS_Type, PunctuationComma>();
		reference.arguments.arguments.addPrimaryElement(key);
		reference.arguments.arguments.addSecondaryElement(new PunctuationComma());
		reference.arguments.arguments.addPrimaryElement(value);
		return newType;
	}
}
