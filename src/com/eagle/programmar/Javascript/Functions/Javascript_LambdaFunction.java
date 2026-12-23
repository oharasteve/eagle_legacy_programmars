// Copyright Eagle Legacy Modernization, 2010-date
// Original author: Steven A. O'Hara, Apr 1, 2024

package com.eagle.programmar.Javascript.Functions;

import com.eagle.generate.EagleGenerator;
import com.eagle.programmar.Javascript.Javascript_FunctionValues;
import com.eagle.tokens.interfaces.AbstractExpression;
import com.eagle.tokens.interfaces.AbstractStatement;
import com.eagle.tokens.interfaces.AbstractType;
import com.eagle.tokens.interfaces.AbstractVariable;
import com.eagle.transform.EagleTransformableExpression;
import com.eagle.transform.EagleTransformer;
import com.eagle.programmar.Javascript.Javascript_Element;
import com.eagle.interpret.EagleInterpreter;
import com.eagle.interpret.EagleRunnable;
import com.eagle.tokens.AbstractToken;
import com.eagle.math.EagleValue;
import com.eagle.programmar.Javascript.Runtime.JsValues;
import com.eagle.metrics.ReturnMetrics;
import com.eagle.programmar.Javascript.Runtime.JsRuntime;
import com.eagle.programmar.Javascript.Javascript_Pattern;
import com.eagle.programmar.Javascript.TypeScript.TS_TypeAnnotation;
import com.eagle.programmar.Javascript.TypeScript.TS_Generics;
import com.eagle.programmar.Javascript.Javascript_Expression;
import com.eagle.programmar.Javascript.Javascript_FunctionBody;
import com.eagle.programmar.Javascript.Symbols.Javascript_Variable_Definition;
import com.eagle.programmar.Javascript.Terminals.Javascript_Keyword;
import com.eagle.programmar.Javascript.Terminals.Javascript_Punctuation;
import com.eagle.tokens.PrimaryOperator;
import com.eagle.tokens.SeparatedList;
import com.eagle.tokens.TokenChooser;
import com.eagle.tokens.TokenSequence;
import com.eagle.tokens.punctuation.PunctuationComma;
import com.eagle.tokens.punctuation.PunctuationEquals;
import com.eagle.tokens.punctuation.PunctuationLeftParen;
import com.eagle.tokens.punctuation.PunctuationRightParen;

public class Javascript_LambdaFunction extends PrimaryOperator implements EagleRunnable, EagleTransformableExpression
{
	public @S(10) @OPT Javascript_Keyword ASYNC = new Javascript_Keyword("async");
	public @S(20) Javascript_LambdaParams params;
	public @S(30) Javascript_Punctuation arrow = new Javascript_Punctuation("=>");
	public @S(40) Javascript_LambdaBody body;

	public @SKIP ReturnMetrics _returnMetrics = null; // what a call gave back (Dec 2026)

	public static class Javascript_LambdaParams extends TokenChooser
	{
		public @CHOICE Javascript_LambdaParam XXparam;

		public @CHOICE static class Javascript_LambdaManyParams extends TokenSequence
		{
			public @S(5) @OPT TS_Generics generics;
			public @S(10) PunctuationLeftParen leftParen;
			public @S(20) @OPT SeparatedList<Javascript_LambdaParam, PunctuationComma> params;
			public @S(30) PunctuationRightParen rightParen;
			public @S(40) @OPT TS_TypeAnnotation returns;
		}
	}
	
	public static class Javascript_LambdaParam extends TokenSequence
	{
		public @S(10) @OPT Javascript_Punctuation rest = new Javascript_Punctuation("...");
		public @S(20) Javascript_LambdaParamName param;
		public @S(23) @OPT Javascript_Punctuation optional = new Javascript_Punctuation("?");
		public @S(26) @OPT TS_TypeAnnotation tsType;
		public @S(30) @OPT Javascript_LambdaInitValue init;

