package com.dextermb.highlighter.filter;

import com.google.gson.Gson;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import org.junit.Test;

public class StateCodecTest
{
	private final StateCodec codec = new StateCodec(new Gson());

	@Test
	public void aStateReadsBackWithTheSameCountersAndVariables()
	{
		FilterState state = new FilterState();
		state.addToCounter("seen");
		state.addToCounter("seen");
		state.setVariable("last", 5_000_000_000L);

		FilterState read = codec.read(codec.write(state));

		assertEquals(2, read.counter("seen"));
		assertEquals(Long.valueOf(5_000_000_000L), read.variable("last"));
		assertNull(read.variable("seen"));
	}

	@Test
	public void aBadOrEmptyFileReadsAsAnEmptyState()
	{
		for (String bad : new String[]{"", "{\"format\": 1, \"counters\": [", "{\"format\": 1}", "[]", "{\"counters\": {\"seen\": \"many\"}}"})
		{
			FilterState read = codec.read(bad);

			assertEquals(bad, 0, read.counter("seen"));
			assertNull(bad, read.variable("last"));
		}
	}
}
