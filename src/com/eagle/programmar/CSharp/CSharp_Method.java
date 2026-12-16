// Copyright Eagle Legacy Modernization, 2010-date
// Original author: Steven A. O'Hara, Dec 18, 2010

package com.eagle.programmar.CSharp;

import java.util.ArrayList;

import com.eagle.generate.EagleGenerator;
import com.eagle.generate.PrivacyEnum;
import com.eagle.generate.StaticEnum;
import com.eagle.interpret.EagleInterpreter;
import com.eagle.interpret.EagleRunnable;
import com.eagle.interpret.EagleRunnableWithResult.Eagle_Statement_Result;
import com.eagle.metrics.ArgumentsMetrics;
import com.eagle.metrics.CallMetrics;
import com.eagle.metrics.ReturnMetrics;
import com.eagle.programmar.CSharp.CSharp_Method.CSharp_MethodBody.CSharp_MethodLambda;
import com.eagle.programmar.CSharp.CSharp_Type.CSharp_GenericType;
import com.eagle.programmar.CSharp.Statements.CSharp_StatementBlock;
import com.eagle.programmar.CSharp.Symbols.CSharp_Method_Definition;
import com.eagle.programmar.CSharp.Symbols.CSharp_Type_Definition;
import com.eagle.programmar.CSharp.Symbols.CSharp_Variable_Definition;
import com.eagle.programmar.CSharp.Terminals.CSharp_Comment;
import com.eagle.programmar.CSharp.Terminals.CSharp_Keyword;
import com.eagle.programmar.CSharp.Terminals.CSharp_KeywordChoice;
import com.eagle.programmar.CSharp.Terminals.CSharp_Punctuation;
import com.eagle.scope.EagleScope;
import com.eagle.scope.EagleScope.EagleScopeInterface;
import com.eagle.tokens.AbstractFunction;
import com.eagle.tokens.AbstractToken;
import com.eagle.tokens.SeparatedList;
import com.eagle.tokens.TokenChooser;
import com.eagle.tokens.TokenList;
import com.eagle.tokens.TokenSequence;
import com.eagle.tokens.interfaces.AbstractExpression;
import com.eagle.tokens.interfaces.AbstractMethod;
import com.eagle.tokens.interfaces.AbstractStatement;
import com.eagle.tokens.interfaces.AbstractType;
import com.eagle.tokens.interfaces.AbstractVariable;
import com.eagle.tokens.punctuation.PunctuationColon;
import com.eagle.tokens.punctuation.PunctuationComma;
import com.eagle.tokens.punctuation.PunctuationEquals;
import com.eagle.tokens.punctuation.PunctuationLeftBrace;
import com.eagle.tokens.punctuation.PunctuationLeftParen;
import com.eagle.tokens.punctuation.PunctuationRightBrace;
import com.eagle.tokens.punctuation.PunctuationRightParen;
import com.eagle.tokens.punctuation.PunctuationSemicolon;
import com.eagle.transform.EagleTransformableFunction;
import com.eagle.transform.EagleTransformer;

