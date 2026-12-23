// Copyright Eagle Legacy Modernization LLC, 2010-date
// Added on the shane branch, Dec 2026: what the C interpreter shares between the grammar's
// interpret methods: struct tags, typedefs and #define'd macros, static locals, objects that
// can be assigned (variables, array elements, chars in a buffer, struct fields), sizeof,
// the conversions a declared type makes, and calling a function.

package com.eagle.programmar.C.Runtime;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.WeakHashMap;

import com.eagle.interpret.EagleInterpreter;
import com.eagle.interpret.EagleRunnableWithResult.Eagle_Statement_Result;
import com.eagle.io.EaglePrinter;
import com.eagle.math.EagleBoolean;
import com.eagle.math.EagleDouble;
import com.eagle.math.EagleInteger;
import com.eagle.math.EagleString;
import com.eagle.math.EagleValue;
import com.eagle.programmar.C.C_ArgumentList;
import com.eagle.programmar.C.C_ArgumentList.C_MoreArgument;
import com.eagle.programmar.C.C_Data.C_RegularData;
import com.eagle.programmar.C.C_Data.C_RegularData.C_MoreIdentifiers;
import com.eagle.programmar.C.C_Expression;
import com.eagle.programmar.C.C_Function;
import com.eagle.programmar.C.C_Function.C_FunctionImplementation;
import com.eagle.programmar.C.C_Function.C_FunctionParameter;
import com.eagle.programmar.C.C_Function.C_FunctionRegularParameter;
import com.eagle.programmar.C.C_Function.C_Function_TypeAndName;
import com.eagle.programmar.C.C_Function.C_MoreParameterDefs;
import com.eagle.programmar.C.C_Program.C_StatementOrComment;
import com.eagle.programmar.C.C_Subscript;
import com.eagle.programmar.C.C_TypeDef;
import com.eagle.programmar.C.C_TypeDef.C_TypeDef_What.C_TypeDef_Data;
import com.eagle.programmar.C.C_TypeDef.C_TypeDef_What.C_TypeDef_Data.C_TypeDefMore;
import com.eagle.programmar.C.C_TypeDef.C_TypeDef_What.C_TypeDef_Function;
import com.eagle.programmar.C.C_TypeDef.C_TypeDef_What.C_TypeDef_NoParensFunction;
import com.eagle.programmar.C.C_Variable;
import com.eagle.programmar.C.C_Variable.C_CastedVariable;
import com.eagle.programmar.C.C_Variable.C_ExtendedIdentifier;
import com.eagle.programmar.C.C_Variable.C_ExtendedIdentifier.C_ArrowIdentifier;
import com.eagle.programmar.C.C_Variable.C_ExtendedIdentifier.C_DotIdentifier;
import com.eagle.programmar.C.C_Variable.C_VariableStar;
import com.eagle.programmar.C.Expressions.C_ArrowSubfield;
import com.eagle.programmar.C.Expressions.C_DotSubfield;
import com.eagle.programmar.C.Expressions.C_ExpressionList;
import com.eagle.programmar.C.Expressions.C_Literals;
import com.eagle.programmar.C.Expressions.C_Parenthesized_Expression;
import com.eagle.programmar.C.Expressions.C_StarExpression;
import com.eagle.programmar.C.Expressions.C_SubscriptExpression;
import com.eagle.programmar.C.Expressions.C_VariableExpression;
import com.eagle.programmar.C.Statements.C_ForStatement.C_ForWithType;
import com.eagle.programmar.C.Symbols.C_Identifier_Reference;
import com.eagle.programmar.C.Types.C_FunctionPointer;
import com.eagle.programmar.C.Types.C_TypeStruct;
import com.eagle.programmar.C.Types.C_TypeStruct.C_FieldOrComment;
import com.eagle.programmar.C.Types.C_TypeStruct.C_FieldOrComment.C_Field;
import com.eagle.programmar.C.Types.C_TypeStruct.C_FieldOrComment.C_Field.C_MoreFields;
import com.eagle.programmar.C.Types.C_TypeStruct.C_StructBody;
import com.eagle.programmar.CMacro.CMacro_StatementOrComment;
import com.eagle.programmar.CMacro.Statements.CMacro_Define_Statement;
import com.eagle.programmar.CMacro.Statements.CMacro_Define_Statement.CMacro_Parameters.CMacro_Param;
import com.eagle.programmar.CMacro.Statements.CMacro_Undef_Statement;
import com.eagle.tokens.AbstractFunction;
import com.eagle.tokens.AbstractToken;
import com.eagle.tokens.DefinitionInterface;
import com.eagle.tokens.TokenList;

public class C_Runtime
{
	private static WeakHashMap<EagleInterpreter, C_Runtime> _runtimes = new WeakHashMap<EagleInterpreter, C_Runtime>();

	private EagleInterpreter _interp;
	private HashMap<String, C_StructBody> _structs = new HashMap<String, C_StructBody>();
	private HashMap<String, C_TypeInfo> _typedefs = new HashMap<String, C_TypeInfo>();
	private HashMap<String, CMacro_Define_Statement> _macros = new HashMap<String, CMacro_Define_Statement>();
	private HashMap<String, C_Expression> _expansions = new HashMap<String, C_Expression>();
	private HashMap<AbstractToken, EagleValue> _statics = new HashMap<AbstractToken, EagleValue>();
	private EagleValue _returnValue = null;

	private C_Runtime(EagleInterpreter interp)
	{
		_interp = interp;
	}

	public static synchronized C_Runtime of(EagleInterpreter interp)
	{
		C_Runtime runtime = _runtimes.get(interp);
		if (runtime == null)
		{
			runtime = new C_Runtime(interp);
			_runtimes.put(interp, runtime);
		}
		return runtime;
	}

	// A fresh program run: no statics, structs or macros from an earlier run of the same tree
	public static synchronized C_Runtime reset(EagleInterpreter interp)
	{
		C_Runtime runtime = new C_Runtime(interp);
		_runtimes.put(interp, runtime);
		return runtime;
	}

	public EagleInterpreter getInterpreter()
	{
		return _interp;
	}

	///////////////////////////////////////////////////////////////
	// Struct tags and typedefs

	public void registerStruct(C_TypeStruct struct)
	{
		if (struct.def != null && struct.def.isPresent() && struct.body != null && struct.body.isPresent())
		{
			_structs.put(struct.def.getValue(), struct.body);
		}
	}

	public C_StructBody findStruct(C_TypeStruct struct)
	{
		if (struct.body != null && struct.body.isPresent()) return struct.body;
		return findStruct(struct.def.getValue());
	}

	public C_StructBody findStruct(String tag)
	{
		C_StructBody body = _structs.get(tag);
		if (body == null) throw new RuntimeException("struct " + tag + " is not defined (yet)");
		return body;
	}

	public C_TypeInfo findTypedef(String name)
	{
		return _typedefs.get(name);
	}

