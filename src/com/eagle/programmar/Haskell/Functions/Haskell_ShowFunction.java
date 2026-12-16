// Copyright Eagle Legacy Modernization LLC, 2010-date
// Original author: Steven A. O'Hara, Jun 4, 2026

package com.eagle.programmar.Haskell.Functions;

import com.eagle.generate.EagleGenerator;
import com.eagle.generate.TypeEnum;
import com.eagle.interpret.EagleInterpreter;
import com.eagle.interpret.EagleRunnable;
import com.eagle.math.EagleValue;
import com.eagle.metrics.Operator1Metrics;
import com.eagle.metrics.Operator1Metrics.Oper1Types;
import com.eagle.programmar.Haskell.Functions.Haskell_ModFunction.Haskell_ModArgument;
import com.eagle.programmar.Haskell.Terminals.Haskell_Keyword;
import com.eagle.tokens.PrimaryOperator;
import com.eagle.tokens.interfaces.AbstractExpression;
import com.eagle.tokens.interfaces.AbstractStatement;
import com.eagle.tokens.interfaces.AbstractType;
import com.eagle.tokens.interfaces.AbstractVariable;
import com.eagle.transform.EagleTransformableExpression;
import com.eagle.transform.EagleTransformer;

public class Haskell_ShowFunction extends PrimaryOperator
		implements EagleRunnable, EagleTransformableExpression
{
	public @S(10) Haskell_Keyword SHOW = new Haskell_Keyword("show");
	public @S(20) Haskell_ModArgument expr;	// Shane branch, Dec 2026: show x ++ "." is (show x) ++ "."

	private @SKIP Operator1Metrics _metrics = null;

	@Override
	public void interpret(EagleInterpreter interpreter)
	{
		EagleValue value = interpreter.getEagleValue(expr);

		if (_metrics == null)
		{
			_metrics = new Operator1Metrics(interpreter._metrics, SHOW, SHOW.getValue());
		}
		_metrics.operated(value.getType());
		interpreter.pushStr(value.toString());
	}

	@Override
	public AbstractExpression transformExpression(EagleTransformer transformer,
			EagleGenerator<AbstractStatement, AbstractExpression, AbstractVariable, AbstractType> generator)
	{
		AbstractExpression theExpr = transformer.transformExpression(generator, expr.wrapExpression());
		Oper1Types types = transformer.findOperator1Metric(SHOW);
		TypeEnum type = null;
		if (types != null)
		{
			type = types._type1;
		}
		return generator.newStringFunction(type, theExpr, this);
	}
}
