// Copyright Eagle Legacy Modernization, 2010-date
// Original author: Steven A. O'Hara, Dec 18, 2010

package com.eagle.programmar.CSharp;

import java.util.ArrayList;

import com.eagle.generate.EagleGenerator;
import com.eagle.generate.TypeEnum;
import com.eagle.programmar.CSharp.CSharp_Type.CSharp_TypeName.CSharp_TupleType;
import com.eagle.programmar.CSharp.Symbols.CSharp_Identifier_Reference;
import com.eagle.programmar.CSharp.Terminals.CSharp_Identifier;
import com.eagle.programmar.CSharp.Terminals.CSharp_Keyword;
import com.eagle.programmar.CSharp.Terminals.CSharp_KeywordChoice;
import com.eagle.programmar.CSharp.Terminals.CSharp_Punctuation;
import com.eagle.programmar.Generate.ModernGenerator;
import com.eagle.tokens.AbstractToken;
import com.eagle.tokens.SeparatedList;
import com.eagle.tokens.TokenChooser;
import com.eagle.tokens.TokenList;
import com.eagle.tokens.TokenSequence;
import com.eagle.tokens.interfaces.AbstractExpression;
import com.eagle.tokens.interfaces.AbstractStatement;
import com.eagle.tokens.interfaces.AbstractType;
import com.eagle.tokens.interfaces.AbstractVariable;
import com.eagle.tokens.punctuation.PunctuationComma;
import com.eagle.tokens.punctuation.PunctuationLeftBracket;
import com.eagle.tokens.punctuation.PunctuationLeftParen;
import com.eagle.tokens.punctuation.PunctuationPeriod;
import com.eagle.tokens.punctuation.PunctuationRightBracket;
import com.eagle.tokens.punctuation.PunctuationRightParen;

public class CSharp_Type extends TokenSequence implements AbstractType
{
	public @S(10) CSharp_TypeName typeName;
	public @S(20) @OPT CSharp_GenericType genericType;
	public @S(30) @OPT TokenList<CSharp_ArrayType> arrayTypes;
	public @S(40) @OPT CSharp_Punctuation questionMark = new CSharp_Punctuation("?"); // Nullable

	public static class CSharp_ArrayType extends TokenSequence
	{
		public @S(10) @NOSPACE PunctuationLeftBracket leftBracket;
		public @S(20) @OPT @NOSPACE PunctuationComma comma;
		public @S(30) @NOSPACE PunctuationRightBracket rightBracket;
	}

	public static class CSharp_GenericType extends TokenSequence
	{
		public @S(10) CSharp_Punctuation lessThan = new CSharp_Punctuation('<');
		public @S(20) @OPT @NOSPACE SeparatedList<CSharp_Type, PunctuationComma> subType;
		public @S(30) @NOSPACE CSharp_Punctuation greaterThan = new CSharp_Punctuation('>');
	}

	public static class CSharp_MoreIds extends TokenSequence
	{
		public @S(10) @NOSPACE PunctuationPeriod dot;
		public @S(20) @NOSPACE CSharp_TypeName nextId;
	}

	public static class CSharp_NamespaceId extends TokenSequence
	{
		public @S(10) CSharp_Identifier_Reference namespace;
		public @S(20) CSharp_Punctuation colonColon = new CSharp_Punctuation("::");
	}

	public static class CSharp_IdList extends TokenSequence
	{
		public @S(10) @OPT CSharp_NamespaceId namespaceId;
		public @S(20) CSharp_Identifier_Reference typeName;
		public @S(30) @OPT CSharp_ExtendsType extendsType;
		public @S(40) @OPT TokenList<CSharp_MoreIds> moreIds;
	}

	// Delay finding this one until after looking for [] and <>
	public static class CSharp_TypeName extends TokenChooser
	{
		public @FIRST CSharp_KeywordChoice XXprimitive = new CSharp_KeywordChoice(
				"auto", "bool", "boolean", "byte", "char", "class", "decimal", "double",
				"float", "int", "long", "object", "sbyte", "short", "string", "String",
				"ulong", "ushort", "void");

		public @CHOICE CSharp_IdList XXidList;

