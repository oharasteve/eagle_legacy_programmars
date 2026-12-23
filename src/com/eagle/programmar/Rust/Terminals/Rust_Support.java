// Copyright Eagle Legacy Modernization, 2010-date
// Rust for the everyday operations a generated program needs (Dec 2026)

package com.eagle.programmar.Rust.Terminals;

import com.eagle.programmar.Generate.SupportLibrary;

/** Each part is written into a generated program only when the program uses it; see SupportLibrary. */
public final class Rust_Support
{
	private Rust_Support() { }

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
				.line("impl<T: Clone> List<T> {")
				.line("    pub fn sort_by_order<N: Order>(&self, order: impl Fn(T, T) -> N) { let mut v = self.0.borrow().clone(); v.sort_by(|a, b| order(a.clone(), b.clone()).order()); *self.0.borrow_mut() = v; }")
				.line("    pub fn sort_by_key<K: PartialOrd>(&self, key: impl Fn(T) -> K, descending: bool) {")
				.line("        let mut v: Vec<(K, T)> = self.0.borrow().iter().map(|x| (key(x.clone()), x.clone())).collect();")
				.line("        v.sort_by(|a, b| { let o = a.0.partial_cmp(&b.0).unwrap_or(std::cmp::Ordering::Equal); if descending { o.reverse() } else { o } });")
				.line("        *self.0.borrow_mut() = v.into_iter().map(|(_, x)| x).collect();")
				.line("    }")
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
		return library;
	}
}
