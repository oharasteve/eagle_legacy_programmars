// Copyright Eagle Legacy Modernization LLC, 2010-date
// Original author: Steven A. O'Hara, Sep 1, 2024

package com.eagle.programmar.Rust;

import com.eagle.programmar.Generate.ObjectGenerator;
import com.eagle.programmar.Generate.Operation;
import com.eagle.programmar.Generate.SupportLibrary;
import com.eagle.programmar.Rust.Expressions.Rust_BlockExpression;
import com.eagle.programmar.Rust.Statements.Rust_ContinueStatement;
import com.eagle.programmar.Rust.Statements.Rust_ForEachStatement;
import com.eagle.programmar.Rust.Terminals.Rust_Support;
import com.eagle.shape.Shape;
import com.eagle.tokens.punctuation.PunctuationPeriod;
import com.eagle.programmar.Rust.Terminals.Rust_GeneratedText;
import com.eagle.programmar.Rust.Statements.Rust_TryStatement;
import com.eagle.programmar.Rust.Expressions.Rust_Subfield;
import com.eagle.programmar.Rust.Expressions.Rust_Tried;
import com.eagle.programmar.Rust.Expressions.Rust_BorrowExpression;
import java.util.ArrayList;
import java.util.HashSet;
import com.eagle.programmar.Rust.Functions.Rust_MethodCall;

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
import com.eagle.programmar.Rust.Expressions.Rust_AdditiveExpression;
import com.eagle.programmar.Rust.Expressions.Rust_AsExpression;
import com.eagle.programmar.Rust.Expressions.Rust_AssignmentExpression;
import com.eagle.programmar.Rust.Expressions.Rust_BitwiseExpression;
import com.eagle.programmar.Rust.Expressions.Rust_BuiltIn;
import com.eagle.programmar.Rust.Expressions.Rust_CallExpression;
import com.eagle.programmar.Rust.Expressions.Rust_ClassCreationExpression;
import com.eagle.programmar.Rust.Expressions.Rust_Closure;
import com.eagle.programmar.Rust.Expressions.Rust_ExpressionArray;
import com.eagle.programmar.Rust.Expressions.Rust_FunctionCall;
import com.eagle.programmar.Rust.Expressions.Rust_IfExpression;
import com.eagle.programmar.Rust.Expressions.Rust_LogicalAndExpression;
import com.eagle.programmar.Rust.Expressions.Rust_LogicalOrExpression;
import com.eagle.programmar.Rust.Expressions.Rust_MultiplicativeExpression;
import com.eagle.programmar.Rust.Expressions.Rust_NegativeExpression;
import com.eagle.programmar.Rust.Expressions.Rust_NotExpression;
import com.eagle.programmar.Rust.Expressions.Rust_ParenthesizedExpression;
import com.eagle.programmar.Rust.Expressions.Rust_RelationalExpression;
import com.eagle.programmar.Rust.Expressions.Rust_ShiftExpression;
import com.eagle.programmar.Rust.Expressions.Rust_SubscriptExpression;
import com.eagle.programmar.Rust.Expressions.Rust_UnsafeExpression;
import com.eagle.programmar.Rust.Expressions.Rust_VariableExpression;
import com.eagle.programmar.Rust.Functions.Rust_AbsMethod;
import com.eagle.programmar.Rust.Functions.Rust_EndsWithMethod;
import com.eagle.programmar.Rust.Functions.Rust_FindMethod;
import com.eagle.programmar.Rust.Functions.Rust_FormatFunction;
import com.eagle.programmar.Rust.Functions.Rust_LenMethod;
import com.eagle.programmar.Rust.Functions.Rust_PowMethod;
import com.eagle.programmar.Rust.Functions.Rust_PrintlnFunction;
import com.eagle.programmar.Rust.Functions.Rust_StartsWithMethod;
import com.eagle.programmar.Rust.Functions.Rust_ToStringMethod;
import com.eagle.programmar.Rust.Functions.Rust_TrimMethod;
import com.eagle.programmar.Rust.Functions.Rust_UnwrapMethod;
import com.eagle.programmar.Rust.Rust_Program.Rust_TopElement;
import com.eagle.programmar.Rust.Rust_Type.Rust_TypePrimitive;
import com.eagle.programmar.Rust.Statements.Rust_Block_Statement;
import com.eagle.programmar.Rust.Statements.Rust_BreakStatement;
import com.eagle.programmar.Rust.Statements.Rust_ConstStatement;
import com.eagle.programmar.Rust.Statements.Rust_ExitStatement;
import com.eagle.programmar.Rust.Statements.Rust_ExpressionStatement;
import com.eagle.programmar.Rust.Statements.Rust_ForEachStatement;
import com.eagle.programmar.Rust.Statements.Rust_ForStatement;
import com.eagle.programmar.Rust.Statements.Rust_IfStatement;
import com.eagle.programmar.Rust.Statements.Rust_LetStatement;
import com.eagle.programmar.Rust.Statements.Rust_MatchStatement;
import com.eagle.programmar.Rust.Statements.Rust_Pragma;
import com.eagle.programmar.Rust.Statements.Rust_ReturnStatement;
import com.eagle.programmar.Rust.Statements.Rust_WhileStatement;
import com.eagle.programmar.Rust.Symbols.Rust_Function_Definition;
import com.eagle.programmar.Rust.Symbols.Rust_Identifier_Reference;
import com.eagle.programmar.Rust.Terminals.Rust_Character_Literal;
import com.eagle.programmar.Rust.Terminals.Rust_Comment;
import com.eagle.programmar.Rust.Terminals.Rust_HexNumber;
import com.eagle.programmar.Rust.Terminals.Rust_Literal;
import com.eagle.programmar.Rust.Terminals.Rust_Number;
import com.eagle.tokens.AbstractToken;
import com.eagle.tokens.SeparatedList;
import com.eagle.tokens.TerminalToken;
import com.eagle.tokens.TokenList;
import com.eagle.tokens.interfaces.AbstractExpression;
import com.eagle.tokens.punctuation.PunctuationComma;
import com.eagle.tokens.punctuation.PunctuationLeftBrace;
import com.eagle.tokens.punctuation.PunctuationLeftParen;
import com.eagle.tokens.punctuation.PunctuationRightBrace;
import com.eagle.tokens.punctuation.PunctuationRightParen;

