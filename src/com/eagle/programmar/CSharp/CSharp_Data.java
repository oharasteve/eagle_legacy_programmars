// Copyright Eagle Legacy Modernization, 2010-date
// Original author: Steven A. O'Hara, Dec 18, 2010

package com.eagle.programmar.CSharp;

import java.util.ArrayList;

import com.eagle.generate.EagleGenerator;
import com.eagle.generate.StaticEnum;
import com.eagle.interpret.EagleInterpreter;
import com.eagle.interpret.EagleRunnable;
import com.eagle.math.EagleValue;
import com.eagle.programmar.CSharp.Expressions.CSharp_ClassCreationWithInitializers;
import com.eagle.programmar.CSharp.Symbols.CSharp_Variable_Definition;
import com.eagle.programmar.CSharp.Terminals.CSharp_Comment;
import com.eagle.programmar.CSharp.Terminals.CSharp_KeywordChoice;
import com.eagle.programmar.Generate.ModernGenerator;
import com.eagle.tokens.AbstractToken;
import com.eagle.tokens.TokenList;
import com.eagle.tokens.TokenSequence;
import com.eagle.tokens.interfaces.AbstractExpression;
import com.eagle.tokens.interfaces.AbstractStatement;
import com.eagle.tokens.interfaces.AbstractType;
import com.eagle.tokens.interfaces.AbstractVariable;
import com.eagle.tokens.punctuation.PunctuationComma;
import com.eagle.tokens.punctuation.PunctuationEquals;
import com.eagle.tokens.punctuation.PunctuationLeftBracket;
import com.eagle.tokens.punctuation.PunctuationRightBracket;
import com.eagle.tokens.punctuation.PunctuationSemicolon;
import com.eagle.transform.EagleTransformableStatementList;
import com.eagle.transform.EagleTransformer;

