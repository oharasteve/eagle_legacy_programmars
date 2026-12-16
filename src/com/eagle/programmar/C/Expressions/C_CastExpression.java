// Copyright Eagle Legacy Modernization, 2010-date
// Original author: Steven A. O'Hara, Mar 31, 2024

package com.eagle.programmar.C.Expressions;

import com.eagle.interpret.EagleInterpreter;
import com.eagle.interpret.EagleRunnable;
import com.eagle.math.EagleValue;
import com.eagle.programmar.C.C_Expression;
import com.eagle.programmar.C.C_Type;
import com.eagle.programmar.C.Runtime.C_Indeterminate;
import com.eagle.programmar.C.Runtime.C_Runtime;
import com.eagle.programmar.C.Runtime.C_TypeInfo;
import com.eagle.programmar.C.Symbols.C_Identifier_Reference;
import com.eagle.programmar.C.Terminals.C_CastLookahead;
import com.eagle.programmar.C.Types.C_TypeUserDefined;
import com.eagle.tokens.AbstractToken;
import com.eagle.tokens.PrecedenceOperator;
import com.eagle.tokens.PrecedenceOperator.AllowedPrecedence;
import com.eagle.tokens.PrimaryOperator;
import com.eagle.tokens.punctuation.PunctuationLeftParen;
import com.eagle.tokens.punctuation.PunctuationRightParen;

public class C_CastExpression extends PrimaryOperator
		implements EagleRunnable
{
	public @S(10) PunctuationLeftParen leftParen;
	public @S(20) C_Type ctype;
	public @S(30) PunctuationRightParen rightParen;
	public @S(35) C_CastLookahead lookahead; // Added on the shane branch, Dec 2026: is (x) + 1 a cast?
	public @S(40) C_Expression expr = new C_Expression(C_MultiplicativeExpression.class,
			AllowedPrecedence.HIGHER); // -a * b is (-a) * b; (int) x + 1 is ((int) x) + 1

	@Override
	public void interpret(EagleInterpreter interpreter)
	{
		C_Runtime runtime = C_Runtime.of(interpreter);
		C_Identifier_Reference notAType = notAType(runtime);
		if (notAType != null)
		{
			// (x) + 1, (x) - 1, (x) * y and (x) & y parse as casts to a type named x; when x is a
			// variable they are the binary operators, as a C compiler (which knows its typedefs) reads them
			interpretAsBinary(interpreter, runtime, notAType);
			return;
		}
		EagleValue value = interpreter.getEagleValue(expr);
		C_TypeInfo type = C_TypeInfo.of(runtime, ctype, 0);
		if (type._kind == C_TypeInfo.Kind.VOID && !type.isPointer())
		{
			interpreter.pushEagleValue(new C_Indeterminate("a (void) expression"));
			return;
		}
		interpreter.pushEagleValue(runtime.convert(value, type));
	}

	// The name in (name) when it is not a type at all
	private C_Identifier_Reference notAType(C_Runtime runtime)
	{
		if (ctype.modifiers != null && ctype.modifiers.size() > 0) return null;
		if (ctype.afterStars != null && ctype.afterStars.size() > 0) return null;
		if (ctype.function != null && ctype.function.isPresent()) return null;
		if (!(ctype.base.getWhich() instanceof C_TypeUserDefined)) return null;
		C_TypeUserDefined user = (C_TypeUserDefined) ctype.base.getWhich();
		if (user.STRUCT != null && user.STRUCT.isPresent()) return null;
		if (user.stars != null && user.stars.size() > 0) return null;
		if (C_TypeInfo.of(runtime, ctype, 0)._kind != C_TypeInfo.Kind.UNKNOWN) return null;
		return user.typeName;
	}

	private void interpretAsBinary(EagleInterpreter interpreter, C_Runtime runtime, C_Identifier_Reference name)
	{
		AbstractToken operand = expr.getWhich();
		String oper;
		C_Expression right;
		if (operand instanceof C_NegativeExpression)
		{
			oper = ((C_NegativeExpression) operand).operator.getValue();
			right = ((C_NegativeExpression) operand).expr;
		}
		else if (operand instanceof C_StarExpression)
		{
			oper = "*";
			right = ((C_StarExpression) operand).expr;
		}
		else if (operand instanceof C_AddressOfVariable)
		{
			oper = "&";
			right = ((C_AddressOfVariable) operand).expr;
		}
		else
		{
			throw new RuntimeException("(" + name + ") is not a type here, so " + this + " is not a cast");
		}

		// The parse bound the cast tighter than C binds the binary operator: refuse to guess when
		// the difference would show, as in (x) + 2 * 3 or (x) & 1 == 1
		AbstractToken parent = getParent() == null ? null : getParent().getParent();
		if (parent != null && leftOperand(parent) == getParent())
		{
			boolean tighter = parent instanceof C_MultiplicativeExpression;
			if (oper.equals("&"))
			{
				tighter = tighter || parent instanceof C_AdditiveExpression || parent instanceof C_ShiftExpression
						|| parent instanceof C_RelationalExpression || parent instanceof C_EqualityExpression;
			}
			if (tighter && !oper.equals("*"))
			{
				throw new RuntimeException("Cannot tell how to read " + parent
						+ ": (" + name + ") is a variable, not a type, and the parser read it as a cast");
			}
		}

		EagleValue left = runtime.lookup(name);
		EagleValue value = interpreter.getEagleValue(right);
		switch (oper)
		{
		case "+":
		case "-":
			interpreter.pushEagleValue(C_Runtime.additive(left, oper, value));
			return;
		case "*":
			interpreter.pushEagleValue(C_Runtime.multiplicative(left, oper, value));
			return;
		default:
			interpreter.pushEagleValue(C_Runtime.bitwise(left, oper, value));
			return;
		}
	}

	// The left operand of a binary operator
	private static Object leftOperand(AbstractToken parent)
	{
		if (!(parent instanceof PrecedenceOperator)) return null;
		try
		{
			return parent.getClass().getField("left").get(parent);
		}
		catch (NoSuchFieldException | IllegalAccessException ex)
		{
			return null;
		}
	}
}