		public @CHOICE static class CSharp_GenericTypeQuestion extends TokenSequence
		{
			public @S(10) CSharp_Punctuation question = new CSharp_Punctuation('?');
			public @S(20) @OPT CSharp_ExtendsType extendsType;
		}

		// Added on the shane branch, Dec 2026: a tuple type, (string[] Table, int Scale)
		public @CHOICE static class CSharp_TupleType extends TokenSequence
		{
			public @S(10) PunctuationLeftParen leftParen;
			public @S(20) @NOSPACE CSharp_TupleTypeElement first;
			public @S(30) TokenList<CSharp_MoreTupleTypeElements> more;
			public @S(40) @NOSPACE PunctuationRightParen rightParen;
		}
	}

	// Added on the shane branch, Dec 2026: one element of a tuple type, its type and perhaps a name
	public static class CSharp_TupleTypeElement extends TokenSequence
	{
		public @S(10) CSharp_Type elementType;
		public @S(20) @OPT CSharp_Identifier elementName;
	}

	public static class CSharp_MoreTupleTypeElements extends TokenSequence
	{
		public @S(10) @NOSPACE PunctuationComma comma;
		public @S(20) CSharp_TupleTypeElement element;
	}

	public static class CSharp_ExtendsType extends TokenSequence
	{
		public @S(10) CSharp_Keyword EXTENDS = new CSharp_Keyword("extends");
		public @S(20) CSharp_Identifier_Reference typeName;
	}

	// Convert "double" to a CSharp_Type representing a double
	public static CSharp_Type newPrimitiveType(String name)
	{
		CSharp_Type type = new CSharp_Type();
		type.typeName = new CSharp_TypeName();
		type.typeName.setWhich(new CSharp_KeywordChoice(name));
		return type;
	}

	// Convert "foo" to a CSharp_Type representing the user class foo
	public static CSharp_Type newIdentifierType(String name)
	{
		CSharp_Type type = new CSharp_Type();
		type.typeName = new CSharp_TypeName();
		CSharp_IdList ids = new CSharp_IdList();
		ids.typeName = new CSharp_Identifier_Reference();
		ids.typeName.setValue(name);
		type.typeName.setWhich(ids);
		return type;
	}