	public void registerTypedef(C_TypeDef typedef)
	{
		AbstractToken which = typedef.what.getWhich();
		if (which instanceof C_TypeDef_Data)
		{
			C_TypeDef_Data data = (C_TypeDef_Data) which;
			registerStructIn(data.type);
			int stars = (data.stars != null && data.stars.size() > 0) ? data.stars.size() : 0;
			_typedefs.put(data.typeName.getValue(), C_TypeInfo.of(this, data.type, stars));
			if (data.more != null && data.more.size() > 0)
			{
				for (C_TypeDefMore more : data.more._elements)
				{
					int stars2 = (more.stars != null && more.stars.size() > 0) ? more.stars.size() : 0;
					_typedefs.put(more.typeName.getValue(), C_TypeInfo.of(this, data.type, stars2));
				}
			}
		}
		else if (which instanceof C_TypeDef_Function)
		{
			C_TypeDef_Function func = (C_TypeDef_Function) which;
			C_TypeInfo info = C_TypeInfo.functionPointer();
			info._pointers = (func.stars != null && func.stars.size() > 0) ? func.stars.size() : 0;
			_typedefs.put(func.funcName.getValue(), info);
		}
		else if (which instanceof C_TypeDef_NoParensFunction)
		{
			C_TypeDef_NoParensFunction func = (C_TypeDef_NoParensFunction) which;
			C_TypeInfo info = C_TypeInfo.functionPointer();
			info._pointers = 0;
			_typedefs.put(func.funcName.getValue(), info);
		}
	}

	// struct place { ... } used inside a declaration also defines the tag
	public void registerStructIn(com.eagle.programmar.C.C_Type ctype)
	{
		AbstractToken base = ctype.base.getWhich();
		if (base instanceof C_TypeStruct) registerStruct((C_TypeStruct) base);
	}

	///////////////////////////////////////////////////////////////
	// Macros: #define NAME text and #define NAME(params) text, expanded where they are used

	public void collectMacro(CMacro_StatementOrComment macro)
	{
		AbstractToken which = macro.stmt.getWhich();
		if (which instanceof CMacro_Define_Statement)
		{
			CMacro_Define_Statement define = (CMacro_Define_Statement) which;
			_macros.put(define.var.getValue(), define);
		}
		else if (which instanceof CMacro_Undef_Statement)
		{
			String undef = ((CMacro_Undef_Statement) which).toString();
			for (String name : new ArrayList<String>(_macros.keySet()))
			{
				if (undef.endsWith(" " + name)) _macros.remove(name);
			}
		}
	}

	public boolean isObjectMacro(String name)
	{
		CMacro_Define_Statement define = _macros.get(name);
		return define != null && (define.params == null || !define.params.isPresent());
	}

	public boolean isFunctionMacro(String name)
	{
		CMacro_Define_Statement define = _macros.get(name);
		return define != null && define.params != null && define.params.isPresent();
	}

	public EagleValue expandObjectMacro(String name)
	{
		CMacro_Define_Statement define = _macros.get(name);
		String text = macroBody(define);
		return _interp.getEagleValue(parseExpansion(name, text));
	}

	public EagleValue expandFunctionMacro(String name, C_ArgumentList argList)
	{
		CMacro_Define_Statement define = _macros.get(name);
		ArrayList<String> params = new ArrayList<String>();
		if (define.params.params != null && define.params.params.size() > 0)
		{
			for (int k = 0; k < define.params.params.getPrimaryCount(); k++)
			{
				CMacro_Param param = define.params.params.getPrimaryElement(k);
				AbstractToken which = param.getWhich();
				if (!(which instanceof com.eagle.programmar.CMacro.Symbols.CMacro_Parameter_Definition))
				{
					throw new RuntimeException("Macro " + name + ": variadic macros are not supported yet");
				}
				params.add(((com.eagle.programmar.CMacro.Symbols.CMacro_Parameter_Definition) which).getValue());
			}
		}
		ArrayList<AbstractToken> args = argumentTokens(argList);
		if (args.size() != params.size())
		{
			throw new RuntimeException("Macro " + name + " takes " + params.size() + " arguments, not " + args.size());
		}
		HashMap<String, String> replace = new HashMap<String, String>();
		EaglePrinter printer = new EaglePrinter();
		for (int i = 0; i < params.size(); i++)
		{
			replace.put(params.get(i), printer.writeToken(args.get(i)).trim());
		}
		String text = substitute(name, macroBody(define), replace);
		return _interp.getEagleValue(parseExpansion(name, text));
	}

	private static String macroBody(CMacro_Define_Statement define)
	{
		String text = (define.value != null && define.value.isPresent()) ? define.value.getValue() : "";
		text = stripComments(text).trim();
		if (text.isEmpty())
		{
			throw new RuntimeException("Macro " + define.var.getValue() + " expands to nothing, not to a value");
		}
		return text;
	}

	private C_Expression parseExpansion(String name, String text)
	{
		C_Expression expr = _expansions.get(text);
		if (expr != null) return expr;
		if (_interp._parser == null)
		{
			throw new RuntimeException("Macro " + name + " cannot be expanded without the parser");
		}
		expr = new C_Expression();
		boolean ok;
		try
		{
			ok = _interp._parser.parseLine(text, _interp._lang, expr);
		}
		catch (RuntimeException ex)
		{
			ok = false;
		}
		if (!ok)
		{
			throw new RuntimeException("Macro " + name + " expands to '" + text + "', which is not an expression");
		}
		_expansions.put(text, expr);
		return expr;
	}

	// Replace each parameter name by its argument's text, outside string and char literals
	private static String substitute(String name, String body, HashMap<String, String> replace)
	{
		if (body.indexOf('#') >= 0)
		{
			throw new RuntimeException("Macro " + name + ": # and ## are not supported yet");
		}
		StringBuffer sb = new StringBuffer();
		int n = body.length();
		int i = 0;
		while (i < n)
		{
			char ch = body.charAt(i);
			if (ch == '"' || ch == '\'')
			{
				int j = i + 1;
				while (j < n && body.charAt(j) != ch)
				{
					if (body.charAt(j) == '\\') j++;
					j++;
				}
				sb.append(body, i, Math.min(j + 1, n));
				i = j + 1;
			}
			else if (Character.isLetter(ch) || ch == '_')
			{
				int j = i;
				while (j < n && (Character.isLetterOrDigit(body.charAt(j)) || body.charAt(j) == '_')) j++;
				String word = body.substring(i, j);
				sb.append(replace.containsKey(word) ? replace.get(word) : word);
				i = j;
			}
			else
			{
				sb.append(ch);
				i++;
			}
		}
		return sb.toString();
	}

	private static String stripComments(String text)
	{
		String s = text.replaceAll("/\\*.*?\\*/", " ");
		int slashes = s.indexOf("//");
		if (slashes >= 0) s = s.substring(0, slashes);
		return s;
	}

	///////////////////////////////////////////////////////////////
	// Names

	private static boolean isGlobal(AbstractToken token)
	{
		AbstractToken parent = token.getParent();
		while (parent != null)
		{
			if (parent instanceof C_Function) return false;
			parent = parent.getParent();
		}
		return true;
	}

	private static boolean isGlobalDefinition(C_Identifier_Reference ref)
	{
		DefinitionInterface def = ref.searchForDefinition();
		return def != null && isGlobal((AbstractToken) def);
	}

	// The value of a name: a macro, a variable (a global is the global even when a caller has a
	// local of that name), or a function
	public EagleValue lookup(C_Identifier_Reference ref)
	{
		String name = ref.getValue();
		if (isObjectMacro(name)) return expandObjectMacro(name);
		EagleValue value = null;
		if (isGlobalDefinition(ref)) value = _interp.findGlobalSymbol(name);
		if (value == null) value = _interp.findSymbol(name);
		if (value == null)
		{
			AbstractFunction fn = _interp.findFunction(name);
			if (fn instanceof C_Function) return new C_FunctionValue(name, (C_Function) fn);
			EagleValue standard = standardConstant(name);
			if (standard != null) return standard;
			throw new RuntimeException("Nothing named " + name + " is defined here");
		}
		if (value instanceof C_Indeterminate) throw ((C_Indeterminate) value).error();
		return value;
	}

