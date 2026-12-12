// Copyright Eagle Legacy Modernization LLC, 2010-date
// Original author: Steven A. O'Hara, Aug 13, 2022

package com.eagle.programmar.COBOL;

import com.eagle.programmar.COBOL.COBOL_WorkingStorage.COBOL_CopyOrDataDeclaration;
import com.eagle.programmar.COBOL.Symbols.COBOL_File_Definition;
import com.eagle.programmar.COBOL.Symbols.COBOL_Identifier_Reference;
import com.eagle.programmar.COBOL.Terminals.COBOL_Keyword;
import com.eagle.programmar.COBOL.Terminals.COBOL_KeywordChoice;
import com.eagle.programmar.COBOL.Terminals.COBOL_Literal;
import com.eagle.programmar.COBOL.Terminals.COBOL_Number;
import com.eagle.tokens.TokenChooser;
import com.eagle.tokens.TokenList;
import com.eagle.tokens.TokenSequence;
import com.eagle.tokens.punctuation.PunctuationPeriod;

public class COBOL_FileDescriptor extends TokenSequence
{
	public @S(10) COBOL_KeywordChoice fd_sd = new COBOL_KeywordChoice("FD", "SD");
	public @S(20) COBOL_File_Definition id;
	public @S(30) @OPT TokenList<COBOL_FD_Clause> clauses; // In any order, as the compilers accept them

	public static class COBOL_FD_Clause extends TokenChooser
	{
		public @CHOICE COBOL_FD_ReportExternal XXreportExternal;
		public @CHOICE COBOL_FD_RecordContains XXrecordContains;
		public @CHOICE COBOL_FD_RecordIsVarying XXrecordIsVarying;
		public @CHOICE COBOL_FD_LabelRecordStandard XXlabelRecordStandard;
		public @CHOICE COBOL_FD_LabelRecordOmitted XXlabelRecordOmitted;
		public @CHOICE COBOL_FD_RecordingMode XXrecordingMode;
		public @CHOICE COBOL_FD_BlockContains XXblockContains;
		public @CHOICE COBOL_FD_DataRecord XXdataRecord;
		public @CHOICE COBOL_FD_CodeSet XXcodeSet;
	}

	public static class COBOL_FD_CodeSet extends TokenSequence
	{
		public @S(10) COBOL_Keyword CODESET = new COBOL_Keyword("CODE-SET");
		public @S(20) @OPT COBOL_Keyword IS = new COBOL_Keyword("IS");
		public @S(30) COBOL_Identifier_Reference alphabet;
	}

	public static class COBOL_FD_BlockContains extends TokenSequence
	{
		public @S(10) COBOL_Keyword BLOCK = new COBOL_Keyword("BLOCK");
		public @S(20) COBOL_Keyword CONTAINS = new COBOL_Keyword("CONTAINS");
		public @S(30) COBOL_Number count;
		public @S(40) @OPT COBOL_FD_ToCount to;
		public @S(50) @OPT COBOL_KeywordChoice units = new COBOL_KeywordChoice("RECORDS", "CHARACTERS");
	}

	public static class COBOL_FD_ToCount extends TokenSequence
	{
		public @S(10) COBOL_Keyword TO = new COBOL_Keyword("TO");
		public @S(20) COBOL_Number count;
	}

	public static class COBOL_FD_DataRecord extends TokenSequence
	{
		public @S(10) COBOL_Keyword DATA = new COBOL_Keyword("DATA");
		public @S(20) COBOL_KeywordChoice RECORD = new COBOL_KeywordChoice("RECORD", "RECORDS");
		public @S(30) @OPT COBOL_KeywordChoice IS = new COBOL_KeywordChoice("IS", "ARE");
		public @S(40) TokenList<COBOL_Identifier_Reference> records;
	}
	public @S(90) PunctuationPeriod dot;
	public @S(100) @OPT TokenList<COBOL_CopyOrDataDeclaration> dataDeclarations;

	public static class COBOL_FD_ReportExternal extends TokenChooser
	{
		public @CHOICE static class COBOL_FD_ReportIs extends TokenSequence
		{
			public @S(10) COBOL_Keyword REPORT = new COBOL_Keyword("REPORT");
			public @S(20) COBOL_Keyword IS = new COBOL_Keyword("IS");
			public @S(30) @OPT COBOL_Keyword EXTERNAL = new COBOL_Keyword("EXTERNAL");
			public @S(40) @OPT COBOL_Identifier_Reference reportId;
		}

		public @CHOICE static class COBOL_FD_IsExternal extends TokenSequence
		{
			public @S(10) COBOL_Keyword IS = new COBOL_Keyword("IS");
			public @S(20) COBOL_Keyword EXTERNAL = new COBOL_Keyword("EXTERNAL");
			public @S(30) @OPT COBOL_Identifier_Reference reportId;
		}
	}

