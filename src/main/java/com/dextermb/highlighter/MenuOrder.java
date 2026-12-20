package com.dextermb.highlighter;

import java.util.Arrays;
import java.util.Comparator;
import java.util.function.Predicate;
import java.util.function.ToIntFunction;

final class MenuOrder
{
	private MenuOrder()
	{
	}

	static <E> E[] sortItemRuns(E[] entries, Predicate<E> isItem, ToIntFunction<E> priority)
	{
		E[] sorted = entries.clone();
		int start = 0;
		while (start < sorted.length)
		{
			if (!isItem.test(sorted[start]))
			{
				start++;
				continue;
			}
			int end = start;
			while (end < sorted.length && isItem.test(sorted[end]))
			{
				end++;
			}
			Arrays.sort(sorted, start, end, Comparator.comparingInt(priority));
			start = end;
		}
		return sorted;
	}
}
