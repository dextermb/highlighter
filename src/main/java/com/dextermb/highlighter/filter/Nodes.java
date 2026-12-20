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

	static
	{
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

	static Function<JsonObject, Node> factory(String type)
	{
		return FACTORIES.get(type);
	}
}
