package com.dextermb.highlighter.filter;

import com.google.gson.Gson;
import java.util.Collections;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import org.junit.Test;

public class FilterLoaderTest
{
	private final FilterLoader loader = new FilterLoader(new Gson());

	@Test
	public void aFileThatIsNotJsonGivesAnErrorAndNoFilter()
	{
		LoadResult result = loader.load("{\"format\": 1, \"nodes\": [");

		assertEquals(1, result.getErrors().size());
		String error = result.getErrors().get(0);
		assertTrue(error, error.contains("JSON"));
		assertNull(result.getFilter());
	}

	@Test
	public void anEmptyFileGivesAnErrorAndNoFilter()
	{
		LoadResult result = loader.load("");

		assertEquals(1, result.getErrors().size());
		String error = result.getErrors().get(0);
		assertTrue(error, error.contains("empty"));
		assertNull(result.getFilter());
	}

	@Test
	public void aFileWhoseTopLevelIsAListGivesAnErrorAndNoFilter()
	{
		LoadResult result = loader.load("[]");

		assertEquals(1, result.getErrors().size());
		String error = result.getErrors().get(0);
		assertTrue(error, error.contains("object"));
		assertNull(result.getFilter());
	}

	@Test
	public void aFileWithNoFlowScopeNodesOrConnectionsGivesAnErrorForEachField()
	{
		LoadResult result = loader.load("{\"format\": 1, \"name\": \"Empty\"}");

		assertEquals(4, result.getErrors().size());
		String errors = String.join("\n", result.getErrors());
		assertTrue(errors, errors.contains("'stateScope'"));
		assertTrue(errors, errors.contains("'flow'"));
		assertTrue(errors, errors.contains("'nodes'"));
		assertTrue(errors, errors.contains("'connections'"));
	}

	@Test
	public void aWireWithNoEndGivesAnErrorThatNamesTheMissingEnd()
	{
		LoadResult result = loader.load("{"
			+ "\"format\": 1, \"name\": \"Loose wires\", \"flow\": \"pass\", \"stateScope\": \"logout\","
			+ "\"nodes\": ["
			+ "  {\"id\": \"name\",  \"type\": \"item.name\"},"
			+ "  {\"id\": \"match\", \"type\": \"text.wildcard\", \"pattern\": \"*\"}"
			+ "],"
			+ "\"connections\": ["
			+ "  {\"from\": \"name.out\"},"
			+ "  {\"to\": \"match.text\"}"
			+ "]}");

		assertEquals(2, result.getErrors().size());
		String noTo = result.getErrors().get(0);
		assertTrue(noTo, noTo.contains("name.out"));
		assertTrue(noTo, noTo.contains("'to'"));
		String noFrom = result.getErrors().get(1);
		assertTrue(noFrom, noFrom.contains("match.text"));
		assertTrue(noFrom, noFrom.contains("'from'"));
	}

	@Test
	public void nodesAndConnectionsThatAreNotListsGiveAnErrorForEachField()
	{
		LoadResult result = loader.load("{"
			+ "\"format\": 1, \"name\": \"Not lists\", \"flow\": \"pass\", \"stateScope\": \"logout\","
			+ "\"nodes\": {}, \"connections\": \"none\"}");

		assertEquals(2, result.getErrors().size());
		String nodes = result.getErrors().get(0);
		assertTrue(nodes, nodes.contains("'nodes'"));
		assertTrue(nodes, nodes.contains("list"));
		String connections = result.getErrors().get(1);
		assertTrue(connections, connections.contains("'connections'"));
		assertTrue(connections, connections.contains("list"));
	}

	@Test
	public void entriesThatAreNotObjectsGiveAnErrorForEachEntry()
	{
		LoadResult result = loader.load("{"
			+ "\"format\": 1, \"name\": \"Not objects\", \"flow\": \"pass\", \"stateScope\": \"logout\","
			+ "\"nodes\": [5], \"connections\": [\"name.out\"]}");

		assertEquals(2, result.getErrors().size());
		String node = result.getErrors().get(0);
		assertTrue(node, node.contains("'nodes'"));
		assertTrue(node, node.contains("5"));
		String connection = result.getErrors().get(1);
		assertTrue(connection, connection.contains("'connections'"));
		assertTrue(connection, connection.contains("name.out"));
	}