	public static class COBOL_FD_RecordContains extends TokenSequence
	{
		public @S(10) COBOL_Keyword RECORD = new COBOL_Keyword("RECORD");
		public @S(20) COBOL_Keyword CONTAINS = new COBOL_Keyword("CONTAINS");
		public @S(30) COBOL_Number count;
		public @S(35) @OPT COBOL_FD_ToCount to;
		public @S(40) @OPT COBOL_Keyword CHARACTERS = new COBOL_Keyword("CHARACTERS");
	}

	public static class COBOL_FD_RecordIsVarying extends TokenSequence
	{
		public @S(10) COBOL_Keyword RECORD = new COBOL_Keyword("RECORD");
		public @S(20) @OPT COBOL_Keyword IS = new COBOL_Keyword("IS");
		public @S(30) COBOL_Keyword VARYING = new COBOL_Keyword("VARYING");
		public @S(40) @OPT COBOL_Keyword IN = new COBOL_Keyword("IN");
		public @S(50) @OPT COBOL_Keyword SIZE = new COBOL_Keyword("SIZE");
		public @S(55) @OPT COBOL_FD_VaryingFrom from;
		public @S(57) @OPT COBOL_FD_ToCount to;
		public @S(58) @OPT COBOL_Keyword CHARACTERS = new COBOL_Keyword("CHARACTERS");
		public @S(60) @OPT COBOL_FD_VaryingDepending depending;

		public static class COBOL_FD_VaryingFrom extends TokenSequence
		{
			public @S(10) COBOL_Keyword FROM = new COBOL_Keyword("FROM");
			public @S(20) COBOL_Number count;
		}

		public static class COBOL_FD_VaryingDepending extends TokenSequence
		{
			public @S(10) COBOL_Keyword DEPENDING = new COBOL_Keyword("DEPENDING");
			public @S(20) COBOL_Keyword ON = new COBOL_Keyword("ON");
			public @S(30) COBOL_Identifier_Reference what;
		}
	}

	public static class COBOL_FD_LabelRecordStandard extends TokenSequence
	{
		// LABEL RECORD STANDARD VALUE OF FILE-ID "HLP\APACHELP.APC"
		public @S(10) COBOL_Keyword LABEL = new COBOL_Keyword("LABEL");
		public @S(20) COBOL_KeywordChoice RECORD = new COBOL_KeywordChoice("RECORD", "RECORDS");
		public @S(30) @OPT COBOL_KeywordChoice IS1 = new COBOL_KeywordChoice("IS", "ARE");
		public @S(40) COBOL_Keyword STANDARD = new COBOL_Keyword("STANDARD");
		public @S(50) @OPT COBOL_FD_LabelRecordValue labelValue;

		public static class COBOL_FD_LabelRecordValue extends TokenSequence
		{
			public @S(10) COBOL_Keyword VALUE = new COBOL_Keyword("VALUE");
			public @S(20) COBOL_Keyword OF = new COBOL_Keyword("OF");
			public @S(30) COBOL_Keyword FILEID = new COBOL_Keyword("FILE-ID");
			public @S(40) @OPT COBOL_Keyword IS2 = new COBOL_Keyword("IS");
			public @S(50) COBOL_FileId fileId;

			public static class COBOL_FileId extends TokenChooser
			{
				public @CHOICE COBOL_Identifier_Reference XXfileRef;
				public @CHOICE COBOL_Literal XXfileName;
			}
		}
	}

	public static class COBOL_FD_RecordingMode extends TokenSequence
	{
		public @S(10) COBOL_Keyword RECORDING = new COBOL_Keyword("RECORDING");
		public @S(20) COBOL_Keyword MODE = new COBOL_Keyword("MODE");
		public @S(30) @OPT COBOL_Keyword IS = new COBOL_Keyword("IS");
		public @S(40) COBOL_KeywordChoice mode = new COBOL_KeywordChoice("VARIABLE", "FIXED", "V", "F", "U", "S");
	}

	public static class COBOL_FD_LabelRecordOmitted extends TokenSequence
	{
		// LABEL RECORD STANDARD VALUE OF FILE-ID "HLP\APACHELP.APC"
		public @S(10) COBOL_Keyword LABEL = new COBOL_Keyword("LABEL");
		public @S(20) COBOL_KeywordChoice RECORD = new COBOL_KeywordChoice("RECORD", "RECORDS");
		public @S(25) @OPT COBOL_KeywordChoice IS = new COBOL_KeywordChoice("IS", "ARE");
		public @S(30) COBOL_Keyword OMITTED = new COBOL_Keyword("OMITTED");
		public @S(40) @OPT COBOL_FD_Linage linage;

		public static class COBOL_FD_Linage extends TokenSequence
		{
			public @S(10) COBOL_Keyword LINAGE = new COBOL_Keyword("LINAGE");
			public @S(20) @OPT COBOL_Keyword IS = new COBOL_Keyword("IS");
			public @S(30) COBOL_Expression linage;
		}
	}
}