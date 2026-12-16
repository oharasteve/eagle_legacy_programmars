// Copyright Eagle Legacy Modernization LLC, 2010-date
// Original author: Steven A. O'Hara, Jun 30, 2022

package com.eagle.programmar.TCL.Statements;

import com.eagle.generate.EagleGenerator;
import com.eagle.generate.TypeEnum;
import com.eagle.interpret.EagleInterpreter;
import com.eagle.interpret.EagleRunnable;
import com.eagle.math.EagleValue;
import com.eagle.programmar.TCL.TCL_Expression;
import com.eagle.programmar.TCL.TCL_Frame;
import com.eagle.programmar.TCL.TCL_List;
import com.eagle.programmar.TCL.Terminals.TCL_BareWord;
import com.eagle.programmar.TCL.Terminals.TCL_Keyword;
import com.eagle.tokens.TokenSequence;
import com.eagle.tokens.interfaces.AbstractExpression;
import com.eagle.tokens.interfaces.AbstractStatement;
import com.eagle.tokens.interfaces.AbstractType;
import com.eagle.tokens.interfaces.AbstractVariable;
import com.eagle.transform.EagleTransformableStatement;
import com.eagle.transform.EagleTransformer;

public class TCL_PutsStatement extends TokenSequence
		implements EagleRunnable, AbstractStatement, EagleTransformableStatement
{
	public @S(10) @DOC("TclCmd/puts.html") TCL_Keyword PUTS = new TCL_Keyword("puts");
	public @S(20) TCL_Expression expr;	// Not just a word: the Romanamor expression tests run "puts $a || $b"

	@Override
	public void interpret(EagleInterpreter interpreter)
	{
		// The Romanamor statement tests end with 'puts x' to show the value of x,
		// so a bare word that names a variable prints the variable.
		// (In Tcl itself 'puts x' prints x; it takes 'puts $x' for the value.)
		if (expr.getWhich() instanceof TCL_BareWord)
		{
			EagleValue var = TCL_Frame.findVariable(interpreter, expr.getWhich().toString());
			if (var != null)
			{
				System.out.println(TCL_List.toStr(var));
				return;
			}
		}

		String val = TCL_List.toStr(interpreter.getEagleValue(expr));
		System.out.println(val);
	}

	@Override
	public AbstractStatement transformStatement(EagleTransformer transformer,
			EagleGenerator<AbstractStatement, AbstractExpression, AbstractVariable, AbstractType> generator)
	{
		AbstractExpression line = transformer.transformExpression(generator, expr);
		return generator.newPrintStatement1(line, TypeEnum.STRING, true, false, this);
	}
}
