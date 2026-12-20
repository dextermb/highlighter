package com.dextermb.highlighter.filter;

import com.google.gson.Gson;
import java.awt.Color;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import org.junit.Test;

public class FilterEngineTest
{
	private static final String RUNES = "{"
		+ "\"format\": 1, \"name\": \"Runes\", \"flow\": \"pass\", \"stateScope\": \"logout\","
		+ "\"nodes\": ["
		+ "  {\"id\": \"name\",  \"type\": \"item.name\"},"
		+ "  {\"id\": \"match\", \"type\": \"text.wildcard\", \"pattern\": \"*rune*\"},"
		+ "  {\"id\": \"style\", \"type\": \"style.textColour\", \"colour\": \"#FF00FF\"}"
		+ "],"
		+ "\"connections\": ["
		+ "  {\"from\": \"name.out\",  \"to\": \"match.text\"},"
		+ "  {\"from\": \"match.out\", \"to\": \"style.when\"}"
		+ "]}";

	private static final String BIG_RUNE_STACKS = "{"
		+ "\"format\": 1, \"name\": \"Big rune stacks\", \"flow\": \"pass\", \"stateScope\": \"logout\","
		+ "\"nodes\": ["
		+ "  {\"id\": \"name\",  \"type\": \"item.name\"},"
		+ "  {\"id\": \"match\", \"type\": \"text.wildcard\", \"pattern\": \"*rune*\"},"
		+ "  {\"id\": \"qty\",   \"type\": \"item.quantity\"},"
		+ "  {\"id\": \"min\",   \"type\": \"number\", \"value\": 100},"
		+ "  {\"id\": \"big\",   \"type\": \"compare.greater\"},"
		+ "  {\"id\": \"both\",  \"type\": \"logic.and\"},"
		+ "  {\"id\": \"style\", \"type\": \"style.textColour\", \"colour\": \"#FF00FF\"}"
		+ "],"
		+ "\"connections\": ["
		+ "  {\"from\": \"name.out\",  \"to\": \"match.text\"},"
		+ "  {\"from\": \"qty.out\",   \"to\": \"big.left\"},"
		+ "  {\"from\": \"min.out\",   \"to\": \"big.right\"},"
		+ "  {\"from\": \"match.out\", \"to\": \"both.a\"},"
		+ "  {\"from\": \"big.out\",   \"to\": \"both.b\"},"
		+ "  {\"from\": \"both.out\",  \"to\": \"style.when\"}"
		+ "]}";

	private final FilterLoader loader = new FilterLoader(new Gson());
	private final FilterEngine engine = new FilterEngine();

	private List<Filter> load(String json)
	{
		LoadResult result = loader.load(json);
		assertTrue("errors: " + result.getErrors(), result.getErrors().isEmpty());
		return Collections.singletonList(result.getFilter());
	}

	private Filter colourFilter(String flow, String pattern, String colour)
	{
		LoadResult result = loader.load("{"
			+ "\"format\": 1, \"name\": \"" + pattern + "\", \"flow\": \"" + flow + "\", \"stateScope\": \"logout\","
			+ "\"nodes\": ["
			+ "  {\"id\": \"name\",  \"type\": \"item.name\"},"
			+ "  {\"id\": \"match\", \"type\": \"text.wildcard\", \"pattern\": \"" + pattern + "\"},"
			+ "  {\"id\": \"style\", \"type\": \"style.textColour\", \"colour\": \"" + colour + "\"}"
			+ "],"
			+ "\"connections\": ["
			+ "  {\"from\": \"name.out\",  \"to\": \"match.text\"},"
			+ "  {\"from\": \"match.out\", \"to\": \"style.when\"}"
			+ "]}");
		assertTrue("errors: " + result.getErrors(), result.getErrors().isEmpty());
		return result.getFilter();
	}

	private Display styleEveryItem(String... styleNodes)
	{
		StringBuilder nodes = new StringBuilder();
		StringBuilder connections = new StringBuilder();
		for (int i = 0; i < styleNodes.length; i++)
		{
			nodes.append(", {\"id\": \"style-").append(i).append("\", ").append(styleNodes[i]).append("}");
			connections.append(", {\"from\": \"any.out\", \"to\": \"style-").append(i).append(".when\"}");
		}
		List<Filter> filters = load("{"
			+ "\"format\": 1, \"name\": \"Every item\", \"flow\": \"pass\", \"stateScope\": \"logout\","
			+ "\"nodes\": ["
			+ "  {\"id\": \"name\", \"type\": \"item.name\"},"
			+ "  {\"id\": \"any\",  \"type\": \"text.wildcard\", \"pattern\": \"*\"}"
			+ nodes
			+ "],"
			+ "\"connections\": ["
			+ "  {\"from\": \"name.out\", \"to\": \"any.text\"}"
			+ connections
			+ "]}");
		return engine.apply(filters, ItemValues.builder().name("Coins").quantity(1).build());
	}

