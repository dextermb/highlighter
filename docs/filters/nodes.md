# The nodes

Each node has one output, `out`, or no output. Each input and output has a
type: `number`, `text`, or `boolean`. A number is a whole number (`long`).
An input of the type `any` takes a wire of each type. No output has the
type `any`.

`NodeCatalog` gives each type, its ports, and the default settings that the
editor uses for a new node.

## The pages

| Page | Read it when you need |
| --- | --- |
| [nodes/text.md](./nodes/text.md) | How the text nodes match, the group of a regex group, the limit on a regular expression, and the format node. |
| [nodes/style.md](./nodes/style.md) | The settings of each style node, and the despawn countdown. |
| [nodes/item-lookup.md](./nodes/item-lookup.md) | The GE value, the HA value, and the tradeable flag of an item that is not the stack. |

## The ports

| Nodes | `type` | Inputs | Output |
| --- | --- | --- | --- |
| item values | `item.name`, `item.quantity`, `item.id`, `item.unnotedId`, `item.gePrice`, `item.haPrice`, `item.stackGeValue`, `item.stackHaValue`, `item.ticksToDespawn`, `item.ownershipText`, `item.charges`, `item.chargesText` | none | text or number |
| item flags | `item.noted`, `item.ownership`, `item.canHaveCharges`, `item.canDegrade`, `item.tradeable` | none | boolean |
| item lookup | `lookup.gePrice`, `lookup.haPrice`, each with the setting `item` | none | number |
| item lookup | `lookup.tradeable`, with the setting `item` | none | boolean |
| place | `item.onGround`, `item.inBank`, `item.inInventory`, `item.equipped` | none | boolean |
| constants | `number`, `text`, `boolean`, each with the setting `value` | none | its type |
| compare | `compare.equals`, `.notEquals`, `.greater`, `.greaterOrEqual`, `.less`, `.lessOrEqual` | `left`, `right`: number | boolean |
| logic | `logic.and`, `logic.or` | `a`, `b`: boolean | boolean |
| logic | `logic.not` | `in`: boolean | boolean |
| text | `text.contains`, `text.startsWith`, `text.endsWith` | `text`, `part`: text | boolean |
| text | `text.equals` | `left`, `right`: text | boolean |
| text | `text.wildcard`, `text.regex`, each with the setting `pattern` | `text`: text | boolean |
| text | `text.regexGroup`, with the settings `pattern` and `group` | `text`: text | text |
| text | `text.toNumber` | `text`: text | number |
| text | `text.fromNumber` | `number`: number | text |
| text | `text.format`, with the setting `template` | `a`, `b`, `c`, `d`: any | text |
| math | `math.add`, `.subtract`, `.multiply`, `.divide`, `.minimum`, `.maximum` | `left`, `right`: number | number |
| state | `state.counter` | `count`: boolean | number |
| state | `state.variable` | `set`: boolean, `value`: number | number |
| style | `style.label`, `style.notification` | `when`: boolean, `text`: text | none |
| style | the other `style.*` nodes | `when`: boolean | none |
| menu | `menu.deprioritise`, `menu.prioritise`, `menu.mute`, `menu.textColour` | `when`: boolean | none |
| inventory | `inventory.outline` | `when`: boolean | none |
| inventory | `inventory.label` | `when`: boolean, `text`: text | none |

The inventory nodes and the place nodes are in
[inventory.md](../inventory.md). `item.charges`, `item.chargesText`,
`item.canHaveCharges`, and `item.canDegrade` are in
[charges.md](../charges.md).

There is no colour constant, because no input takes a colour.

## The item values

The plugin reads the values of a stack once, when it appears.

- The name and the prices come from the unnoted item, so a noted stack has
  the name and the price of the item itself (see
  [notes.md](../ground-items/notes.md)). `item.noted` tells which it is.
- `item.gePrice` is `ItemManager.getItemPrice`. An item with no price,
  for which `getItemPrice` gives 0, gives no value. So "GE value less
  than 100" does not match it. `item.haPrice` is the High Alchemy price,
  and is always a number.
- `item.stackGeValue` and `item.stackHaValue` are the price times the
  quantity, as a `long`, so a large stack does not overflow. With no GE
  price, `item.stackGeValue` gives no value.
