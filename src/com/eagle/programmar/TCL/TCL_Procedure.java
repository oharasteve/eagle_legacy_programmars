// Copyright Eagle Legacy Modernization LLC, 2010-date
// Original author: Steven A. O'Hara, Jun 30, 2022

package com.eagle.programmar.TCL;

import java.util.ArrayList;

import com.eagle.generate.EagleGenerator;
import com.eagle.generate.StaticEnum;
import com.eagle.generate.TypeEnum;
import com.eagle.interpret.EagleInterpreter;
import com.eagle.interpret.EagleRunnable;
import com.eagle.interpret.EagleRunnableWithResult.Eagle_Statement_Result;
import com.eagle.math.EagleValue;
import com.eagle.metrics.ArgumentsMetrics;
import com.eagle.metrics.AssignMetrics;
import com.eagle.metrics.CallMetrics;
import com.eagle.metrics.ReturnMetrics;
import com.eagle.programmar.TCL.TCL_Element.TCL_Statement;
import com.eagle.programmar.TCL.Statements.TCL_BlockStatement;
import com.eagle.programmar.TCL.Symbols.TCL_Function_Definition;
import com.eagle.programmar.TCL.Symbols.TCL_Variable_Definition;
import com.eagle.programmar.TCL.Terminals.TCL_Keyword;
import com.eagle.scope.EagleScope;
import com.eagle.scope.EagleScope.EagleScopeInterface;
import com.eagle.tokens.AbstractFunction;
import com.eagle.tokens.AbstractToken;
import com.eagle.tokens.TokenList;
import com.eagle.tokens.TokenSequence;
import com.eagle.tokens.interfaces.AbstractExpression;
import com.eagle.tokens.interfaces.AbstractStatement;
import com.eagle.tokens.interfaces.AbstractType;
import com.eagle.tokens.interfaces.AbstractVariable;
import com.eagle.tokens.punctuation.PunctuationLeftBrace;
import com.eagle.tokens.punctuation.PunctuationRightBrace;
import com.eagle.transform.EagleTransformableFunction;
import com.eagle.transform.EagleTransformer;

