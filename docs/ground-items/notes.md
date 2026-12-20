# Ground items: a note or the item itself

This page tells how a plugin can find if a ground item is a bank note or the
item itself. The source is `runelite-api` and `client` 1.13.10, and the
Javadoc of `ItemComposition`. The labels are defined in
[the docs index](../README.md#the-labels).

## The short answer

`TileItem` has no note flag. The ID of the stack is the only data. A noted
item has its own item ID, so read the `ItemComposition` of that ID:

```java
ItemComposition composition = itemManager.getItemComposition(tileItem.getId());
boolean noted = composition.getNote() != -1;
int unnotedId = noted ? composition.getLinkedNoteId() : tileItem.getId();
```

The core Ground Items plugin uses the same test. (Source)

## The methods

| Method | Javadoc | Value |
| --- | --- | --- |
| `getNote()` | "Gets a value specifying whether the item is noted." | `799` if noted, `-1` if not. |
| `getLinkedNoteId()` | "Gets the item ID of the noted or unnoted variant of this item." | For a noted item, the unnoted ID. For an unnoted item, the noted ID. |
| `getPlaceholderTemplateId()` | "Gets a value specifying whether the item is a placeholder." | `14401` if placeholder, `-1` if not. |
| `getPlaceholderId()` | "Gets the item ID of the normal or placeholder variant of this item." | The other variant. |

All four are on `net.runelite.api.ItemComposition`. (API)

`getLinkedNoteId()` goes in two directions. So do not call it without the
`getNote()` test first. On an unnoted item, it returns the noted ID, not the
item itself. (API)

## The constants

Use the gameval constants, not the numbers (see `AGENTS.md`):

| Constant | Value | Meaning |
| --- | --- | --- |
| `ItemID.TEMPLATE_FOR_CERT` | 799 | The value of `getNote()` for a noted item. |
| `ItemID.TEMPLATE_FOR_PLACEHOLDER` | 14401 | The value of `getPlaceholderTemplateId()` for a placeholder. |
| `ItemID.LOBSTER` | 379 | An unnoted item. |
| `ItemID.Cert.LOBSTER` | 380 | The noted variant of the same item. |

Gameval keeps the noted IDs in the nested class `ItemID.Cert`, and the
placeholder IDs in `ItemID.Placeholder`. (Source)

The Javadoc says that `getNote()` returns 799 or -1 only. So the test
`getNote() != -1` and the test `getNote() == ItemID.TEMPLATE_FOR_CERT` give
the same result. The core plugin and `ItemManager.canonicalize` use
`!= -1`. (API, Source)

## `ItemManager.canonicalize`

`net.runelite.client.game.ItemManager.canonicalize(int itemId)` returns one
ID for all variants of an item. The bytecode does these steps in this
order (Source):

1. If `getNote() != -1`, return `getLinkedNoteId()`.
2. If `getPlaceholderTemplateId() != -1`, return `getPlaceholderId()`.
3. If the ID is in the worn-item map, return the mapped ID.
4. Return the ID.

So `canonicalize` gives the unnoted ID, but it does not tell you that the
item was noted. A plugin that must know both must use `getNote()`, as in the
short answer.

## The thread

`ItemManager.getItemComposition` calls `client.getItemDefinition`. Read
item definitions on the client thread. The `ItemSpawned` handler runs on the
client thread, so read the composition there, one time for each stack, and
keep the result in the record. (Source)

Do not read the composition in the overlay. The overlay runs in each frame
(see `AGENTS.md`).

## What a tracker must store

A noted stack and an unnoted stack of the same item are two different
stacks, with two different IDs. Store these values for each stack:

| Value | From | Use |
| --- | --- | --- |
| `itemId` | `TileItem.getId()` | The real ID on the ground. Use it to match the despawn event. |
| `noted` | `getNote() != -1` | Show a note mark, or filter notes. |
| `unnotedId` | `getLinkedNoteId()` if noted | Use it for the name, the price, and the user lists. |

The core plugin keeps `id` (the real ID) and `itemId` (the unnoted ID) in its
`GroundItem`. It uses the unnoted ID for the price. (Source)

## Placeholders

A placeholder exists only in the bank. A player cannot drop one. So a ground
item is never a placeholder. (Not verified)

## Not answered

1. Does `getName()` of a noted item return the same name as the unnoted
   item, for example "Lobster"? The core plugin uses the name of the noted
   composition, and shows no note mark. (Not verified)
2. Does `isStackable()` return `true` for each noted item? (Not verified)
3. `ItemID.TEMPLATE_FOR_BOUGHT` (13189) also exists. What does it mark, and
   can such an item be on the ground? (Not verified)
4. Does `ItemManager.getItemPrice` of a noted ID give the price of the
   unnoted item? The core plugin does not trust this. It passes the unnoted
   ID. (Not verified)
