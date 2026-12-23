// Copyright Eagle Legacy Modernization, 2010-date
// Original author: Steven A. O'Hara, Jul 10, 2011

package com.eagle.programmar.Javascript;

import com.eagle.programmar.Javascript.Expressions.Javascript_AdditiveExpression;
import com.eagle.programmar.Javascript.Expressions.Javascript_NonNullExpression;
import com.eagle.programmar.Javascript.Expressions.Javascript_AsExpression;
import com.eagle.programmar.Javascript.Expressions.Javascript_AssignmentExpression;
import com.eagle.programmar.Javascript.Expressions.Javascript_BitwiseAndExpression;
import com.eagle.programmar.Javascript.Expressions.Javascript_BitwiseNotExpression;
import com.eagle.programmar.Javascript.Expressions.Javascript_BitwiseOrExpression;
import com.eagle.programmar.Javascript.Expressions.Javascript_BuiltInVar;
import com.eagle.programmar.Javascript.Expressions.Javascript_CastExpression;
import com.eagle.programmar.Javascript.Expressions.Javascript_ClassCreationExpression;
import com.eagle.programmar.Javascript.Expressions.Javascript_ClassCreationWithInitializers;
import com.eagle.programmar.Javascript.Expressions.Javascript_ClassCreationWithSubscript;
import com.eagle.programmar.Javascript.Expressions.Javascript_ClassExpr;
import com.eagle.programmar.Javascript.Expressions.Javascript_CommentExpression;
import com.eagle.programmar.Javascript.Expressions.Javascript_DeleteExpression;
import com.eagle.programmar.Javascript.Expressions.Javascript_DotClass;
import com.eagle.programmar.Javascript.Expressions.Javascript_EllipsisExpr;
import com.eagle.programmar.Javascript.Expressions.Javascript_EqualityExpression;
import com.eagle.programmar.Javascript.Expressions.Javascript_ExpressionList;
import com.eagle.programmar.Javascript.Expressions.Javascript_FunctionCall;
import com.eagle.programmar.Javascript.Expressions.Javascript_InExpression;
import com.eagle.programmar.Javascript.Expressions.Javascript_InstanceOfExpression;
import com.eagle.programmar.Javascript.Expressions.Javascript_LogicalAndExpression;
import com.eagle.programmar.Javascript.Expressions.Javascript_LogicalNotExpression;
import com.eagle.programmar.Javascript.Expressions.Javascript_LogicalOrExpression;
import com.eagle.programmar.Javascript.Expressions.Javascript_LogicalXorExpression;
import com.eagle.programmar.Javascript.Expressions.Javascript_MultiplicativeExpression;
import com.eagle.programmar.Javascript.Expressions.Javascript_NegativeExpression;
import com.eagle.programmar.Javascript.Expressions.Javascript_NewNoArgsExpression;
import com.eagle.programmar.Javascript.Expressions.Javascript_NullishExpression;
import com.eagle.programmar.Javascript.Expressions.Javascript_ObjectLiteral;
import com.eagle.programmar.Javascript.Expressions.Javascript_Parenthesized_Expression;
import com.eagle.programmar.Javascript.Expressions.Javascript_PostIncrementExpression;
import com.eagle.programmar.Javascript.Expressions.Javascript_Power_Expression;
import com.eagle.programmar.Javascript.Expressions.Javascript_PreIncrementExpression;
import com.eagle.programmar.Javascript.Expressions.Javascript_RelationalExpression;
import com.eagle.programmar.Javascript.Expressions.Javascript_ShiftExpression;
import com.eagle.programmar.Javascript.Expressions.Javascript_SimpleArray;
import com.eagle.programmar.Javascript.Expressions.Javascript_Subfield;
import com.eagle.programmar.Javascript.Expressions.Javascript_SubfieldKeyword;
import com.eagle.programmar.Javascript.Expressions.Javascript_SubscriptExpression;
import com.eagle.programmar.Javascript.Expressions.Javascript_TemplateExpr;
import com.eagle.programmar.Javascript.Expressions.Javascript_TrueFalseExpression;
import com.eagle.programmar.Javascript.Expressions.Javascript_TypeOfExpr;
import com.eagle.programmar.Javascript.Expressions.Javascript_VariableExpression;
import com.eagle.programmar.Javascript.Expressions.Javascript_VoidExpr;
import com.eagle.programmar.Javascript.Functions.Javascript_AwaitExpr;
import com.eagle.programmar.Javascript.Functions.Javascript_AwaitFunctionCall;
import com.eagle.programmar.Javascript.Functions.Javascript_EvalFunction;
import com.eagle.programmar.Javascript.Functions.Javascript_FunctionExpr;
import com.eagle.programmar.Javascript.Functions.Javascript_LambdaFunction;
import com.eagle.programmar.Javascript.Functions.Javascript_Length;
import com.eagle.programmar.Javascript.Functions.Javascript_MathFloor;
import com.eagle.programmar.Javascript.Functions.Javascript_ParenthesizedFunction;
import com.eagle.programmar.Javascript.Functions.Javascript_StartsWith;
import com.eagle.programmar.Javascript.Functions.Javascript_StrangeFunction;
import com.eagle.programmar.Javascript.Functions.Javascript_StringFunction;
import com.eagle.programmar.Javascript.Terminals.Javascript_HexNumber;
import com.eagle.programmar.Javascript.Terminals.Javascript_Literal;
import com.eagle.programmar.Javascript.Terminals.Javascript_Number;
import com.eagle.programmar.Javascript.Terminals.Javascript_RegularExpression;
import com.eagle.tokens.PrecedenceChooser;
import com.eagle.tokens.PrecedenceOperator;
import com.eagle.tokens.PrecedenceOperator.AllowedPrecedence;
import com.eagle.tokens.interfaces.AbstractExpression;

