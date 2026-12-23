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
	/**
	 * The order a dictionary is walked in. JAVA_HASH is what Java's HashMap and HashSet do, for keys
	 * that are strings, integers or booleans; the dictionary itself is an ordinary one.
	 */
	enum MapOrder { INSERTION, SORTED, JAVA_HASH }

	/** The type a shape describes. Stops by name if any part of it is unknown or mixed. */
	default Type newShapeType(Shape shape, AbstractToken source) { throw noWord("the type " + shape); }

	/**
	 * A list, dictionary, object, tuple or Nullable about to be known by one more name: assigned from
	 * a variable or field, passed, returned. Not for one just made. Targets that share by themselves give it back.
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
	 * can end in an exception. Worked out by ThrowAnalysis for every source language. A class that only
	 * inherits a constructor that can throw is named too, because it may be used before it is added.
	 */
	default void setThrowing(java.util.Set<String> names) { if (!names.isEmpty()) throw noWord("exceptions"); }

	default Stmt newThrow(String kind, Expr message, AbstractToken source) { throw noWord("throwing an exception"); }

	/** finallyBody null: none */
	default Stmt newTry(ArrayList<Stmt> body, ArrayList<Catch<Stmt>> catches, ArrayList<Stmt> finallyBody, AbstractToken source) { throw noWord("catching an exception"); }

	/** The message of the exception a catch gave this name to */
	default Expr newExceptionMessage(String name, AbstractToken source) { throw noWord("the message of an exception"); }

	// ---- The second set (2026-12-23), from what four source languages asked for ----

	/** Text, numbers, conversions, and the rest of lists and dictionaries: see Operation */
	default Expr newOperation(Operation operation, ArrayList<Expr> args, AbstractToken source) { throw noWord("the operation " + operation); }

	/** Before anything is added: every Integer of this program needs 64 bits (Python, JavaScript). */
	default void setWideIntegers() { throw noWord("integers of 64 bits"); }

	/** The next turn of the loop. Also allowed, like break, in the body of a try inside the loop. */
	default Stmt newContinueStatement(AbstractToken source) { throw noWord("continue"); }

	/**
	 * Statements and then a value, where an expression stands. The statements can declare names,
	 * loop and throw, but not return, break or continue out of the block.
	 */
	default Expr newBlockExpression(ArrayList<Stmt> stmts, Expr value, AbstractToken source) { throw noWord("statements inside an expression"); }

	/** What can never happen, or a method with no body: stops the program with the message. Not an exception. */
	default Stmt newUnreachable(String message, AbstractToken source) { throw noWord("a stop"); }

	// A value that may be missing (None, null, undefined). Its shape is Nullable(S), and it is a
	// different type from S: newNullable goes in, newNotNull comes out, and the source puts each
	// where it is needed.

	/** No value, where a Nullable(inner) is wanted */
	default Expr newNull(Type inner, AbstractToken source) { throw noWord("null"); }

	/** An S where a Nullable(S) is wanted. Not for what is Nullable(S) already. */
	default Expr newNullable(Expr value, AbstractToken source) { throw noWord("a value that may be null"); }

	default Expr newIsNull(Expr nullable, AbstractToken source) { throw noWord("a test for null"); }

	/** The S in a Nullable(S) known not to be null; the program stops if it is */
	default Expr newNotNull(Expr nullable, AbstractToken source) { throw noWord("a value that is not null"); }

	/** The S in a Nullable(S), or the other S. Both are worked out. */
	default Expr newNullOrElse(Expr nullable, Expr otherwise, AbstractToken source) { throw noWord("a value or a default"); }

	/** The value of a key, a Nullable of the map's value type: null when the key is not there */
	default Expr newMapFind(Expr map, Expr key, AbstractToken source) { throw noWord("looking up a dictionary"); }

	// Variables of the whole program, of any shape: static fields too. Declared anywhere, set by an
	// ordinary statement where the source gives it its first value. Its name is like no other in the
	// program, a local variable or parameter included, whatever the case of the letters.

	default void addGlobal(String name, Type type, AbstractToken source) { throw noWord("a global variable"); }

	default Expr newGlobalGet(String name, AbstractToken source) { throw noWord("a global variable"); }

	default Stmt newGlobalSet(String name, Expr value, AbstractToken source) { throw noWord("setting a global variable"); }

	// Sorting in place, stable. What is worked out for an element cannot throw.

	/** By a value of each element: a number, a string or a tuple of them. The element is called name in key. */
	default Stmt newListSortByKey(Expr list, String name, Type element, Expr key, boolean descending, AbstractToken source) { throw noWord("sorting a list by a key"); }

	/** By a number, Integer or Double, below zero when the first goes first. The elements are called first and second in order. */
	default Stmt newListSortByOrder(Expr list, String first, String second, Type element, Expr order, AbstractToken source) { throw noWord("sorting a list by a comparison"); }

	// Tuples. Shape: Tuple(S1,S2,...). Values, never changed.

	default Expr newTuple(ArrayList<Expr> values, AbstractToken source) { throw noWord("a tuple"); }

	/** An element of a tuple, counted from zero */
	default Expr newTupleGet(Expr tuple, int index, AbstractToken source) { throw noWord("an element of a tuple"); }

	/** newForEachInList over a list of tuples, each taken apart into these names */
	default Stmt newForEachTuple(ArrayList<String> names, Expr list, ArrayList<Stmt> body, AbstractToken source) { throw noWord("a loop over a list of tuples"); }

	// Classes

	/** Whether the object is of this class or one that extends it */
	default Expr newIsInstance(Expr object, String className, AbstractToken source) { throw noWord("a test for a class"); }

	/** The object, known to be of this class, as one */
	default Expr newDowncast(Expr object, String className, AbstractToken source) { throw noWord("a cast to a class"); }

	/** The name of the object's own class */
	default Expr newClassName(Expr object, AbstractToken source) { throw noWord("the name of a class"); }

	/** Whether two names are for the same object, list or dictionary */
	default Expr newIsSame(Expr left, Expr right, AbstractToken source) { throw noWord("a test for the same object"); }

	// Exceptions. A catch takes the kinds it lists and no others, so the source lists the kinds
	// that extend the one it catches too. name is the one the catch gave.

	/** The source's own name for what was caught, a String */
	default Expr newExceptionKind(String name, AbstractToken source) { throw noWord("the kind of an exception"); }

	/** What was caught, thrown again */
	default Stmt newRethrow(String name, AbstractToken source) { throw noWord("throwing an exception again"); }

	/** newThrow with an object of a class of the program: an exception class with fields or methods */
	default Stmt newThrowObject(String kind, Expr message, Expr object, AbstractToken source) { throw noWord("throwing an object"); }

	/** The object newThrowObject was given */
	default Expr newExceptionObject(String name, String className, AbstractToken source) { throw noWord("the object of an exception"); }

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
