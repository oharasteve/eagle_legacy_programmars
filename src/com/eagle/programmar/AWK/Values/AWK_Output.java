// Copyright Eagle Legacy Modernization LLC, 2010-date
// Added on the shane branch, Dec 2026: where print and printf write (print ... > "file").

package com.eagle.programmar.AWK.Values;

import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.PrintStream;
import java.io.UnsupportedEncodingException;
import java.util.HashMap;
import java.util.Map;
import java.util.WeakHashMap;

import com.eagle.interpret.EagleInterpreter;

// A file is truncated when a program first writes to it and stays open until the program ends,
// so later writes add to it, as in AWK.
public class AWK_Output
{
	private static WeakHashMap<EagleInterpreter, HashMap<String, PrintStream>> _files = new WeakHashMap<EagleInterpreter, HashMap<String, PrintStream>>();

	public static void write(EagleInterpreter interpreter, String target, String text)
	{
		if (target == null || target.equals("/dev/stdout") || target.equals("-"))
		{
			System.out.print(text);
			return;
		}
		if (target.equals("/dev/stderr"))
		{
			System.err.print(text);
			return;
		}
		HashMap<String, PrintStream> files = _files.get(interpreter);
		if (files == null)
		{
			files = new HashMap<String, PrintStream>();
			_files.put(interpreter, files);
		}
		PrintStream out = files.get(target);
		if (out == null)
		{
			try
			{
				out = new PrintStream(new FileOutputStream(target), false, "UTF-8");
			}
			catch (FileNotFoundException | UnsupportedEncodingException ex)
			{
				throw new RuntimeException("Cannot write to " + target, ex);
			}
			files.put(target, out);
		}
		out.print(text);
	}

	public static void closeAll(EagleInterpreter interpreter)
	{
		HashMap<String, PrintStream> files = _files.remove(interpreter);
		if (files == null) return;
		for (Map.Entry<String, PrintStream> entry : files.entrySet())
		{
			entry.getValue().close();
		}
	}
}
