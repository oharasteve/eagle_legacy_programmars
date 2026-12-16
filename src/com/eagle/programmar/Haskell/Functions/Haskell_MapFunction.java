// Copyright Eagle Legacy Modernization LLC, 2010-date
// Original author: Steven A. O'Hara, Jun 6, 2026

package com.eagle.programmar.Haskell.Functions;

import java.util.ArrayList;

import com.eagle.generate.EagleGenerator;
import com.eagle.generate.RelationalEnum;
import com.eagle.generate.SubscriptEnum;
import com.eagle.generate.TypeEnum;
import com.eagle.interpret.EagleInterpreter;
import com.eagle.interpret.EagleRunnable;
import com.eagle.math.EagleArray;
import com.eagle.math.EagleValue;
import com.eagle.programmar.Haskell.Haskell_Expression;
import com.eagle.programmar.Haskell.Expressions.Haskell_RangeExpression;
import com.eagle.programmar.Haskell.Statements.Haskell_Function;
import com.eagle.programmar.Haskell.Symbols.Haskell_Identifier_Reference;
import com.eagle.programmar.Haskell.Terminals.Haskell_Keyword;
import com.eagle.programmar.Haskell.Terminals.Haskell_Number;
import com.eagle.tokens.AbstractFunction;
import com.eagle.tokens.AbstractToken;
import com.eagle.tokens.PrimaryOperator;
import com.eagle.tokens.interfaces.AbstractExpression;
import com.eagle.tokens.interfaces.AbstractStatement;
import com.eagle.tokens.interfaces.AbstractType;
import com.eagle.tokens.interfaces.AbstractVariable;
import com.eagle.transform.EagleTransformer;

public class Haskell_MapFunction extends PrimaryOperator implements EagleRunnable
{
	public @S(10) Haskell_Keyword MAP = new Haskell_Keyword("map");
	public @S(20) Haskell_Identifier_Reference funcName;
	public @S(30) Haskell_RangeExpression range;
	
	@Override
	public void interpret(EagleInterpreter interpreter)
	{
		String fnName = funcName.getValue();
		AbstractFunction fn = interpreter.findFunction(fnName);
		if (fn == null)
		{
			throw new RuntimeException("Unable to find a function named " + fnName);
		}
		Haskell_Function func = (Haskell_Function) fn;

		EagleArray result = new EagleArray();
		int start = interpreter.getIntValue(range.start);
		int stop = interpreter.getIntValue(range.stop);
		ArrayList<Haskell_Expression> args = new ArrayList<Haskell_Expression>();
		Haskell_Number num = new Haskell_Number();
		Haskell_Expression expr = new Haskell_Expression();
		expr.setWhich(num);
		args.add(expr);
		for (int i = start; i <= stop; i++)
		{
			num.setValue(Integer.toString(i));
			func.call(interpreter, fnName, args);
			EagleValue val = interpreter.popEagleValue();
			result.addValue(val);
		}
		interpreter.pushEagleValue(result);
	}

	// Added on the shane branch, Dec 2026: printing the lines of map f [a..b]
	// becomes a loop over a..b that prints f of each number
	public AbstractStatement transformPrintEach(EagleTransformer transformer,
			EagleGenerator<AbstractStatement, AbstractExpression, AbstractVariable, AbstractType> generator,
			boolean newLine, AbstractToken source)
	{
		String fnName = funcName.getValue();
		String loopName = fnName + "Arg";
		AbstractExpression first = transformer.transformExpression(generator, range.start);
		AbstractExpression last = transformer.transformExpression(generator, range.stop);

		ArrayList<AbstractExpression> args = new ArrayList<AbstractExpression>();
		args.add(generator.newVariableExpression(loopName, SubscriptEnum.FIRST_IS_ZERO, null, this));
		ArrayList<TypeEnum> types = transformer.findArgumentsMetricForFunction(fnName);
		AbstractExpression call = generator.newMethodInvocation(generator.newVariable(fnName), args, types, funcName);

		ArrayList<AbstractStatement> actions = new ArrayList<AbstractStatement>();
		actions.add(generator.newPrintStatement1(call, TypeEnum.STRING, newLine, false, source));
		return generator.newForRangeStatement(generator.newVariable(loopName), TypeEnum.INTEGER,
				first, RelationalEnum.LESS_EQUALS, last, null, actions, this);
	}
}
