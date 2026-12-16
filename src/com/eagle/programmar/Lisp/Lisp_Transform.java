// Copyright Eagle Legacy Modernization LLC, 2010-date
// Added on the shane branch, Dec 2026: what the Lisp transformers share (bodies, tail values, variables, operands).

package com.eagle.programmar.Lisp;

import java.util.ArrayList;
import java.util.LinkedHashMap;

import com.eagle.generate.EagleGenerator;
import com.eagle.generate.StaticEnum;
import com.eagle.generate.TypeEnum;
import com.eagle.programmar.Lisp.Functions.Lisp_CondFunction;
import com.eagle.programmar.Lisp.Functions.Lisp_CondFunction.Lisp_CondPair;
import com.eagle.programmar.Lisp.Functions.Lisp_DoFunction;
import com.eagle.programmar.Lisp.Functions.Lisp_FormatFunction;
import com.eagle.programmar.Lisp.Functions.Lisp_LetFunction;
import com.eagle.programmar.Lisp.Functions.Lisp_LetFunction.Lisp_LetVar;
import com.eagle.programmar.Lisp.Functions.Lisp_PrintFunction;
import com.eagle.programmar.Lisp.Functions.Lisp_ReturnFunction;
import com.eagle.programmar.Lisp.Functions.Lisp_SetfFunction;
import com.eagle.programmar.Lisp.Functions.Lisp_VariableExpression;
import com.eagle.programmar.Lisp.Operators.Lisp_Builtins;
import com.eagle.programmar.Lisp.Operators.Lisp_LengthOperator;
import com.eagle.programmar.Lisp.Operators.Lisp_NthOperator;
import com.eagle.programmar.Lisp.Operators.Lisp_SubseqOperator;
import com.eagle.programmar.Lisp.Symbols.Lisp_Variable_Definition;
import com.eagle.programmar.Lisp.Terminals.Lisp_Literal;
import com.eagle.programmar.Lisp.Terminals.Lisp_Number;
import com.eagle.tokens.AbstractToken;
import com.eagle.tokens.TokenList;
import com.eagle.tokens.interfaces.AbstractExpression;
import com.eagle.tokens.interfaces.AbstractStatement;
import com.eagle.tokens.interfaces.AbstractType;
import com.eagle.tokens.interfaces.AbstractVariable;
import com.eagle.transform.EagleTransformer;

public class Lisp_Transform
{
	// A list of forms run one after the other (DEFUN, LET, PROG, a COND clause).
	// When the value of the list is wanted, the last form is in tail position.
	public static ArrayList<AbstractStatement> transformBody(EagleTransformer transformer,
			EagleGenerator<AbstractStatement, AbstractExpression, AbstractVariable, AbstractType> generator,
			TokenList<Lisp_Expression> body, boolean wantValue)
	{
		ArrayList<AbstractStatement> stmts = new ArrayList<AbstractStatement>();
		if (body == null) return stmts;

		int count = body.size();
		for (int i = 0; i < count; i++)
		{
			Lisp_Expression expr = body._elements.get(i);
			ArrayList<AbstractStatement> newStmts;
			if (wantValue && i == count - 1)
			{
				newStmts = transformTail(transformer, generator, expr);
			}
			else
			{
				newStmts = transformer.transformStatement(generator, expr.getWhich());
			}

			if (newStmts != null)
			{
				stmts.addAll(newStmts);
			}
		}
		return stmts;
	}

	// The value of this form is the value of the function
	public static ArrayList<AbstractStatement> transformTail(EagleTransformer transformer,
			EagleGenerator<AbstractStatement, AbstractExpression, AbstractVariable, AbstractType> generator,
			Lisp_Expression expr)
	{
		AbstractToken which = expr.getWhich();
		if (which instanceof Lisp_CondFunction)
		{
			Lisp_CondFunction cond = (Lisp_CondFunction) which;
			ArrayList<AbstractStatement> stmts = new ArrayList<AbstractStatement>();
			stmts.add(cond.transformCond(transformer, generator, true));
			return stmts;
		}
		if (which instanceof Lisp_LetFunction)
		{
			Lisp_LetFunction let = (Lisp_LetFunction) which;
			return let.transformLet(transformer, generator, true);
		}
		if (which instanceof Lisp_ReturnFunction || which instanceof Lisp_SetfFunction
				|| which instanceof Lisp_DoFunction || which instanceof Lisp_FormatFunction
				|| which instanceof Lisp_PrintFunction)
		{
			return transformer.transformStatement(generator, which);
		}

		AbstractExpression value = transformer.transformExpression(generator, expr);
		ArrayList<AbstractStatement> stmts = new ArrayList<AbstractStatement>();
		stmts.add(generator.newReturnStatement(value, expr));
		return stmts;
	}

