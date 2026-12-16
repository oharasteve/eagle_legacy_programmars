// Copyright Eagle Legacy Modernization LLC, 2010-date
// Original author: Steven A. O'Hara, Jul 5, 2022

package com.eagle.programmar.Go;

import java.util.ArrayList;
import java.util.LinkedHashMap;

import com.eagle.math.EagleArray;
import com.eagle.math.EagleBoolean;
import com.eagle.math.EagleInteger;
import com.eagle.math.EagleString;
import com.eagle.math.EagleValue;
import com.eagle.programmar.Go.Go_Type.Go_TypeWhat.Go_StructType;
import com.eagle.programmar.Go.Go_Type.Go_TypeWhat.Go_StructType.Go_StructField;
import com.eagle.programmar.Go.Go_Type.Go_TypeWhat.Go_UserType;
import com.eagle.programmar.Go.Statements.Go_Function.Go_FuncReturnType;
import com.eagle.programmar.Go.Statements.Go_TypeDefinition;
import com.eagle.programmar.Go.Statements.Go_TypeDefinition.Go_StructLine;
import com.eagle.programmar.Go.Values.Go_StructValue;
import com.eagle.programmar.Go.Symbols.Go_Field_Definition;
import com.eagle.programmar.Go.Symbols.Go_Identifier_Reference;
import com.eagle.programmar.Go.Symbols.Go_Variable_Definition;
import com.eagle.programmar.Go.Terminals.Go_EOLN;
import com.eagle.programmar.Go.Terminals.Go_Keyword;
import com.eagle.programmar.Go.Terminals.Go_KeywordChoice;
import com.eagle.tokens.SeparatedList;
import com.eagle.tokens.TokenChooser;
import com.eagle.tokens.TokenList;
import com.eagle.tokens.TokenSequence;
import com.eagle.tokens.punctuation.PunctuationComma;
import com.eagle.tokens.punctuation.PunctuationLeftBrace;
import com.eagle.tokens.punctuation.PunctuationLeftBracket;
import com.eagle.tokens.punctuation.PunctuationLeftParen;
import com.eagle.tokens.punctuation.PunctuationPeriod;
import com.eagle.tokens.punctuation.PunctuationRightBrace;
import com.eagle.tokens.punctuation.PunctuationRightBracket;
import com.eagle.tokens.punctuation.PunctuationRightParen;
import com.eagle.tokens.punctuation.PunctuationStar;

public class Go_Type extends TokenSequence
{
	public @S(10) @OPT Go_TypeArray array;
	public @S(20) @OPT PunctuationStar star;
	public @S(30) Go_TypeWhat what;

	public static class Go_TypeWhat extends TokenChooser
	{
		public @CHOICE Go_KeywordChoice XXprimitive = new Go_KeywordChoice(
				"bool", "int", "string");

		// Added on the shane branch, Dec 2026: struct { name Type ... } written in place
		public @CHOICE static class Go_StructType extends TokenSequence
		{
			public @S(10) @DOC("#Struct_types") Go_Keyword STRUCT = new Go_Keyword("struct");
			public @S(20) PunctuationLeftBrace leftBrace;
			public @S(30) @OPT Go_EOLN eoln;
			public @S(40) @OPT TokenList<Go_StructField> fields;
			public @S(50) PunctuationRightBrace rightBrace;

			public static class Go_StructField extends TokenSequence
			{
				public @S(10) SeparatedList<Go_Field_Definition, PunctuationComma> names;
				public @S(20) Go_Type type;
				public @S(30) @OPT Go_EOLN eoln;
			}
		}

		// Added on the shane branch, Dec 2026: func(int) string, the type of a function value
		public @CHOICE static class Go_FuncType extends TokenSequence
		{
			public @S(10) @DOC("#Function_types") Go_Keyword FUNC = new Go_Keyword("func");
			public @S(20) PunctuationLeftParen leftParen;
			public @S(30) @OPT SeparatedList<Go_FuncTypeParam, PunctuationComma> params;
			public @S(40) PunctuationRightParen rightParen;
			public @S(50) @OPT Go_FuncReturnType returnType;

			public static class Go_FuncTypeParam extends TokenChooser
			{
				public @CHOICE static class Go_NamedParam extends TokenSequence
				{
					public @S(10) Go_Variable_Definition name;
					public @S(20) Go_Type type;
				}

				public @CHOICE Go_Type XXtype;
			}
		}

		public @LAST static class Go_UserType extends TokenSequence
		{
			public @S(10) SeparatedList<Go_Identifier_Reference, PunctuationPeriod> ids;
		}
	}

	public static class Go_TypeArray extends TokenSequence
	{
		public @S(10) PunctuationLeftBracket leftBracket;
		public @S(20) PunctuationRightBracket rightBracket;
	}

	// Added on the shane branch, Dec 2026: what the interpreter needs to know about a type

	public boolean isSlice()
	{
		return array != null && array.isPresent();
	}

	public boolean isPointer()
	{
		return star != null && star.isPresent();
	}

	// The fields of a struct type, in order, whether written in place or named by a type declaration
	public LinkedHashMap<String, Go_Type> structFields()
	{
		if (isSlice() || isPointer()) return null;
		LinkedHashMap<String, Go_Type> result = new LinkedHashMap<String, Go_Type>();
		if (what.getWhich() instanceof Go_StructType)
		{
			Go_StructType struct = (Go_StructType) what.getWhich();
			for (Go_StructField field : struct.fields._elements)
			{
				for (int i = 0; i < field.names.getPrimaryCount(); i++)
				{
					result.put(field.names.getPrimaryElement(i).getValue(), field.type);
				}
			}
			return result;
		}
		if (what.getWhich() instanceof Go_UserType)
		{
			Go_UserType user = (Go_UserType) what.getWhich();
			Go_TypeDefinition def = Go_TypeDefinition.find(this, user.ids.first().getValue());
			if (def == null) return null;
			for (Go_StructLine line : def.structLine._elements)
			{
				result.put(line.fieldName.getValue(), line.typeName);
			}
			return result;
		}
		return null;
	}

	// The value a variable of this type holds before anything is assigned to it
	public EagleValue zeroValue()
	{
		if (isSlice())
		{
			EagleArray nil = new EagleArray(); // A nil slice: no elements
			nil.setValues(new ArrayList<EagleValue>());
			return nil;
		}
		if (!isPointer())
		{
			if (what.getWhich() instanceof Go_KeywordChoice)
			{
				switch (what.getWhich().toString())
				{
				case "bool":
					return new EagleBoolean(false);
				case "int":
					return new EagleInteger(0);
				case "string":
					return new EagleString("");
				}
			}

			LinkedHashMap<String, Go_Type> fields = structFields();
			if (fields != null)
			{
				Go_StructValue struct = new Go_StructValue();
				for (String name : fields.keySet())
				{
					struct.setField(name, fields.get(name).zeroValue());
				}
				return struct;
			}
		}
		throw new RuntimeException("Unable to make a zero value of type " + this);
	}
}
