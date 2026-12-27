package com.dextermb.highlighter.filter;

import com.dextermb.highlighter.sound.SoundVolume;
import com.google.gson.JsonObject;
import java.awt.Color;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.TreeSet;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.function.BiConsumer;
import java.util.function.BiFunction;
import java.util.function.BiPredicate;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

final class Nodes
{
	static final String ANY = "any";
	static final String NO_VALUE_IS_ZERO = "noValueIsZero";
	private static final String[] FORMAT_PORTS = {"a", "b", "c", "d"};
	private static final Color MUTED_MENU_TEXT = new Color(0x80, 0x80, 0x80);

	private static final Map<String, Function<JsonObject, Node>> FACTORIES = new HashMap<>();
	private static final Pattern WHOLE_NUMBER = Pattern.compile("-?[0-9]+");
	private static final Map<String, String> OUTPUT_TYPES = new HashMap<>();
	private static final Map<String, String> INPUT_TYPES = new LinkedHashMap<>();
	private static final Set<String> NO_VALUE_IS_ZERO_TYPES = new TreeSet<>();
	private static final Map<String, Subject> SUBJECTS = new HashMap<>();
	private static final Set<String> GROWING_TYPES = new TreeSet<>();

	static
	{
		putItem("item.name", "text", ItemValues::getName);
		putItem("item.quantity", "number", item -> (long) item.getQuantity());
		putItem("item.id", "number", item -> (long) item.getId());
		putItem("item.unnotedId", "number", item -> (long) item.getUnnotedId());
		putItem("item.noted", "boolean", ItemValues::isNoted);
		putItem("item.gePrice", "number", item -> gePrice(item.getGePrice()));
		putItem("item.haPrice", "number", item -> (long) item.getHaPrice());
		putItem("item.stackGeValue", "number", item -> gePrice((long) item.getGePrice() * item.getQuantity()));
		putItem("item.stackHaValue", "number", item -> (long) item.getHaPrice() * item.getQuantity());
		putItem("item.ticksToDespawn", "number", item -> item.getTicksToDespawn() == null ? null : (long) item.getTicksToDespawn());
		putItem("item.ownershipText", "text", item -> ownershipWord(item.getOwnership()));
		putItem("item.onGround", "boolean", item -> item.getPlace() == Place.GROUND);
		putItem("item.inBank", "boolean", item -> item.getPlace() == Place.BANK);
		putItem("item.inInventory", "boolean", item -> item.getPlace() == Place.INVENTORY);
		putItem("item.equipped", "boolean", item -> item.getPlace() == Place.EQUIPMENT);
		putItem("item.charges", "number", item -> item.getCharges() == null ? null : (long) item.getCharges());
		putItem("item.chargesText", "text", Nodes::chargesText);
		putItem("item.canHaveCharges", "boolean", ItemValues::isCanHaveCharges);
		putItem("item.canDegrade", "boolean", ItemValues::isCanDegrade);
		putItem("item.tradeable", "boolean", ItemValues::isTradeable);
		putNpc("npc.name", "text", NpcValues::getName);
		putNpc("npc.id", "number", npc -> (long) npc.getId());
		putNpc("npc.level", "number", npc -> npc.getLevel() == 0 ? null : (long) npc.getLevel());
		putNpc("npc.size", "number", npc -> (long) npc.getSize());
		putNpc("npc.follower", "boolean", NpcValues::isFollower);
		putNpc("npc.dead", "boolean", NpcValues::isDead);
		putNpc("npc.slayerTask", "boolean", NpcValues::isSlayerTask);
		OUTPUT_TYPES.put("npc.match", "boolean");
		SUBJECTS.put("npc.match", Subject.NPC);
		FACTORIES.put("npc.match", json ->
		{
			int id = Fields.range(json, "npc", 0, Integer.MAX_VALUE);
			return new Node()
			{
				@Override
				public Object output(Evaluation evaluation)
				{
					NpcValues npc = evaluation.npc();
					return npc != null && npc.getId() == id;
				}
			};
		});
		putLookup("lookup.gePrice", "number", (lookup, id) -> gePrice(lookup.gePrice(id)));
		putLookup("lookup.haPrice", "number", (lookup, id) -> (long) lookup.haPrice(id));
		putLookup("lookup.tradeable", "boolean", ItemLookup::tradeable);
		OUTPUT_TYPES.put("item.ownership", "boolean");
		SUBJECTS.put("item.ownership", Subject.ITEM);
		FACTORIES.put("item.ownership", json ->
		{
			boolean mine = Fields.bool(json, "mine");
			boolean group = Fields.bool(json, "group");
			boolean anyone = Fields.bool(json, "anyone");
			return new Node()
			{
				@Override
				public Object output(Evaluation evaluation)
				{
					Ownership ownership = evaluation.item().getOwnership();
					return anyone || mine && ownership == Ownership.SELF || group && ownership == Ownership.GROUP;
				}
			};
		});
		OUTPUT_TYPES.put("state.counter", "number");
		INPUT_TYPES.put("state.counter.count", "boolean");
		FACTORIES.put("state.counter", json -> new Node()
		{
			@Override
			public Object output(Evaluation evaluation)
			{
				return evaluation.state().counter(evaluation.nodeId());
			}

			@Override
			public Runnable appeared(Evaluation evaluation)
			{
				if (!evaluation.isTrue("count"))
				{
					return null;
				}
				FilterState state = evaluation.state();
				String id = evaluation.nodeId();
				return () -> state.addToCounter(id);
			}
		});
		OUTPUT_TYPES.put("state.variable", "number");
		INPUT_TYPES.put("state.variable.set", "boolean");
		INPUT_TYPES.put("state.variable.value", "number");
		FACTORIES.put("state.variable", json -> new Node()
		{
			@Override
			public Object output(Evaluation evaluation)
			{
				return evaluation.state().variable(evaluation.nodeId());
			}

			@Override
			public Runnable appeared(Evaluation evaluation)
			{
				Object value = evaluation.input("value");
				if (!evaluation.isTrue("set") || !(value instanceof Long))
				{
					return null;
				}
				FilterState state = evaluation.state();
				String id = evaluation.nodeId();
				return () -> state.setVariable(id, (Long) value);
			}
		});
		putConstant("number", "number", json -> Fields.number(json, "value"));
		putConstant("boolean", "boolean", json -> Fields.bool(json, "value"));
		putConstant("text", "text", json -> Fields.text(json, "value"));
		putCompare("compare.greater", (left, right) -> left > right);
		putCompare("compare.equals", (left, right) -> left.longValue() == right.longValue());
		putCompare("compare.notEquals", (left, right) -> left.longValue() != right.longValue());
		putCompare("compare.greaterOrEqual", (left, right) -> left >= right);
		putCompare("compare.less", (left, right) -> left < right);
		putCompare("compare.lessOrEqual", (left, right) -> left <= right);
		putMath("math.add", (left, right) -> left + right);
		putMath("math.subtract", (left, right) -> left - right);
		putMath("math.multiply", (left, right) -> left * right);
		putMath("math.minimum", Math::min);
		putMath("math.maximum", Math::max);
		putMath("math.divide", (left, right) -> right == 0 ? null : left / right);
		putLogic("logic.and", (evaluation, ports) -> !ports.isEmpty() && ports.stream().allMatch(evaluation::isTrue));
		putLogic("logic.or", (evaluation, ports) -> ports.stream().anyMatch(evaluation::isTrue));
		OUTPUT_TYPES.put("logic.not", "boolean");
		INPUT_TYPES.put("logic.not.in", "boolean");
		FACTORIES.put("logic.not", json -> new Node()
		{
			@Override
			public Object output(Evaluation evaluation)
			{
				return !evaluation.isTrue("in");
			}
		});
		putTextTest("text.contains", "text", "part", String::contains);
		putTextTest("text.startsWith", "text", "part", String::startsWith);
		putTextTest("text.endsWith", "text", "part", String::endsWith);
		putTextTest("text.equals", "left", "right", String::equals);
		OUTPUT_TYPES.put("text.regex", "boolean");
		INPUT_TYPES.put("text.regex.text", "text");
		FACTORIES.put("text.regex", json ->
		{
			Pattern pattern = Fields.pattern(json, "pattern");
			return new Node()
			{
				@Override
				public Object output(Evaluation evaluation)
				{
					Object text = evaluation.input("text");
					if (!(text instanceof String))
					{
						return false;
					}
					try
					{
						return pattern.matcher(new LimitedText((String) text)).find();
					}
					catch (LimitedText.TooMuchWork e)
					{
						evaluation.error("stopped its regular expression after " + LimitedText.WORK_LIMIT + " steps");
						return false;
					}
				}
			};
		});
		OUTPUT_TYPES.put("text.regexGroup", "text");
		INPUT_TYPES.put("text.regexGroup.text", "text");
		FACTORIES.put("text.regexGroup", json ->
		{
			Pattern pattern = Fields.pattern(json, "pattern");
			long group = Fields.number(json, "group");
			int groups = pattern.matcher("").groupCount();
			if (group < 0 || group > groups)
			{
				throw new BadField("has a 'group' of " + group + ", but its pattern has " + groups + (groups == 1 ? " group" : " groups"));
			}
			return new Node()
			{
				@Override
				public Object output(Evaluation evaluation)
				{
					Object text = evaluation.input("text");
					if (!(text instanceof String))
					{
						return null;
					}
					try
					{
						Matcher matcher = pattern.matcher(new LimitedText((String) text));
						return matcher.find() ? matcher.group((int) group) : null;
					}
					catch (LimitedText.TooMuchWork e)
					{
						evaluation.error("stopped its regular expression after " + LimitedText.WORK_LIMIT + " steps");
						return null;
					}
				}
			};
		});
		OUTPUT_TYPES.put("text.fromNumber", "text");
		INPUT_TYPES.put("text.fromNumber.number", "number");
		FACTORIES.put("text.fromNumber", json -> new Node()
		{
			@Override
			public Object output(Evaluation evaluation)
			{
				Object number = evaluation.input("number");
				return number instanceof Long ? show(number) : null;
			}
		});
		OUTPUT_TYPES.put("text.toNumber", "number");
		INPUT_TYPES.put("text.toNumber.text", "text");
		FACTORIES.put("text.toNumber", json -> new Node()
		{
			@Override
			public Object output(Evaluation evaluation)
			{
				Object text = evaluation.input("text");
				if (!(text instanceof String))
				{
					return null;
				}
				String digits = ((String) text).trim().replace(",", "");
				if (!WHOLE_NUMBER.matcher(digits).matches())
				{
					return null;
				}
				try
				{
					return Long.parseLong(digits);
				}
				catch (NumberFormatException e)
				{
					return null;
				}
			}
		});
		OUTPUT_TYPES.put("text.wildcard", "boolean");
		INPUT_TYPES.put("text.wildcard.text", "text");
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
		OUTPUT_TYPES.put("text.format", "text");
		for (String port : FORMAT_PORTS)
		{
			INPUT_TYPES.put("text.format." + port, ANY);
		}
		FACTORIES.put("text.format", json ->
		{
			String template = Fields.text(json, "template");
			return new Node()
			{
				@Override
				public Object output(Evaluation evaluation)
				{
					String text = template;
					for (String port : FORMAT_PORTS)
					{
						text = text.replace("{" + port + "}", show(evaluation.input(port)));
					}
					return text;
				}
			};
		});
		putTextStyle("style.label", "text", Display::setLabel);
		putStyle("style.hideLabel", json ->
		{
			Hide hide = hide(json);
			return display -> display.setHide(hide);
		});
		putStyle("style.lootBeam", json ->
		{
			Color colour = Fields.colour(json, "colour");
			return display -> display.setLootBeam(colour);
		});
		putStyle("style.icon", json -> display -> display.setIcon(true));
		putStyle("style.despawnCountdown", json ->
		{
			Countdown countdown = new Countdown(countdownShow(json), countdownPosition(json), Fields.colour(json, "colour"));
			return display -> display.setCountdown(countdown);
		});
		putStyle("style.sound", json ->
		{
			int sound = (int) Fields.range(json, "soundId", 0, 65535);
			int volume = json.has("volume") ? Fields.range(json, "volume", 1, 100) : SoundVolume.DEFAULT_PERCENT;
			SoundAlert alert = new SoundAlert(sound, volume);
			return display -> display.setSound(alert);
		});
		putTextStyle("style.notification", "message", Display::setNotification);
		putStyle("menu.deprioritise", json -> display -> display.setDeprioritised(true));
		putStyle("menu.prioritise", json ->
		{
			int priority = Fields.range(json, "priority", 1, 100);
			return display -> display.setMenuPriority(priority);
		});
		putStyle("inventory.outline", json ->
		{
			Color colour = Fields.colour(json, "colour");
			return display -> display.setInventoryOutline(colour);
		});
		putWiredTextStyle("inventory.label", "text", json ->
		{
			Color colour = Fields.colour(json, "colour");
			LabelPosition position = labelPosition(json);
			return (display, text) -> display.setInventoryLabel(new InventoryLabel(text, colour, position));
		});
		putNpcStyle("npc.outline", json ->
		{
			NpcOutline outline = new NpcOutline(Fields.colour(json, "colour"), Fields.range(json, "width", 1, 10), Fields.range(json, "feather", 0, 4));
			return display -> display.setNpcOutline(outline);
		});
		putNpcStyle("npc.tile", json ->
		{
			NpcTile tile = new NpcTile(tileShape(json), Fields.colour(json, "outlineColour"),
				withOpacity(Fields.colour(json, "fillColour"), Fields.range(json, "fillOpacity", 0, 100)),
				Fields.range(json, "width", 1, 10));
			return display -> display.setNpcTile(tile);
		});
		putNpcStyle("npc.hide", json -> display -> display.setNpcHidden(true));
		putStyle("menu.mute", json -> display -> display.setMenuTextColour(MUTED_MENU_TEXT));
		putStyle("menu.textColour", json ->
		{
			Color colour = Fields.colour(json, "colour");
			return display -> display.setMenuTextColour(colour);
		});
		noValueIsZero("item.charges", Nodes::unlimited);
		noValueIsZero("item.chargesText", Nodes::unlimited);
		noValueIsZero("item.gePrice", evaluation -> false);
		noValueIsZero("item.stackGeValue", evaluation -> false);
		noValueIsZero("lookup.gePrice", evaluation -> false);
		noValueIsZero("item.ticksToDespawn", evaluation -> false);
		noValueIsZero("state.variable", evaluation -> false);
		noValueIsZero("text.toNumber", evaluation -> false);
		noValueIsZero("npc.level", evaluation -> false);
		noValueIsZero("text.fromNumber", evaluation -> false);
	}

