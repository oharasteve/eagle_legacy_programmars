// Copyright Eagle Legacy Modernization, 2010-date
// Rust for the everyday operations a generated program needs (Dec 2026)

package com.eagle.programmar.Rust.Terminals;

import com.eagle.programmar.Generate.SupportLibrary;

/** Each part is written into a generated program only when the program uses it; see SupportLibrary. */
public final class Rust_Support
{
	private Rust_Support() { }

	/** What the parts are called: a name in a program must be another */
	public static final String[] NAMES = {
			"text_length", "text_part", "text_upper", "text_lower", "text_contains", "text_starts", "text_ends", "text_char_at",
			"text_chars", "text_repeat", "text_pad_start", "text_pad_end", "text_replace_first", "text_replace_all", "text_index_of", "text_last_index_of",
			"text_trim", "text_trim_start", "text_trim_end", "text_reversed", "text_char_code", "text_from_char_code", "text_is_digits", "text_is_letters",
			"text_is_space", "text_is_upper", "text_is_lower", "text_compare", "text_to_integer", "text_to_double", "double_text_python", "double_text_java",
			"double_text_javascript", "double_text_csharp", "fixed_half_even", "fixed_half_up", "fixed_half_up_decimal", "group_thousands", "round_half_up", "integer_abs",
			"integer_pow", "floor_divide", "floor_remainder", "wrap_add", "wrap_subtract", "wrap_multiply", "long_to_integer", "java_entries",
			"java_keys", "java_values", "global", "set_global", "is_same", "decimal_add", "decimal_subtract", "decimal_multiply",
			"decimal_divide", "decimal_remainder", "decimal_compare", "decimal_round", "decimal_fixed", "decimal_from_double", "decimal_to_double", "clock_seconds" };

