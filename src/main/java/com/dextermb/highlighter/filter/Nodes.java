package com.dextermb.highlighter.filter;

import com.google.gson.JsonObject;
import java.awt.Color;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.function.Consumer;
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
			long value = Fields.number(json, "value");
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
			Wildcard wildcard = new Wildcard(Fields.text(json, "pattern"));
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
		putStyle("style.textColour", json ->
		{
			Color colour = Fields.colour(json, "colour");
			return display -> display.setTextColour(colour);
		});
		putStyle("style.textBackground", json ->
		{
			Color colour = withOpacity(Fields.colour(json, "colour"), Fields.range(json, "opacity", 0, 100));
			return display -> display.setTextBackground(colour);
		});
		putStyle("style.border", json ->
		{
			Border border = new Border(Fields.colour(json, "colour"), Fields.range(json, "width", 1, 10));
			return display -> display.setBorder(border);
		});
		putStyle("style.groundMarker", json ->
		{
			GroundMarker marker = new GroundMarker(
				withOpacity(Fields.colour(json, "fillColour"), Fields.range(json, "fillOpacity", 0, 100)),
				Fields.colour(json, "outlineColour"));
			return display -> display.setGroundMarker(marker);
		});
		putStyle("style.label", json ->
		{
			String text = Fields.text(json, "text");
			return display -> display.setLabel(text);
		});
		putStyle("style.hideLabel", json ->
		{
			Hide hide = hide(json);
			return display -> display.setHide(hide);
		});
	}

	private Nodes()
	{
	}

	private static void putStyle(String type, Function<JsonObject, Consumer<Display>> change)
	{
		INPUT_TYPES.put(type + ".when", "boolean");
		FACTORIES.put(type, json -> style(change.apply(json)));
	}

	private static Node style(Consumer<Display> change)
	{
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
				change.accept(display);
				return true;
			}
		};
	}

	private static Hide hide(JsonObject json)
	{
		String value = Fields.text(json, "hide");
		switch (value)
		{
			case "label":
				return Hide.LABEL;
			case "labelAndBeam":
				return Hide.LABEL_AND_BEAM;
			default:
				throw new BadField("has a 'hide' that is not 'label' or 'labelAndBeam': '" + value + "'");
		}
	}

	private static Color withOpacity(Color colour, int percent)
	{
		return new Color(colour.getRed(), colour.getGreen(), colour.getBlue(), Math.round(percent * 255 / 100f));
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