	private Nodes()
	{
	}

	private static String ownershipWord(Ownership ownership)
	{
		if (ownership == null)
		{
			return null;
		}
		switch (ownership)
		{
			case SELF:
				return "Mine";
			case GROUP:
				return "My group";
			case OTHER:
				return "Other player";
			default:
				return "No owner";
		}
	}

	private static boolean unlimited(Evaluation evaluation)
	{
		return evaluation.item().isUnlimitedCharges();
	}

	private static void noValueIsZero(String type, Predicate<Evaluation> keepsNoValue)
	{
		NO_VALUE_IS_ZERO_TYPES.add(type);
		Object zero = "text".equals(OUTPUT_TYPES.get(type)) ? "0" : 0L;
		Function<JsonObject, Node> factory = FACTORIES.get(type);
		FACTORIES.put(type, json ->
		{
			Node node = factory.apply(json);
			if (!json.has(NO_VALUE_IS_ZERO) || !Fields.bool(json, NO_VALUE_IS_ZERO))
			{
				return node;
			}
			return new Node()
			{
				@Override
				public Object output(Evaluation evaluation)
				{
					Object value = node.output(evaluation);
					return value == null && !keepsNoValue.test(evaluation) ? zero : value;
				}

				@Override
				public Runnable appeared(Evaluation evaluation)
				{
					return node.appeared(evaluation);
				}

				@Override
				public Integer lookupId()
				{
					return node.lookupId();
				}
			};
		});
	}

