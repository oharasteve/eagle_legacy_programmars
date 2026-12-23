// Copyright Eagle Legacy Modernization, 2010-date
// Original author: Steven A. O'Hara, Apr 1, 2024

package com.eagle.programmar.CSharp.Expressions;

import java.util.ArrayList;

import com.eagle.generate.EagleGenerator;
import com.eagle.generate.SubstringSCEnum;
import com.eagle.interpret.EagleInterpreter;
import com.eagle.interpret.EagleRunnable;
import com.eagle.math.EagleValue;
import com.eagle.programmar.CSharp.CSharp_ArgumentList.CSharp_MoreArguments;
import com.eagle.programmar.CSharp.CSharp_Expression;
import com.eagle.programmar.CSharp.CSharp_Generator;
import com.eagle.programmar.CSharp.Methods.CSharp_StringComparison;
import com.eagle.programmar.CSharp.Methods.CSharp_StringMethods;
import com.eagle.programmar.CSharp.Symbols.CSharp_Identifier_Reference;
import com.eagle.programmar.CSharp.Terminals.CSharp_Punctuation;
import com.eagle.tokens.AbstractToken;
import com.eagle.tokens.PrecedenceOperator;
import com.eagle.tokens.interfaces.AbstractExpression;
import com.eagle.tokens.interfaces.AbstractStatement;
import com.eagle.tokens.interfaces.AbstractType;
import com.eagle.tokens.interfaces.AbstractVariable;
import com.eagle.tokens.punctuation.PunctuationPeriod;
import com.eagle.transform.EagleTransformableExpression;
import com.eagle.transform.EagleTransformer;

public class CSharp_SubfieldExpression extends PrecedenceOperator
		implements EagleRunnable, EagleTransformableExpression
{
	public @S(10) CSharp_Expression left = new CSharp_Expression(this, AllowedPrecedence.ATLEAST);
	public @S(20) @OPT CSharp_Punctuation question = new CSharp_Punctuation('?');
	public @S(30) @NOSPACE PunctuationPeriod dot;
	public @S(40) @NOSPACE CSharp_Expression right = new CSharp_Expression(this, AllowedPrecedence.HIGHER);

	// Added on the shane branch, Dec 2026: str.Method(args) and str.Length, when no grammar class of
	// its own took the call (a call on a variable reaches here as variable . call)
	@Override
	public void interpret(EagleInterpreter interpreter)
	{
		EagleValue value = interpreter.getEagleValue(left);
		AbstractToken member = right.getWhich();
		if (value == null)
		{
			throw new RuntimeException("NullReferenceException, or a static member the interpreter does not know: "
					+ member);
		}

		if (member instanceof CSharp_MethodInvocation && value.isString())
		{
			CSharp_MethodInvocation call = (CSharp_MethodInvocation) member;
			AbstractToken nameToken = call.methodName.firstId.getWhich();
			ArrayList<CSharp_Expression> args = callArguments(call);
			if (nameToken instanceof CSharp_Identifier_Reference && CSharp_StringMethods.call(interpreter,
					value.forceStringValue(), ((CSharp_Identifier_Reference) nameToken).getValue(), args))
			{
				return;
			}
		}

		throw new RuntimeException("The interpreter does not know the member " + member + " of " + value);
	}

	private static ArrayList<CSharp_Expression> callArguments(CSharp_MethodInvocation call)
	{
		ArrayList<CSharp_Expression> args = new ArrayList<CSharp_Expression>();
		if (call.argList != null && call.argList.isPresent())
		{
			if (call.argList.arg != null && call.argList.arg.isPresent())
			{
				args.add(call.argList.arg.getExpression());
			}
			for (CSharp_MoreArguments more : call.argList.moreArgs._elements)
			{
				if (more.arg != null && more.arg.isPresent()) args.add(more.arg.getExpression());
			}
		}
		return args;
	}

	// Added on the shane branch, Dec 2026: name.IndexOf(text) and name.StartsWith(text), ordinal (or with
	// no StringComparison, which the targets also do ordinally)
	@Override
	public AbstractExpression transformExpression(EagleTransformer transformer,
			EagleGenerator<AbstractStatement, AbstractExpression, AbstractVariable, AbstractType> generator)
	{
		AbstractToken member = right.getWhich();
		if (member instanceof CSharp_MethodInvocation && left.getWhich() instanceof CSharp_VariableExpression)
		{
			CSharp_MethodInvocation call = (CSharp_MethodInvocation) member;
			AbstractToken nameToken = call.methodName.firstId.getWhich();
			ArrayList<CSharp_Expression> args = callArguments(call);
			String method = (nameToken instanceof CSharp_Identifier_Reference)
					? ((CSharp_Identifier_Reference) nameToken).getValue() : "";
			if (args.size() == 2 && CSharp_StringComparison.isComparison(args.get(1)))
			{
				String comparison = CSharp_StringComparison.comparisonName(args.get(1));
				if (!"Ordinal".equals(comparison))
				{
					throw new RuntimeException("Need to implement: " + method + " with StringComparison." + comparison);
				}
				args.remove(1);
			}
			if (args.size() == 1 && (method.equals("IndexOf") || method.equals("StartsWith")))
			{
				AbstractExpression patt = transformer.transformExpression(generator, args.get(0));
				CSharp_VariableExpression varExpr = (CSharp_VariableExpression) left.getWhich();
				AbstractToken id = varExpr.variable.firstId.getWhich();
				if (id instanceof CSharp_Identifier_Reference
						&& (varExpr.variable.subscript == null || varExpr.variable.subscript.size() == 0))
				{
					if (method.equals("IndexOf"))
					{
						AbstractVariable var = generator.newVariable(((CSharp_Identifier_Reference) id).getValue());
						return generator.newIndexOfFunction(var, patt, null, SubstringSCEnum.FIRST_CHAR_IS_ZERO, this);
					}
					AbstractExpression str = transformer.transformExpression(generator, left);
					return generator.newStartsWithFunction(str, patt, null, SubstringSCEnum.FIRST_CHAR_IS_ZERO, this);
				}
			}
		}
		throw new RuntimeException("Need to implement: the member " + right + " of " + left);
	}

	public CSharp_Expression generateSubfield(CSharp_Expression leftExpr,
			CSharp_Expression rightExpr, AbstractToken source)
	{
		this.left = leftExpr;
		this.dot = new PunctuationPeriod();
		this.right = rightExpr;
		this.setTransformationSource(source);
		return CSharp_Generator.wrapExpression(this);
	}
}
