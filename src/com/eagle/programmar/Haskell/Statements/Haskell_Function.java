// Copyright Eagle Legacy Modernization LLC, 2010-date
// Original author: Steven A. O'Hara, May 14, 2026

package com.eagle.programmar.Haskell.Statements;

import java.util.ArrayList;
import java.util.Collection;

import com.eagle.generate.EagleGenerator;
import com.eagle.generate.StaticEnum;
import com.eagle.generate.TypeEnum;
import com.eagle.interpret.EagleInterpreter;
import com.eagle.interpret.EagleRunnable;
import com.eagle.math.EagleValue;
import com.eagle.metrics.ArgumentsMetrics;
import com.eagle.metrics.AssignMetrics;
import com.eagle.metrics.CallMetrics;
import com.eagle.metrics.ReturnMetrics;
import com.eagle.programmar.Haskell.Haskell_ComplexStatement;
import com.eagle.programmar.Haskell.Haskell_Expression;
import com.eagle.programmar.Haskell.Haskell_Program;
import com.eagle.programmar.Haskell.Haskell_Syntax;
import com.eagle.programmar.Haskell.Haskell_Type;
import com.eagle.programmar.Haskell.Expressions.Haskell_TupleExpression;
import com.eagle.programmar.Haskell.Haskell_Type.Haskell_TypeTuple;
import com.eagle.programmar.Haskell.Statements.Haskell_StatementBlock.Haskell_SameLineStatement;
import com.eagle.programmar.Haskell.Symbols.Haskell_Function_Definition;
import com.eagle.programmar.Haskell.Symbols.Haskell_Identifier_Reference;
import com.eagle.programmar.Haskell.Symbols.Haskell_Parameter_Definition;
import com.eagle.programmar.Haskell.Terminals.Haskell_EndOfLine;
import com.eagle.programmar.Haskell.Terminals.Haskell_Punctuation;
import com.eagle.scope.EagleScope;
import com.eagle.scope.EagleScope.EagleScopeInterface;
import com.eagle.tokens.AbstractFunction;
import com.eagle.tokens.AbstractToken;
import com.eagle.tokens.TokenChooser;
import com.eagle.tokens.TokenList;
import com.eagle.tokens.TokenSequence;
import com.eagle.tokens.interfaces.AbstractExpression;
import com.eagle.tokens.interfaces.AbstractStatement;
import com.eagle.tokens.interfaces.AbstractType;
import com.eagle.tokens.interfaces.AbstractVariable;
import com.eagle.tokens.punctuation.PunctuationEquals;
import com.eagle.transform.EagleTransformableFunction;
import com.eagle.transform.EagleTransformer;

