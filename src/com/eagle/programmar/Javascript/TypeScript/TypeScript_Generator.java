// Copyright Eagle Legacy Modernization LLC, 2010-date
// Added on the shane branch, Dec 2026: TypeScript as a fifth target, built from the Javascript
// grammar and its TypeScript hooks, method for method in the shape of the Java_Generator.

package com.eagle.programmar.Javascript.TypeScript;

import com.eagle.programmar.Generate.ObjectGenerator;
import com.eagle.programmar.Generate.Operation;
import com.eagle.programmar.Generate.SupportLibrary;
import com.eagle.shape.Shape;
import com.eagle.shape.ShapeCell;
import com.eagle.programmar.Javascript.Javascript_Class;
import com.eagle.programmar.Javascript.Statements.Javascript_ThrowStatement;
import com.eagle.programmar.Javascript.Statements.Javascript_TryStatement;
import com.eagle.programmar.Javascript.Expressions.Javascript_SubscriptExpression;
import com.eagle.programmar.Javascript.Expressions.Javascript_NullishExpression;
import com.eagle.programmar.Javascript.Expressions.Javascript_NonNullExpression;
import com.eagle.programmar.Javascript.Expressions.Javascript_InstanceOfExpression;
import com.eagle.programmar.Javascript.Statements.Javascript_ForEachStatement;
import com.eagle.programmar.Javascript.Expressions.Javascript_AsExpression;
import com.eagle.programmar.Javascript.Functions.Javascript_LambdaFunction;
import com.eagle.programmar.Javascript.Statements.Javascript_ContinueStatement;
import java.util.ArrayList;
import java.util.HashSet;

import com.eagle.core.AbstractLanguage;
import com.eagle.generate.AdditiveEnum;
import com.eagle.generate.AssignmentEnum;
import com.eagle.generate.BitwiseEnum;
import com.eagle.generate.BuiltInEnum;
import com.eagle.generate.EagleGenerator;
import com.eagle.generate.IncrementEnum;
import com.eagle.generate.LogicalOrEnum;
import com.eagle.generate.MultiplicativeEnum;
import com.eagle.generate.NegativeEnum;
import com.eagle.generate.PragmaEnum;
import com.eagle.generate.RelationalEnum;
import com.eagle.generate.ShiftEnum;
import com.eagle.generate.StaticEnum;
import com.eagle.generate.SubscriptEnum;
import com.eagle.generate.SubstringECEnum;
import com.eagle.generate.SubstringSCEnum;
import com.eagle.generate.TypeEnum;
import com.eagle.metrics.Operator2Metrics.Oper2Types;
import com.eagle.parsers.ParserManager;
import com.eagle.programmar.Generate.ModernGenerator;
import com.eagle.programmar.Javascript.Javascript_Data;
import com.eagle.programmar.Javascript.Javascript_Expression;
import com.eagle.programmar.Javascript.Javascript_Function;
import com.eagle.programmar.Javascript.Javascript_Program;
import com.eagle.programmar.Javascript.Javascript_Program.Javascript_TopElement;
import com.eagle.programmar.Javascript.Javascript_Statement;
import com.eagle.programmar.Javascript.Javascript_Variable;
import com.eagle.programmar.Javascript.Expressions.Javascript_AdditiveExpression;
import com.eagle.programmar.Javascript.Expressions.Javascript_AssignmentExpression;
import com.eagle.programmar.Javascript.Expressions.Javascript_BitwiseAndExpression;
import com.eagle.programmar.Javascript.Expressions.Javascript_BitwiseNotExpression;
import com.eagle.programmar.Javascript.Expressions.Javascript_BuiltInVar;
import com.eagle.programmar.Javascript.Expressions.Javascript_ClassCreationExpression;
import com.eagle.programmar.Javascript.Expressions.Javascript_FunctionCall;
import com.eagle.programmar.Javascript.Expressions.Javascript_LogicalAndExpression;
import com.eagle.programmar.Javascript.Expressions.Javascript_LogicalNotExpression;
import com.eagle.programmar.Javascript.Expressions.Javascript_LogicalOrExpression;
import com.eagle.programmar.Javascript.Expressions.Javascript_MultiplicativeExpression;
import com.eagle.programmar.Javascript.Expressions.Javascript_NegativeExpression;
import com.eagle.programmar.Javascript.Expressions.Javascript_Parenthesized_Expression;
import com.eagle.programmar.Javascript.Expressions.Javascript_PostIncrementExpression;
import com.eagle.programmar.Javascript.Expressions.Javascript_Power_Expression;
import com.eagle.programmar.Javascript.Expressions.Javascript_PreIncrementExpression;
import com.eagle.programmar.Javascript.Expressions.Javascript_RelationalExpression;
import com.eagle.programmar.Javascript.Expressions.Javascript_ShiftExpression;
import com.eagle.programmar.Javascript.Expressions.Javascript_SimpleArray;
import com.eagle.programmar.Javascript.Expressions.Javascript_Subfield;
import com.eagle.programmar.Javascript.Expressions.Javascript_TrueFalseExpression;
import com.eagle.programmar.Javascript.Expressions.Javascript_VariableExpression;
import com.eagle.programmar.Javascript.Functions.Javascript_StringFunction;
import com.eagle.programmar.Javascript.Statements.Javascript_BreakStatement;
import com.eagle.programmar.Javascript.Statements.Javascript_DoStatement;
import com.eagle.programmar.Javascript.Statements.Javascript_ExpressionStmt;
import com.eagle.programmar.Javascript.Statements.Javascript_ForStatement;
import com.eagle.programmar.Javascript.Statements.Javascript_IfStatement;
import com.eagle.programmar.Javascript.Statements.Javascript_ReturnStatement;
import com.eagle.programmar.Javascript.Statements.Javascript_StatementBlock;
import com.eagle.programmar.Javascript.Statements.Javascript_SwitchStatement;
import com.eagle.programmar.Javascript.Statements.Javascript_WhileStatement;
import com.eagle.programmar.Javascript.Terminals.Javascript_HexNumber;
import com.eagle.programmar.Javascript.Terminals.Javascript_Literal;
import com.eagle.programmar.Javascript.Terminals.Javascript_Number;
import com.eagle.tokens.AbstractToken;
import com.eagle.tokens.TerminalToken;
import com.eagle.tokens.TokenList;
import com.eagle.tokens.interfaces.AbstractExpression;

