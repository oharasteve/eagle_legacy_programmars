// Copyright Eagle Legacy Modernization LLC, 2010-date
// Added on the shane branch, Dec 2026: what a declared C type is, for sizeof and conversions.

package com.eagle.programmar.C.Runtime;

import com.eagle.programmar.C.C_Enum;
import com.eagle.programmar.C.C_Type;
import com.eagle.programmar.C.Terminals.C_Keyword;
import com.eagle.programmar.C.Types.C_FunctionPointer;
import com.eagle.programmar.C.Types.C_TypeLongLong;
import com.eagle.programmar.C.Types.C_TypePrimitive;
import com.eagle.programmar.C.Types.C_TypePrimitive.C_TypeStar;
import com.eagle.programmar.C.Types.C_TypeShortUnsignedInt;
import com.eagle.programmar.C.Types.C_TypeStruct;
import com.eagle.programmar.C.Types.C_TypeStruct.C_FieldOrComment;
import com.eagle.programmar.C.Types.C_TypeStruct.C_FieldOrComment.C_Field;
import com.eagle.programmar.C.Types.C_TypeStruct.C_FieldOrComment.C_Field.C_MoreFields;
import com.eagle.programmar.C.Types.C_TypeStruct.C_StructBody;
import com.eagle.programmar.C.Types.C_TypeUserDefined;
import com.eagle.tokens.AbstractToken;
import com.eagle.tokens.TokenList;

// Sizes are those of gcc on a 64-bit Linux (LP64): int 4, long 8, pointers 8.
// The engine's integers are Java ints, so long and size_t values are held in 32 bits.
public class C_TypeInfo
{
	public static final int POINTER_SIZE = 8;

	public enum Kind
	{
		INTEGER, BOOL, CHAR, FLOAT, VOID, STRUCT, FUNCTION, UNKNOWN
	}

	public Kind _kind = Kind.UNKNOWN;
	public int _size = 0;			// of the base type, before any '*'
	public boolean _unsigned = false;
	public int _pointers = 0;
	public C_StructBody _struct = null;
	public String _name = "?";
	private C_Runtime _runtime = null;

	public static C_TypeInfo of(C_Runtime runtime, C_Type ctype, int extraStars)
	{
		C_TypeInfo info = new C_TypeInfo();
		info._runtime = runtime;
		AbstractToken base = ctype.base.getWhich();
		if (base instanceof C_TypePrimitive)
		{
			C_TypePrimitive prim = (C_TypePrimitive) base;
			info.primitive(prim.primitive.getValue(), prim.UNSIGNED != null && prim.UNSIGNED.isPresent()
					&& prim.UNSIGNED.getValue().equals("unsigned"));
			info._pointers += countStars(prim.stars);
		}
		else if (base instanceof C_TypeLongLong)
		{
			C_TypeLongLong ll = (C_TypeLongLong) base;
			info.integer("long long", 8, ll.UNSIGNED != null && ll.UNSIGNED.isPresent()
					&& ll.UNSIGNED.getValue().equals("unsigned"));
		}
		else if (base instanceof C_TypeShortUnsignedInt)
		{
			C_TypeShortUnsignedInt sui = (C_TypeShortUnsignedInt) base;
			boolean uns = (sui.UNSIGNED1 != null && sui.UNSIGNED1.isPresent() && sui.UNSIGNED1.getValue().equals("unsigned"))
					|| (sui.UNSIGNED2 != null && sui.UNSIGNED2.isPresent() && sui.UNSIGNED2.getValue().equals("unsigned"));
			if (sui.INT.getValue().equals("double"))
			{
				info._kind = Kind.FLOAT;
				info._size = 16;
				info._name = "long double";
			}
			else if (sui.SHORT.getValue().equals("short"))
			{
				info.integer("short", 2, uns);
			}
			else
			{
				info.integer("long", 8, uns);
			}
			info._pointers += countStars(sui.stars);
		}
		else if (base instanceof C_TypeStruct)
		{
			C_TypeStruct struct = (C_TypeStruct) base;
			info._kind = Kind.STRUCT;
			info._struct = runtime.findStruct(struct);
			info._name = "struct";
		}
		else if (base instanceof C_TypeUserDefined)
		{
			C_TypeUserDefined user = (C_TypeUserDefined) base;
			String name = user.typeName.getValue();
			if (user.STRUCT != null && user.STRUCT.isPresent())
			{
				info._kind = Kind.STRUCT;
				info._struct = runtime.findStruct(name);
				info._name = "struct " + name;
			}
			else
			{
				C_TypeInfo named = runtime.findTypedef(name);
				if (named != null)
				{
					info.copyFrom(named);
				}
				else
				{
					info.standard(name);
				}
			}
			info._pointers += countStars(user.stars);
		}
		else if (base instanceof C_Enum)
		{
			info.integer("enum", 4, false);
		}
		else if (base instanceof C_Keyword)
		{
			info.integer("unsigned", 4, true); // 'unsigned' by itself
		}

		if (ctype.function != null && ctype.function.isPresent())
		{
			// int (*)(int) as a type
			info._kind = Kind.FUNCTION;
			info._pointers = ctype.function.stars.size();
		}
		info._pointers += countStars(ctype.afterStars) + extraStars;
		return info;
	}

