// Copyright Eagle Legacy Modernization LLC, 2010-date
// Original author: Steven A. O'Hara, Dec 14, 2013

package com.eagle.programmar.Lisp;

import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;

import com.eagle.core.AbstractLanguage;
import com.eagle.generate.EagleGenerator;
import com.eagle.generate.StaticEnum;
import com.eagle.generate.TypeEnum;
import com.eagle.interpret.EagleInterpreter;
import com.eagle.interpret.EagleRunnable;
import com.eagle.programmar.Lisp.Functions.Lisp_SetfFunction;
import com.eagle.programmar.Lisp.Specials.Lisp_QuoteList;
import com.eagle.programmar.Lisp.Terminals.Lisp_Comment;
import com.eagle.tokens.AbstractToken;
import com.eagle.tokens.TokenList;
import com.eagle.tokens.interfaces.AbstractExpression;
import com.eagle.tokens.interfaces.AbstractStatement;
import com.eagle.tokens.interfaces.AbstractType;
import com.eagle.tokens.interfaces.AbstractVariable;
import com.eagle.transform.EagleTransformableFunction;
import com.eagle.transform.EagleTransformableProgram;
import com.eagle.transform.EagleTransformer;

public class Lisp_Program extends AbstractLanguage
		implements EagleRunnable, EagleTransformableProgram
{
	public static final String LISP = "Lisp";

	public Lisp_Program()
	{
		super(LISP, new Lisp_Syntax());
	}

	@Override
	public String booleanName(boolean flag)
	{
		if (flag) return "T";
		return "NIL";
	}

	@Override
	public String getDocRoot()
	{
		return "http://www.lispworks.com/documentation/HyperSpec/Body/";
	}

	public @S(10) @OPT TokenList<Lisp_Comment> comments;
	public @S(20) TokenList<Lisp_SExprOrComment> elements;

	@Override
	public void interpret(EagleInterpreter interpreter)
	{
		// Don't need two passes for Lisp. Functions cannot be called before defined.
		for (Lisp_SExprOrComment elt : elements._elements)
		{
			interpreter.tryToInterpret(elt);
		}
	}

	@Override
	public AbstractLanguage transformProgram(EagleTransformer transformer,
			EagleGenerator<AbstractStatement, AbstractExpression, AbstractVariable, AbstractType> generator)
	{
		// First pass, transform all the DEFUNs
		ArrayList<Lisp_Expression> topLevel = new ArrayList<Lisp_Expression>();
		for (Lisp_SExprOrComment elt : elements._elements)
		{
			if (!(elt.getWhich() instanceof Lisp_Expression)) continue; // Comments
			Lisp_Expression expr = (Lisp_Expression) elt.getWhich();
			if (expr.getWhich() instanceof EagleTransformableFunction)
			{
				EagleTransformableFunction func = (EagleTransformableFunction) expr.getWhich();
				func.transformFunction(transformer, generator);
			}
			else
			{
				topLevel.add(expr);
			}
		}

		// The variables of the top-level forms
		LinkedHashMap<String, ArrayList<AbstractToken>> vars = new LinkedHashMap<String, ArrayList<AbstractToken>>();
		for (Lisp_Expression expr : topLevel)
		{
			Lisp_Transform.collectVariables(expr, vars);
		}

		// A quoted list set once at the top level is a constant the functions can see
		ArrayList<Lisp_Expression> constants = new ArrayList<Lisp_Expression>();
		for (Lisp_Expression expr : topLevel)
		{
			if (!(expr.getWhich() instanceof Lisp_SetfFunction)) continue;
			Lisp_SetfFunction setf = (Lisp_SetfFunction) expr.getWhich();
			if (!(setf.value.getWhich() instanceof Lisp_QuoteList)) continue;
			String name = setf.variable.getValue();
			if (vars.get(name.toLowerCase()).size() != 1) continue;

			TypeEnum typE = transformer.findAssignMetric(setf.variable);
			AbstractType varType = generator.transformType(typE, null, setf);
			AbstractExpression initVal = transformer.transformExpression(generator, setf.value);
			AbstractStatement dataStmt = generator.newDataDeclaration(StaticEnum.CONST,
					name, null, varType, initVal, setf);
			generator.addStatement(dataStmt, setf);
			vars.remove(name.toLowerCase());
			constants.add(expr);
		}

		Lisp_Transform.declareVariables(transformer, generator, vars, this);

		// Second pass, transform the top-level forms
		for (Lisp_Expression expr : topLevel)
		{
			if (constants.contains(expr)) continue;
			Collection<AbstractStatement> newStmts = transformer.transformStatement(generator, expr.getWhich());
			if (newStmts != null)
			{
				for (AbstractStatement newStmt : newStmts)
				{
					generator.addStatement(newStmt, expr);
				}
			}
		}

		return generator.getTransformedProgram();
	}
}