	public static CSharp_Type transformType(TypeEnum type, String typeName, AbstractToken source)
	{
		if (type == null)
		{
			return null;
		}

		switch (type)
		{
		case BOOLEAN:
			return newPrimitiveType("bool");
		case INTEGER:
			return newPrimitiveType("int");
		case DOUBLE:
			return newPrimitiveType("double");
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

	public static CSharp_Type transformTypeArray(TypeEnum type)
	{
		CSharp_ArrayType array = new CSharp_ArrayType();
		array.leftBracket = new PunctuationLeftBracket();
		array.rightBracket = new PunctuationRightBracket();
		CSharp_Type newType = CSharp_Type.transformType(type, null, null);
		newType.arrayTypes = new TokenList<CSharp_ArrayType>();
		newType.arrayTypes.addToken(array);
		newType.arrayTypes.setPresent(true);
		return newType;
	}

	public static CSharp_Type transformTypeHash(TypeEnum type)
	{
		CSharp_Type newType = new CSharp_Type();

		CSharp_IdList idList = new CSharp_IdList();
		idList.typeName = new CSharp_Identifier_Reference();
		idList.typeName.setValue("System.Collections.Generic.Dictionary");
		newType.typeName = new CSharp_TypeName();
		newType.typeName.setWhich(idList);

		newType.genericType = new CSharp_GenericType();
		newType.genericType.setPresent(true);
		newType.genericType.subType = new SeparatedList<CSharp_Type, PunctuationComma>();
		newType.genericType.subType.addPrimaryElement(newPrimitiveType("int"));
		newType.genericType.subType.addSecondaryElement(new PunctuationComma());
		newType.genericType.subType.addPrimaryElement(newPrimitiveType("string"));

		return newType;
	}

	public static AbstractType findType(EagleGenerator<AbstractStatement, AbstractExpression, AbstractVariable, AbstractType> generator, CSharp_Type type)
	{
		// Added on the shane branch, Dec 2026: tuples, arrays of tuples and Func<...>
		AbstractToken name = type.typeName.getWhich();
		boolean isArray = type.arrayTypes != null && type.arrayTypes.size() > 0;
		if (name instanceof CSharp_TupleType)
		{
			AbstractType tuple = findTupleType(generator, (CSharp_TupleType) name);
			if (!isArray) return tuple;
			if (type.arrayTypes.size() > 1)
			{
				throw new RuntimeException("Need to implement: an array of arrays of tuples");
			}
			return ModernGenerator.of(generator, "an array of tuples").newArrayType(tuple, type);
		}
		if (name instanceof CSharp_IdList && !isArray)
		{
			return findNamedType(generator, type, (CSharp_IdList) name);
		}

		TypeEnum newType;
		if (isArray)
		{
			newType = TypeEnum.ARRAY;
		}
		else
		{
			CSharp_KeywordChoice typeNameKW = (CSharp_KeywordChoice) type.typeName.getWhich();
			switch (typeNameKW.getValue().toLowerCase())
			{
			case "bool":
				newType = TypeEnum.BOOLEAN;
				break;
			case "int":
				newType = TypeEnum.INTEGER;
				break;
			case "string":
				newType = TypeEnum.STRING;
				break;
			case "void":
				newType = TypeEnum.VOID;
				break;
			default:
				newType = TypeEnum.OTHER;
				break;
			}
		}

		return generator.transformType(newType, null, null);
	}

	// Added on the shane branch, Dec 2026: (string[] Table, int Scale), the names dropped
	private static AbstractType findTupleType(
			EagleGenerator<AbstractStatement, AbstractExpression, AbstractVariable, AbstractType> generator,
			CSharp_TupleType tuple)
	{
		ArrayList<AbstractType> elements = new ArrayList<AbstractType>();
		elements.add(findType(generator, tuple.first.elementType));
		for (CSharp_MoreTupleTypeElements more : tuple.more._elements)
		{
			elements.add(findType(generator, more.element.elementType));
		}
		return ModernGenerator.of(generator, "a tuple type").newTupleType(elements, tuple);
	}

	// Added on the shane branch, Dec 2026: Func<int, string> is a function from int to string,
	// Action<int> one with no result. A named method fits it; a closure that captures does not.
	private static AbstractType findNamedType(
			EagleGenerator<AbstractStatement, AbstractExpression, AbstractVariable, AbstractType> generator,
			CSharp_Type type, CSharp_IdList ids)
	{
		String typeName = ids.typeName.getValue();
		boolean simple = (ids.moreIds == null || ids.moreIds.size() == 0)
				&& (ids.namespaceId == null || !ids.namespaceId.isPresent());
		if (simple && (typeName.equals("Func") || typeName.equals("Action")))
		{
			ArrayList<AbstractType> params = new ArrayList<AbstractType>();
			if (type.genericType != null && type.genericType.isPresent() && type.genericType.subType != null
					&& type.genericType.subType.isPresent())
			{
				for (int i = 0; i < type.genericType.subType.getPrimaryCount(); i++)
				{
					params.add(findType(generator, type.genericType.subType.getPrimaryElement(i)));
				}
			}
			AbstractType returns = null;
			if (typeName.equals("Func"))
			{
				if (params.isEmpty())
				{
					throw new RuntimeException("Func needs a result type");
				}
				returns = params.remove(params.size() - 1);
			}
			return ModernGenerator.of(generator, typeName).newFunctionPointerType(params, returns, type);
		}
		throw new RuntimeException("Need to implement: the type " + typeName + (simple ? "" : "..."));
	}

	// Added on the shane branch, Dec 2026: var x = ... has its type from the value
	public boolean isVar()
	{
		if (!(typeName.getWhich() instanceof CSharp_IdList)) return false;
		if (arrayTypes != null && arrayTypes.size() > 0) return false;
		CSharp_IdList ids = (CSharp_IdList) typeName.getWhich();
		return ids.typeName.getValue().equals("var") && (ids.moreIds == null || ids.moreIds.size() == 0);
	}
}
