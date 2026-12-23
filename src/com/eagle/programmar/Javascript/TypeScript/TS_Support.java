// Copyright Eagle Legacy Modernization, 2010-date
// TypeScript for the everyday operations a generated program needs (Dec 2026)

package com.eagle.programmar.Javascript.TypeScript;

import com.eagle.programmar.Generate.SupportLibrary;

/** Each part is written into a generated program only when the program uses it; see SupportLibrary. */
public final class TS_Support
{
	private TS_Support() { }

	public static SupportLibrary newLibrary()
	{
		SupportLibrary library = new SupportLibrary();
		library.add("TEXT_PART")
				.line("function textPart(text: string, first: number, limit: number): string { return limit <= first ? \"\" : text.slice(Math.max(first, 0), Math.max(limit, 0)); }");
		library.add("TEXT_CHAR_AT")
				.line("function textCharAt(text: string, index: number): string {")
				.line("  if (index < 0 || index >= text.length) throw new Error(\"no character \" + index + \" in a text\");")
				.line("  return text.charAt(index);")
				.line("}");
		library.add("TEXT_REPLACE_FIRST")
				.line("function textReplaceFirst(text: string, find: string, by: string): string {")
				.line("  const at = text.indexOf(find);")
				.line("  return at < 0 ? text : text.slice(0, at) + by + text.slice(at + find.length);")
				.line("}");
		library.add("TEXT_FROM_CHAR_CODE")
				.line("function textFromCharCode(code: number): string { return String.fromCodePoint(code); }");
		library.add("TEXT_COMPARE")
				.line("function textCompare(a: string, b: string): number { return a < b ? -1 : a > b ? 1 : 0; }");
		library.add("TEXT_TO_INTEGER")
				.line("function textToInteger(text: string): number | null { return /^[+-]?\\d+$/.test(text.trim()) ? Number(text) : null; }");
		library.add("TEXT_TO_DOUBLE")
				.line("function textToDouble(text: string): number | null { return /^[+-]?(\\d+\\.?\\d*|\\.\\d+)([eE][+-]?\\d+)?$/.test(text.trim()) ? Number(text) : null; }");
		library.add("DoubleText")
				.line("// The shortest digits that give the number back, with a power of ten outside low..high")
				.line("function doubleText(value: number, low: number, high: number, whole: string, power: (digits: string, exponent: number) => string): string {")
				.line("  const [digits, exponent] = Math.abs(value).toExponential().split(\"e\");")
				.line("  const e = Number(exponent);")
				.line("  const sign = value < 0 || Object.is(value, -0) ? \"-\" : \"\";")
				.line("  if (value !== 0 && (e < low || e >= high)) return sign + power(digits, e);")
				.line("  const all = digits.replace(\".\", \"\");")
				.line("  let plain: string;")
				.line("  if (e < 0) plain = \"0.\" + \"0\".repeat(-e - 1) + all;")
				.line("  else if (all.length <= e + 1) plain = all + \"0\".repeat(e + 1 - all.length);")
				.line("  else plain = all.slice(0, e + 1) + \".\" + all.slice(e + 1);")
				.line("  return sign + plain + (plain.includes(\".\") ? \"\" : whole);")
				.line("}");
		library.add("DOUBLE_TEXT_PYTHON", "DoubleText")
				.line("function doubleTextPython(value: number): string {")
				.line("  if (Number.isNaN(value)) return \"nan\";")
				.line("  if (!Number.isFinite(value)) return value > 0 ? \"inf\" : \"-inf\";")
				.line("  return doubleText(value, -4, 16, \".0\", (digits, e) => digits + \"e\" + (e < 0 ? \"-\" : \"+\") + String(Math.abs(e)).padStart(2, \"0\"));")
				.line("}");
		library.add("DOUBLE_TEXT_JAVA", "DoubleText")
				.line("function doubleTextJava(value: number): string {")
				.line("  if (!Number.isFinite(value)) return String(value);")
				.line("  return doubleText(value, -3, 7, \".0\", (digits, e) => digits + (digits.includes(\".\") ? \"\" : \".0\") + \"E\" + e);")
				.line("}");
		library.add("DOUBLE_TEXT_CSHARP", "DoubleText")
				.line("function doubleTextCsharp(value: number): string {")
				.line("  if (Number.isNaN(value)) return \"NaN\";")
				.line("  if (!Number.isFinite(value)) return value > 0 ? \"∞\" : \"-∞\";")
				.line("  return doubleText(value, -4, 17, \"\", (digits, e) => digits + \"E\" + (e < 0 ? \"-\" : \"+\") + String(Math.abs(e)).padStart(2, \"0\"));")
				.line("}");
		library.add("RoundText")
				.line("// Digits with a point, cut to so many decimals; a half goes up, or to an even digit when it is exact")
				.line("function roundText(digits: string, decimals: number, even: boolean): string {")
				.line("  const [whole, part = \"\"] = digits.split(\".\");")
				.line("  const kept = (whole + part.slice(0, decimals).padEnd(decimals, \"0\")).split(\"\").map(Number);")
				.line("  const rest = part.slice(decimals);")
				.line("  const half = /^50*$/.test(rest);")
				.line("  if (rest >= \"5\" && !(even && half && kept[kept.length - 1] % 2 === 0)) {")
				.line("    let at = kept.length - 1;")
				.line("    while (at >= 0 && kept[at] === 9) kept[at--] = 0;")
				.line("    if (at < 0) kept.unshift(1); else kept[at]++;")
				.line("  }")
				.line("  const text = kept.join(\"\");")
				.line("  return decimals === 0 ? text : text.slice(0, -decimals) + \".\" + text.slice(-decimals);")
				.line("}")
				.line("function fixed(value: number, digits: string, decimals: number, even: boolean): string {")
				.line("  return (value < 0 || Object.is(value, -0) ? \"-\" : \"\") + roundText(digits, decimals, even);")
				.line("}");
		library.add("FIXED_HALF_EVEN", "RoundText")
				.line("function fixedHalfEven(value: number, decimals: number): string {")
				.line("  if (!Number.isFinite(value)) return Number.isNaN(value) ? \"nan\" : value > 0 ? \"inf\" : \"-inf\";")
				.line("  if (Math.abs(value) >= 1e21) throw new Error(\"no fixed decimals for \" + value);")
				.line("  return fixed(value, Math.abs(value).toFixed(Math.min(decimals + 60, 100)), decimals, true);")
				.line("}");
		library.add("FIXED_HALF_UP")
				.line("function fixedHalfUp(value: number, decimals: number): string { return value.toFixed(decimals); }");
		library.add("FIXED_HALF_UP_DECIMAL", "RoundText", "DoubleText")
				.line("function fixedHalfUpDecimal(value: number, decimals: number): string {")
				.line("  if (!Number.isFinite(value)) return String(value);")
				.line("  return fixed(value, doubleText(Math.abs(value), -400, 400, \"\", (digits) => digits), decimals, false);")
				.line("}");
		library.add("GROUP_THOUSANDS")
				.line("function groupThousands(text: string): string { return text.replace(/\\d+/, (digits) => digits.replace(/\\B(?=(\\d{3})+$)/g, \",\")); }");
		library.add("ROUND_HALF_UP")
				.line("function roundHalfUp(value: number): number { const below = Math.floor(value); return value - below >= 0.5 ? below + 1 : below; }");
		library.add("ROUND_HALF_EVEN")
				.line("function roundHalfEven(value: number): number {")
				.line("  const below = Math.floor(value);")
				.line("  const rest = value - below;")
				.line("  return rest > 0.5 || (rest === 0.5 && below % 2 !== 0) ? below + 1 : below;")
				.line("}");
		library.add("FLOOR_REMAINDER")
				.line("function floorRemainder(a: number, b: number): number { const r = a % b; return r !== 0 && r < 0 !== b < 0 ? r + b : r + 0; }");
		library.add("Whole")
				.line("// JavaScript has a zero with a minus sign; whole numbers elsewhere do not")
				.line("function whole(value: number): number { return value + 0; }");
		library.add("LIST_REPEAT")
				.line("function listRepeat<T>(list: T[], times: number): T[] {")
				.line("  const all: T[] = [];")
				.line("  for (let i = 0; i < times; i++) all.push(...list);")
				.line("  return all;")
				.line("}");
		library.add("LIST_SAME")
				.line("function listSame(a: unknown, b: unknown): boolean {")
				.line("  if (Array.isArray(a) && Array.isArray(b)) return a.length === b.length && a.every((x, i) => listSame(x, b[i]));")
				.line("  return a === b;")
				.line("}");
		library.add("LIST_ADD_ALL")
				.line("function listAddAll<T>(list: T[], more: T[]): void { for (const item of Array.from(more)) list.push(item); }");
		library.add("CompareKeys")
				.line("// Numbers, strings and tuples of them, in ascending order")
				.line("function compareKeys(a: any, b: any): number {")
				.line("  if (Array.isArray(a)) {")
				.line("    for (let i = 0; i < Math.min(a.length, b.length); i++) {")
				.line("      const order = compareKeys(a[i], b[i]);")
				.line("      if (order !== 0) return order;")
				.line("    }")
				.line("    return a.length - b.length;")
				.line("  }")
				.line("  return a < b ? -1 : a > b ? 1 : 0;")
				.line("}");
		library.add("SortByKey", "CompareKeys")
				.line("function sortByKey<T>(list: T[], key: (item: T) => unknown, descending: boolean): void {")
				.line("  const keyed = list.map((item) => ({ key: key(item), item }));")
				.line("  keyed.sort((a, b) => descending ? compareKeys(b.key, a.key) : compareKeys(a.key, b.key));")
				.line("  keyed.forEach((one, i) => { list[i] = one.item; });")
				.line("}");
		library.add("JavaOrder")
				.line("// The order Java's HashMap keeps its keys in, for a table that has only grown")
				.line("function javaHash(key: unknown): number {")
				.line("  if (typeof key === \"boolean\") return key ? 1231 : 1237;")
				.line("  if (typeof key === \"number\") return key === (key | 0) ? key | 0 : Number(BigInt.asIntN(32, BigInt(key) ^ (BigInt.asUintN(64, BigInt(key)) >> 32n)));")
				.line("  let hash = 0;")
				.line("  for (let i = 0; i < (key as string).length; i++) hash = (Math.imul(hash, 31) + (key as string).charCodeAt(i)) | 0;")
				.line("  return hash;")
				.line("}")
				.line("function javaEntries<K, V>(map: Map<K, V>): [K, V][] {")
				.line("  let table = 16;")
				.line("  while (map.size > table * 3 / 4) table *= 2;")
				.line("  const place = (key: K) => { const hash = javaHash(key); return (hash ^ (hash >>> 16)) & (table - 1); };")
				.line("  return Array.from(map.entries()).sort((a, b) => place(a[0]) - place(b[0]));")
				.line("}");
		library.add("SortedEntries", "CompareKeys")
				.line("function sortedEntries<K, V>(map: Map<K, V>): [K, V][] { return Array.from(map.entries()).sort((a, b) => compareKeys(a[0], b[0])); }");
		library.add("Thrown")
				.line("class Thrown extends Error {")
				.line("  kind: string;")
				.line("  object: unknown;")
				.line("  constructor(kind: string, message: string, object: unknown = null) { super(message); this.kind = kind; this.object = object; }")
				.line("}");
		library.add("Evaluate")
				.line("// Statements, then a value, where an expression stands")
				.line("function evaluate<T>(body: () => T): T { return body(); }");
		return library;
	}
}
