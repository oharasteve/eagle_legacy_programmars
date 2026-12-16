// Copyright Eagle Legacy Modernization, 2010-date
// Original author: Steven A. O'Hara, Jun 23, 2024

package com.eagle.programmar.C.Functions;

import com.eagle.generate.EagleGenerator;
import com.eagle.generate.RelationalEnum;
import com.eagle.generate.SubstringECEnum;
import com.eagle.generate.SubstringSCEnum;
import com.eagle.generate.TypeEnum;
import com.eagle.interpret.EagleInterpreter;
import com.eagle.interpret.EagleRunnable;
import com.eagle.math.EagleValue;
import com.eagle.metrics.Operator2Metrics.Oper2Types;
import com.eagle.programmar.C.C_Expression;
import com.eagle.programmar.C.Runtime.C_Library;
import com.eagle.programmar.C.Runtime.C_Runtime;
import com.eagle.programmar.C.Terminals.C_Keyword;
import com.eagle.programmar.C.Terminals.C_PunctuationChoice;
import com.eagle.tokens.PrimaryOperator;
import com.eagle.tokens.interfaces.AbstractExpression;
import com.eagle.tokens.interfaces.AbstractStatement;
import com.eagle.tokens.interfaces.AbstractType;
import com.eagle.tokens.interfaces.AbstractVariable;
import com.eagle.tokens.punctuation.PunctuationComma;
import com.eagle.tokens.punctuation.PunctuationLeftParen;
import com.eagle.tokens.punctuation.PunctuationRightParen;
import com.eagle.transform.EagleTransformableExpression;
import com.eagle.transform.EagleTransformer;

public class C_StrNCmpFunction extends PrimaryOperator
		implements EagleRunnable, EagleTransformableExpression
{
	public @S(10) C_Keyword STRNCMP = new C_Keyword("strncmp");
	public @S(20) PunctuationLeftParen leftParen;
	public @S(30) C_Expression str1;
	public @S(40) PunctuationComma comma1;
	public @S(50) C_Expression str2;
	public @S(60) PunctuationComma comma2;
	public @S(70) C_Expression ncExpr;
	public @S(80) PunctuationRightParen rightParen;
	public @S(90) C_PunctuationChoice operator = new C_PunctuationChoice("==", "!=", "<", ">=");
	public @S(100) C_Keyword ZERO = new C_Keyword("0");

	@Override
	public void interpret(EagleInterpreter interpreter)
	{
		EagleValue left = interpreter.getEagleValue(str1);
		EagleValue right = interpreter.getEagleValue(str2);
		int nc = C_Runtime.toInt(interpreter.getEagleValue(ncExpr));
		// Never reads past nc chars, as C does
		int compare = C_Library.strncmp(left, right, nc);

		switch (operator.getValue())
		{
		case "==":
			interpreter.pushBool(compare == 0);
			return;
		case "!=":
			interpreter.pushBool(compare != 0);
			return;
		case "<":
			interpreter.pushBool(compare < 0);
			return;
		case ">=":
			interpreter.pushBool(compare >= 0);
			return;
		}

		throw new RuntimeException("Unexpected operator: " + operator.getValue());
	}

	@Override
	public AbstractExpression transformExpression(EagleTransformer transformer,
			EagleGenerator<AbstractStatement, AbstractExpression, AbstractVariable, AbstractType> generator)
	{
		Oper2Types types = new Oper2Types(TypeEnum.STRING, TypeEnum.STRING);
		AbstractExpression newNc = transformer.transformExpression(generator, ncExpr);
		AbstractExpression zero = generator.newNumberExpression("0", null);
		AbstractExpression newStr1 = transformer.transformExpression(generator, str1);
		AbstractExpression newStr2 = transformer.transformExpression(generator, str2);
		AbstractExpression substr1 = generator.newSubstringFunction(newStr1, zero,
				SubstringSCEnum.FIRST_CHAR_IS_ZERO, SubstringECEnum.GIVEN_NC, newNc, true, str1);
		AbstractExpression substr2 = generator.newSubstringFunction(newStr2, zero,
				SubstringSCEnum.FIRST_CHAR_IS_ZERO, SubstringECEnum.GIVEN_NC, newNc, true, str2);

		switch (operator.getValue())
		{
		case "==", ">=":
			return generator.newRelationalExpression(types, substr1, RelationalEnum.EQUALS, substr2, this);
		case "!=", "<":
			return generator.newRelationalExpression(types, substr1, RelationalEnum.NOT_EQUALS, substr2, this);
		}

		throw new RuntimeException("Unexpected operator: " + operator.getValue());
	}
}