	// A declaration: this scope's own variable
	public void declare(AbstractToken def, String name, EagleValue value)
	{
		_interp.setSymbol(def, name, value);
	}

	public EagleValue savedStatic(AbstractToken def)
	{
		return _statics.get(def);
	}

	public void saveStatic(AbstractToken def, EagleValue value)
	{
		_statics.put(def, value);
	}

	///////////////////////////////////////////////////////////////
	// Objects that can be assigned

	public abstract static class C_Lvalue
	{
		public abstract EagleValue get();

		public abstract void set(EagleValue value);

		// sizeof the object, from its declared type when that is known
		public int sizeOf()
		{
			return sizeOfValue(get());
		}

		public boolean sameObject(C_Lvalue other)
		{
			return this == other;
		}

		// The declared type of the object, when it is known
		public C_TypeInfo type()
		{
			return null;
		}
	}

	// Assignment converts the value to the type of the object, as C does
	public EagleValue assign(C_Lvalue lv, EagleValue value)
	{
		EagleValue converted = convert(value, lv.type());
		lv.set(converted);
		return converted;
	}

	public class C_SymbolLvalue extends C_Lvalue
	{
		private C_Identifier_Reference _ref;
		private AbstractToken _metricsToken;

		public C_SymbolLvalue(C_Identifier_Reference ref, AbstractToken metricsToken)
		{
			_ref = ref;
			_metricsToken = metricsToken;
		}

		@Override
		public EagleValue get()
		{
			return lookup(_ref);
		}

		public EagleValue getRaw()
		{
			String name = _ref.getValue();
			EagleValue value = isGlobalDefinition(_ref) ? _interp.findGlobalSymbol(name) : null;
			if (value == null) value = _interp.findSymbol(name);
			return value;
		}

		@Override
		public void set(EagleValue value)
		{
			String name = _ref.getValue();
			if (isObjectMacro(name)) throw new RuntimeException("Cannot assign to the macro " + name);
			// A name never declared is created where it is assigned, as the engine always did
			// (not valid C, but the Romanamor statement tests run bare statements that way)
			EagleValue old = getRaw();
			if (old instanceof C_CharPointer && ((C_CharPointer) old).isArray() && old != value
					|| old instanceof C_Array && ((C_Array) old).isArrayItself() && old != value)
			{
				throw new RuntimeException("Assigning to the array " + name + ": not valid C");
			}
			if (isGlobalDefinition(_ref))
			{
				_interp.setGlobalSymbol(_metricsToken, name, value);
			}
			else
			{
				_interp.setSymbol(_metricsToken, name, value);
			}
			DefinitionInterface def = _ref.searchForDefinition();
			if (def != null && _statics.containsKey(def)) _statics.put((AbstractToken) def, value);
		}

		@Override
		public int sizeOf()
		{
			int size = declaredSize(_ref.searchForDefinition());
			if (size >= 0) return size;
			EagleValue raw = getRaw();
			if (raw == null) return sizeOfValue(get());
			return sizeOfValue(raw);
		}

		@Override
		public boolean sameObject(C_Lvalue other)
		{
			return other instanceof C_SymbolLvalue && getRaw() == ((C_SymbolLvalue) other).getRaw();
		}

		@Override
		public C_TypeInfo type()
		{
			return declaredType(_ref.searchForDefinition());
		}

		@Override
		public String toString()
		{
			return _ref.getValue();
		}
	}

	public static class C_ElementLvalue extends C_Lvalue
	{
		private C_Array _array;
		private int _index;

		C_ElementLvalue(C_Array array, int index)
		{
			_array = array;
			_index = index;
		}

		@Override
		public EagleValue get()
		{
			EagleValue value = _array.get(_index);
			if (value instanceof C_Indeterminate) throw ((C_Indeterminate) value).error();
			return value;
		}

		@Override
		public void set(EagleValue value)
		{
			_array.get(_index); // Bounds
			_array.set(_index, value);
		}

		@Override
		public int sizeOf()
		{
			if (_array.getElementType() != null) return _array.getElementType().sizeOf();
			return sizeOfValue(_array.get(_index));
		}

		@Override
		public C_TypeInfo type()
		{
			return _array.getElementType();
		}

		@Override
		public boolean sameObject(C_Lvalue other)
		{
			return other instanceof C_ElementLvalue && ((C_ElementLvalue) other)._array.sameArray(_array)
					&& ((C_ElementLvalue) other).position() == position();
		}

		private int position()
		{
			return _array.getOffset() + _index;
		}

		// &a[i] is a + i
		public C_Array address()
		{
			return _array.plus(_index);
		}
	}

	public static class C_CharLvalue extends C_Lvalue
	{
		private C_CharPointer _ptr;
		private int _index;

		C_CharLvalue(C_CharPointer ptr, int index)
		{
			_ptr = ptr;
			_index = index;
		}

		public C_CharPointer address()
		{
			return _ptr.plus(_index);
		}

		@Override
		public EagleValue get()
		{
			return new EagleInteger(_ptr.charAt(_index));
		}

		@Override
		public void set(EagleValue value)
		{
			_ptr.setChar(_index, toInt(value));
		}

		@Override
		public int sizeOf()
		{
			return 1;
		}
	}

	public static class C_FieldLvalue extends C_Lvalue
	{
		private C_Struct _struct;
		private String _name;
		private C_Runtime _runtime;

		C_FieldLvalue(C_Runtime runtime, C_Struct struct, String name)
		{
			_runtime = runtime;
			_struct = struct;
			_name = name;
			struct.get(name); // Exists
		}

		@Override
		public EagleValue get()
		{
			EagleValue value = _struct.get(_name);
			if (value instanceof C_Indeterminate) throw ((C_Indeterminate) value).error();
			return value;
		}

		@Override
		public void set(EagleValue value)
		{
			_struct.set(_name, value);
		}

		@Override
		public int sizeOf()
		{
			for (FieldDecl field : _runtime.fields(_struct.getBody()))
			{
				if (field._name.equals(_name))
				{
					int size = field._type.sizeOf();
					if (field._subscripts != null) size *= _runtime.subscriptsProduct(field._subscripts);
					return size;
				}
			}
			return sizeOfValue(_struct.get(_name));
		}

		@Override
		public C_TypeInfo type()
		{
			for (FieldDecl field : _runtime.fields(_struct.getBody()))
			{
				if (field._name.equals(_name) && (field._subscripts == null || field._subscripts.size() == 0))
				{
					return field._type;
				}
			}
			return null;
		}

		@Override
		public boolean sameObject(C_Lvalue other)
		{
			return other instanceof C_FieldLvalue && ((C_FieldLvalue) other)._struct == _struct
					&& ((C_FieldLvalue) other)._name.equals(_name);
		}
	}

	// The object an expression designates, for assignment, ++, & and sizeof
	public C_Lvalue lvalue(C_Expression expr, AbstractToken metricsToken)
	{
		AbstractToken which = expr.getWhich();
		if (which instanceof C_VariableExpression)
		{
			return lvalueOf(((C_VariableExpression) which).variable, metricsToken);
		}
		if (which instanceof C_Parenthesized_Expression)
		{
			C_Parenthesized_Expression paren = (C_Parenthesized_Expression) which;
			if (paren.exprs.expression.size() == 1) return lvalue(paren.exprs.expression.first(), metricsToken);
		}
		if (which instanceof C_StarExpression)
		{
			return elementOf(_interp.getEagleValue(((C_StarExpression) which).expr), 0);
		}
		if (which instanceof C_SubscriptExpression)
		{
			C_SubscriptExpression sub = (C_SubscriptExpression) which;
			EagleValue base = _interp.getEagleValue(sub.expr);
			int index = toInt(_interp.getEagleValue(sub.subscr));
			return elementOf(base, index);
		}
		if (which instanceof C_DotSubfield)
		{
			C_DotSubfield dot = (C_DotSubfield) which;
			return member(_interp.getEagleValue(dot.left), dot.rightSub, false);
		}
		if (which instanceof C_ArrowSubfield)
		{
			C_ArrowSubfield arrow = (C_ArrowSubfield) which;
			return member(_interp.getEagleValue(arrow.left), arrow.rightArrow, true);
		}
		throw new RuntimeException("Not something that can be assigned: " + which);
	}