public class CSharp_Data extends TokenSequence
		implements EagleRunnable, EagleTransformableStatementList
{
	public @S(10) @NEWLINE CSharp_DataBeforeSemicolon dataBody;
	public @S(20) @NOSPACE PunctuationSemicolon semicolon;
	public @S(30) @OPT TokenList<CSharp_Comment> comments;

	public static class CSharp_DataBeforeSemicolon extends TokenSequence implements EagleRunnable
	{
		public @S(10) @OPT @NEWLINE TokenList<CSharp_Annotation> annotation1;
		public @S(20) @OPT TokenList<CSharp_DataModifier> modifiers;
		public @S(30) @OPT TokenList<CSharp_Annotation> annotation2;
		public @S(40) CSharp_Type type;
		public @S(50) CSharp_Variable_Definition id;
		public @S(60) @OPT PunctuationLeftBracket leftBracket;
		public @S(70) @OPT PunctuationRightBracket rightBracket;
		public @S(80) @OPT CSharp_DataInitialValue initialValue;
		public @S(90) @OPT TokenList<CSharp_MoreIdentifiers> moreIds;

		@Override
		public void interpret(EagleInterpreter interpreter)
		{
			if (initialValue != null && initialValue.isPresent())
			{
				EagleValue value = interpreter.getEagleValue(initialValue.expression);
				interpreter.setSymbol(id, id.toString(), value);
			}
		}
	}

	public static class CSharp_DataModifier extends TokenSequence
	{
		public @S(10) CSharp_KeywordChoice modifier = new CSharp_KeywordChoice(CSharp_Program.MODIFIERS);
	}

	public static class CSharp_DataInitialValue extends TokenSequence
	{
		public @S(10) PunctuationEquals equals;
		public @S(20) CSharp_Expression expression;
	}

	public static class CSharp_MoreIdentifiers extends TokenSequence
	{
		public @S(10) PunctuationComma comma;
		public @S(20) CSharp_Variable_Definition id;
		public @S(30) @OPT PunctuationLeftBracket leftBracket;
		public @S(40) @OPT PunctuationRightBracket rightBracket;
		public @S(50) @OPT CSharp_DataInitialValue initialValue;
	}

	@Override
	public void interpret(EagleInterpreter interpreter)
	{
		interpreter.tryToInterpret(dataBody);
	}

	@Override
	public ArrayList<AbstractStatement> transformStatement(EagleTransformer transformer,
			EagleGenerator<AbstractStatement, AbstractExpression, AbstractVariable, AbstractType> generator)
	{
		ArrayList<AbstractStatement> result = new ArrayList<AbstractStatement>();
		if (dataBody.type.isVar())
		{
			result.add(transformVar(transformer, generator));
			return result;
		}
		AbstractType newType = CSharp_Type.findType(generator, dataBody.type);

		String name = dataBody.id.getValue();
		AbstractExpression initial = null;
		if (dataBody.initialValue != null && dataBody.initialValue.isPresent())
		{
			initial = transformer.transformExpression(generator, dataBody.initialValue.expression);
		}
		result.add(generator.newDataDeclaration(StaticEnum.NONE, name, null, newType, initial, this));

		for (CSharp_MoreIdentifiers more : dataBody.moreIds._elements)
		{
			name = more.id.getValue();
			initial = null;
			if (more.initialValue != null && more.initialValue.isPresent())
			{
				initial = transformer.transformExpression(generator, more.initialValue.expression);
			}
			result.add(generator.newDataDeclaration(StaticEnum.NONE, name, null, newType, initial, this));
		}

		return result;
	}

	// Added on the shane branch, Dec 2026: var x = new T[] { ... } is declared as a T[];
	// any other var x = value leaves the type to the target
	private AbstractStatement transformVar(EagleTransformer transformer,
			EagleGenerator<AbstractStatement, AbstractExpression, AbstractVariable, AbstractType> generator)
	{
		String name = dataBody.id.getValue();
		if (dataBody.initialValue == null || !dataBody.initialValue.isPresent()
				|| (dataBody.moreIds != null && dataBody.moreIds.size() > 0))
		{
			throw new RuntimeException("var needs one initial value: " + this);
		}
		CSharp_Expression initExpr = dataBody.initialValue.expression;
		AbstractExpression initial = transformer.transformExpression(generator, initExpr);
		if (initExpr.getWhich() instanceof CSharp_ClassCreationWithInitializers)
		{
			CSharp_Type arrayType = ((CSharp_ClassCreationWithInitializers) initExpr.getWhich()).cstype;
			AbstractType newType = CSharp_Type.findType(generator, arrayType);
			return generator.newDataDeclaration(StaticEnum.NONE, name, null, newType, initial, this);
		}
		return ModernGenerator.of(generator, "var").newFunctionValueDeclaration(name, initial, this);
	}

	// Called directly from CSharp_Program for static class-level data
	public AbstractStatement transformStaticData(EagleTransformer transformer,
			EagleGenerator<AbstractStatement, AbstractExpression, AbstractVariable, AbstractType> generator)
	{
		AbstractType newType = CSharp_Type.findType(generator, dataBody.type);

		String name = dataBody.id.getValue();
		AbstractExpression initial = null;
		if (dataBody.initialValue != null && dataBody.initialValue.isPresent())
		{
			initial = transformer.transformExpression(generator, dataBody.initialValue.expression);
		}
		
		int asgs = transformer._metrics.countAssignments(name, null);
		StaticEnum isConst = StaticEnum.NONE;
		if (asgs == 1) isConst = StaticEnum.CONST;			
		return generator.newDataDeclaration(isConst, name, null, newType, initial, dataBody);
	}

	public static CSharp_Data newDataDeclaration(StaticEnum isStatic, String name, CSharp_Expression size,
			CSharp_Type type, CSharp_Expression initial, AbstractToken source)
	{
		if (type == null)
		{
			throw new RuntimeException("Can't create data without a type, for " + name);
		}

		if (name.equalsIgnoreCase("true") || name.equalsIgnoreCase("false"))
		{
			// Sorry, cannot redefine true or false
			return null;
		}

		CSharp_Data data = new CSharp_Data();
		data.dataBody = new CSharp_DataBeforeSemicolon();
		data.semicolon = new PunctuationSemicolon();

		// Set data name and type
		data.dataBody.id = new CSharp_Variable_Definition();
		data.dataBody.id.setValue(name);
		data.dataBody.type = type;

		if (isStatic == StaticEnum.STATIC)
		{
			data.addModifier("static");
		}

		// Set the initial value, if any
		if (initial != null)
		{
			CSharp_DataInitialValue init = new CSharp_DataInitialValue();
			init.setPresent(true);
			init.equals = new PunctuationEquals();
			init.expression = initial;
			data.dataBody.initialValue = init;
			data.dataBody.initialValue.setPresent(true);
		}

		data.setTransformationSource(source);
		return data;
	}

	private boolean hasModifier(String which)
	{
		if (dataBody.modifiers != null)
		{
			for (CSharp_DataModifier mod : dataBody.modifiers._elements)
			{
				if (which.equals(mod.modifier.getValue()))
				{
					return true;
				}
			}
		}
		return false;
	}

	public void addModifier(String which)
	{
		CSharp_DataModifier mod = new CSharp_DataModifier();
		mod.modifier.setValue(which);
		if (dataBody.modifiers == null)
		{
			dataBody.modifiers = new TokenList<CSharp_DataModifier>();
			dataBody.modifiers.setPresent(true);
		}
		if (!hasModifier(which))
		{
			dataBody.modifiers.addToken(mod);
		}
	}
}
