# Ground items: the menu

This page tells what a plugin can change in the right-click menu of a
ground item, and what the plugin hub accepts. The facts come from the
RuneLite source, the hub manifests, and the hub pull requests on
2026-12-20.

## The API

- **The order of the array.** `Menu.getMenuEntries()` gives the entries
  from the bottom of the menu to the top. The last entry is the top entry,
  and the top entry is the left-click option. (Source: `loot-filters` and
  `seed-priority` both use `entries[length - 1]` as the top.)
- **Move down.** `MenuEntry.setDeprioritized(true)` tells the client to
  sort the entry "below the other menu entries". So the entry goes below
  "Walk here". (API)
- **`PostMenuSort`.** The client posts this event "after the menu is
  sorted, but before clicks are processed". It comes only when the menu is
  not open. (API) A deprioritised entry is thus already at the bottom when
  the event comes. (Not verified)
- **A change of order.** A plugin changes the order with
  `Menu.setMenuEntries(entries)`. It must not do this when the menu is
  open, because the client does not build the menu again while it is open.
  (Source: `MenuEntrySwapperPlugin.onPostMenuSort`)
- **The ground item entries.** The types are `GROUND_ITEM_FIRST_OPTION` to
  `GROUND_ITEM_FIFTH_OPTION`, `EXAMINE_ITEM_GROUND`, and
  `WIDGET_TARGET_ON_GROUND_ITEM`. `getIdentifier()` is the item ID, and
  `getParam0()` and `getParam1()` are the scene X and Y of the tile.
  (Source)
- **The place of the item entries.** That the entries of all items under
  the mouse are one contiguous block, and where that block is relative to
  NPCs, objects, and "Walk here", is Not verified.

## The rules

- Jagex forbids a new menu entry that sends an action to the server. A
  change of order adds no entry. (`AGENTS.md`)
- The RuneLite list of rejected features forbids "Conditional menu entry
  removing", because it "can be overpowered in some cases". The list has
  no rule about the order of the menu, about a sort, or about a priority.
  (Read on 2026-12-20.)
- So a hub plugin that wants to hide an item from the menu can only move
  its entries down. A hub plugin can also move entries up, as the next
  section shows.

## What other plugins do

### The core Ground Items plugin

- For a hidden item that is not highlighted, it calls
  `setDeprioritized(true)` in `onMenuEntryAdded`. It moves entries down.
  It does not remove them. (Source)
- In `onClientTick`, it merges equal entries into one entry with the text
  "x N". It does not change the order of the entries. (Source)
- It has no feature that moves an entry up.

### `loot-filters`

- Each rule can set `menuSort`, a whole number. The default is 0. The
  config item "Menu sort priority" sets it for the list of highlighted
  items. (Source)
- In `onClientTick`, when the menu is not open,
  `MenuEntryComposer.sortEntries` finds the first contiguous block of
  ground item entries. It sorts only that block, by `menuSort`, from low
  to high. Entries outside the block do not move. (Source)
- Because the client shows the array in reverse, an item with a higher
  `menuSort` goes higher in the menu. When the item block is at the top
  of the menu, that item becomes the left-click option. (Source)
- The sort came in v1.6.2, commit `3f5a4836` ("add sort display option").
  Plugin-hub pull request #7655 shipped it. A hub maintainer merged it on
  2025-03-18. The pull request has no reviewer comment about the sort.
- The hub commit of `loot-filters` on 2026-12-20, `21fc0b8`, still has the
  sort.

### `seed-priority`

- In `onPostMenuSort`, when the menu is not open and the player uses a
  seed or a farming item, it finds the best "Use" entry on a farming
  destination. It then swaps that entry with the top entry of the whole
  menu. (Source)
- So it moves an entry above entries of other types, for example a player
  or a ground item. It does this only for a "Use" entry on a farming
  target.
- Plugin-hub pull request #17885 added it on 2026-10-05.

### `slayer-drop-prioritizer`

- It has a "Hide" mode that removes the entries of some items, and a
  "Deprioritize" mode that rebuilds the order of the menu. (Source)
- The hub marks it `disabled=unmaintained`. It is not a model to copy,
  because its "Hide" mode removes entries.

### This plugin

"Move down in menu" and "Move up in menu" follow the two accepted rows
of the next table (see [menu.md](../filters/menu.md)). A test in the game
on 2026-12-20 showed these results (Measured):

- A prioritised item goes to the top of the item entries, and a left
  click takes it when the item entries are at the top of the menu.
- An NPC entry does not move.
- An item that is both prioritised and deprioritised goes below "Walk
  here".
- A muted item that moves up keeps its colour and its hover colour.
- An open menu does not change when a new item appears.
- With the filter off, the menu has the order of the client.

The test did not record where the item entries are relative to NPCs and
objects. That fact is still Not verified.

## What the precedents allow

| Change | Precedent | Status |
| --- | --- | --- |
| Move an item entry below "Walk here" | the core plugin, `loot-filters` | Accepted |
| Sort item entries inside the item block | `loot-filters` `menuSort` | Accepted (merged, no comment) |
| Move an item entry above an NPC, an object, or a player | none for ground items | No precedent |
| Remove an item entry | none on the hub that is active | Forbidden |
