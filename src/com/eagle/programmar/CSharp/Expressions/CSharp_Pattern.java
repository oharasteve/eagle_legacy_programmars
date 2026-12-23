// Copyright Eagle Legacy Modernization LLC, 2010-date
// Added on the shane branch, Dec 2026: a pattern after "is": >= 0 and <= 9, not null, (1 or 2)

package com.eagle.programmar.CSharp.Expressions;

import com.eagle.generate.EagleGenerator;
import com.eagle.generate.LogicalOrEnum;
import com.eagle.generate.RelationalEnum;
import com.eagle.generate.TypeEnum;
import com.eagle.interpret.EagleInterpreter;
import com.eagle.math.EagleValue;
import com.eagle.metrics.Operator2Metrics.Oper2Types;
import com.eagle.programmar.CSharp.CSharp_Expression;
import com.eagle.programmar.CSharp.Terminals.CSharp_Character_Literal;
import com.eagle.programmar.CSharp.Terminals.CSharp_Keyword;
import com.eagle.programmar.CSharp.Terminals.CSharp_KeywordChoice;
import com.eagle.programmar.CSharp.Terminals.CSharp_Literal;
import com.eagle.programmar.CSharp.Terminals.CSharp_Number;
import com.eagle.programmar.CSharp.Terminals.CSharp_Punctuation;
import com.eagle.programmar.CSharp.Terminals.CSharp_PunctuationChoice;
import com.eagle.tokens.AbstractToken;
import com.eagle.tokens.TokenChooser;
import com.eagle.tokens.TokenList;
import com.eagle.tokens.TokenSequence;
import com.eagle.tokens.interfaces.AbstractExpression;
import com.eagle.tokens.interfaces.AbstractStatement;
import com.eagle.tokens.interfaces.AbstractType;
import com.eagle.tokens.interfaces.AbstractVariable;
import com.eagle.tokens.punctuation.PunctuationLeftParen;
import com.eagle.tokens.punctuation.PunctuationRightParen;
import com.eagle.transform.EagleTransformableExpression;
import com.eagle.transform.EagleTransformer;

// Lowest first: or, then and, then not and the primary patterns
public class CSharp_Pattern extends TokenSequence
{
	public @S(10) CSharp_PatternConjunction first;
	public @S(20) @OPT TokenList<CSharp_PatternOr> more;

	public static class CSharp_PatternOr extends TokenSequence
	{
		public @S(10) CSharp_Keyword OR = new CSharp_Keyword("or");
		public @S(20) CSharp_PatternConjunction conjunction;
	}

	public static class CSharp_PatternConjunction extends TokenSequence
	{
		public @S(10) CSharp_PrimaryPattern first;
		public @S(20) @OPT TokenList<CSharp_PatternAnd> more;

		public boolean matches(EagleInterpreter interpreter, EagleValue value)
		{
			if (!first.matches(interpreter, value)) return false;
			for (CSharp_PatternAnd and : more._elements)
			{
				if (!and.pattern.matches(interpreter, value)) return false;
			}
			return true;
		}
	}

	public static class CSharp_PatternAnd extends TokenSequence
	{
		public @S(10) CSharp_Keyword AND = new CSharp_Keyword("and");
		public @S(20) CSharp_PrimaryPattern pattern;
	}

	public static class CSharp_PrimaryPattern extends TokenChooser
	{
		public @CHOICE static class CSharp_NotPattern extends TokenSequence
		{
			public @S(10) CSharp_Keyword NOT = new CSharp_Keyword("not");
			public @S(20) CSharp_PrimaryPattern pattern;
		}

		public @CHOICE static class CSharp_ParenthesizedPattern extends TokenSequence
		{
			public @S(10) PunctuationLeftParen leftParen;
			public @S(20) @NOSPACE CSharp_Pattern pattern;
			public @S(30) @NOSPACE PunctuationRightParen rightParen;
		}

		public @CHOICE static class CSharp_RelationalPattern extends TokenSequence
		{
			public @S(10) CSharp_PunctuationChoice operator = new CSharp_PunctuationChoice("<=", ">=", "<", ">");
			public @S(20) CSharp_PatternConstant constant;
		}

		public @CHOICE static class CSharp_ConstantPattern extends TokenSequence
		{
			public @S(10) CSharp_PatternConstant constant;
		}

