// Copyright Eagle Legacy Modernization LLC, 2010-date
// Added on the shane branch, Dec 2026: one word of a command, with no binary operator in it.

package com.eagle.programmar.TCL;

import com.eagle.programmar.TCL.Expressions.TCL_MultiplicativeExpression;
import com.eagle.tokens.PrecedenceOperator.AllowedPrecedence;

// Tcl splits a command into words at white space, so 'string range $s -5 1' has four words,
// not a subtraction; operators belong inside expr and conditions only.
// The same holds for the operand of a unary operator: ![string is integer $n] || $n < 0
// negates only the bracket.
// A word is a primary expression: the parser stops before the first binary operator.
public class TCL_Word extends TCL_Expression
{
	public TCL_Word()
	{
		super(new TCL_MultiplicativeExpression(), AllowedPrecedence.HIGHER);
	}
}