	public C_Lvalue lvalueOf(C_Variable var, AbstractToken metricsToken)
	{
		AbstractToken first = var.firstId.getWhich();
		C_Lvalue lv;
		if (first instanceof C_Identifier_Reference)
		{
			lv = new C_SymbolLvalue((C_Identifier_Reference) first, metricsToken);
		}
		else
		{
			throw new RuntimeException("A cast is not something that can be assigned: " + first);
		}
		lv = accessors(lv, var);
		return stars(lv, var);
	}

	// s.x, p->x, s.x[3] where the operator's right side is a variable
	public C_Lvalue member(EagleValue base, C_Expression right, boolean arrow)
	{
		C_Struct struct = asStruct(arrow ? derefValue(base) : base);
		AbstractToken which = right.getWhich();
		if (!(which instanceof C_VariableExpression))
		{
			throw new RuntimeException("Unable to handle a field " + which);
		}
		C_Variable var = ((C_VariableExpression) which).variable;
		AbstractToken first = var.firstId.getWhich();
		if (!(first instanceof C_Identifier_Reference))
		{
			throw new RuntimeException("Unable to handle a field " + first);
		}
		C_Lvalue lv = new C_FieldLvalue(this, struct, ((C_Identifier_Reference) first).getValue());
		lv = accessors(lv, var);
		return stars(lv, var);
	}

	private C_Lvalue accessors(C_Lvalue start, C_Variable var)
	{
		C_Lvalue lv = start;
		if (var.moreIds != null && var.moreIds.size() > 0)
		{
			for (C_ExtendedIdentifier ext : var.moreIds._elements)
			{
				AbstractToken which = ext.getWhich();
				if (which instanceof C_DotIdentifier)
				{
					lv = new C_FieldLvalue(this, asStruct(lv.get()), ((C_DotIdentifier) which).id.getValue());
				}
				else if (which instanceof C_ArrowIdentifier)
				{
					lv = new C_FieldLvalue(this, asStruct(derefValue(lv.get())), ((C_ArrowIdentifier) which).id.getValue());
				}
				else
				{
					throw new RuntimeException("Unable to handle " + which + " in C");
				}
			}
		}
		if (var.subscript != null && var.subscript.size() > 0)
		{
			for (C_Subscript sub : var.subscript._elements)
			{
				EagleValue container = lv.get();
				int index = toInt(_interp.getEagleValue(sub.expr));
				lv = elementOf(container, index);
			}
		}
		return lv;
	}

	private C_Lvalue stars(C_Lvalue start, C_Variable var)
	{
		C_Lvalue lv = start;
		if (var.stars != null && var.stars.size() > 0)
		{
			for (@SuppressWarnings("unused") C_VariableStar star : var.stars._elements)
			{
				lv = elementOf(lv.get(), 0);
			}
		}
		return lv;
	}

	// The value of a variable expression; an array becomes a pointer to its first element
	public EagleValue readVariable(C_Variable var, boolean decay)
	{
		AbstractToken first = var.firstId.getWhich();
		boolean simple = (var.moreIds == null || var.moreIds.size() == 0)
				&& (var.subscript == null || var.subscript.size() == 0)
				&& (var.stars == null || var.stars.size() == 0);
		EagleValue value;
		if (first instanceof C_CastedVariable)
		{
			C_CastedVariable cast = (C_CastedVariable) first;
			value = convert(lookup(cast.id), C_TypeInfo.of(this, cast.jtype, 0));
			if (!simple) throw new RuntimeException("Unable to handle a cast variable with fields or subscripts");
		}
		else if (simple)
		{
			value = lookup((C_Identifier_Reference) first);
		}
		else
		{
			value = lvalueOf(var, var).get();
		}
		return decay ? decay(value) : value;
	}

	public C_Lvalue elementOf(EagleValue base, int index)
	{
		if (base instanceof C_CharPointer) return new C_CharLvalue((C_CharPointer) base, index);
		if (base instanceof C_Array) return new C_ElementLvalue((C_Array) base, index);
		if (base instanceof C_Address)
		{
			if (index != 0)
			{
				throw new RuntimeException("Indexing past a single object: undefined in C");
			}
			return ((C_Address) base).getTarget();
		}
		if (base instanceof EagleString)
		{
			return new C_CharLvalue(C_CharPointer.literal(base.forceStringValue()), index);
		}
		throw new RuntimeException("Cannot index or dereference " + base);
	}

	public EagleValue derefValue(EagleValue base)
	{
		return elementOf(base, 0).get();
	}

	private static C_Struct asStruct(EagleValue value)
	{
		if (!(value instanceof C_Struct)) throw new RuntimeException("Not a struct: " + value);
		return (C_Struct) value;
	}

	///////////////////////////////////////////////////////////////
	// Values

	public static EagleValue decay(EagleValue value)
	{
		if (value instanceof C_CharPointer) return ((C_CharPointer) value).decay();
		if (value instanceof C_Array) return ((C_Array) value).decay();
		return value;
	}

	// Copying a struct or an array inside one copies what it holds
	public static EagleValue copyAggregate(EagleValue value)
	{
		if (value instanceof C_Struct) return ((C_Struct) value).copyStruct();
		if (value instanceof C_CharPointer && ((C_CharPointer) value).isArray())
		{
			return ((C_CharPointer) value).copyArray();
		}
		if (value instanceof C_Array && ((C_Array) value).isArrayItself()) return ((C_Array) value).copyArray();
		return value;
	}

	public static int toInt(EagleValue value)
	{
		if (value instanceof C_Indeterminate) throw ((C_Indeterminate) value).error();
		if (value.isBoolean()) return value.forceBooleanValue() ? 1 : 0;
		if (value.isDouble()) return (int) value.forceDoubleValue();
		if (value.isInteger()) return value.forceIntegerValue();
		throw new RuntimeException("Not an integer: " + value);
	}

	public static boolean isPointer(EagleValue value)
	{
		return value instanceof C_CharPointer || value instanceof C_Address || value instanceof C_FunctionValue
				|| value instanceof C_Array || value instanceof EagleString;
	}

	public static boolean isNullPointer(EagleValue value)
	{
		return value instanceof C_CharPointer && ((C_CharPointer) value).isNull();
	}

	// sizeof a value whose declared type is not known
	public static int sizeOfValue(EagleValue value)
	{
		if (value instanceof C_CharPointer) return ((C_CharPointer) value).sizeOf();
		if (value instanceof C_Array) return ((C_Array) value).sizeOf();
		if (value instanceof C_Struct)
		{
			throw new RuntimeException("sizeof a struct value needs its runtime");
		}
		if (value instanceof C_Address || value instanceof C_FunctionValue || value instanceof EagleString)
		{
			return C_TypeInfo.POINTER_SIZE;
		}
		if (value instanceof EagleDouble) return 8;
		return 4; // An int, as an integer expression is in C
	}