		public static class Javascript_LambdaParamName extends TokenChooser
		{
			public @CHOICE Javascript_Variable_Definition XXid;
			public @CHOICE Javascript_Pattern.Javascript_ObjectPattern XXobjectPattern;
			public @CHOICE Javascript_Pattern.Javascript_ArrayPattern XXarrayPattern;
		}

		public static class Javascript_LambdaInitValue extends TokenSequence
		{
			public @S(10) PunctuationEquals equals;
			public @S(20) Javascript_Expression initValue;
		}
	}

	public static class Javascript_LambdaBody extends TokenChooser
	{
		public @CHOICE Javascript_FunctionBody XXblock;
		// An expression, not a statement (changed Oct 2026, shane branch): a statement body
		// swallowed the comma-separated properties that followed a lambda in an object literal.
		public @CHOICE Javascript_Expression XXexpr;
	}

	@Override
	public void interpret(EagleInterpreter interpreter)
	{
		JsRuntime rt = JsRuntime.of(interpreter);
		JsValues.JsFunction f = new JsValues.JsFunction("anonymous", this, rt.env);
		f.boundThis = rt.thisValue(); // an arrow keeps the this of where it was written
		interpreter.pushEagleValue(f);
	}

	/** A function value: the generator's closure (Rust: |x: i32| x * 2). */
	@Override
	public AbstractExpression transformExpression(EagleTransformer transformer,
			EagleGenerator<AbstractStatement, AbstractExpression, AbstractVariable, AbstractType> generator)
	{
		return Javascript_FunctionValues.closure(transformer, generator, Javascript_FunctionValues.shape(this), this);
	}

	// Added on the shane branch, Dec 2026, for the TypeScript_Generator

	/** (a: T, b: U) => value, or => { statements }; a type may be null. Exactly one of body and exprBody. */
	public static Javascript_Expression generateLambda(java.util.ArrayList<String> names,
			java.util.ArrayList<com.eagle.programmar.Javascript.TypeScript.TS_Type> types,
			java.util.ArrayList<com.eagle.programmar.Javascript.Javascript_Statement> body, Javascript_Expression exprBody,
			com.eagle.tokens.AbstractToken source)
	{
		Javascript_LambdaParams.Javascript_LambdaManyParams many = new Javascript_LambdaParams.Javascript_LambdaManyParams();
		many.leftParen = new PunctuationLeftParen();
		many.rightParen = new PunctuationRightParen();
		many.params = new SeparatedList<Javascript_LambdaParam, PunctuationComma>();
		many.params.setPresent(!names.isEmpty());
		for (int i = 0; i < names.size(); i++)
		{
			if (i > 0) many.params.addSecondaryElement(new PunctuationComma());
			Javascript_LambdaParam param = new Javascript_LambdaParam();
			param.param = new Javascript_LambdaParam.Javascript_LambdaParamName();
			Javascript_Variable_Definition id = new Javascript_Variable_Definition();
			id.setValue(com.eagle.programmar.Javascript.Javascript_Variable.safeName(names.get(i)));
			param.param.setWhich(id);
			if (types != null && types.get(i) != null)
			{
				param.tsType = TS_TypeAnnotation.generateAnnotation(types.get(i));
				param.tsType.setPresent(true);
			}
			many.params.addPrimaryElement(param);
		}

		Javascript_LambdaFunction lambda = new Javascript_LambdaFunction();
		lambda.params = new Javascript_LambdaParams();
		lambda.params.setWhich(many);
		lambda.body = new Javascript_LambdaBody();
		if (exprBody != null)
		{
			lambda.body.setWhich(exprBody);
		}
		else
		{
			com.eagle.programmar.Javascript.Javascript_Function function = new com.eagle.programmar.Javascript.Javascript_Function();
			function.newTypeScriptFunction(null, "lambda");
			for (com.eagle.programmar.Javascript.Javascript_Statement stmt : body) if (stmt != null) function.addStatement(stmt);
			lambda.body.setWhich(function.implementation.body);
		}
		lambda.setTransformationSource(source);
		return com.eagle.programmar.Javascript.TypeScript.TypeScript_Generator.wrapExpression(lambda);
	}
}