	private static Long gePrice(long price)
	{
		return price == 0 ? null : price;
	}

	private static void putLookup(String type, String outputType, BiFunction<ItemLookup, Integer, Object> read)
	{
		OUTPUT_TYPES.put(type, outputType);
		FACTORIES.put(type, json ->
		{
			int id = Fields.range(json, "item", 0, Integer.MAX_VALUE);
			return new Node()
			{
				@Override
				public Object output(Evaluation evaluation)
				{
					return read.apply(evaluation.lookup(), id);
				}

				@Override
				public Integer lookupId()
				{
					return id;
				}
			};
		});
	}

	private static void putItem(String type, String outputType, Function<ItemValues, Object> read)
	{
		OUTPUT_TYPES.put(type, outputType);
		SUBJECTS.put(type, Subject.ITEM);
		FACTORIES.put(type, json -> new Node()
		{
			@Override
			public Object output(Evaluation evaluation)
			{
				return read.apply(evaluation.item());
			}
		});
	}

	private static void putNpc(String type, String outputType, Function<NpcValues, Object> read)
	{
		OUTPUT_TYPES.put(type, outputType);
		SUBJECTS.put(type, Subject.NPC);
		FACTORIES.put(type, json -> new Node()
		{
			@Override
			public Object output(Evaluation evaluation)
			{
				NpcValues npc = evaluation.npc();
				return npc == null ? null : read.apply(npc);
			}
		});
	}

