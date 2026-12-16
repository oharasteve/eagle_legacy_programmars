// Copyright Eagle Legacy Modernization LLC, 2010-date
// Original author: Steven A. O'Hara, Jul 15, 2022

package com.eagle.programmar.Bash.Commands;

import java.util.ArrayList;

import com.eagle.generate.EagleGenerator;
import com.eagle.generate.StaticEnum;
import com.eagle.generate.TypeEnum;
import com.eagle.interpret.EagleInterpreter;
import com.eagle.interpret.EagleRunnable;
import com.eagle.metrics.ArgumentsMetrics;
import com.eagle.metrics.AssignMetrics;
import com.eagle.metrics.CallMetrics;
import com.eagle.programmar.Bash.Bash_Element;
import com.eagle.programmar.Bash.Bash_EndOfLine;
import com.eagle.programmar.Bash.Bash_Expression;
import com.eagle.programmar.Bash.Bash_Program;
import com.eagle.programmar.Bash.Bash_Syntax;
import com.eagle.programmar.Bash.Commands.Bash_IfStatement.Bash_If_Elif;
import com.eagle.programmar.Bash.Expressions.Bash_DollarNumber;
import com.eagle.programmar.Bash.Symbols.Bash_Function_Definition;
import com.eagle.programmar.Bash.Terminals.Bash_Comment;
import com.eagle.programmar.Bash.Terminals.Bash_Keyword;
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
import com.eagle.tokens.punctuation.PunctuationLeftBrace;
import com.eagle.tokens.punctuation.PunctuationLeftParen;
import com.eagle.tokens.punctuation.PunctuationRightBrace;
import com.eagle.tokens.punctuation.PunctuationRightParen;
import com.eagle.transform.EagleTransformableFunction;
import com.eagle.transform.EagleTransformer;