	public static SupportLibrary newLibrary()
	{
		SupportLibrary library = new SupportLibrary();
		library.add("Text")
				.line("/// Text by character. Any kind of string will do as an argument.")
				.line("pub fn text_length(text: impl AsRef<str>) -> i32 { let t = text.as_ref(); if t.is_ascii() { t.len() as i32 } else { t.chars().count() as i32 } }")
				.line("pub fn text_part(text: impl AsRef<str>, first: i32, limit: i32) -> String {")
				.line("    let t = text.as_ref();")
				.line("    let size = text_length(t);")
				.line("    let first = first.max(0).min(size) as usize;")
				.line("    let limit = limit.max(0).min(size) as usize;")
				.line("    if limit <= first { return String::new(); }")
				.line("    if t.is_ascii() { t[first..limit].to_string() } else { t.chars().skip(first).take(limit - first).collect() }")
				.line("}");
		library.add("TEXT_LENGTH", "Text");
		library.add("TEXT_PART", "Text");
		library.add("TEXT_UPPER")
				.line("pub fn text_upper(text: impl AsRef<str>) -> String { text.as_ref().to_uppercase() }");
		library.add("TEXT_LOWER")
				.line("pub fn text_lower(text: impl AsRef<str>) -> String { text.as_ref().to_lowercase() }");
		library.add("TEXT_CONTAINS")
				.line("pub fn text_contains(text: impl AsRef<str>, part: impl AsRef<str>) -> bool { text.as_ref().contains(part.as_ref()) }");
		library.add("TEXT_STARTS")
				.line("pub fn text_starts(text: impl AsRef<str>, part: impl AsRef<str>) -> bool { text.as_ref().starts_with(part.as_ref()) }");
		library.add("TEXT_ENDS")
				.line("pub fn text_ends(text: impl AsRef<str>, part: impl AsRef<str>) -> bool { text.as_ref().ends_with(part.as_ref()) }");
		library.add("TEXT_CHAR_AT")
				.line("pub fn text_char_at(text: impl AsRef<str>, index: i32) -> String {")
				.line("    let t = text.as_ref();")
				.line("    if index < 0 { panic!(\"no character {} in a text\", index); }")
				.line("    if t.is_ascii() { return t[index as usize..index as usize + 1].to_string(); }")
				.line("    t.chars().nth(index as usize).expect(\"no such character in a text\").to_string()")
				.line("}");
		library.add("TEXT_CHARS")
				.line("pub fn text_chars(text: impl AsRef<str>) -> List<String> { List::of(text.as_ref().chars().map(|c| c.to_string()).collect()) }");
		library.add("TEXT_REPEAT")
				.line("pub fn text_repeat(text: impl AsRef<str>, times: i32) -> String { text.as_ref().repeat(times.max(0) as usize) }");
		library.add("TEXT_PAD_START", "Text")
				.line("pub fn text_pad_start(text: impl AsRef<str>, width: i32, fill: impl AsRef<str>) -> String { let t = text.as_ref(); fill.as_ref().repeat((width - text_length(t)).max(0) as usize) + t }");
		library.add("TEXT_PAD_END", "Text")
				.line("pub fn text_pad_end(text: impl AsRef<str>, width: i32, fill: impl AsRef<str>) -> String { let t = text.as_ref(); t.to_string() + &fill.as_ref().repeat((width - text_length(t)).max(0) as usize) }");
		library.add("TEXT_REPLACE_FIRST")
				.line("pub fn text_replace_first(text: impl AsRef<str>, find: impl AsRef<str>, with: impl AsRef<str>) -> String { text.as_ref().replacen(find.as_ref(), with.as_ref(), 1) }");
		library.add("TEXT_REPLACE_ALL")
				.line("pub fn text_replace_all(text: impl AsRef<str>, find: impl AsRef<str>, with: impl AsRef<str>) -> String { text.as_ref().replace(find.as_ref(), with.as_ref()) }");
		library.add("TEXT_INDEX_OF", "Text")
				.line("pub fn text_index_of(text: impl AsRef<str>, find: impl AsRef<str>, from: i32) -> i32 {")
				.line("    let t = text.as_ref();")
				.line("    let from = from.max(0).min(text_length(t));")
				.line("    let start = if t.is_ascii() { from as usize } else { t.char_indices().nth(from as usize).map_or(t.len(), |(at, _)| at) };")
				.line("    match t[start..].find(find.as_ref()) { Some(at) => from + text_length(&t[start..start + at]), None => -1 }")
				.line("}");
		library.add("TEXT_LAST_INDEX_OF", "Text")
				.line("pub fn text_last_index_of(text: impl AsRef<str>, find: impl AsRef<str>) -> i32 { let t = text.as_ref(); match t.rfind(find.as_ref()) { Some(at) => text_length(&t[..at]), None => -1 } }");
		library.add("TEXT_TRIM")
				.line("pub fn text_trim(text: impl AsRef<str>) -> String { text.as_ref().trim().to_string() }");
		library.add("TEXT_TRIM_START")
				.line("pub fn text_trim_start(text: impl AsRef<str>) -> String { text.as_ref().trim_start().to_string() }");
		library.add("TEXT_TRIM_END")
				.line("pub fn text_trim_end(text: impl AsRef<str>) -> String { text.as_ref().trim_end().to_string() }");
		library.add("TEXT_REVERSED")
				.line("pub fn text_reversed(text: impl AsRef<str>) -> String { text.as_ref().chars().rev().collect() }");
		library.add("TEXT_CHAR_CODE")
				.line("pub fn text_char_code(text: impl AsRef<str>) -> i32 { text.as_ref().chars().next().expect(\"no character in an empty text\") as i32 }");
		library.add("TEXT_FROM_CHAR_CODE")
				.line("pub fn text_from_char_code(code: i32) -> String { char::from_u32(code as u32).expect(\"no character has this code\").to_string() }");
		library.add("TEXT_IS_DIGITS")
				.line("pub fn text_is_digits(text: impl AsRef<str>) -> bool { let t = text.as_ref(); !t.is_empty() && t.chars().all(|c| c.is_ascii_digit()) }");
		library.add("TEXT_IS_LETTERS")
				.line("pub fn text_is_letters(text: impl AsRef<str>) -> bool { let t = text.as_ref(); !t.is_empty() && t.chars().all(|c| c.is_alphabetic()) }");
		library.add("TEXT_IS_SPACE")
				.line("pub fn text_is_space(text: impl AsRef<str>) -> bool { let t = text.as_ref(); !t.is_empty() && t.chars().all(|c| c.is_whitespace()) }");
		library.add("TEXT_IS_UPPER")
				.line("pub fn text_is_upper(text: impl AsRef<str>) -> bool { let t = text.as_ref(); t.chars().any(|c| c.is_uppercase()) && !t.chars().any(|c| c.is_lowercase()) }");
		library.add("TEXT_IS_LOWER")
				.line("pub fn text_is_lower(text: impl AsRef<str>) -> bool { let t = text.as_ref(); t.chars().any(|c| c.is_lowercase()) && !t.chars().any(|c| c.is_uppercase()) }");
		library.add("TEXT_COMPARE")
				.line("pub fn text_compare(a: impl AsRef<str>, b: impl AsRef<str>) -> i32 { a.as_ref().cmp(b.as_ref()) as i32 }");
		library.add("TEXT_TO_INTEGER")
				.line("pub fn text_to_integer(text: impl AsRef<str>) -> Option<i32> { text.as_ref().trim().parse().ok() }");
		library.add("TEXT_TO_DOUBLE")
				.line("pub fn text_to_double(text: impl AsRef<str>) -> Option<f64> {")
				.line("    let t = text.as_ref().trim();")
				.line("    if !t.chars().all(|c| c.is_ascii_digit() || \"+-.eE\".contains(c)) { return None; } // Not inf or nan")
				.line("    t.parse().ok()")
				.line("}");
		library.add("DoubleText")
				.line("/// The shortest digits that give the number back, with a power of ten outside low..high.")
				.line("fn double_text(value: f64, low: i32, high: i32, whole: &str, power: fn(&str, i32) -> String) -> String {")
				.line("    let scientific = format!(\"{:e}\", value.abs());")
				.line("    let (digits, exponent) = scientific.split_once('e').unwrap();")
				.line("    let exponent: i32 = exponent.parse().unwrap();")
				.line("    let sign = if value.is_sign_negative() { \"-\" } else { \"\" };")
				.line("    if value != 0.0 && (exponent < low || exponent >= high) { return format!(\"{}{}\", sign, power(digits, exponent)); }")
				.line("    let plain = format!(\"{}\", value.abs());")
				.line("    if plain.contains('.') { format!(\"{}{}\", sign, plain) } else { format!(\"{}{}{}\", sign, plain, whole) }")
				.line("}");
		library.add("DOUBLE_TEXT_PYTHON", "DoubleText")
				.line("pub fn double_text_python(value: f64) -> String {")
				.line("    if value.is_nan() { return \"nan\".to_string(); }")
				.line("    if value.is_infinite() { return if value > 0.0 { \"inf\" } else { \"-inf\" }.to_string(); }")
				.line("    double_text(value, -4, 16, \".0\", |digits, e| format!(\"{}e{}{:02}\", digits, if e < 0 { '-' } else { '+' }, e.abs()))")
				.line("}");
		library.add("DOUBLE_TEXT_JAVA", "DoubleText")
				.line("pub fn double_text_java(value: f64) -> String {")
				.line("    if value.is_nan() { return \"NaN\".to_string(); }")
				.line("    if value.is_infinite() { return if value > 0.0 { \"Infinity\" } else { \"-Infinity\" }.to_string(); }")
				.line("    double_text(value, -3, 7, \".0\", |digits, e| format!(\"{}{}E{}\", digits, if digits.contains('.') { \"\" } else { \".0\" }, e))")
				.line("}");
		library.add("DOUBLE_TEXT_JAVASCRIPT", "DoubleText")
				.line("pub fn double_text_javascript(value: f64) -> String {")
				.line("    if value.is_nan() { return \"NaN\".to_string(); }")
				.line("    if value.is_infinite() { return if value > 0.0 { \"Infinity\" } else { \"-Infinity\" }.to_string(); }")
				.line("    double_text(if value == 0.0 { 0.0 } else { value }, -6, 21, \"\", |digits, e| format!(\"{}e{}{}\", digits, if e < 0 { '-' } else { '+' }, e.abs()))")
				.line("}");
		library.add("DOUBLE_TEXT_CSHARP", "DoubleText")
				.line("pub fn double_text_csharp(value: f64) -> String {")
				.line("    if value.is_nan() { return \"NaN\".to_string(); }")
				.line("    if value.is_infinite() { return if value > 0.0 { \"∞\" } else { \"-∞\" }.to_string(); }")
				.line("    double_text(value, -4, 17, \"\", |digits, e| format!(\"{}E{}{:02}\", digits, if e < 0 { '-' } else { '+' }, e.abs()))")
				.line("}");
		library.add("FIXED_HALF_EVEN")
				.line("pub fn fixed_half_even(value: f64, decimals: i32) -> String { format!(\"{:.*}\", decimals as usize, value) }");
		library.add("RoundText")
				.line("/// Digits with a point, cut to so many decimals; a half goes away from zero.")
				.line("fn round_text(digits: &str, decimals: usize) -> String {")
				.line("    let (whole, part) = digits.split_once('.').unwrap_or((digits, \"\"));")
				.line("    let mut kept: Vec<u8> = whole.bytes().chain(part.bytes().chain(std::iter::repeat(b'0')).take(decimals)).collect();")
				.line("    if part.as_bytes().get(decimals).map_or(false, |d| *d >= b'5') {")
				.line("        let mut at = kept.len();")
				.line("        loop {")
				.line("            if at == 0 { kept.insert(0, b'1'); break; }")
				.line("            at -= 1;")
				.line("            if kept[at] == b'9' { kept[at] = b'0'; } else { kept[at] += 1; break; }")
				.line("        }")
				.line("    }")
				.line("    let text = String::from_utf8(kept).unwrap();")
				.line("    let point = text.len() - decimals;")
				.line("    if decimals == 0 { text } else { format!(\"{}.{}\", &text[..point], &text[point..]) }")
				.line("}")
				.line("fn with_sign(minus: bool, text: String) -> String { if minus { format!(\"-{}\", text) } else { text } }");
		library.add("FIXED_HALF_UP", "RoundText")
				.line("pub fn fixed_half_up(value: f64, decimals: i32) -> String {")
				.line("    if !value.is_finite() { return format!(\"{}\", value); }")
				.line("    with_sign(value < 0.0, round_text(&format!(\"{:.*}\", decimals as usize + 60, value.abs()), decimals as usize))")
				.line("}");
		library.add("FIXED_HALF_UP_DECIMAL", "RoundText")
				.line("pub fn fixed_half_up_decimal(value: f64, decimals: i32) -> String {")
				.line("    if !value.is_finite() { return if value.is_nan() { \"NaN\" } else if value > 0.0 { \"Infinity\" } else { \"-Infinity\" }.to_string(); }")
				.line("    with_sign(value.is_sign_negative(), round_text(&format!(\"{}\", value.abs()), decimals as usize))")
				.line("}");
		library.add("GROUP_THOUSANDS")
				.line("pub fn group_thousands(text: impl AsRef<str>) -> String {")
				.line("    let t = text.as_ref();")
				.line("    let start = t.find(|c: char| c.is_ascii_digit()).unwrap_or(t.len());")
				.line("    let end = t[start..].find(|c: char| !c.is_ascii_digit()).map_or(t.len(), |n| start + n);")
				.line("    let mut out = t[..start].to_string();")
				.line("    for (i, c) in t[start..end].chars().enumerate() {")
				.line("        if i > 0 && (end - start - i) % 3 == 0 { out.push(','); }")
				.line("        out.push(c);")
				.line("    }")
				.line("    out + &t[end..]")
				.line("}");
		library.add("ROUND_HALF_UP")
				.line("pub fn round_half_up(value: f64) -> f64 { let below = value.floor(); if value - below >= 0.5 { below + 1.0 } else { below } }");
		library.add("Whole")
				.line("/// The whole numbers, of 32 bits or 64.")
				.line("pub trait Whole: Copy + PartialOrd + std::ops::Div<Output = Self> + std::ops::Rem<Output = Self> + std::ops::Add<Output = Self> + std::ops::Sub<Output = Self> {")
				.line("    const ZERO: Self;")
				.line("    const ONE: Self;")
				.line("    fn power(self, times: Self) -> Self;")
				.line("}")
				.line("impl Whole for i32 { const ZERO: i32 = 0; const ONE: i32 = 1; fn power(self, times: i32) -> i32 { self.pow(times as u32) } } // narrow")
				.line("impl Whole for i64 { const ZERO: i64 = 0; const ONE: i64 = 1; fn power(self, times: i64) -> i64 { self.pow(times as u32) } }");
		library.add("INTEGER_ABS", "Whole")
				.line("pub fn integer_abs<T: Whole>(value: T) -> T { if value < T::ZERO { T::ZERO - value } else { value } }");
		library.add("INTEGER_POW", "Whole")
				.line("pub fn integer_pow<T: Whole>(value: T, times: T) -> T { value.power(times) }");
		library.add("FLOOR_DIVIDE", "Whole")
				.line("pub fn floor_divide<T: Whole>(a: T, b: T) -> T { let q = a / b; let r = a % b; if r != T::ZERO && (r < T::ZERO) != (b < T::ZERO) { q - T::ONE } else { q } }");
		library.add("FLOOR_REMAINDER", "Whole")
				.line("pub fn floor_remainder<T: Whole>(a: T, b: T) -> T { let r = a % b; if r != T::ZERO && (r < T::ZERO) != (b < T::ZERO) { r + b } else { r } }");
		library.add("Wrap")
				.line("/// 32 bits with their sign.")
				.line("fn wrap(bits: u32) -> i32 { if bits > 0x7fff_ffff { (bits as i64 - 0x1_0000_0000) as i32 } else { bits as i32 } }");
		library.add("WRAP_ADD", "Wrap")
				.line("pub fn wrap_add(a: i32, b: i32) -> i32 { wrap((a as u32).wrapping_add(b as u32)) }");
		library.add("WRAP_SUBTRACT", "Wrap")
				.line("pub fn wrap_subtract(a: i32, b: i32) -> i32 { wrap((a as u32).wrapping_sub(b as u32)) }");
		library.add("WRAP_MULTIPLY", "Wrap")
				.line("pub fn wrap_multiply(a: i32, b: i32) -> i32 { wrap((a as u32).wrapping_mul(b as u32)) }");
		library.add("LONG_TO_INTEGER", "Wrap")
				.line("pub fn long_to_integer(value: i64) -> i32 { wrap(value as u32) }");
		library.add("JavaOrder")
				.line("/// The order Java's HashMap keeps its keys in, for a table that has only grown.")
				.line("pub trait JavaHash { fn java_hash(&self) -> u32; }")
				.line("impl JavaHash for String { fn java_hash(&self) -> u32 { self.encode_utf16().fold(0u32, |h, c| h.wrapping_mul(31).wrapping_add(c as u32)) } }")
				.line("impl JavaHash for i32 { fn java_hash(&self) -> u32 { *self as u32 } } // narrow")
				.line("impl JavaHash for i64 { fn java_hash(&self) -> u32 { (*self ^ ((*self as u64) >> 32) as i64) as u32 } }")
				.line("impl JavaHash for bool { fn java_hash(&self) -> u32 { if *self { 1231 } else { 1237 } } }")
				.line("pub fn java_entries<K: JavaHash, V>(mut entries: Vec<(K, V)>) -> Vec<(K, V)> {")
				.line("    let mut table = 16;")
				.line("    while entries.len() > table / 4 * 3 { table *= 2; }")
				.line("    entries.sort_by_key(|(k, _)| { let h = k.java_hash(); (h ^ (h >> 16)) as usize & (table - 1) });")
				.line("    entries")
				.line("}")
				.line("pub fn java_keys<K: JavaHash + Clone, V>(entries: Vec<(K, V)>) -> List<K> { List::of(java_entries(entries).into_iter().map(|(k, _)| k).collect()) }")
				.line("pub fn java_values<K: JavaHash, V: Clone>(entries: Vec<(K, V)>) -> List<V> { List::of(java_entries(entries).into_iter().map(|(_, v)| v).collect()) }");
		library.add("Global")
				.line("/// A variable of the whole program.")
				.line("pub fn global<T: Clone>(place: &'static std::thread::LocalKey<Field<T>>) -> T { place.with(|v| v.get()) }")
				.line("pub fn set_global<T: Clone>(place: &'static std::thread::LocalKey<Field<T>>, value: T) { place.with(|v| v.set(value)) }");
		library.add("Same")
				.line("/// Whether two names are for the same list, dictionary or object.")
				.line("pub trait Same { fn same(&self, other: &Self) -> bool; }")
				.line("impl<T> Same for List<T> { fn same(&self, other: &Self) -> bool { Rc::ptr_eq(&self.0, &other.0) } }")
				.line("impl<K, V> Same for Map<K, V> { fn same(&self, other: &Self) -> bool { Rc::ptr_eq(&self.0, &other.0) } }")
				.line("impl<K, V> Same for SortedMap<K, V> { fn same(&self, other: &Self) -> bool { Rc::ptr_eq(&self.0, &other.0) } }")
				.line("impl<T> Same for Rc<T> { fn same(&self, other: &Self) -> bool { Rc::ptr_eq(self, other) } }")
				.line("impl<T: Same> Same for Option<T> { fn same(&self, other: &Self) -> bool { match (self, other) { (Some(a), Some(b)) => a.same(b), (None, None) => true, _ => false } } }")
				.line("pub fn is_same<T: Same>(a: &T, b: &T) -> bool { a.same(b) }");
		library.add("Order")
				.line("/// What a comparison gives: below zero, zero or above.")
				.line("pub trait Order { fn order(self) -> std::cmp::Ordering; }")
				.line("impl Order for i32 { fn order(self) -> std::cmp::Ordering { self.cmp(&0) } } // narrow")
				.line("impl Order for i64 { fn order(self) -> std::cmp::Ordering { self.cmp(&0) } }")
				.line("impl Order for f64 { fn order(self) -> std::cmp::Ordering { self.partial_cmp(&0.0).unwrap_or(std::cmp::Ordering::Equal) } }")
				.line("/// A stable sort that stops at the first error, and that an order which contradicts itself cannot upset")
				.line("fn merged<T: Clone, E>(mut left: Vec<T>, order: &mut impl FnMut(&T, &T) -> Result<std::cmp::Ordering, E>) -> Result<Vec<T>, E> {")
				.line("    if left.len() < 2 { return Ok(left); }")
				.line("    let right = left.split_off(left.len() / 2);")
				.line("    let (left, right) = (merged(left, order)?, merged(right, order)?);")
				.line("    let mut all = Vec::with_capacity(left.len() + right.len());")
				.line("    let (mut i, mut j) = (0, 0);")
				.line("    while i < left.len() && j < right.len() {")
				.line("        if order(&right[j], &left[i])?.is_lt() { all.push(right[j].clone()); j += 1; } else { all.push(left[i].clone()); i += 1; }")
				.line("    }")
				.line("    all.extend_from_slice(&left[i..]);")
				.line("    all.extend_from_slice(&right[j..]);")
				.line("    Ok(all)")
				.line("}")
				.line("impl<T: Clone> List<T> {")
				.line("    pub fn try_sort_by_order<N: Order, E>(&self, order: impl Fn(T, T) -> Result<N, E>) -> Result<(), E> {")
				.line("        let sorted = merged(self.0.borrow().clone(), &mut |a, b| Ok(order(a.clone(), b.clone())?.order()))?;")
				.line("        *self.0.borrow_mut() = sorted;")
				.line("        Ok(())")
				.line("    }")
				.line("    pub fn try_sort_by_key<K: PartialOrd + Clone, E>(&self, key: impl Fn(T) -> Result<K, E>, descending: bool) -> Result<(), E> {")
				.line("        let now = self.0.borrow().clone();")
				.line("        let mut keyed = Vec::new();")
				.line("        for x in now { keyed.push((key(x.clone())?, x)); }")
				.line("        let sorted = merged(keyed, &mut |a, b| {")
				.line("            let o = a.0.partial_cmp(&b.0).unwrap_or(std::cmp::Ordering::Equal);")
				.line("            Ok(if descending { o.reverse() } else { o })")
				.line("        })?;")
				.line("        *self.0.borrow_mut() = sorted.into_iter().map(|(_, x)| x).collect();")
				.line("        Ok(())")
				.line("    }")
				.line("    pub fn sort_by_order<N: Order>(&self, order: impl Fn(T, T) -> N) { let _ = self.try_sort_by_order(|a, b| Ok::<N, ()>(order(a, b))); }")
				.line("    pub fn sort_by_key<K: PartialOrd + Clone>(&self, key: impl Fn(T) -> K, descending: bool) { let _ = self.try_sort_by_key(|x| Ok::<K, ()>(key(x)), descending); }")
				.line("}");
		library.add("LIST_INSERT")
				.line("impl<T: Clone> List<T> { pub fn insert(&self, index: i32, value: T) { self.0.borrow_mut().insert(index as usize, value); } }");
		library.add("LIST_ADD_ALL")
				.line("impl<T: Clone> List<T> { pub fn add_all(&self, other: List<T>) { let more = other.0.borrow().clone(); self.0.borrow_mut().extend(more); } }");
		library.add("LIST_CLEAR")
				.line("impl<T: Clone> List<T> { pub fn clear(&self) { self.0.borrow_mut().clear(); } }");
		library.add("LIST_REVERSE")
				.line("impl<T: Clone> List<T> { pub fn reverse(&self) { self.0.borrow_mut().reverse(); } }");
		library.add("LIST_INDEX_OF")
				.line("impl<T: Clone + PartialEq> List<T> { pub fn index_of(&self, value: T) -> i32 { self.0.borrow().iter().position(|x| *x == value).map_or(-1, |at| at as i32) } }");
		library.add("LIST_COPY")
				.line("impl<T: Clone> List<T> { pub fn copy(&self) -> Self { List::of(self.0.borrow().clone()) } }");
		library.add("LIST_REPEAT")
				.line("impl<T: Clone> List<T> { pub fn repeated(&self, times: i32) -> Self { let v = self.0.borrow(); List::of((0..times.max(0)).flat_map(|_| v.iter().cloned()).collect()) } }");
		library.add("MAP_CLEAR")
				.line("impl<K, V> Map<K, V> { pub fn clear(&self) { let m = &mut *self.0.borrow_mut(); m.0.clear(); m.1.clear(); } }")
				.line("impl<K, V> SortedMap<K, V> { pub fn clear(&self) { self.0.borrow_mut().clear(); } }");
		library.add("MAP_COPY")
				.line("impl<K: Clone, V: Clone> Map<K, V> { pub fn copy(&self) -> Self { Map(Rc::new(RefCell::new(self.0.borrow().clone()))) } }")
				.line("impl<K: Clone, V: Clone> SortedMap<K, V> { pub fn copy(&self) -> Self { SortedMap(Rc::new(RefCell::new(self.0.borrow().clone()))) } }");
		library.add("Flow")
				.line("/// How the body of a try left it, when not by its end or by an exception.")
				.line("pub enum Flow<T> { Return(T), Break, Continue }");
		library.add("Decimal")
				.line("/// A decimal number as .NET holds it: a sign, up to 29 digits, and how many of them are decimals (0 to 28)")
				.line("struct Decimal { minus: bool, digits: Vec<u8>, scale: i32 }")
				.line("impl Decimal {")
				.line("    fn parse(text: impl AsRef<str>) -> Decimal {")
				.line("        let t = text.as_ref().trim();")
				.line("        let scale = t.find('.').map_or(0, |i| t.len() - i - 1) as i32;")
				.line("        Decimal { minus: t.starts_with('-'), digits: trimmed(t.bytes().filter(u8::is_ascii_digit).map(|c| c - b'0').collect()), scale }")
				.line("    }")
				.line("    fn text(&self) -> String {")
				.line("        let mut t: String = self.digits.iter().map(|d| (d + b'0') as char).collect();")
				.line("        while t.len() <= self.scale as usize { t.insert(0, '0'); }")
				.line("        if self.scale > 0 { t.insert(t.len() - self.scale as usize, '.'); }")
				.line("        if self.minus && !self.digits.is_empty() { t.insert(0, '-'); }")
				.line("        t")
				.line("    }")
				.line("    /// The nearest number a decimal can hold, a half going to the even digit")
				.line("    fn fitted(self) -> Decimal {")
				.line("        let mut drop = (self.scale - 28).max(0);")
				.line("        loop {")
				.line("            let digits = rounded(&self.digits, drop, \"EVEN\", self.minus);")
				.line("            if fits(&digits) { return Decimal { minus: self.minus, digits, scale: self.scale - drop }; }")
				.line("            drop += 1;")
				.line("            if drop > self.scale { panic!(\"Value was either too large or too small for a Decimal.\"); }")
				.line("        }")
				.line("    }")
				.line("}")
				.line("fn fits(digits: &[u8]) -> bool { digits.len() < 29 || digits.len() == 29 && digits <= &b\"79228162514264337593543950335\".map(|c| c - b'0')[..] }")
				.line("fn trimmed(mut digits: Vec<u8>) -> Vec<u8> { let zeros = digits.iter().take_while(|d| **d == 0).count(); digits.drain(..zeros); digits }")
				.line("fn larger(a: &[u8], b: &[u8]) -> std::cmp::Ordering { a.len().cmp(&b.len()).then_with(|| a.cmp(b)) }")
				.line("fn shifted(digits: &[u8], places: i32) -> Vec<u8> { let mut d = digits.to_vec(); if !d.is_empty() { d.resize(d.len() + places as usize, 0); } d }")
				.line("fn plus(a: &[u8], b: &[u8]) -> Vec<u8> {")
				.line("    let mut out = vec![0; a.len().max(b.len()) + 1];")
				.line("    for i in 0..out.len() {")
				.line("        let sum = out[i] + a.iter().rev().nth(i).unwrap_or(&0) + b.iter().rev().nth(i).unwrap_or(&0);")
				.line("        out[i] = sum % 10;")
				.line("        if sum > 9 { out[i + 1] += 1; }")
				.line("    }")
				.line("    out.reverse();")
				.line("    trimmed(out)")
				.line("}")
				.line("/// a - b, where a is not the smaller")
				.line("fn minus(a: &[u8], b: &[u8]) -> Vec<u8> {")
				.line("    let mut out = a.to_vec();")
				.line("    let mut borrow = 0;")
				.line("    for i in 0..a.len() {")
				.line("        let at = a.len() - 1 - i;")
				.line("        let less = b.iter().rev().nth(i).unwrap_or(&0) + borrow;")
				.line("        borrow = (a[at] < less) as u8;")
				.line("        out[at] = a[at] + 10 * borrow - less;")
				.line("    }")
				.line("    trimmed(out)")
				.line("}")
				.line("fn divided(a: &[u8], b: &[u8]) -> (Vec<u8>, Vec<u8>) {")
				.line("    let (mut quotient, mut rest) = (Vec::new(), Vec::new());")
				.line("    for d in a {")
				.line("        rest.push(*d);")
				.line("        rest = trimmed(rest);")
				.line("        let mut times = 0;")
				.line("        while larger(&rest, b).is_ge() { rest = minus(&rest, b); times += 1; }")
				.line("        quotient.push(times);")
				.line("    }")
				.line("    (trimmed(quotient), rest)")
				.line("}")
				.line("/// Without its last digits")
				.line("fn rounded(digits: &[u8], drop: i32, mode: &str, negative: bool) -> Vec<u8> {")
				.line("    if drop <= 0 { return digits.to_vec(); }")
				.line("    let mut unit = vec![1];")
				.line("    unit.resize(drop as usize + 1, 0);")
				.line("    let (kept, rest) = divided(digits, &unit);")
				.line("    nearest(kept, &rest, &unit, mode, negative)")
				.line("}")
				.line("fn nearest(kept: Vec<u8>, rest: &[u8], unit: &[u8], mode: &str, negative: bool) -> Vec<u8> {")
				.line("    let half = larger(&plus(rest, rest), unit);")
				.line("    let up = !rest.is_empty() && match mode {")
				.line("        \"EVEN\" => half.is_gt() || half.is_eq() && kept.last().unwrap_or(&0) % 2 == 1,")
				.line("        \"AWAY\" => half.is_ge(),")
				.line("        \"UP\" => true,")
				.line("        \"FLOOR\" => negative,")
				.line("        \"CEILING\" => !negative,")
				.line("        _ => false,")
				.line("    };")
				.line("    if up { plus(&kept, &[1]) } else { kept }")
				.line("}");
		library.add("DECIMAL_ADD", "Decimal")
				.line("pub fn decimal_add(a: impl AsRef<str>, b: impl AsRef<str>) -> String {")
				.line("    let (a, b) = (Decimal::parse(a), Decimal::parse(b));")
				.line("    let scale = a.scale.max(b.scale);")
				.line("    let (x, y) = (shifted(&a.digits, scale - a.scale), shifted(&b.digits, scale - b.scale));")
				.line("    let (minus, digits) = if a.minus == b.minus { (a.minus, plus(&x, &y)) } else if larger(&x, &y).is_ge() { (a.minus, minus(&x, &y)) } else { (b.minus, minus(&y, &x)) };")
				.line("    Decimal { minus, digits, scale }.fitted().text()")
				.line("}");
		library.add("DECIMAL_SUBTRACT", "DECIMAL_ADD")
				.line("pub fn decimal_subtract(a: impl AsRef<str>, b: impl AsRef<str>) -> String {")
				.line("    let b = b.as_ref();")
				.line("    decimal_add(a, b.strip_prefix('-').map_or_else(|| format!(\"-{b}\"), str::to_string))")
				.line("}");
		library.add("DECIMAL_MULTIPLY", "Decimal")
				.line("pub fn decimal_multiply(a: impl AsRef<str>, b: impl AsRef<str>) -> String {")
				.line("    let (a, b) = (Decimal::parse(a), Decimal::parse(b));")
				.line("    let mut digits = Vec::new();")
				.line("    for d in &b.digits {")
				.line("        digits = shifted(&digits, 1);")
				.line("        for _ in 0..*d { digits = plus(&digits, &a.digits); }")
				.line("    }")
				.line("    // .NET keeps the decimals of a zero only when both numbers are short")
				.line("    let short = |d: &Decimal| larger(&d.digits, &[4, 2, 9, 4, 9, 6, 7, 2, 9, 6]).is_lt();")
				.line("    if short(&a) && short(&b) { if a.scale + b.scale > 47 { return \"0\".to_string(); } } else if digits.is_empty() { return \"0\".to_string(); }")
				.line("    Decimal { minus: a.minus != b.minus, digits, scale: a.scale + b.scale }.fitted().text()")
				.line("}");
		library.add("DECIMAL_DIVIDE", "Decimal")
				.line("pub fn decimal_divide(a: impl AsRef<str>, b: impl AsRef<str>) -> String {")
				.line("    let (a, b) = (Decimal::parse(a), Decimal::parse(b));")
				.line("    if b.digits.is_empty() { panic!(\"Attempted to divide by zero.\"); }")
				.line("    for scale in (0..=28).rev() {")
				.line("        let more = scale - a.scale + b.scale;")
				.line("        let (x, y) = (shifted(&a.digits, more.max(0)), shifted(&b.digits, (-more).max(0)));")
				.line("        let (kept, rest) = divided(&x, &y);")
				.line("        let digits = nearest(kept, &rest, &y, \"EVEN\", false);")
				.line("        if !fits(&digits) { continue; }")
				.line("        if digits.is_empty() && !a.digits.is_empty() { return \"0\".to_string(); }")
				.line("        let mut q = Decimal { minus: a.minus != b.minus, digits, scale };")
				.line("        let least = if rest.is_empty() { (a.scale - b.scale).max(0) } else { 0 };")
				.line("        while q.scale > least && q.digits.last().unwrap_or(&0) == &0 { q.digits.pop(); q.scale -= 1; }")
				.line("        return q.text();")
				.line("    }")
				.line("    panic!(\"Value was either too large or too small for a Decimal.\")")
				.line("}");
		library.add("DECIMAL_REMAINDER", "Decimal")
				.line("pub fn decimal_remainder(a: impl AsRef<str>, b: impl AsRef<str>) -> String {")
				.line("    let (a, b) = (Decimal::parse(a), Decimal::parse(b));")
				.line("    if b.digits.is_empty() { panic!(\"Attempted to divide by zero.\"); }")
				.line("    let scale = a.scale.max(b.scale);")
				.line("    let (x, y) = (shifted(&a.digits, scale - a.scale), shifted(&b.digits, scale - b.scale));")
				.line("    if larger(&x, &y).is_lt() { return a.text(); }")
				.line("    let digits = divided(&x, &y).1;")
				.line("    Decimal { minus: a.minus, digits, scale }.text()")
				.line("}");
		library.add("DECIMAL_COMPARE", "Decimal")
				.line("pub fn decimal_compare(a: impl AsRef<str>, b: impl AsRef<str>) -> i32 {")
				.line("    let (a, b) = (Decimal::parse(a), Decimal::parse(b));")
				.line("    let scale = a.scale.max(b.scale);")
				.line("    let sign = |d: &Decimal| -> i32 { if d.digits.is_empty() { 0 } else if d.minus { -1 } else { 1 } };")
				.line("    if sign(&a) != sign(&b) { return (sign(&a) - sign(&b)).signum(); }")
				.line("    sign(&a) * larger(&shifted(&a.digits, scale - a.scale), &shifted(&b.digits, scale - b.scale)) as i32")
				.line("}");
		library.add("DECIMAL_ROUND", "Decimal")
				.line("pub fn decimal_round(a: impl AsRef<str>, decimals: i32, mode: impl AsRef<str>) -> String {")
				.line("    let a = Decimal::parse(a);")
				.line("    if a.scale <= decimals { return a.text(); }")
				.line("    Decimal { minus: a.minus, digits: rounded(&a.digits, a.scale - decimals, mode.as_ref(), a.minus), scale: decimals }.text()")
				.line("}");
		library.add("DECIMAL_FIXED", "Decimal")
				.line("pub fn decimal_fixed(a: impl AsRef<str>, decimals: i32) -> String {")
				.line("    let a = Decimal::parse(a);")
				.line("    let digits = if a.scale > decimals { rounded(&a.digits, a.scale - decimals, \"AWAY\", a.minus) } else { shifted(&a.digits, decimals - a.scale) };")
				.line("    Decimal { minus: a.minus, digits, scale: decimals }.text()")
				.line("}");
		library.add("DECIMAL_FROM_DOUBLE", "Decimal")
				.line("/// To 15 digits, in the steps .NET takes")
				.line("pub fn decimal_from_double(x: f64) -> String {")
				.line("    let exponent = (x.to_bits() >> 52 & 0x7ff) as i32 - 1022;")
				.line("    if exponent < -94 { return \"0\".to_string(); }")
				.line("    if exponent > 96 { panic!(\"Value was either too large or too small for a Decimal.\"); }")
				.line("    let ten = |n: i32| format!(\"1e{n}\").parse::<f64>().unwrap_or(f64::NAN);")
				.line("    let (mut number, mut scale) = (x.abs(), (14 - (exponent * 19728 >> 16)).min(28));")
				.line("    if scale >= 0 { number *= ten(scale); } else if scale != -1 || number >= 1e15 { number /= ten(-scale); } else { scale = 0; }")
				.line("    if number < 1e14 && scale < 28 { number *= 10.0; scale += 1; }")
				.line("    let mut whole = number as u64;")
				.line("    let rest = number - whole as f64;")
				.line("    if rest > 0.5 || rest == 0.5 && whole % 2 == 1 { whole += 1; }")
				.line("    if whole == 0 { return \"0\".to_string(); }")
				.line("    while scale > 0 && whole % 10 == 0 { whole /= 10; scale -= 1; }")
				.line("    let mut d = Decimal::parse(whole.to_string());")
				.line("    if scale < 0 { d.digits = shifted(&d.digits, -scale); } else { d.scale = scale; }")
				.line("    d.minus = x < 0.0;")
				.line("    d.fitted().text()")
				.line("}");
		library.add("DECIMAL_TO_DOUBLE", "Decimal")
				.line("/// In the steps .NET takes, which are not always the nearest double")
				.line("pub fn decimal_to_double(a: impl AsRef<str>) -> f64 {")
				.line("    let a = Decimal::parse(a);")
				.line("    let whole = a.digits.iter().fold(0u128, |n, d| n * 10 + *d as u128);")
				.line("    let number = (whole as u64 as f64 + (whole >> 64) as f64 * 18446744073709551616.0) / format!(\"1e{}\", a.scale).parse::<f64>().unwrap_or(f64::NAN);")
				.line("    if a.minus { -number } else { number }")
				.line("}");
		library.add("CLOCK_SECONDS")
				.line("pub fn clock_seconds() -> f64 { std::time::SystemTime::now().duration_since(std::time::UNIX_EPOCH).map_or(0.0, |t| t.as_secs_f64()) }");
		return library;
	}
}
