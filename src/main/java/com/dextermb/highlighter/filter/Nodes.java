package com.dextermb.highlighter.filter;

import com.google.gson.JsonObject;
import java.awt.Color;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;

final class Nodes
{
	private static final Map<String, Function<JsonObject, Node>> FACTORIES = new HashMap<>();
	private static final Map<String, String> OUTPUT_TYPES = new HashMap<>();
	private static final Map<String, String> INPUT_TYPES = new HashMap<>();

	static
	{
		OUTPUT_TYPES.put("item.name", "text");
		OUTPUT_TYPES.put("item.quantity", "number");
		OUTPUT_TYPES.put("number", "number");
		OUTPUT_TYPES.put("text.wildcard", "boolean");
		OUTPUT_TYPES.put("compare.greater", "boolean");
		OUTPUT_TYPES.put("logic.and", "boolean");
		INPUT_TYPES.put("text.wildcard.text", "text");
		INPUT_TYPES.put("compare.greater.left", "number");
		INPUT_TYPES.put("compare.greater.right", "number");
		INPUT_TYPES.put("logic.and.a", "boolean");
		INPUT_TYPES.put("logic.and.b", "boolean");
		INPUT_TYPES.put("style.textColour.when", "boolean");
		FACTORIES.put("item.name", json -> new Node()
		{
			@Override
			public Object output(Evaluation evaluation)
			{
				return evaluation.item().getName();
			}
		});
		FACTORIES.put("item.quantity", json -> new Node()
		{
			@Override
			public Object output(Evaluation evaluation)
			{
				return (long) evaluation.item().getQuantity();
			}
		});
		FACTORIES.put("number", json ->
		{
			long value = json.get("value").getAsLong();
			return new Node()
			{
				@Override
				public Object output(Evaluation evaluation)
				{
					return value;
				}
			};
		});
		FACTORIES.put("compare.greater", json -> new Node()
		{
			@Override
			public Object output(Evaluation evaluation)
			{
				Object left = evaluation.input("left");
				Object right = evaluation.input("right");
				return left instanceof Long && right instanceof Long && (Long) left > (Long) right;
			}
		});
		FACTORIES.put("logic.and", json -> new Node()
		{
			@Override
			public Object output(Evaluation evaluation)
			{
				return evaluation.isTrue("a") && evaluation.isTrue("b");
			}
		});
		FACTORIES.put("text.wildcard", json ->
		{
			Wildcard wildcard = new Wildcard(json.get("pattern").getAsString());
			return new Node()
			{
				@Override
				public Object output(Evaluation evaluation)
				{
					Object text = evaluation.input("text");
					return text instanceof String && wildcard.matches((String) text);
				}
			};
		});
		FACTORIES.put("style.textColour", json ->
		{
			Color colour = Color.decode(json.get("colour").getAsString());
			return new Node()
			{
				@Override
				public Set<String> outputs()
				{
					return Collections.emptySet();
				}

				@Override
				public boolean style(Evaluation evaluation, Display display)
				{
					if (!evaluation.isTrue("when"))
					{
						return false;
					}
					display.setTextColour(colour);
					return true;
				}
			};
		});
	}

	private Nodes()
	{
	}

	static String outputType(String type)
	{
		return OUTPUT_TYPES.get(type);
	}

	static String inputType(String type, String port)
	{
		return INPUT_TYPES.get(type + "." + port);
	}

	static Function<JsonObject, Node> factory(String type)
	{
		return FACTORIES.get(type);
	}
}