public class Bash_Function extends TokenChooser
{
	public @CHOICE static class Bash_Function_Explicit extends TokenSequence
			implements AbstractFunction, EagleRunnable, EagleScopeInterface, EagleTransformableFunction
	{
		public @S(10) @DOC("#index-functions_002c-shell") Bash_Keyword FUNCTION = new Bash_Keyword("function");
		public @S(20) Bash_Function_Definition id;
		public @S(30) @OPT Bash_FunctionParams params;
		public @S(40) @OPT Bash_EndOfLine eoln1;
		public @S(50) PunctuationLeftBrace leftBrace;
		public @S(60) Bash_EndOfLine eoln2;
		public @S(70) TokenList<Bash_Element> statements;
		public @S(80) PunctuationRightBrace rightBrace;

		public static class Bash_FunctionParams extends TokenSequence
		{
			public @S(10) PunctuationLeftParen leftParen;
			public @S(20) PunctuationRightParen rightParen;
		}

		public @SKIP CallMetrics _callMetrics = null;
		public @SKIP ArgumentsMetrics _argumentsMetrics = null;

		// The names of $1, $2, ... in the new function
		private @SKIP ArrayList<String> _paramNames = new ArrayList<String>();

		// Bash has a strange way of returning values
		public @SKIP int _exitStatus = 0;
		public @SKIP String _echoOutputs = null;

		private @SKIP EagleScope _scope = new EagleScope(this, Bash_Syntax.IS_CASE_SENSITIVE);

		@Override
		public EagleScope getScope()
		{
			return _scope;
		}

		@Override
		public void interpret(EagleInterpreter interpreter)
		{
			if (_callMetrics == null)
			{
				_callMetrics = new CallMetrics(interpreter._metrics, id.getValue(), id);
			}
			if (_argumentsMetrics == null)
			{
				_argumentsMetrics = new ArgumentsMetrics(interpreter._metrics, id.getValue(), id);
			}
		}

		// The function that holds this token, if any
		public static Bash_Function_Explicit findFunction(AbstractToken token)
		{
			AbstractToken parent = token.getParent();
			while (parent != null && !(parent instanceof Bash_Function_Explicit))
			{
				parent = parent.getParent();
			}
			return (Bash_Function_Explicit) parent;
		}

		// Does this list of statements always end with a 'return'?
		public static boolean endsWithReturn(TokenList<Bash_Element> stmts)
		{
			for (int i = stmts.size() - 1; i >= 0; i--)
			{
				AbstractToken last = stmts._elements.get(i).element.getWhich();
				if (last instanceof Bash_Comment) continue;
				if (last instanceof Bash_ReturnCommand) return true;
				if (last instanceof Bash_IfStatement) return ((Bash_IfStatement) last).alwaysReturns();
				return false;
			}
			return false;
		}

		// The name of $1, $2, ... in the new function
		public String paramName(int n)
		{
			if (n <= _paramNames.size())
			{
				return _paramNames.get(n - 1);
			}
			return Bash_Program.targetName(Integer.toString(n));
		}

		// How many times is this variable assigned in these statements?
		private static int countAssignments(TokenList<Bash_Element> stmts, String name)
		{
			int count = 0;
			for (Bash_Element elt : stmts._elements)
			{
				AbstractToken which = elt.element.getWhich();
				if (which instanceof Bash_Assignment)
				{
					if (((Bash_Assignment) which).variable.id.getValue().equals(name)) count++;
				}
				else if (which instanceof Bash_IfStatement)
				{
					Bash_IfStatement ifStmt = (Bash_IfStatement) which;
					count += countAssignments(ifStmt.statements, name);
					if (ifStmt.elseIfBlock != null)
					{
						for (Bash_If_Elif elif : ifStmt.elseIfBlock._elements)
						{
							count += countAssignments(elif.statements, name);
						}
					}
					if (ifStmt.elseBlock != null && ifStmt.elseBlock.isPresent())
					{
						count += countAssignments(ifStmt.elseBlock.statements, name);
					}
				}
				else if (which instanceof Bash_WhileStatement)
				{
					count += countAssignments(((Bash_WhileStatement) which).statements, name);
				}
				else if (which instanceof Bash_ForStatement)
				{
					Bash_ForStatement forStmt = (Bash_ForStatement) which;
					if (forStmt.id.getValue().equals(name)) count++;
					count += countAssignments(forStmt.statements, name);
				}
			}
			return count;
		}

		// A function that starts with name=$1 gets a parameter called 'name'
		private void findParamNames(int numParams)
		{
			_paramNames.clear();
			for (int i = 1; i <= numParams; i++)
			{
				_paramNames.add(Bash_Program.targetName(Integer.toString(i)));
			}

			for (Bash_Element elt : statements._elements)
			{
				AbstractToken which = elt.element.getWhich();
				if (which instanceof Bash_Comment) continue;
				if (!(which instanceof Bash_Assignment)) break;
				Bash_Assignment asg = (Bash_Assignment) which;
				AbstractToken value = asg.what.getWhich();
				if (!(value instanceof Bash_Expression)) break;
				if (!(((Bash_Expression) value).getWhich() instanceof Bash_DollarNumber)) break;

				int n = Integer.parseInt(((Bash_DollarNumber) ((Bash_Expression) value).getWhich()).number.getValue());
				String name = asg.variable.id.getValue();
				if (n <= numParams && countAssignments(statements, name) == 1 && Bash_Program.isLocalVariable(name))
				{
					_paramNames.set(n - 1, name);
					asg._isParameter = true;
				}
			}
		}

		// The new function returns what 'echo' wrote, and sets the global exit status
		@Override
		public void transformFunction(EagleTransformer transformer,
				EagleGenerator<AbstractStatement, AbstractExpression, AbstractVariable, AbstractType> generator)
		{
			String fnName = id.getValue();
			AbstractType strType = generator.transformType(TypeEnum.STRING, null, id);
			generator.addMethod(strType, fnName, this);
			generator.addMethodName(fnName);

			// Bash has no declared parameters, only $1, $2, ...
			ArrayList<TypeEnum> argTypes = transformer.findArgumentsMetric(id);
			findParamNames(argTypes == null ? 0 : argTypes.size());
			for (int i = 0; i < _paramNames.size(); i++)
			{
				AbstractType paramType = generator.transformType(argTypes.get(i), null, id);
				generator.addMethodParameter(paramType, _paramNames.get(i));
			}

			AbstractStatement globalStmt = generator.newGlobalVariable(Bash_Program.EXIT_STATUS, this);
			if (globalStmt != null)
			{
				generator.addStatement(globalStmt, this);
			}
			AbstractExpression empty = generator.newLiteralExpression("", this);
			generator.addStatement(generator.newDataDeclaration(StaticEnum.NONE, Bash_Program.STDOUT,
					null, strType, empty, this), this);
			addLocalVars(transformer, generator);

			for (AbstractStatement stmt : Bash_Element.transformStatements(transformer, generator, statements))
			{
				generator.addStatement(stmt, this);
			}

			// Falling off the end is the same as 'return 0'
			if (!endsWithReturn(statements))
			{
				for (AbstractStatement stmt : Bash_ReturnCommand.transformReturn(generator, null, this))
				{
					generator.addStatement(stmt, this);
				}
			}

			generator.doneMethod();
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
				String name = Bash_Program.targetName(met._symbolName);
				if (typ != TypeEnum.VOID && Bash_Program.isLocalVariable(met._symbolName)
						&& !generator.isKnownConstant(name) && !_paramNames.contains(name))
				{
					AbstractType absType = generator.transformType(typ, null, this);
					AbstractStatement dataStmt = generator.newDataDeclaration(StaticEnum.NONE,
							name, null, absType, null, this);
					generator.addStatement(dataStmt, this);
				}
			}
		}
	}

	public @CHOICE static class Bash_Function_Implicit extends TokenSequence
	{
		public @S(10) Bash_Function_Definition fnName;
		public @S(20) PunctuationLeftParen leftParen;
		public @S(30) PunctuationRightParen rightParen;
		public @S(40) PunctuationLeftBrace leftBrace;
		public @S(50) Bash_EndOfLine eoln1;
		public @S(60) TokenList<Bash_Element> statements;
		public @S(70) PunctuationRightBrace rightBrace;
	}
}