public class Rust_Generator
		extends EagleGenerator<Rust_Statement, Rust_Expression, Rust_Variable, Rust_Type>
		implements ModernGenerator<Rust_Statement, Rust_Expression, Rust_Variable, Rust_Type>,
		ObjectGenerator<Rust_Statement, Rust_Expression, Rust_Variable, Rust_Type>
{
	public static String NAME = "Rust";
	public static String SUFFIX = ".rs";

	private Rust_Program _program;
//	private EagleMetrics _metrics = null;

	public Rust_Generator(ParserManager parser, String className)
	{
		super(parser);
		_program = new Rust_Program();
		_program.elements = new TokenList<Rust_TopElement>();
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
		// Don't need any args for 'fn main()'
	}

	@Override
	public void addCallToMain()
	{
		// Don't ever need this in Rust
	}

	@Override
	public AbstractLanguage getTransformedProgram()
	{
		finishObjects();
		return _program;
	}

	public static Rust_Expression wrapExpression(AbstractToken token)
	{
		Rust_Expression wrapper = new Rust_Expression();
		wrapper.setWhich(token);
		return wrapper;
	}

	public static Rust_Statement wrapStatement(AbstractToken token)
	{
		if (token == null) return null;
		token.setPresent(true);
		Rust_Statement wrapper = new Rust_Statement();
		wrapper.setWhich(token);
		wrapper.setPresent(true);
		return wrapper;
	}

	@Override
	public Rust_Type transformType(TypeEnum type,
			String typeName, AbstractToken source)
	{
		return Rust_Type.transformType(type, typeName, source);
	}

	// ================== Main program and class ==================

	private Rust_Function _currentFunction = null;
	private HashSet<String> _staticVariables = new HashSet<String>();
	private Rust_Function _previousFunction = null;

	private void checkFunction()
	{
		if (_currentFunction == null)
		{
			_currentFunction = new Rust_Function();
			_currentFunction.id = new Rust_Function_Definition();
			_currentFunction.id.setValue(mainName());
			_currentFunction.leftParen = new PunctuationLeftParen();
			_currentFunction.rightParen = new PunctuationRightParen();
			
			Rust_TopElement topElt = new Rust_TopElement();
			topElt.setWhich(_currentFunction);
			_program.elements.addToken(topElt);
		}
	}

	@Override
	public void addMethod(Rust_Type returnType, String name, AbstractToken source)
	{
		_previousFunction = _currentFunction;
		_currentFunction = new Rust_Function();
		_currentReturnType = returnType == null ? "()" : text(returnType);
		_currentThrows = _currentClass == null ? _throwing.contains(name) : throwsSomewhere(name);
		if (_currentThrows) returnType = textType("Result<" + _currentReturnType + ", Thrown>");
		boolean main = _currentClass == null && name.equals(mainName());
		_mainThrows |= main && _currentThrows;
		_currentFunction.newRustFunction(returnType, main ? (_currentThrows ? "run_main" : name)
				: _currentClass == null ? Rust_Variable.rustName(name) : Rust_Variable.rustMethodName(name));
		_currentFunction.setTransformationSource(source);
		if (_currentClass != null)
		{
			_currentClass.addMethod(Rust_Variable.rustMethodName(name), _currentFunction, _currentReturnType, _currentThrows);
			return;
		}

		Rust_TopElement topElt = new Rust_TopElement();
		topElt.setWhich(_currentFunction);
		_program.addTopElement(topElt);
	}

	@Override
	public void addMethodParameter(Rust_Type type, String name)
	{
		if (_currentClass != null)
		{
			_currentClass.addParameter(type, name);
			return;
		}

		// Don't add args to "fn main()"
		if (!_currentFunction.id.getValue().equals(mainName()) && !_currentFunction.id.getValue().equals("run_main"))
		{
			_currentFunction.addFunctionParameter(type, name);
		}
	}

	@Override
	public void doneMethod()
	{
		if (_currentThrows && _currentReturnType.equals("()")) _currentFunction.block.statements.addToken(textStatement("Ok(())"));
		_currentThrows = false;
		_currentFunction = _previousFunction;
	}

	@Override
	public void addStatement(Rust_Statement stmt, AbstractToken source)
	{
		if (stmt == null) return;

		if (stmt.getWhich() instanceof Rust_ConstStatement)
		{
			// Put it in program, not in the 'main' method
			Rust_TopElement element = new Rust_TopElement();
			element.setWhich(stmt);
			_program.addTopElement(element);
			return;
		}

		checkFunction();
		
		if (_currentFunction.block == null)
		{
			_currentFunction.block = new Rust_Block_Statement();
			_currentFunction.block.leftBrace = new PunctuationLeftBrace();
			_currentFunction.block.rightBrace = new PunctuationRightBrace();
		}
		if (_currentFunction.block.statements == null)
		{
			_currentFunction.block.statements = new TokenList<Rust_Statement>();
		}
		_currentFunction.block.statements.addToken(stmt);

		stmt.setTransformationSource(source);
	}

	@Override
	public void addComment(String comment, AbstractToken source)
	{
		Rust_Comment comm = new Rust_Comment("// " + comment);
		comm.setTransformationSource(source);
		if (_currentFunction != null)
		{
			_currentFunction.addComment(comm);
		}
		else
		{
			_program.addComment(comm);
		}
	}

	// ================ Statements ================

	@Override
	public Rust_Statement newBlockStatement(
			ArrayList<Rust_Statement> statements, AbstractToken source)
	{
		return Rust_Block_Statement.generateBlock(statements, source);
	}

	@Override
	public Rust_Statement newBreakStatement(AbstractToken source)
	{
		return Rust_BreakStatement.generateBreak(source);
	}

	@Override
	public Rust_Statement newDataDeclaration(StaticEnum isStatic, String name, Rust_Expression size,
			Rust_Type type, Rust_Expression initial, AbstractToken source)
	{
		if (isStatic == StaticEnum.CONST)
		{
			addConstantName(name);
			return wrapStatement(Rust_ConstStatement.newConstDeclaration(isStatic, name, size, type, initial, source));
		}
		if (isStatic == StaticEnum.STATIC)
		{
			if (isKnownConstant(name)) return null;
			if (_currentFunction == null && initial != null)
			{
				// Declared before any function, so the functions share it
				_staticVariables.add(name);
				return wrapStatement(Rust_ConstStatement.newStaticMutDeclaration(name, type, initial, source));
			}
		}
		return wrapStatement(Rust_LetStatement.newDataDeclaration(isStatic, name, size, type, initial, source));
	}

	@Override
	public Rust_Statement newDoUntilStatement1(Rust_Expression condition,
			Rust_Statement action, AbstractToken source)
	{
		throw new RuntimeException("Need to implement");
//		Rust_WhileStatement whileStmt = new Rust_WhileStatement();
//		return whileStmt.generateDoUntil1(condition, action, source);
	}

	@Override
	public Rust_Statement newDoUntilStatement(Rust_Expression condition,
			ArrayList<Rust_Statement> actions, AbstractToken source)
	{
		// { let mut first_turn = true; while first_turn || !(condition) { first_turn = false; ... } }
		// A loop with the test at its end would lose the test to a continue
		ArrayList<Rust_Statement> turn = new ArrayList<Rust_Statement>();
		turn.add(textStatement("first_turn = false;"));
		turn.addAll(actions);
		Rust_Expression again = newLogicalOrExpression(textExpression("first_turn"), LogicalOrEnum.OR,
				newLogicalNotExpression(Rust_ParenthesizedExpression.generateParentheses(condition, source), source), source);
		return newBlockStatement(new ArrayList<Rust_Statement>(java.util.Arrays.asList(textStatement("let mut first_turn = true;"),
				newWhileStatement(again, turn, source))), source);
	}

	@Override
	public Rust_Statement newExitStatement(Rust_Expression code, AbstractToken source)
	{
		return Rust_ExitStatement.newExitStatement(code, source);
	}

	@Override
	public Rust_Statement newExpressionStatement(Rust_Expression expr, AbstractToken source)
	{
		return Rust_ExpressionStatement.newExpressionStatement(expr, source);
	}

	@Override
	public Rust_Statement newGlobalVariable(String variableName, AbstractToken source)
	{
		return null;	// Don't need to declare variables as 'global'
	}

	@Override
	public Rust_Statement newIfStatement1(Rust_Expression condition,
			Rust_Statement ifTrue, Rust_Statement ifFalse, AbstractToken source)
	{
		return Rust_IfStatement.generateIfElseOne(condition, ifTrue, ifFalse, source);
	}

	@Override
	public Rust_Statement newIfStatement(Rust_Expression condition,
			ArrayList<Rust_Statement> ifTrue,
			ArrayList<Rust_Statement> ifFalse, AbstractToken source)
	{
		return Rust_IfStatement.generateIfElseMany(condition, ifTrue, ifFalse, source);
	}

	@Override
	public Rust_Statement newIfElseIfStatement(Rust_Expression condition,
			ArrayList<Rust_Statement> ifTrue, ArrayList<Rust_Expression> elseIfConds,
			ArrayList<ArrayList<Rust_Statement>> elseIfParts,
			ArrayList<Rust_Statement> ifFalse, AbstractToken source)
	{
		return Rust_IfStatement.generateIfElseIfMany(condition, ifTrue,
				elseIfConds, elseIfParts, ifFalse, source);
	}

	@Override
	public Rust_Statement newForLoopStatement1(Rust_Expression init,
			TypeEnum type, Rust_Expression term, Rust_Expression incr,
			Rust_Statement action, AbstractToken source)
	{
		return Rust_ForStatement.generateForLoopOne(init, type, term,
				incr, action, source);
	}

	@Override
	public Rust_Statement newForLoopStatement(Rust_Expression init, TypeEnum type,
			Rust_Expression term, Rust_Expression incr,
			ArrayList<Rust_Statement> actions, AbstractToken source)
	{
		return Rust_ForStatement.generateForLoopMany(init, type, term,
				incr, actions, source);
	}

	@Override
	public Rust_Statement newForRangeStatement1(Rust_Variable var, TypeEnum type,
			Rust_Expression first, RelationalEnum relOp, Rust_Expression last,
			Rust_Expression step, Rust_Statement action, AbstractToken source)
	{
		return Rust_ForStatement.generateForRangeOne(var, type, first, relOp, last, step, action, source);
	}

	@Override
	public Rust_Statement newForRangeStatement(Rust_Variable var, TypeEnum type,
			Rust_Expression first, RelationalEnum relOp, Rust_Expression last,
			Rust_Expression step, ArrayList<Rust_Statement> actions, AbstractToken source)
	{
		return Rust_ForStatement.generateForRangeMany(var, type, first, relOp, last, step, actions, source);
	}

	@Override
	public Rust_Statement newPragma(PragmaEnum prag, AbstractToken source)
	{
		switch (prag)
		{
		case IGNORE_UNREACHABLE_CODE:
			break;
		default:
			return null;	// Don't care
		}
		return Rust_Pragma.generatePragma(prag, source);
	}

	@Override
	public Rust_Expression newPrintFunction1(Rust_Expression line, TypeEnum type,
			boolean newLine, boolean toErr, AbstractToken source)
	{
		return Rust_PrintlnFunction.generatePrintFunc1(line, type, newLine, toErr, source);
	}

	@Override
	public Rust_Statement newPrintStatement1(Rust_Expression line, TypeEnum type,
			boolean newLine, boolean toErr, AbstractToken source)
	{
		Rust_Expression prtExpr = newPrintFunction1(line, type, newLine, toErr, source);
		return newExpressionStatement(prtExpr, source);
	}

	@Override
	public Rust_Expression newPrintFunction(ArrayList<Rust_Expression> pieces, ArrayList<TypeEnum> types,
			boolean newLine, boolean toErr, AbstractToken source)
	{
		return Rust_PrintlnFunction.generatePrintFunc(pieces, types, newLine, toErr, source);
	}

	@Override
	public Rust_Statement newPrintStatement(ArrayList<Rust_Expression> pieces, ArrayList<TypeEnum> types,
			boolean newLine, boolean toErr, AbstractToken source)
	{
		Rust_Expression prtExpr = newPrintFunction(pieces, types, newLine, toErr, source);
		return newExpressionStatement(prtExpr, source);
	}

	@Override
	public Rust_Statement newReturnStatement(Rust_Expression ret,
			AbstractToken source)
	{
		if (_currentThrows) ret = call("Ok", source, ret == null ? textExpression("()") : own(ret));
		return Rust_ReturnStatement.generateReturn(ret, source);
	}

	@Override
	public Rust_Statement newSwitchStatement(Rust_Expression expr,
			ArrayList<ArrayList<Rust_Expression>> values, ArrayList<ArrayList<Rust_Statement>> cases,
			ArrayList<Rust_Statement> defaultCase, AbstractToken source)
	{
		return Rust_MatchStatement.generateMatch(expr, values, cases, defaultCase, source);
	}

	@Override
	public Rust_Statement newWhileStatement1(Rust_Expression condition,
			Rust_Statement action, AbstractToken source)
	{
		return Rust_WhileStatement.generateWhileOne(condition, action, source);
	}

	@Override
	public Rust_Statement newWhileStatement(Rust_Expression condition,
			ArrayList<Rust_Statement> actions, AbstractToken source)
	{
		return Rust_WhileStatement.generateWhileMany(condition, actions, source);
	}

	// ================ Expressions ================

	@Override
	public Rust_Expression newAdditiveExpression(Oper2Types types, Rust_Expression left,
			AdditiveEnum oper, Rust_Expression right, AbstractToken source)
	{
		return Rust_AdditiveExpression.generateAdditive(types, left, oper, right, source);
	}

	@Override
	public Rust_Expression newAppendExpression(Rust_Expression left,
			Rust_Expression right, AbstractToken source)
	{
		return Rust_AdditiveExpression.generateAppend(left, right, source);
	}

	@Override
	public Rust_Expression newConcatExpression(ArrayList<Rust_Expression> pieces, AbstractToken source)
	{
		Rust_Literal lit = new Rust_Literal();
		return lit.generateConcatLiteral(pieces, source);
	}
	
	@Override
	public Rust_Expression newAssignmentExpression(String name, SubscriptEnum offset,
			Rust_Expression subscript, AssignmentEnum oper, Rust_Expression expression, AbstractToken source)
	{
		Rust_Variable var = Rust_Variable.generateVariable(name);
		Rust_Expression asgExpr = Rust_AssignmentExpression.generateAssignment(var, subscript, oper, expression, source);
		if (_staticVariables.contains(name))
		{
			return Rust_UnsafeExpression.generateUnsafe(asgExpr, source);
		}
		return asgExpr;
	}

	@Override
	public AbstractExpression newHashAssignment(String name, Rust_Expression subscript,
			Rust_Expression expression, AbstractToken source)
	{
		Rust_Variable var = Rust_Variable.generateVariable(name + ".insert");
		ArrayList<Rust_Expression> args = new ArrayList<Rust_Expression>();
		ArrayList<TypeEnum> types = new ArrayList<TypeEnum>();
		args.add(subscript);
		args.add(expression);
		types.add(TypeEnum.INTEGER);
		types.add(TypeEnum.STRING);
		Rust_Identifier_Reference className = null;
		return Rust_FunctionCall.generateInvocation(className, var, args, types, source);
	}

	@Override
	public Rust_Expression newPostIncrementExpression(String name, SubscriptEnum offset,
			Rust_Expression subscript, IncrementEnum oper, AbstractToken source)
	{
		Rust_Variable var = Rust_Variable.generateVariable(name);
		Rust_Expression one = newNumberExpression("1", null);
		
		AssignmentEnum newOper;
		switch (oper)
		{
		case INCREMENT:
			newOper = AssignmentEnum.PLUS_EQUALS;
			break;
		case DECREMENT:
			newOper = AssignmentEnum.MINUS_EQUALS;
			break;
		default:
			throw new RuntimeException("Unexpected operator: " + oper);
		}

		return Rust_AssignmentExpression.generateAssignment(var, null, newOper, one, source);
	}

	@Override
	public Rust_Expression newPreIncrementExpression(String name, SubscriptEnum offset,
			Rust_Expression subscript, IncrementEnum oper, AbstractToken source)
	{
		// ++x and x++ are the same unless they are embedded into another expression
		return newPostIncrementExpression(name, offset, subscript, oper, source);
	}

	@Override
	public Rust_Expression newBuiltInExpression(BuiltInEnum builtin, AbstractToken source)
	{
		return wrapExpression(Rust_BuiltIn.generateBuiltIn(builtin, source));
	}

	@Override
	public Rust_Expression newExponentExpression(Rust_Expression left, Rust_Expression right, AbstractToken source)
	{
		return Rust_PowMethod.generatePower(left, right, source);
	}

	@Override
	public Rust_Expression newAbsFunction(Rust_Expression expr, AbstractToken source)
	{
		return Rust_AbsMethod.generateAbsFunc(expr, source);
	}

	@Override
	public Rust_Expression newLiteralExpression(String literal, AbstractToken source)
	{
		return Rust_Literal.generateLiteralExpression(literal, source);
	}

	@Override
	public Rust_Expression newLogicalAndExpression(Rust_Expression left,
			Rust_Expression right, AbstractToken source)
	{
		return Rust_LogicalAndExpression.generateLogicalAnd(left, right, source);
	}

	@Override
	public Rust_Expression newLogicalOrExpression(Rust_Expression left,
			LogicalOrEnum oper, Rust_Expression right, AbstractToken source)
	{
		return Rust_LogicalOrExpression.generateLogicalOr(left, oper, right, source);
	}

	@Override
	public AbstractExpression newBitwiseExpression(Rust_Expression left,
			BitwiseEnum oper, Rust_Expression right, AbstractToken source)
	{
		return Rust_BitwiseExpression.generateBitwise(left, oper, right, source);
	}

	@Override
	public AbstractExpression newBitwiseNotExpression(Rust_Expression expr,
			AbstractToken source)
	{
		return Rust_NotExpression.generateNot(expr, source);
	}

	@Override
	public Rust_Expression newMultiplicativeExpression(Rust_Expression left,
			MultiplicativeEnum oper, Rust_Expression right, AbstractToken source)
	{
		return Rust_MultiplicativeExpression.generateMultiplicative(left, oper,
				right, source);
	}

	@Override
	public Rust_Expression newNegativeExpression(NegativeEnum sign,
			Rust_Expression expr, AbstractToken source)
	{
		return Rust_NegativeExpression.generateNegative(sign, expr, source);
	}

	@Override
	public Rust_Expression newTruncateExpression(Rust_Expression expr, AbstractToken source)
	{
		Rust_Type type = Rust_Type.newPrimitiveType("i32");
		return Rust_AsExpression.generateAsExpr(expr, type, source);
	}

	@Override
	public Rust_Expression newLogicalNotExpression(Rust_Expression expr, AbstractToken source)
	{
		AbstractToken which = expr.getWhich();
		if (which instanceof TerminalToken || which instanceof Rust_ParenthesizedExpression)
		{
			return Rust_NotExpression.generateNot(expr, source);
		}

		Rust_Expression parens = Rust_ParenthesizedExpression.generateParentheses(expr, source);
		return Rust_NotExpression.generateNot(parens, source);
	}

	@Override
	public AbstractExpression newLogicalExpression(boolean bool, AbstractToken source)
	{
		return wrapExpression(Rust_BuiltIn.generateBuiltIn(
				(bool ? BuiltInEnum.TRUE : BuiltInEnum.FALSE), source));
	}

	@Override
	public Rust_Expression newNumberExpression(String number, AbstractToken source)
	{
		return wrapExpression(Rust_Number.generateNumber(number, source));
	}

	@Override
	public Rust_Expression newParenthesizedExpression(Rust_Expression expr, AbstractToken source)
	{
		return Rust_ParenthesizedExpression.generateParentheses(expr, source);
	}

	@Override
	public Rust_Expression newRelationalExpression(Oper2Types types, Rust_Expression left, RelationalEnum relOp,
			Rust_Expression right, AbstractToken source)
	{
		return Rust_RelationalExpression.generateRelational(types, left, relOp, right, source);
	}

	@Override
	public Rust_Expression newShiftExpression(Rust_Expression left,
			ShiftEnum shift, Rust_Expression right, AbstractToken source)
	{
		return Rust_ShiftExpression.generateShift(left, shift, right, source);
	}

	@Override
	public Rust_Expression newArrayExpression(ArrayList<AbstractExpression> exprs,
			AbstractToken source)
	{
		return Rust_ExpressionArray.generateArray(exprs, source);
	}

	@Override
	public Rust_Expression newVariableExpression(String name, SubscriptEnum offset,
			Rust_Expression subscript, AbstractToken source)
	{
		Rust_Expression varExpr = Rust_VariableExpression.generateVariableExpression(name, offset, subscript, source);
		if (_staticVariables.contains(name))
		{
			return Rust_UnsafeExpression.generateUnsafe(varExpr, source);
		}
		return varExpr;
	}

	@Override
	public Rust_Variable newVariable(String name)
	{
		return Rust_Variable.generateVariable(name);
	}

	@Override
	public Rust_Expression newClassCreation(Rust_Type type,
			ArrayList<Rust_Expression> args, AbstractToken source)
	{
		return Rust_ClassCreationExpression.generateCreation(type, args, source);
	}

	@Override
	public Rust_Expression newMethodInvocation(Rust_Variable var,
			ArrayList<Rust_Expression> args, ArrayList<TypeEnum> types, AbstractToken source)
	{
		return tried(_throwingCalls.contains(var.var.getValue()), Rust_FunctionCall.generateInvocation(null, var, args, types, source));
	}

	@Override
	public Rust_Expression newCurrentDatetime()
	{
		throw new RuntimeException("Need to implement");
	}

	// ================ Functions ================

	@Override
	public Rust_Expression newLengthFunction(Rust_Expression expr, AbstractToken source)
	{
		return Rust_LenMethod.generateLengthI32(expr, source);
	}

	@Override
	public Rust_Expression newTrimFunction(Rust_Expression expr, AbstractToken source)
	{
		return Rust_TrimMethod.generateTrim(expr, source);
	}

	@Override
	public Rust_Expression newStringFunction(TypeEnum type, Rust_Expression expr, AbstractToken source)
	{
		return Rust_ToStringMethod.generateString(type, expr, source);
	}

	@Override
	public Rust_Expression newIntegerFunction(Rust_Expression expr, AbstractToken source)
	{
		// i32::from_str_radix(&str,10).unwrap_or(0)
		Rust_Identifier_Reference i32 = new Rust_Identifier_Reference();
		i32.setValue("i32");
		ArrayList<Rust_Expression> args = new ArrayList<Rust_Expression>();
		ArrayList<TypeEnum> types = new ArrayList<TypeEnum>();
		args.add(expr);
		types.add(TypeEnum.STRING);
		args.add(newNumberExpression("10", source));
		types.add(TypeEnum.INTEGER);
		Rust_Expression parse = Rust_FunctionCall.generateInvocation(i32, newVariable("from_str_radix"),
				args, types, source);
		return Rust_UnwrapMethod.generateUnwrap(parse, newNumberExpression("0", source), source);
	}

	@Override
	public Rust_Expression newSubstringFunction(Rust_Expression expr, Rust_Expression sc,
			SubstringSCEnum whichSC, SubstringECEnum whichEC, Rust_Expression ecOrnc,
			boolean ncMightBeTooBig, AbstractToken source)
	{
		return Rust_SubscriptExpression.generateSubscriptExpression(expr, sc, whichSC,
				whichEC, ecOrnc, ncMightBeTooBig, source);
	}

	@Override
	public AbstractExpression newEndsWithFunction(Rust_Expression expr, Rust_Expression patt,
			AbstractToken source)
	{
		return Rust_EndsWithMethod.generateEndsWith(expr, patt, source);
	}

	@Override
	public Rust_Expression newStartsWithFunction(Rust_Expression expr, Rust_Expression patt,
			Rust_Expression sc, SubstringSCEnum whichSC, AbstractToken source)
	{
		return Rust_StartsWithMethod.generateStartsWith(expr, patt, sc, whichSC, source);
	}

	@Override
	public Rust_Expression newIndexOfFunction(Rust_Variable string, Rust_Expression patt,
			Rust_Expression sc, SubstringSCEnum whichSC, AbstractToken source)
	{
		return Rust_FindMethod.generateFind(string, patt, sc, whichSC, source);
	}

	@Override
	public Rust_Expression newFormatNumber(Rust_Expression expr, int length,
			AbstractToken source)
	{
		Rust_Expression fmt = newLiteralExpression("{}", null);
		ArrayList<Rust_Expression> args = new ArrayList<Rust_Expression>();
		args.add(expr);
		return Rust_FormatFunction.generateFormat(fmt, args, source);
	}

	@Override
	public AbstractExpression newFormatDecimal2(Rust_Expression expr, int width, int decimals,
			AbstractToken source)
	{
		Rust_Expression fmt = newLiteralExpression("{:" + width + "." + decimals + "}", null);
		ArrayList<Rust_Expression> args = new ArrayList<Rust_Expression>();
		args.add(expr);
		return Rust_FormatFunction.generateFormat(fmt, args, source);
	}

	@Override
	public Rust_Expression newFormatDecimal(Rust_Expression expr, int decimals,
			AbstractToken source)
	{
		Rust_Expression fmt = newLiteralExpression("{:." + decimals + "}", null);
		ArrayList<Rust_Expression> args = new ArrayList<Rust_Expression>();
		args.add(expr);
		return Rust_FormatFunction.generateFormat(fmt, args, source);
	}

	// ================ Terminals ================

	@Override
	public Rust_Number newNumber(String value, AbstractToken source)
	{
		return Rust_Number.generateNumber(value, source);
	}

	@Override
	public Rust_HexNumber newHexNumber(String value, AbstractToken source)
	{
		return Rust_HexNumber.generateHexNumber(value, source);
	}

	@Override
	public Rust_Literal newLiteral(String value, AbstractToken source)
	{
		return Rust_Literal.generateLiteral(value, source);
	}

	@Override
	public Rust_Character_Literal newCharLiteral(String value, AbstractToken source)
	{
		return Rust_Character_Literal.generateCharLiteral(value, source);
	}

	// ================ ModernGenerator ================

	@Override
	public Rust_Expression newConditionalExpression(Rust_Expression cond, Rust_Expression whenTrue,
			Rust_Expression whenFalse, AbstractToken source)
	{
		return Rust_IfExpression.generateIf(cond, whenTrue, whenFalse, source);
	}

	@Override
	public Rust_Expression newClosure(ArrayList<String> names, ArrayList<Rust_Type> types,
			ArrayList<Rust_Statement> body, Rust_Expression exprBody, boolean escapes, AbstractToken source)
	{
		if (body != null && _currentThrows)
		{
			for (Rust_Statement stmt : body) returnFromFunctionValue(stmt);
		}
		return Rust_Closure.generateClosure(names, types, body, exprBody, escapes, source);
	}

	@Override
	public Rust_Statement newFunctionValueDeclaration(String name, Rust_Expression initial, AbstractToken source)
	{
		return wrapStatement(Rust_LetStatement.newInferredDeclaration(name, initial, source));
	}

	@Override
	public Rust_Type newFunctionType(ArrayList<Rust_Type> params, Rust_Type returns, AbstractToken source)
	{
		return Rust_Type.transformFunctionType(params, returns);
	}

	// ================ ModernGenerator, Dec 2026 ================

	@Override
	public Rust_Statement newForEachStatement(ArrayList<String> names, Rust_Expression collection,
			ArrayList<Rust_Statement> actions, AbstractToken source)
	{
		return Rust_ForEachStatement.generateForEach(names, collection, actions, source);
	}

	/** [(a, b), (c, d)]: by value, so a for loop binds the items themselves */
	@Override
	public Rust_Expression newTupleArray(ArrayList<ArrayList<Rust_Expression>> rows, AbstractToken source)
	{
		ArrayList<AbstractExpression> tuples = new ArrayList<AbstractExpression>();
		for (ArrayList<Rust_Expression> row : rows)
		{
			Rust_ParenthesizedExpression tuple = new Rust_ParenthesizedExpression();
			tuple.leftParen = new PunctuationLeftParen();
			tuple.expressions = new SeparatedList<Rust_Expression, PunctuationComma>();
			for (int i = 0; i < row.size(); i++)
			{
				if (i > 0) tuple.expressions.addSecondaryElement(new PunctuationComma());
				tuple.expressions.addPrimaryElement(row.get(i));
			}
			tuple.rightParen = new PunctuationRightParen();
			tuple.setTransformationSource(source);
			tuples.add(wrapExpression(tuple));
		}
		Rust_Expression array = Rust_ExpressionArray.generateArray(tuples, source);
		((Rust_ExpressionArray) array.getWhich()).ampersand = null;
		return array;
	}

	/** name as fn(i32) -> String: in a tuple or an array the function items must share one type */
	@Override
	public Rust_Expression newFunctionReference(String name, ArrayList<Rust_Type> params, Rust_Type returns,
			AbstractToken source)
	{
		Rust_VariableExpression var = new Rust_VariableExpression();
		var.variable = new Rust_Variable();
		var.variable.var = new com.eagle.programmar.Rust.Symbols.Rust_Identifier_Reference();
		var.variable.var.setValue(Rust_Variable.rustName(name));
		Rust_AsExpression as = new Rust_AsExpression();
		as.expression = wrapExpression(var);
		as.type = new com.eagle.programmar.Rust.Expressions.Rust_TypeExpression();
		as.type.type = Rust_FnPointerType.generateFnPointerType(params, returns);
		as.setTransformationSource(source);
		return wrapExpression(as);
	}

	@Override
	public Rust_Statement newInferredDeclaration(String name, Rust_Expression initial, AbstractToken source)
	{
		return wrapStatement(Rust_LetStatement.newInferredDeclaration(name, initial, source));
	}

	@Override
	public Rust_Expression newTrimEndFunction(Rust_Expression expr, AbstractToken source)
	{
		return Rust_MethodCall.generateMethodCall(expr, "trim_end", new ArrayList<Rust_Expression>(), source);
	}

	/** (x as f64).fract() == 0.0: false for NaN and the infinities, as in JavaScript */
	@Override
	public Rust_Expression newIsIntegerFunction(Rust_Expression expr, AbstractToken source)
	{
		Rust_Expression asDouble = Rust_AsExpression.generateAsExpr(expr, Rust_Type.newPrimitiveType("f64"), source);
		Rust_Expression fract = Rust_MethodCall.generateMethodCall(asDouble, "fract", new ArrayList<Rust_Expression>(), source);
		return Rust_RelationalExpression.generateRelational(null, fract, RelationalEnum.EQUALS, newNumberExpression("0.0", source), source);
	}

	// ================ ModernGenerator, Dec 2026, for Python as a source ================

	/** let mut rom : String = rom.to_string(); Rust parameters cannot be assigned */
	@Override
	public Rust_Statement newParameterCopy(String name, Rust_Type type, AbstractToken source)
	{
		Rust_Expression value = newVariableExpression(name, SubscriptEnum.FIRST_IS_ZERO, null, source);
		if (type.getWhich() instanceof Rust_Type.Rust_TypePrimitive &&
				((Rust_Type.Rust_TypePrimitive) type.getWhich()).PRIMITIVE.getValue().equals("String"))
		{
			value = newStringFunction(TypeEnum.STRING, value, source);
		}
		return newDataDeclaration(StaticEnum.NONE, name, null, type, value, source);
	}

	// Added on the shane branch, Dec 2026, for Java as a source language

	@Override
	public Rust_Expression newStripFunction(Rust_Expression expr, boolean leading, boolean trailing,
			AbstractToken source)
	{
		// An owned String, as Java's strip gives a new String
		String which = leading ? (trailing ? "trim" : "trim_start") : "trim_end";
		return Rust_ToStringMethod.generateString(TypeEnum.STRING, Rust_TrimMethod.generateTrim(expr, which, source), null);
	}

	@Override
	public Rust_Expression newArrayLength(Rust_Expression expr, AbstractToken source)
	{
		return newLengthFunction(expr, source);
	}

	@Override
	public Rust_Type newArrayType(Rust_Type element, AbstractToken source)
	{
		// The strings in a constant array are &'static str, as in transformTypeArray
		if (element.getWhich() instanceof Rust_TupleType)
		{
			Rust_TupleType tuple = (Rust_TupleType) element.getWhich();
			for (int i = 0; i < tuple.elements.getPrimaryCount(); i++)
			{
				Rust_Type elementType = tuple.elements.getPrimaryElement(i);
				if (elementType.getWhich() instanceof Rust_TypePrimitive
						&& ((Rust_TypePrimitive) elementType.getWhich()).PRIMITIVE.getValue().equals("String"))
				{
					Rust_TypePrimitive prim = (Rust_TypePrimitive) elementType.getWhich();
					prim.PRIMITIVE.setValue("str");
					prim.typeStatic = new Rust_TypePrimitive.Rust_TypePrimitiveStatic();
					prim.typeStatic.setPresent(true);
				}
			}
		}
		return Rust_Type.newArrayType(element);
	}

	@Override
	public Rust_Expression newArrayElement(String name, Rust_Expression index, AbstractToken source)
	{
		Rust_Expression varExpr = newVariableExpression(name, SubscriptEnum.FIRST_IS_ZERO, null, source);
		return Rust_SubscriptExpression.generateElement(varExpr, index, source);
	}

	@Override
	public Rust_Expression newFunctionValueCall(Rust_Expression function, String methodName,
			ArrayList<Rust_Expression> args, AbstractToken source)
	{
		return Rust_CallExpression.generateCall(function, args, source);
	}

	// ================ ModernGenerator, added on the shane branch, Dec 2026, for C#'s tuples ================

	@Override
	public Rust_Type newTupleType(ArrayList<Rust_Type> elements, AbstractToken source)
	{
		return Rust_TupleType.generateTupleType(elements);
	}

	@Override
	public Rust_Type newFunctionPointerType(ArrayList<Rust_Type> params, Rust_Type returns, AbstractToken source)
	{
		return Rust_FnPointerType.generateFnPointerType(params, returns);
	}

	@Override
	public Rust_Expression newTupleExpression(ArrayList<Rust_Expression> elements, AbstractToken source)
	{
		Rust_ParenthesizedExpression tuple = new Rust_ParenthesizedExpression();
		tuple.leftParen = new PunctuationLeftParen();
		tuple.expressions = new SeparatedList<Rust_Expression, PunctuationComma>();
		for (int i = 0; i < elements.size(); i++)
		{
			if (i > 0) tuple.expressions.addSecondaryElement(new PunctuationComma());
			tuple.expressions.addPrimaryElement(elements.get(i));
		}
		tuple.rightParen = new PunctuationRightParen();
		tuple.setTransformationSource(source);
		return wrapExpression(tuple);
	}

	/** for (a, b) in list.iter().copied(): slices of strings, numbers and fn pointers are all Copy */
	@Override
	public Rust_Statement newForEachElementStatement(ArrayList<String> names, Rust_Expression collection,
			ArrayList<Rust_Statement> actions, AbstractToken source)
	{
		Rust_Expression items = Rust_MethodCall.generateMethodCall(
				Rust_MethodCall.generateMethodCall(collection, "iter", source), "copied", source);
		return Rust_ForEachStatement.generateForEach(names, items, actions, source);
	}

	@Override
	public Rust_Expression newTrimSideFunction(Rust_Expression expr, boolean atStart, String chars,
			AbstractToken source)
	{
		String side = atStart ? "trim_start" : "trim_end";
		Rust_Expression trimmed;
		if (chars == null)
		{
			trimmed = Rust_MethodCall.generateMethodCall(expr, side, source);
		}
		else
		{
			ArrayList<AbstractExpression> charExprs = new ArrayList<AbstractExpression>();
			for (char ch : chars.toCharArray())
			{
				String text = (ch == '\'' || ch == '\\') ? "\\" + ch : String.valueOf(ch);
				Rust_Character_Literal lit = Rust_Character_Literal.generateCharLiteral("'" + text + "'", source);
				charExprs.add(wrapExpression(lit));
			}
			// One char is a pattern, and so is an array of them, &[' ', '.']
			Rust_Expression pattern = (Rust_Expression) charExprs.get(0);
			if (charExprs.size() > 1)
			{
				pattern = Rust_ExpressionArray.generateArray(charExprs, source);
			}
			trimmed = Rust_MethodCall.generateMethodCall(expr, side + "_matches", pattern, source);
		}
		return Rust_ToStringMethod.generateString(TypeEnum.STRING, trimmed, source);
	}

	@Override
	public Rust_Expression newCompareOrdinal(Rust_Expression strA, Rust_Expression indexA, Rust_Expression strB,
			Rust_Expression indexB, Rust_Expression length, AbstractToken source)
	{
		// strA[indexA..].chars().take(length).cmp(strB[indexB..].chars().take(length)) as i32
		Rust_Type usize = Rust_Type.newPrimitiveType("usize");
		Rust_Expression count = Rust_ParenthesizedExpression.generateParentheses(
				Rust_AsExpression.generateAsExpr(length, usize, source), source);
		Rust_Expression charsA = Rust_MethodCall.generateMethodCall(
				newSubstringFunction(strA, indexA, SubstringSCEnum.FIRST_CHAR_IS_ZERO, SubstringECEnum.TO_END,
						null, false, source), "chars", source);
		Rust_Expression charsB = Rust_MethodCall.generateMethodCall(
				newSubstringFunction(strB, indexB, SubstringSCEnum.FIRST_CHAR_IS_ZERO, SubstringECEnum.TO_END,
						null, false, source), "chars", source);
		Rust_Expression takeA = Rust_MethodCall.generateMethodCall(charsA, "take", count, source);
		Rust_Expression takeB = Rust_MethodCall.generateMethodCall(charsB, "take", count, source);
		Rust_Expression order = Rust_MethodCall.generateMethodCall(takeA, "cmp", takeB, source);
		Rust_Expression asInt = Rust_AsExpression.generateAsExpr(order, Rust_Type.newPrimitiveType("i32"), source);
		return Rust_ParenthesizedExpression.generateParentheses(asInt, source);
	}

	// ================ Collections, classes and exceptions (Dec 2026) ================
	//
	// Lists and dictionaries are the support types List, Map and SortedMap; a second name is a clone
	// of the handle. A class and everything that extends it is one struct with a tag for the class.

	private boolean _needSupport = false;
	private boolean _wide = false;
	private final SupportLibrary _library = Rust_Support.newLibrary();
	private final HashSet<String> _globals = new HashSet<String>();
	private java.util.Set<String> _throwing = new HashSet<String>();
	private final java.util.Set<String> _throwingCalls = new HashSet<String>(); // The functions, by the name a call has
	private boolean _currentThrows = false;
	private boolean _mainThrows = false;
	private String _currentReturnType = "()";
	private ClassDecl _currentClass = null;
	private java.util.LinkedHashMap<String, ClassDecl> _classes = new java.util.LinkedHashMap<String, ClassDecl>();
	private HashSet<String> _superCalled = new HashSet<String>(); // Class.method, called by name from a subclass

	private static class MethodDecl
	{
		Rust_Function function;
		String returnType;
		boolean canThrow;
		ArrayList<String> params = new ArrayList<String>();
		ArrayList<String> paramTypes = new ArrayList<String>();

		String declared()
		{
			StringBuilder sb = new StringBuilder();
			for (int i = 0; i < params.size(); i++) sb.append(i == 0 ? "" : ", ").append(params.get(i)).append(": ").append(paramTypes.get(i));
			return sb.toString();
		}

		String passed()
		{
			return String.join(", ", params);
		}
	}

	private static class ClassDecl
	{
		String name;
		ClassDecl base;
		java.util.LinkedHashMap<String, String> fields = new java.util.LinkedHashMap<String, String>();
		java.util.LinkedHashMap<String, MethodDecl> methods = new java.util.LinkedHashMap<String, MethodDecl>();
		MethodDecl constructor;
		private MethodDecl _current;

		ClassDecl root()
		{
			return base == null ? this : base.root();
		}

		/** The class whose method an object of this class runs, or null */
		ClassDecl owner(String method)
		{
			if (methods.containsKey(method)) return this;
			return base == null ? null : base.owner(method);
		}

		ClassDecl constructorOwner()
		{
			return constructor != null || base == null ? this : base.constructorOwner();
		}

		void addMethod(String method, Rust_Function function, String returnType, boolean canThrow)
		{
			_current = new MethodDecl();
			_current.function = function;
			_current.returnType = returnType;
			_current.canThrow = canThrow;
			function.addWrittenParameter(textType("&Rc<Self>"), "self");
			if (methods.put(method, _current) != null)
			{
				throw new RuntimeException("The Rust_Generator needs a different name for each method called " + method + " in " + name);
			}
		}

		void addParameter(Rust_Type type, String param)
		{
			_current.params.add(Rust_Variable.rustName(param));
			_current.paramTypes.add(text(type));
			// Not the String itself, which addFunctionParameter would turn into a &str
			_current.function.addFunctionParameter(textType(_current.paramTypes.get(_current.paramTypes.size() - 1)), param);
		}
	}

	private static String text(AbstractToken token)
	{
		return new com.eagle.io.EaglePrinter().writeToken(token).trim();
	}

	private static Rust_Type textType(String text)
	{
		Rust_Type type = new Rust_Type();
		type.setWhich(new Rust_GeneratedText(text));
		return type;
	}

	private static Rust_Expression textExpression(String text)
	{
		return wrapExpression(new Rust_GeneratedText(text));
	}

	private static Rust_Statement textStatement(String text)
	{
		return wrapStatement(new Rust_GeneratedText("\n" + text));
	}

	private static ArrayList<Rust_Expression> args(Rust_Expression... exprs)
	{
		return new ArrayList<Rust_Expression>(java.util.Arrays.asList(exprs));
	}

	private static Rust_Expression call(String function, AbstractToken source, Rust_Expression... exprs)
	{
		Rust_Variable var = new Rust_Variable();
		var.var = new Rust_Identifier_Reference();
		var.var.setValue(function);
		return Rust_FunctionCall.generateInvocation(null, var, args(exprs), null, source);
	}

	private static Rust_Expression method(Rust_Expression object, String method, AbstractToken source, Rust_Expression... exprs)
	{
		return Rust_MethodCall.generateMethodCall(object, method, args(exprs), source);
	}

	/** The value as one that can be kept: a literal or a &str becomes a String, a handle is cloned */
	private static Rust_Expression own(Rust_Expression value)
	{
		if (value.getWhich() instanceof Rust_Literal) return Rust_ToStringMethod.generateString(TypeEnum.STRING, value, null);
		if (value.getWhich() instanceof Rust_VariableExpression) return method(value, "to_owned", null);
		if (isThis(value)) return method(value, "clone", null);
		return value;
	}

	private static ArrayList<Rust_Expression> own(ArrayList<Rust_Expression> values)
	{
		ArrayList<Rust_Expression> owned = new ArrayList<Rust_Expression>();
		for (Rust_Expression value : values) owned.add(own(value));
		return owned;
	}

	private static Rust_Expression tried(boolean canThrow, Rust_Expression value)
	{
		if (!canThrow) return value;
		return wrapExpression(new Rust_Tried(value));
	}

	private boolean throwsSomewhere(String method)
	{
		for (String name : _throwing)
		{
			if (name.endsWith("." + method)) return true;
		}
		return false;
	}

	@Override
	public Rust_Type newShapeType(Shape shape, AbstractToken source)
	{
		switch (shape.kind)
		{
		case BOOLEAN:
			return Rust_Type.newPrimitiveType("bool");
		case INTEGER:
			return Rust_Type.newPrimitiveType("i32");
		case DOUBLE:
			return Rust_Type.newPrimitiveType("f64");
		case STRING:
			return Rust_Type.newPrimitiveType("String");
		case LIST:
			_needSupport = true;
			return textType("List<" + text(newShapeType(shape.element, source)) + ">");
		case MAP:
		case SORTEDMAP:
			_needSupport = true;
			return textType((shape.kind == Shape.parse("Map(String,String)").kind ? "Map<" : "SortedMap<")
					+ text(newShapeType(shape.key, source)) + ", " + text(newShapeType(shape.element, source)) + ">");
		case OBJECT:
			_needSupport = true;
			return textType(shape.className);
		case LONG:
			return Rust_Type.newPrimitiveType("i64");
		case NULLABLE:
			return textType("Option<" + text(newShapeType(shape.element, source)) + ">");
		case TUPLE:
			StringBuilder parts = new StringBuilder();
			for (Shape part : shape.parts) parts.append(text(newShapeType(part, source))).append(", ");
			return textType("(" + (shape.parts.size() == 1 ? parts.toString().trim() : parts.substring(0, Math.max(0, parts.length() - 2))) + ")");
		default:
			throw new RuntimeException("The Rust_Generator cannot write the type " + shape + " at " + source);
		}
	}

	@Override
	public Rust_Expression newShared(Rust_Expression value, AbstractToken source)
	{
		return own(value);
	}

	@Override
	public Rust_Expression newList(Rust_Type element, ArrayList<Rust_Expression> values, AbstractToken source)
	{
		_needSupport = true;
		Rust_Expression vec = Rust_FunctionCall.generateInvocation(null, Rust_Variable.generateVariable("vec"), own(values), null, source);
		((Rust_FunctionCall) vec.getWhich()).bang.setPresent(true);
		return call("List::of", source, vec);
	}

	@Override
	public Rust_Expression newListSize(Rust_Expression list, AbstractToken source)
	{
		return method(list, "len", source);
	}

	@Override
	public Rust_Expression newListGet(Rust_Expression list, Rust_Expression index, AbstractToken source)
	{
		return method(list, "get", source, index);
	}

	@Override
	public Rust_Statement newListSet(Rust_Expression list, Rust_Expression index, Rust_Expression value, AbstractToken source)
	{
		return newExpressionStatement(method(list, "set", source, index, own(value)), source);
	}

	@Override
	public Rust_Statement newListAdd(Rust_Expression list, Rust_Expression value, AbstractToken source)
	{
		return newExpressionStatement(method(list, "push", source, own(value)), source);
	}

	@Override
	public Rust_Expression newListRemoveAt(Rust_Expression list, Rust_Expression index, AbstractToken source)
	{
		return method(list, "remove", source, index);
	}

	@Override
	public Rust_Expression newListContains(Rust_Expression list, Rust_Expression value, AbstractToken source)
	{
		return method(list, "contains", source, own(value));
	}

	@Override
	public Rust_Expression newListSorted(Rust_Expression list, Shape element, AbstractToken source)
	{
		return method(list, "sorted", source);
	}

	@Override
	public Rust_Expression newListReversed(Rust_Expression list, AbstractToken source)
	{
		return method(list, "reversed", source);
	}

	@Override
	public Rust_Expression newListSlice(Rust_Expression list, Rust_Expression first, Rust_Expression limit, AbstractToken source)
	{
		return method(list, "slice", source, first, limit == null ? newListSize(list, source) : limit);
	}

	@Override
	public Rust_Expression newListJoin(Rust_Expression list, Rust_Expression separator, AbstractToken source)
	{
		return method(list, "join", source, separator.getWhich() instanceof Rust_Literal ? separator : Rust_BorrowExpression.generateBorrow(separator, source));
	}

	@Override
	public Rust_Expression newSplit(Rust_Expression string, Rust_Expression separator, AbstractToken source)
	{
		_needSupport = true;
		if (separator == null) return call("words_of", source, own(string));
		return call("split_of", source, own(string), own(separator));
	}

	@Override
	public Rust_Statement newForEachInList(String name, Rust_Expression list, ArrayList<Rust_Statement> body, AbstractToken source)
	{
		return newForEachStatement(new ArrayList<String>(java.util.Arrays.asList(name)), method(list, "iter", source), body, source);
	}

	@Override
	public Rust_Expression newMap(Rust_Type key, Rust_Type value, MapOrder order, AbstractToken source)
	{
		_needSupport = true;
		return call((order == MapOrder.SORTED ? "SortedMap" : "Map") + "::<" + text(key) + ", " + text(value) + ">::new", source);
	}

	@Override
	public Rust_Expression newMapSize(Rust_Expression map, AbstractToken source)
	{
		return method(map, "len", source);
	}

	@Override
	public Rust_Expression newMapGet(Rust_Expression map, Rust_Expression key, AbstractToken source)
	{
		return method(method(map, "get", source, own(key)), "unwrap", source);
	}

	@Override
	public Rust_Expression newMapGetOrDefault(Rust_Expression map, Rust_Expression key, Rust_Expression otherwise, AbstractToken source)
	{
		return method(method(map, "get", source, own(key)), "unwrap_or", source, own(otherwise));
	}

	@Override
	public Rust_Statement newMapPut(Rust_Expression map, Rust_Expression key, Rust_Expression value, AbstractToken source)
	{
		return newExpressionStatement(method(map, "insert", source, own(key), own(value)), source);
	}

	@Override
	public Rust_Expression newMapContains(Rust_Expression map, Rust_Expression key, AbstractToken source)
	{
		return method(map, "contains", source, own(key));
	}

	@Override
	public Rust_Statement newMapRemove(Rust_Expression map, Rust_Expression key, AbstractToken source)
	{
		return newExpressionStatement(method(map, "remove", source, own(key)), source);
	}

	@Override
	public Rust_Expression newMapKeys(Rust_Expression map, MapOrder order, AbstractToken source)
	{
		if (order == MapOrder.JAVA_HASH) return javaOrder("java_keys", map, source);
		return method(map, "keys", source);
	}

	@Override
	public Rust_Expression newMapValues(Rust_Expression map, MapOrder order, AbstractToken source)
	{
		if (order == MapOrder.JAVA_HASH) return javaOrder("java_values", map, source);
		return method(map, "values", source);
	}

	@Override
	public Rust_Statement newForEachInMap(String key, String value, Rust_Expression map, MapOrder order, ArrayList<Rust_Statement> body, AbstractToken source)
	{
		Rust_Expression entries = order == MapOrder.JAVA_HASH ? javaOrder("java_entries", map, source) : method(map, "entries", source);
		return newForEachStatement(new ArrayList<String>(java.util.Arrays.asList(key, value)), entries, body, source);
	}

	private Rust_Expression javaOrder(String function, Rust_Expression map, AbstractToken source)
	{
		_library.need("JavaOrder");
		return call(function, source, method(map, "entries", source));
	}

	@Override
	public void addClass(String name, String base, AbstractToken source)
	{
		_needSupport = true;
		_currentClass = new ClassDecl();
		_currentClass.name = name;
		if (base != null)
		{
			_currentClass.base = _classes.get(base);
			if (_currentClass.base == null) throw new RuntimeException("The class " + base + " must be added before " + name);
		}
		_classes.put(name, _currentClass);
	}

	@Override
	public void addField(String name, Rust_Type type, AbstractToken source)
	{
		_currentClass.fields.put(Rust_Variable.rustName(name), text(type));
	}

	@Override
	public void addConstructor(AbstractToken source)
	{
		boolean canThrow = _throwing.contains(_currentClass.name);
		String name = "init_" + _currentClass.name.toLowerCase();
		_previousFunction = _currentFunction;
		_currentFunction = new Rust_Function();
		_currentReturnType = "()";
		_currentThrows = canThrow;
		_currentFunction.newRustFunction(canThrow ? textType("Result<(), Thrown>") : null, name);
		_currentClass.addMethod(name, _currentFunction, "()", canThrow);
		_currentClass.constructor = _currentClass.methods.get(name);
	}

	@Override
	public void doneClass()
	{
		Boolean early = _usedEarly.get(_currentClass.name);
		if (early != null && early != constructorThrows(_currentClass))
			throw new RuntimeException("setThrowing must name " + _currentClass.name + ", whose constructor can throw and which is used before it is added");
		_currentClass = null;
	}

	@Override
	public Rust_Expression newObject(String className, ArrayList<Rust_Expression> args, AbstractToken source)
	{
		boolean canThrow = constructorThrows(_classes.get(className));
		if (!_classes.containsKey(className))
		{
			// Two classes can make each other, so one is used before it is added
			canThrow = _throwing.contains(className);
			_usedEarly.put(className, canThrow);
		}
		return tried(canThrow, call("new_" + className.toLowerCase(), source, own(args).toArray(new Rust_Expression[0])));
	}

	private final java.util.HashMap<String, Boolean> _usedEarly = new java.util.HashMap<String, Boolean>();

	private boolean constructorThrows(ClassDecl cls)
	{
		return cls != null && _throwing.contains(cls.constructorOwner().name);
	}

	@Override
	public Rust_Expression newThis(AbstractToken source)
	{
		return textExpression("self");
	}

	@Override
	public Rust_Expression newFieldGet(Rust_Expression object, String field, AbstractToken source)
	{
		return method(fieldOf(object, field, source), "get", source);
	}

	private static Rust_Expression fieldOf(Rust_Expression object, String field, AbstractToken source)
	{
		Rust_Subfield sub = new Rust_Subfield();
		sub.left = object;
		sub.dot = new PunctuationPeriod();
		sub.right = textExpression(Rust_Variable.rustName(field));
		sub.setTransformationSource(source);
		return wrapExpression(sub);
	}

	@Override
	public Rust_Statement newFieldSet(Rust_Expression object, String field, Rust_Expression value, AbstractToken source)
	{
		return newExpressionStatement(method(fieldOf(object, field, source), "set", source, own(value)), source);
	}

	@Override
	public Rust_Expression newMethodCall(Rust_Expression object, String method, ArrayList<Rust_Expression> args, AbstractToken source)
	{
		return tried(throwsSomewhere(method), Rust_MethodCall.generateMethodCall(object, Rust_Variable.rustMethodName(method), own(args), source));
	}

	@Override
	public Rust_Statement newSuperConstructor(ArrayList<Rust_Expression> args, AbstractToken source)
	{
		ClassDecl owner = _currentClass.base == null ? null : _currentClass.base.constructorOwner();
		if (owner == null || owner.constructor == null) return null;
		return newExpressionStatement(tried(_throwing.contains(owner.name),
				Rust_MethodCall.generateMethodCall(newThis(source), "init_" + owner.name.toLowerCase(), own(args), source)), source);
	}

	@Override
	public Rust_Expression newSuperCall(String method, ArrayList<Rust_Expression> args, AbstractToken source)
	{
		boolean canThrow = throwsSomewhere(method);
		method = Rust_Variable.rustMethodName(method);
		ClassDecl owner = _currentClass.base == null ? null : _currentClass.base.owner(method);
		if (owner == null) throw new RuntimeException("No base of " + _currentClass.name + " has a method " + method);
		_superCalled.add(owner.name + "." + method);
		return tried(canThrow, Rust_MethodCall.generateMethodCall(newThis(source), ownName(owner, method), own(args), source));
	}

	private static String ownName(ClassDecl owner, String method)
	{
		return owner.name.toLowerCase() + "_" + method;
	}

	@Override
	public void setThrowing(java.util.Set<String> names)
	{
		_throwing.addAll(names);
		for (String name : names) if (name.indexOf('.') < 0) _throwingCalls.add(Rust_Variable.rustName(name));
	}

	@Override
	public Rust_Statement newThrow(String kind, Rust_Expression message, AbstractToken source)
	{
		_needSupport = true;
		Rust_Expression thrown = call("Thrown::new", source, newLiteralExpression(kind, source), own(message));
		return Rust_ReturnStatement.generateReturn(call("Err", source, thrown), source);
	}

	@Override
	public Rust_Statement newTry(ArrayList<Rust_Statement> body, ArrayList<Catch<Rust_Statement>> catches,
			ArrayList<Rust_Statement> finallyBody, AbstractToken source)
	{
		_needSupport = true;
		if (finallyBody != null)
		{
			// The try and its catches, then the finally, then whatever they ended with
			ArrayList<Rust_Statement> inner = catches.isEmpty() ? body
					: new ArrayList<Rust_Statement>(java.util.Arrays.asList(newTry(body, catches, null, source)));
			Rust_Statement whole = newTry(inner, new ArrayList<Catch<Rust_Statement>>(), null, source);
			((Rust_TryStatement) whole.getWhich()).setBetween(newBlockStatement(finallyBody, source));
			return whole;
		}

		String caught = "problem";
		for (Catch<Rust_Statement> one : catches)
		{
			if (one.name != null) caught = Rust_Variable.rustName(one.name);
		}
		Rust_Statement handler = newBlockStatement(new ArrayList<Rust_Statement>(java.util.Arrays.asList(
				Rust_ReturnStatement.generateReturn(call("Err", source, textExpression(caught)), source))), source);
		for (int i = catches.size() - 1; i >= 0; i--)
		{
			Catch<Rust_Statement> one = catches.get(i);
			if (one.name != null && !Rust_Variable.rustName(one.name).equals(caught)) throw new RuntimeException("The Rust_Generator needs one name for all the catches of a try");
			if (one.kinds.isEmpty())
			{
				handler = newBlockStatement(one.body, source);
				continue;
			}
			StringBuilder test = new StringBuilder();
			for (String kind : one.kinds) test.append(test.length() == 0 ? "" : " || ").append(caught).append(".kind == \"").append(kind).append("\"");
			handler = newBlockStatement(new ArrayList<Rust_Statement>(java.util.Arrays.asList(
					newIfStatement(textExpression(test.toString()), one.body, new ArrayList<Rust_Statement>(java.util.Arrays.asList(handler)), source))), source);
		}

		ArrayList<Rust_Statement> closure = new ArrayList<Rust_Statement>(body);
		boolean flow = returnFromTry(closure);
		closure.add(textStatement("Ok(None)"));
		Rust_Statement whole = Rust_TryStatement.generateTry(newBlockStatement(closure, source), _currentReturnType,
				_currentThrows ? "return Ok(value)" : "return value", caught, handler, source);
		if (flow) ((Rust_TryStatement) whole.getWhich()).setFlow();
		return whole;
	}

	/** What to do with the statements in a piece of the program that is about to become a closure */
	private interface Visitor
	{
		/** False: do not look inside. inLoop: a break or continue here is for a loop in the piece itself. */
		boolean visit(AbstractToken token, boolean inLoop);
	}

	private static void walk(AbstractToken token, boolean inLoop, Visitor visitor)
	{
		if (token == null || token instanceof Rust_Closure || !visitor.visit(token, inLoop)) return;
		inLoop |= token instanceof Rust_WhileStatement || token instanceof Rust_ForStatement || token instanceof Rust_ForEachStatement;
		if (token instanceof com.eagle.tokens.TokenChooser) walk(((com.eagle.tokens.TokenChooser) token).getWhich(), inLoop, visitor);
		else if (token instanceof TokenList)
		{
			for (Object one : ((TokenList<?>) token)._elements) walk((AbstractToken) one, inLoop, visitor);
		}
		else if (token instanceof SeparatedList)
		{
			SeparatedList<?, ?> list = (SeparatedList<?, ?>) token;
			for (int i = 0; i < list.getPrimaryCount(); i++) walk(list.getPrimaryElement(i), inLoop, visitor);
		}
		else if (token instanceof com.eagle.tokens.TokenSequence)
		{
			for (java.lang.reflect.Field field : token.getClass().getFields())
			{
				try
				{
					if (!java.lang.reflect.Modifier.isStatic(field.getModifiers()) && AbstractToken.class.isAssignableFrom(field.getType())
							&& field.isAnnotationPresent(com.eagle.tokens.TokenSequence.S.class))
						walk((AbstractToken) field.get(token), inLoop, visitor);
				}
				catch (IllegalAccessException ex)
				{
					throw new RuntimeException(ex);
				}
			}
		}
	}

	/** The value a return gives back, without the Ok of a function that can throw; null: none. An Err is not one. */
	private Rust_Expression returned(Rust_ReturnStatement ret)
	{
		Rust_Expression value = ret.expr != null && ret.expr.getWhich() != null ? ret.expr : null;
		if (value != null && _currentThrows && isCallOf("Ok", value)) return ((Rust_FunctionCall) value.getWhich()).argList.getPrimaryElement(0);
		return value;
	}

	private static boolean isCallOf(String function, Rust_Expression value)
	{
		return value != null && value.getWhich() instanceof Rust_FunctionCall && text(((Rust_FunctionCall) value.getWhich()).what).equals(function);
	}

	private static Rust_Statement leave(String how)
	{
		return textStatement("return Ok(Some(Flow::" + how + "));");
	}

	// A return in the body of a try leaves the closure with Ok(Some(value)); a throw, Err(...), stays.
	// With a break or continue for a loop outside, all three leave as a Flow. True: there is one.
	private boolean returnFromTry(ArrayList<Rust_Statement> body)
	{
		final boolean[] flow = { false };
		for (Rust_Statement stmt : body)
		{
			walk(stmt, false, (token, inLoop) ->
			{
				flow[0] |= !inLoop && (token instanceof Rust_BreakStatement || token instanceof Rust_ContinueStatement
						|| token instanceof Rust_TryStatement && ((Rust_TryStatement) token).hasFlow());
				return true;
			});
		}
		if (flow[0]) _library.need("Flow");
		for (Rust_Statement stmt : body)
		{
			walk(stmt, false, (token, inLoop) ->
			{
				if (token instanceof Rust_TryStatement)
				{
					// Its own body is a closure already; its handler is part of this one
					Rust_TryStatement inner = (Rust_TryStatement) token;
					inner.setOnReturn(flow[0] ? "return Ok(Some(Flow::Return(value)))" : "return Ok(Some(value))");
					if (inner.hasFlow() && !inLoop) inner.setInTry();
					leaveWith(inner.handler, inLoop, flow[0]);
					if (inner.between != null) leaveWith(inner.between, inLoop, flow[0]);
					return false;
				}
				return leaving(token, inLoop, flow[0]);
			});
		}
		return flow[0];
	}

	private void leaveWith(Rust_Statement part, boolean inLoop, boolean flow)
	{
		walk(part, inLoop, (token, loop) -> leaving(token, loop, flow));
	}

	private boolean leaving(AbstractToken token, boolean inLoop, boolean flow)
	{
		if (token instanceof Rust_Statement && flow && !inLoop)
		{
			Rust_Statement stmt = (Rust_Statement) token;
			if (stmt.getWhich() instanceof Rust_BreakStatement) stmt.setWhich(leave("Break").getWhich());
			else if (stmt.getWhich() instanceof Rust_ContinueStatement) stmt.setWhich(leave("Continue").getWhich());
		}
		if (token instanceof Rust_ReturnStatement)
		{
			Rust_ReturnStatement ret = (Rust_ReturnStatement) token;
			if (isCallOf("Err", ret.expr)) return false;
			Rust_Expression value = returned(ret);
			value = value == null ? textExpression("()") : own(value);
			if (flow) value = call("Flow::Return", null, value);
			ret.expr = call("Ok", null, call("Some", null, value));
			ret.expr.setPresent(true);
			return false;
		}
		return true;
	}

	// A function value's own return is not the return of the function it is written in
	private void returnFromFunctionValue(Rust_Statement stmt)
	{
		walk(stmt, false, (token, inLoop) ->
		{
			if (token instanceof Rust_Tried || token instanceof Rust_TryStatement)
				throw new RuntimeException("The Rust_Generator has no word for a function value that can throw or catch yet");
			if (token instanceof Rust_ReturnStatement)
			{
				Rust_ReturnStatement ret = (Rust_ReturnStatement) token;
				if (isCallOf("Err", ret.expr)) throw new RuntimeException("The Rust_Generator has no word for a function value that can throw yet");
				ret.expr = returned(ret);
				if (ret.expr != null && text(ret.expr).equals("()")) ret.expr = null;
			}
			return true;
		});
	}

	// Every i32 is an i64: the types, the casts and the support code, never the text of a string
	private static void widen(AbstractToken token)
	{
		walkAll(token, new java.util.IdentityHashMap<AbstractToken, Boolean>());
	}

	private static void walkAll(AbstractToken token, java.util.IdentityHashMap<AbstractToken, Boolean> seen)
	{
		if (token == null || seen.put(token, true) != null) return;
		if (token instanceof Rust_TypePrimitive)
		{
			Rust_TypePrimitive type = (Rust_TypePrimitive) token;
			if (type.PRIMITIVE.getValue().equals("i32")) type.PRIMITIVE.setValue("i64");
		}
		else if (token instanceof Rust_GeneratedText)
		{
			((Rust_GeneratedText) token).setValue(token.toString().replaceAll("\\bi32\\b", "i64"));
		}
		else if (token instanceof Rust_Identifier_Reference)
		{
			// Map::<i32, i32>::new is one name
			((Rust_Identifier_Reference) token).setValue(((Rust_Identifier_Reference) token).getValue().replaceAll("\\bi32\\b", "i64"));
		}
		else if (token instanceof com.eagle.tokens.TokenChooser) walkAll(((com.eagle.tokens.TokenChooser) token).getWhich(), seen);
		else if (token instanceof TokenList)
		{
			if (((TokenList<?>) token)._elements != null) for (Object one : ((TokenList<?>) token)._elements) walkAll((AbstractToken) one, seen);
		}
		else if (token instanceof SeparatedList)
		{
			SeparatedList<?, ?> list = (SeparatedList<?, ?>) token;
			for (int i = 0; i < list.getPrimaryCount(); i++) walkAll(list.getPrimaryElement(i), seen);
		}
		else if (token instanceof com.eagle.tokens.TokenSequence)
		{
			for (java.lang.reflect.Field field : token.getClass().getFields())
			{
				try
				{
					if (!java.lang.reflect.Modifier.isStatic(field.getModifiers()) && AbstractToken.class.isAssignableFrom(field.getType())
							&& field.isAnnotationPresent(com.eagle.tokens.TokenSequence.S.class))
						walkAll((AbstractToken) field.get(token), seen);
				}
				catch (IllegalAccessException ex)
				{
					throw new RuntimeException(ex);
				}
			}
		}
	}

	@Override
	public Rust_Expression newExceptionMessage(String name, AbstractToken source)
	{
		return textExpression(Rust_Variable.rustName(name) + ".message.clone()");
	}

	private void addText(String text)
	{
		Rust_TopElement element = new Rust_TopElement();
		element.setWhich(new Rust_GeneratedText(text));
		_program.addTopElement(element);
	}

	/** What can only be written once every class is known; and main's caller, when main can throw */
	private void finishObjects()
	{
		if (_mainThrows)
		{
			_needSupport = true;
			addText("\nfn main() {\n  if let Err(problem) = run_main() {\n    eprintln!(\"{}: {}\", problem.kind, problem.message);\n    std::process::exit(1);\n  }\n}\n");
			_mainThrows = false;
		}
		for (ClassDecl root : _classes.values())
		{
			if (root.base == null) finishFamily(root);
		}
		_classes.clear();
		StringBuilder parts = new StringBuilder();
		for (String line : _library.text().split("\n"))
		{
			// Written once for each size of whole number, and here there is only one size
			if (!(_wide && line.endsWith(" // narrow"))) parts.append(line.replace(" // narrow", "")).append("\n");
		}
		if (_needSupport || parts.length() > 1)
		{
			addText(Rust_GeneratedText.SUPPORT.replace("/*PARTS*/", parts.toString().trim().isEmpty() ? "" : "\n" + parts));
		}
		_needSupport = false;
		if (_wide) widen(_program);
	}

	private void finishFamily(ClassDecl root)
	{
		ArrayList<ClassDecl> family = new ArrayList<ClassDecl>();
		for (ClassDecl cls : _classes.values())
		{
			if (cls.root() == root) family.add(cls);
		}
		String fieldsName = root.name + "Fields";
		String tag = root.name + "Class";

		StringBuilder sb = new StringBuilder("\n#[derive(Clone, Copy, PartialEq)]\nenum " + tag + " { ");
		for (ClassDecl cls : family) sb.append(cls == root ? "" : ", ").append(cls.name);
		sb.append(" }\nstruct " + fieldsName + " {\n  class: " + tag + ",\n");
		java.util.LinkedHashMap<String, String> fields = new java.util.LinkedHashMap<String, String>();
		for (ClassDecl cls : family)
		{
			for (java.util.Map.Entry<String, String> field : cls.fields.entrySet())
			{
				String before = fields.put(field.getKey(), field.getValue());
				if (before != null && !before.equals(field.getValue()))
				{
					throw new RuntimeException("The Rust_Generator keeps one field " + field.getKey() + " for all of " + root.name + ", not a " + before + " and a " + field.getValue());
				}
			}
		}
		for (java.util.Map.Entry<String, String> field : fields.entrySet()) sb.append("  " + field.getKey() + ": Field<" + field.getValue() + ">,\n");
		sb.append("}\nimpl PartialEq for " + fieldsName + " { fn eq(&self, other: &Self) -> bool { std::ptr::eq(self, other) } }\n");
		for (ClassDecl cls : family) sb.append("type " + cls.name + " = Rc<" + fieldsName + ">;\n");
		for (ClassDecl cls : family)
		{
			ClassDecl from = cls.constructorOwner();
			MethodDecl init = from.constructor;
			boolean canThrow = init != null && init.canThrow;
			sb.append("fn new_" + cls.name.toLowerCase() + "(" + (init == null ? "" : init.declared()) + ") -> "
					+ (canThrow ? "Result<" + cls.name + ", Thrown>" : cls.name) + " {\n  let object = Rc::new(" + fieldsName + " { class: " + tag + "::" + cls.name);
			for (String field : fields.keySet()) sb.append(", " + field + ": Default::default()");
			sb.append(" });\n");
			if (init != null) sb.append("  object.init_" + from.name.toLowerCase() + "(" + init.passed() + ")" + (canThrow ? "?" : "") + ";\n");
			sb.append(canThrow ? "  Ok(object)\n}\n" : "  object\n}\n");
		}

		// A method that more than one class has, or that a subclass calls by name, is chosen by the tag
		StringBuilder choices = new StringBuilder();
		TokenList<Rust_Function> functions = new TokenList<Rust_Function>();
		functions.setPresent(true);
		java.util.LinkedHashSet<String> names = new java.util.LinkedHashSet<String>();
		for (ClassDecl cls : family) names.addAll(cls.methods.keySet());
		for (String name : names)
		{
			ArrayList<ClassDecl> owners = new ArrayList<ClassDecl>();
			boolean named = false;
			for (ClassDecl cls : family)
			{
				if (!cls.methods.containsKey(name)) continue;
				owners.add(cls);
				named |= _superCalled.contains(cls.name + "." + name);
			}
			MethodDecl first = owners.get(0).methods.get(name);
			boolean choose = owners.size() > 1 || named;
			for (ClassDecl owner : owners)
			{
				MethodDecl decl = owner.methods.get(name);
				if (choose) decl.function.id.setValue(ownName(owner, name));
				if (!decl.returnType.equals(first.returnType) || !decl.paramTypes.equals(first.paramTypes))
				{
					throw new RuntimeException("The Rust_Generator needs one signature for " + name + " in " + owners.get(0).name + " and " + owner.name);
				}
				functions.addToken(decl.function);
			}
			if (!choose) continue;
			String returns = first.canThrow ? "Result<" + first.returnType + ", Thrown>" : first.returnType;
			choices.append("fn " + name + "(self: &Rc<Self>" + (first.params.isEmpty() ? "" : ", " + first.declared()) + ")"
					+ (returns.equals("()") ? "" : " -> " + returns) + " {\n  match self.class {\n");
			for (ClassDecl cls : family)
			{
				ClassDecl owner = cls.owner(name);
				choices.append("    " + tag + "::" + cls.name + " => "
						+ (owner == null ? "panic!(\"" + cls.name + " has no method " + name + "\")" : "self." + ownName(owner, name) + "(" + first.passed() + ")") + ",\n");
			}
			choices.append("  }\n}\n");
		}
		if (_asksForClass)
		{
			choices.append("fn class_name(&self) -> String {\n  match self.class {\n");
			for (ClassDecl cls : family) choices.append("    " + tag + "::" + cls.name + " => \"" + cls.name + "\".to_string(),\n");
			choices.append("  }\n}\nfn is_instance(&self, name: &str) -> bool {\n  match self.class {\n");
			for (ClassDecl cls : family)
			{
				StringBuilder bases = new StringBuilder();
				for (ClassDecl base = cls; base != null; base = base.base) bases.append(bases.length() == 0 ? "" : ", ").append("\"" + base.name + "\"");
				choices.append("    " + tag + "::" + cls.name + " => [" + bases + "].contains(&name),\n");
			}
			choices.append("  }\n}\n");
		}
		sb.append("#[allow(dead_code)]\nimpl " + fieldsName + " {\n" + choices);
		addText(sb.toString());
		for (Rust_Function function : functions._elements)
		{
			Rust_TopElement element = new Rust_TopElement();
			element.setWhich(function);
			_program.addTopElement(element);
		}
		addText("\n}\n");
	}

	// ================ The second set of words (Dec 2026) ================

	private boolean _asksForClass = false;

	/** A string to look at: a variable is lent, anything else is there for the taking */
	private static Rust_Expression lend(Rust_Expression value)
	{
		return value.getWhich() instanceof Rust_VariableExpression ? Rust_BorrowExpression.generateBorrow(value, null) : value;
	}

	private static Rust_Expression parens(Rust_Expression value)
	{
		AbstractToken which = value.getWhich();
		boolean simple = which instanceof Rust_VariableExpression || which instanceof Rust_FunctionCall || which instanceof Rust_Number
				|| which instanceof Rust_Subfield || which instanceof Rust_ParenthesizedExpression || which instanceof Rust_GeneratedText;
		return simple ? value : Rust_ParenthesizedExpression.generateParentheses(value, null);
	}

	/** 2 where a Double is wanted is 2.0 */
	private Rust_Expression asDouble(Rust_Expression value)
	{
		if (!(value.getWhich() instanceof Rust_Number)) return value;
		String number = ((Rust_Number) value.getWhich()).getValue();
		return number.matches("-?[0-9]+") ? newNumberExpression(number + ".0", null) : value;
	}

	private Rust_Expression arithmetic(Rust_Expression left, MultiplicativeEnum op, Rust_Expression right, AbstractToken source)
	{
		return Rust_ParenthesizedExpression.generateParentheses(newMultiplicativeExpression(parens(left), op, parens(right), source), source);
	}

	private Rust_Expression cast(Rust_Expression value, String type, AbstractToken source)
	{
		return Rust_ParenthesizedExpression.generateParentheses(
				Rust_AsExpression.generateAsExpr(value, Rust_Type.newPrimitiveType(type), source), source);
	}

	private static boolean isText(Operation op, int arg)
	{
		switch (op)
		{
		case TEXT_FROM_CHAR_CODE:
			return false;
		case TEXT_PAD_START: case TEXT_PAD_END:
			return arg != 1;
		case TEXT_CONTAINS: case TEXT_STARTS: case TEXT_ENDS: case TEXT_REPLACE_FIRST: case TEXT_REPLACE_ALL: case TEXT_LAST_INDEX_OF: case TEXT_COMPARE:
			return true;
		case TEXT_INDEX_OF:
			return arg < 2;
		case GROUP_THOUSANDS: case DECIMAL_TO_DOUBLE:
		case DECIMAL_ADD: case DECIMAL_SUBTRACT: case DECIMAL_MULTIPLY: case DECIMAL_DIVIDE: case DECIMAL_REMAINDER: case DECIMAL_COMPARE:
			return true;
		case DECIMAL_ROUND: case DECIMAL_FIXED:
			return arg != 1;
		default:
			return arg == 0 && op.name().startsWith("TEXT_");
		}
	}

	@Override
	public Rust_Expression newOperation(Operation op, ArrayList<Rust_Expression> args, AbstractToken source)
	{
		if (args.size() != op.arity) throw new RuntimeException(op + " takes " + op.arity + " arguments, not " + args.size());
		Rust_Expression a = args.isEmpty() ? null : args.get(0);
		Rust_Expression b = args.size() > 1 ? args.get(1) : null;
		Rust_Expression c = args.size() > 2 ? args.get(2) : null;
		switch (op)
		{
		case SQRT: case EXP: case LOG10: case LOG2: case SIN: case COS: case TAN: case ASIN: case ACOS: case ATAN: case FLOOR: case ABS:
			return call("f64::" + op.name().toLowerCase(), source, asDouble(a));
		case LOG: return call("f64::ln", source, asDouble(a));
		case CEILING: return call("f64::ceil", source, asDouble(a));
		case TRUNCATE: return call("f64::trunc", source, asDouble(a));
		case ROUND_HALF_EVEN: return call("f64::round_ties_even", source, asDouble(a));
		case POW: return call("f64::powf", source, asDouble(a), asDouble(b));
		case ATAN2: case HYPOT: case MIN: case MAX:
			return call("f64::" + op.name().toLowerCase(), source, asDouble(a), asDouble(b));
		case DIVIDE: return arithmetic(asDouble(a), MultiplicativeEnum.DIVIDE_TRUNCATE, asDouble(b), source); // Of two f64, so not truncated
		case REMAINDER: return arithmetic(asDouble(a), MultiplicativeEnum.REMAINDER, asDouble(b), source);
		case INTEGER_DIVIDE: return arithmetic(a, MultiplicativeEnum.DIVIDE_TRUNCATE, b, source);
		case INTEGER_REMAINDER: return arithmetic(a, MultiplicativeEnum.REMAINDER, b, source);
		case INTEGER_MIN: return call("std::cmp::min", source, a, b);
		case INTEGER_MAX: return call("std::cmp::max", source, a, b);
		case INTEGER_TO_DOUBLE: return cast(a, "f64", source);
		case INTEGER_TO_LONG: case DOUBLE_TO_LONG: return cast(a, "i64", source);
		case DOUBLE_TO_INTEGER: return cast(asDouble(a), "i32", source);
		case LIST_SAME:
			_needSupport = true;
			return Rust_ParenthesizedExpression.generateParentheses(
					Rust_RelationalExpression.generateRelational(null, a, RelationalEnum.EQUALS, b, source), source);
		case LIST_INSERT: _library.need(op.name()); return method(a, "insert", source, b, own(c));
		case LIST_ADD_ALL: _library.need(op.name()); return method(a, "add_all", source, own(b));
		case LIST_CLEAR: case MAP_CLEAR: _library.need(op.name()); return method(a, "clear", source);
		case LIST_REVERSE: _library.need(op.name()); return method(a, "reverse", source);
		case LIST_INDEX_OF: _library.need(op.name()); return method(a, "index_of", source, own(b));
		case LIST_COPY: case MAP_COPY: _library.need(op.name()); return method(a, "copy", source);
		case LIST_REPEAT: _library.need(op.name()); return method(a, "repeated", source, b);
		default:
			_library.need(op.name());
			Rust_Expression[] given = new Rust_Expression[args.size()];
			for (int i = 0; i < given.length; i++)
			{
				given[i] = isText(op, i) ? lend(args.get(i)) : args.get(i);
				if (i == 0 && (op.name().startsWith("DOUBLE_TEXT") || op.name().startsWith("FIXED") || op == Operation.ROUND_HALF_UP || op == Operation.DECIMAL_FROM_DOUBLE)) given[i] = asDouble(given[i]);
			}
			return call(op.name().toLowerCase(), source, given);
		}
	}

	@Override
	public void setWideIntegers()
	{
		_wide = true;
	}

	@Override
	public Rust_Statement newContinueStatement(AbstractToken source)
	{
		return Rust_ContinueStatement.generateContinue(source);
	}

	@Override
	public Rust_Expression newBlockExpression(ArrayList<Rust_Statement> stmts, Rust_Expression value, AbstractToken source)
	{
		if (stmts.isEmpty()) return value;
		Rust_BlockExpression block = new Rust_BlockExpression(stmts, own(value));
		block.setTransformationSource(source);
		return wrapExpression(block);
	}

	@Override
	public Rust_Statement newUnreachable(String message, AbstractToken source)
	{
		Rust_Expression panic = Rust_FunctionCall.generateInvocation(null, Rust_Variable.generateVariable("panic"),
				args(newLiteralExpression("{}", source), newLiteralExpression(message, source)), null, source);
		((Rust_FunctionCall) panic.getWhich()).bang.setPresent(true);
		return newExpressionStatement(panic, source);
	}

	@Override
	public Rust_Expression newNull(Rust_Type inner, AbstractToken source)
	{
		return textExpression("None::<" + text(inner) + ">");
	}

	@Override
	public Rust_Expression newNullable(Rust_Expression value, AbstractToken source)
	{
		return call("Some", source, own(value));
	}

	@Override
	public Rust_Expression newIsNull(Rust_Expression nullable, AbstractToken source)
	{
		return method(nullable, "is_none", source);
	}

	@Override
	public Rust_Expression newNotNull(Rust_Expression nullable, AbstractToken source)
	{
		return method(own(nullable), "unwrap", source);
	}

	@Override
	public Rust_Expression newNullOrElse(Rust_Expression nullable, Rust_Expression otherwise, AbstractToken source)
	{
		return method(own(nullable), "unwrap_or", source, own(otherwise));
	}

	@Override
	public Rust_Expression newMapFind(Rust_Expression map, Rust_Expression key, AbstractToken source)
	{
		return method(map, "get", source, own(key));
	}

	@Override
	public void addGlobal(String name, Rust_Type type, AbstractToken source)
	{
		_needSupport = true;
		_library.need("Global");
		if (!_globals.add(name.toUpperCase())) throw new RuntimeException("Two variables of the whole program are called " + name);
		addText("\nthread_local! { static " + name.toUpperCase() + ": Field<" + text(type) + "> = Field::default(); }\n");
	}

	@Override
	public Rust_Expression newGlobalGet(String name, AbstractToken source)
	{
		return call("global", source, textExpression("&" + name.toUpperCase()));
	}

	@Override
	public Rust_Statement newGlobalSet(String name, Rust_Expression value, AbstractToken source)
	{
		return newExpressionStatement(call("set_global", source, textExpression("&" + name.toUpperCase()), own(value)), source);
	}

	// Then the function value gives a Result, and the sort stops at the first error
	private static boolean canThrow(Rust_Expression value)
	{
		boolean[] found = { false };
		walk(value, false, (token, inLoop) ->
		{
			found[0] |= token instanceof Rust_Tried;
			return true;
		});
		return found[0];
	}

	@Override
	public Rust_Statement newListSortByKey(Rust_Expression list, String name, Rust_Type element, Rust_Expression key, boolean descending, AbstractToken source)
	{
		_library.need("Order");
		Rust_Expression by = Rust_Closure.generateClosure(new ArrayList<String>(java.util.Arrays.asList(name)),
				new ArrayList<Rust_Type>(java.util.Arrays.asList(element)), null, canThrow(key) ? call("Ok::<_, Thrown>", source, own(key)) : own(key), false, source);
		return newExpressionStatement(tried(canThrow(key), method(list, canThrow(key) ? "try_sort_by_key" : "sort_by_key", source, by,
				textExpression(descending ? "true" : "false"))), source);
	}

	@Override
	public Rust_Statement newListSortByOrder(Rust_Expression list, String first, String second, Rust_Type element, Rust_Expression order, AbstractToken source)
	{
		_library.need("Order");
		Rust_Expression by = Rust_Closure.generateClosure(new ArrayList<String>(java.util.Arrays.asList(first, second)),
				new ArrayList<Rust_Type>(java.util.Arrays.asList(element, element)), null, canThrow(order) ? call("Ok::<_, Thrown>", source, order) : order, false, source);
		return newExpressionStatement(tried(canThrow(order), method(list, canThrow(order) ? "try_sort_by_order" : "sort_by_order", source, by)), source);
	}

	@Override
	public Rust_Expression newTuple(ArrayList<Rust_Expression> values, AbstractToken source)
	{
		if (values.size() == 1) return textExpression("(" + text(own(values.get(0))) + ",)");
		return newTupleExpression(own(values), source);
	}

	@Override
	public Rust_Expression newTupleGet(Rust_Expression tuple, int index, AbstractToken source)
	{
		Rust_Expression element = fieldOf(parens(tuple), "element", source);
		((Rust_Subfield) element.getWhich()).right = textExpression(Integer.toString(index));
		return method(element, "clone", source);
	}

	@Override
	public Rust_Statement newForEachTuple(ArrayList<String> names, Rust_Expression list, ArrayList<Rust_Statement> body, AbstractToken source)
	{
		return newForEachStatement(names, method(list, "iter", source), body, source);
	}

	@Override
	public Rust_Expression newIsInstance(Rust_Expression object, String className, AbstractToken source)
	{
		_asksForClass = true;
		return method(object, "is_instance", source, newLiteralExpression(className, source));
	}

	@Override
	public Rust_Expression newDowncast(Rust_Expression object, String className, AbstractToken source)
	{
		return own(object); // A class and its bases are one type
	}

	@Override
	public Rust_Expression newClassName(Rust_Expression object, AbstractToken source)
	{
		_asksForClass = true;
		return method(object, "class_name", source);
	}

	@Override
	public Rust_Expression newIsSame(Rust_Expression left, Rust_Expression right, AbstractToken source)
	{
		_needSupport = true;
		_library.need("Same");
		return call("is_same", source, isThis(left) ? left : Rust_BorrowExpression.generateBorrow(parens(left), source),
				isThis(right) ? right : Rust_BorrowExpression.generateBorrow(parens(right), source));
	}

	/** self, which is a reference already */
	private static boolean isThis(Rust_Expression value)
	{
		return value.getWhich() instanceof Rust_GeneratedText && ((Rust_GeneratedText) value.getWhich()).getValue().equals("self");
	}

	@Override
	public Rust_Expression newExceptionKind(String name, AbstractToken source)
	{
		return textExpression(Rust_Variable.rustName(name) + ".kind.clone()");
	}

	@Override
	public Rust_Statement newRethrow(String name, AbstractToken source)
	{
		return Rust_ReturnStatement.generateReturn(call("Err", source, textExpression(Rust_Variable.rustName(name) + ".clone()")), source);
	}

	@Override
	public Rust_Statement newThrowObject(String kind, Rust_Expression message, Rust_Expression object, AbstractToken source)
	{
		_needSupport = true;
		Rust_Expression thrown = call("Thrown::with", source, newLiteralExpression(kind, source), own(message), own(object));
		return Rust_ReturnStatement.generateReturn(call("Err", source, thrown), source);
	}

	@Override
	public Rust_Expression newExceptionObject(String name, String className, AbstractToken source)
	{
		return textExpression(Rust_Variable.rustName(name) + ".object::<" + className + ">()");
	}
}
