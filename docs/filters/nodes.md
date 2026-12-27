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
| [nodes/item.md](./nodes/item.md) | What each item value gives, the prices of a noted stack, the despawn ticks, and the two ownership nodes. |
| [nodes/text.md](./nodes/text.md) | How the text nodes match, the group of a regex group, the limit on a regular expression, and the format node. |
| [nodes/style.md](./nodes/style.md) | The settings of each style node, and the despawn countdown. |
| [nodes/item-lookup.md](./nodes/item-lookup.md) | The GE value, the HA value, and the tradeable flag of an item that is not the stack. |
| [../npcs.md](../npcs.md) | The NPC values, the NPC styles, and the subject of a run. |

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
| logic | `logic.and`, `logic.or` | `a`, `b`, `c`, and more: boolean (see [And and Or](#and-and-or)) | boolean |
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
| NPC values | `npc.name`, `npc.id`, `npc.level`, `npc.size` | none | text or number |
| NPC flags | `npc.follower`, `npc.dead`, `npc.slayerTask`, and `npc.match` with the setting `npc` | none | boolean |
| NPC style | `npc.outline`, `npc.tile`, `npc.hide` | `when`: boolean | none |

The inventory nodes and the place nodes are in
[inventory.md](../inventory.md). The NPC nodes are in
[npcs.md](../npcs.md). `item.charges`, `item.chargesText`,
`item.canHaveCharges`, and `item.canDegrade` are in
[charges.md](../charges.md).

There is no colour constant, because no input takes a colour.

## And and Or

`logic.and` and `logic.or` take any number of wires.

- A port name is one to four lowercase letters, as the columns of a
  spreadsheet: `a` to `z`, then `aa`, `ab`, and so on. A wire into a
  port with another name is a load error.
- A port with no wire does not count. And gives `true` when it has one or
  more wires, and each wired input is `true`. Or gives `true` when one
  wired input is `true`.
- With no wire, And and Or give `false`.
- A file can have a gap, for example wires into `a` and `d` only. It
  loads and runs. The editor closes the gap (see
  [editor/window.md](../editor/window.md#a-node-on-the-canvas)).

## A missing value

- A boolean input with no wire reads `false`. So `logic.not` with no wire
  gives `true`. And and Or do not read their empty ports (see
  [And and Or](#and-and-or)).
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
| `npc.level` | the NPC has level 0 |
| `text.fromNumber` | the input has no value |
| `math.add`, `math.subtract`, `math.multiply`, `math.minimum`, `math.maximum` | an input has no value |
| `math.divide` | an input has no value, or the divide is by 0 |

## The menu nodes

`menu.deprioritise`, `menu.prioritise`, `menu.mute`, and `menu.textColour`
change the right-click menu of a stack. [menu.md](./menu.md) tells what each one does.
