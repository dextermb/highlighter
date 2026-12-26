# The nodes

Each node has one output, `out`, or no output. Each input and output has a
type: `number`, `text`, or `boolean`. A number is a whole number (`long`).
An input of the type `any` takes a wire of each type. No output has the
type `any`.

`NodeCatalog` gives each type, its ports, and the default settings that the
editor uses for a new node.

## The ports

| Nodes | `type` | Inputs | Output |
| --- | --- | --- | --- |
| item values | `item.name`, `item.quantity`, `item.id`, `item.unnotedId`, `item.gePrice`, `item.haPrice`, `item.stackGeValue`, `item.stackHaValue`, `item.ticksToDespawn`, `item.ownershipText`, `item.charges`, `item.chargesText` | none | text or number |
| item flags | `item.noted`, `item.ownership`, `item.canHaveCharges`, `item.canDegrade` | none | boolean |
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
- `item.gePrice` is `ItemManager.getItemPrice`. `item.haPrice` is the High
  Alchemy price.
- `item.stackGeValue` and `item.stackHaValue` are the price times the
  quantity, as a `long`, so a large stack does not overflow.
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

## The text nodes

All text nodes that compare or match ignore case.

- `text.wildcard`: `*` matches any text, and `?` matches one character.
  The match does not go back, so it needs no work limit.
- `text.regex`: a Java regular expression, compiled once at load, with no
  case. A pattern that does not compile is a load error. `find()` is used,
  so the pattern can match part of the text.
- `text.regexGroup`: the same pattern rules as `text.regex`. It gives
  the text of one group, with the case of the input. Group 0 is the whole
  match. No match, or a group that is not in the match, gives no value.
- `text.toNumber`: removes the spaces at each end and each `,`, then
  reads an optional `-` and digits. Any other text, or a number that does
  not fit in a `long`, gives no value. So `1,234` from `text.format`
  reads back as 1234.
- `text.fromNumber` ("Number to text"): shows a number with digit groups,
  as `text.format` does, for example `1,234`. No value gives no value. So
  `text.toNumber` reads its text back.

### The group of a regex group

`group` is a number from 0 to the number of groups in the pattern. The
loader checks it against `Matcher.groupCount()`, so a bad group is a load
error:

```
Node 'count' has a 'group' of 3, but its pattern has 1 group
```

A group name is not possible. Java 11 cannot list the names of a
pattern, so a bad name shows only at run time.

```
name.out    ──▶ count.text     pattern "\(t(\d)\)", group 1
count.out   ──▶ format.a       template "{a} left"
format.out  ──▶ tag.text       ──▶ "4 left" on "Amulet of glory (t4)"

name.out    ──▶ wear.text      pattern "(\d+)$", group 1
wear.out    ──▶ number.text    text.toNumber
number.out  ──▶ most.left      compare.lessOrEqual, right 25
most.out    ──▶ tag.when       ──▶ a label on "Ahrim's hood 25"
```

### The limit on a regular expression

A regular expression can take a very long time on some input, and a filter
runs on the client thread. So the matcher reads its input through
`LimitedText`, a `CharSequence` that counts each `charAt` call. After
100,000 calls it stops the match. `text.regex` then gives `false`, and
`text.regexGroup` gives no value. `Filter.getRuntimeErrors()` names the
node.

The test uses `^(a|a)+\1x` on 30 `a` characters and `!`. JDK 17 runs the
usual example `(a+)+b` fast, but a back-reference stops that optimisation.

There is no cache of results for each text. The limit bounds each run, and
a cache would have no size limit.

### The format node

`text.format` builds a text from the values of other nodes. Each of `{a}`,
`{b}`, `{c}`, and `{d}` in the `template` takes the value of that input.

```
name.out   ──▶ format.a        template "{a} ({b} gp)"
alch.out   ──▶ format.b        ──▶ "Nature rune (1,234 gp)"
format.out ──▶ label.text
```

- A number shows with digit groups: `1,234,567`.
- A boolean shows as `true` or `false`.
- An input with no wire, or with no value, shows as empty text.
- Text in `{ }` that does not name `a` to `d` stays as it is.

## The style nodes

| Node | `type` | Settings |
| --- | --- | --- |
| text colour | `style.textColour` | `colour` |
| text background | `style.textBackground` | `colour`, `opacity` from 0 to 100 |
| border | `style.border` | `colour`, `width` from 1 to 10 |
| ground marker | `style.groundMarker` | `fillColour`, `fillOpacity` from 0 to 100, `outlineColour` |
| label | `style.label` | `text`. A text wired into the input `text` replaces it. |
| hide label | `style.hideLabel` | `hide`: `"label"`, or `"labelAndBeam"` for the label and the beam |
| loot beam | `style.lootBeam` | `colour` |
| icon | `style.icon` | none: shows the item image next to the label |
| despawn countdown | `style.despawnCountdown` | `show`: `"seconds"`, `"ticks"`, or `"pie"`. `position`: `"start"` or `"end"` of the label. `colour` |
| sound | `style.sound` | `soundId` from 0 to 65535. `volume`, a percent from 1 to 100. A missing `volume` reads as 75. |
| notification | `style.notification` | `message`. A text wired into the input `text` replaces it. |

- A colour is text such as `"#FF00FF"`.
- An opacity is a percent, because a user who edits the file can read a
  percent easily.
- A value out of its range is a load error.
- The sound and the notification come once for each stack.
- The editor shows `soundId` as a search field with a Play button, and
  `volume` as a slider (see [editor/sound-field.md](../editor/sound-field.md)).
  The file holds the numbers only.
- `SoundVolume.toClient` changes the percent to the volume of the client,
  0 to 127: `round(percent × 127 / 100)`. So 100 is 127, and 75 is 95.
- The loot beam uses the model and the animation of the light beam of the
  core Ground Items plugin: model 5809 with colour 6371 changed, and
  `AnimationID.ENAKH_LIGHT_STREAMING`. The core `Lootbeam` class is not
  public, so `Beams` makes its own `RuneLiteObject` for each stack.

## The despawn countdown

`style.despawnCountdown` shows the time left before the stack despawns,
in the label box, at the start or at the end of the text. Its colour is
the setting `colour`.

| `show` | 300 ticks | 75 ticks |
| --- | --- | --- |
| `seconds` | `3:00` | `45s` |
| `ticks` | `300` | `75` |
| `pie` | a full pie | a part of the pie |

- The seconds are `ceil(ticks × 0.6)`. From one minute, the text is
  minutes and seconds. Below one minute, it is the seconds and `s`.
- The pie is the `ProgressPieComponent` of RuneLite, 10 pixels wide, as
  the core Ground Items plugin draws it. It is full at the first tick that
  the plugin sees the stack, and empty at the despawn. So a stack that is
  on the ground when the plugin starts shows a full pie at that time. The
  API gives no tick for the spawn of a stack.
- The countdown changes once each tick, not each frame. The tracker counts
  in ticks only (see [architecture.md](../architecture.md#the-events)).
- A stack with no timer, for example a world spawn, shows no countdown.
  Its label still shows.
- The filters set only the settings of the countdown. The overlay reads
  the ticks left from the tracker, so the countdown does not make the
  filters run again.
- `CountdownText` gives the text and the fraction of the pie. It has no
  I/O, so the unit tests reach it.

## The menu nodes

`menu.deprioritise`, `menu.prioritise`, `menu.mute`, and `menu.textColour`
change the right-click menu of a stack. [menu.md](./menu.md) tells what each one does.