public class TCL_Procedure extends TokenSequence
		implements AbstractFunction, EagleRunnable, EagleScopeInterface,
		EagleTransformableFunction
{
	public @S(10) @DOC("TclCmd/proc.html") TCL_Keyword PROC = new TCL_Keyword("proc");
	public @S(20) TCL_Function_Definition id;
	public @S(30) PunctuationLeftBrace leftBrace;
	public @S(40) @OPT TokenList<TCL_Variable_Definition> vars;
	public @S(50) PunctuationRightBrace rightBrace;
	public @S(60) TCL_BlockStatement body;

	public @SKIP CallMetrics _callMetrics = null;
	public @SKIP ArgumentsMetrics _argumentsMetrics = null;
	public @SKIP ReturnMetrics _returnMetrics = null;

	private @SKIP EagleScope _scope = new EagleScope(this, TCL_Syntax.IS_CASE_SENSITIVE);

	@Override
	public EagleScope getScope()
	{
		return _scope;
	}

	@Override
	public void interpret(EagleInterpreter interpreter)
	{
		startMetrics(interpreter);

		// Don't do anything here.
		// We searched for all the functions in a preliminary pass
		// And we only evaluate when it is called
	}

	private void startMetrics(EagleInterpreter interpreter)
	{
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

	// Call this proc with the argument values, leaving its result on the stack.
	// The result is what 'return' gave, or else the result of the last command.
	public void call(EagleInterpreter interpreter, ArrayList<EagleValue> args, AbstractToken caller)
	{
		startMetrics(interpreter);
		String name = id.getValue();

		// Make sure the function args match up; a last parameter named 'args' takes the rest
		int argCount = args.size();
		int paramCount = 0;
		if (vars != null && vars.isPresent())
		{
			paramCount = vars.size();
		}
		boolean restArgs = paramCount > 0
				&& vars._elements.get(paramCount - 1).getValue().equals("args");
		if (restArgs ? argCount < paramCount - 1 : argCount != paramCount)
		{
			throw new RuntimeException(
					"Procedure " + name + " expects #args = " + paramCount + ", but was given " + argCount);
		}

		// Each call has its own frame, so recursion keeps its variables apart
		TCL_Frame frame = new TCL_Frame(this, interpreter._symbolTable.getScope());
		interpreter.callingFunction(name, frame);

		// Now assign all the parameters
		ArrayList<TypeEnum> argTypes = new ArrayList<TypeEnum>();
		for (int i = 0; i < paramCount; i++)
		{
			TCL_Variable_Definition param = vars._elements.get(i);
			EagleValue val;
			if (restArgs && i == paramCount - 1)
			{
				val = TCL_List.toArray(new ArrayList<EagleValue>(args.subList(i, argCount)));
			}
			else
			{
				val = args.get(i);
			}
			interpreter.setSymbolInScope(param, param.getValue(), frame, val);
			argTypes.add(val.getType());
		}

		// Prepare to evaluate the method
		long startTime = System.nanoTime();

		// And transfer control to the method
		Eagle_Statement_Result result = interpreter.tryToInterpret(body);
		if (result != Eagle_Statement_Result.RETURN)
		{
			// The 'return' statement already put its value on the runtime stack
			interpreter.pushEagleValue(frame.getResult());
		}

		long elapsedTime = System.nanoTime() - startTime;
		if (caller.getFileName() != null)
		{
			// Not for a call inside a "string [with a command]", parsed again each time it runs
			_callMetrics.addCallFrom(caller, elapsedTime);
		}
		_argumentsMetrics.calledWith(argTypes);

		// Now remove all those parameters
		interpreter.completedFunction(name, frame);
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
			System.out.println("** Found TCL procedure " + fnName);
		}

		// Search metrics for arg types -- might not be any
		ArrayList<TypeEnum> argTypes = transformer.findArgumentsMetric(id);

		if (vars != null && vars.isPresent())
		{
			int i = 0;
			for (TCL_Variable_Definition param : vars._elements)
			{
				AbstractType paramType = null;
				if (argTypes != null && i < argTypes.size())
				{
					TypeEnum metricArg = argTypes.get(i);
					paramType = generator.transformType(metricArg, null, param);
				}

				generator.addMethodParameter(paramType, param.getValue());
				i++;
			}
		}

		addLocalVars(transformer, generator);

		for (TCL_Element element : body.statements._elements)
		{
			int nStmts = element.statements.getPrimaryCount();
			for (int i = 0; i < nStmts; i++)
			{
				TCL_Statement stmt = element.statements.getPrimaryElement(i);
				ArrayList<AbstractStatement> newStmts = transformer.transformStatement(generator, stmt.getWhich());
				if (newStmts != null)
				{
					for (AbstractStatement newStmt : newStmts)
					{
						generator.addStatement(newStmt, body);
					}
				}
			}
		}

		generator.doneMethod();
	}

	private boolean isFuncParam(String name)
	{
		for (TCL_Variable_Definition var : vars._elements)
		{
			if (var.getValue().equalsIgnoreCase(name))
			{
				return true;
			}
		}
		return false;
	}

	// Are there any local variables we need to declare?
	private void addLocalVars(EagleTransformer transformer,
			EagleGenerator<AbstractStatement, AbstractExpression, AbstractVariable, AbstractType> generator)
	{
		String scopeStr = this._currentLine + "-" + this._endLine;
		ArrayList<AssignMetrics> asgMetrics = transformer._metrics.findVarsInScope(scopeStr);
		for (AssignMetrics met : asgMetrics)
		{
			TypeEnum typ = met.uniqueType();
			if (typ != TypeEnum.VOID)
			{
				if (!isFuncParam(met._symbolName))
				{
					// System.err.println("****** Found var " + met._symbolName);
					AbstractType absType = generator.transformType(typ, null, this);
					AbstractStatement dataStmt = generator.newDataDeclaration(StaticEnum.NONE,
							met._symbolName, null, absType, null, this);
					generator.addStatement(dataStmt, this);
				}
			}
		}
	}
}
