// Copyright Eagle Legacy Modernization LLC, 2010-date
// Original author: Steven A. O'Hara, Jul 12, 2011

package com.eagle.programmar.Javascript;

import java.util.ArrayList;
import com.eagle.programmar.Javascript.Runtime.JsValues;
import com.eagle.programmar.Javascript.Runtime.JsRuntime;
import com.eagle.programmar.Javascript.Terminals.Javascript_Punctuation;
import com.eagle.programmar.Javascript.TypeScript.TS_TypeAnnotation;

import com.eagle.generate.EagleGenerator;
import com.eagle.generate.StaticEnum;
import com.eagle.generate.TypeEnum;
import com.eagle.interpret.EagleInterpreter;
import com.eagle.interpret.EagleRunnable;
import com.eagle.math.EagleValue;
import com.eagle.programmar.Javascript.Symbols.Javascript_Variable_Definition;
import com.eagle.programmar.Javascript.Terminals.Javascript_Comment;
import com.eagle.tokens.AbstractToken;
import com.eagle.programmar.Javascript.Terminals.Javascript_Keyword;
import com.eagle.tokens.TokenChooser;
import com.eagle.tokens.TokenList;
import com.eagle.tokens.TokenSequence;
import com.eagle.tokens.interfaces.AbstractExpression;
import com.eagle.tokens.interfaces.AbstractStatement;
import com.eagle.tokens.interfaces.AbstractType;
import com.eagle.tokens.interfaces.AbstractVariable;
import com.eagle.tokens.punctuation.PunctuationComma;
import com.eagle.tokens.punctuation.PunctuationEquals;
import com.eagle.tokens.punctuation.PunctuationSemicolon;
import com.eagle.transform.EagleTransformableStatementList;
import com.eagle.transform.EagleTransformer;
import com.eagle.programmar.Javascript.TypeScript.TS_Type;
import com.eagle.programmar.Javascript.Terminals.Javascript_KeywordChoice;

