// Copyright Eagle Legacy Modernization LLC, 2010-date
// Added on the shane branch, Dec 2026: the StringComparison argument of StartsWith, IndexOf and the like.
// Ordinal and the culture comparisons agree on the strings these programs compare; only IgnoreCase differs.

package com.eagle.programmar.CSharp.Methods;

import com.eagle.programmar.CSharp.CSharp_Expression;
import com.eagle.programmar.CSharp.Expressions.CSharp_SubfieldExpression;
import com.eagle.programmar.CSharp.Expressions.CSharp_VariableExpression;
import com.eagle.programmar.CSharp.Symbols.CSharp_Identifier_Reference;
import com.eagle.tokens.AbstractToken;

public class CSharp_StringComparison
{
	// StringComparison.Ordinal, System.StringComparison.OrdinalIgnoreCase, ...
	public static boolean isComparison(CSharp_Expression expr)
	{
		if (expr == null || !(expr.getWhich() instanceof CSharp_SubfieldExpression)) return false;
		CSharp_SubfieldExpression subfield = (CSharp_SubfieldExpression) expr.getWhich();
		String left = lastName(subfield.left);
		return "StringComparison".equals(left) && lastName(subfield.right) != null;
	}

	public static boolean ignoresCase(CSharp_Expression expr)
	{
		String name = lastName(expr);
		return name != null && name.endsWith("IgnoreCase");
	}

	// Ordinal, OrdinalIgnoreCase, CurrentCulture, ...
	public static String comparisonName(CSharp_Expression expr)
	{
		return lastName(expr);
	}

	// The last identifier of a.b.c
	private static String lastName(CSharp_Expression expr)
	{
		AbstractToken which = expr.getWhich();
		if (which instanceof CSharp_SubfieldExpression)
		{
			return lastName(((CSharp_SubfieldExpression) which).right);
		}
		if (which instanceof CSharp_VariableExpression)
		{
			AbstractToken id = ((CSharp_VariableExpression) which).variable.firstId.getWhich();
			if (id instanceof CSharp_Identifier_Reference)
			{
				return ((CSharp_Identifier_Reference) id).getValue();
			}
		}
		return null;
	}
}
