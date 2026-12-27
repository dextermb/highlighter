package com.dextermb.highlighter;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import static org.junit.Assert.assertEquals;
import org.junit.Test;

public class HubRulesTest
{
	private static final List<String> INPUT_CLASSES = Arrays.asList("java.awt.Robot", "KeyboardFocusManager", "dispatchEvent(",
		"getSystemEventQueue");

	@Test
	public void noSourceFileNamesAClassThatTheHubReviewerTakesAsInputAutomation() throws IOException
	{
		List<String> found = new ArrayList<>();
		List<Path> files;
		try (Stream<Path> walk = Files.walk(Paths.get("src/main/java")))
		{
			files = walk.filter(path -> path.toString().endsWith(".java")).collect(Collectors.toList());
		}
		for (Path file : files)
		{
			String source = new String(Files.readAllBytes(file), StandardCharsets.UTF_8);
			for (String name : INPUT_CLASSES)
			{
				if (source.contains(name))
				{
					found.add(file.getFileName() + ": " + name);
				}
			}
		}
		assertEquals(new ArrayList<String>(), found);
	}
}
