# Inventory outlines and labels

A filter can draw an outline around an item in the inventory, the
equipment, or the bank, and a short label on it. On this page, an
"inventory item" is an item in one of these interfaces. The same graph
that styles a ground stack styles an inventory item.

## The nodes

| Node | `type` | Inputs | Settings |
| --- | --- | --- | --- |
| Inventory outline | `inventory.outline` | `when`: boolean | `colour` |
| Inventory label | `inventory.label` | `when`: boolean, `text`: text | `text`, `colour`, `position`: `bottomLeft`, `bottomRight`, or `topRight` |
| On ground | `item.onGround` | none | none. Output: boolean |

```json
{ "id": "outline", "type": "inventory.outline", "colour": "#AA00FF" }
{ "id": "tag", "type": "inventory.label", "text": "Rune", "colour": "#FFFFFF", "position": "bottomLeft" }
```

- The defaults are colour `#FFFF00`, text `Label`, and position
  `bottomLeft`.
- A text wired into `text` replaces the setting, as for `style.label`.
- `topLeft` is not a choice, because the game draws the quantity there.
  Any other `position` is a load error that names the node.
- The palette shows the two style nodes under the heading "Inventory", and
  "On ground" under the heading Item.
- The ground nodes do not draw in the inventory, and the inventory nodes
  do not draw on the ground.

## The values of an inventory item

An inventory item has the same values as a ground stack, with these
differences:

- The quantity is the quantity in the slot.
- It has no ownership, so `item.ownership` matches with `anyone` only, and
  `item.ownershipText` gives no value (see
  [filters/nodes.md](./filters/nodes.md#a-missing-value)).
- It has no despawn time, so `item.ticksToDespawn` gives no value.
- `item.onGround` is `false`. For a ground stack it is `true`. A value
  that the code builds with no `onGround` is a ground stack.

## The flow

The flow does not change. A `stop` filter that matches an inventory item
stops its group for that item, as on the ground. To keep a filter on the
ground only, add `item.onGround` to its condition. `logic.not` gives the
other meaning.

An inventory item never calls `FilterEngine.appeared`. So no counter or
variable changes, and no sound or notification comes from the inventory.
The inventory reads the state, as a normal run does.

## Where it draws

`InventoryOverlay` is a `WidgetItemOverlay`. It calls `showOnInventory()`,
`showOnEquipment()`, and `showOnBank()`, so it draws in:

- the inventory and its side panels: the bank side, the deposit box, the
  shop, the GE, the price checker, the seed vault, trade, and the POH
  costume side (Source),
- the equipment (`InterfaceID.WORNITEMS`) (Source),
- the bank and the shared bank (`Bankmain.ITEMS`, `SharedBank.ITEMS`)
  (Source).

`WidgetItemOverlay.render` clips each item to its parent widget (Source).

For each item, the overlay:

1. Skips a bank placeholder, which is an item whose
   `getPlaceholderTemplateId()` is not `-1`. A placeholder is not an item
   that the player has.
2. Asks `InventoryStyles` for the `Display` of the item ID and quantity.
3. Draws the outline image at `widgetItem.getCanvasBounds()`.
4. Draws the label with `FontManager.getRunescapeSmallFont()` and a
   `TextComponent`, which gives a shadow. Bottom left is at
   `(x - 1, y + height - 1)`, as Item Identification draws it. The right
   corners end at `x + width + 1`. The top corner puts the text below the
   top edge. The label is not cut, so the user keeps the text short.

## The two caches

**`InventoryStyles`** (package `tracker`) keeps one `Display` for each
item ID and quantity. It runs the filters on a miss only. It clears:

- at each `GameTick`, because a tick can change a counter,
- at each change of the filters (`setGroups`),
- when it holds 2,048 results. A bank holds at most about 1,400 items,
  so the limit is for safety only.

A new quantity is a new key, so a coin pickup runs the filters again at
once. The plugin needs no `ItemContainerChanged` subscription.

**`OutlineCache`** (root package) keeps up to 1,024 outline images, keyed
by ID, quantity, and colour. Past the limit, the image that was used
longest ago goes first. One image is 36 × 32 × 4 bytes, about 4.6 KB, so
the cache uses about 4.7 MB at most. It clears when the plugin stops.

It loads an image with `client.createItemSprite(id, quantity, 1, 0, 0,
false, Constants.CLIENT_DEFAULT_ZOOM)` and `toBufferedOutline(colour)`, as
`ItemManager.getItemOutline` does (Source). The plugin does not use
`getItemOutline`, because its cache holds 128 images only, and other
plugins share them. A bank with more than 128 outlined items then makes
its outlines again in each frame.

Both caches run on the client thread only. The overlays render on the
client thread (Source).

## The preview

With the preview on, the editor lists each item of the inventory after the
ground stacks, with "(inventory)" after its name. The text tells
"inventory outline #AA00FF" or "inventory label 'Rune'".

## What other plugins do

- **Inventory Tags** (core): a `WidgetItemOverlay` on the inventory and
  the equipment, not the bank. The outline is
  `itemManager.getItemOutline`. It keeps a cache of the tag of each item.
- **Item Identification** (core): a short text in the bottom-left corner,
  with the small font and a shadow. It also shows on the bank.
- **Custom Item Tags** (hub): the same shape as Item Identification.

## Not verified

- The client gives only the bank items that the bank view shows, not the
  items that are scrolled out of view.
- `getCanvasBounds()` follows an item that the user drags.
