// Copyright Eagle Legacy Modernization LLC, 2010-date
// Original author: Steven A. O'Hara, Nov 16, 2013

package com.eagle.programmar.Python;

import java.util.ArrayList;
import java.util.Collection;

import com.eagle.core.AbstractLanguage;
import com.eagle.core.EagleSyntax;
import com.eagle.generate.EagleGenerator;
import com.eagle.generate.StaticEnum;
import com.eagle.generate.TypeEnum;
import com.eagle.interpret.EagleInterpreter;
import com.eagle.interpret.EagleRunnable;
import com.eagle.math.EagleString;
import com.eagle.metrics.AssignMetrics;
import com.eagle.programmar.Python.Python_ComplexStatement.Python_Statement;
import com.eagle.programmar.Python.Python_Variable.Python_SelfOrVariable;
import com.eagle.programmar.Python.Python_VariableList.Python_Just_Var;
import com.eagle.programmar.Python.Python_VariableList.Python_VariableOrList;
import com.eagle.programmar.Python.Statements.Python_Assignment;
import com.eagle.programmar.Python.Statements.Python_Function;
import com.eagle.programmar.Python.Statements.Python_IfStatement;
import com.eagle.programmar.Python.Statements.Python_StatementBlock.Python_SameLineStatement;
import com.eagle.programmar.Python.Symbols.Python_Function_Definition;
import com.eagle.programmar.Python.Symbols.Python_Identifier_Reference;
import com.eagle.programmar.Python.Terminals.Python_Comment;
import com.eagle.programmar.Python.Terminals.Python_EndOfLine;
import com.eagle.tokens.AbstractToken;
import com.eagle.tokens.TokenList;
import com.eagle.tokens.interfaces.AbstractExpression;
import com.eagle.tokens.interfaces.AbstractStatement;
import com.eagle.tokens.interfaces.AbstractType;
import com.eagle.tokens.interfaces.AbstractVariable;
import com.eagle.transform.EagleTransformableProgram;
import com.eagle.transform.EagleTransformer;

