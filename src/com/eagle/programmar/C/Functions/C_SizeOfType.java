// Copyright Eagle Legacy Modernization, 2010-date
// Original author: Steven A. O'Hara, Mar 31, 2024

package com.eagle.programmar.C.Functions;

import com.eagle.interpret.EagleInterpreter;
import com.eagle.interpret.EagleRunnable;
import com.eagle.programmar.C.C_Type;
import com.eagle.programmar.C.Runtime.C_Runtime;
import com.eagle.programmar.C.Runtime.C_TypeInfo;
import com.eagle.programmar.C.Symbols.C_Identifier_Reference;
import com.eagle.programmar.C.Terminals.C_Keyword;
import com.eagle.programmar.C.Types.C_TypeUserDefined;
import com.eagle.tokens.AbstractToken;
import com.eagle.tokens.PrimaryOperator;
import com.eagle.tokens.punctuation.PunctuationLeftParen;
import com.eagle.tokens.punctuation.PunctuationRightParen;

public class C_SizeOfType extends PrimaryOperator
		implements EagleRunnable
{
	public @S(10) C_Keyword SIZEOF = new C_Keyword("sizeof");
	public @S(20) PunctuationLeftParen leftParen;
	public @S(30) C_Type ctype;
	public @S(40) PunctuationRightParen rightParen;

	@Override
	public void interpret(EagleInterpreter interpreter)
	{
		C_Runtime runtime = C_Runtime.of(interpreter);
		C_TypeInfo type = C_TypeInfo.of(runtime, ctype, 0);
		AbstractToken base = ctype.base.getWhich();
		if (type._kind == C_TypeInfo.Kind.UNKNOWN && !type.isPointer() && base instanceof C_TypeUserDefined)
		{
			// sizeof(name) where the name is a variable, not a type
			C_Identifier_Reference ref = ((C_TypeUserDefined) base).typeName;
			C_Runtime.C_Lvalue lv = runtime.new C_SymbolLvalue(ref, ref);
			interpreter.pushInt(lv.sizeOf());
			return;
		}
		interpreter.pushInt(type.sizeOf());
	}
}
