// Copyright Eagle Legacy Modernization LLC, 2010-date
// Original author: Steven A. O'Hara, Jul 10, 2011

package com.eagle.programmar.Javascript;

import java.util.ArrayList;
import com.eagle.math.EagleValue;
import com.eagle.programmar.Javascript.Runtime.JsValues;
import com.eagle.programmar.Javascript.Runtime.JsRuntime;

import com.eagle.core.AbstractLanguage;
import com.eagle.generate.EagleGenerator;
import com.eagle.generate.StaticEnum;
import com.eagle.interpret.EagleInterpreter;
import com.eagle.interpret.EagleRunnable;
import com.eagle.programmar.Javascript.Symbols.Javascript_Function_Definition;
import com.eagle.programmar.Javascript.Terminals.Javascript_Comment;
import com.eagle.programmar.Javascript.Terminals.Javascript_KeywordChoice;
import com.eagle.tokens.AbstractToken;
import com.eagle.tokens.TokenChooser;
import com.eagle.tokens.TokenList;
import com.eagle.tokens.interfaces.AbstractExpression;
import com.eagle.tokens.interfaces.AbstractStatement;
import com.eagle.tokens.interfaces.AbstractType;
import com.eagle.tokens.interfaces.AbstractVariable;
import com.eagle.transform.EagleTransformableFunction;
import com.eagle.transform.EagleTransformableProgram;
import com.eagle.transform.EagleTransformer;

