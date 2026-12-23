// Copyright Eagle Legacy Modernization, 2010-date
// Generator words for collections, classes and exceptions (Dec 2026)

package com.eagle.programmar.Generate;

import java.util.ArrayList;

import com.eagle.shape.Shape;
import com.eagle.tokens.AbstractToken;
import com.eagle.tokens.interfaces.AbstractExpression;
import com.eagle.tokens.interfaces.AbstractStatement;
import com.eagle.tokens.interfaces.AbstractType;
import com.eagle.tokens.interfaces.AbstractVariable;

/**
 * The words a program with lists, dictionaries, objects and exceptions needs from a generator,
 * for every source language alike (condor docs/design-objects.md). A list, a dictionary and an
 * object are shared: a second name for one, or an argument, is the same one.
 *
 * Kept apart from ModernGenerator, whose words are about single values. A transform asks with
 * {@link #of}; a word the target does not speak yet stops by name.
 */
public interface ObjectGenerator<Stmt extends AbstractStatement, Expr extends AbstractExpression,
		Var extends AbstractVariable, Type extends AbstractType>
{
	/** The order a dictionary is walked in. */
	enum MapOrder { INSERTION, SORTED }

	/** The type a shape describes. Stops by name if any part of it is unknown or mixed. */
	default Type newShapeType(Shape shape, AbstractToken source) { throw noWord("the type " + shape); }

	/**
	 * A list, dictionary or object about to be known by one more name: assigned from a variable or
	 * field, passed, returned. Not for one just made. Targets that share by themselves give it back.
	 */
	default Expr newShared(Expr value, AbstractToken source) { throw noWord("sharing a list or an object"); }

	// Lists. Indexes count from zero and are in range; a source with other rules (Python's -1)
	// writes the index out first.

	default Expr newList(Type element, ArrayList<Expr> values, AbstractToken source) { throw noWord("a list"); }

	default Expr newListSize(Expr list, AbstractToken source) { throw noWord("the size of a list"); }

	default Expr newListGet(Expr list, Expr index, AbstractToken source) { throw noWord("an element of a list"); }

	default Stmt newListSet(Expr list, Expr index, Expr value, AbstractToken source) { throw noWord("setting an element of a list"); }

	default Stmt newListAdd(Expr list, Expr value, AbstractToken source) { throw noWord("adding to a list"); }

	/** Takes the element out and gives it back */
	default Expr newListRemoveAt(Expr list, Expr index, AbstractToken source) { throw noWord("removing from a list"); }

	default Expr newListContains(Expr list, Expr value, AbstractToken source) { throw noWord("looking for a value in a list"); }

	/** A new list, in ascending order; element says how to compare */
	default Expr newListSorted(Expr list, Shape element, AbstractToken source) { throw noWord("sorting a list"); }

	/** A new list, last element first */
	default Expr newListReversed(Expr list, AbstractToken source) { throw noWord("reversing a list"); }

	/** The elements from first up to but not including limit, as a new list; limit null: to the end */
	default Expr newListSlice(Expr list, Expr first, Expr limit, AbstractToken source) { throw noWord("a part of a list"); }

	/** The strings of a list with a separator between them */
	default Expr newListJoin(Expr list, Expr separator, AbstractToken source) { throw noWord("joining a list of strings"); }

	/** The parts of a string between separators; separator null: between runs of white space */
	default Expr newSplit(Expr string, Expr separator, AbstractToken source) { throw noWord("splitting a string"); }

	/** One turn per element. The body may add to the list and use it. */
	default Stmt newForEachInList(String name, Expr list, ArrayList<Stmt> body, AbstractToken source) { throw noWord("a loop over a list"); }

	// Dictionaries

	default Expr newMap(Type key, Type value, MapOrder order, AbstractToken source) { throw noWord("a dictionary"); }

	default Expr newMapSize(Expr map, AbstractToken source) { throw noWord("the size of a dictionary"); }

	/** The value of a key that is there */
	default Expr newMapGet(Expr map, Expr key, AbstractToken source) { throw noWord("a value of a dictionary"); }

	default Expr newMapGetOrDefault(Expr map, Expr key, Expr otherwise, AbstractToken source) { throw noWord("a value of a dictionary or a default"); }

	default Stmt newMapPut(Expr map, Expr key, Expr value, AbstractToken source) { throw noWord("setting a value of a dictionary"); }

	default Expr newMapContains(Expr map, Expr key, AbstractToken source) { throw noWord("looking for a key in a dictionary"); }

	default Stmt newMapRemove(Expr map, Expr key, AbstractToken source) { throw noWord("removing from a dictionary"); }

	/** The keys as a new list, in the dictionary's order */
	default Expr newMapKeys(Expr map, MapOrder order, AbstractToken source) { throw noWord("the keys of a dictionary"); }

	/** The values as a new list, in the dictionary's order */
	default Expr newMapValues(Expr map, MapOrder order, AbstractToken source) { throw noWord("the values of a dictionary"); }

	/** One turn per entry, over the entries there were at the start */
	default Stmt newForEachInMap(String key, String value, Expr map, MapOrder order, ArrayList<Stmt> body, AbstractToken source) { throw noWord("a loop over a dictionary"); }

	// Classes. Bases are added before the classes that extend them. Between addClass and doneClass,
	// addMethod, addMethodParameter, addStatement and doneMethod make the class's methods.

	/** base null: none */
	default void addClass(String name, String base, AbstractToken source) { throw noWord("a class"); }

	/** A field this class adds to its base's; its value until the constructor sets it is the type's empty one */
	default void addField(String name, Type type, AbstractToken source) { throw noWord("a field"); }

	/** Followed by the constructor's parameters and statements, then doneMethod */
	default void addConstructor(AbstractToken source) { throw noWord("a constructor"); }

	default void doneClass() { throw noWord("a class"); }

	default Expr newObject(String className, ArrayList<Expr> args, AbstractToken source) { throw noWord("creating an object"); }

	/** The object a method runs on */
	default Expr newThis(AbstractToken source) { throw noWord("this"); }

	default Expr newFieldGet(Expr object, String field, AbstractToken source) { throw noWord("a field of an object"); }

	default Stmt newFieldSet(Expr object, String field, Expr value, AbstractToken source) { throw noWord("setting a field of an object"); }

	/** The method of the object's own class, whatever the type of the expression says */
	default Expr newMethodCall(Expr object, String method, ArrayList<Expr> args, AbstractToken source) { throw noWord("calling a method of an object"); }

	/** The base's constructor, from a constructor */
	default Stmt newSuperConstructor(ArrayList<Expr> args, AbstractToken source) { throw noWord("calling the base's constructor"); }

	default Expr newSuperCall(String method, ArrayList<Expr> args, AbstractToken source) { throw noWord("calling the base's method"); }

	// Exceptions. kind is the source's own name for it (ValueError); caught kinds are matched by name.

	/** One catch: the kinds it takes (empty: all), the name it gives what it caught (null: none), what it does */
	class Catch<S>
	{
		public final ArrayList<String> kinds;
		public final String name;
		public final ArrayList<S> body;

		public Catch(ArrayList<String> kinds, String name, ArrayList<S> body)
		{
			this.kinds = kinds;
			this.name = name;
			this.body = body;
		}
	}

	/**
	 * Before anything is added: the functions, methods (Class.method) and constructors (Class) that
	 * can end in an exception. Worked out by ThrowAnalysis for every source language.
	 */
	default void setThrowing(java.util.Set<String> names) { if (!names.isEmpty()) throw noWord("exceptions"); }

	default Stmt newThrow(String kind, Expr message, AbstractToken source) { throw noWord("throwing an exception"); }

	/** finallyBody null: none */
	default Stmt newTry(ArrayList<Stmt> body, ArrayList<Catch<Stmt>> catches, ArrayList<Stmt> finallyBody, AbstractToken source) { throw noWord("catching an exception"); }

	/** The message of the exception a catch gave this name to */
	default Expr newExceptionMessage(String name, AbstractToken source) { throw noWord("the message of an exception"); }

	/** The generator as an ObjectGenerator, or a stop that names the construct and the target. */
	@SuppressWarnings("unchecked")
	static ObjectGenerator<AbstractStatement, AbstractExpression, AbstractVariable, AbstractType> of(Object generator, String construct)
	{
		if (generator instanceof ObjectGenerator)
		{
			return (ObjectGenerator<AbstractStatement, AbstractExpression, AbstractVariable, AbstractType>) generator;
		}
		throw new RuntimeException("The " + generator.getClass().getSimpleName() + " has no word for " + construct + " yet");
	}

	private RuntimeException noWord(String construct)
	{
		return new RuntimeException("The " + getClass().getSimpleName() + " has no word for " + construct + " yet");
	}
}
