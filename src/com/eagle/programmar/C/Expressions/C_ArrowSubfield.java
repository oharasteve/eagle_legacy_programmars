// Copyright Eagle Legacy Modernization, 2010-date
// Original author: Steven A. O'Hara, Mar 31, 2024

package com.eagle.programmar.C.Expressions;

import com.eagle.interpret.EagleInterpreter;
import com.eagle.interpret.EagleRunnable;
import com.eagle.math.EagleValue;
import com.eagle.programmar.C.C_Expression;
import com.eagle.programmar.C.C_Variable;
import com.eagle.programmar.C.Runtime.C_Indeterminate;
import com.eagle.programmar.C.Runtime.C_Runtime;
import com.eagle.programmar.C.Runtime.C_Struct;
import com.eagle.programmar.C.Symbols.C_Identifier_Reference;
import com.eagle.programmar.C.Terminals.C_Punctuation;
import com.eagle.tokens.PrecedenceOperator;

public class C_ArrowSubfield extends PrecedenceOperator
		implements EagleRunnable
{
	public @S(10) C_Expression left = new C_Expression(this, AllowedPrecedence.ATLEAST);
	public @S(20) C_Punctuation arrow = new C_Punctuation("->");
	public @S(30) C_Expression rightArrow = new C_Expression(this, AllowedPrecedence.HIGHER);

	@Override
	public void interpret(EagleInterpreter interpreter)
	{
		interpreter.pushEagleValue(member(interpreter, left, rightArrow, true));
	}

	// s.field or p->field; s.fp(args) calls the function the field points to
	public static EagleValue member(EagleInterpreter interpreter, C_Expression left, C_Expression right, boolean arrow)
	{
		C_Runtime runtime = C_Runtime.of(interpreter);
		EagleValue base = interpreter.getEagleValue(left);
		if (right.getWhich() instanceof C_FunctionCall)
		{
			C_FunctionCall call = (C_FunctionCall) right.getWhich();
			EagleValue structValue = arrow ? runtime.derefValue(base) : base;
			if (!(structValue instanceof C_Struct)) throw new RuntimeException("Not a struct: " + structValue);
			C_Variable name = call.functionName;
			if (!(name.firstId.getWhich() instanceof C_Identifier_Reference)
					|| name.moreIds != null && name.moreIds.size() > 0
					|| name.subscript != null && name.subscript.size() > 0)
			{
				throw new RuntimeException("Unable to handle the call " + name);
			}
			String field = ((C_Identifier_Reference) name.firstId.getWhich()).getValue();
			EagleValue callee = ((C_Struct) structValue).get(field);
			EagleValue result = C_FunctionCall.callValue(interpreter, callee, call.argList, call);
			if (result == null) return new C_Indeterminate("the value of a void function");
			return result;
		}
		return C_Runtime.decay(runtime.member(base, right, arrow).get());
	}
}
