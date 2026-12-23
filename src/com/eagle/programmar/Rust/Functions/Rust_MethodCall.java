// Copyright Eagle Legacy Modernization LLC, 2010-date
// Added on the shane branch, Dec 2026: receiver.method(args), for the generator's calls of a
// standard method that has no class of its own here (trim_end, fract). Built as the grammar's
// Rust_Subfield, which is how the parser reads such a call.

package com.eagle.programmar.Rust.Functions;

import java.util.ArrayList;

import com.eagle.programmar.Rust.Rust_Expression;
import com.eagle.programmar.Rust.Rust_Generator;
import com.eagle.programmar.Rust.Rust_Variable;
import com.eagle.programmar.Rust.Expressions.Rust_FunctionCall;
import com.eagle.programmar.Rust.Expressions.Rust_ParenthesizedExpression;
import com.eagle.programmar.Rust.Expressions.Rust_Subfield;
import com.eagle.programmar.Rust.Expressions.Rust_VariableExpression;
import com.eagle.programmar.Rust.Symbols.Rust_Identifier_Reference;
import com.eagle.tokens.AbstractToken;
import com.eagle.tokens.punctuation.PunctuationPeriod;

public final class Rust_MethodCall
{
	private Rust_MethodCall() { }

	public static Rust_Expression generateMethodCall(Rust_Expression receiver, String method,
			ArrayList<Rust_Expression> args, AbstractToken source)
	{
		Rust_Subfield mc = new Rust_Subfield();
		AbstractToken which = receiver.getWhich();
		boolean simple = which instanceof Rust_VariableExpression || which instanceof Rust_ParenthesizedExpression
				|| which instanceof Rust_FunctionCall || which instanceof Rust_Subfield
				|| which instanceof com.eagle.programmar.Rust.Terminals.Rust_GeneratedText; // self
		mc.left = simple ? receiver : Rust_ParenthesizedExpression.generateParentheses(receiver, null);
		mc.dot = new PunctuationPeriod();
		Rust_Variable name = new Rust_Variable();
		name.var = new Rust_Identifier_Reference();
		name.var.setValue(method);
		mc.right = Rust_FunctionCall.generateInvocation(null, name, args, null, source);
		mc.setTransformationSource(source);
		return Rust_Generator.wrapExpression(mc);
	}

	public static Rust_Expression generateMethodCall(Rust_Expression receiver, String method, AbstractToken source)
	{
		return generateMethodCall(receiver, method, new ArrayList<Rust_Expression>(), source);
	}

	public static Rust_Expression generateMethodCall(Rust_Expression receiver, String method, Rust_Expression arg,
			AbstractToken source)
	{
		ArrayList<Rust_Expression> args = new ArrayList<Rust_Expression>();
		args.add(arg);
		return generateMethodCall(receiver, method, args, source);
	}
}