public class CSharp_Method extends TokenSequence
		implements AbstractMethod, AbstractFunction, EagleRunnable,
		EagleScopeInterface, EagleTransformableFunction
{
	public @S(10) @OPT @BLANKLINE TokenList<CSharp_Comment> comments;
	public @S(20) @OPT TokenList<CSharp_Annotation> annotation;
	public @S(30) @OPT TokenList<CSharp_MethodModifier> modifiers;
	public @S(40) @OPT TokenList<CSharp_Comment> comment2;
	public @S(50) CSharp_Type returnType;
	public @S(60) @OPT CSharp_Keyword GLOBAL = new CSharp_Keyword("global");
	public @S(70) @OPT CSharp_Punctuation colon2 = new CSharp_Punctuation("::");
	public @S(80) CSharp_Method_Definition id;
	public @S(90) @OPT CSharp_GenericType generic;
	public @S(100) @OPT CSharp_MethodParameters parameters;
	public @S(110) @OPT TokenList<CSharp_MethodWhere> where;
	public @S(120) @NEWLINE CSharp_MethodBody body;
	public @S(130) @OPT @CURIOUS("Extra semicolon") PunctuationSemicolon semicolon;

	public static class CSharp_MethodParameters extends TokenSequence
	{
		public @S(10) @NOSPACE PunctuationLeftParen leftParen;
		public @S(20) @OPT @NOSPACE SeparatedList<CSharp_MethodParameter, PunctuationComma> params;
		public @S(30) @NOSPACE PunctuationRightParen rightParen;
		public @S(40) @OPT CSharp_Comment comment3;
	}

	public static class CSharp_MethodModifier extends TokenSequence
	{
		public @S(10) CSharp_KeywordChoice modifier = new CSharp_KeywordChoice(
				CSharp_Program.MODIFIERS);
	}

	public static class CSharp_MethodParameter extends TokenSequence
	{
		public @S(10) @OPT CSharp_Annotation annotation;
		public @S(20) @OPT CSharp_KeywordChoice passBy = new CSharp_KeywordChoice(
				"ref", "out", "this", "params");
		public @S(30) CSharp_Type cstype;
		public @S(40) CSharp_Variable_Definition id;
		public @S(50) @OPT CSharp_Punctuation emptySubscript = new CSharp_Punctuation("[]");
		public @S(60) @OPT CSharp_MethodParamDefault defValue;

		public static class CSharp_MethodParamDefault extends TokenSequence
		{
			public @S(10) PunctuationEquals equals;
			public @S(20) CSharp_Expression value;
		}
	}

	public static class CSharp_MethodWhere extends TokenSequence
	{
		public @S(10) CSharp_Keyword WHERE = new CSharp_Keyword("where");
		public @S(20) CSharp_Type_Definition id;
		public @S(30) PunctuationColon colon;
		public @S(40) CSharp_Type type;
	}

	public static class CSharp_MethodBody extends TokenChooser
	{
		public @CHOICE PunctuationSemicolon XXsemicolon;
		public @CHOICE CSharp_MethodImplementation XXimplementation;

		public @CHOICE static class CSharp_MethodLambda extends TokenSequence
		{
			public @S(10) CSharp_Punctuation equalsGreater = new CSharp_Punctuation("=>");
			public @S(20) @OPT CSharp_Keyword REF = new CSharp_Keyword("ref");
			public @S(30) CSharp_Expression returnValue;
			public @S(40) @OPT @NOSPACE PunctuationSemicolon semicolon; // Added on the shane branch, Dec 2026
		}
	}

	public @SKIP CallMetrics _callMetrics = null;
	public @SKIP ArgumentsMetrics _argumentsMetrics = null;
	public @SKIP ReturnMetrics _returnMetrics = null;

	private @SKIP EagleScope _scope = new EagleScope(this, CSharp_Syntax.IS_CASE_SENSITIVE);

	@Override
	public EagleScope getScope()
	{
		return _scope;
	}

	@Override
	public void interpret(EagleInterpreter interpreter)
	{
		prepareMetrics(interpreter);

		// Nothing to do here. Only run methods when they are called / invoked.
		// Exception is 'Main'
		if (id.getValue().equals("Main"))
		{
			interpreter.callingFunction("main", this);
			AbstractToken which = body.getWhich();
			if (which instanceof CSharp_MethodImplementation)
			{
				CSharp_MethodImplementation impl = (CSharp_MethodImplementation) which;
				for (CSharp_StatementOrComment stmt : impl.block.statements._elements)
				{
					// Changed on the shane branch, Dec 2026: a return in Main ends the program
					if (interpreter.tryToInterpret(stmt) == Eagle_Statement_Result.RETURN) break;
				}
			}
			else if (which instanceof CSharp_MethodLambda)
			{
				// Added on the shane branch, Dec 2026: static void Main() => Run();
				interpreter.tryToInterpret(((CSharp_MethodLambda) which).returnValue);
			}
			interpreter.completedFunction("main", this);
		}
	}

	// Added on the shane branch, Dec 2026: the metrics are ready before the first call, even a call
	// from a static field's initializer, which runs before the methods are visited
	public void prepareMetrics(EagleInterpreter interpreter)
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

	// Added on the shane branch, Dec 2026
	public boolean returnsVoid()
	{
		AbstractToken which = returnType.typeName.getWhich();
		return which instanceof CSharp_KeywordChoice && ((CSharp_KeywordChoice) which).getValue().equals("void");
	}

	@Override
	public void transformFunction(EagleTransformer transformer,
			EagleGenerator<AbstractStatement, AbstractExpression, AbstractVariable, AbstractType> generator)
	{
		AbstractType newReturnType = CSharp_Type.findType(generator, returnType);

		String newName = id.getValue();
		if (VERBOSE)
		{
			System.out.println("** Found CSharp method " + newName);
		}
		if (newName.equals("Main"))
		{
			newName = generator.mainName();
		}

		generator.addMethod(newReturnType, newName, this);
		generator.addMethodName(newName);

		if (parameters != null && parameters.isPresent())
		{
			int nParams = parameters.params.getPrimaryCount();
			for (int i = 0; i < nParams; i++)
			{
				CSharp_MethodParameter param = parameters.params.getPrimaryElement(i);
				AbstractType paramType = CSharp_Type.findType(generator, param.cstype);
				generator.addMethodParameter(paramType, param.id.getValue());
			}
		}

		if (body.getWhich() instanceof CSharp_MethodLambda)
		{
			// Added on the shane branch, Dec 2026: => expr is the body { return expr; }
			CSharp_MethodLambda lambda = (CSharp_MethodLambda) body.getWhich();
			AbstractExpression expr = transformer.transformExpression(generator, lambda.returnValue);
			ArrayList<AbstractStatement> lambdaStmts = new ArrayList<AbstractStatement>();
			if (returnsVoid())
			{
				lambdaStmts.add(generator.newExpressionStatement(expr, lambda));
			}
			else
			{
				lambdaStmts.add(generator.newReturnStatement(expr, lambda));
			}
			generator.addStatement(generator.newBlockStatement(lambdaStmts, lambda), lambda);
			generator.doneMethod();
			return;
		}

		if (!(body.getWhich() instanceof CSharp_MethodImplementation))
		{
			throw new RuntimeException("Methods need an implementation");
		}

		CSharp_MethodImplementation impl = (CSharp_MethodImplementation) body.getWhich();
		ArrayList<AbstractStatement> newStmts = new ArrayList<AbstractStatement>();
		for (CSharp_StatementOrComment javaStmt : impl.block.statements._elements)
		{
			if (javaStmt.getWhich() instanceof CSharp_Statement)
			{
				CSharp_Statement stmt1 = (CSharp_Statement) javaStmt.getWhich();
				ArrayList<AbstractStatement> stmts2 = transformer.transformStatement(generator, stmt1.getWhich());
				if (stmts2 != null)
				{
					for (AbstractStatement stmt2 : stmts2)
					{
						newStmts.add(stmt2);
					}
				}
			}
		}

		AbstractStatement newBlock = generator.newBlockStatement(newStmts, impl);
		generator.addStatement(newBlock, impl);
		generator.doneMethod();
	}

	public void newCSharpMethod(PrivacyEnum privacy,
			StaticEnum isStatic, CSharp_Type retType, String mName)
	{
		this.modifiers = new TokenList<CSharp_MethodModifier>();

		CSharp_MethodModifier modifier1 = new CSharp_MethodModifier();
		switch (privacy)
		{
		case PUBLIC:
			modifier1.modifier = new CSharp_KeywordChoice("public");
			break;
		case PRIVATE:
		case NONE:
			modifier1.modifier = new CSharp_KeywordChoice("private");
			break;
		default:
			throw new RuntimeException("Can't handle privacy: " + privacy);
		}
		this.modifiers.addToken(modifier1);

		switch (isStatic)
		{
		case NONE:
			break;
		case STATIC:
			CSharp_MethodModifier modifier2 = new CSharp_MethodModifier();
			modifier2.modifier = new CSharp_KeywordChoice("static");
			this.modifiers.addToken(modifier2);
			break;
		default:
			throw new RuntimeException("Can't handle static: " + isStatic);
		}

		if (retType == null)
		{
			this.returnType = CSharp_Type.newPrimitiveType("void");
		}
		else
		{
			this.returnType = retType;
		}

		this.parameters = new CSharp_MethodParameters();
		this.parameters.setPresent(true);
		this.parameters.leftParen = new PunctuationLeftParen();
		this.parameters.params = new SeparatedList<CSharp_MethodParameter, PunctuationComma>();
		this.parameters.rightParen = new PunctuationRightParen();

		this.body = new CSharp_MethodBody();
		CSharp_MethodImplementation impl = new CSharp_MethodImplementation();
		impl.block = new CSharp_StatementBlock();
		impl.block.leftBrace = new PunctuationLeftBrace();
		impl.block.statements = new TokenList<CSharp_StatementOrComment>();
		impl.block.rightBrace = new PunctuationRightBrace();
		this.body.setWhich(impl);

		this.id = new CSharp_Method_Definition();
		this.id.setValue(mName);
	}

	public void addMethodParameter(AbstractType type, String name)
	{
		CSharp_MethodParameter param = new CSharp_MethodParameter();
		param.setPresent(true);
		param.id = new CSharp_Variable_Definition();
		param.id.setValue(name);
		param.cstype = (CSharp_Type) type;

		if (this.parameters.params.size() > 0)
		{
			this.parameters.params.addSecondaryElement(new PunctuationComma());
		}
		this.parameters.params.addPrimaryElement(param);
	}

	public void addComment(CSharp_Comment comment)
	{
		if (this.comments == null)
		{
			this.comments = new TokenList<CSharp_Comment>();
		}
		this.comments.addToken(comment);
	}
}
