// Copyright Eagle Legacy Modernization LLC, 2010-date
// Original author: Steven A. O'Hara, Jul 18, 2022

package com.eagle.programmar.Go.Statements;

import com.eagle.interpret.EagleInterpreter;
import com.eagle.interpret.EagleRunnable;
import com.eagle.programmar.Go.Go_Program;
import com.eagle.programmar.Go.Go_Program.Go_Element;
import com.eagle.programmar.Go.Go_Statement;
import com.eagle.programmar.Go.Go_Type;
import com.eagle.programmar.Go.Symbols.Go_Type_Definition;
import com.eagle.programmar.Go.Symbols.Go_Variable_Definition;
import com.eagle.programmar.Go.Terminals.Go_EOLN;
import com.eagle.programmar.Go.Terminals.Go_Keyword;
import com.eagle.tokens.AbstractToken;
import com.eagle.tokens.TokenList;
import com.eagle.tokens.TokenSequence;
import com.eagle.tokens.punctuation.PunctuationLeftBrace;
import com.eagle.tokens.punctuation.PunctuationRightBrace;

public class Go_TypeDefinition extends TokenSequence implements EagleRunnable
{
	public @S(10) Go_Keyword TYPE = new Go_Keyword("type");
	public @S(20) Go_Type_Definition typeName;
	public @S(30) @DOC("#Struct_types") Go_Keyword STRUCT = new Go_Keyword("struct");
	public @S(40) PunctuationLeftBrace leftBrace;
	public @S(50) Go_EOLN eoln1;
	public @S(60) TokenList<Go_StructLine> structLine;
	public @S(70) PunctuationRightBrace rightBrace;
	public @S(80) Go_EOLN eoln2;

	public static class Go_StructLine extends TokenSequence
	{
		public @S(10) Go_Variable_Definition fieldName;
		public @S(20) Go_Type typeName;
		public @S(30) Go_EOLN eoln;
	}

	// Added on the shane branch, Dec 2026: a type declaration does nothing when it runs;
	// the literals and zero values that use it find it with find().
	@Override
	public void interpret(EagleInterpreter interpreter)
	{
		// Nothing to do here
	}

	// The declaration of a type name as seen from a token: the enclosing blocks first, then the program
	public static Go_TypeDefinition find(AbstractToken from, String name)
	{
		for (AbstractToken parent = from; parent != null; parent = parent.getParent())
		{
			if (parent instanceof Go_BlockStatement)
			{
				for (Go_Statement stmt : ((Go_BlockStatement) parent).statements._elements)
				{
					Go_TypeDefinition def = matches(stmt.getWhich(), name);
					if (def != null) return def;
				}
			}
			else if (parent instanceof Go_Program)
			{
				for (Go_Element elt : ((Go_Program) parent).elements._elements)
				{
					AbstractToken which = elt.getWhich();
					if (which instanceof Go_Statement) which = ((Go_Statement) which).getWhich();
					Go_TypeDefinition def = matches(which, name);
					if (def != null) return def;
				}
			}
		}
		return null;
	}

	private static Go_TypeDefinition matches(AbstractToken token, String name)
	{
		if (token instanceof Go_TypeDefinition)
		{
			Go_TypeDefinition def = (Go_TypeDefinition) token;
			if (def.typeName.getValue().equals(name)) return def;
		}
		return null;
	}
}