	private static void putConstant(String type, String outputType, Function<JsonObject, Object> read)
	{
		OUTPUT_TYPES.put(type, outputType);
		FACTORIES.put(type, json ->
		{
			Object value = read.apply(json);
			return new Node()
			{
				@Override
				public Object output(Evaluation evaluation)
				{
					return value;
				}
			};
		});
	}

	private static void putCompare(String type, BiPredicate<Long, Long> test)
	{
		OUTPUT_TYPES.put(type, "boolean");
		INPUT_TYPES.put(type + ".left", "number");
		INPUT_TYPES.put(type + ".right", "number");
		FACTORIES.put(type, json -> new Node()
		{
			@Override
			public Object output(Evaluation evaluation)
			{
				Object left = evaluation.input("left");
				Object right = evaluation.input("right");
				return left instanceof Long && right instanceof Long && test.test((Long) left, (Long) right);
			}
		});
	}

	private static void putMath(String type, BiFunction<Long, Long, Long> calculate)
	{
		OUTPUT_TYPES.put(type, "number");
		INPUT_TYPES.put(type + ".left", "number");
		INPUT_TYPES.put(type + ".right", "number");
		FACTORIES.put(type, json -> new Node()
		{
			@Override
			public Object output(Evaluation evaluation)
			{
				Object left = evaluation.input("left");
				Object right = evaluation.input("right");
				if (!(left instanceof Long) || !(right instanceof Long))
				{
					return null;
				}
				return calculate.apply((Long) left, (Long) right);
			}
		});
		noValueIsZero(type, evaluation -> false);
	}

