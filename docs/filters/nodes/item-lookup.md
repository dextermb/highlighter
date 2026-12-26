# The item lookup nodes

The item lookup nodes read a value of an item that is not the stack. A
filter can then use the real price of a Nature rune in the profit of High
Alchemy, for example. The editor shows the nodes under the heading "Item
lookup", after "Item".

| Node | `type` | Output |
| --- | --- | --- |
| GE value | `lookup.gePrice` | number, or no value |
| HA value | `lookup.haPrice` | number |
| Tradeable | `lookup.tradeable` | boolean |

Each node has one setting, `item`, an item ID from 0 to 2,147,483,647. A
missing `item`, or a value out of that range, is a load error. A new node
names Nature rune, `ItemID.NATURERUNE`, because High Alchemy is the main
use. The editor shows the setting as a search field (see
[editor/item-field.md](../../editor/item-field.md)).

```json
{ "id": "nature", "type": "lookup.gePrice", "item": 561 }
```

## An example

```
item.haPrice ───────────────▶ profit.left    math.subtract
item.gePrice ──▶ cost.left    math.add
nature.out   ──▶ cost.right   lookup.gePrice, item 561
cost.out     ───────────────▶ profit.right
profit.out   ──▶ good.left    compare.greater, right 0
good.out     ──▶ tag.when     style.label
```

A stack with no GE price gives no value at `item.gePrice`, so `math.add`
gives no value, and the compare does not match. With "No value gives 0"
ticked on `item.gePrice`, the cost is the price of the rune only (see
[nodes.md](../nodes.md#no-value-gives-0)).

## The values

- `lookup.gePrice` is `ItemManager.getItemPrice`. A price of 0 gives no
  value, the same as `item.gePrice` (see [nodes.md](../nodes.md#the-item-values)).
- `lookup.haPrice` is `ItemComposition.getHaPrice()`, the same as
  `item.haPrice`.
- `lookup.tradeable` is `ItemComposition.isGeTradeable()`, the same as
  `item.tradeable`.
- A noted ID reads the unnoted item, as the item values do (see
  [notes.md](../../ground-items/notes.md)).
- An ID that the game does not have, at or above `Client.getItemCount()`,
  gives no GE value, an HA value of 0, and no for Tradeable.

## The facts

Each fact comes from the bytecode of `client` 1.13.10 (Source), unless it
has another label.

- `ItemManager.getItemPrice(id)` reads a price table in memory. RuneLite
  loads the table at start, and again every 30 minutes. The plugin sends
  no request of its own, so it needs no opt-in setting and no warning for
  a third-party server.
- `getItemPrice` obeys the RuneLite setting `useWikiItemPrices`, and uses
  the hardcore price on a `HARDCORE_MAIN` world.
- `getItemPrice` gives 1 for coins, 1,000 for a platinum token, and 0 for
  an item with no price. Through `ItemMapping`, it gives some items that
  you cannot trade the price of a tradeable item, for example a degraded
  Barrows piece. So "Tradeable" and "GE value" are two tests.
- `getItemPrice` and `getHaPrice` read the `ItemComposition`, so both run
  only on the client thread.
- The price table is an `ImmutableMap`, and each reload puts a new map in
  its place. So `ItemManager.search` is safe on the Swing thread.
- Not verified: which items have `isTradeable()` and `isGeTradeable()`
  different.

## When the values are read

The values are read at each run of the filters, not at load. So a lookup
price follows the 30-minute reload of RuneLite.

The price of the stack itself is from its spawn (see
[nodes.md](../nodes.md#the-item-values)). The two prices of one item are
different only when the reload occurs between the spawn and the run.

```
a ground stack or an inventory item          (client thread)
  FilterEngine(lookup) ──▶ lookup.gePrice ──▶ PluginItemLookup ──▶ ItemManager

the editor preview
  Swing:         FilterLoader.load(json) ──▶ Filter.lookupIds()
  client thread: the values of the stacks, and ItemLookup.snapshot(lookup, ids)
  Swing:         Preview.lines(loader, new FilterEngine(snapshot), json, values)
```

## The code

The `filter` package has the interface `ItemLookup`, with `gePrice`,
`haPrice`, and `tradeable` for an ID. `FilterEngine(ItemLookup)` gives it
to each `Evaluation`, and `new FilterEngine()` uses `ItemLookup.NONE`.
`ItemLookup.snapshot(lookup, ids)` copies the values of some IDs, for the
preview on the Swing thread. `PluginItemLookup`, in the root package, is
the implementation over `ItemManager`.

The tests use a fixed lookup in `ItemLookupTest`.
