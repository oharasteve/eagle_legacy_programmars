// Copyright Eagle Legacy Modernization, 2010-date
// Original author: Steven A. O'Hara, Dec 10, 2010

package com.eagle.programmar.COBOL.Statements;

import com.eagle.programmar.COBOL.COBOL_AbstractStatement;
import com.eagle.programmar.COBOL.COBOL_Statement;
import com.eagle.programmar.COBOL.Symbols.COBOL_Identifier_Reference;
import com.eagle.programmar.COBOL.Terminals.COBOL_Keyword;
import com.eagle.tokens.TokenList;
import com.eagle.tokens.TokenSequence;
import com.eagle.programmar.COBOL.COBOL_StatementOrComment;

public class COBOL_RewriteStatement extends COBOL_AbstractStatement
{
	public @S(10) @DOC("rlpsrewr.htm") COBOL_Keyword REWRITE = new COBOL_Keyword("REWRITE");
	public @S(20) COBOL_Identifier_Reference file;
	public @S(25) @OPT COBOL_RewriteFrom from;
	public @S(30) @OPT COBOL_RewriteKey key;
	public @S(40) @OPT COBOL_Keyword ENDREWRITE = new COBOL_Keyword("END-REWRITE");

	public static class COBOL_RewriteFrom extends TokenSequence
	{
		public @S(10) COBOL_Keyword FROM = new COBOL_Keyword("FROM");
		public @S(20) COBOL_Identifier_Reference from;
	}

	public static class COBOL_RewriteKey extends TokenSequence
	{
		public @S(10) COBOL_Keyword INVALID = new COBOL_Keyword("INVALID");
		public @S(20) COBOL_Keyword KEY = new COBOL_Keyword("KEY");
		public @S(30) TokenList<COBOL_StatementOrComment> statements;
	}
}