	private static void putLogic(String type, BiPredicate<Evaluation, List<String>> test)
	{
		OUTPUT_TYPES.put(type, "boolean");
		INPUT_TYPES.put(type + ".a", "boolean");
		INPUT_TYPES.put(type + ".b", "boolean");
		GROWING_TYPES.add(type);
		FACTORIES.put(type, json -> new Node()
		{
			@Override
			public Object output(Evaluation evaluation)
			{
				return test.test(evaluation, evaluation.wiredPorts());
			}
		});
	}

	private static void putTextTest(String type, String firstPort, String secondPort, BiPredicate<String, String> test)
	{
		OUTPUT_TYPES.put(type, "boolean");
		INPUT_TYPES.put(type + "." + firstPort, "text");
		INPUT_TYPES.put(type + "." + secondPort, "text");
		FACTORIES.put(type, json -> new Node()
		{
			@Override
			public Object output(Evaluation evaluation)
			{
				Object first = evaluation.input(firstPort);
				Object second = evaluation.input(secondPort);
				return first instanceof String && second instanceof String
					&& test.test(((String) first).toLowerCase(Locale.ROOT), ((String) second).toLowerCase(Locale.ROOT));
			}
		});
	}

	private static void putStyle(String type, Function<JsonObject, Consumer<Display>> change)
	{
		putStyle(type, Subject.ITEM, change);
	}

	private static void putNpcStyle(String type, Function<JsonObject, Consumer<Display>> change)
	{
		putStyle(type, Subject.NPC, change);
	}

	private static void putStyle(String type, Subject subject, Function<JsonObject, Consumer<Display>> change)
	{
		INPUT_TYPES.put(type + ".when", "boolean");
		SUBJECTS.put(type, subject);
		FACTORIES.put(type, json -> style(subject, change.apply(json)));
	}

	private static void putTextStyle(String type, String setting, BiConsumer<Display, String> set)
	{
		putWiredTextStyle(type, setting, json -> set);
	}

