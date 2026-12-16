// Copyright Eagle Legacy Modernization, 2010-date
// Original author: Steven A. O'Hara, Mar 31, 2024

package com.eagle.programmar.C.Expressions;

import com.eagle.interpret.EagleInterpreter;
import com.eagle.interpret.EagleRunnable;
import com.eagle.math.EagleValue;
import com.eagle.programmar.C.C_ArgumentList;
import com.eagle.programmar.C.C_Subscript;
import com.eagle.programmar.C.Runtime.C_Runtime;
import com.eagle.programmar.C.Symbols.C_Identifier_Reference;
import com.eagle.programmar.C.Terminals.C_PunctuationChoice;
import com.eagle.tokens.AbstractToken;
import com.eagle.tokens.PrimaryOperator;
import com.eagle.tokens.TokenChooser;
import com.eagle.tokens.TokenList;
import com.eagle.tokens.TokenSequence;
import com.eagle.tokens.punctuation.PunctuationLeftParen;
import com.eagle.tokens.punctuation.PunctuationRightParen;
import com.eagle.tokens.punctuation.PunctuationStar;

public class C_FunctionPointerCall extends PrimaryOperator
		implements EagleRunnable
{
	public @S(10) PunctuationLeftParen leftParen1;
	public @S(20) @OPT PunctuationStar star;
	public @S(30) C_MethodParameter firstParam;
	public @S(40) @OPT TokenList<C_MethodNextParam> moreParams; // (*fp)(args) has none; (*p->fp)(args) has one
	public @S(50) @OPT C_Subscript subscript;
	public @S(60) PunctuationRightParen rightParen1;
	public @S(70) PunctuationLeftParen leftParen2;
	public @S(80) C_ArgumentList argList;
	public @S(90) PunctuationRightParen rightParen2;
	
	public static class C_MethodParameter extends TokenChooser
	{
		public @CHOICE C_Identifier_Reference XXid;
		
		public @CHOICE static class C_MethodParam_Parens extends TokenSequence
		{
			public @S(10) PunctuationLeftParen leftParen1;
			public @S(20) @OPT PunctuationStar star;
			public @S(30) C_Identifier_Reference id;
			public @S(40) PunctuationRightParen rightParen1;
		}
	}
	
	public static class C_MethodNextParam extends TokenSequence
	{
		public @S(10) C_PunctuationChoice arrow = new C_PunctuationChoice("->", ".");
		public @S(20) C_MethodParameter nextParam;
	}

	// (*fp)(args) and (fp)(args)
	@Override
	public void interpret(EagleInterpreter interpreter)
	{
		if (moreParams != null && moreParams.size() > 0 || subscript != null && subscript.isPresent())
		{
			throw new RuntimeException("Unable to handle a call through " + this + " yet");
		}
		AbstractToken which = firstParam.getWhich();
		C_Identifier_Reference id;
		if (which instanceof C_Identifier_Reference)
		{
			id = (C_Identifier_Reference) which;
		}
		else
		{
			id = ((C_MethodParameter.C_MethodParam_Parens) which).id;
		}
		EagleValue callee = C_Runtime.of(interpreter).lookup(id);
		C_FunctionCall.pushResult(interpreter, C_FunctionCall.callValue(interpreter, callee, argList, this));
	}
}
