// Copyright Eagle Legacy Modernization, 2010-date
// Everyday operations on text, numbers and lists, one name each for every source language (Dec 2026)

package com.eagle.programmar.Generate;

/**
 * What ObjectGenerator.newOperation can do. Each says its arguments and its result; an argument
 * that is a Double must be one (convert an Integer first). Text is counted in characters. A result
 * is always a new value, never a borrowed one. An operation marked (statement) has no result: wrap
 * it in newExpressionStatement.
 */
public enum Operation
{
	// Text. A character is a String of length one.
	TEXT_LENGTH(1), // (text) Integer. newLengthFunction counts bytes in Rust; this counts characters
	TEXT_UPPER(1), // (text)
	TEXT_LOWER(1), // (text)
	TEXT_CONTAINS(2), // (text, part) Boolean
	TEXT_STARTS(2), // (text, part) Boolean
	TEXT_ENDS(2), // (text, part) Boolean
	TEXT_CHAR_AT(2), // (text, index) String; the index is in range
	TEXT_CHARS(1), // (text) List(String), one per character
	TEXT_PART(3), // (text, first, limit) String, up to but not including limit; both are cut to the text's length
	TEXT_REPEAT(2), // (text, times) String; empty for zero or less
	TEXT_PAD_START(3), // (text, width, fill) String; fill is one character; padded on the left, for a right-aligned column
	TEXT_PAD_END(3), // (text, width, fill)
	TEXT_REPLACE_FIRST(3), // (text, find, with)
	TEXT_REPLACE_ALL(3), // (text, find, with)
	TEXT_INDEX_OF(3), // (text, find, from) Integer, -1 if it is not there
	TEXT_LAST_INDEX_OF(2), // (text, find) Integer, -1 if it is not there
	TEXT_TRIM(1), // (text) without white space at either end
	TEXT_TRIM_START(1), // (text)
	TEXT_TRIM_END(1), // (text)
	TEXT_REVERSED(1), // (text)
	TEXT_CHAR_CODE(1), // (text) Integer, of its first character
	TEXT_FROM_CHAR_CODE(1), // (code) String
	TEXT_IS_DIGITS(1), // (text) Boolean: not empty, and every character is 0 to 9
	TEXT_IS_LETTERS(1), // (text) Boolean: not empty, and every character is a letter
	TEXT_IS_SPACE(1), // (text) Boolean: not empty, and every character is white space
	TEXT_IS_UPPER(1), // (text) Boolean: has a letter with a case, and none in lower case
	TEXT_IS_LOWER(1), // (text) Boolean: has a letter with a case, and none in upper case
	TEXT_COMPARE(2), // (a, b) Integer: -1, 0 or 1, by character code

	// Text to number: a Nullable, null when the text (white space at its ends aside) is not one
	TEXT_TO_INTEGER(1), // (text) Nullable(Integer): an optional sign and digits
	TEXT_TO_DOUBLE(1), // (text) Nullable(Double)

	// Number to text, as the source language prints it
	DOUBLE_TEXT_PYTHON(1), // (Double) 2.0, 1e+16
	DOUBLE_TEXT_JAVA(1), // (Double) 2.0, 1.0E10
	DOUBLE_TEXT_JAVASCRIPT(1), // (Double) 2, 1e+21
	DOUBLE_TEXT_CSHARP(1), // (Double) 2, 1E+17
	FIXED_HALF_EVEN(2), // (Double, decimals) String: Python's .2f and C#'s F2 (checked against .NET)
	FIXED_HALF_UP(2), // (Double, decimals) String: JavaScript's toFixed
	FIXED_HALF_UP_DECIMAL(2), // (Double, decimals) String: Java's %.2f, which rounds the number as it is printed
	GROUP_THOUSANDS(1), // (text of a number) String, with commas: 1,234,567.5

	CLOCK_SECONDS(0), // Double: seconds since 1970, with a fraction

	// Decimal numbers, held as their text: "12.50". How many decimals it has is part of the value. All of this is
	// what .NET's decimal does, and was compared with it; compare two of them with DECIMAL_COMPARE, never as text.
	DECIMAL_ADD(2), DECIMAL_SUBTRACT(2), DECIMAL_MULTIPLY(2), DECIMAL_DIVIDE(2), DECIMAL_REMAINDER(2), // (decimal, decimal) decimal
	DECIMAL_COMPARE(2), // (decimal, decimal) Integer: -1, 0 or 1, and 1.0 is 1.00
	DECIMAL_ROUND(3), // (decimal, decimals, "EVEN" | "AWAY" | "DOWN" | "UP" | "FLOOR" | "CEILING") decimal: one with fewer decimals stays as it is
	DECIMAL_FIXED(2), // (decimal, decimals) String: F2, a half going away from zero
	DECIMAL_FROM_DOUBLE(1), // (Double) decimal, to 15 digits
	DECIMAL_TO_DOUBLE(1), // (decimal) Double

	// Doubles to a Double
	SQRT(1), POW(2), EXP(1), LOG(1), LOG10(1), LOG2(1), SIN(1), COS(1), TAN(1), ASIN(1), ACOS(1), ATAN(1), ATAN2(2), HYPOT(2),
	FLOOR(1), CEILING(1), TRUNCATE(1),
	ROUND_HALF_UP(1), // JavaScript and Java Math.round: a half goes to the larger number
	ROUND_HALF_EVEN(1), // Python round, C# Math.Round
	ABS(1), MIN(2), MAX(2), // On Doubles
	DIVIDE(2), // The true quotient: 7.0 / 2.0 is 3.5
	REMAINDER(2), // The sign of the first, as % in Java, C# and JavaScript

	// Integers (or Longs, both alike) to the same
	INTEGER_ABS(1), INTEGER_MIN(2), INTEGER_MAX(2),
	INTEGER_POW(2), // The second is not negative
	INTEGER_DIVIDE(2), // Toward zero: Java, C#
	INTEGER_REMAINDER(2), // The sign of the first: Java, C#
	FLOOR_DIVIDE(2), // Toward minus infinity: Python's //
	FLOOR_REMAINDER(2), // The sign of the second: Python's %
	WRAP_ADD(2), WRAP_SUBTRACT(2), WRAP_MULTIPLY(2), // Integers of 32 bits that wrap round

	// From one kind of number to another
	INTEGER_TO_DOUBLE(1), // Or a Long
	INTEGER_TO_LONG(1),
	LONG_TO_INTEGER(1), // The low 32 bits
	DOUBLE_TO_INTEGER(1), // Toward zero
	DOUBLE_TO_LONG(1), // Toward zero

	// Lists. Another name for the list sees the change.
	LIST_INSERT(3), // (list, index, value) (statement)
	LIST_ADD_ALL(2), // (list, other list) (statement)
	LIST_CLEAR(1), // (list) (statement)
	LIST_REVERSE(1), // (list) (statement), in place
	LIST_INDEX_OF(2), // (list, value) Integer, -1 if it is not there
	LIST_COPY(1), // (list) a new list with the same elements
	LIST_REPEAT(2), // (list, times) a new list: Python's [0] * n
	LIST_SAME(2), // (list, other list) Boolean: equal element by element, all the way down

	// Dictionaries
	MAP_CLEAR(1), // (map) (statement)
	MAP_COPY(1); // (map) a new dictionary with the same entries

	/** How many arguments it takes */
	public final int arity;

	Operation(int arity)
	{
		this.arity = arity;
	}
}
