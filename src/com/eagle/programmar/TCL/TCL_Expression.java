// Copyright Eagle Legacy Modernization LLC, 2010-date
// Original author: Steven A. O'Hara, Nov 15, 2014

package com.eagle.programmar.TCL;

import com.eagle.programmar.TCL.Expressions.TCL_AdditiveExpression;
import com.eagle.programmar.TCL.Expressions.TCL_ArrayExpression;
import com.eagle.programmar.TCL.Expressions.TCL_BitwiseExpression;
import com.eagle.programmar.TCL.Expressions.TCL_BitwiseNotExpression;
import com.eagle.programmar.TCL.Expressions.TCL_BuiltIns;
import com.eagle.programmar.TCL.Expressions.TCL_LogicalAndExpression;
import com.eagle.programmar.TCL.Expressions.TCL_LogicalNotExpression;
import com.eagle.programmar.TCL.Expressions.TCL_LogicalOrExpression;
import com.eagle.programmar.TCL.Expressions.TCL_MultiplicativeExpression;
import com.eagle.programmar.TCL.Expressions.TCL_ParenthesizedExpression;
import com.eagle.programmar.TCL.Expressions.TCL_RelationalExpression;
import com.eagle.programmar.TCL.Expressions.TCL_SignedExpression;
import com.eagle.programmar.TCL.Expressions.TCL_VariableExpression;
import com.eagle.programmar.TCL.Functions.TCL_BracketExpr;
import com.eagle.programmar.TCL.Functions.TCL_BracketFunction;
import com.eagle.programmar.TCL.Functions.TCL_BracketLindex;
import com.eagle.programmar.TCL.Functions.TCL_BracketLindexList;
import com.eagle.programmar.TCL.Functions.TCL_BracketList;
import com.eagle.programmar.TCL.Functions.TCL_BracketLlength;
import com.eagle.programmar.TCL.Functions.TCL_BracketStringCase;
import com.eagle.programmar.TCL.Functions.TCL_BracketStringCat;
import com.eagle.programmar.TCL.Functions.TCL_BracketStringFind;
import com.eagle.programmar.TCL.Functions.TCL_BracketStringFirst;
import com.eagle.programmar.TCL.Functions.TCL_BracketStringIndex;
import com.eagle.programmar.TCL.Functions.TCL_BracketStringIs;
import com.eagle.programmar.TCL.Functions.TCL_BracketStringLength;
import com.eagle.programmar.TCL.Functions.TCL_BracketStringRange;
import com.eagle.programmar.TCL.Functions.TCL_BracketStringTrim;
import com.eagle.programmar.TCL.Functions.TCL_BracketVariableCommand;
import com.eagle.programmar.TCL.Terminals.TCL_BareWord;
import com.eagle.programmar.TCL.Terminals.TCL_BraceWord;
import com.eagle.programmar.TCL.Terminals.TCL_HexNumber;
import com.eagle.programmar.TCL.Terminals.TCL_Literal;
import com.eagle.programmar.TCL.Terminals.TCL_Number;
import com.eagle.interpret.EagleInterpreter;
import com.eagle.math.EagleValue;
import com.eagle.tokens.AbstractToken;
import com.eagle.tokens.PrecedenceChooser;
import com.eagle.tokens.PrecedenceOperator;
import com.eagle.tokens.PrecedenceOperator.AllowedPrecedence;
import com.eagle.tokens.interfaces.AbstractExpression;

public class TCL_Expression extends PrecedenceChooser implements AbstractExpression
{
	private static OperatorList _operators = new OperatorList();

	public TCL_Expression()
	{
		super(_operators);
	}

	public TCL_Expression(PrecedenceOperator token, AllowedPrecedence allowed)
	{
		super(_operators, allowed, token.getClass());
	}

	// Shane branch, Dec 2026: Tcl's idea of true, for conditions and && || !
	// A number is true unless zero; yes/no, true/false, on/off and their abbreviations are booleans.
	public static boolean isTrue(EagleInterpreter interpreter, AbstractToken expr)
	{
		EagleValue value = interpreter.getEagleValue(expr);
		if (!value.isString()) return value.forceBooleanValue();

		String s = value.forceStringValue().trim();
		Boolean bool = booleanWord(s);
		if (bool != null) return bool.booleanValue();
		if (s.matches("[+-]?([0-9]+\\.?[0-9]*|\\.[0-9]+)([eE][+-]?[0-9]+)?"))
		{
			return Double.parseDouble(s) != 0.0;
		}
		throw new RuntimeException("expected boolean value but got \"" + s + "\"");
	}

	public static Boolean booleanWord(String s)
	{
		if (s.matches("(?i)1|t(r(ue?)?)?|y(es?)?|on")) return Boolean.TRUE;
		if (s.matches("(?i)0|f(a(l(se?)?)?)?|no?|off?")) return Boolean.FALSE;
		return null;
	}

	//
	// Note: All fields should stay in @P(#) order.
	// The # determines operator precedence.
	//

	///////////////////////////////////////////////
	// Terminals

	public @P(10) TCL_HexNumber hex;
	public @P(20) TCL_Number number;
	public @P(30) TCL_Literal literal;

	///////////////////////////////////////////////
	// Primary expressions

	public @P(100) TCL_SignedExpression signedExpression;
	public @P(110) TCL_BitwiseNotExpression notExpression;
	public @P(120) TCL_LogicalNotExpression bangExpression;
	public @P(130) TCL_BuiltIns builtIn;
	public @P(135) TCL_BareWord bareWord;	// Before variables: in an expression a variable needs its $
	public @P(140) TCL_VariableExpression variableExpression;
	public @P(150) TCL_ParenthesizedExpression parenthesizedExpression;
	public @P(160) TCL_ArrayExpression arrayExpression;
	public @P(165) TCL_BraceWord braceWord;
	public @P(170) TCL_BracketExpr exprExpression;
	public @P(180) TCL_BracketLindex lindexExpression;
	public @P(185) TCL_BracketLindexList lindexListExpression;
	public @P(190) TCL_BracketStringFirst stringFirstExpression;
	public @P(195) TCL_BracketStringFind stringFindExpression;
	public @P(200) TCL_BracketStringLength stringLengthExpression;
	public @P(210) TCL_BracketStringCat stringCatExpression;
	public @P(211) TCL_BracketStringIs stringIsExpression;
	public @P(212) TCL_BracketStringTrim stringTrimExpression;
	public @P(213) TCL_BracketStringRange stringRangeExpression;
	public @P(214) TCL_BracketStringIndex stringIndexExpression;
	public @P(215) TCL_BracketStringCase stringCaseExpression;
	public @P(216) TCL_BracketList listExpression;
	public @P(217) TCL_BracketLlength llengthExpression;
	public @P(218) TCL_BracketVariableCommand variableCommand;
	public @P(220) TCL_BracketFunction functionCall;

	///////////////////////////////////////////////
	// Binary expressions

	public @P(1000) TCL_MultiplicativeExpression multiplicativeExpression;
	public @P(1010) TCL_AdditiveExpression additiveExpression;
	public @P(1020) TCL_RelationalExpression relationalExpression;
	public @P(1030) TCL_BitwiseExpression bitwiseExpression;
	public @P(1040) TCL_LogicalAndExpression conditionalAndExpression;
	public @P(1050) TCL_LogicalOrExpression conditionalOrExpression;
}
