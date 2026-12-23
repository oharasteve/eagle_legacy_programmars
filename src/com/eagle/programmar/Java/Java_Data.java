// Copyright Eagle Legacy Modernization, 2010-date
// Original author: Steven A. O'Hara, Dec 18, 2010

package com.eagle.programmar.Java;

import java.util.ArrayList;

import com.eagle.generate.EagleGenerator;
import com.eagle.generate.StaticEnum;
import com.eagle.interpret.EagleInterpreter;
import com.eagle.interpret.EagleRunnable;
import com.eagle.math.EagleValue;
import com.eagle.programmar.Generate.ModernGenerator;
import com.eagle.programmar.Java.Symbols.Java_Variable_Definition;
import com.eagle.programmar.Java.Terminals.Java_Comment;
import com.eagle.programmar.Java.Terminals.Java_KeywordChoice;
import com.eagle.tokens.AbstractToken;
import com.eagle.tokens.TokenChooser;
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

public class Java_Data extends TokenSequence
		implements EagleRunnable, AbstractStatement, EagleTransformableStatementList
{
	public @S(10) @OPT @NEWLINE TokenList<Java_DataModifier> modifiers;
	public @S(20) Java_Type jtype;
	public @S(30) Java_Variable_Definition id;
	public @S(40) @OPT TokenList<Java_DataSubscript> subscripts;
	public @S(50) @OPT Java_DataInitialValue initialValue;
	public @S(60) @OPT TokenList<Java_MoreIdentifiers> moreIds;
	public @S(70) @NOSPACE PunctuationSemicolon semicolon;
	public @S(80) @OPT TokenList<Java_Comment> comments;

	public static class Java_DataSubscript extends TokenSequence
	{
		public @S(10) PunctuationLeftBracket leftBracket;
		public @S(20) PunctuationRightBracket rightBracket;
	}

	public static class Java_DataModifier extends TokenChooser
	{
		public @CHOICE Java_KeywordChoice XXmodifier = new Java_KeywordChoice(Java_Program.MODIFIERS);
		public @CHOICE Java_Annotation XXannotation;
	}

	public static class Java_DataInitialValue extends TokenSequence implements EagleRunnable
	{
		public @S(10) PunctuationEquals equals;
		public @S(20) Java_Expression expression;

		@Override
		public void interpret(EagleInterpreter interpreter)
		{
			EagleValue value = interpreter.getEagleValue(expression);
			interpreter.pushEagleValue(value);
		}
	}

	public static class Java_MoreIdentifiers extends TokenSequence
	{
		public @S(10) PunctuationComma comma;
		public @S(20) Java_Variable_Definition id;
		public @S(30) @OPT PunctuationLeftBracket leftBracket;
		public @S(40) @OPT PunctuationRightBracket rightBracket;
		public @S(50) @OPT Java_DataInitialValue initialValue;
	}

	@Override
	public void interpret(EagleInterpreter interpreter)
	{
		if (initialValue != null && initialValue.isPresent())
		{
			EagleValue value = interpreter.getEagleValue(initialValue);
			interpreter.setSymbol(id, id.toString(), value);
		}
	}

	@Override
	public ArrayList<AbstractStatement> transformStatement(EagleTransformer transformer,
			EagleGenerator<AbstractStatement, AbstractExpression, AbstractVariable, AbstractType> generator)
	{
		ArrayList<AbstractStatement> result = new ArrayList<AbstractStatement>();

		// Shane branch, Dec 2026: a variable that holds method values (DigitFunc[] f = {A::b})
		// takes the type the target infers for its initial value
		if (jtype.elementType().isFunctionalInterface())
		{
			ModernGenerator<AbstractStatement, AbstractExpression, AbstractVariable, AbstractType> mg =
					ModernGenerator.of(generator, "a variable holding a method value");
			if (initialValue == null || !initialValue.isPresent() || (moreIds != null && moreIds.size() > 0))
			{
				throw new RuntimeException("A method value variable needs one name and an initial value: " + this);
			}
			AbstractExpression initial = transformer.transformExpression(generator, initialValue.expression);
			result.add(mg.newFunctionValueDeclaration(id.getValue(), initial, this));
			return result;
		}

		AbstractType newType = Java_Type.findType(generator, jtype);

		String name = id.getValue();
		AbstractExpression initial = null;
		if (initialValue != null && initialValue.isPresent())
		{
			initial = transformer.transformExpression(generator, initialValue.expression);
		}
		result.add(generator.newDataDeclaration(StaticEnum.NONE, name, null, newType, initial, this));

		for (Java_MoreIdentifiers more : moreIds._elements)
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

	// Called directly from Java_Program for static class-level data
	public AbstractStatement transformStaticData(EagleTransformer transformer,
			EagleGenerator<AbstractStatement, AbstractExpression, AbstractVariable, AbstractType> generator)
	{
		AbstractType newType = Java_Type.findType(generator, jtype);

		String name = id.getValue();
		AbstractExpression initial = null;
		if (initialValue != null && initialValue.isPresent())
		{
			initial = transformer.transformExpression(generator, initialValue.expression);
		}
		
		int asgs = transformer._metrics.countAssignments(name, null);
		StaticEnum isConst = StaticEnum.NONE;
		if (asgs == 1) isConst = StaticEnum.CONST;			
		return generator.newDataDeclaration(isConst, name, null, newType, initial, this);
	}

	public static Java_Data newDataDeclaration(StaticEnum isStatic, String name, Java_Expression size, Java_Type type,
			Java_Expression initial, AbstractToken source)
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

		Java_Data data = new Java_Data();
		data.semicolon = new PunctuationSemicolon();

		// Set data name and type
		data.id = new Java_Variable_Definition();
		data.id.setValue(name);
		data.jtype = type;

		if (isStatic == StaticEnum.STATIC)
		{
			data.addModifier("static");
		}

		// Set the initial value, if any
		if (initial != null)
		{
			Java_DataInitialValue init = new Java_DataInitialValue();
			init.setPresent(true);
			init.equals = new PunctuationEquals();
			init.expression = initial;
			data.initialValue = init;
			data.initialValue.setPresent(true);
		}

		data.setTransformationSource(source);
		return data;
	}

	private boolean hasModifier(String what)
	{
		if (modifiers != null)
		{
			for (Java_DataModifier mod : modifiers._elements)
			{
				AbstractToken whichMod = mod.getWhich();
				if (whichMod instanceof Java_KeywordChoice)
				{
					Java_KeywordChoice kw = (Java_KeywordChoice) whichMod;
					if (what.equals(kw.getValue()))
					{
						return true;
					}
				}
			}
		}
		return false;
	}

	public void addModifier(String what)
	{
		if (!hasModifier(what))
		{
			Java_KeywordChoice kw = new Java_KeywordChoice();
			kw.setValue(what);
			Java_DataModifier mod = new Java_DataModifier();
			mod.setWhich(kw);
			if (modifiers == null)
			{
				modifiers = new TokenList<Java_DataModifier>();
				modifiers.setPresent(true);
			}
			modifiers.addToken(mod);
		}
	}
}