	@Test
	public void aTextBackgroundNodeSetsTheBackgroundWithItsOpacity()
	{
		Display display = styleEveryItem("\"type\": \"style.textBackground\", \"colour\": \"#000000\", \"opacity\": 40");

		assertEquals(new Color(0x00, 0x00, 0x00, 102), display.getTextBackground());
	}

	@Test
	public void aBorderNodeSetsTheBorderColourAndWidth()
	{
		Display display = styleEveryItem("\"type\": \"style.border\", \"colour\": \"#00FF00\", \"width\": 2");

		assertEquals(new Border(new Color(0x00, 0xFF, 0x00), 2), display.getBorder());
	}

	@Test
	public void aGroundMarkerNodeSetsTheFillWithItsOpacityAndTheOutline()
	{
		Display display = styleEveryItem("\"type\": \"style.groundMarker\", "
			+ "\"fillColour\": \"#FF0000\", \"fillOpacity\": 20, \"outlineColour\": \"#FFFFFF\"");

		assertEquals(new GroundMarker(new Color(0xFF, 0x00, 0x00, 51), new Color(0xFF, 0xFF, 0xFF)), display.getGroundMarker());
	}

	@Test
	public void aLabelNodeSetsTheLabelText()
	{
		Display display = styleEveryItem("\"type\": \"style.label\", \"text\": \"clue\"");

		assertEquals("clue", display.getLabel());
	}

	@Test
	public void aHideLabelNodeSetsWhatToHide()
	{
		Display label = styleEveryItem("\"type\": \"style.hideLabel\", \"hide\": \"label\"");
		Display labelAndBeam = styleEveryItem("\"type\": \"style.hideLabel\", \"hide\": \"labelAndBeam\"");

		assertEquals(Hide.LABEL, label.getHide());
		assertEquals(Hide.LABEL_AND_BEAM, labelAndBeam.getHide());
	}

	@Test
	public void oneConditionThatFeedsManyStyleNodesSetsEachStyle()
	{
		Display display = styleEveryItem(
			"\"type\": \"style.textColour\", \"colour\": \"#FF00FF\"",
			"\"type\": \"style.border\", \"colour\": \"#00FF00\", \"width\": 1",
			"\"type\": \"style.label\", \"text\": \"clue\"");

		assertEquals(new Color(0xFF, 0x00, 0xFF), display.getTextColour());
		assertEquals(new Border(new Color(0x00, 0xFF, 0x00), 1), display.getBorder());
		assertEquals("clue", display.getLabel());
	}

	@Test(timeout = 2000)
	public void aRegexThatTakesTooMuchWorkGivesFalseAndAnErrorThatNamesTheNode()
	{
		StringBuilder as = new StringBuilder();
		for (int i = 0; i < 30; i++)
		{
			as.append('a');
		}
		as.append('!');
		List<Filter> filters = load("{"
			+ "\"format\": 1, \"name\": \"Slow\", \"flow\": \"pass\", \"stateScope\": \"logout\","
			+ "\"nodes\": ["
			+ "  {\"id\": \"name\",  \"type\": \"item.name\"},"
			+ "  {\"id\": \"slow\",  \"type\": \"text.regex\", \"pattern\": \"^(a|a)+\\\\1x\"},"
			+ "  {\"id\": \"style\", \"type\": \"style.textColour\", \"colour\": \"#FF00FF\"}"
			+ "],"
			+ "\"connections\": ["
			+ "  {\"from\": \"name.out\", \"to\": \"slow.text\"},"
			+ "  {\"from\": \"slow.out\", \"to\": \"style.when\"}"
			+ "]}");

		Display display = engine.apply(filters, ItemValues.builder().name(as.toString()).quantity(1).build());

		assertNull(display.getTextColour());
		String errors = String.join("\n", filters.get(0).getRuntimeErrors());
		assertTrue(errors, errors.contains("'slow'"));
	}

	@Test
	public void aLootBeamNodeSetsTheBeamColour()
	{
		Display display = styleEveryItem("\"type\": \"style.lootBeam\", \"colour\": \"#FFD700\"");

		assertEquals(new Color(0xFF, 0xD7, 0x00), display.getLootBeam());
	}

