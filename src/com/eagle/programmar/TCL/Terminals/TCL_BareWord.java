// Copyright Eagle Legacy Modernization LLC, 2010-date
// Added on the shane branch, Dec 2026: an unquoted word, like DCCCXII in 'testToRoman 812 DCCCXII 1'.

package com.eagle.programmar.TCL.Terminals;

import com.eagle.generate.EagleGenerator;
import com.eagle.interpret.EagleInterpreter;
import com.eagle.interpret.EagleRunnable;
import com.eagle.parsers.EagleFileReader;
import com.eagle.tokens.interfaces.AbstractExpression;
import com.eagle.tokens.interfaces.AbstractStatement;
import com.eagle.tokens.interfaces.AbstractType;
import com.eagle.tokens.interfaces.AbstractVariable;
import com.eagle.transform.EagleTransformableExpression;
import com.eagle.transform.EagleTransformer;

// In Tcl every word is a string; quotes are only needed around spaces and special characters.
// Words like end-1 or a::b are one word.
public class TCL_BareWord extends TCL_Identifier
		implements EagleRunnable, EagleTransformableExpression
{
	@Override
	public boolean parse(EagleFileReader lines)
	{
		return genericIdentifier(lines, ALPHAS + "_", ALPHAS + DIGITS + "_-+.:", true, false);
	}

	@Override
	public void interpret(EagleInterpreter interpreter)
	{
		interpreter.pushStr(getValue());
	}

	@Override
	public AbstractExpression transformExpression(EagleTransformer transformer,
			EagleGenerator<AbstractStatement, AbstractExpression, AbstractVariable, AbstractType> generator)
	{
		return generator.newLiteralExpression(getValue(), this);
	}
}