	public int sizeOf(EagleValue value)
	{
		if (value instanceof C_Struct) return C_TypeInfo.structLayout(((C_Struct) value).getBody(), this)[0];
		if (value instanceof C_Array && ((C_Array) value).isArrayItself() && ((C_Array) value).getElementType() == null
				&& ((C_Array) value).length() > 0 && ((C_Array) value).get(0) instanceof C_Struct)
		{
			return ((C_Array) value).length() * sizeOf(((C_Array) value).get(0));
		}
		return sizeOfValue(value);
	}

	// sizeof expr: the declared type of the object when it designates one, else its value's
	public int sizeOfOperand(C_Expression expr)
	{
		C_Lvalue lv = null;
		try
		{
			lv = lvalue(expr, expr);
		}
		catch (RuntimeException ex)
		{
			lv = null; // Not an object; use the value
		}
		if (lv != null)
		{
			if (lv instanceof C_FieldLvalue || lv instanceof C_CharLvalue) return lv.sizeOf();
			if (lv instanceof C_SymbolLvalue)
			{
				int size = declaredSize(((C_SymbolLvalue) lv)._ref.searchForDefinition());
				if (size >= 0) return size;
				EagleValue raw = ((C_SymbolLvalue) lv).getRaw();
				return sizeOf(raw != null ? raw : lv.get());
			}
			if (lv instanceof C_ElementLvalue && ((C_ElementLvalue) lv)._array.getElementType() != null)
			{
				return lv.sizeOf();
			}
			return sizeOf(lv.get());
		}
		return sizeOf(_interp.getEagleValue(expr));
	}

	// The size the declaration of a scalar or pointer says; -1 for an array (its value knows)
	public int declaredSize(DefinitionInterface def)
	{
		C_TypeInfo info = declaredType(def);
		if (info == null) return -1;
		if (info.isStruct() || info._kind == C_TypeInfo.Kind.UNKNOWN && info._pointers == 0) return -1;
		return info.sizeOf();
	}

	// The declared type of a scalar, pointer or struct variable; null for an array or unknown
	public C_TypeInfo declaredType(DefinitionInterface def)
	{
		if (def == null) return null;
		AbstractToken token = (AbstractToken) def;
		AbstractToken parent = token.getParent();
		com.eagle.programmar.C.C_Type ctype = null;
		int stars = 0;
		TokenList<C_Subscript> subs = null;
		if (parent instanceof C_RegularData)
		{
			C_RegularData data = (C_RegularData) parent;
			ctype = data.ctype;
			subs = data.subscripts;
		}
		else if (parent instanceof C_MoreIdentifiers)
		{
			C_MoreIdentifiers more = (C_MoreIdentifiers) parent;
			AbstractToken up = more.getParent();
			while (up != null && !(up instanceof C_RegularData)) up = up.getParent();
			if (up == null) return null;
			ctype = ((C_RegularData) up).ctype;
			stars = (more.stars != null && more.stars.size() > 0) ? more.stars.size() : 0;
			subs = more.subscripts;
		}
		else if (parent instanceof C_FunctionRegularParameter)
		{
			C_FunctionRegularParameter param = (C_FunctionRegularParameter) parent;
			ctype = param.ctype;
			// An array parameter is a pointer
			if (param.subscripts != null && param.subscripts.size() > 0) stars = param.subscripts.size();
		}
		else if (parent instanceof C_ForWithType)
		{
			ctype = ((C_ForWithType) parent).varType;
		}
		if (ctype == null) return null;
		if (subs != null && subs.size() > 0) return null;
		return C_TypeInfo.of(this, ctype, stars);
	}

	public int subscriptsProduct(TokenList<C_Subscript> subs)
	{
		int product = 1;
		if (subs != null && subs.size() > 0)
		{
			for (C_Subscript sub : subs._elements)
			{
				if (sub.expr == null || !sub.expr.isPresent())
				{
					throw new RuntimeException("An array field without a size");
				}
				product *= toInt(_interp.getEagleValue(sub.expr));
			}
		}
		return product;
	}

	// The value of type converted to a declared type, as an assignment converts it
	public EagleValue convert(EagleValue value, C_TypeInfo type)
	{
		if (value instanceof C_Indeterminate) throw ((C_Indeterminate) value).error();
		if (type == null) return value;
		if (type.isPointer() || type._kind == C_TypeInfo.Kind.FUNCTION)
		{
			if (value.isInteger() || value.isBoolean())
			{
				if (toInt(value) == 0) return C_CharPointer.NULL;
				throw new RuntimeException("Converting the integer " + value + " to a pointer");
			}
			return decay(value);
		}
		if (type.isBool())
		{
			if (value.isBoolean()) return value;
			if (value.isInteger()) return new EagleBoolean(value.forceIntegerValue() != 0);
			if (value.isDouble()) return new EagleBoolean(value.forceDoubleValue() != 0.0);
			return new EagleBoolean(value.forceBooleanValue());
		}
		if (type.isInteger())
		{
			int v;
			if (value.isBoolean()) v = value.forceBooleanValue() ? 1 : 0;
			else if (value.isDouble()) v = (int) value.forceDoubleValue();
			else if (value.isInteger()) v = value.forceIntegerValue();
			else throw new RuntimeException("Converting " + value + " to " + type + " needs a cast");
			switch (type._size)
			{
			case 1:
				v = type._unsigned ? (v & 0xFF) : (byte) v;
				break;
			case 2:
				v = type._unsigned ? (v & 0xFFFF) : (short) v;
				break;
			default:
				break;
			}
			if (value.isInteger() && value.forceIntegerValue() == v) return value;
			return new EagleInteger(v);
		}
		if (type.isFloat())
		{
			if (value.isDouble())
			{
				if (type._size == 4) return new EagleDouble((float) value.forceDoubleValue());
				return value;
			}
			if (value.isInteger() || value.isBoolean()) return new EagleDouble(toInt(value));
		}
		if (type.isStruct() && value instanceof C_Struct) return ((C_Struct) value).copyStruct();
		return value;
	}

	///////////////////////////////////////////////////////////////
	// Declarations and their initializers

	public static class FieldDecl
	{
		public String _name;
		public C_TypeInfo _type;
		public TokenList<C_Subscript> _subscripts;
	}

	public ArrayList<FieldDecl> fields(C_StructBody body)
	{
		ArrayList<FieldDecl> result = new ArrayList<FieldDecl>();
		for (C_FieldOrComment fc : body.fields._elements)
		{
			AbstractToken which = fc.getWhich();
			if (which instanceof C_Field)
			{
				C_Field field = (C_Field) which;
				FieldDecl decl = new FieldDecl();
				decl._name = field.id.getValue();
				decl._type = C_TypeInfo.of(this, field.jtype, 0);
				decl._subscripts = field.subscripts;
				result.add(decl);
				if (field.more != null && field.more.size() > 0)
				{
					for (C_MoreFields more : field.more._elements)
					{
						FieldDecl decl2 = new FieldDecl();
						decl2._name = more.id.getValue();
						int stars = (more.stars != null && more.stars.size() > 0) ? more.stars.size() : 0;
						decl2._type = C_TypeInfo.of(this, field.jtype, stars);
						decl2._subscripts = more.subscripts;
						result.add(decl2);
					}
				}
			}
			else if (which instanceof C_FunctionPointer)
			{
				C_FunctionPointer fp = (C_FunctionPointer) which;
				FieldDecl decl = new FieldDecl();
				decl._name = fp.id.getValue();
				decl._type = C_TypeInfo.functionPointer();
				result.add(decl);
			}
		}
		return result;
	}

