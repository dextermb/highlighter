package com.dextermb.highlighter.filter;

final class LimitedText implements CharSequence
{
	static final int WORK_LIMIT = 100_000;

	static final class TooMuchWork extends RuntimeException
	{
		TooMuchWork()
		{
			super(null, null, false, false);
		}
	}

	private final String text;
	private final int start;
	private final int end;
	private final int[] work;

	LimitedText(String text)
	{
		this(text, 0, text.length(), new int[1]);
	}

	private LimitedText(String text, int start, int end, int[] work)
	{
		this.text = text;
		this.start = start;
		this.end = end;
		this.work = work;
	}

	@Override
	public int length()
	{
		return end - start;
	}

	@Override
	public char charAt(int index)
	{
		if (++work[0] > WORK_LIMIT)
		{
			throw new TooMuchWork();
		}
		return text.charAt(start + index);
	}

	@Override
	public CharSequence subSequence(int from, int to)
	{
		return new LimitedText(text, start + from, start + to, work);
	}

	@Override
	public String toString()
	{
		return text.substring(start, end);
	}
}