	@Test
	public void anIdOrAFlowThatIsNotTextGivesAnErrorForEachField()
	{
		LoadResult result = loader.load("{"
			+ "\"format\": 1, \"name\": \"Not text\", \"flow\": [], \"stateScope\": \"logout\","
			+ "\"nodes\": [{\"id\": {}, \"type\": \"item.name\"}], \"connections\": []}");

		assertEquals(2, result.getErrors().size());
		String errors = String.join("\n", result.getErrors());
		assertTrue(errors, errors.contains("'id' that is not text"));
		assertTrue(errors, errors.contains("'flow' that is not text"));
	}

	@Test
	public void aNodeWithNoIdGivesAnErrorThatNamesItsType()
	{
		LoadResult result = loader.load("{"
			+ "\"format\": 1, \"name\": \"No id\", \"flow\": \"pass\", \"stateScope\": \"logout\","
			+ "\"nodes\": [{\"type\": \"item.quantity\"}],"
			+ "\"connections\": []}");

		assertEquals(1, result.getErrors().size());
		String error = result.getErrors().get(0);
		assertTrue(error, error.contains("item.quantity"));
		assertTrue(error, error.contains("'id'"));
	}

	@Test
	public void aNodeWithNoTypeGivesAnErrorThatNamesTheNode()
	{
		LoadResult result = loader.load("{"
			+ "\"format\": 1, \"name\": \"No type\", \"flow\": \"pass\", \"stateScope\": \"logout\","
			+ "\"nodes\": [{\"id\": \"mystery\"}],"
			+ "\"connections\": []}");

		assertEquals(1, result.getErrors().size());
		String error = result.getErrors().get(0);
		assertTrue(error, error.contains("mystery"));
		assertTrue(error, error.contains("type"));
	}

	@Test
	public void aWildcardNodeWithNoPatternGivesAnErrorThatNamesTheNodeAndTheField()
	{
		LoadResult result = loader.load("{"
			+ "\"format\": 1, \"name\": \"No pattern\", \"flow\": \"pass\", \"stateScope\": \"logout\","
			+ "\"nodes\": [{\"id\": \"match\", \"type\": \"text.wildcard\"}],"
			+ "\"connections\": []}");

		assertEquals(1, result.getErrors().size());
		String error = result.getErrors().get(0);
		assertTrue(error, error.contains("match"));
		assertTrue(error, error.contains("pattern"));
	}

	@Test
	public void aNumberWithNoValueAndAColourWithNoColourEachGiveAnError()
	{
		LoadResult result = loader.load("{"
			+ "\"format\": 1, \"name\": \"No settings\", \"flow\": \"pass\", \"stateScope\": \"logout\","
			+ "\"nodes\": ["
			+ "  {\"id\": \"min\",   \"type\": \"number\"},"
			+ "  {\"id\": \"style\", \"type\": \"style.textColour\"}"
			+ "],"
			+ "\"connections\": []}");

		assertEquals(2, result.getErrors().size());
		String number = result.getErrors().get(0);
		assertTrue(number, number.contains("min"));
		assertTrue(number, number.contains("value"));
		String colour = result.getErrors().get(1);
		assertTrue(colour, colour.contains("style"));
		assertTrue(colour, colour.contains("colour"));
	}

	@Test
	public void aColourThatIsNotAColourGivesAnErrorThatNamesTheNodeAndTheValue()
	{
		LoadResult result = loader.load("{"
			+ "\"format\": 1, \"name\": \"Bad colour\", \"flow\": \"pass\", \"stateScope\": \"logout\","
			+ "\"nodes\": [{\"id\": \"style\", \"type\": \"style.textColour\", \"colour\": \"pink\"}],"
			+ "\"connections\": []}");

		assertEquals(1, result.getErrors().size());
		String error = result.getErrors().get(0);
		assertTrue(error, error.contains("style"));
		assertTrue(error, error.contains("colour"));
		assertTrue(error, error.contains("pink"));
	}

	@Test
	public void aNumberValueThatIsNotANumberGivesAnErrorThatNamesTheNodeAndTheValue()
	{
		LoadResult result = loader.load("{"
			+ "\"format\": 1, \"name\": \"Bad number\", \"flow\": \"pass\", \"stateScope\": \"logout\","
			+ "\"nodes\": [{\"id\": \"min\", \"type\": \"number\", \"value\": \"lots\"}],"
			+ "\"connections\": []}");

		assertEquals(1, result.getErrors().size());
		String error = result.getErrors().get(0);
		assertTrue(error, error.contains("min"));
		assertTrue(error, error.contains("value"));
		assertTrue(error, error.contains("lots"));
	}

