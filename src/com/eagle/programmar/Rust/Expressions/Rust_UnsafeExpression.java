// Copyright Eagle Legacy Modernization LLC, 2010-date
// Added on the shane branch, Dec 2026: unsafe { expr }, to read or write a static mut variable.

package com.eagle.programmar.Rust.Expressions;

import com.eagle.generate.EagleGenerator;
import com.eagle.interpret.EagleInterpreter;
import com.eagle.interpret.EagleRunnable;
import com.eagle.programmar.Rust.Rust_Expression;
import com.eagle.programmar.Rust.Rust_Generator;
import com.eagle.programmar.Rust.Terminals.Rust_Keyword;
import com.eagle.tokens.AbstractToken;
import com.eagle.tokens.PrimaryOperator;
import com.eagle.tokens.interfaces.AbstractExpression;
import com.eagle.tokens.interfaces.AbstractStatement;
import com.eagle.tokens.interfaces.AbstractType;
import com.eagle.tokens.interfaces.AbstractVariable;
import com.eagle.tokens.punctuation.PunctuationLeftBrace;
import com.eagle.tokens.punctuation.PunctuationRightBrace;
import com.eagle.transform.EagleTransformableExpression;
import com.eagle.transform.EagleTransformer;

public class Rust_UnsafeExpression extends PrimaryOperator
		implements EagleRunnable, EagleTransformableExpression
{
	public @S(10) @DOC("expressions/block-expr.html#unsafe-blocks") Rust_Keyword UNSAFE = new Rust_Keyword("unsafe");
	public @S(20) PunctuationLeftBrace leftBrace;
	public @S(30) Rust_Expression expr;
	public @S(40) PunctuationRightBrace rightBrace;

	@Override
	public void interpret(EagleInterpreter interpreter)
	{
		interpreter.tryToInterpret(expr);
	}

	@Override
	public AbstractExpression transformExpression(EagleTransformer transformer,
			EagleGenerator<AbstractStatement, AbstractExpression, AbstractVariable, AbstractType> generator)
	{
		return transformer.transformExpression(generator, expr);
	}

	public static Rust_Expression generateUnsafe(Rust_Expression theExpr, AbstractToken source)
	{
		Rust_UnsafeExpression unsafe = new Rust_UnsafeExpression();
		unsafe.leftBrace = new PunctuationLeftBrace();
		unsafe.expr = theExpr;
		unsafe.rightBrace = new PunctuationRightBrace();
		unsafe.setTransformationSource(source);
		return Rust_Generator.wrapExpression(unsafe);
	}
}