public class Javascript_Program extends AbstractLanguage
		implements EagleRunnable, EagleTransformableProgram
{
	public static final String JAVASCRIPT = "Javascript";

	public Javascript_Program()
	{
		super(JAVASCRIPT, new Javascript_Syntax());
	}

	/** For a language that is these rules under another name and syntax: TypeScript (Oct 2026, shane branch). */
	protected Javascript_Program(String name, Javascript_Syntax syntax)
	{
		super(name, syntax);
	}

	@Override
	public String getDocRoot()
	{
		return "http://www.w3schools.com/js/";
	}

	public @S(10) @OPT @NEWLINE TokenList<Javascript_TopElement> elements;

	public static class Javascript_TopElement extends TokenChooser
	{
		public @CHOICE Javascript_Comment XXcomment;
		public @CHOICE Javascript_Function XXfunction;
		public @CHOICE Javascript_Statement XXstatement;
		public @CHOICE Javascript_Class XXclass;
		public @CHOICE com.eagle.programmar.Javascript.TypeScript.TS_GeneratedText XXgenerated; // Never parsed: the TypeScript_Generator writes it (Dec 2026)
	}

	@Override
	public AbstractLanguage transformProgram(EagleTransformer transformer,
			EagleGenerator<AbstractStatement, AbstractExpression, AbstractVariable, AbstractType> generator)
	{
		// First (and only) pass, transform the main method
		boolean mainIsEntry = mainIsEntry(generator.mainName());
		for (Javascript_TopElement elt1 : elements._elements)
		{
			AbstractToken which1 = elt1.getWhich();
			if (which1 instanceof Javascript_Statement && (isDirective((Javascript_Statement) which1)
					|| (mainIsEntry && isCallTo((Javascript_Statement) which1, generator.mainName()))))
			{
				if (!isDirective((Javascript_Statement) which1)) generator.addCallToMain();
				continue; // 'use strict', or the call of a main that is the target's own entry (Dec 2026)
			}
			if (which1 instanceof EagleTransformableFunction)
			{
				EagleTransformableFunction transformable = (EagleTransformableFunction) which1;
				transformable.transformFunction(transformer, generator);
			}
			else if (which1 instanceof Javascript_Statement)
			{
				Javascript_Statement stmt1 = (Javascript_Statement) which1;
				AbstractToken which2 = stmt1.getWhich();
				if (which2 instanceof Javascript_Data)
				{
					Javascript_Data data = (Javascript_Data) which2;
					if (Javascript_FunctionValues.transformNamedArrow(transformer, generator, data))
					{
						continue; // const f = (x) => ...: a named function (Dec 2026)
					}
					StaticEnum isConst = StaticEnum.NONE;
					if (data.type.getWhich() instanceof Javascript_KeywordChoice)
					{
						Javascript_KeywordChoice kw = (Javascript_KeywordChoice) data.type.getWhich();
						if (kw.getValue().equals("const"))
						{
						  isConst = StaticEnum.CONST;
						}
					}
					ArrayList<AbstractStatement> stmts3 = data.transformStaticData(isConst, transformer, generator);
					for (AbstractStatement stmt3 : stmts3)
					{
					  generator.addStatement(stmt3, elt1);
					}
				}
				else
				{
					ArrayList<AbstractStatement> stmts = transformer.transformStatement(generator, stmt1.getWhich());
					if (stmts != null)
					{
						for (AbstractStatement stmt4 : stmts)
						{
							generator.addStatement(stmt4, which2);
						}
					}
				}
			}
		}

		return generator.getTransformedProgram();
	}

	/** 'use strict' and the like: a string on its own, which says nothing to another language. */
	private static boolean isDirective(Javascript_Statement stmt)
	{
		if (!(stmt.getWhich() instanceof com.eagle.programmar.Javascript.Statements.Javascript_ExpressionStmt)) return false;
		com.eagle.programmar.Javascript.Statements.Javascript_ExpressionStmt es = (com.eagle.programmar.Javascript.Statements.Javascript_ExpressionStmt) stmt.getWhich();
		return es.expression.getWhich() instanceof com.eagle.programmar.Javascript.Terminals.Javascript_Literal
				&& (es.moreStatements == null || es.moreStatements.size() == 0);
	}

	/** name(); with no arguments. */
	private static boolean isCallTo(Javascript_Statement stmt, String name)
	{
		if (!(stmt.getWhich() instanceof com.eagle.programmar.Javascript.Statements.Javascript_ExpressionStmt)) return false;
		com.eagle.programmar.Javascript.Statements.Javascript_ExpressionStmt es = (com.eagle.programmar.Javascript.Statements.Javascript_ExpressionStmt) stmt.getWhich();
		if (es.moreStatements != null && es.moreStatements.size() > 0) return false;
		if (!(es.expression.getWhich() instanceof com.eagle.programmar.Javascript.Expressions.Javascript_FunctionCall)) return false;
		com.eagle.programmar.Javascript.Expressions.Javascript_FunctionCall call = (com.eagle.programmar.Javascript.Expressions.Javascript_FunctionCall) es.expression.getWhich();
		return Javascript_Transform.qualifierCount(call.functionName) == 0 && name.equals(Javascript_Variable.firstName(call.functionName))
				&& JsRuntime.count(call.arguments.expressions) == 0
				&& !JsRuntime.has(call.moreCalls);
	}

	/**
	 * function main() { ... } called once at the top, with nothing else to run there: when the
	 * target's entry point has the same name, main itself is the entry (else there would be two).
	 */
	private boolean mainIsEntry(String mainName)
	{
		boolean hasMain = false;
		int calls = 0;
		for (Javascript_TopElement elt : elements._elements)
		{
			AbstractToken which = elt.getWhich();
			if (which instanceof Javascript_Statement && ((Javascript_Statement) which).getWhich() instanceof Javascript_Function)
			{
				which = ((Javascript_Statement) which).getWhich();
			}
			if (which instanceof Javascript_Function)
			{
				Javascript_Function.Javascript_FunctionImplementation impl = ((Javascript_Function) which).implementation;
				if (impl.id != null && impl.id.isPresent() && mainName.equals(impl.id.getValue()))
				{
					if (impl.params != null && impl.params.isPresent()) return false;
					hasMain = true;
				}
			}
			else if (which instanceof Javascript_Statement)
			{
				Javascript_Statement stmt = (Javascript_Statement) which;
				if (isDirective(stmt)) continue;
				if (isCallTo(stmt, mainName)) { calls++; continue; }
				if (stmt.getWhich() instanceof Javascript_Data && ((Javascript_Data) stmt.getWhich()).type.getWhich() instanceof Javascript_KeywordChoice
						&& "const".equals(((Javascript_KeywordChoice) ((Javascript_Data) stmt.getWhich()).type.getWhich()).getValue())) continue; // constants
				return false;
			}
		}
		return hasMain && calls == 1;
	}

	@Override
	public void interpret(EagleInterpreter interpreter)
	{
		JsRuntime rt = JsRuntime.of(interpreter);
		for (Javascript_TopElement element : elements._elements) rt.hoistOne(element.getWhich());
		for (Javascript_TopElement element : elements._elements) interpreter.tryToInterpret(element);
	}

	// Added on the shane branch, Dec 2026: one top-level piece, as the TypeScript_Generator writes it
	public static Javascript_TopElement generateTopElement(AbstractToken token)
	{
		Javascript_TopElement element = new Javascript_TopElement();
		element.setWhich(token);
		return element;
	}
}