	private static void putWiredTextStyle(String type, String setting, Function<JsonObject, BiConsumer<Display, String>> change)
	{
		INPUT_TYPES.put(type + ".when", "boolean");
		SUBJECTS.put(type, Subject.ITEM);
		INPUT_TYPES.put(type + ".text", "text");
		FACTORIES.put(type, json ->
		{
			String fixed = Fields.text(json, setting);
			BiConsumer<Display, String> set = change.apply(json);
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
					if (evaluation.subject() != Subject.ITEM || !evaluation.isTrue("when"))
					{
						return false;
					}
					Object wired = evaluation.input("text");
					set.accept(display, wired instanceof String ? (String) wired : fixed);
					return true;
				}
			};
		});
	}

	private static Node style(Subject subject, Consumer<Display> change)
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
				if (evaluation.subject() != subject || !evaluation.isTrue("when"))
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

	private static NpcTileShape tileShape(JsonObject json)
	{
		String value = Fields.text(json, "shape");
		switch (value)
		{
			case "tile":
				return NpcTileShape.TILE;
			case "trueTile":
				return NpcTileShape.TRUE_TILE;
			case "southWestTile":
				return NpcTileShape.SOUTH_WEST_TILE;
			case "southWestTrueTile":
				return NpcTileShape.SOUTH_WEST_TRUE_TILE;
			default:
				throw new BadField("has a 'shape' that is not 'tile', 'trueTile', 'southWestTile' or 'southWestTrueTile': '" + value + "'");
		}
	}

	private static LabelPosition labelPosition(JsonObject json)
	{
		String value = Fields.text(json, "position");
		switch (value)
		{
			case "bottomLeft":
				return LabelPosition.BOTTOM_LEFT;
			case "bottomRight":
				return LabelPosition.BOTTOM_RIGHT;
			case "topRight":
				return LabelPosition.TOP_RIGHT;
			default:
				throw new BadField("has a 'position' that is not 'bottomLeft', 'bottomRight' or 'topRight': '" + value + "'");
		}
	}

	private static CountdownShow countdownShow(JsonObject json)
	{
		String value = Fields.text(json, "show");
		switch (value)
		{
			case "seconds":
				return CountdownShow.SECONDS;
			case "ticks":
				return CountdownShow.TICKS;
			case "pie":
				return CountdownShow.PIE;
			default:
				throw new BadField("has a 'show' that is not 'seconds', 'ticks' or 'pie': '" + value + "'");
		}
	}

	private static CountdownPosition countdownPosition(JsonObject json)
	{
		String value = Fields.text(json, "position");
		switch (value)
		{
			case "start":
				return CountdownPosition.START;
			case "end":
				return CountdownPosition.END;
			default:
				throw new BadField("has a 'position' that is not 'start' or 'end': '" + value + "'");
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

	static Subject subject(String type)
	{
		return SUBJECTS.get(type);
	}

	static String inputType(String type, String port)
	{
		if (GROWING_TYPES.contains(type) && LetterPorts.index(port) >= 0)
		{
			return "boolean";
		}
		return INPUT_TYPES.get(type + "." + port);
	}

	private static String chargesText(ItemValues item)
	{
		if (item.isUnlimitedCharges())
		{
			return "Infinity";
		}
		return item.getCharges() == null ? null : show((long) item.getCharges());
	}

	private static String show(Object value)
	{
		if (value instanceof Long)
		{
			return String.format(Locale.ROOT, "%,d", value);
		}
		return value == null ? "" : String.valueOf(value);
	}

	static boolean grows(String type)
	{
		return GROWING_TYPES.contains(type);
	}

	static Set<String> types()
	{
		return new TreeSet<>(FACTORIES.keySet());
	}

	static Set<String> noValueIsZeroTypes()
	{
		return Collections.unmodifiableSet(NO_VALUE_IS_ZERO_TYPES);
	}

	static Map<String, String> inputs(String type)
	{
		Map<String, String> inputs = new LinkedHashMap<>();
		String prefix = type + ".";
		INPUT_TYPES.forEach((key, inputType) ->
		{
			if (key.startsWith(prefix) && key.indexOf('.', prefix.length()) < 0)
			{
				inputs.put(key.substring(prefix.length()), inputType);
			}
		});
		return inputs;
	}

	static Function<JsonObject, Node> factory(String type)
	{
		return FACTORIES.get(type);
	}
}