	private static ArrayList<C_Subscript> list(TokenList<C_Subscript> subs)
	{
		ArrayList<C_Subscript> result = new ArrayList<C_Subscript>();
		if (subs != null && subs.size() > 0) result.addAll(subs._elements);
		return result;
	}

	// The items of { a, b, c }, or null when the expression is not a brace list
	public static ArrayList<C_Expression> listItems(C_Expression expr)
	{
		if (expr == null || !(expr.getWhich() instanceof C_ExpressionList)) return null;
		C_ExpressionList list = (C_ExpressionList) expr.getWhich();
		ArrayList<C_Expression> items = new ArrayList<C_Expression>();
		if (list.valueList != null && list.valueList.isPresent())
		{
			for (AbstractToken token : argumentTokens(list.valueList))
			{
				if (!(token instanceof C_Expression)) throw new RuntimeException("Unexpected initializer " + token);
				items.add((C_Expression) token);
			}
		}
		return items;
	}

	public static ArrayList<AbstractToken> argumentTokens(C_ArgumentList argList)
	{
		ArrayList<AbstractToken> args = new ArrayList<AbstractToken>();
		if (argList == null || !argList.isPresent()) return args;
		if (argList.arg != null && argList.arg.getWhich() != null) args.add(argList.arg.getWhich());
		if (argList.moreArgs != null && argList.moreArgs.size() > 0)
		{
			for (C_MoreArgument more : argList.moreArgs._elements) args.add(more.arg.getWhich());
		}
		return args;
	}

	public EagleValue initialValue(C_TypeInfo type, TokenList<C_Subscript> subscripts, C_Expression init,
			boolean zeroed, String name)
	{
		return initialValue(type, list(subscripts), 0, init, zeroed, name);
	}

	private EagleValue initialValue(C_TypeInfo type, ArrayList<C_Subscript> subs, int dim, C_Expression init,
			boolean zeroed, String name)
	{
		if (dim < subs.size())
		{
			C_Subscript sub = subs.get(dim);
			int size = -1;
			if (sub.expr != null && sub.expr.isPresent()) size = toInt(_interp.getEagleValue(sub.expr));
			boolean last = (dim == subs.size() - 1);

			if (last && type.isChar())
			{
				if (init == null) return C_CharPointer.newArray(size, zeroed);
				if (init.getWhich() instanceof C_Literals)
				{
					return C_CharPointer.arrayFrom(_interp.getStrValue(init), size);
				}
				ArrayList<C_Expression> items = listItems(init);
				if (items == null) throw new RuntimeException("A char array needs a string or { ... } to start with");
				int n = (size >= 0) ? size : items.size();
				if (items.size() > n) throw new RuntimeException("Too many initializers for char[" + n + "]");
				C_CharPointer array = C_CharPointer.newArray(n, true);
				for (int i = 0; i < items.size(); i++) array.setChar(i, toInt(_interp.getEagleValue(items.get(i))));
				return array;
			}

			ArrayList<C_Expression> items = (init == null) ? null : listItems(init);
			if (init != null && items == null)
			{
				throw new RuntimeException("An array of " + name + " needs { ... } to start with");
			}
			int n = (size >= 0) ? size : (items == null ? 0 : items.size());
			if (n <= 0) throw new RuntimeException("The array " + name + " has no size");
			if (items != null && items.size() > n) throw new RuntimeException("Too many initializers for " + name);
			ArrayList<EagleValue> values = new ArrayList<EagleValue>();
			for (int i = 0; i < n; i++)
			{
				C_Expression item = (items != null && i < items.size()) ? items.get(i) : null;
				// Elements a { ... } list leaves out are zero, as in C
				boolean zero = zeroed || items != null;
				values.add(initialValue(type, subs, dim + 1, item, zero, name + "[" + i + "]"));
			}
			return new C_Array(values, last ? type : null, true);
		}

		if (type.isStruct())
		{
			if (init != null && listItems(init) == null)
			{
				EagleValue value = _interp.getEagleValue(init);
				return convert(value, type);
			}
			ArrayList<C_Expression> items = listItems(init);
			ArrayList<FieldDecl> fields = fields(type._struct);
			if (items != null && items.size() > fields.size())
			{
				throw new RuntimeException("Too many initializers for the struct " + name);
			}
			C_Struct struct = new C_Struct(type._struct);
			for (int i = 0; i < fields.size(); i++)
			{
				FieldDecl field = fields.get(i);
				C_Expression item = (items != null && i < items.size()) ? items.get(i) : null;
				boolean zero = zeroed || items != null;
				struct.define(field._name, initialValue(field._type, list(field._subscripts), 0, item, zero,
						name + "." + field._name));
			}
			return struct;
		}

		if (init == null)
		{
			if (!zeroed) return new C_Indeterminate(name);
			return zero(type);
		}
		ArrayList<C_Expression> items = listItems(init);
		if (items != null)
		{
			// int x = { 5 };
			if (items.size() != 1) throw new RuntimeException("A scalar " + name + " takes one initializer");
			init = items.get(0);
		}
		return convert(_interp.getEagleValue(init), type);
	}

	public static EagleValue zero(C_TypeInfo type)
	{
		if (type.isPointer() || type._kind == C_TypeInfo.Kind.FUNCTION) return C_CharPointer.NULL;
		if (type.isFloat()) return new EagleDouble(0.0);
		if (type.isBool()) return new EagleBoolean(false);
		return new EagleInteger(0);
	}

	///////////////////////////////////////////////////////////////
	// Calls

	public void setReturnValue(EagleValue value)
	{
		_returnValue = value;
	}

	public boolean returnsVoid(C_Function func)
	{
		C_TypeInfo info = returnType(func);
		return info != null && info._kind == C_TypeInfo.Kind.VOID && info._pointers == 0;
	}

	public static class ParamDecl
	{
		public AbstractToken _def;
		public String _name;
		public C_TypeInfo _type;
	}

	public ArrayList<ParamDecl> parameters(C_Function func)
	{
		ArrayList<C_FunctionParameter> list = new ArrayList<C_FunctionParameter>();
		if (func.parameters.param != null && func.parameters.param.isPresent()) list.add(func.parameters.param);
		if (func.parameters.moreParams != null && func.parameters.moreParams.size() > 0)
		{
			for (C_MoreParameterDefs more : func.parameters.moreParams._elements) list.add(more.param);
		}
		ArrayList<ParamDecl> result = new ArrayList<ParamDecl>();
		for (C_FunctionParameter param : list)
		{
			AbstractToken which = param.getWhich();
			ParamDecl decl = new ParamDecl();
			if (which instanceof C_FunctionRegularParameter)
			{
				C_FunctionRegularParameter reg = (C_FunctionRegularParameter) which;
				int extra = (reg.subscripts != null && reg.subscripts.size() > 0) ? reg.subscripts.size() : 0;
				decl._type = C_TypeInfo.of(this, reg.ctype, extra);
				if (reg.id == null || !reg.id.isPresent())
				{
					if (decl._type._kind == C_TypeInfo.Kind.VOID && !decl._type.isPointer() && list.size() == 1)
					{
						break; // f(void)
					}
					throw new RuntimeException("A parameter without a name");
				}
				decl._def = reg.id;
				decl._name = reg.id.getValue();
			}
			else if (which instanceof C_FunctionPointer)
			{
				C_FunctionPointer fp = (C_FunctionPointer) which;
				decl._def = fp.id;
				decl._name = fp.id.getValue();
				decl._type = C_TypeInfo.functionPointer();
			}
			else
			{
				throw new RuntimeException("Unable to handle the parameter " + which);
			}
			result.add(decl);
		}
		return result;
	}

