// Copyright Eagle Legacy Modernization, 2010-date
// Rust the generator writes as it stands (Dec 2026)

package com.eagle.programmar.Rust.Terminals;

import com.eagle.parsers.EagleFileReader;
import com.eagle.tokens.TerminalToken;

/**
 * Text for the parts of a generated program that are not a translation of anything: the support
 * types, a class family's struct, the choice between overridden methods. Never parsed.
 */
public class Rust_GeneratedText extends TerminalToken
{
	public Rust_GeneratedText()
	{
		this("");
	}

	public Rust_GeneratedText(String text)
	{
		setValue(text);
		setPresent(true);
	}

	private String _text = "";

	@Override
	public void setValue(String text)
	{
		_text = text;
	}

	@Override
	public String toString()
	{
		return _text;
	}

	@Override
	public String showString()
	{
		return _text;
	}

	@Override
	public DisplayStyle getDisplayStyle()
	{
		return DisplayStyle.KEYWORD;
	}

	@Override
	public boolean parse(EagleFileReader lines)
	{
		return false;
	}

	@Override
	public String description()
	{
		return "text written by the Rust_Generator";
	}

	/** The types a program with lists, dictionaries, objects or exceptions stands on */
	public static final String SUPPORT = "\nmod support\n{\n#![allow(dead_code)]\n"
			+ "use std::cell::RefCell;\n"
			+ "use std::collections::{BTreeMap, HashMap};\n"
			+ "use std::hash::Hash;\n"
			+ "use std::rc::Rc;\n"
			+ "\n"
			+ "/// An exception: the source's own name for it, and its message.\n"
			+ "#[derive(Clone)]\n"
			+ "pub struct Thrown { pub kind: String, pub message: String, object: Option<Rc<dyn std::any::Any>> }\n"
			+ "impl Thrown {\n"
			+ "    pub fn new(kind: &str, message: String) -> Thrown { Thrown { kind: kind.to_string(), message, object: None } }\n"
			+ "    pub fn with<T: 'static>(kind: &str, message: String, object: T) -> Thrown { Thrown { kind: kind.to_string(), message, object: Some(Rc::new(object)) } }\n"
			+ "    pub fn object<T: Clone + 'static>(&self) -> T { self.object.as_ref().and_then(|o| o.downcast_ref::<T>()).expect(\"an exception without its object\").clone() }\n"
			+ "}\n"
			+ "\n"
			+ "/// A field of a shared object; reading one before it is set stops the program.\n"
			+ "pub struct Field<T>(RefCell<Option<T>>);\n"
			+ "impl<T> Default for Field<T> { fn default() -> Self { Field(RefCell::new(None)) } }\n"
			+ "impl<T: Clone> Field<T> {\n"
			+ "    pub fn get(&self) -> T { self.0.borrow().clone().expect(\"field read before it was set\") }\n"
			+ "    pub fn set(&self, value: T) { *self.0.borrow_mut() = Some(value); }\n"
			+ "}\n"
			+ "\n"
			+ "/// A list that can have several names, as in the source language.\n"
			+ "pub struct List<T>(Rc<RefCell<Vec<T>>>);\n"
			+ "impl<T> Clone for List<T> { fn clone(&self) -> Self { List(self.0.clone()) } }\n"
			+ "impl<T: PartialEq> PartialEq for List<T> { fn eq(&self, other: &Self) -> bool { Rc::ptr_eq(&self.0, &other.0) || *self.0.borrow() == *other.0.borrow() } }\n"
			+ "impl<T: Clone> List<T> {\n"
			+ "    pub fn of(values: Vec<T>) -> Self { List(Rc::new(RefCell::new(values))) }\n"
			+ "    pub fn len(&self) -> i32 { self.0.borrow().len() as i32 }\n"
			+ "    pub fn get(&self, index: i32) -> T { self.0.borrow()[index as usize].clone() }\n"
			+ "    pub fn set(&self, index: i32, value: T) { self.0.borrow_mut()[index as usize] = value; }\n"
			+ "    pub fn push(&self, value: T) { self.0.borrow_mut().push(value); }\n"
			+ "    pub fn remove(&self, index: i32) -> T { self.0.borrow_mut().remove(index as usize) }\n"
			+ "    pub fn slice(&self, first: i32, limit: i32) -> Self { List::of(self.0.borrow()[first as usize..limit as usize].to_vec()) }\n"
			+ "    pub fn reversed(&self) -> Self { List::of(self.0.borrow().iter().rev().cloned().collect()) }\n"
			+ "    pub fn iter(&self) -> ListIter<T> { ListIter { list: self.clone(), next: 0 } }\n"
			+ "}\n"
			+ "impl<T: Clone + PartialEq> List<T> { pub fn contains(&self, value: T) -> bool { self.0.borrow().contains(&value) } }\n"
			+ "impl<T: Clone + PartialOrd> List<T> {\n"
			+ "    pub fn sorted(&self) -> Self { let mut v = self.0.borrow().clone(); v.sort_by(|a, b| a.partial_cmp(b).unwrap()); List::of(v) }\n"
			+ "}\n"
			+ "impl List<String> { pub fn join(&self, separator: &str) -> String { self.0.borrow().join(separator) } }\n"
			+ "/// Walks a list that may grow while it is walked.\n"
			+ "pub struct ListIter<T> { list: List<T>, next: usize }\n"
			+ "impl<T: Clone> Iterator for ListIter<T> {\n"
			+ "    type Item = T;\n"
			+ "    fn next(&mut self) -> Option<T> { let item = self.list.0.borrow().get(self.next).cloned(); self.next += 1; item }\n"
			+ "}\n"
			+ "\n"
			+ "/// A dictionary that can have several names and keeps the order its keys were added in.\n"
			+ "pub struct Map<K, V>(Rc<RefCell<(Vec<K>, HashMap<K, V>)>>);\n"
			+ "impl<K, V> Clone for Map<K, V> { fn clone(&self) -> Self { Map(self.0.clone()) } }\n"
			+ "impl<K: Clone + Eq + Hash, V: Clone> Map<K, V> {\n"
			+ "    pub fn new() -> Self { Map(Rc::new(RefCell::new((Vec::new(), HashMap::new())))) }\n"
			+ "    pub fn len(&self) -> i32 { self.0.borrow().0.len() as i32 }\n"
			+ "    pub fn get(&self, key: K) -> Option<V> { self.0.borrow().1.get(&key).cloned() }\n"
			+ "    pub fn contains(&self, key: K) -> bool { self.0.borrow().1.contains_key(&key) }\n"
			+ "    pub fn insert(&self, key: K, value: V) { let m = &mut *self.0.borrow_mut(); if m.1.insert(key.clone(), value).is_none() { m.0.push(key); } }\n"
			+ "    pub fn remove(&self, key: K) { let m = &mut *self.0.borrow_mut(); if m.1.remove(&key).is_some() { m.0.retain(|k| *k != key); } }\n"
			+ "    pub fn keys(&self) -> List<K> { List::of(self.0.borrow().0.clone()) }\n"
			+ "    pub fn values(&self) -> List<V> { let m = self.0.borrow(); List::of(m.0.iter().map(|k| m.1[k].clone()).collect()) }\n"
			+ "    pub fn entries(&self) -> Vec<(K, V)> { let m = self.0.borrow(); m.0.iter().map(|k| (k.clone(), m.1[k].clone())).collect() }\n"
			+ "}\n"
			+ "/// A dictionary that can have several names and is walked in the order of its keys.\n"
			+ "pub struct SortedMap<K, V>(Rc<RefCell<BTreeMap<K, V>>>);\n"
			+ "impl<K, V> Clone for SortedMap<K, V> { fn clone(&self) -> Self { SortedMap(self.0.clone()) } }\n"
			+ "impl<K: Clone + Ord, V: Clone> SortedMap<K, V> {\n"
			+ "    pub fn new() -> Self { SortedMap(Rc::new(RefCell::new(BTreeMap::new()))) }\n"
			+ "    pub fn len(&self) -> i32 { self.0.borrow().len() as i32 }\n"
			+ "    pub fn get(&self, key: K) -> Option<V> { self.0.borrow().get(&key).cloned() }\n"
			+ "    pub fn contains(&self, key: K) -> bool { self.0.borrow().contains_key(&key) }\n"
			+ "    pub fn insert(&self, key: K, value: V) { self.0.borrow_mut().insert(key, value); }\n"
			+ "    pub fn remove(&self, key: K) { self.0.borrow_mut().remove(&key); }\n"
			+ "    pub fn keys(&self) -> List<K> { List::of(self.0.borrow().keys().cloned().collect()) }\n"
			+ "    pub fn values(&self) -> List<V> { List::of(self.0.borrow().values().cloned().collect()) }\n"
			+ "    pub fn entries(&self) -> Vec<(K, V)> { self.0.borrow().iter().map(|(k, v)| (k.clone(), v.clone())).collect() }\n"
			+ "}\n"
			+ "pub fn split_of(text: String, separator: String) -> List<String> { List::of(text.split(separator.as_str()).map(|s| s.to_string()).collect()) }\n"
			+ "pub fn words_of(text: String) -> List<String> { List::of(text.split_whitespace().map(|s| s.to_string()).collect()) }\n"
			+ "/*PARTS*/}\n#[allow(unused_imports)]\nuse support::*;\n#[allow(unused_imports)]\nuse std::rc::Rc;\n";
}