public class Javascript_Expression extends PrecedenceChooser implements AbstractExpression
{
	private static OperatorList _operators = new OperatorList();

	public Javascript_Expression()
	{
		super(_operators);
	}

	public Javascript_Expression(PrecedenceOperator token, AllowedPrecedence allowed)
	{
		super(_operators, allowed, token.getClass());
	}

	//
	// Note: All fields should stay in @P(#) order. The # determines operator
	// precedence.
	//

	///////////////////////////////////////////////
	// Terminals

	public @P(10) Javascript_HexNumber hex;
	public @P(20) Javascript_Number number;
	public @P(30) Javascript_Literal literal;
	public @P(40) Javascript_RegularExpression regEx;

	///////////////////////////////////////////////
	// Primary expressions

	public @P(100) Javascript_Length lengthFunction;
	public @P(110) Javascript_MathFloor mathFloor;
	public @P(120) Javascript_StartsWith startsWith;
	public @P(130) Javascript_EvalFunction evalFunction;
	public @P(140) Javascript_DotClass dotClass;
	public @P(150) Javascript_CastExpression castExpression;
	public @P(160) Javascript_ExpressionList expressionList;
	public @P(170) Javascript_StringFunction stringFunction;
	public @P(180) Javascript_DeleteExpression deleteExpression;
	public @P(190) Javascript_ClassCreationExpression classCreationExpression;
	public @P(200) Javascript_ClassCreationWithInitializers classCreationWithInitializers;
	public @P(210) Javascript_ClassCreationWithSubscript classCreationWithSubscript;
	public @P(220) Javascript_NewNoArgsExpression newNoArgsExpression;
	public @P(230) Javascript_AwaitFunctionCall awaitFunctionCall;
	public @P(235) Javascript_AwaitExpr awaitExpr;
	public @P(240) Javascript_FunctionCall functionCall;
	public @P(250) Javascript_PreIncrementExpression preIncrementExpression;
	public @P(260) Javascript_PostIncrementExpression postIncrementExpression;
	public @P(270) Javascript_NegativeExpression negativeExpression;
	public @P(280) Javascript_BitwiseNotExpression logicalNotExpression;
	public @P(290) Javascript_LogicalNotExpression notExpression;
	public @P(300) Javascript_BuiltInVar builtInVar;
	public @P(310) Javascript_TemplateExpr templateExpr;
	public @P(320) Javascript_LambdaFunction lambdaFunction;
	public @P(330) Javascript_VariableExpression variableExpression;
	public @P(340) Javascript_StrangeFunction strangeFunction;
	public @P(350) Javascript_ParenthesizedFunction parenthesizedFunction;
	public @P(360) Javascript_Parenthesized_Expression parenthesized_Expression;
	public @P(370) Javascript_SimpleArray simpleArray;
	public @P(380) Javascript_CommentExpression commentExpression;
	public @P(390) Javascript_ObjectLiteral objectLiteral;
	public @P(400) Javascript_FunctionExpr functionExpr;
	public @P(410) Javascript_ClassExpr classExpr;
	public @P(420) Javascript_TypeOfExpr typeOfExpr;
	public @P(430) Javascript_VoidExpr voidExpr;
	public @P(440) Javascript_EllipsisExpr ellipsisExpr;

	///////////////////////////////////////////////
	// Binary expressions

	public @P(1000) Javascript_SubscriptExpression subscriptExpression;
	public @P(1005) Javascript_NonNullExpression nonNullExpression;
	public @P(1010) Javascript_Subfield subfield;
	public @P(1011) Javascript_SubfieldKeyword subfieldKeyword;
	public @P(1013) Javascript_AsExpression asExpression;
	public @P(1020) Javascript_Power_Expression power_Expression;
	public @P(1030) Javascript_MultiplicativeExpression multiplicativeExpression;
	public @P(1040) Javascript_AdditiveExpression additiveExpression;
	public @P(1050) Javascript_ShiftExpression shiftExpression;
	public @P(1060) Javascript_RelationalExpression relationalExpression;
	public @P(1070) Javascript_InstanceOfExpression instanceOfExpression;
	public @P(1080) Javascript_InExpression inExpression;
	public @P(1090) Javascript_EqualityExpression equalityExpression;
	public @P(1100) Javascript_BitwiseAndExpression andExpression;
	public @P(1110) Javascript_LogicalXorExpression exclusiveOrExpression;
	public @P(1120) Javascript_BitwiseOrExpression inclusiveOrExpression;
	public @P(1130) Javascript_LogicalAndExpression conditionalAndExpression;
	public @P(1140) Javascript_LogicalOrExpression conditionalOrExpression;
	public @P(1150) Javascript_NullishExpression nullishExpression;
	public @P(1160) Javascript_TrueFalseExpression trueFalseExpression;
	public @P(1170) Javascript_AssignmentExpression assignmentExpression;
}