	@Test
	public void aNumberValueThatIsAnObjectGivesAnError()
	{
		LoadResult result = loader.load("{"
			+ "\"format\": 1, \"name\": \"Object number\", \"flow\": \"pass\", \"stateScope\": \"logout\","
			+ "\"nodes\": [{\"id\": \"min\", \"type\": \"number\", \"value\": {}}],"
			+ "\"connections\": []}");

		assertEquals(1, result.getErrors().size());
		String error = result.getErrors().get(0);
		assertTrue(error, error.contains("'value' that is not a number"));
	}

	@Test
	public void anUnknownHideValueGivesAnErrorThatNamesTheValue()
	{
		LoadResult result = loader.load("{"
			+ "\"format\": 1, \"name\": \"Bad hide\", \"flow\": \"pass\", \"stateScope\": \"logout\","
			+ "\"nodes\": [{\"id\": \"hide\", \"type\": \"style.hideLabel\", \"hide\": \"everything\"}],"
			+ "\"connections\": []}");

		assertEquals(1, result.getErrors().size());
		String error = result.getErrors().get(0);
		assertTrue(error, error.contains("'hide'"));
		assertTrue(error, error.contains("everything"));
	}

	@Test
	public void anUnknownCountdownShowGivesAnErrorThatNamesTheValue()
	{
		String error = countdownError("\"show\": \"minutes\", \"position\": \"end\"");

		assertTrue(error, error.contains("'show'"));
		assertTrue(error, error.contains("minutes"));
	}

	@Test
	public void anUnknownCountdownPositionGivesAnErrorThatNamesTheValue()
	{
		String error = countdownError("\"show\": \"ticks\", \"position\": \"middle\"");

		assertTrue(error, error.contains("'position'"));
		assertTrue(error, error.contains("middle"));
	}

	private String countdownError(String settings)
	{
		LoadResult result = loader.load("{"
			+ "\"format\": 1, \"name\": \"Bad countdown\", \"flow\": \"pass\", \"stateScope\": \"logout\","
			+ "\"nodes\": [{\"id\": \"timer\", \"type\": \"style.despawnCountdown\", \"colour\": \"#FFFF00\", " + settings + "}],"
			+ "\"connections\": []}");
		assertEquals(1, result.getErrors().size());
		return result.getErrors().get(0);
	}

	@Test
	public void anOpacityAbove100GivesAnErrorThatNamesTheField()
	{
		LoadResult result = loader.load("{"
			+ "\"format\": 1, \"name\": \"Bad opacity\", \"flow\": \"pass\", \"stateScope\": \"logout\","
			+ "\"nodes\": [{\"id\": \"back\", \"type\": \"style.textBackground\", \"colour\": \"#000000\", \"opacity\": 150}],"
			+ "\"connections\": []}");

		assertEquals(1, result.getErrors().size());
		String error = result.getErrors().get(0);
		assertTrue(error, error.contains("'opacity'"));
		assertTrue(error, error.contains("150"));
	}

	@Test
	public void aMenuPriorityAbove100GivesAnErrorThatNamesTheField()
	{
		LoadResult result = loader.load("{"
			+ "\"format\": 1, \"name\": \"Bad priority\", \"flow\": \"pass\", \"stateScope\": \"logout\","
			+ "\"nodes\": [{\"id\": \"up\", \"type\": \"menu.prioritise\", \"priority\": 101}],"
			+ "\"connections\": []}");

		assertEquals(1, result.getErrors().size());
		String error = result.getErrors().get(0);
		assertTrue(error, error.contains("'priority'"));
		assertTrue(error, error.contains("101"));
	}

	@Test
	public void aMenuPriorityBelowOneGivesAnErrorThatNamesTheField()
	{
		LoadResult result = loader.load("{"
			+ "\"format\": 1, \"name\": \"Bad priority\", \"flow\": \"pass\", \"stateScope\": \"logout\","
			+ "\"nodes\": [{\"id\": \"up\", \"type\": \"menu.prioritise\", \"priority\": 0}],"
			+ "\"connections\": []}");

		assertEquals(1, result.getErrors().size());
		assertTrue(result.getErrors().get(0), result.getErrors().get(0).contains("'priority'"));
	}

