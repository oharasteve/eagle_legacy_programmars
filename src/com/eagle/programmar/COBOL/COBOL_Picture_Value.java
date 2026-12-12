// Copyright Eagle Legacy Modernization, 2010-date
// Original author: Steven A. O'Hara, Dec 7, 2010

package com.eagle.programmar.COBOL;

import com.eagle.programmar.COBOL.Symbols.COBOL_Identifier_Reference;
import com.eagle.programmar.COBOL.Terminals.COBOL_HexNumber;
import com.eagle.programmar.COBOL.Terminals.COBOL_Keyword;
import com.eagle.programmar.COBOL.Terminals.COBOL_KeywordChoice;
import com.eagle.programmar.COBOL.Terminals.COBOL_Literal;
import com.eagle.programmar.COBOL.Terminals.COBOL_Number;
import com.eagle.programmar.COBOL.Terminals.COBOL_Punctuation;
import com.eagle.tokens.TokenChooser;
import com.eagle.tokens.TokenSequence;
import com.eagle.tokens.punctuation.PunctuationComma;
import com.eagle.tokens.punctuation.PunctuationHyphen;

public class COBOL_Picture_Value extends TokenChooser
{
	public @LAST COBOL_Expression XXexpression;

	public @CHOICE static class COBOL_Picture_Value_Keyword extends TokenSequence
	{
		public @S(10) @OPT PunctuationComma comma;
		public @S(20) COBOL_KeywordChoice constants = new COBOL_KeywordChoice("ZERO", "ZEROS", "SPACE", "SPACES",
				"LOW-VALUE", "LOW-VALUES", "HIGH-VALUE", "HIGH-VALUES");
	}

	public @CHOICE static class COBOL_Picture_Value_Literal extends TokenSequence
	{
		public @S(10) @OPT PunctuationComma comma;
		public @S(20) COBOL_Literal literal;
		public @S(30) @OPT COBOL_ThruLiteral thru;

		public static class COBOL_ThruLiteral extends TokenSequence
		{
			public @S(10) COBOL_KeywordChoice thru = new COBOL_KeywordChoice("THRU", "THROUGH");
			public @S(20) COBOL_Literal literal;
		}
	}

	public @CHOICE static class COBOL_Picture_Value_Number extends TokenSequence
	{
		public @S(10) @OPT PunctuationComma comma;
		public @S(20) COBOL_Number number;
		public @S(30) @OPT COBOL_ThruNumber thru;

		public static class COBOL_ThruNumber extends TokenSequence
		{
			public @S(10) COBOL_KeywordChoice thru = new COBOL_KeywordChoice("THRU", "THROUGH");
			public @S(20) COBOL_Number number;
		}
	}

	public @CHOICE static class COBOL_Picture_Value_HexNumber extends TokenSequence
	{
		public @S(10) @OPT PunctuationComma comma;
		public @S(20) @OPT COBOL_Punctuation ampersand = new COBOL_Punctuation('&');
		public @S(30) COBOL_HexNumber hex;
	}

	public @CHOICE static class COBOL_PictureNext extends TokenSequence
	{
		public @S(10) COBOL_Keyword NEXT = new COBOL_Keyword("NEXT");
		public @S(20) @OPT COBOL_PictureNextMinus minus;

		public static class COBOL_PictureNextMinus extends TokenSequence
		{
			public @S(10) PunctuationHyphen minus;
			public @S(20) COBOL_Identifier_Reference id;
		}
	}
}