- `item.tradeable` is `ItemComposition.isGeTradeable()` of the unnoted
  item: yes for an item that you can sell on the Grand Exchange. Some
  items that you cannot trade still have a price, because RuneLite gives
  them the price of a tradeable item (see
  [nodes/item-lookup.md](./nodes/item-lookup.md#the-facts)). So the flag
  and the price are two tests.
- `item.ticksToDespawn` gives the ticks left before the stack despawns, and
  no value for a stack with no timer. An owned stack despawns one tick
  before its despawn time, and a stack with no owner at its despawn time
  (see [measurements.md](../ground-items/measurements.md#despawn)).
- `item.charges` gives the charges of one item, from a table of
  exceptions and then the number in parentheses at the end of the
  unnoted name. For example, 0 for "Amulet of glory" and 4 for "Amulet of
  glory(4)". An unlimited item, or an item with no known count, gives no
  value. `item.chargesText` gives "Infinity" for an unlimited item (see
  [charges.md](../charges.md)).

Two nodes read the ownership of a stack. The editor calls them "Owned by"
and "Ownership text". Both are under the heading Item, because each one
reads a value of the stack and has no input.

`item.ownership` ("Owned by") gives yes or no:

```json
{ "id": "owner", "type": "item.ownership", "mine": true, "group": true, "anyone": false }
```

| Option | Matches `getOwnership()` |
| --- | --- |
| `mine` | `OWNERSHIP_SELF` |
| `group` | `OWNERSHIP_GROUP` |
| `anyone` | every value, also a world spawn with no owner |

`item.ownershipText` ("Ownership text") gives one word, for a label through
`text.format`. It has no settings.

| `getOwnership()` | Text |
| --- | --- |
| `OWNERSHIP_SELF` | `Mine` |
| `OWNERSHIP_GROUP` | `My group` |
| `OWNERSHIP_OTHER` | `Other player` |
| `OWNERSHIP_NONE` | `No owner` |

`Mine` and `My group` are the same words as the options of "Owned by". A
stack with no ownership value gives no value. With `text.equals`, the word
also makes a condition that "Owned by" cannot make, for example
`Other player` only.

A filter for one named player is not possible, because a stack does not
say who dropped it (see
[ownership.md](../ground-items/ownership.md#who-dropped-a-stack)).

## A missing value

- A boolean input with no wire reads `false`. So `logic.not` with no wire
  gives `true`.
- A compare node or a text node with a missing value gives `false`.
  `text.regexGroup` and `text.toNumber` give no value in its place.
- A math node with a missing value gives no value. `math.divide` by 0 also
  gives no value. A divide drops the remainder.
- A style node whose `when` is not `true` does nothing.

## No value gives 0

A node that can give no value has the setting `noValueIsZero`. The editor
shows it as the checkbox "No value gives 0".

```json
{ "id": "price", "type": "item.gePrice", "noValueIsZero": true }
```

- When the setting is `true`, the node gives 0 in place of no value. A
  node with a text output gives `"0"`.
- The setting is `false` by default. A file without the key reads as
  `false`, so an old filter does not change. A value that is not `true`
  or `false` is a load error.
- The rule is on the output of the node. A math node with a missing input
  gives 0, not the value of its other input. So "GE value + HA value"
  gives 0 for an item with no GE price. To get the HA value, tick the
  checkbox on the GE node.
- An item with unlimited charges keeps no value at `item.charges`, and
  `"Infinity"` at `item.chargesText`. So "Charges at most 1" does not
  match it.
- `text.regexGroup` and `item.ownershipText` give words, so they have no
  checkbox. A regex group usually goes into `text.toNumber`, which has
  one.

| Node | No value when |
| --- | --- |
| `item.gePrice`, `item.stackGeValue`, `lookup.gePrice` | the item has no GE price |
| `item.ticksToDespawn` | the stack has no timer |
| `item.charges`, `item.chargesText` | the item has no known count |
| `state.variable` | no stack has set it |
| `text.toNumber` | the text is not a whole number |
| `text.fromNumber` | the input has no value |
| `math.add`, `math.subtract`, `math.multiply`, `math.minimum`, `math.maximum` | an input has no value |
| `math.divide` | an input has no value, or the divide is by 0 |

## The menu nodes

`menu.deprioritise`, `menu.prioritise`, `menu.mute`, and `menu.textColour`
change the right-click menu of a stack. [menu.md](./menu.md) tells what each one does.