		public boolean matches(EagleInterpreter interpreter, EagleValue value)
		{
			AbstractToken which = getWhich();
			if (which instanceof CSharp_NotPattern)
			{
				return !((CSharp_NotPattern) which).pattern.matches(interpreter, value);
			}
			if (which instanceof CSharp_ParenthesizedPattern)
			{
				return ((CSharp_ParenthesizedPattern) which).pattern.matches(interpreter, value);
			}
			if (which instanceof CSharp_RelationalPattern)
			{
				CSharp_RelationalPattern rel = (CSharp_RelationalPattern) which;
				EagleValue constant = rel.constant.evaluate(interpreter);
				if (value == null || constant == null) return false;
				double left = value.forceDoubleValue();
				double right = constant.forceDoubleValue();
				switch (rel.operator.getValue())
				{
				case "<":
					return left < right;
				case "<=":
					return left <= right;
				case ">":
					return left > right;
				case ">=":
					return left >= right;
				}
				throw new RuntimeException("Unexpected relational pattern: " + rel.operator.getValue());
			}
			if (which instanceof CSharp_ConstantPattern)
			{
				EagleValue constant = ((CSharp_ConstantPattern) which).constant.evaluate(interpreter);
				return CSharp_PatternConstant.sameValue(value, constant);
			}
			throw new RuntimeException("Unexpected pattern: " + which);
		}

		public AbstractExpression transform(EagleTransformer transformer,
				EagleGenerator<AbstractStatement, AbstractExpression, AbstractVariable, AbstractType> generator,
				CSharp_Expression subject)
		{
			return transformPrimary(this, transformer, generator, subject);
		}
	}

	// Added for the transform: the primary pattern as a test of subject
	static AbstractExpression transformPrimary(CSharp_PrimaryPattern prim, EagleTransformer transformer,
			EagleGenerator<AbstractStatement, AbstractExpression, AbstractVariable, AbstractType> generator,
			CSharp_Expression subject)
	{
		AbstractToken which = prim.getWhich();
		if (which instanceof CSharp_PrimaryPattern.CSharp_NotPattern)
		{
			CSharp_PrimaryPattern inner = ((CSharp_PrimaryPattern.CSharp_NotPattern) which).pattern;
			AbstractExpression test = inner.transform(transformer, generator, subject);
			test = generator.newParenthesizedExpression(test, which);
			return generator.newLogicalNotExpression(test, which);
		}
		if (which instanceof CSharp_PrimaryPattern.CSharp_ParenthesizedPattern)
		{
			CSharp_Pattern inner = ((CSharp_PrimaryPattern.CSharp_ParenthesizedPattern) which).pattern;
			AbstractExpression test = inner.transform(transformer, generator, subject);
			return generator.newParenthesizedExpression(test, which);
		}

		RelationalEnum relOp = RelationalEnum.EQUALS;
		CSharp_PatternConstant constant;
		if (which instanceof CSharp_PrimaryPattern.CSharp_RelationalPattern)
		{
			CSharp_PrimaryPattern.CSharp_RelationalPattern rel = (CSharp_PrimaryPattern.CSharp_RelationalPattern) which;
			constant = rel.constant;
			switch (rel.operator.getValue())
			{
			case "<":
				relOp = RelationalEnum.LESS_THAN;
				break;
			case "<=":
				relOp = RelationalEnum.LESS_EQUALS;
				break;
			case ">":
				relOp = RelationalEnum.GREATER_THAN;
				break;
			case ">=":
				relOp = RelationalEnum.GREATER_EQUALS;
				break;
			default:
				throw new RuntimeException("Unexpected relational pattern: " + rel.operator.getValue());
			}
		}
		else
		{
			constant = ((CSharp_PrimaryPattern.CSharp_ConstantPattern) which).constant;
		}

		TypeEnum type = constant.constantType();
		AbstractExpression left = transformer.transformExpression(generator, subject);
		AbstractExpression right = constant.transform(transformer, generator);
		return generator.newRelationalExpression(new Oper2Types(type, type), left, relOp, right, which);
	}

	// A constant in a pattern: 9, -1, "abc", 'x', true, null
	public static class CSharp_PatternConstant extends TokenChooser
	{
		public @CHOICE CSharp_Number XXnumber;
		public @CHOICE CSharp_Literal XXliteral;
		public @CHOICE CSharp_Character_Literal XXcharacter;
		public @CHOICE CSharp_KeywordChoice XXkeyword = new CSharp_KeywordChoice("true", "false", "null");

		public @CHOICE static class CSharp_NegativeConstant extends TokenSequence
		{
			public @S(10) CSharp_Punctuation minus = new CSharp_Punctuation('-');
			public @S(20) @NOSPACE CSharp_Number number;
		}