public class Javascript_Data extends TokenSequence
		implements EagleRunnable, EagleTransformableStatementList
{
	public @S(5) @OPT Javascript_Keyword EXPORT = new Javascript_Keyword("export");
	public @S(10) Javascript_Type type;
	public @S(20) Javascript_DeclarationTarget target;
	public @S(24) @OPT Javascript_Punctuation definite = new Javascript_Punctuation("!"); // TypeScript: let x!: T
	public @S(26) @OPT TS_TypeAnnotation tsType;
	public @S(30) @OPT Javascript_InitData init;
	public @S(40) @OPT TokenList<Javascript_More_Variables> moreVars;
	public @S(50) @OPT @NOSPACE PunctuationSemicolon semicolon;

	/** A name, or (since Oct 2026, shane branch) a destructuring pattern. */
	public static class Javascript_DeclarationTarget extends TokenChooser
	{
		public @CHOICE Javascript_Variable_Definition XXid;
		public @CHOICE Javascript_Pattern.Javascript_ObjectPattern XXobject;
		public @CHOICE Javascript_Pattern.Javascript_ArrayPattern XXarray;
	}

	/** The declared name; a pattern is parsed but not yet interpreted or transformed. */
	private static Javascript_Variable_Definition requireName(Javascript_DeclarationTarget target)
	{
		AbstractToken which = target.getWhich();
		if (which instanceof Javascript_Variable_Definition) return (Javascript_Variable_Definition) which;
		throw new RuntimeException("Destructuring declarations are parsed but not yet interpreted or transformed: " + which);
	}

	public static class Javascript_InitData extends TokenSequence
	{
		public @S(10) PunctuationEquals equals;
		public @S(20) Javascript_Expression expr;
	}

	public static class Javascript_More_Variables extends TokenSequence
	{
		public @S(10) PunctuationComma comma;
		public @S(20) @OPT TokenList<Javascript_Comment> comments;
		public @S(30) Javascript_DeclarationTarget target;
		public @S(35) @OPT TS_TypeAnnotation tsType;
		public @S(40) @OPT Javascript_InitData init;
	}

	@Override
	public ArrayList<AbstractStatement> transformStatement(EagleTransformer transformer,
			EagleGenerator<AbstractStatement, AbstractExpression, AbstractVariable, AbstractType> generator)
	{
		return transformStaticData(StaticEnum.NONE, transformer, generator);
	}

	// Called directly from Javascript_Program for static class-level data
	public ArrayList<AbstractStatement> transformStaticData(StaticEnum isStatic,
			EagleTransformer transformer,
			EagleGenerator<AbstractStatement, AbstractExpression, AbstractVariable, AbstractType> generator)
	{
		ArrayList<AbstractStatement> result = new ArrayList<AbstractStatement>();

		// See if the Declaration has some assignments in the metrics file
		TypeEnum typeEnum = transformer.findAssignMetric(requireName(target));

		// An array of tuples ([[f, 1000, 3], ...]): its type is the target's to infer (Dec 2026)
		if (init != null && init.isPresent() && (moreVars == null || moreVars.size() == 0)
				&& generator instanceof com.eagle.programmar.Generate.ModernGenerator
				&& init.expr.getWhich() instanceof com.eagle.programmar.Javascript.Expressions.Javascript_SimpleArray
				&& ((com.eagle.programmar.Javascript.Expressions.Javascript_SimpleArray) init.expr.getWhich()).tupleRows(transformer) != null)
		{
			AbstractExpression value = transformer.transformExpression(generator, init.expr);
			result.add(com.eagle.programmar.Generate.ModernGenerator.of(generator, "an array of tuples")
					.newInferredDeclaration(requireName(target).getValue(), value, this));
			return result;
		}

		// A variable holding a function value: its type is the target's to infer (Oct 2026)
		if (init != null && init.isPresent() && (moreVars == null || moreVars.size() == 0)
				&& generator instanceof com.eagle.programmar.Generate.ModernGenerator
				&& Javascript_FunctionValues.holdsFunction(typeEnum, init.expr))
		{
			AbstractExpression value = transformer.transformExpression(generator, init.expr);
			result.add(com.eagle.programmar.Generate.ModernGenerator.of(generator, "a function value")
					.newFunctionValueDeclaration(requireName(target).getValue(), value, this));
			return result;
		}
		AbstractType newType = generator.transformType(typeEnum, null, this);

		String name1 = requireName(target).getValue();
		AbstractExpression initial1 = null;
		if (init != null && init.isPresent())
		{
			initial1 = transformer.transformExpression(generator, init.expr);
		}
		AbstractStatement newData = generator.newDataDeclaration(isStatic, name1, null, newType, initial1, this);
		result.add(newData);

		if (moreVars != null && moreVars.size() > 0)
		{
			for (Javascript_More_Variables more : moreVars._elements)
			{
				String name2 = requireName(more.target).getValue();
				AbstractExpression initial2 = null;
				if (more.init != null && more.init.isPresent())
				{
					initial2 = transformer.transformExpression(generator, more.init.expr);
				}
				AbstractStatement newData2 = generator.newDataDeclaration(isStatic, name2, null, newType, initial2,
						this);
				result.add(newData2);
			}
		}

		return result;
	}

	@Override
	public void interpret(EagleInterpreter interpreter)
	{
		JsRuntime rt = JsRuntime.of(interpreter);
		rt.bindPattern(target.getWhich(), init != null && init.isPresent() ? rt.eval(init.expr) : JsValues.undefined(), true);
		if (JsRuntime.has(moreVars))
			for (Javascript_More_Variables more : moreVars._elements)
				rt.bindPattern(more.target.getWhich(), more.init != null && more.init.isPresent() ? rt.eval(more.init.expr) : JsValues.undefined(), true);
	}

	// Added on the shane branch, Dec 2026: 'let' or 'const', as the TypeScript_Generator writes it
	public static Javascript_Data newDataDeclaration(StaticEnum isStatic, String name, Javascript_Expression size,
			TS_Type type, Javascript_Expression initial, AbstractToken source)
	{
		if (name.equalsIgnoreCase("true") || name.equalsIgnoreCase("false"))
		{
			// Sorry, cannot redefine true or false
			return null;
		}

		Javascript_Data data = new Javascript_Data();

		// A 'const' must have its value at once
		boolean isConst = (isStatic == StaticEnum.CONST && initial != null);
		data.type = new Javascript_Type();
		data.type.setWhich(new Javascript_KeywordChoice(isConst ? "const" : "let"));

		// Set data name and type
		data.target = new Javascript_DeclarationTarget();
		Javascript_Variable_Definition id = new Javascript_Variable_Definition();
		id.setValue(Javascript_Variable.safeName(name));
		data.target.setWhich(id);
		if (type != null)
		{
			data.tsType = TS_TypeAnnotation.generateAnnotation(type);
			data.tsType.setPresent(true);
		}

		// Set the initial value, if any
		if (initial != null)
		{
			data.init = new Javascript_InitData();
			data.init.setPresent(true);
			data.init.equals = new PunctuationEquals();
			data.init.expr = initial;
		}

		data.semicolon = new PunctuationSemicolon();
		data.semicolon.setPresent(true);
		data.setTransformationSource(source);
		return data;
	}
}