	// Call a function: the arguments are already values (evaluated in the caller's scope)
	public EagleValue callFunction(String name, C_Function func, ArrayList<EagleValue> args, AbstractToken caller)
	{
		if (!(func.body.getWhich() instanceof C_FunctionImplementation))
		{
			throw new RuntimeException("The function " + name + " has no body");
		}
		ArrayList<ParamDecl> params = parameters(func);
		if (params.size() != args.size())
		{
			throw new RuntimeException("Function " + name + " takes " + params.size() + " arguments, not " + args.size());
		}

		ArrayList<com.eagle.generate.TypeEnum> argTypes = new ArrayList<com.eagle.generate.TypeEnum>();
		ArrayList<EagleValue> values = new ArrayList<EagleValue>();
		for (int i = 0; i < params.size(); i++)
		{
			EagleValue value = convert(args.get(i), params.get(i)._type);
			values.add(value);
			argTypes.add(value.getType());
		}

		long startTime = System.nanoTime();
		_interp.callingFunction(name, func);
		for (int i = 0; i < params.size(); i++)
		{
			_interp.setSymbol(params.get(i)._def, params.get(i)._name, values.get(i));
		}

		_returnValue = null;
		C_FunctionImplementation impl = (C_FunctionImplementation) func.body.getWhich();
		Eagle_Statement_Result result = Eagle_Statement_Result.NORMAL;
		for (C_StatementOrComment stmt : impl.elements._elements)
		{
			result = _interp.tryToInterpret(stmt);
			if (result != Eagle_Statement_Result.NORMAL) break;
		}
		EagleValue returned = _returnValue;
		_returnValue = null;

		long elapsedTime = System.nanoTime() - startTime;
		if (func._callMetrics != null) func._callMetrics.addCallFrom(caller, elapsedTime);
		if (func._argumentsMetrics != null) func._argumentsMetrics.calledWith(argTypes);
		_interp.completedFunction(name, func);

		if (returnsVoid(func)) return null;
		if (returned == null) return new C_Indeterminate("the value " + name + "() did not return");
		return returned;
	}

	// The declared return type of the function a return statement is in
	public C_TypeInfo returnType(C_Function func)
	{
		AbstractToken which = func.typeName.getWhich();
		if (!(which instanceof C_Function_TypeAndName)) return null;
		return C_TypeInfo.of(this, ((C_Function_TypeAndName) which).ctype, 0);
	}

	///////////////////////////////////////////////////////////////
	// Operators: pointer arithmetic, and int or double arithmetic as C's usual conversions make it

	private static C_CharPointer charPointer(EagleValue value)
	{
		if (value instanceof C_CharPointer) return (C_CharPointer) value;
		return C_CharPointer.literal(value.forceStringValue());
	}

	private static boolean isCharPointer(EagleValue value)
	{
		return value instanceof EagleString; // C_CharPointer is one too
	}

	private static void checkValue(EagleValue value)
	{
		if (value instanceof C_Indeterminate) throw ((C_Indeterminate) value).error();
	}

	public static EagleValue additive(EagleValue left, String oper, EagleValue right)
	{
		checkValue(left);
		checkValue(right);
		if (isCharPointer(left) && isCharPointer(right))
		{
			if (!oper.equals("-")) throw new RuntimeException("Adding two pointers: not valid C");
			return new EagleInteger(charPointer(left).offsetFrom(charPointer(right)));
		}
		if (isCharPointer(left))
		{
			int delta = toInt(right);
			return charPointer(left).plus(oper.equals("+") ? delta : -delta);
		}
		if (isCharPointer(right))
		{
			if (!oper.equals("+")) throw new RuntimeException("Subtracting a pointer from a number: not valid C");
			return charPointer(right).plus(toInt(left));
		}
		if (left instanceof C_Array && right instanceof C_Array)
		{
			if (!oper.equals("-")) throw new RuntimeException("Adding two pointers: not valid C");
			return new EagleInteger(((C_Array) left).offsetFrom((C_Array) right));
		}
		if (left instanceof C_Array)
		{
			int delta = toInt(right);
			return ((C_Array) left).plus(oper.equals("+") ? delta : -delta);
		}
		if (right instanceof C_Array)
		{
			if (!oper.equals("+")) throw new RuntimeException("Subtracting a pointer from a number: not valid C");
			return ((C_Array) right).plus(toInt(left));
		}
		if (left instanceof C_Address || right instanceof C_Address)
		{
			// A pointer to one object is like a pointer into an array of one
			EagleValue ptr = left instanceof C_Address ? left : right;
			EagleValue other = left instanceof C_Address ? right : left;
			if (other instanceof C_Address && oper.equals("-") && ((C_Address) left).samePointer((C_Address) right))
			{
				return new EagleInteger(0);
			}
			if (isPointer(other) || toInt(other) != 0)
			{
				throw new RuntimeException("Moving a pointer to a single object (" + ptr + "): undefined in C");
			}
			return ptr;
		}
		if (left.isDouble() || right.isDouble())
		{
			double l = left.forceDoubleValue();
			double r = right.forceDoubleValue();
			return new EagleDouble(oper.equals("+") ? l + r : l - r);
		}
		int l = toInt(left);
		int r = toInt(right);
		return new EagleInteger(checked((long) l + (oper.equals("+") ? (long) r : -(long) r), l + " " + oper + " " + r));
	}

	// Signed int overflow is undefined in C
	private static int checked(long value, String what)
	{
		if (value > Integer.MAX_VALUE || value < Integer.MIN_VALUE)
		{
			throw new RuntimeException(what + " overflows an int: undefined in C");
		}
		return (int) value;
	}

	public static EagleValue multiplicative(EagleValue left, String oper, EagleValue right)
	{
		checkValue(left);
		checkValue(right);
		if (left.isDouble() || right.isDouble())
		{
			if (oper.equals("%")) throw new RuntimeException("% on a double: not valid C");
			double l = left.forceDoubleValue();
			double r = right.forceDoubleValue();
			return new EagleDouble(oper.equals("*") ? l * r : l / r);
		}
		int l = toInt(left);
		int r = toInt(right);
		switch (oper)
		{
		case "*":
			return new EagleInteger(checked((long) l * r, l + " * " + r));
		case "/":
			if (r == 0) throw new RuntimeException("Integer division by zero: undefined in C");
			if (l == Integer.MIN_VALUE && r == -1) throw new RuntimeException(l + " / -1 overflows an int: undefined in C");
			return new EagleInteger(l / r); // Truncates toward zero, as C does
		default:
			if (r == 0) throw new RuntimeException("Integer remainder by zero: undefined in C");
			return new EagleInteger(l % r); // Has the sign of the dividend, as C does
		}
	}

	public static boolean equal(EagleValue left, EagleValue right)
	{
		checkValue(left);
		checkValue(right);
		boolean lp = isPointer(left);
		boolean rp = isPointer(right);
		if (lp || rp)
		{
			// A pointer equals 0 (NULL) only when it is the null pointer
			if (!rp) return toInt(right) == 0 && isNullPointer(left);
			if (!lp) return toInt(left) == 0 && isNullPointer(right);
			if (isCharPointer(left) && isCharPointer(right)) return charPointer(left).samePointer(charPointer(right));
			if (left instanceof C_Address && right instanceof C_Address)
			{
				return ((C_Address) left).samePointer((C_Address) right);
			}
			if (left instanceof C_FunctionValue && right instanceof C_FunctionValue)
			{
				return ((C_FunctionValue) left).getFunction() == ((C_FunctionValue) right).getFunction();
			}
			if (left instanceof C_Array && right instanceof C_Array)
			{
				return ((C_Array) left).samePointer((C_Array) right);
			}
			return false; // Different kinds of object, or one is NULL
		}
		if (left.isDouble() || right.isDouble()) return left.forceDoubleValue() == right.forceDoubleValue();
		return toInt(left) == toInt(right);
	}