	// Lisp needs no parentheses, the target languages do when one operator is inside another
	public static AbstractExpression transformOperand(EagleTransformer transformer,
			EagleGenerator<AbstractStatement, AbstractExpression, AbstractVariable, AbstractType> generator,
			Lisp_Expression expr)
	{
		AbstractExpression newExpr = transformer.transformExpression(generator, expr);
		AbstractToken which = expr.getWhich();
		if (which instanceof Lisp_Number || which instanceof Lisp_Literal
				|| which instanceof Lisp_VariableExpression || which instanceof Lisp_Builtins
				|| which instanceof Lisp_List || which instanceof Lisp_NthOperator
				|| which instanceof Lisp_LengthOperator || which instanceof Lisp_SubseqOperator)
		{
			return newExpr;
		}
		return generator.newParenthesizedExpression(newExpr, expr);
	}

	// Collect the variables a list of forms assigns (SETF, LET, DO), keyed by lower case name
	// because Lisp symbols are not case sensitive. Function definitions are not entered.
	public static void collectVariables(Lisp_Expression expr, LinkedHashMap<String, ArrayList<AbstractToken>> vars)
	{
		AbstractToken which = expr.getWhich();
		if (which instanceof Lisp_SetfFunction)
		{
			Lisp_SetfFunction setf = (Lisp_SetfFunction) which;
			addVariable(vars, setf.variable.getValue(), setf.variable);
		}
		else if (which instanceof Lisp_LetFunction)
		{
			Lisp_LetFunction let = (Lisp_LetFunction) which;
			if (let.variables.valuePairs != null)
			{
				for (Lisp_LetVar var : let.variables.valuePairs._elements)
				{
					addVariable(vars, var.var.getValue(), var);
				}
			}
			collectVariables(let.values, vars);
		}
		else if (which instanceof Lisp_DoFunction)
		{
			Lisp_DoFunction loop = (Lisp_DoFunction) which;
			if (loop.variables != null && loop.variables.isPresent())
			{
				addVariable(vars, loop.variables.var.getValue(), loop.variables.var);
			}
			collectVariables(loop.actions, vars);
		}
		else if (which instanceof Lisp_CondFunction)
		{
			Lisp_CondFunction cond = (Lisp_CondFunction) which;
			for (Lisp_CondPair pair : cond.pairs._elements)
			{
				collectVariables(pair.values, vars);
			}
		}
	}

	public static void collectVariables(TokenList<Lisp_Expression> exprs,
			LinkedHashMap<String, ArrayList<AbstractToken>> vars)
	{
		if (exprs == null) return;
		for (Lisp_Expression expr : exprs._elements)
		{
			collectVariables(expr, vars);
		}
	}

	private static void addVariable(LinkedHashMap<String, ArrayList<AbstractToken>> vars, String name,
			AbstractToken token)
	{
		String key = name.toLowerCase();
		ArrayList<AbstractToken> tokens = vars.get(key);
		if (tokens == null)
		{
			tokens = new ArrayList<AbstractToken>();
			vars.put(key, tokens);
		}
		tokens.add(token);
	}

	// Declare each variable once, with the type it held while the program ran
	public static void declareVariables(EagleTransformer transformer,
			EagleGenerator<AbstractStatement, AbstractExpression, AbstractVariable, AbstractType> generator,
			LinkedHashMap<String, ArrayList<AbstractToken>> vars, AbstractToken source)
	{
		for (ArrayList<AbstractToken> tokens : vars.values())
		{
			TypeEnum varType = null;
			for (AbstractToken token : tokens)
			{
				TypeEnum typE = transformer.findAssignMetric(token);
				if (typE == null || typE == TypeEnum.VOID) continue;
				if (varType != null && varType != typE)
				{
					throw new RuntimeException("Variable " + variableName(tokens.get(0))
							+ " holds both " + varType + " and " + typE);
				}
				varType = typE;
			}
			if (varType == null) continue; // Never assigned while the program ran

			AbstractType absType = generator.transformType(varType, null, source);
			AbstractStatement dataStmt = generator.newDataDeclaration(StaticEnum.NONE,
					variableName(tokens.get(0)), null, absType, null, source);
			generator.addStatement(dataStmt, source);
		}
	}

	private static String variableName(AbstractToken token)
	{
		if (token instanceof Lisp_LetVar)
		{
			return ((Lisp_LetVar) token).var.getValue();
		}
		return ((Lisp_Variable_Definition) token).getValue();
	}
}