public class Haskell_Function extends TokenSequence
		implements AbstractFunction, EagleRunnable, EagleScopeInterface,
				EagleTransformableFunction
{
	public @S(10) Haskell_FunctionPrototype prototype;
	public @S(20) Haskell_FunctionDefinition definition;
	
	public static class Haskell_FunctionPrototype extends TokenSequence
	{
		public @S(10) Haskell_Identifier_Reference id;
		public @S(20) Haskell_Punctuation colonColon = new Haskell_Punctuation("::");
		public @S(30) Haskell_Type type;
		public @S(40) TokenList<Haskell_ArrowType> types;
		public @S(50) Haskell_EndOfLine eoln;
		
		public static class Haskell_ArrowType extends TokenSequence
		{
			public @S(10) Haskell_Punctuation arrow = new Haskell_Punctuation("->");
			public @S(20) Haskell_Type type;
		}

		// Added on the shane branch, Dec 2026: the declared types, for the transformers
		// f :: Int -> String -> Bool has parameter types Int and String, and returns Bool
		public Haskell_Type getParameterType(int i)
		{
			if (i == 0) return type;
			if (types != null && i <= types.size()) return types._elements.get(i - 1).type;
			return null;
		}

		public Haskell_Type getReturnType()
		{
			if (types == null || types.size() == 0) return type;
			return types._elements.get(types.size() - 1).type;
		}
	}

	public static class Haskell_FunctionDefinition extends TokenSequence
	{
		public @S(10) Haskell_Function_Definition def;
		public @S(20) @OPT TokenList<Haskell_Parameter_Definition> params;
		public @S(30) Haskell_FunctionBody body;
	}
	
	public static class Haskell_FunctionGuard extends TokenSequence
	{
		public @S(10) Haskell_EndOfLine eoln;
		public @S(20) Haskell_GuardStatement guard;
	}
	
	public static class Haskell_FunctionAssignment extends TokenSequence
	{
		public @S(10) PunctuationEquals equals;
		public @S(20) Haskell_ComplexStatement statement;
	}

	public static class Haskell_FunctionBody extends TokenChooser implements EagleRunnable
	{
		public @CHOICE Haskell_FunctionGuard XXfuncGuard;
		public @CHOICE Haskell_FunctionAssignment XXfuncAssignment;

		@Override
		public void interpret(EagleInterpreter interpreter)
		{
			AbstractToken which = this.getWhich();
			if (which instanceof Haskell_FunctionAssignment)
			{
				Haskell_FunctionAssignment asg = (Haskell_FunctionAssignment) which;
				interpreter.tryToInterpret(asg.statement);
			}
			else if (which instanceof Haskell_FunctionGuard)
			{
				Haskell_FunctionGuard guard = (Haskell_FunctionGuard) which;
				interpreter.tryToInterpret(guard.guard);
			}
		}
	}

	public @SKIP CallMetrics _callMetrics = null;
	public @SKIP ArgumentsMetrics _argumentsMetrics = null;
	public @SKIP ReturnMetrics _returnMetrics = null;

	private @SKIP EagleScope _scope = new EagleScope(this, Haskell_Syntax.IS_CASE_SENSITIVE);

	@Override
	public EagleScope getScope()
	{
		return _scope;
	}
	
	@Override
	public void interpret(EagleInterpreter interpreter)
	{
		Haskell_Function_Definition id = definition.def;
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

		// Don't do much here.
		// We searched for all the functions in a preliminary pass
		// And we only evaluate when it is called (except for Haskell_MainFunction)
	}
	
	// Called from Haskell_FunctionCall and Haskell_ParenthesizedExpression
	public void call(EagleInterpreter interpreter, String fnName, ArrayList<Haskell_Expression> arguments)
	{
		// Make sure the function args match up
		int argCount = 0;
		if (arguments != null)
		{
			argCount = arguments.size();
		}
		
		int paramCount = 0;
		if (definition.params != null && definition.params.isPresent())
		{
			paramCount = definition.params.size();
		}

		if (argCount != paramCount)
		{
			throw new RuntimeException("Function " + fnName + " expects #args = " +
					paramCount + ", but was given " + argCount);
		}

		interpreter.callingFunction(fnName, this);

		// Now assign all the parameters
		ArrayList<TypeEnum> argTypes = new ArrayList<TypeEnum>();
		for (int i = 0; i < argCount; i++)
		{
			Haskell_Expression expr = arguments.get(i);
			Haskell_Parameter_Definition param = definition.params._elements.get(i);
			EagleValue val = interpreter.getEagleValue(expr);
			interpreter.setSymbol(param, param.getValue(), val);
			argTypes.add(val.getType());
		}

		// Prepare to evaluate the function
		long startTime = System.nanoTime();

		// And transfer control to the function
		interpreter.tryToInterpret(definition.body);

		long elapsedTime = System.nanoTime() - startTime;
		_callMetrics.addCallFrom(this, elapsedTime);
		_argumentsMetrics.calledWith(argTypes);

		// Now remove all those parameters
		interpreter.completedFunction(fnName, this);
	}

	@Override
	public void transformFunction(EagleTransformer transformer,
			EagleGenerator<AbstractStatement, AbstractExpression, AbstractVariable, AbstractType> generator)
	{
		// A function returning a tuple is written once for each element (shane branch, Dec 2026)
		Haskell_TypeTuple tuple = getTupleType();
		if (tuple == null)
		{
			transformFunction(transformer, generator, definition.def.getValue(), null);
			return;
		}
		for (int i = 0; i < tuple.types.getPrimaryCount(); i++)
		{
			Haskell_TupleExpression._element = i + 1;
			transformFunction(transformer, generator, definition.def.getValue() + (i + 1),
					tuple.types.getPrimaryElement(i));
			Haskell_TupleExpression._element = 0;
		}
	}

	private void transformFunction(EagleTransformer transformer,
			EagleGenerator<AbstractStatement, AbstractExpression, AbstractVariable, AbstractType> generator,
			String fnName, Haskell_Type elementType)
	{
		Haskell_Function_Definition id = definition.def;
		// Haskell declares the type; the metrics would see return () as a value
		TypeEnum declaredRetType = prototype.getReturnType().getTypeEnum();
		if (elementType != null)
		{
			declaredRetType = elementType.getTypeEnum();
		}
		AbstractType newReturnType = generator.transformType(declaredRetType, null, id);

		generator.addMethod(newReturnType, fnName, this);
		generator.addMethodName(fnName);
		if (VERBOSE)
		{
			System.out.println("** Found Haskell function " + fnName);
		}

		// Search metrics for arg types -- might not be any
		ArrayList<TypeEnum> argTypes = transformer.findArgumentsMetric(id);

		TokenList<Haskell_Parameter_Definition> params = definition.params;
		if (params != null && params.isPresent())
		{
			for (int i = 0; i < params.size(); i++)
			{
				Haskell_Parameter_Definition paramDef = params._elements.get(i);
				AbstractType paramType = null;

				if (argTypes != null && i < argTypes.size())
				{
					TypeEnum metricArg = argTypes.get(i);
					paramType = generator.transformType(metricArg, null, paramDef);
				}
				else if (prototype.getParameterType(i) != null)
				{
					TypeEnum declaredArg = prototype.getParameterType(i).getTypeEnum();
					paramType = generator.transformType(declaredArg, null, paramDef);
				}

				// System.err.println("****** paramType = " + paramType + " value = " +
				// param.getValue());
				generator.addMethodParameter(paramType, paramDef.getValue());
			}
		}

		addLocalVars(transformer, generator);
		
		Collection<AbstractStatement> newStmts = null;
		AbstractToken which = definition.body.getWhich();
		if (which instanceof Haskell_FunctionAssignment)
		{
			Haskell_FunctionAssignment asg = (Haskell_FunctionAssignment) which;
			newStmts = transformer.transformStatement(generator, asg.statement.statementOrComment);
		}
		else if (which instanceof Haskell_FunctionGuard)
		{
			Haskell_FunctionGuard guard = (Haskell_FunctionGuard) which;
			newStmts = transformer.transformStatement(generator, guard.guard);
		}
		if (newStmts != null)
		{
			for (AbstractStatement newStmt : newStmts)
			{
				generator.addStatement(newStmt, definition.body);
			}
		}

		generator.doneMethod();
	}

	private boolean isFuncParam(String name)
	{
		TokenList<Haskell_Parameter_Definition> params = definition.params;
		if (params != null && params.isPresent())
		{
			int numParams = params.size();
			for (int i = 0; i < numParams; i++)
			{
				Haskell_Parameter_Definition paramDef = params._elements.get(i);
				if (paramDef.getValue().equalsIgnoreCase(name))
				{
					return true;
				}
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

	// Added on the shane branch, Dec 2026: the declared tuple that this function returns, if any
	public Haskell_TypeTuple getTupleType()
	{
		AbstractToken which = prototype.getReturnType().getWhich();
		if (which instanceof Haskell_TypeTuple)
		{
			Haskell_TypeTuple tuple = (Haskell_TypeTuple) which;
			if (tuple.types != null && tuple.types.isPresent())
			{
				return tuple;
			}
		}
		return null;
	}

	// Added on the shane branch, Dec 2026: find a function by name, for the transformers
	public static Haskell_Function findFunction(AbstractToken from, String name)
	{
		AbstractToken parent = from;
		while (parent != null && !(parent instanceof Haskell_Program))
		{
			parent = parent.getParent();
		}
		if (parent == null) return null;
		for (Haskell_ComplexStatement stmt : ((Haskell_Program) parent).statements._elements)
		{
			AbstractToken which1 = stmt.statementOrComment.getWhich();
			if (which1 instanceof Haskell_SameLineStatement)
			{
				Haskell_SameLineStatement same = (Haskell_SameLineStatement) which1;
				AbstractToken which2 = same.statements.first().getWhich();
				if (which2 instanceof Haskell_Function)
				{
					Haskell_Function fn = (Haskell_Function) which2;
					if (fn.definition.def.getValue().equals(name)) return fn;
				}
			}
		}
		return null;
	}
}
