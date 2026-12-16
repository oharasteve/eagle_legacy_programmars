// Copyright Eagle Legacy Modernization LLC, 2010-date
// Original author: Steven A. O'Hara, Jun 29, 2022

package com.eagle.programmar.Bash.Commands;

import com.eagle.generate.EagleGenerator;
import com.eagle.generate.StaticEnum;
import com.eagle.generate.TypeEnum;
import com.eagle.interpret.EagleInterpreter;
import com.eagle.interpret.EagleRunnable;
import com.eagle.math.EagleValue;
import com.eagle.metrics.AssignMetrics;
import com.eagle.programmar.Bash.Bash_Expression;
import com.eagle.programmar.Bash.Bash_Program;
import com.eagle.programmar.Bash.Bash_Variable;
import com.eagle.programmar.Bash.Terminals.Bash_Keyword;
import com.eagle.programmar.Bash.Terminals.Bash_KeywordChoice;
import com.eagle.tokens.AbstractToken;
import com.eagle.tokens.TokenChooser;
import com.eagle.tokens.TokenList;
import com.eagle.tokens.TokenSequence;
import com.eagle.tokens.interfaces.AbstractExpression;
import com.eagle.tokens.interfaces.AbstractStatement;
import com.eagle.tokens.interfaces.AbstractType;
import com.eagle.tokens.interfaces.AbstractVariable;
import com.eagle.tokens.punctuation.PunctuationEquals;
import com.eagle.transform.EagleTransformableStatement;
import com.eagle.transform.EagleTransformer;

public class Bash_ExportCommand extends TokenSequence
		implements AbstractStatement, EagleRunnable, EagleTransformableStatement
{
	public @S(10) @DOC("#index-export") Bash_Keyword EXPORT = new Bash_Keyword("export");
	public @S(20) @OPT TokenList<Bash_ExportOption> options;
	public @S(30) Bash_Variable var;
	public @S(40) PunctuationEquals equals;
	public @S(50) Bash_Expression expr;

	private @SKIP boolean _isConstant = false;

	public static class Bash_ExportOption extends TokenChooser
	{
		public @CHOICE Bash_KeywordChoice XXopt = new Bash_KeywordChoice("-n");
	}

	@Override
	public void interpret(EagleInterpreter interpreter)
	{
		EagleValue val = interpreter.getEagleValue(expr);
		interpreter.setSymbol(var, var.id.getValue(), val);
	}

	// An exported variable that the program set only once becomes a constant
	public AbstractStatement transformConstant(EagleTransformer transformer,
			EagleGenerator<AbstractStatement, AbstractExpression, AbstractVariable, AbstractType> generator)
	{
		String name = var.id.getValue();
		if (Bash_Program.isTrueOrFalse(name))
		{
			return null;
		}
		AbstractToken scope = getParent();
		while (!(scope instanceof Bash_Program))
		{
			scope = scope.getParent();
		}
		String scopeStr = scope.getStartLine() + "-" + scope.getEndLine();
		for (AssignMetrics met : transformer._metrics.findVarsInScope(scopeStr))
		{
			if (met._symbolName.equals(name))
			{
				TypeEnum typE = met.uniqueType();
				if (met._numberAssignments != 1 || typE == TypeEnum.VOID)
				{
					return null;
				}
				_isConstant = true;
				AbstractType constType = generator.transformType(typE, null, this);
				AbstractExpression initVal = transformer.transformExpression(generator, expr);
				return generator.newDataDeclaration(StaticEnum.CONST, Bash_Program.targetName(name),
						null, constType, initVal, this);
			}
		}
		return null;
	}

	@Override
	public AbstractStatement transformStatement(EagleTransformer transformer,
			EagleGenerator<AbstractStatement, AbstractExpression, AbstractVariable, AbstractType> generator)
	{
		if (_isConstant)
		{
			return null; // Already declared
		}
		return Bash_Assignment.transformAssignment(transformer, generator, var, expr, this);
	}
}
