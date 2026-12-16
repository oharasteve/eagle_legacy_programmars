// Copyright Eagle Legacy Modernization, 2010-date
// Original author: Steven A. O'Hara, Sep 30, 2015

package com.eagle.programmar.AWK.Statements;

import java.util.ArrayList;

import com.eagle.generate.EagleGenerator;
import com.eagle.generate.TypeEnum;
import com.eagle.interpret.EagleInterpreter;
import com.eagle.interpret.EagleRunnable;
import com.eagle.math.EagleValue;
import com.eagle.metrics.ArgumentsMetrics;
import com.eagle.programmar.AWK.AWK_ArgumentList;
import com.eagle.programmar.AWK.AWK_ArgumentList.AWK_MoreArguments;
import com.eagle.programmar.AWK.AWK_Expression;
import com.eagle.programmar.AWK.Expressions.AWK_ImplicitConcatExpression;
import com.eagle.programmar.AWK.Expressions.AWK_ParenthesizedExpression;
import com.eagle.programmar.AWK.Expressions.AWK_RelationalExpression;
import com.eagle.programmar.AWK.Terminals.AWK_KeywordChoice;
import com.eagle.programmar.AWK.Values.AWK_Format;
import com.eagle.programmar.AWK.Values.AWK_Output;
import com.eagle.programmar.AWK.Values.AWK_Value;
import com.eagle.tokens.AbstractToken;
import com.eagle.tokens.TokenChooser;
import com.eagle.tokens.TokenSequence;
import com.eagle.tokens.interfaces.AbstractExpression;
import com.eagle.tokens.interfaces.AbstractStatement;
import com.eagle.tokens.interfaces.AbstractType;
import com.eagle.tokens.interfaces.AbstractVariable;
import com.eagle.tokens.punctuation.PunctuationLeftParen;
import com.eagle.tokens.punctuation.PunctuationRightParen;
import com.eagle.transform.EagleTransformableStatement;
import com.eagle.transform.EagleTransformer;