		// The constant's value, null for null
		public EagleValue evaluate(EagleInterpreter interpreter)
		{
			AbstractToken which = getWhich();
			if (which instanceof CSharp_KeywordChoice)
			{
				String word = ((CSharp_KeywordChoice) which).getValue();
				if (word.equals("null")) return null;
				interpreter.pushBool(word.equals("true"));
				return interpreter.popEagleValue();
			}
			if (which instanceof CSharp_NegativeConstant)
			{
				EagleValue number = interpreter.getEagleValue(((CSharp_NegativeConstant) which).number);
				if (number.isDouble())
				{
					interpreter.pushDouble(-number.forceDoubleValue());
				}
				else
				{
					interpreter.pushInt(-number.forceIntegerValue());
				}
				return interpreter.popEagleValue();
			}
			return interpreter.getEagleValue(which);
		}

		// For the transform: what kind of constant this is
		public TypeEnum constantType()
		{
			AbstractToken which = getWhich();
			if (which instanceof CSharp_Literal) return TypeEnum.STRING;
			if (which instanceof CSharp_Character_Literal) return TypeEnum.CHAR;
			if (which instanceof CSharp_KeywordChoice)
			{
				if (((CSharp_KeywordChoice) which).getValue().equals("null"))
				{
					throw new RuntimeException("Need to implement: a null pattern");
				}
				return TypeEnum.BOOLEAN;
			}
			CSharp_Number num = (which instanceof CSharp_NegativeConstant)
					? ((CSharp_NegativeConstant) which).number : (CSharp_Number) which;
			String text = num.getValue().toLowerCase();
			boolean isDouble = text.contains(".") || text.endsWith("f") || text.endsWith("d") || text.endsWith("m")
					|| (text.contains("e") && !text.startsWith("0x"));
			return isDouble ? TypeEnum.DOUBLE : TypeEnum.INTEGER;
		}

		public AbstractExpression transform(EagleTransformer transformer,
				EagleGenerator<AbstractStatement, AbstractExpression, AbstractVariable, AbstractType> generator)
		{
			AbstractToken which = getWhich();
			if (which instanceof CSharp_KeywordChoice)
			{
				constantType(); // null stops here
				return generator.newLogicalExpression(((CSharp_KeywordChoice) which).getValue().equals("true"), this);
			}
			if (which instanceof CSharp_NegativeConstant)
			{
				return generator.newNumberExpression("-" + ((CSharp_NegativeConstant) which).number.getValue(), this);
			}
			return ((EagleTransformableExpression) which).transformExpression(transformer, generator);
		}

		public static boolean sameValue(EagleValue value, EagleValue constant)
		{
			if (value == null || constant == null) return value == constant;
			if (value.isString() || constant.isString())
			{
				return value.isString() && constant.isString()
						&& value.forceStringValue().equals(constant.forceStringValue());
			}
			if (value.isBoolean() || constant.isBoolean())
			{
				return value.isBoolean() && constant.isBoolean()
						&& value.forceBooleanValue() == constant.forceBooleanValue();
			}
			return value.forceDoubleValue() == constant.forceDoubleValue();
		}
	}

	public boolean matches(EagleInterpreter interpreter, EagleValue value)
	{
		if (first.matches(interpreter, value)) return true;
		for (CSharp_PatternOr or : more._elements)
		{
			if (or.conjunction.matches(interpreter, value)) return true;
		}
		return false;
	}

	// ================ Transform ================
	// subject is x in "x is pattern"; it is transformed afresh for each test in the pattern,
	// so it must be free of side effects (CSharp_IsPatternExpression checks that).

	public AbstractExpression transform(EagleTransformer transformer,
			EagleGenerator<AbstractStatement, AbstractExpression, AbstractVariable, AbstractType> generator,
			CSharp_Expression subject)
	{
		AbstractExpression result = transformConjunction(transformer, generator, subject, first);
		for (CSharp_PatternOr or : more._elements)
		{
			AbstractExpression right = transformConjunction(transformer, generator, subject, or.conjunction);
			result = generator.newLogicalOrExpression(result, LogicalOrEnum.OR, right, this);
		}
		return result;
	}

	// Several tests are parenthesized, so x is 1 or 2 stays one operand wherever it is
	public boolean isCompound()
	{
		return more.size() > 0 || first.more.size() > 0;
	}

	private static AbstractExpression transformConjunction(EagleTransformer transformer,
			EagleGenerator<AbstractStatement, AbstractExpression, AbstractVariable, AbstractType> generator,
			CSharp_Expression subject, CSharp_PatternConjunction conj)
	{
		AbstractExpression result = conj.first.transform(transformer, generator, subject);
		for (CSharp_PatternAnd and : conj.more._elements)
		{
			AbstractExpression right = and.pattern.transform(transformer, generator, subject);
			result = generator.newLogicalAndExpression(result, right, conj);
		}
		return result;
	}
}
