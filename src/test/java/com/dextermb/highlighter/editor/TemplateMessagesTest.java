package com.dextermb.highlighter.editor;

import com.dextermb.highlighter.library.Published;
import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import static org.junit.Assert.assertEquals;
import org.junit.Test;

public class TemplateMessagesTest
{
	@Test
	public void theConfirmCountsTheInstancesAndTheFilters()
	{
		assertEquals("Save 'Worth' and update 3 instances in 2 filters?", TemplateMessages.confirm("Worth", 3, 2));
		assertEquals("Save 'Worth' and update 1 instance in 1 filter?", TemplateMessages.confirm("Worth", 1, 1));
	}

	@Test
	public void theResultNamesTheUpdatedTheSkippedAndTheRefusedFilters()
	{
		Map<String, String> filters = new LinkedHashMap<>();
		filters.put("one.json", "{}");
		filters.put("two.json", "{}");

		assertEquals("Saved as version 4. Updated 2 filters.",
			TemplateMessages.published(new Published("{\"version\":4}", filters, Collections.emptyList()), Collections.emptySet()));
		assertEquals("Saved as version 2. Updated no filter. Not updated, because it has unsaved changes: rares.json. "
				+ "Not updated, because it does not load: broken.json.",
			TemplateMessages.published(new Published("{\"version\":2}", new LinkedHashMap<>(), Arrays.asList("broken.json")),
				Collections.singleton("rares.json")));
	}

	@Test
	public void theDeleteQuestionSaysWhatHappensToTheInstances()
	{
		assertEquals("Delete the template 'Worth'? The instances in 2 filters become plain nodes. You cannot undo this.",
			TemplateMessages.delete("Worth", 2));
		assertEquals("Delete the template 'Worth'? No filter uses it. You cannot undo this.", TemplateMessages.delete("Worth", 0));
	}
}
