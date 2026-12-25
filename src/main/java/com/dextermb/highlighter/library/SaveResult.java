package com.dextermb.highlighter.library;

import java.util.List;

public final class SaveResult
{
	private final boolean written;
	private final String failure;
	private final List<String> loadErrors;

	private SaveResult(boolean written, String failure, List<String> loadErrors)
	{
		this.written = written;
		this.failure = failure;
		this.loadErrors = loadErrors;
	}

	public static SaveResult written(List<String> loadErrors)
	{
		return new SaveResult(true, null, loadErrors);
	}

	public static SaveResult failed(String reason)
	{
		return new SaveResult(false, reason, null);
	}

	public String savedJson(String previous, String attempted)
	{
		return written ? attempted : previous;
	}

	public String message()
	{
		if (written)
		{
			if (loadErrors.isEmpty())
			{
				return null;
			}
			return "Saved, but the filter does not load: " + String.join(" | ", loadErrors);
		}
		return "Not saved. The file cannot be written: " + failure + ". Your changes are still in the editor.";
	}
}