	// <0, 0 or >0
	public static int compare(EagleValue left, EagleValue right)
	{
		checkValue(left);
		checkValue(right);
		if (isCharPointer(left) && isCharPointer(right)) return charPointer(left).compareTo(charPointer(right));
		if (left instanceof C_Array && right instanceof C_Array) return ((C_Array) left).offsetFrom((C_Array) right);
		if (isPointer(left) || isPointer(right))
		{
			throw new RuntimeException("Comparing " + left + " and " + right + " with < or >: not supported");
		}
		if (left.isDouble() || right.isDouble()) return Double.compare(left.forceDoubleValue(), right.forceDoubleValue());
		return Integer.compare(toInt(left), toInt(right));
	}

	// x + 1 for ++ and --
	public static EagleValue step(EagleValue value, int delta)
	{
		checkValue(value);
		if (isCharPointer(value)) return charPointer(value).plus(delta);
		if (value instanceof C_Array || value instanceof C_Address) return additive(value, "+", new EagleInteger(delta));
		if (value.isDouble()) return new EagleDouble(value.forceDoubleValue() + delta);
		if (value.isBoolean()) return new EagleBoolean(toInt(value) + delta != 0);
		return new EagleInteger(checked((long) toInt(value) + delta, value + (delta > 0 ? " + 1" : " - 1")));
	}

	// x op= y for the compound assignments
	public static EagleValue compound(EagleValue left, String oper, EagleValue right)
	{
		switch (oper)
		{
		case "+":
		case "-":
			return additive(left, oper, right);
		case "*":
		case "/":
		case "%":
			return multiplicative(left, oper, right);
		default:
			switch (oper)
			{
			case "<<":
			case ">>":
			case "&":
			case "^":
			case "|":
				return bitwise(left, oper, right);
			}
		}
		throw new RuntimeException("Unexpected operator " + oper + "=");
	}

	// The chars a C literal's text stands for: \n \t \0 \\ \" \' \xhh \ooo and the rest
	public static String unescape(String text)
	{
		if (text.indexOf('\\') < 0) return text;
		StringBuffer sb = new StringBuffer();
		int n = text.length();
		for (int i = 0; i < n; i++)
		{
			char ch = text.charAt(i);
			if (ch != '\\' || i + 1 >= n)
			{
				sb.append(ch);
				continue;
			}
			char next = text.charAt(++i);
			switch (next)
			{
			case 'n': sb.append('\n'); break;
			case 't': sb.append('\t'); break;
			case 'r': sb.append('\r'); break;
			case 'a': sb.append((char) 7); break;
			case 'b': sb.append('\b'); break;
			case 'f': sb.append('\f'); break;
			case 'v': sb.append((char) 11); break;
			case 'x':
			{
				int v = 0;
				int j = i + 1;
				while (j < n && Character.digit(text.charAt(j), 16) >= 0)
				{
					v = v * 16 + Character.digit(text.charAt(j), 16);
					j++;
				}
				if (j == i + 1) throw new RuntimeException("\\x with no hex digits");
				sb.append((char) (v & 0xFF));
				i = j - 1;
				break;
			}
			default:
				if (next >= '0' && next <= '7')
				{
					int v = 0;
					int j = i;
					while (j < n && j < i + 3 && text.charAt(j) >= '0' && text.charAt(j) <= '7')
					{
						v = v * 8 + (text.charAt(j) - '0');
						j++;
					}
					sb.append((char) (v & 0xFF));
					i = j - 1;
				}
				else
				{
					sb.append(next); // \\ \" \' \?
				}
			}
		}
		return sb.toString();
	}

	// & | ^ << >> on ints. A shift by a negative count or by 32 or more, and a left shift of a negative
	// value or one that overflows, are undefined in C; a right shift of a negative value is
	// implementation-defined (gcc shifts in the sign bit, and so does this)
	public static EagleValue bitwise(EagleValue left, String oper, EagleValue right)
	{
		int a = toInt(left);
		int b = toInt(right);
		switch (oper)
		{
		case "&":
			return new EagleInteger(a & b);
		case "|":
			return new EagleInteger(a | b);
		case "^":
			return new EagleInteger(a ^ b);
		case "<<":
		case ">>":
			if (b < 0 || b >= 32) throw new RuntimeException("Shifting " + a + " by " + b + ": undefined in C");
			if (oper.equals(">>")) return new EagleInteger(a >> b);
			long shifted = ((long) a) << b;
			if (a < 0 || shifted > Integer.MAX_VALUE)
			{
				throw new RuntimeException(a + " << " + b + " does not fit in an int: undefined in C");
			}
			return new EagleInteger((int) shifted);
		}
		throw new RuntimeException("Unexpected operator " + oper);
	}

	// A C number constant: 10, 10u, 10L, 017 (octal), 0x1F, 1.5, 1.5f (a float), 1e3
	public static EagleValue number(String text)
	{
		String lower = text.toLowerCase();
		boolean hex = lower.startsWith("0x");
		boolean floating = !hex && (lower.indexOf('.') >= 0 || lower.indexOf('e') >= 0);
		String suffix = "";
		while (lower.length() > 0 && "ulf".indexOf(lower.charAt(lower.length() - 1)) >= 0
				&& !(hex && lower.charAt(lower.length() - 1) == 'f'))
		{
			suffix = lower.charAt(lower.length() - 1) + suffix;
			lower = lower.substring(0, lower.length() - 1);
		}
		if (floating)
		{
			double value = Double.parseDouble(lower);
			if (suffix.equals("f")) value = (float) value; // A float has less precision than a double
			return new EagleDouble(value);
		}
		long value;
		if (hex) value = Long.parseLong(lower.substring(2), 16);
		else if (lower.length() > 1 && lower.startsWith("0")) value = Long.parseLong(lower.substring(1), 8);
		else value = Long.parseLong(lower);
		if (value > Integer.MAX_VALUE)
		{
			throw new RuntimeException("The number " + text + " does not fit in the 32-bit ints this interpreter has");
		}
		return new EagleInteger((int) value);
	}

	// What <limits.h>, <stdio.h>, <stdlib.h> and <stdbool.h> #define, at gcc's values on 64-bit Linux;
	// a program's own #define or variable of the same name comes first
	public static EagleValue standardConstant(String name)
	{
		switch (name)
		{
		case "INT_MAX":
			return new EagleInteger(Integer.MAX_VALUE);
		case "INT_MIN":
			return new EagleInteger(Integer.MIN_VALUE);
		case "CHAR_BIT":
			return new EagleInteger(8);
		case "CHAR_MAX":
		case "SCHAR_MAX":
			return new EagleInteger(127);
		case "CHAR_MIN":
		case "SCHAR_MIN":
			return new EagleInteger(-128);
		case "UCHAR_MAX":
			return new EagleInteger(255);
		case "SHRT_MAX":
			return new EagleInteger(Short.MAX_VALUE);
		case "SHRT_MIN":
			return new EagleInteger(Short.MIN_VALUE);
		case "EOF":
			return new EagleInteger(-1);
		case "EXIT_SUCCESS":
			return new EagleInteger(0);
		case "EXIT_FAILURE":
			return new EagleInteger(1);
		}
		return null;
	}
}
