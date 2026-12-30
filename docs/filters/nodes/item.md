# The item values

This page tells what the item value nodes and the two ownership nodes
give. Each one reads a value of the stack and has no input. The ports are
in [nodes.md](../nodes.md#the-ports), and the rules for a missing value
are in [nodes.md](../nodes.md#a-missing-value).

## The values

The plugin reads the values of a stack once, when it appears.

- The name and the prices come from the unnoted item, so a noted stack has
  the name and the price of the item itself (see
  [notes.md](../../ground-items/notes.md)). `item.noted` tells which it is.
- `item.gePrice` is `ItemManager.getItemPrice`. An item with no price,
  for which `getItemPrice` gives 0, gives no value. So "GE value less
  than 100" does not match it, unless "No value gives 0" is ticked (see
  [nodes.md](../nodes.md#no-value-gives-0)). `item.haPrice` is the High
  Alchemy price, and is always a number.
- `item.stackGeValue` and `item.stackHaValue` are the price times the
  quantity, as a `long`, so a large stack does not overflow. With no GE
  price, `item.stackGeValue` gives no value.
- `item.tradeable` is `ItemComposition.isGeTradeable()` of the unnoted
  item: yes for an item that you can sell on the Grand Exchange. Some
  items that you cannot trade still have a price, because RuneLite gives
  them the price of a tradeable item (see
  [item-lookup.md](./item-lookup.md#the-facts)). So the flag
  and the price are two tests.
- `item.ticksToDespawn` gives the ticks left before the stack despawns, and
  no value for a stack with no timer. An owned stack despawns one tick
  before its despawn time, and a stack with no owner at its despawn time
  (see [measurements.md](../../ground-items/measurements.md#despawn)).
- `item.charges` and `item.chargesText` give the charges of one item.
  [charges.md](../../charges.md) tells where the count comes from, and
  what each node gives for an unlimited item.

## The ownership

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

A filter that holds either of the two ownership nodes is not subject to
the plugin setting "Ground items owned by" (see
[ownership.md](../../ground-items/ownership.md#the-ownership-setting)).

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
[ownership.md](../../ground-items/ownership.md#who-dropped-a-stack)).