	@Test
	public void aBorderWidthBelowOneGivesAnErrorThatNamesTheField()
	{
		LoadResult result = loader.load("{"
			+ "\"format\": 1, \"name\": \"Bad width\", \"flow\": \"pass\", \"stateScope\": \"logout\","
			+ "\"nodes\": [{\"id\": \"edge\", \"type\": \"style.border\", \"colour\": \"#000000\", \"width\": 0}],"
			+ "\"connections\": []}");

		assertEquals(1, result.getErrors().size());
		String error = result.getErrors().get(0);
		assertTrue(error, error.contains("'width'"));
	}

	@Test
	public void aRegexThatDoesNotCompileGivesAnErrorThatNamesTheNode()
	{
		LoadResult result = loader.load("{"
			+ "\"format\": 1, \"name\": \"Bad regex\", \"flow\": \"pass\", \"stateScope\": \"logout\","
			+ "\"nodes\": [{\"id\": \"re\", \"type\": \"text.regex\", \"pattern\": \"(rune\"}],"
			+ "\"connections\": []}");

		assertEquals(1, result.getErrors().size());
		String error = result.getErrors().get(0);
		assertTrue(error, error.contains("'re'"));
		assertTrue(error, error.contains("'pattern'"));
	}

	@Test
	public void aMissingOrUnknownStateScopeGivesAnError()
	{
		LoadResult missing = loader.load("{\"format\": 1, \"name\": \"No scope\", \"flow\": \"pass\", \"nodes\": [], \"connections\": []}");
		LoadResult unknown = loader.load("{\"format\": 1, \"name\": \"Bad scope\", \"flow\": \"pass\", \"stateScope\": \"forever\", \"nodes\": [], \"connections\": []}");

		assertEquals(1, missing.getErrors().size());
		assertTrue(missing.getErrors().get(0), missing.getErrors().get(0).contains("'stateScope'"));
		assertEquals(1, unknown.getErrors().size());
		assertTrue(unknown.getErrors().get(0), unknown.getErrors().get(0).contains("forever"));
	}

	@Test
	public void anUnknownNodeTypeGivesAnErrorThatNamesTheNode()
	{
		LoadResult result = loader.load("{"
			+ "\"format\": 1, \"name\": \"Sparkles\", \"flow\": \"pass\", \"stateScope\": \"logout\","
			+ "\"nodes\": [{\"id\": \"shiny\", \"type\": \"style.sparkle\"}],"
			+ "\"connections\": []}");

		assertEquals(1, result.getErrors().size());
		String error = result.getErrors().get(0);
		assertTrue(error, error.contains("shiny"));
		assertTrue(error, error.contains("style.sparkle"));
	}

	@Test
	public void aGraphWithACycleGivesAnError()
	{
		LoadResult result = loader.load("{"
			+ "\"format\": 1, \"name\": \"Loop\", \"flow\": \"pass\", \"stateScope\": \"logout\","
			+ "\"nodes\": ["
			+ "  {\"id\": \"first\",  \"type\": \"logic.and\"},"
			+ "  {\"id\": \"second\", \"type\": \"logic.and\"},"
			+ "  {\"id\": \"style\",  \"type\": \"style.textColour\", \"colour\": \"#FF00FF\"}"
			+ "],"
			+ "\"connections\": ["
			+ "  {\"from\": \"first.out\",  \"to\": \"second.a\"},"
			+ "  {\"from\": \"second.out\", \"to\": \"first.a\"},"
			+ "  {\"from\": \"first.out\",  \"to\": \"style.when\"}"
			+ "]}");

		assertEquals(1, result.getErrors().size());
		String error = result.getErrors().get(0);
		assertTrue(error, error.contains("cycle"));
		assertTrue(error, error.contains("first"));
	}

	private LoadResult wireInto(String type, String port)
	{
		return loader.load("{"
			+ "\"format\": 1, \"name\": \"Ports\", \"flow\": \"pass\", \"stateScope\": \"logout\","
			+ "\"nodes\": ["
			+ "  {\"id\": \"yes\",   \"type\": \"boolean\", \"value\": true},"
			+ "  {\"id\": \"test\",  \"type\": \"" + type + "\"},"
			+ "  {\"id\": \"style\", \"type\": \"style.textColour\", \"colour\": \"#FF00FF\"}"
			+ "],"
			+ "\"connections\": ["
			+ "  {\"from\": \"yes.out\",  \"to\": \"test." + port + "\"},"
			+ "  {\"from\": \"test.out\", \"to\": \"style.when\"}"
			+ "]}");
	}