	public static C_TypeInfo functionPointer()
	{
		C_TypeInfo info = new C_TypeInfo();
		info._kind = Kind.FUNCTION;
		info._pointers = 1;
		info._name = "function pointer";
		return info;
	}

	public static C_TypeInfo plainInt()
	{
		C_TypeInfo info = new C_TypeInfo();
		info.integer("int", 4, false);
		return info;
	}

	private static int countStars(TokenList<C_TypeStar> stars)
	{
		int n = 0;
		if (stars != null && stars.size() > 0)
		{
			for (C_TypeStar star : stars._elements)
			{
				if (star.starAmpersand.getValue().equals("*")) n++;
			}
		}
		return n;
	}

	private void copyFrom(C_TypeInfo other)
	{
		_kind = other._kind;
		_size = other._size;
		_unsigned = other._unsigned;
		_pointers = other._pointers;
		_struct = other._struct;
		_name = other._name;
		_runtime = other._runtime;
	}

	private void integer(String name, int size, boolean uns)
	{
		_kind = Kind.INTEGER;
		_size = size;
		_unsigned = uns;
		_name = name;
	}

	private void primitive(String prim, boolean uns)
	{
		_name = prim;
		switch (prim)
		{
		case "char":
			_kind = Kind.CHAR;
			_size = 1;
			_unsigned = uns;
			break;
		case "bool":
		case "_Bool":
			_kind = Kind.BOOL;
			_size = 1;
			break;
		case "short":
			integer(prim, 2, uns);
			break;
		case "int":
			integer(prim, 4, uns);
			break;
		case "long":
			integer(prim, 8, uns);
			break;
		case "float":
			_kind = Kind.FLOAT;
			_size = 4;
			break;
		case "double":
			_kind = Kind.FLOAT;
			_size = 8;
			break;
		case "void":
			_kind = Kind.VOID;
			_size = 1; // gcc's sizeof(void)
			break;
		default:
			_kind = Kind.UNKNOWN;
		}
	}

	// The names <stddef.h>, <stdint.h> and <stdbool.h> define
	private void standard(String name)
	{
		_name = name;
		switch (name)
		{
		case "size_t":
		case "uintptr_t":
		case "uint64_t":
		case "uintmax_t":
			integer(name, 8, true);
			break;
		case "ssize_t":
		case "ptrdiff_t":
		case "intptr_t":
		case "int64_t":
		case "intmax_t":
			integer(name, 8, false);
			break;
		case "int32_t":
			integer(name, 4, false);
			break;
		case "uint32_t":
			integer(name, 4, true);
			break;
		case "int16_t":
			integer(name, 2, false);
			break;
		case "uint16_t":
			integer(name, 2, true);
			break;
		case "int8_t":
			integer(name, 1, false);
			break;
		case "uint8_t":
			integer(name, 1, true);
			break;
		case "_Bool":
			_kind = Kind.BOOL;
			_size = 1;
			break;
		default:
			_kind = Kind.UNKNOWN;
		}
	}