	@Test
	public void anIconNodeShowsTheItemImage()
	{
		Display display = styleEveryItem("\"type\": \"style.icon\"");

		assertTrue(display.isIcon());
	}

	@Test
	public void aSoundNodeSetsTheSoundToPlay()
	{
		Display display = styleEveryItem("\"type\": \"style.sound\", \"soundId\": 3925");

		assertEquals(Integer.valueOf(3925), display.getSound());
	}

	@Test
	public void aNotificationNodeSetsTheMessage()
	{
		Display display = styleEveryItem("\"type\": \"style.notification\", \"message\": \"A clue!\"");

		assertEquals("A clue!", display.getNotification());
	}

	@Test
	public void aMenuNodeMovesTheEntriesDown()
	{
		Display display = styleEveryItem("\"type\": \"menu.deprioritise\"");

		assertTrue(display.isDeprioritised());
	}

	@Test
	public void wildcardFilterColoursAnItemWhoseNameMatches()
	{
		Display display = engine.apply(load(RUNES), ItemValues.builder().name("Nature rune").quantity(10).build());

		assertEquals(new Color(0xFF, 0x00, 0xFF), display.getTextColour());
	}

	@Test
	public void wildcardFilterLeavesAnItemWhoseNameDoesNotMatch()
	{
		Display display = engine.apply(load(RUNES), ItemValues.builder().name("Bones").quantity(1).build());

		assertNull(display.getTextColour());
	}

	@Test
	public void quantityAndNameMustBothMatchToColourAStack()
	{
		List<Filter> filters = load(BIG_RUNE_STACKS);

		Display big = engine.apply(filters, ItemValues.builder().name("Nature rune").quantity(120).build());
		Display small = engine.apply(filters, ItemValues.builder().name("Nature rune").quantity(12).build());

		assertEquals(new Color(0xFF, 0x00, 0xFF), big.getTextColour());
		assertNull(small.getTextColour());
	}

	@Test
	public void aMatchingStopFilterKeepsTheFiltersBelowItFromRunning()
	{
		List<Filter> filters = Arrays.asList(colourFilter("stop", "*rune*", "#FFD700"), colourFilter("pass", "*", "#FF0000"));

		Display display = engine.apply(filters, ItemValues.builder().name("Nature rune").quantity(1).build());

		assertEquals(new Color(0xFF, 0xD7, 0x00), display.getTextColour());
	}

	@Test
	public void aStopFilterThatDoesNotMatchLetsTheFiltersBelowItRun()
	{
		List<Filter> filters = Arrays.asList(colourFilter("stop", "*rune*", "#FFD700"), colourFilter("pass", "*", "#FF0000"));

		Display display = engine.apply(filters, ItemValues.builder().name("Bones").quantity(1).build());

		assertEquals(new Color(0xFF, 0x00, 0x00), display.getTextColour());
	}

	@Test
	public void theLowerOfTwoMatchingPassFiltersSetsTheColour()
	{
		List<Filter> filters = Arrays.asList(colourFilter("pass", "*rune*", "#FFD700"), colourFilter("pass", "*", "#FF0000"));

		Display display = engine.apply(filters, ItemValues.builder().name("Nature rune").quantity(1).build());

		assertEquals(new Color(0xFF, 0x00, 0x00), display.getTextColour());
	}

	@Test
	public void theLaterOfTwoStyleNodesInOneGraphSetsTheColour()
	{
		List<Filter> filters = load("{"
			+ "\"format\": 1, \"name\": \"Two colours\", \"flow\": \"pass\", \"stateScope\": \"logout\","
			+ "\"nodes\": ["
			+ "  {\"id\": \"name\",     \"type\": \"item.name\"},"
			+ "  {\"id\": \"any\",      \"type\": \"text.wildcard\", \"pattern\": \"*\"},"
			+ "  {\"id\": \"colour\",   \"type\": \"style.textColour\", \"colour\": \"#FF00FF\"},"
			+ "  {\"id\": \"colour-2\", \"type\": \"style.textColour\", \"colour\": \"#00FFFF\"}"
			+ "],"
			+ "\"connections\": ["
			+ "  {\"from\": \"name.out\", \"to\": \"any.text\"},"
			+ "  {\"from\": \"any.out\",  \"to\": \"colour.when\"},"
			+ "  {\"from\": \"any.out\",  \"to\": \"colour-2.when\"}"
			+ "]}");

		Display display = engine.apply(filters, ItemValues.builder().name("Rune platebody").quantity(1).build());

		assertEquals(new Color(0x00, 0xFF, 0xFF), display.getTextColour());
	}
}