	@Test
	public void andAndOrTakeAWireIntoAnyLetterPort()
	{
		assertEquals(Collections.emptyList(), wireInto("logic.and", "c").getErrors());
		assertEquals(Collections.emptyList(), wireInto("logic.and", "aa").getErrors());
		assertEquals(Collections.emptyList(), wireInto("logic.or", "zz").getErrors());
	}

	@Test
	public void aPortThatIsNotLowercaseLettersIsALoadError()
	{
		assertEquals(Collections.singletonList("Wire into 'test.c1' does not fit an input of that node"),
			wireInto("logic.and", "c1").getErrors());
		assertEquals(Collections.singletonList("Wire into 'test.C' does not fit an input of that node"),
			wireInto("logic.or", "C").getErrors());
		assertEquals(Collections.singletonList("Wire into 'test.b' does not fit an input of that node"),
			wireInto("logic.not", "b").getErrors());
	}

	@Test
	public void aWireFromAnOutputThatTheNodeDoesNotHaveGivesAnError()
	{
		LoadResult result = loader.load("{"
			+ "\"format\": 1, \"name\": \"Bad port\", \"flow\": \"pass\", \"stateScope\": \"logout\","
			+ "\"nodes\": ["
			+ "  {\"id\": \"name\",  \"type\": \"item.name\"},"
			+ "  {\"id\": \"match\", \"type\": \"text.wildcard\", \"pattern\": \"*\"}"
			+ "],"
			+ "\"connections\": [{\"from\": \"name.colour\", \"to\": \"match.text\"}]}");

		assertEquals(1, result.getErrors().size());
		String error = result.getErrors().get(0);
		assertTrue(error, error.contains("name.colour"));
	}

	@Test
	public void aWireFromANumberIntoATextInputGivesAnError()
	{
		LoadResult result = loader.load("{"
			+ "\"format\": 1, \"name\": \"Bad type\", \"flow\": \"pass\", \"stateScope\": \"logout\","
			+ "\"nodes\": ["
			+ "  {\"id\": \"qty\",   \"type\": \"item.quantity\"},"
			+ "  {\"id\": \"match\", \"type\": \"text.wildcard\", \"pattern\": \"*\"}"
			+ "],"
			+ "\"connections\": [{\"from\": \"qty.out\", \"to\": \"match.text\"}]}");

		assertEquals(1, result.getErrors().size());
		String error = result.getErrors().get(0);
		assertTrue(error, error.contains("match.text"));
	}

	@Test
	public void aFilterKeepsItsName()
	{
		LoadResult result = loader.load(("{'format': 1, 'name': 'Big runes', 'flow': 'pass', 'stateScope': 'session',"
			+ "'nodes': [], 'connections': []}").replace('\'', '"'));

		assertEquals("Big runes", result.getFilter().getName());
	}

	@Test
	public void aSoundVolumeOutOf1To100GivesAnError()
	{
		for (int volume : new int[]{0, 101})
		{
			LoadResult result = loader.load("{\"format\": 1, \"flow\": \"pass\", \"stateScope\": \"session\","
				+ "\"nodes\": [{\"id\": \"ding\", \"type\": \"style.sound\", \"soundId\": 3925, \"volume\": " + volume + "}],"
				+ "\"connections\": []}");

			assertEquals(1, result.getErrors().size());
			String error = result.getErrors().get(0);
			assertTrue(error, error.contains("'volume'") && error.contains("from 1 to 100"));
		}
	}

	@Test
	public void aLookupItemBelowZeroOrTooLargeGivesAnErrorThatNamesTheField()
	{
		for (String item : new String[]{"-1", "3000000000"})
		{
			LoadResult result = loader.load("{"
				+ "\"format\": 1, \"name\": \"Bad item\", \"flow\": \"pass\", \"stateScope\": \"logout\","
				+ "\"nodes\": [{\"id\": \"price\", \"type\": \"lookup.gePrice\", \"item\": " + item + "}],"
				+ "\"connections\": []}");

			assertEquals(item, 1, result.getErrors().size());
			String error = result.getErrors().get(0);
			assertTrue(error, error.contains("'price'") && error.contains("'item'"));
		}
	}
}