public abstract class Python_Program extends AbstractLanguage
		implements EagleRunnable, EagleTransformableProgram
{
	public static final String PYTHON = "Python";
	
	public Python_Program(String name, EagleSyntax syntax)
	{
		super(name, syntax);
	}

	@Override
	public String booleanName(boolean flag)
	{
		if (flag) return "True";
		return "False";
	}

	@Override
	public String getDocRoot()
	{
		return "https://docs.python.org/3.10/reference/";
	}

	public @S(10) @OPT TokenList<Python_CommentEoln> comments;
	public @S(20) @OPT TokenList<Python_EndOfLine> blankLines;
	public @S(30) @OPT TokenList<Python_ComplexStatement> entries;

	@Override
	public void interpret(EagleInterpreter interpreter)
	{
		// First pass, just collect all the FUNCTION definitions
		for (Python_ComplexStatement stmt : entries._elements)
		{
			AbstractToken which = stmt.statementOrComment.getWhich();
			if (which instanceof Python_SameLineStatement)
			{
				Python_SameLineStatement stmts = (Python_SameLineStatement) which;
				for (int i = 0; i < stmts.statements.getPrimaryCount(); i++)
				{
					Python_Statement simple = stmts.statements.getPrimaryElement(i);
					if (simple.getWhich() instanceof Python_Function)
					{
						Python_Function fn = (Python_Function) simple.getWhich();
						if (fn.fnName.getWhich() instanceof Python_Function_Definition)
						{
							Python_Function_Definition name = (Python_Function_Definition) fn.fnName.getWhich();
							interpreter.addFunction(name.getValue(), fn);
						}
					}
				}
			}
		}

		// A program run directly is the main module: if __name__ == "__main__":
		Python_Variable.assign(interpreter, this, "__name__", new EagleString("__main__"));

		// Second pass, execute the program
		for (Python_ComplexStatement stmt : entries._elements)
		{
			interpreter.tryToInterpret(stmt);
		}
	}

	// Added on the shane branch, Dec 2026: the function a module defines with this name, or null
	public static Python_Function findFunction(AbstractToken token, String name)
	{
		AbstractToken root = token;
		while (root.getParent() != null) root = root.getParent();
		if (!(root instanceof Python_Program)) return null;

		Python_Program program = (Python_Program) root;
		if (program.entries == null) return null;
		for (Python_ComplexStatement stmt : program.entries._elements)
		{
			AbstractToken which = stmt.statementOrComment.getWhich();
			if (!(which instanceof Python_SameLineStatement)) continue;
			Python_SameLineStatement stmts = (Python_SameLineStatement) which;
			for (int i = 0; i < stmts.statements.getPrimaryCount(); i++)
			{
				AbstractToken simple = stmts.statements.getPrimaryElement(i).getWhich();
				if (simple instanceof Python_Function)
				{
					Python_Function fn = (Python_Function) simple;
					if (fn.fnName.getWhich() instanceof Python_Function_Definition &&
							((Python_Function_Definition) fn.fnName.getWhich()).getValue().equals(name))
					{
						return fn;
					}
				}
			}
		}
		return null;
	}

	public void addComment(Python_Comment comment)
	{
		if (this.comments == null)
		{
			this.comments = new TokenList<Python_CommentEoln>();
		}
		Python_CommentEoln eol = new Python_CommentEoln();
		eol.comment = comment;
		this.comments.addToken(eol);
	}

	@Override
	public AbstractLanguage transformProgram(EagleTransformer transformer,
			EagleGenerator<AbstractStatement, AbstractExpression, AbstractVariable, AbstractType> generator)
	{
		// Transform all the Function definitions first
		for (Python_ComplexStatement stmt1 : entries._elements)
		{
			AbstractToken which1 = stmt1.statementOrComment.getWhich();
			if (which1 instanceof Python_SameLineStatement)
			{
				Python_SameLineStatement stmt2 = (Python_SameLineStatement) which1;
				int numStmts2 = stmt2.statements.getPrimaryCount();
				for (int i = 0; i < numStmts2; i++)
				{
					Python_Statement stmt3 = stmt2.statements.getPrimaryElement(i);
					if (stmt3.getWhich() instanceof Python_Function)
					{
						Python_Function func = (Python_Function) stmt3.getWhich();
						func.transformFunction(transformer, generator);
					}
				}
			}
		}

// Not using this any more. Switched to putting everything inside a function (called testem)
//		// Are there any global variables we need to declare?
//		String scopeStr = this._currentLine + "-" + this._endLine;
//		ArrayList<AssignMetrics> asgMetrics = transformer._metrics.findVarsInScope(scopeStr);
//		for (AssignMetrics met : asgMetrics)
//		{
//			TypeEnum typE = met.uniqueType();
//			if (typE != TypeEnum.VOID)
//			{
//				AbstractType abstrType = generator.transformType(typE, null, this);
//
//				// System.err.println("****** Found var " + met._symbolName);
//				AbstractExpression initExpr = null;
//				AbstractStatement dataStmt = generator.newDataDeclaration(StaticEnum.NONE, met._symbolName,
//						null, abstrType, initExpr, this);
//				generator.addStatement(dataStmt, this);
//			}
//		}

		// Transform all the global variables, logic, etc.
		for (Python_ComplexStatement stmt4 : entries._elements)
		{
			AbstractToken which4 = stmt4.statementOrComment.getWhich();
			if (which4 instanceof Python_SameLineStatement)
			{
				Python_SameLineStatement stmt5 = (Python_SameLineStatement) which4;
				int numStmts5 = stmt5.statements.getPrimaryCount();
				for (int i = 0; i < numStmts5; i++)
				{
					Python_Statement stmt6 = stmt5.statements.getPrimaryElement(i);
					if (stmt6.getWhich() instanceof Python_Assignment)
					{
						Python_Assignment asg = (Python_Assignment) stmt6.getWhich();
						
						// Painful extracting the variable name
						Python_VariableOrList varList = asg.varList.vars.first();
						if (!(varList.getWhich() instanceof Python_Just_Var))
						{
							throw new RuntimeException("Unexpected variable: " + varList);
						}
						Python_Just_Var justVar = (Python_Just_Var) varList.getWhich();
						Python_SelfOrVariable theVar = justVar.variable.first().variable.var;
						if (!(theVar.getWhich() instanceof Python_Identifier_Reference))
						{
							throw new RuntimeException("Identifier required: " + theVar);
						}
						Python_Identifier_Reference id = (Python_Identifier_Reference) theVar.getWhich();
						String varName = id.getValue();
						
						// Challenging to determine variable type
						String scopeStr = this._currentLine + "-" + this._endLine;
						AbstractType abstrType = null;
						ArrayList<AssignMetrics> asgMetrics = transformer._metrics.findVarsInScope(scopeStr);
						for (AssignMetrics met : asgMetrics)
						{
							if (met._symbolName.equals(varName))
							{
								TypeEnum typE = met.uniqueType();
								abstrType = generator.transformType(typE, null, this);
								break;
							}
						}
						
						AbstractExpression initExpr = transformer.transformExpression(generator, asg.expression);
						AbstractStatement newStmt = generator.newDataDeclaration(StaticEnum.CONST, varName, null, abstrType, initExpr, this);
						generator.addStatement(newStmt, stmt6);
					}
					else if (stmt6.getWhich() instanceof Python_IfStatement &&
							((Python_IfStatement) stmt6.getWhich()).isMainGuard())
					{
						// Added on the shane branch, Dec 2026: if __name__ == "__main__": holds
						// when the program is run, so its statements are the program's own
						Python_IfStatement guard = (Python_IfStatement) stmt6.getWhich();
						for (AbstractStatement newStmt : guard.ifThenStatements.transformStatement(transformer, generator))
						{
							generator.addStatement(newStmt, stmt6);
						}
					}
					else
					{
						Collection<AbstractStatement> newStmts6 = transformer.transformStatement(generator, stmt6);
						if (newStmts6 != null)
						{
							for (AbstractStatement newStmt6 : newStmts6)
							{
								generator.addStatement(newStmt6, stmt6);
							}
						}
					}
				}
			}
		}

		return generator.getTransformedProgram();
	}
}
