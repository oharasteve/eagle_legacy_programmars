// Copyright Eagle Legacy Modernization, 2010-date
// Original author: Steven A. O'Hara, Dec 14, 2010

package com.eagle.programmar.COBOL.Statements;

import com.eagle.programmar.COBOL.COBOL_AbstractStatement;
import com.eagle.programmar.COBOL.Symbols.COBOL_Identifier_Reference;
import com.eagle.programmar.COBOL.Terminals.COBOL_Keyword;
import com.eagle.tokens.TokenList;
import com.eagle.programmar.COBOL.Expressions.COBOL_VariableExpression.COBOL_VariableRef;

public class COBOL_InitializeStatement extends COBOL_AbstractStatement
{
	public @S(10) @DOC("rlpsinit.htm") COBOL_Keyword INITIALIZE = new COBOL_Keyword("INITIALIZE");
	public @S(20) TokenList<COBOL_VariableRef> what;
}
