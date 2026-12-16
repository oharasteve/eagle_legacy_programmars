// Copyright Eagle Legacy Modernization LLC, 2010-date
// Original author: Steven A. O'Hara, Dec 15, 2013

package com.eagle.programmar.Lisp.Functions;

import java.util.ArrayList;
import java.util.LinkedHashMap;

import com.eagle.generate.EagleGenerator;
import com.eagle.generate.TypeEnum;
import com.eagle.interpret.EagleInterpreter;
import com.eagle.interpret.EagleRunnable;
import com.eagle.metrics.ArgumentsMetrics;
import com.eagle.metrics.CallMetrics;
import com.eagle.metrics.ReturnMetrics;
import com.eagle.programmar.Lisp.Lisp_Expression;
import com.eagle.programmar.Lisp.Lisp_Syntax;
import com.eagle.programmar.Lisp.Lisp_Transform;
import com.eagle.programmar.Lisp.Symbols.Lisp_Function_Definition;
import com.eagle.programmar.Lisp.Symbols.Lisp_Parameter_Definition;
import com.eagle.programmar.Lisp.Terminals.Lisp_Keyword;
import com.eagle.scope.EagleScope;
import com.eagle.scope.EagleScope.EagleScopeInterface;
import com.eagle.tokens.AbstractFunction;
import com.eagle.tokens.AbstractToken;
import com.eagle.tokens.PrimaryOperator;
import com.eagle.tokens.TokenList;
import com.eagle.tokens.TokenSequence;
import com.eagle.tokens.interfaces.AbstractExpression;
import com.eagle.tokens.interfaces.AbstractStatement;
import com.eagle.tokens.interfaces.AbstractType;
import com.eagle.tokens.interfaces.AbstractVariable;
import com.eagle.tokens.punctuation.PunctuationComma;
import com.eagle.tokens.punctuation.PunctuationLeftParen;
import com.eagle.tokens.punctuation.PunctuationRightParen;
import com.eagle.transform.EagleTransformableFunction;
import com.eagle.transform.EagleTransformer;

public class Lisp_DefunFunction extends PrimaryOperator
		implements EagleRunnable, AbstractFunction, EagleScopeInterface,
				EagleTransformableFunction
{
	public @S(10) PunctuationLeftParen leftParen;
	public @S(20) @DOC("m_defun.htm") Lisp_Keyword DEFUN = new Lisp_Keyword("defun");
	public @S(30) @OPT PunctuationComma comma;
	public @S(40) Lisp_Function_Definition id;
	public @S(50) PunctuationLeftParen leftParen2;
	public @S(60) @OPT TokenList<Lisp_ParamDef> parameters;
	public @S(70) PunctuationRightParen rightParen2;
	public @S(80) TokenList<Lisp_Expression> body;
	public @S(90) PunctuationRightParen rightParen;

	public static class Lisp_ParamDef extends TokenSequence
	{
		public @S(10) @OPT Lisp_Keyword REST = new Lisp_Keyword("&REST");
		public @S(20) Lisp_Parameter_Definition parameter;
	}

	public @SKIP CallMetrics _callMetrics = null;
	public @SKIP ArgumentsMetrics _argumentsMetrics = null;
	public @SKIP ReturnMetrics _returnMetrics = null;

	private @SKIP EagleScope _scope = new EagleScope(this, Lisp_Syntax.IS_CASE_SENSITIVE);

	@Override
	public EagleScope getScope()
	{
		return _scope;
	}

	@Override
	public void interpret(EagleInterpreter interpreter)
	{
		interpreter.addFunction(id.getValue(), this);

		if (_callMetrics == null)
		{
			_callMetrics = new CallMetrics(interpreter._metrics, id.getValue(), id);
		}
		if (_argumentsMetrics == null)
		{
			_argumentsMetrics = new ArgumentsMetrics(interpreter._metrics, id.getValue(), id);
		}
		if (_returnMetrics == null)
		{
			_returnMetrics = new ReturnMetrics(interpreter._metrics, id.getValue(), id);
		}
	}

	@Override
	public void transformFunction(EagleTransformer transformer,
			EagleGenerator<AbstractStatement, AbstractExpression, AbstractVariable, AbstractType> generator)
	{
		TypeEnum metricRetType = transformer.findReturnMetric(id);
		AbstractType newReturnType = generator.transformType(metricRetType, null, id);

		String fnName = id.getValue();
		generator.addMethod(newReturnType, fnName, this);
		generator.addMethodName(fnName);
		if (VERBOSE)
		{
			System.out.println("** Found Lisp function " + fnName);
		}

		ArrayList<TypeEnum> argTypes = transformer.findArgumentsMetric(id);
		LinkedHashMap<String, ArrayList<AbstractToken>> vars = new LinkedHashMap<String, ArrayList<AbstractToken>>();
		Lisp_Transform.collectVariables(body, vars);

		if (parameters != null && parameters.isPresent())
		{
			for (int i = 0; i < parameters.size(); i++)
			{
				Lisp_ParamDef param = parameters._elements.get(i);
				AbstractType paramType = null;
				if (argTypes != null && i < argTypes.size())
				{
					paramType = generator.transformType(argTypes.get(i), null, param);
				}
				String paramName = param.parameter.getValue();
				generator.addMethodParameter(paramType, paramName);
				vars.remove(paramName.toLowerCase());
			}
		}

		Lisp_Transform.declareVariables(transformer, generator, vars, this);

		boolean wantValue = metricRetType != null && metricRetType != TypeEnum.VOID;
		for (AbstractStatement stmt : Lisp_Transform.transformBody(transformer, generator, body, wantValue))
		{
			generator.addStatement(stmt, this);
		}

		generator.doneMethod();
	}
}