public class AWK_PrintStatement extends TokenSequence
		implements EagleRunnable, EagleTransformableStatement
{
	public @S(10) @DOC("#print") AWK_KeywordChoice PRINT = new AWK_KeywordChoice("print", "printf");
	public @S(20) @OPT AWK_PrintParameters params; // Without any, print prints $0

	// print (a), (b) is two arguments in parentheses, print (a, b) a list in parentheses
	public static class AWK_PrintParameters extends TokenChooser implements AbstractStatement
	{
		public @FIRST AWK_Print_NoParens XXnoParens;
		public @CHOICE AWK_Print_WithParens XXwithParens;
	}

	public static class AWK_Print_WithParens extends TokenSequence
	{
		public @S(10) PunctuationLeftParen leftParen;
		public @S(20) @OPT AWK_ArgumentList argList;
		public @S(30) PunctuationRightParen rightParen;
	}

	public static class AWK_Print_NoParens extends TokenSequence
	{
		public @S(10) AWK_ArgumentList argList;
	}

	private @SKIP ArgumentsMetrics _metrics = null;

	@Override
	public void interpret(EagleInterpreter interpreter)
	{
		if (_metrics == null)
		{
			_metrics = new ArgumentsMetrics(interpreter._metrics, PRINT.getValue(), PRINT);
		}
		ArrayList<TypeEnum> argTypes = new ArrayList<TypeEnum>();

		if (params == null || !params.isPresent())
		{
			throw new RuntimeException(PRINT.getValue() + " without arguments prints $0; input records are not supported");
		}
		AWK_ArgumentList args;
		if (params.getWhich() instanceof AWK_Print_WithParens)
		{
			args = ((AWK_Print_WithParens) params.getWhich()).argList;
		}
		else if (params.getWhich() instanceof AWK_Print_NoParens)
		{
			args = ((AWK_Print_NoParens) params.getWhich()).argList;
		}
		else
		{
			throw new RuntimeException("Unexpected print argument: " + params.toString());
		}
		if (args == null || !args.isPresent())
		{
			throw new RuntimeException(PRINT.getValue() + " without arguments prints $0; input records are not supported");
		}

		// print x > "file"
		AWK_RelationalExpression redirect = redirection();
		String target = null;
		if (redirect != null)
		{
			target = AWK_Value.toStr(interpreter.getEagleValue(redirect.right));
		}

		if (PRINT.getValue().equalsIgnoreCase("printf"))
		{
			// The first argument is the format; no newline unless the format has one
			ArrayList<EagleValue> vals = new ArrayList<EagleValue>();
			for (AWK_Expression arg : arguments(args, redirect))
			{
				EagleValue val = interpreter.getEagleValue(arg);
				vals.add(val);
				argTypes.add(val.getType());
			}
			_metrics.calledWith(argTypes);
			String fmt = AWK_Value.toStr(vals.get(0));
			EagleValue[] rest = vals.subList(1, vals.size()).toArray(new EagleValue[0]);
			AWK_Output.write(interpreter, target, AWK_Format.sprintf(fmt, rest));
			return;
		}

		// print separates its arguments with OFS (a blank) and ends with ORS (a newline).
		// An argument that is a concatenation is printed piece by piece, which is the same text.
		String ofs = AWK_Value.builtinStr(interpreter, "OFS");
		StringBuilder sb = new StringBuilder();
		boolean first = true;
		for (AWK_Expression arg : arguments(args, redirect))
		{
			if (!first) sb.append(ofs);
			first = false;
			for (AWK_Expression piece : pieces(arg))
			{
				EagleValue val = interpreter.getEagleValue(piece);
				argTypes.add(val.getType());
				sb.append(AWK_Value.toStr(val, AWK_Value.OFMT));
			}
		}
		_metrics.calledWith(argTypes);
		sb.append(AWK_Value.builtinStr(interpreter, "ORS"));
		AWK_Output.write(interpreter, target, sb.toString());
	}

	// Without parentheses, a last argument x > y is x written to the file y, not a comparison
	private AWK_RelationalExpression redirection()
	{
		if (params == null || !(params.getWhich() instanceof AWK_Print_NoParens)) return null;
		AWK_ArgumentList argList = ((AWK_Print_NoParens) params.getWhich()).argList;
		AWK_Expression last = argList.expr;
		if (argList.more != null && argList.more.size() > 0)
		{
			last = argList.more._elements.get(argList.more.size() - 1).expr;
		}
		if (last.getWhich() instanceof AWK_RelationalExpression)
		{
			AWK_RelationalExpression rel = (AWK_RelationalExpression) last.getWhich();
			if (rel.operator.getValue().equals(">")) return rel;
		}
		return null;
	}

	private static ArrayList<AWK_Expression> arguments(AWK_ArgumentList argList, AWK_RelationalExpression redirect)
	{
		ArrayList<AWK_Expression> args = arguments(argList);
		if (redirect != null)
		{
			args.set(args.size() - 1, redirect.left);
		}
		return args;
	}

	private static ArrayList<AWK_Expression> arguments(AWK_ArgumentList argList)
	{
		ArrayList<AWK_Expression> args = new ArrayList<AWK_Expression>();
		if ((argList.more == null || argList.more.size() == 0)
				&& argList.expr.getWhich() instanceof AWK_ParenthesizedExpression)
		{
			// print(x) is print x
			args.add(((AWK_ParenthesizedExpression) argList.expr.getWhich()).expression);
			return args;
		}
		args.add(argList.expr);
		if (argList.more != null)
		{
			for (AWK_MoreArguments more : argList.more._elements)
			{
				args.add(more.expr);
			}
		}
		return args;
	}

	// The pieces of a concatenation (a b c), or the expression itself
	private static ArrayList<AWK_Expression> pieces(AWK_Expression expr)
	{
		ArrayList<AWK_Expression> result = new ArrayList<AWK_Expression>();
		if (expr.getWhich() instanceof AWK_ImplicitConcatExpression)
		{
			AWK_ImplicitConcatExpression concat = (AWK_ImplicitConcatExpression) expr.getWhich();
			result.addAll(pieces(concat.left));
			result.add(concat.right);
		}
		else
		{
			result.add(expr);
		}
		return result;
	}

	@Override
	public AbstractStatement transformStatement(EagleTransformer transformer,
			EagleGenerator<AbstractStatement, AbstractExpression, AbstractVariable, AbstractType> generator)
	{
		// Pick up metrics, if known
		ArrayList<TypeEnum> metrics = transformer.findArgumentsMetric(PRINT);

		AWK_ArgumentList argList;
		AbstractToken which1 = params.getWhich();
		if (which1 instanceof AWK_Print_WithParens)
		{
			AWK_Print_WithParens with = (AWK_Print_WithParens) which1;
			argList = with.argList;
		}
		else if (which1 instanceof AWK_Print_NoParens)
		{
			AWK_Print_NoParens without = (AWK_Print_NoParens) which1;
			argList = without.argList;
		}
		else
		{
			throw new RuntimeException("Unable to handle " + which1);
		}

		if (redirection() != null)
		{
			throw new RuntimeException("print redirected to a file (print x > y) cannot be transformed yet");
		}

		ArrayList<AbstractExpression> pieces = new ArrayList<AbstractExpression>();
		ArrayList<TypeEnum> types = new ArrayList<TypeEnum>();
		int i = 0;
		for (AWK_Expression arg : arguments(argList))
		{
			for (AWK_Expression piece : pieces(arg))
			{
				pieces.add(transformer.transformExpression(generator, piece));
				if (metrics == null)
				{
					types.add(TypeEnum.STRING);
				}
				else
				{
					types.add(metrics.get(i));
				}
				i++;
			}
		}

		return generator.newPrintStatement(pieces, types, true, false, this);
	}
}
