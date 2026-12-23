// Copyright Eagle Legacy Modernization, 2010-date
// Generator words for constructs EagleGenerator does not name yet (Oct 2026)

package com.eagle.programmar.Generate;

import com.eagle.tokens.AbstractToken;
import com.eagle.tokens.interfaces.AbstractExpression;
import com.eagle.tokens.interfaces.AbstractStatement;
import com.eagle.tokens.interfaces.AbstractType;
import com.eagle.tokens.interfaces.AbstractVariable;

/**
 * The words a modern source language needs from a generator beyond EagleGenerator's: a
 * conditional expression first; function values, collections and objects to follow. A generator
 * that speaks them implements this; a transform asks with {@link #of} and stops by name when the
 * target does not. Kept beside the generators so EagleGenerator itself is unchanged; it can move
 * into EagleGenerator whenever that is wanted.
 */
public interface ModernGenerator<Stmt extends AbstractStatement, Expr extends AbstractExpression,
		Var extends AbstractVariable, Type extends AbstractType>
{
	/** cond ? whenTrue : whenFalse */
	Expr newConditionalExpression(Expr cond, Expr whenTrue, Expr whenFalse, AbstractToken source);

	/**
	 * A function value. Parameter types may be null where the profile saw none. Exactly one of
	 * body and exprBody is given. escapes: the value outlives the scope it was made in (it is
	 * returned), so it must own what it captures.
	 */
	Expr newClosure(java.util.ArrayList<String> names, java.util.ArrayList<Type> types,
			java.util.ArrayList<Stmt> body, Expr exprBody, boolean escapes, AbstractToken source);

	/** A variable that holds a function value; its type is the target's to infer. */
	Stmt newFunctionValueDeclaration(String name, Expr initial, AbstractToken source);

	/** The type of a function value with these parameter types and result (null: none). */
	Type newFunctionType(java.util.ArrayList<Type> params, Type returns, AbstractToken source);

	// Added on the shane branch, Dec 2026, for Java as a source language

	/** expr with leading and/or trailing whitespace removed (Java strip, stripLeading, stripTrailing) */
	default Expr newStripFunction(Expr expr, boolean leading, boolean trailing, AbstractToken source)
	{
		throw noWord("stripping white space from a string");
	}

	/** The number of elements in an array */
	default Expr newArrayLength(Expr expr, AbstractToken source)
	{
		throw noWord("the length of an array");
	}

	/** The type of an array of elementType */
	default Type newArrayType(Type elementType, AbstractToken source)
	{
		throw noWord("an array type");
	}

	/** A call through a function value; methodName is the interface method a Java caller names */
	default Expr newFunctionValueCall(Expr function, String methodName, java.util.ArrayList<Expr> args, AbstractToken source)
	{
		throw noWord("a call through a function value");
	}

	/** One element of an array that is not an array of strings: name[index], counted from zero */
	default Expr newArrayElement(String name, Expr index, AbstractToken source)
	{
		throw noWord("an element of an array");
	}

	/** The generator as a ModernGenerator, or a stop that names the construct and the target. */
	@SuppressWarnings("unchecked")
	static ModernGenerator<AbstractStatement, AbstractExpression, AbstractVariable, AbstractType> of(Object generator, String construct)
	{
		if (generator instanceof ModernGenerator)
		{
			return (ModernGenerator<AbstractStatement, AbstractExpression, AbstractVariable, AbstractType>) generator;
		}
		throw new RuntimeException("The " + generator.getClass().getSimpleName() + " has no word for " + construct + " yet");
	}

	// Added on the shane branch, Dec 2026: the words ordinary JavaScript needed beyond the author's
	// samples. Each stops by name in a generator that does not speak it yet.

	/** for (const x of items) or for (const [a, b] of items): one name, or several taken apart from each item. */
	default Stmt newForEachStatement(java.util.ArrayList<String> names, Expr collection,
			java.util.ArrayList<Stmt> actions, AbstractToken source)
	{
		throw noWord("a for-each loop");
	}

	/** [[a, b], [c, d]] whose columns hold different types: an array, by value, of tuples (a, b), (c, d). */
	default Expr newTupleArray(java.util.ArrayList<java.util.ArrayList<Expr>> rows, AbstractToken source)
	{
		throw noWord("an array of tuples");
	}

	/** A named function used as a value rather than called; its parameter types and result (null: none). */
	default Expr newFunctionReference(String name, java.util.ArrayList<Type> params, Type returns, AbstractToken source)
	{
		throw noWord("a function used as a value");
	}

	/** A variable whose type the target infers from its initial value. */
	default Stmt newInferredDeclaration(String name, Expr initial, AbstractToken source)
	{
		throw noWord("a declaration with an inferred type");
	}

	/** The string without white space at its end (JavaScript trimEnd), as a new string. */
	default Expr newTrimEndFunction(Expr expr, AbstractToken source)
	{
		throw noWord("trimming the end of a string");
	}

	/** Whether a number has no fractional part (JavaScript Number.isInteger). */
	default Expr newIsIntegerFunction(Expr expr, AbstractToken source)
	{
		throw noWord("testing a number for a whole value");
	}

	// Added on the shane branch, Dec 2026, for Python as a source language

	/** let mut x = x: a parameter the body assigns to, as a local of its own where the target's
	 * parameters cannot be assigned; null where they can. */
	default Stmt newParameterCopy(String name, Type type, AbstractToken source)
	{
		return null;
	}

	// Added on the shane branch, Dec 2026, for C#'s tuples, foreach and string methods

	/** The type of a tuple, (T1, T2, ...). */
	default Type newTupleType(java.util.ArrayList<Type> elements, AbstractToken source)
	{
		throw noWord("a tuple type");
	}

	/** The type of a plain function (a named method, nothing captured) with these parameters and result. */
	default Type newFunctionPointerType(java.util.ArrayList<Type> params, Type returns, AbstractToken source)
	{
		throw noWord("a function pointer type");
	}

	/** A tuple, (e1, e2, ...). */
	default Expr newTupleExpression(java.util.ArrayList<Expr> elements, AbstractToken source)
	{
		throw noWord("a tuple");
	}

	/**
	 * As newForEachStatement, over a list that is held by reference (a constant array, C#'s
	 * foreach): each element is copied out and the list can be walked again.
	 */
	default Stmt newForEachElementStatement(java.util.ArrayList<String> names, Expr collection,
			java.util.ArrayList<Stmt> actions, AbstractToken source)
	{
		throw noWord("a for-each loop");
	}

	/** The string without the given characters (null: white space) at its start, or else at its end. */
	default Expr newTrimSideFunction(Expr expr, boolean atStart, String chars, AbstractToken source)
	{
		throw noWord("trimming one side of a string");
	}

	/**
	 * Compare at most length chars of strA from indexA with those of strB from indexB, by char
	 * code: negative, zero or positive.
	 */
	default Expr newCompareOrdinal(Expr strA, Expr indexA, Expr strB, Expr indexB, Expr length, AbstractToken source)
	{
		throw noWord("an ordinal comparison of two substrings");
	}

	private RuntimeException noWord(String construct)
	{
		return new RuntimeException("The " + getClass().getSimpleName() + " has no word for " + construct + " yet");
	}
}