	public boolean isPointer()
	{
		return _pointers > 0;
	}

	public boolean isCharPointer()
	{
		return _pointers == 1 && _kind == Kind.CHAR;
	}

	public boolean isChar()
	{
		return _pointers == 0 && _kind == Kind.CHAR;
	}

	public boolean isStruct()
	{
		return _pointers == 0 && _kind == Kind.STRUCT;
	}

	public boolean isBool()
	{
		return _pointers == 0 && _kind == Kind.BOOL;
	}

	public boolean isFloat()
	{
		return _pointers == 0 && _kind == Kind.FLOAT;
	}

	public boolean isInteger()
	{
		return _pointers == 0 && (_kind == Kind.INTEGER || _kind == Kind.CHAR);
	}

	public int sizeOf()
	{
		if (_pointers > 0) return POINTER_SIZE;
		switch (_kind)
		{
		case STRUCT:
			return structLayout(_struct, _runtime)[0];
		case FUNCTION:
			throw new RuntimeException("sizeof a function type: not valid C");
		case UNKNOWN:
			throw new RuntimeException("sizeof the unknown type " + _name);
		default:
			return _size;
		}
	}

	public int alignOf()
	{
		if (_pointers > 0) return POINTER_SIZE;
		if (_kind == Kind.STRUCT) return structLayout(_struct, _runtime)[1];
		if (_kind == Kind.FLOAT && _size == 16) return 16;
		return sizeOf();
	}

	// { size, alignment } of a struct, laid out as gcc does: each field at a multiple of its
	// alignment, the whole padded to the largest alignment
	public static int[] structLayout(C_StructBody body, C_Runtime runtime)
	{
		if (body == null) throw new RuntimeException("sizeof an incomplete struct");
		int offset = 0;
		int maxAlign = 1;
		for (C_FieldOrComment fc : body.fields._elements)
		{
			AbstractToken which = fc.getWhich();
			if (which instanceof C_Field)
			{
				C_Field field = (C_Field) which;
				int count = runtime.subscriptsProduct(field.subscripts);
				C_TypeInfo info = of(runtime, field.jtype, 0);
				offset = place(offset, info.sizeOf() * count, info.alignOf());
				maxAlign = Math.max(maxAlign, info.alignOf());
				if (field.more != null && field.more.size() > 0)
				{
					for (C_MoreFields more : field.more._elements)
					{
						int stars = (more.stars != null && more.stars.size() > 0) ? more.stars.size() : 0;
						C_TypeInfo info2 = of(runtime, field.jtype, stars);
						int count2 = runtime.subscriptsProduct(more.subscripts);
						offset = place(offset, info2.sizeOf() * count2, info2.alignOf());
						maxAlign = Math.max(maxAlign, info2.alignOf());
					}
				}
			}
			else if (which instanceof C_FunctionPointer)
			{
				offset = place(offset, POINTER_SIZE, POINTER_SIZE);
				maxAlign = Math.max(maxAlign, POINTER_SIZE);
			}
			else if (which != null && !which.getClass().getSimpleName().contains("Comment")
					&& !which.getClass().getSimpleName().contains("CMacro"))
			{
				throw new RuntimeException("sizeof a struct with a " + which.getClass().getSimpleName() + " field");
			}
		}
		int size = (offset + maxAlign - 1) / maxAlign * maxAlign;
		return new int[] { size, maxAlign };
	}

	private static int place(int offset, int size, int align)
	{
		int start = (offset + align - 1) / align * align;
		return start + size;
	}

	@Override
	public String toString()
	{
		StringBuffer sb = new StringBuffer(_name);
		for (int i = 0; i < _pointers; i++) sb.append('*');
		return sb.toString();
	}
}