public class TypeScript_Generator
		extends EagleGenerator<Javascript_Statement, Javascript_Expression, Javascript_Variable, TS_Type>
		implements ModernGenerator<Javascript_Statement, Javascript_Expression, Javascript_Variable, TS_Type>,
		ObjectGenerator<Javascript_Statement, Javascript_Expression, Javascript_Variable, TS_Type>
{
	public static String NAME = "TypeScript";
	public static String SUFFIX = ".ts";

	private Javascript_Program _program;

	// A module runs from the top down, and a 'let' or 'const' cannot be read before its line
	// has run, so the program is collected in three groups and put together at the end, as
	// the Python_Generator does: the global data, then the functions, then the main logic.
	// See getTransformedProgram() for the combining and addStatement() for the splitting.
	private ArrayList<Javascript_Statement> _globalData = new ArrayList<Javascript_Statement>();
	private ArrayList<Javascript_Function> _allFunctions = new ArrayList<Javascript_Function>();
	private ArrayList<Javascript_Statement> _mainLogic = new ArrayList<Javascript_Statement>();

	private boolean _haveMain = false;
	private boolean _mainTakesArgs = false;
	private Javascript_Function _mainFunction = null;
	private boolean _callMain = false;

	public TypeScript_Generator(ParserManager parser, String className)
	{
		super(parser);
		_program = new Javascript_Program();
	}

	@Override
	public String getName()
	{
		return NAME;
	}

	@Override
	public String getSuffix()
	{
		return SUFFIX;
	}

	@Override
	public String mainName()
	{
		return "main";
	}

	@Override
	public void addMainArgs()
	{
		// Don't need any args for 'function main()'
	}

	@Override
	public void addCallToMain()
	{
		_callMain = true;
	}

	@Override
	public AbstractLanguage getTransformedProgram()
	{
		_program.elements = new TokenList<Javascript_TopElement>();
		_program.elements.setPresent(true);
		if (!_library.text().isEmpty()) _program.elements.addToken(Javascript_Program.generateTopElement(new TS_GeneratedText("\n" + _library.text())));
		if (_globals.length() > 0) _program.elements.addToken(Javascript_Program.generateTopElement(new TS_GeneratedText("\n" + _globals)));
		for (AbstractToken cls : _classes) // Before the data, which may create one
		{
			_program.elements.addToken(Javascript_Program.generateTopElement(cls));
		}
		for (Javascript_Statement stmt1 : _globalData)
		{
			_program.elements.addToken(Javascript_Program.generateTopElement(stmt1));
		}
		for (Javascript_Function func : _allFunctions)
		{
			_program.elements.addToken(Javascript_Program.generateTopElement(func));
		}

		if (_mainLogic.size() > 0 && !_haveMain)
		{
			// Statements outside any function become the body of 'main'
			Javascript_Function mainFunc = new Javascript_Function();
			mainFunc.newTypeScriptFunction(TS_Type.newPrimitiveType("void"), mainName());
			for (Javascript_Statement stmt2 : _mainLogic)
			{
				mainFunc.addStatement(stmt2);
			}
			_program.elements.addToken(Javascript_Program.generateTopElement(mainFunc));
			_haveMain = true;
			_callMain = true;
		}
		else
		{
			for (Javascript_Statement stmt3 : _mainLogic)
			{
				_program.elements.addToken(Javascript_Program.generateTopElement(stmt3));
			}
		}

		if (_callMain && _haveMain)
		{
			ArrayList<Javascript_Expression> mainArgs = new ArrayList<Javascript_Expression>();
			if (_mainTakesArgs)
			{
				// main(args): what follows 'node program.ts' on the command line
				ArrayList<Javascript_Expression> two = new ArrayList<Javascript_Expression>();
				two.add(newNumberExpression("2", null));
				mainArgs.add(newMethodInvocation(Javascript_Variable.newWrittenVariable("process.argv.slice"), two, null, null));
			}
			Javascript_Expression callMain = newMethodInvocation(newVariable(mainName()), mainArgs, null, null);
			_program.elements.addToken(Javascript_Program.generateTopElement(newExpressionStatement(callMain, null)));
		}
		// A module, so that a class of the program called Record or File is not taken for the one TypeScript knows
		if (!_classes.isEmpty()) _program.elements.addToken(Javascript_Program.generateTopElement(new TS_GeneratedText("\nexport {};\n")));
		return _program;
	}

	public static Javascript_Expression wrapExpression(AbstractToken token)
	{
		if (token == null) return null;
		Javascript_Expression wrapper = new Javascript_Expression();
		wrapper.setWhich(token);
		return wrapper;
	}

	public static Javascript_Statement wrapStatement(AbstractToken token)
	{
		if (token == null) return null;
		Javascript_Statement wrapper = new Javascript_Statement();
		wrapper.setWhich(token);
		return wrapper;
	}

	@Override
	public TS_Type transformType(TypeEnum type, String typeName, AbstractToken source)
	{
		return TS_Type.transformType(type, typeName, source);
	}

	// Where the runtime profile had no type, TypeScript is left to infer one; say so
	private void noTypeInProfile(String what, String name)
	{
		System.out.println("TypeScript_Generator: the profile has no type for " + what + " " + name);
	}

	// ================== Main program and functions ==================

	private Javascript_Function _currentFunction = null;
	private Javascript_Function _previousFunction = null;

	// The names declared so far, outside any function and in the current one: a for loop over any
	// other name declares it, or two functions would share one counter
	private HashSet<String> _globalNames = new HashSet<String>();
	private HashSet<String> _localNames = new HashSet<String>();

	private TypeEnum loopType(Javascript_Expression init, TypeEnum type)
	{
		if (type != null || !(init.getWhich() instanceof Javascript_AssignmentExpression)) return type;
		Javascript_Expression target = ((Javascript_AssignmentExpression) init.getWhich()).var;
		if (!(target.getWhich() instanceof Javascript_VariableExpression)) return type;
		String name = Javascript_Variable.dottedName(((Javascript_VariableExpression) target.getWhich()).variable);
		return _localNames.contains(name) || _globalNames.contains(name) ? null : TypeEnum.INTEGER;
	}

	@Override
	public void addMethod(TS_Type returnType, String name, AbstractToken source)
	{
		if (returnType == null)
		{
			noTypeInProfile("the result of", name + " (void, as the Java_Generator writes it)");
		}
		if (_currentClass == null && name.equals(mainName()))
		{
			_haveMain = true;
		}

		_previousFunction = _currentFunction;
		_currentFunction = new Javascript_Function();
		_currentFunction.newTypeScriptFunction(returnType, _currentClass == null ? Javascript_Variable.safeName(name) : name);
		_currentFunction.setTransformationSource(source);
		if (_currentClass == null) _allFunctions.add(_currentFunction);
		if (_currentClass == null && name.equals(mainName())) _mainFunction = _currentFunction;
		_localNames.clear();
	}

	@Override
	public void addMethodParameter(TS_Type type, String name)
	{
		if (type == null)
		{
			noTypeInProfile("the parameter", name);
		}
		_currentFunction.addFunctionParameter(type, name);
		if (_currentFunction == _mainFunction) _mainTakesArgs = true;
		_localNames.add(name);
	}

	@Override
	public void doneMethod()
	{
		if (_currentClass != null) _currentClass.generateMethod(_currentFunction);
		_constructing = false;
		_currentFunction = _previousFunction;
		_previousFunction = null;
	}

	@Override
	public void addStatement(Javascript_Statement stmt, AbstractToken source)
	{
		if (stmt == null) return;

		if (_currentFunction != null)
		{
			if (_constructing && _ownFieldSets.containsKey(stmt)) _setByConstructor.add(_ownFieldSets.get(stmt));
			// The function body is already a block: take the statements out of a block given whole
			if (stmt.getWhich() instanceof Javascript_StatementBlock)
			{
				Javascript_StatementBlock block = (Javascript_StatementBlock) stmt.getWhich();
				for (Javascript_Statement inner : block.generatedStatements())
				{
					addStatement(inner, source);
				}
				return;
			}
			_currentFunction.addStatement(stmt);
			return;
		}

		// Data declared outside any function is global, and comes before everything else
		if (stmt.getWhich() instanceof Javascript_Data)
		{
			_globalData.add(stmt);
			return;
		}

		// Must be global logic (i.e., "main")
		_mainLogic.add(stmt);
	}

	@Override
	public void addComment(String comment, AbstractToken source)
	{
		// Not sure which of the 3 groups to use, as in the Python_Generator
	}

	// ================ Statements ================

	@Override
	public Javascript_Statement newBlockStatement(
			ArrayList<Javascript_Statement> statements, AbstractToken source)
	{
		return Javascript_StatementBlock.generateBlock(statements, source);
	}

	@Override
	public Javascript_Statement newBreakStatement(AbstractToken source)
	{
		return Javascript_BreakStatement.generateBreak(source);
	}

	@Override
	public Javascript_Statement newDataDeclaration(StaticEnum isStatic, String name, Javascript_Expression size,
			TS_Type type, Javascript_Expression initial, AbstractToken source)
	{
		if (isStatic == StaticEnum.CONST)
		{
			addConstantName(name);
		}
		else if (isStatic == StaticEnum.STATIC)
		{
			if (isKnownConstant(name)) return null;
		}
		if (type == null && initial == null)
		{
			noTypeInProfile("the variable", name);
		}
		(_currentFunction != null ? _localNames : _globalNames).add(name);
		return wrapStatement(Javascript_Data.newDataDeclaration(isStatic, name, size, type, initial, source));
	}

	@Override
	public Javascript_Statement newDoUntilStatement1(Javascript_Expression condition,
			Javascript_Statement action, AbstractToken source)
	{
		return Javascript_DoStatement.generateDoUntilOne(condition, action, source);
	}

	@Override
	public Javascript_Statement newDoUntilStatement(Javascript_Expression condition,
			ArrayList<Javascript_Statement> actions, AbstractToken source)
	{
		return Javascript_DoStatement.generateDoUntilMany(condition, actions, source);
	}

	@Override
	public Javascript_Statement newExitStatement(Javascript_Expression code, AbstractToken source)
	{
		ArrayList<Javascript_Expression> args = new ArrayList<Javascript_Expression>();
		if (code != null)
		{
			args.add(code);
		}
		Javascript_Expression exit = newMethodInvocation(Javascript_Variable.newWrittenVariable("process.exit"), args, null, source);
		return newExpressionStatement(exit, source);
	}

	@Override
	public Javascript_Statement newExpressionStatement(Javascript_Expression expr, AbstractToken source)
	{
		return Javascript_ExpressionStmt.newExpressionStatement(expr, source);
	}

	@Override
	public Javascript_Statement newGlobalVariable(String variableName, AbstractToken source)
	{
		return null;	// Don't need to declare variables as 'global'
	}

	@Override
	public Javascript_Statement newIfStatement1(Javascript_Expression condition,
			Javascript_Statement ifTrue, Javascript_Statement ifFalse, AbstractToken source)
	{
		return Javascript_IfStatement.generateIfElseOne(condition, ifTrue, ifFalse, source);
	}

	@Override
	public Javascript_Statement newIfStatement(Javascript_Expression condition,
			ArrayList<Javascript_Statement> ifTrue,
			ArrayList<Javascript_Statement> ifFalse, AbstractToken source)
	{
		return Javascript_IfStatement.generateIfElseMany(condition, ifTrue, ifFalse, source);
	}

	@Override
	public Javascript_Statement newIfElseIfStatement(Javascript_Expression condition,
			ArrayList<Javascript_Statement> ifTrue, ArrayList<Javascript_Expression> elseIfConds,
			ArrayList<ArrayList<Javascript_Statement>> elseIfParts,
			ArrayList<Javascript_Statement> ifFalse, AbstractToken source)
	{
		return Javascript_IfStatement.generateIfElseIfMany(condition, ifTrue,
				elseIfConds, elseIfParts, ifFalse, source);
	}

	@Override
	public Javascript_Statement newForLoopStatement1(Javascript_Expression init,
			TypeEnum type, Javascript_Expression term, Javascript_Expression incr,
			Javascript_Statement action, AbstractToken source)
	{
		return Javascript_ForStatement.generateForLoopOne(init, loopType(init, type), term,
				incr, action, source);
	}

	@Override
	public Javascript_Statement newForLoopStatement(Javascript_Expression init, TypeEnum type,
			Javascript_Expression term, Javascript_Expression incr,
			ArrayList<Javascript_Statement> actions, AbstractToken source)
	{
		return Javascript_ForStatement.generateForLoopMany(init, loopType(init, type), term, incr, actions, source);
	}

	@Override
	public Javascript_Statement newForRangeStatement1(Javascript_Variable var, TypeEnum type,
			Javascript_Expression first, RelationalEnum relOp, Javascript_Expression last,
			Javascript_Expression step, Javascript_Statement action, AbstractToken source)
	{
		return Javascript_ForStatement.generateForRangeOne(var, type, first, relOp, last, step, action, source);
	}

	@Override
	public Javascript_Statement newForRangeStatement(Javascript_Variable var, TypeEnum type,
			Javascript_Expression first, RelationalEnum relOp, Javascript_Expression last,
			Javascript_Expression step, ArrayList<Javascript_Statement> actions, AbstractToken source)
	{
		return Javascript_ForStatement.generateForRangeMany(var, type, first, relOp, last, step, actions, source);
	}

	@Override
	public Javascript_Statement newPragma(PragmaEnum prag, AbstractToken source)
	{
		return null;	// TypeScript does not mind unreachable code
	}

	@Override
	public Javascript_Expression newPrintFunction1(Javascript_Expression line, TypeEnum type,
			boolean newLine, boolean toErr, AbstractToken source)
	{
		return Javascript_FunctionCall.generatePrintFunc1(line, type, newLine, toErr, source);
	}

	@Override
	public Javascript_Statement newPrintStatement1(Javascript_Expression line, TypeEnum type,
			boolean newLine, boolean toErr, AbstractToken source)
	{
		Javascript_Expression prtExpr = newPrintFunction1(line, type, newLine, toErr, source);
		return newExpressionStatement(prtExpr, source);
	}

	@Override
	public Javascript_Expression newPrintFunction(ArrayList<Javascript_Expression> pieces,
			ArrayList<TypeEnum> types, boolean newLine, boolean toErr, AbstractToken source)
	{
		return Javascript_FunctionCall.generatePrintFunc(pieces, types, newLine, toErr, source);
	}

	@Override
	public Javascript_Statement newPrintStatement(ArrayList<Javascript_Expression> pieces,
			ArrayList<TypeEnum> types, boolean newLine, boolean toErr, AbstractToken source)
	{
		Javascript_Expression prtExpr = newPrintFunction(pieces, types, newLine, toErr, source);
		return newExpressionStatement(prtExpr, source);
	}

	@Override
	public Javascript_Statement newReturnStatement(Javascript_Expression ret,
			AbstractToken source)
	{
		return Javascript_ReturnStatement.generateReturn(ret, source);
	}

	@Override
	public Javascript_Statement newSwitchStatement(Javascript_Expression expr,
			ArrayList<ArrayList<Javascript_Expression>> values, ArrayList<ArrayList<Javascript_Statement>> cases,
			ArrayList<Javascript_Statement> defaultCase, AbstractToken source)
	{
		return Javascript_SwitchStatement.generateSwitch(expr, values, cases, defaultCase, source);
	}

	@Override
	public Javascript_Statement newWhileStatement1(Javascript_Expression condition,
			Javascript_Statement action, AbstractToken source)
	{
		return Javascript_WhileStatement.generateWhileOne(condition, action, source);
	}

	@Override
	public Javascript_Statement newWhileStatement(Javascript_Expression condition,
			ArrayList<Javascript_Statement> actions, AbstractToken source)
	{
		return Javascript_WhileStatement.generateWhileMany(condition, actions, source);
	}

	// ================ Expressions ================

	@Override
	public Javascript_Expression newAdditiveExpression(Oper2Types types, Javascript_Expression left,
			AdditiveEnum oper, Javascript_Expression right, AbstractToken source)
	{
		return Javascript_AdditiveExpression.generateAdditive(types, left, oper, right, source);
	}

	@Override
	public Javascript_Expression newAppendExpression(Javascript_Expression left, Javascript_Expression right,
			AbstractToken source)
	{
		Oper2Types types = new Oper2Types(TypeEnum.STRING, TypeEnum.STRING);
		return Javascript_AdditiveExpression.generateAdditive(types, left, AdditiveEnum.PLUS, right, source);
	}

	@Override
	public Javascript_Expression newAssignmentExpression(String name, SubscriptEnum offset,
			Javascript_Expression subscript, AssignmentEnum oper, Javascript_Expression expression, AbstractToken source)
	{
		Javascript_Variable var = Javascript_Variable.newVariable(name);
		return Javascript_AssignmentExpression.generateAssignment(var, subscript, oper, expression, source);
	}

	@Override
	public Javascript_Expression newConcatExpression(ArrayList<Javascript_Expression> pieces, AbstractToken source)
	{
		int numPieces = pieces.size();
		if (numPieces == 0) return null;
		Javascript_Expression result = pieces.get(0);
		for (int i = 1; i < numPieces; i++)
		{
			Javascript_Expression piece = pieces.get(i);
			result = Javascript_AdditiveExpression.generateAdditive(null, result, AdditiveEnum.PLUS, piece, null);
		}
		return result;
	}

	@Override
	public AbstractExpression newHashAssignment(String name, Javascript_Expression subscript,
			Javascript_Expression expression, AbstractToken source)
	{
		Javascript_Variable var = Javascript_Variable.newVariable(name + ".set");
		ArrayList<Javascript_Expression> args = new ArrayList<Javascript_Expression>();
		ArrayList<TypeEnum> types = new ArrayList<TypeEnum>();
		args.add(subscript);
		args.add(expression);
		types.add(TypeEnum.INTEGER);
		types.add(TypeEnum.STRING);
		return Javascript_FunctionCall.generateInvocation(var, args, types, source);
	}

	@Override
	public Javascript_Expression newPostIncrementExpression(String name, SubscriptEnum offset,
			Javascript_Expression subscript, IncrementEnum oper, AbstractToken source)
	{
		Javascript_Variable var = Javascript_Variable.newVariable(name);
		return Javascript_PostIncrementExpression.generateIncrement(var, oper, source);
	}

	@Override
	public Javascript_Expression newPreIncrementExpression(String name, SubscriptEnum offset,
			Javascript_Expression subscript, IncrementEnum oper, AbstractToken source)
	{
		Javascript_Variable var = Javascript_Variable.newVariable(name);
		return Javascript_PreIncrementExpression.generateIncrement(var, oper, source);
	}

	@Override
	public Javascript_Expression newBuiltInExpression(BuiltInEnum builtin, AbstractToken source)
	{
		return Javascript_BuiltInVar.generateBuiltIn(builtin, source);
	}

	@Override
	public Javascript_Expression newExponentExpression(Javascript_Expression left, Javascript_Expression right,
			AbstractToken source)
	{
		return Javascript_Power_Expression.generatePower(left, right, source);
	}

	@Override
	public Javascript_Expression newAbsFunction(Javascript_Expression expr, AbstractToken source)
	{
		ArrayList<Javascript_Expression> args = new ArrayList<Javascript_Expression>();
		args.add(expr);
		return newMethodInvocation(Javascript_Variable.newWrittenVariable("Math.abs"), args, null, source);
	}

	@Override
	public Javascript_Expression newLiteralExpression(String literal, AbstractToken source)
	{
		return Javascript_Literal.generateLiteralExpression(literal, source);
	}

	@Override
	public Javascript_Expression newLogicalAndExpression(Javascript_Expression left,
			Javascript_Expression right, AbstractToken source)
	{
		return Javascript_LogicalAndExpression.generateLogicalAnd(left, right, source);
	}

	@Override
	public Javascript_Expression newLogicalOrExpression(Javascript_Expression left,
			LogicalOrEnum oper, Javascript_Expression right, AbstractToken source)
	{
		return Javascript_LogicalOrExpression.generateLogicalOr(left, oper, right, source);
	}

	@Override
	public Javascript_Expression newBitwiseExpression(Javascript_Expression left,
			BitwiseEnum oper, Javascript_Expression right, AbstractToken source)
	{
		return Javascript_BitwiseAndExpression.generateBitwise(left, oper, right, source);
	}

	@Override
	public Javascript_Expression newBitwiseNotExpression(Javascript_Expression expr,
			AbstractToken source)
	{
		return Javascript_BitwiseNotExpression.generateBitwiseNot(expr, source);
	}

	@Override
	public Javascript_Expression newMultiplicativeExpression(Javascript_Expression left,
			MultiplicativeEnum oper, Javascript_Expression right, AbstractToken source)
	{
		return Javascript_MultiplicativeExpression.generateMultiplicative(left, oper,
				right, source);
	}

	@Override
	public Javascript_Expression newNegativeExpression(NegativeEnum sign,
			Javascript_Expression expr, AbstractToken source)
	{
		return Javascript_NegativeExpression.generateNegative(sign, expr, source);
	}

	@Override
	public Javascript_Expression newTruncateExpression(Javascript_Expression expr, AbstractToken source)
	{
		// Already whole, as when Math.floor(a / b) was an integer division
		if (Javascript_FunctionCall.isCallTo(expr, "Math.trunc")) return expr;

		ArrayList<Javascript_Expression> args = new ArrayList<Javascript_Expression>();
		args.add(expr);
		return newMethodInvocation(Javascript_Variable.newWrittenVariable("Math.trunc"), args, null, source);
	}

	@Override
	public Javascript_Expression newLogicalNotExpression(Javascript_Expression expr, AbstractToken source)
	{
		AbstractToken which = expr.getWhich();
		if (which instanceof TerminalToken || which instanceof Javascript_Parenthesized_Expression
				|| which instanceof Javascript_VariableExpression || which instanceof Javascript_FunctionCall
				|| which instanceof Javascript_BuiltInVar)
		{
			return Javascript_LogicalNotExpression.generateLogicalNot(expr, source);
		}

		Javascript_Expression parens = Javascript_Parenthesized_Expression.generateParentheses(expr, source);
		return Javascript_LogicalNotExpression.generateLogicalNot(parens, source);
	}

	@Override
	public AbstractExpression newLogicalExpression(boolean bool, AbstractToken source)
	{
		return Javascript_BuiltInVar.generateBuiltIn(
				(bool ? BuiltInEnum.TRUE : BuiltInEnum.FALSE), source);
	}

	@Override
	public Javascript_Expression newNumberExpression(String number, AbstractToken source)
	{
		return Javascript_Number.generateNumberExpression(number, source);
	}

	@Override
	public Javascript_Expression newParenthesizedExpression(Javascript_Expression expr, AbstractToken source)
	{
		return Javascript_Parenthesized_Expression.generateParentheses(expr, source);
	}

	@Override
	public Javascript_Expression newRelationalExpression(Oper2Types types, Javascript_Expression left,
			RelationalEnum relOp, Javascript_Expression right, AbstractToken source)
	{
		return Javascript_RelationalExpression.generateRelational(types, left, relOp, right, source);
	}

	@Override
	public Javascript_Expression newShiftExpression(Javascript_Expression left,
			ShiftEnum shift, Javascript_Expression right, AbstractToken source)
	{
		return Javascript_ShiftExpression.generateShift(left, shift, right, source);
	}

	@Override
	public Javascript_Expression newArrayExpression(ArrayList<AbstractExpression> exprs,
			AbstractToken source)
	{
		return Javascript_SimpleArray.generateArray(exprs, source);
	}

	@Override
	public Javascript_Expression newVariableExpression(String name, SubscriptEnum offset,
			Javascript_Expression subscript, AbstractToken source)
	{
		return Javascript_VariableExpression.generateVariableExpression(name, offset, subscript, source);
	}

	@Override
	public Javascript_Variable newVariable(String name)
	{
		return Javascript_Variable.newVariable(name);
	}

	@Override
	public Javascript_Expression newClassCreation(TS_Type type,
			ArrayList<Javascript_Expression> args, AbstractToken source)
	{
		return Javascript_ClassCreationExpression.generateCreation(type, args, source);
	}

	@Override
	public Javascript_Expression newMethodInvocation(Javascript_Variable var,
			ArrayList<Javascript_Expression> args, ArrayList<TypeEnum> types, AbstractToken source)
	{
		return Javascript_FunctionCall.generateInvocation(var, args, types, source);
	}

	@Override
	public Javascript_Expression newCurrentDatetime()
	{
		throw new RuntimeException("Need to implement");
	}

	// ================ Functions ================

	@Override
	public Javascript_Expression newLengthFunction(Javascript_Expression expr, AbstractToken source)
	{
		return Javascript_Subfield.generateProperty(expr, "length", source);
	}

	@Override
	public Javascript_Expression newTrimFunction(Javascript_Expression expr, AbstractToken source)
	{
		return Javascript_Subfield.generateMethodCall(expr, "trim", new ArrayList<Javascript_Expression>(), source);
	}

	@Override
	public Javascript_Expression newStringFunction(TypeEnum type, Javascript_Expression expr, AbstractToken source)
	{
		return Javascript_StringFunction.generateString(type, expr, source);
	}

	@Override
	public Javascript_Expression newIntegerFunction(Javascript_Expression expr, AbstractToken source)
	{
		ArrayList<Javascript_Expression> args = new ArrayList<Javascript_Expression>();
		args.add(expr);
		return newMethodInvocation(Javascript_Variable.newWrittenVariable("parseInt"), args, null, source);
	}

	@Override
	public Javascript_Expression newSubstringFunction(Javascript_Expression expr, Javascript_Expression sc,
			SubstringSCEnum whichSC, SubstringECEnum whichEC, Javascript_Expression ecOrnc,
			boolean ncMightBeTooBig, AbstractToken source)
	{
		// substring() stops at the end of the string by itself, so ncMightBeTooBig needs nothing
		Oper2Types types = new Oper2Types(TypeEnum.INTEGER, TypeEnum.INTEGER);
		Javascript_Expression one = newNumberExpression("1", null);
		Javascript_Expression scExpr = sc;
		if (whichSC == SubstringSCEnum.FIRST_CHAR_IS_ONE)
		{
			scExpr = newAdditiveExpression(types, sc, AdditiveEnum.MINUS, one, source);
		}

		Javascript_Expression ecExpr = null;
		switch (whichEC)
		{
		case GIVEN_EC:
			if (ecOrnc != null)
			{
				ecExpr = (whichSC == SubstringSCEnum.FIRST_CHAR_IS_ZERO)
						? newAdditiveExpression(types, ecOrnc, AdditiveEnum.PLUS, one, source)
						: ecOrnc;
			}
			break;
		case GIVEN_EC_PLUS_ONE:
			ecExpr = ecOrnc;
			break;
		case GIVEN_NC:
			ecExpr = newAdditiveExpression(types, scExpr, AdditiveEnum.PLUS, ecOrnc, source);
			break;
		case JUST_ONE:
			ecExpr = newAdditiveExpression(types, scExpr, AdditiveEnum.PLUS, one, source);
			break;
		case TO_END:
			ecExpr = null;
			break;
		}

		ArrayList<Javascript_Expression> args = new ArrayList<Javascript_Expression>();
		args.add(scExpr);
		if (ecExpr != null)
		{
			args.add(ecExpr);
		}
		return Javascript_Subfield.generateMethodCall(expr, "substring", args, source);
	}

	@Override
	public AbstractExpression newEndsWithFunction(Javascript_Expression expr, Javascript_Expression patt,
			AbstractToken source)
	{
		ArrayList<Javascript_Expression> args = new ArrayList<Javascript_Expression>();
		args.add(patt);
		return Javascript_Subfield.generateMethodCall(expr, "endsWith", args, source);
	}

	@Override
	public Javascript_Expression newStartsWithFunction(Javascript_Expression expr, Javascript_Expression patt,
			Javascript_Expression sc, SubstringSCEnum whichSC, AbstractToken source)
	{
		ArrayList<Javascript_Expression> args = new ArrayList<Javascript_Expression>();
		args.add(patt);
		if (sc != null)
		{
			args.add(zeroBased(sc, whichSC, source));
		}
		return Javascript_Subfield.generateMethodCall(expr, "startsWith", args, source);
	}

	@Override
	public Javascript_Expression newIndexOfFunction(Javascript_Variable string, Javascript_Expression patt,
			Javascript_Expression sc, SubstringSCEnum whichSC, AbstractToken source)
	{
		ArrayList<Javascript_Expression> args = new ArrayList<Javascript_Expression>();
		args.add(patt);
		if (sc != null)
		{
			args.add(zeroBased(sc, whichSC, source));
		}
		Javascript_Expression strExpr = wrapExpression(Javascript_VariableExpression.generateVariable(string, source));
		return Javascript_Subfield.generateMethodCall(strExpr, "indexOf", args, source);
	}

	private Javascript_Expression zeroBased(Javascript_Expression sc, SubstringSCEnum whichSC, AbstractToken source)
	{
		if (whichSC != SubstringSCEnum.FIRST_CHAR_IS_ONE) return sc;
		Oper2Types types = new Oper2Types(TypeEnum.INTEGER, TypeEnum.INTEGER);
		return newAdditiveExpression(types, sc, AdditiveEnum.MINUS, newNumberExpression("1", null), source);
	}

	@Override
	public Javascript_Expression newFormatNumber(Javascript_Expression expr, int length,
			AbstractToken source)
	{
		// String(n).padStart(length), as "%5d" does
		Javascript_Expression str = newStringFunction(TypeEnum.INTEGER, expr, source);
		ArrayList<Javascript_Expression> args = new ArrayList<Javascript_Expression>();
		args.add(newNumberExpression(Integer.toString(length), null));
		return Javascript_Subfield.generateMethodCall(str, "padStart", args, source);
	}

	@Override
	public AbstractExpression newFormatDecimal2(Javascript_Expression expr, int width, int decimals,
			AbstractToken source)
	{
		// n.toFixed(decimals).padStart(width), as "%8.2f" does
		Javascript_Expression fixed = newFormatDecimal(expr, decimals, source);
		ArrayList<Javascript_Expression> args = new ArrayList<Javascript_Expression>();
		args.add(newNumberExpression(Integer.toString(width), null));
		return Javascript_Subfield.generateMethodCall(fixed, "padStart", args, source);
	}

	@Override
	public Javascript_Expression newFormatDecimal(Javascript_Expression expr, int decimals,
			AbstractToken source)
	{
		// n.toFixed(decimals), as "%.2f" does
		ArrayList<Javascript_Expression> args = new ArrayList<Javascript_Expression>();
		args.add(newNumberExpression(Integer.toString(decimals), null));
		return Javascript_Subfield.generateMethodCall(expr, "toFixed", args, source);
	}

	// ================ Terminals ================

	@Override
	public Javascript_Number newNumber(String value, AbstractToken source)
	{
		return Javascript_Number.generateNumber(value, source);
	}

	@Override
	public Javascript_HexNumber newHexNumber(String value, AbstractToken source)
	{
		return Javascript_HexNumber.generateHexNumber(value, source);
	}

	@Override
	public Javascript_Literal newLiteral(String value, AbstractToken source)
	{
		return Javascript_Literal.generateLiteral(value, source);
	}

	@Override
	public Javascript_Literal newCharLiteral(String value, AbstractToken source)
	{
		// TypeScript has no characters: a character is a string of one
		return Javascript_Literal.generateCharLiteral(value, source);
	}

	// ================ ModernGenerator ================

	@Override
	public Javascript_Expression newConditionalExpression(Javascript_Expression cond, Javascript_Expression whenTrue,
			Javascript_Expression whenFalse, AbstractToken source)
	{
		return Javascript_TrueFalseExpression.generateConditional(cond, whenTrue, whenFalse, source);
	}

	@Override
	public Javascript_Expression newClosure(ArrayList<String> names, ArrayList<TS_Type> types,
			ArrayList<Javascript_Statement> body, Javascript_Expression exprBody, boolean escapes, AbstractToken source)
	{
		return Javascript_LambdaFunction.generateLambda(names, types, body, exprBody, source);
	}

	@Override
	public Javascript_Statement newFunctionValueDeclaration(String name, Javascript_Expression initial, AbstractToken source)
	{
		return newInferredDeclaration(name, initial, source);
	}

	@Override
	public TS_Type newFunctionType(ArrayList<TS_Type> params, TS_Type returns, AbstractToken source)
	{
		return TS_Type.newFunctionType(params, returns);
	}

	// A named function and a closure have the same type here
	@Override
	public TS_Type newFunctionPointerType(ArrayList<TS_Type> params, TS_Type returns, AbstractToken source)
	{
		return TS_Type.newFunctionType(params, returns);
	}

	@Override
	public Javascript_Expression newFunctionReference(String name, ArrayList<TS_Type> params, TS_Type returns,
			AbstractToken source)
	{
		return newVariableExpression(name, SubscriptEnum.FIRST_IS_ZERO, null, source);
	}

	// funcs[k](x): the call goes where a function's name would
	@Override
	public Javascript_Expression newFunctionValueCall(Javascript_Expression function, String methodName,
			ArrayList<Javascript_Expression> args, AbstractToken source)
	{
		if (!(function.getWhich() instanceof Javascript_VariableExpression))
		{
			throw new RuntimeException("The TypeScript_Generator has no word for a call through " + function + " yet");
		}
		Javascript_Variable var = ((Javascript_VariableExpression) function.getWhich()).variable;
		return Javascript_FunctionCall.generateInvocation(var, args, null, source);
	}

	@Override
	public Javascript_Statement newInferredDeclaration(String name, Javascript_Expression initial, AbstractToken source)
	{
		return newDataDeclaration(StaticEnum.NONE, name, null, null, initial, source);
	}

	@Override
	public Javascript_Statement newForEachStatement(ArrayList<String> names, Javascript_Expression collection,
			ArrayList<Javascript_Statement> actions, AbstractToken source)
	{
		return Javascript_ForEachStatement.generateForOf(names, collection, actions, source);
	}

	// Every array is held by reference here, and can be walked again
	@Override
	public Javascript_Statement newForEachElementStatement(ArrayList<String> names, Javascript_Expression collection,
			ArrayList<Javascript_Statement> actions, AbstractToken source)
	{
		return Javascript_ForEachStatement.generateForOf(names, collection, actions, source);
	}

	@Override
	public TS_Type newTupleType(ArrayList<TS_Type> elements, AbstractToken source)
	{
		return TS_Type.newTupleType(elements);
	}

	@Override
	public Javascript_Expression newTupleExpression(ArrayList<Javascript_Expression> elements, AbstractToken source)
	{
		return Javascript_SimpleArray.generateArray(new ArrayList<AbstractExpression>(elements), source);
	}

	// [[a, b], [c, d]] as const: without the 'as const' each row is an array of one mixed type, not a tuple
	@Override
	public Javascript_Expression newTupleArray(ArrayList<ArrayList<Javascript_Expression>> rows, AbstractToken source)
	{
		ArrayList<AbstractExpression> tuples = new ArrayList<AbstractExpression>();
		for (ArrayList<Javascript_Expression> row : rows)
		{
			tuples.add(newTupleExpression(row, source));
		}
		Javascript_Expression array = Javascript_SimpleArray.generateArray(tuples, source);
		return Javascript_AsExpression.generateAs(array, TS_Type.newPrimitiveType("const"), source);
	}

	@Override
	public TS_Type newArrayType(TS_Type elementType, AbstractToken source)
	{
		return TS_Type.newArrayType(elementType);
	}

	@Override
	public Javascript_Expression newArrayLength(Javascript_Expression expr, AbstractToken source)
	{
		return newLengthFunction(expr, source);
	}

	@Override
	public Javascript_Expression newArrayElement(String name, Javascript_Expression index, AbstractToken source)
	{
		return newVariableExpression(name, SubscriptEnum.FIRST_IS_ZERO, index, source);
	}

	@Override
	public Javascript_Expression newStripFunction(Javascript_Expression expr, boolean leading, boolean trailing,
			AbstractToken source)
	{
		String which = leading ? (trailing ? "trim" : "trimStart") : "trimEnd";
		return Javascript_Subfield.generateMethodCall(expr, which, new ArrayList<Javascript_Expression>(), source);
	}

	@Override
	public Javascript_Expression newTrimEndFunction(Javascript_Expression expr, AbstractToken source)
	{
		return newStripFunction(expr, false, true, source);
	}

	// text.replace(new RegExp("[ .]+$"), ""): trimEnd takes no characters in TypeScript
	@Override
	public Javascript_Expression newTrimSideFunction(Javascript_Expression expr, boolean atStart, String chars,
			AbstractToken source)
	{
		if (chars == null) return newStripFunction(expr, atStart, !atStart, source);
		StringBuilder set = new StringBuilder("[");
		for (char ch : chars.toCharArray())
		{
			if (ch < ' ' || ch == '"')
			{
				throw new RuntimeException("The TypeScript_Generator has no word for trimming the character " + (int) ch + " yet");
			}
			// Twice: once for the string literal, once for the pattern
			if (ch == '\\' || ch == ']' || ch == '^' || ch == '-') set.append("\\\\");
			set.append(ch == '\\' ? "\\\\" : String.valueOf(ch));
		}
		set.append("]+");
		String pattern = atStart ? "^" + set : set + "$";
		ArrayList<Javascript_Expression> patternArgs = new ArrayList<Javascript_Expression>();
		patternArgs.add(newLiteralExpression(pattern, source));
		ArrayList<Javascript_Expression> args = new ArrayList<Javascript_Expression>();
		args.add(newClassCreation(TS_Type.newIdentifierType("RegExp"), patternArgs, source));
		args.add(newLiteralExpression("", source));
		return Javascript_Subfield.generateMethodCall(expr, "replace", args, source);
	}

	@Override
	public Javascript_Expression newIsIntegerFunction(Javascript_Expression expr, AbstractToken source)
	{
		ArrayList<Javascript_Expression> args = new ArrayList<Javascript_Expression>();
		args.add(expr);
		return Javascript_FunctionCall.generateInvocation(Javascript_Variable.newWrittenVariable("Number.isInteger"), args, null, source);
	}

	// Strings compare by char code with < and >, as C#'s ordinal comparison does
	@Override
	public Javascript_Expression newCompareOrdinal(Javascript_Expression strA, Javascript_Expression indexA,
			Javascript_Expression strB, Javascript_Expression indexB, Javascript_Expression length, AbstractToken source)
	{
		Oper2Types strings = new Oper2Types(TypeEnum.STRING, TypeEnum.STRING);
		Javascript_Expression partA = piece(strA, indexA, length, source);
		Javascript_Expression partB = piece(strB, indexB, length, source);
		Javascript_Expression greater = newConditionalExpression(
				newRelationalExpression(strings, partA, RelationalEnum.GREATER_THAN, partB, source),
				newNumberExpression("1", source), newNumberExpression("0", source), source);
		return newParenthesizedExpression(newConditionalExpression(
				newRelationalExpression(strings, partA, RelationalEnum.LESS_THAN, partB, source),
				newNumberExpression("-1", source), newParenthesizedExpression(greater, source), source), source);
	}

	// text.substr has the right shape but is deprecated: text.slice(from).slice(0, length)
	private Javascript_Expression piece(Javascript_Expression text, Javascript_Expression from,
			Javascript_Expression length, AbstractToken source)
	{
		ArrayList<Javascript_Expression> start = new ArrayList<Javascript_Expression>();
		start.add(from);
		ArrayList<Javascript_Expression> range = new ArrayList<Javascript_Expression>();
		range.add(newNumberExpression("0", source));
		range.add(length);
		return Javascript_Subfield.generateMethodCall(
				Javascript_Subfield.generateMethodCall(text, "slice", start, source), "slice", range, source);
	}

	// ================ Collections, classes and exceptions (Dec 2026) ================

	private ArrayList<AbstractToken> _classes = new ArrayList<AbstractToken>();
	private Javascript_Class _currentClass = null;
	private boolean _constructing = false;
	private final java.util.IdentityHashMap<Javascript_Statement, String> _ownFieldSets = new java.util.IdentityHashMap<Javascript_Statement, String>(); // this.name = value
	private final HashSet<String> _setByConstructor = new HashSet<String>();
	private boolean _haveCompareNumbers = false;
	private final SupportLibrary _library = TS_Support.newLibrary();
	private final StringBuilder _globals = new StringBuilder();

	private static ArrayList<Javascript_Expression> args(Javascript_Expression... exprs)
	{
		return new ArrayList<Javascript_Expression>(java.util.Arrays.asList(exprs));
	}

	/** A name of our own or of the language, as it is */
	private static Javascript_Expression ours(String text)
	{
		return wrapExpression(Javascript_VariableExpression.generateVariable(Javascript_Variable.newWrittenVariable(text), null));
	}

	private static Javascript_Expression name(String text)
	{
		return wrapExpression(Javascript_VariableExpression.generateVariable(Javascript_Variable.newVariable(text), null));
	}

	private Javascript_Expression call(String function, AbstractToken source, Javascript_Expression... exprs)
	{
		return newMethodInvocation(Javascript_Variable.newWrittenVariable(function), args(exprs), null, source);
	}

	private static Javascript_Expression method(Javascript_Expression object, String method, AbstractToken source, Javascript_Expression... exprs)
	{
		return Javascript_Subfield.generateMethodCall(object, method, args(exprs), source);
	}

	private Javascript_Statement assign(Javascript_Expression target, Javascript_Expression value, AbstractToken source)
	{
		return newExpressionStatement(Javascript_AssignmentExpression.generateAssignment(target, value, source), source);
	}

	@Override
	public TS_Type newShapeType(Shape shape, AbstractToken source)
	{
		switch (shape.kind)
		{
		case BOOLEAN:
			return TS_Type.newPrimitiveType("boolean");
		case INTEGER:
		case DOUBLE:
			return TS_Type.newPrimitiveType("number");
		case STRING:
			return TS_Type.newPrimitiveType("string");
		case LIST:
			return TS_Type.newArrayType(newShapeType(shape.element, source));
		case MAP:
		case SORTEDMAP:
			if (shape.key.kind == ShapeCell.Kind.TUPLE) throw new RuntimeException("A TypeScript Map cannot find a key that is a tuple, at " + source);
			return TS_Type.newMapType(newShapeType(shape.key, source), newShapeType(shape.element, source));
		case OBJECT:
			return TS_Type.newIdentifierType(shape.className);
		case LONG:
			return TS_Type.newPrimitiveType("number"); // Exact up to 2 to the 53rd
		case NULLABLE:
			return TS_Type.newNullableType(newShapeType(shape.element, source));
		case TUPLE:
			ArrayList<TS_Type> parts = new ArrayList<TS_Type>();
			for (Shape part : shape.parts) parts.add(newShapeType(part, source));
			return TS_Type.newTupleType(parts);
		default:
			throw new RuntimeException("The TypeScript_Generator cannot write the type " + shape + " at " + source);
		}
	}

	@Override
	public Javascript_Expression newShared(Javascript_Expression value, AbstractToken source)
	{
		return value; // Arrays, maps and objects are shared already
	}

	@Override
	public Javascript_Expression newList(TS_Type element, ArrayList<Javascript_Expression> values, AbstractToken source)
	{
		return Javascript_SimpleArray.generateArray(new ArrayList<AbstractExpression>(values), source);
	}

	@Override
	public Javascript_Expression newListSize(Javascript_Expression list, AbstractToken source)
	{
		return Javascript_Subfield.generateProperty(list, "length", source);
	}

	@Override
	public Javascript_Expression newListGet(Javascript_Expression list, Javascript_Expression index, AbstractToken source)
	{
		return Javascript_SubscriptExpression.generateSubscript(list, index, source);
	}

	@Override
	public Javascript_Statement newListSet(Javascript_Expression list, Javascript_Expression index, Javascript_Expression value, AbstractToken source)
	{
		return assign(newListGet(list, index, source), value, source);
	}

	@Override
	public Javascript_Statement newListAdd(Javascript_Expression list, Javascript_Expression value, AbstractToken source)
	{
		return newExpressionStatement(method(list, "push", source, value), source);
	}

	@Override
	public Javascript_Expression newListRemoveAt(Javascript_Expression list, Javascript_Expression index, AbstractToken source)
	{
		return newListGet(method(list, "splice", source, index, newNumberExpression("1", source)), newNumberExpression("0", source), source);
	}

	@Override
	public Javascript_Expression newListContains(Javascript_Expression list, Javascript_Expression value, AbstractToken source)
	{
		return method(list, "includes", source, value);
	}

	@Override
	public Javascript_Expression newListSorted(Javascript_Expression list, Shape element, AbstractToken source)
	{
		Javascript_Expression copy = call("Array.from", source, list);
		switch (element.kind)
		{
		case STRING:
			return method(copy, "sort", source);
		case INTEGER:
		case DOUBLE:
			// sort() by itself compares numbers as text
			if (!_haveCompareNumbers)
			{
				_haveCompareNumbers = true;
				Javascript_Function compare = new Javascript_Function();
				compare.newTypeScriptFunction(TS_Type.newPrimitiveType("number"), "compareNumbers");
				compare.addFunctionParameter(TS_Type.newPrimitiveType("number"), "a");
				compare.addFunctionParameter(TS_Type.newPrimitiveType("number"), "b");
				compare.addStatement(newReturnStatement(newAdditiveExpression(null, name("a"), AdditiveEnum.MINUS, name("b"), source), source));
				_allFunctions.add(compare);
			}
			return method(copy, "sort", source, ours("compareNumbers"));
		case LONG:
		case BOOLEAN:
		case TUPLE:
			_library.need("CompareKeys");
			return method(copy, "sort", source, ours("compareKeys"));
		default:
			throw new RuntimeException("The TypeScript_Generator cannot sort a list of " + element + " yet");
		}
	}

	@Override
	public Javascript_Expression newListReversed(Javascript_Expression list, AbstractToken source)
	{
		return method(call("Array.from", source, list), "reverse", source);
	}

	@Override
	public Javascript_Expression newListSlice(Javascript_Expression list, Javascript_Expression first, Javascript_Expression limit, AbstractToken source)
	{
		return limit == null ? method(list, "slice", source, first) : method(list, "slice", source, first, limit);
	}

	@Override
	public Javascript_Expression newListJoin(Javascript_Expression list, Javascript_Expression separator, AbstractToken source)
	{
		return method(list, "join", source, separator);
	}

	@Override
	public Javascript_Expression newSplit(Javascript_Expression string, Javascript_Expression separator, AbstractToken source)
	{
		if (separator != null) return method(string, "split", source, separator);
		// Runs of anything but white space; null when there are none
		Javascript_Expression pattern = call("RegExp", source, newLiteralExpression("[^ \\t\\r\\n]+", source), newLiteralExpression("g", source));
		return Javascript_NullishExpression.generateNullish(method(string, "match", source, pattern),
				newList(null, new ArrayList<Javascript_Expression>(), source), source);
	}

	@Override
	public Javascript_Statement newForEachInList(String name, Javascript_Expression list, ArrayList<Javascript_Statement> body, AbstractToken source)
	{
		return Javascript_ForEachStatement.generateForOf(new ArrayList<String>(java.util.Arrays.asList(name)), list, body, source);
	}

	@Override
	public Javascript_Expression newMap(TS_Type key, TS_Type value, MapOrder order, AbstractToken source)
	{
		return Javascript_ClassCreationExpression.generateCreation(TS_Type.newMapType(key, value), args(), source);
	}

	@Override
	public Javascript_Expression newMapSize(Javascript_Expression map, AbstractToken source)
	{
		return Javascript_Subfield.generateProperty(map, "size", source);
	}

	@Override
	public Javascript_Expression newMapGet(Javascript_Expression map, Javascript_Expression key, AbstractToken source)
	{
		return Javascript_NonNullExpression.generateNonNull(method(map, "get", source, key), source);
	}

	@Override
	public Javascript_Expression newMapGetOrDefault(Javascript_Expression map, Javascript_Expression key, Javascript_Expression otherwise, AbstractToken source)
	{
		return Javascript_NullishExpression.generateNullish(method(map, "get", source, key), otherwise, source);
	}

	@Override
	public Javascript_Statement newMapPut(Javascript_Expression map, Javascript_Expression key, Javascript_Expression value, AbstractToken source)
	{
		return newExpressionStatement(method(map, "set", source, key, value), source);
	}

	@Override
	public Javascript_Expression newMapContains(Javascript_Expression map, Javascript_Expression key, AbstractToken source)
	{
		return method(map, "has", source, key);
	}

	@Override
	public Javascript_Statement newMapRemove(Javascript_Expression map, Javascript_Expression key, AbstractToken source)
	{
		return newExpressionStatement(method(map, "delete", source, key), source);
	}

	/** The entries in an order that is not the map's own */
	private Javascript_Expression entries(Javascript_Expression map, MapOrder order, AbstractToken source)
	{
		if (order == MapOrder.INSERTION) return call("Array.from", source, method(map, "entries", source));
		_library.need(order == MapOrder.SORTED ? "SortedEntries" : "JavaOrder");
		return call(order == MapOrder.SORTED ? "sortedEntries" : "javaEntries", source, map);
	}

	// sortedEntries(map).map((entry) => entry[0])
	private Javascript_Expression column(Javascript_Expression map, MapOrder order, String which, AbstractToken source)
	{
		Javascript_Expression one = newListGet(name("entry"), newNumberExpression(which, source), source);
		return method(entries(map, order, source), "map", source,
				Javascript_LambdaFunction.generateLambda(new ArrayList<String>(java.util.Arrays.asList("entry")), null, null, one, source));
	}

	@Override
	public Javascript_Expression newMapKeys(Javascript_Expression map, MapOrder order, AbstractToken source)
	{
		if (order != MapOrder.INSERTION) return column(map, order, "0", source);
		return call("Array.from", source, method(map, "keys", source));
	}

	@Override
	public Javascript_Expression newMapValues(Javascript_Expression map, MapOrder order, AbstractToken source)
	{
		if (order != MapOrder.INSERTION) return column(map, order, "1", source);
		return call("Array.from", source, method(map, "values", source));
	}

	@Override
	public Javascript_Statement newForEachInMap(String key, String value, Javascript_Expression map, MapOrder order, ArrayList<Javascript_Statement> body, AbstractToken source)
	{
		return Javascript_ForEachStatement.generateForOf(new ArrayList<String>(java.util.Arrays.asList(key, value)), entries(map, order, source), body, source);
	}

	@Override
	public void addClass(String name, String base, AbstractToken source)
	{
		_currentClass = Javascript_Class.generateClass(name, base, source);
		_classes.add(_currentClass);
	}

	@Override
	public void addField(String name, TS_Type type, AbstractToken source)
	{
		_currentClass.generateField(name, type);
	}

	@Override
	public void addConstructor(AbstractToken source)
	{
		addMethod(TS_Type.newPrimitiveType("void"), "constructor", source);
		_constructing = true;
	}

	@Override
	public void doneClass()
	{
		_currentClass.generateAssignedLater(_setByConstructor);
		_setByConstructor.clear();
		_currentClass = null;
	}

	@Override
	public Javascript_Expression newObject(String className, ArrayList<Javascript_Expression> args, AbstractToken source)
	{
		return Javascript_ClassCreationExpression.generateCreation(TS_Type.newIdentifierType(className), args, source);
	}

	@Override
	public Javascript_Expression newThis(AbstractToken source)
	{
		return Javascript_BuiltInVar.generateBuiltIn(BuiltInEnum.SELF, source);
	}

	@Override
	public Javascript_Expression newFieldGet(Javascript_Expression object, String field, AbstractToken source)
	{
		return Javascript_Subfield.generateProperty(object, field, source);
	}

	@Override
	public Javascript_Statement newFieldSet(Javascript_Expression object, String field, Javascript_Expression value, AbstractToken source)
	{
		Javascript_Statement set = assign(newFieldGet(object, field, source), value, source);
		if (object.getWhich() instanceof Javascript_BuiltInVar) _ownFieldSets.put(set, field);
		return set;
	}

	@Override
	public Javascript_Expression newMethodCall(Javascript_Expression object, String method, ArrayList<Javascript_Expression> args, AbstractToken source)
	{
		return Javascript_Subfield.generateMethodCall(object, method, args, source);
	}

	@Override
	public Javascript_Statement newSuperConstructor(ArrayList<Javascript_Expression> args, AbstractToken source)
	{
		return newExpressionStatement(newMethodInvocation(Javascript_Variable.newWrittenVariable("super"), args, null, source), source);
	}

	@Override
	public Javascript_Expression newSuperCall(String method, ArrayList<Javascript_Expression> args, AbstractToken source)
	{
		return Javascript_Subfield.generateMethodCall(Javascript_BuiltInVar.generateBuiltIn(BuiltInEnum.SUPER, source), method, args, source);
	}

	@Override
	public void setThrowing(java.util.Set<String> names)
	{
		// Any TypeScript function may throw
	}

	private void needThrown()
	{
		_library.need("Thrown");
	}

	@Override
	public Javascript_Statement newThrow(String kind, Javascript_Expression message, AbstractToken source)
	{
		needThrown();
		return Javascript_ThrowStatement.generateThrow(newObject("Thrown", args(newLiteralExpression(kind, source), message), source), source);
	}

	@Override
	public Javascript_Statement newTry(ArrayList<Javascript_Statement> body, ArrayList<Catch<Javascript_Statement>> catches,
			ArrayList<Javascript_Statement> finallyBody, AbstractToken source)
	{
		Javascript_Statement last = finallyBody == null ? null : newBlockStatement(finallyBody, source);
		if (catches.isEmpty()) return Javascript_TryStatement.generateTry(body, null, null, last, source);
		needThrown();

		// Built from the last catch back: what none of them takes is thrown again
		String caught = "thrown";
		for (Catch<Javascript_Statement> one : catches)
		{
			if (one.name != null) caught = one.name;
		}
		Javascript_Statement handler = Javascript_ThrowStatement.generateThrow(name(caught), source);
		for (int i = catches.size() - 1; i >= 0; i--)
		{
			Catch<Javascript_Statement> one = catches.get(i);
			if (one.name != null && !one.name.equals(caught)) throw new RuntimeException("The TypeScript_Generator needs one name for all the catches of a try");
			Javascript_Expression matches = Javascript_InstanceOfExpression.generateInstanceOf(name(caught), "Thrown", source);
			Javascript_Expression kinds = null;
			for (String kind : one.kinds)
			{
				Javascript_Expression same = newRelationalExpression(null, Javascript_Subfield.generateProperty(name(caught), "kind", source),
						RelationalEnum.EQUALS, newLiteralExpression(kind, source), source);
				kinds = kinds == null ? same : newLogicalOrExpression(kinds, LogicalOrEnum.OR, same, source);
			}
			if (kinds != null)
			{
				if (one.kinds.size() > 1) kinds = newParenthesizedExpression(kinds, source);
				matches = newLogicalAndExpression(matches, kinds, source);
			}
			ArrayList<Javascript_Statement> otherwise = new ArrayList<Javascript_Statement>(java.util.Arrays.asList(handler));
			handler = newIfStatement(matches, one.body, otherwise, source);
		}
		ArrayList<Javascript_Statement> block = new ArrayList<Javascript_Statement>(java.util.Arrays.asList(handler));
		return Javascript_TryStatement.generateTry(body, caught, newBlockStatement(block, source), last, source);
	}

	@Override
	public Javascript_Expression newExceptionMessage(String name, AbstractToken source)
	{
		return Javascript_Subfield.generateProperty(name(name), "message", source);
	}

	// ================ The second set of words (Dec 2026) ================

	private Javascript_Expression support(Operation operation, ArrayList<Javascript_Expression> args, AbstractToken source)
	{
		_library.need(operation.name());
		StringBuilder function = new StringBuilder(); // TEXT_CHAR_AT: textCharAt
		for (String word : operation.name().toLowerCase().split("_"))
		{
			function.append(function.length() == 0 ? word : Character.toUpperCase(word.charAt(0)) + word.substring(1));
		}
		return newMethodInvocation(Javascript_Variable.newWrittenVariable(function.toString()), args, null, source);
	}

	/** a op b, in parentheses */
	private Javascript_Expression arithmetic(Javascript_Expression left, MultiplicativeEnum op, Javascript_Expression right, AbstractToken source)
	{
		return newParenthesizedExpression(newMultiplicativeExpression(
				Javascript_Parenthesized_Expression.generateParenthesesIfNeeded(left, source), op,
				Javascript_Parenthesized_Expression.generateParenthesesIfNeeded(right, source), source), source);
	}

	// Without the minus sign JavaScript gives a zero that came from a negative number
	private Javascript_Expression whole(Javascript_Expression value, AbstractToken source)
	{
		_library.need("Whole");
		return call("whole", source, value);
	}

	private Javascript_Expression matches(String pattern, Javascript_Expression text, AbstractToken source)
	{
		return method(call("RegExp", source, newLiteralExpression(pattern, source), newLiteralExpression("u", source)), "test", source, text);
	}

	@Override
	public Javascript_Expression newOperation(Operation op, ArrayList<Javascript_Expression> args, AbstractToken source)
	{
		if (args.size() != op.arity) throw new RuntimeException(op + " takes " + op.arity + " arguments, not " + args.size());
		Javascript_Expression a = args.isEmpty() ? null : args.get(0);
		Javascript_Expression b = args.size() > 1 ? args.get(1) : null;
		Javascript_Expression c = args.size() > 2 ? args.get(2) : null;
		switch (op)
		{
		case TEXT_LENGTH: return newListSize(a, source);
		case TEXT_UPPER: return method(a, "toUpperCase", source);
		case TEXT_LOWER: return method(a, "toLowerCase", source);
		case TEXT_CONTAINS: return method(a, "includes", source, b);
		case TEXT_STARTS: return method(a, "startsWith", source, b);
		case TEXT_ENDS: return method(a, "endsWith", source, b);
		case TEXT_CHARS: return call("Array.from", source, a);
		case TEXT_REPEAT: return method(a, "repeat", source, call("Math.max", source, b, newNumberExpression("0", source)));
		case TEXT_PAD_START: return method(a, "padStart", source, b, c);
		case TEXT_PAD_END: return method(a, "padEnd", source, b, c);
		case TEXT_REPLACE_ALL: return method(method(a, "split", source, b), "join", source, c);
		case TEXT_INDEX_OF: return method(a, "indexOf", source, b, c);
		case TEXT_LAST_INDEX_OF: return method(a, "lastIndexOf", source, b);
		case TEXT_TRIM: return method(a, "trim", source);
		case TEXT_TRIM_START: return method(a, "trimStart", source);
		case TEXT_TRIM_END: return method(a, "trimEnd", source);
		case TEXT_REVERSED: return method(method(call("Array.from", source, a), "reverse", source), "join", source, newLiteralExpression("", source));
		case TEXT_CHAR_CODE: return Javascript_NonNullExpression.generateNonNull(method(a, "codePointAt", source, newNumberExpression("0", source)), source);
		case TEXT_IS_DIGITS: return matches("^[0-9]+$", a, source);
		case TEXT_IS_LETTERS: return matches("^\\p{L}+$", a, source);
		case TEXT_IS_SPACE: return matches("^\\s+$", a, source);
		case TEXT_IS_UPPER: return matches("^\\P{Ll}*\\p{Lu}\\P{Ll}*$", a, source);
		case TEXT_IS_LOWER: return matches("^\\P{Lu}*\\p{Ll}\\P{Lu}*$", a, source);
		case DOUBLE_TEXT_JAVASCRIPT: return call("String", source, a);
		case SQRT: case EXP: case LOG: case LOG10: case LOG2: case SIN: case COS: case TAN: case ASIN: case ACOS: case ATAN: case FLOOR: case ABS:
			return call("Math." + op.name().toLowerCase(), source, a);
		case CEILING: return call("Math.ceil", source, a);
		case TRUNCATE: return call("Math.trunc", source, a);
		case POW: case ATAN2: case HYPOT: case MIN: case MAX:
			return call("Math." + op.name().toLowerCase(), source, a, b);
		case CLOCK_SECONDS: return arithmetic(call("Date.now", source), MultiplicativeEnum.DIVIDE_NO_TRUNCATE, newNumberExpression("1000", source), source);
		case INTEGER_POW: return call("Math.pow", source, a, b);
		case INTEGER_ABS: return call("Math.abs", source, a);
		case INTEGER_MIN: return call("Math.min", source, a, b);
		case INTEGER_MAX: return call("Math.max", source, a, b);
		case DIVIDE: return arithmetic(a, MultiplicativeEnum.DIVIDE_NO_TRUNCATE, b, source);
		case REMAINDER: return arithmetic(a, MultiplicativeEnum.REMAINDER, b, source);
		case INTEGER_REMAINDER: return whole(arithmetic(a, MultiplicativeEnum.REMAINDER, b, source), source);
		case INTEGER_DIVIDE: return whole(call("Math.trunc", source, arithmetic(a, MultiplicativeEnum.DIVIDE_NO_TRUNCATE, b, source)), source);
		case FLOOR_DIVIDE: return whole(call("Math.floor", source, arithmetic(a, MultiplicativeEnum.DIVIDE_NO_TRUNCATE, b, source)), source);
		case WRAP_ADD: return bits(newAdditiveExpression(null, a, AdditiveEnum.PLUS, Javascript_Parenthesized_Expression.generateParenthesesIfNeeded(b, source), source), source);
		case WRAP_SUBTRACT: return bits(newAdditiveExpression(null, a, AdditiveEnum.MINUS, Javascript_Parenthesized_Expression.generateParenthesesIfNeeded(b, source), source), source);
		case WRAP_MULTIPLY: return call("Math.imul", source, a, b);
		case LONG_TO_INTEGER: return bits(a, source);
		case INTEGER_TO_DOUBLE: case INTEGER_TO_LONG: return a;
		case DOUBLE_TO_INTEGER: case DOUBLE_TO_LONG: return whole(call("Math.trunc", source, a), source);
		case LIST_INSERT: return method(a, "splice", source, b, newNumberExpression("0", source), c);
		case LIST_CLEAR: return method(a, "splice", source, newNumberExpression("0", source));
		case LIST_REVERSE: return method(a, "reverse", source);
		case LIST_INDEX_OF: return method(a, "indexOf", source, b);
		case LIST_COPY: return call("Array.from", source, a);
		case MAP_CLEAR: return method(a, "clear", source);
		case MAP_COPY:
			return Javascript_ClassCreationExpression.generateCreation(TS_Type.newIdentifierType("Map"), args(a), source);
		default:
			return support(op, args, source);
		}
	}

	// (value | 0): the low 32 bits, with their sign
	private Javascript_Expression bits(Javascript_Expression value, AbstractToken source)
	{
		return newParenthesizedExpression((Javascript_Expression) newBitwiseExpression(newParenthesizedExpression(value, source),
				BitwiseEnum.OR, newNumberExpression("0", source), source), source);
	}

	@Override
	public void setWideIntegers()
	{
		// A number here is exact up to 2 to the 53rd already
	}

	@Override
	public Javascript_Statement newContinueStatement(AbstractToken source)
	{
		return Javascript_ContinueStatement.generateContinue(source);
	}

	@Override
	public Javascript_Expression newBlockExpression(ArrayList<Javascript_Statement> stmts, Javascript_Expression value, AbstractToken source)
	{
		if (stmts.isEmpty()) return value;
		_library.need("Evaluate");
		ArrayList<Javascript_Statement> body = new ArrayList<Javascript_Statement>(stmts);
		body.add(newReturnStatement(value, source));
		return call("evaluate", source, Javascript_LambdaFunction.generateLambda(new ArrayList<String>(), null, body, null, source));
	}

	@Override
	public Javascript_Statement newUnreachable(String message, AbstractToken source)
	{
		return Javascript_ThrowStatement.generateThrow(newObject("Error", args(newLiteralExpression(message, source)), source), source);
	}

	@Override
	public Javascript_Expression newNull(TS_Type inner, AbstractToken source)
	{
		return ours("null");
	}

	@Override
	public Javascript_Expression newNullable(Javascript_Expression value, AbstractToken source)
	{
		return value;
	}

	@Override
	public Javascript_Expression newIsNull(Javascript_Expression nullable, AbstractToken source)
	{
		return newParenthesizedExpression(newRelationalExpression(null, nullable, RelationalEnum.EQUALS, ours("null"), source), source);
	}

	@Override
	public Javascript_Expression newNotNull(Javascript_Expression nullable, AbstractToken source)
	{
		return Javascript_NonNullExpression.generateNonNull(Javascript_Parenthesized_Expression.generateParenthesesIfNeeded(nullable, source), source);
	}

	@Override
	public Javascript_Expression newNullOrElse(Javascript_Expression nullable, Javascript_Expression otherwise, AbstractToken source)
	{
		return Javascript_NullishExpression.generateNullish(Javascript_Parenthesized_Expression.generateParenthesesIfNeeded(nullable, source), otherwise, source);
	}

	@Override
	public Javascript_Expression newMapFind(Javascript_Expression map, Javascript_Expression key, AbstractToken source)
	{
		return newNullOrElse(method(map, "get", source, key), ours("null"), source);
	}

	@Override
	public void addGlobal(String name, TS_Type type, AbstractToken source)
	{
		_globals.append("let " + Javascript_Variable.safeName(name) + "!: " + new com.eagle.io.EaglePrinter().writeToken(type).trim() + ";\n");
	}

	@Override
	public Javascript_Expression newGlobalGet(String name, AbstractToken source)
	{
		return name(name);
	}

	@Override
	public Javascript_Statement newGlobalSet(String name, Javascript_Expression value, AbstractToken source)
	{
		return assign(name(name), value, source);
	}

	@Override
	public Javascript_Statement newListSortByKey(Javascript_Expression list, String name, TS_Type element, Javascript_Expression key, boolean descending, AbstractToken source)
	{
		_library.need("SortByKey");
		Javascript_Expression by = Javascript_LambdaFunction.generateLambda(new ArrayList<String>(java.util.Arrays.asList(name)),
				new ArrayList<TS_Type>(java.util.Arrays.asList(element)), null, key, source);
		return newExpressionStatement(call("sortByKey", source, list, by, (Javascript_Expression) newLogicalExpression(descending, source)), source);
	}

	@Override
	public Javascript_Statement newListSortByOrder(Javascript_Expression list, String first, String second, TS_Type element, Javascript_Expression order, AbstractToken source)
	{
		Javascript_Expression by = Javascript_LambdaFunction.generateLambda(new ArrayList<String>(java.util.Arrays.asList(first, second)),
				new ArrayList<TS_Type>(java.util.Arrays.asList(element, element)), null, order, source);
		return newExpressionStatement(method(list, "sort", source, by), source);
	}

	@Override
	public Javascript_Expression newTuple(ArrayList<Javascript_Expression> values, AbstractToken source)
	{
		return newTupleExpression(values, source);
	}

	@Override
	public Javascript_Expression newTupleGet(Javascript_Expression tuple, int index, AbstractToken source)
	{
		return newListGet(tuple, newNumberExpression(Integer.toString(index), source), source);
	}

	@Override
	public Javascript_Statement newForEachTuple(ArrayList<String> names, Javascript_Expression list, ArrayList<Javascript_Statement> body, AbstractToken source)
	{
		return Javascript_ForEachStatement.generateForOf(names, list, body, source);
	}

	@Override
	public Javascript_Expression newIsInstance(Javascript_Expression object, String className, AbstractToken source)
	{
		return newParenthesizedExpression(Javascript_InstanceOfExpression.generateInstanceOf(
				Javascript_Parenthesized_Expression.generateParenthesesIfNeeded(object, source), className, source), source);
	}

	@Override
	public Javascript_Expression newDowncast(Javascript_Expression object, String className, AbstractToken source)
	{
		return newParenthesizedExpression(Javascript_AsExpression.generateAs(
				Javascript_Parenthesized_Expression.generateParenthesesIfNeeded(object, source), TS_Type.newIdentifierType(className), source), source);
	}

	@Override
	public Javascript_Expression newClassName(Javascript_Expression object, AbstractToken source)
	{
		return newFieldGet(newFieldGet(object, "constructor", source), "name", source);
	}

	@Override
	public Javascript_Expression newIsSame(Javascript_Expression left, Javascript_Expression right, AbstractToken source)
	{
		return newParenthesizedExpression(newRelationalExpression(null, left, RelationalEnum.EQUALS, right, source), source);
	}

	@Override
	public Javascript_Expression newExceptionKind(String name, AbstractToken source)
	{
		return Javascript_Subfield.generateProperty(name(name), "kind", source);
	}

	@Override
	public Javascript_Statement newRethrow(String name, AbstractToken source)
	{
		return Javascript_ThrowStatement.generateThrow(name(name), source);
	}

	@Override
	public Javascript_Statement newThrowObject(String kind, Javascript_Expression message, Javascript_Expression object, AbstractToken source)
	{
		needThrown();
		return Javascript_ThrowStatement.generateThrow(newObject("Thrown", args(newLiteralExpression(kind, source), message, object), source), source);
	}

	@Override
	public Javascript_Expression newExceptionObject(String name, String className, AbstractToken source)
	{
		return newDowncast(Javascript_Subfield.generateProperty(name(name), "object", source), className, source);
	}
}
