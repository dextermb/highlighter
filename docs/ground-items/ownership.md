# Ground items: ownership

This page tells who owns a ground item, who can see it, and what a plugin
can know about the player who dropped it. The labels are defined in
[the docs index](../README.md#the-labels).

## The values

`TileItem.getOwnership()` returns one of four constants. (API)

| Constant | Value | Meaning | Measured with |
| --- | --- | --- | --- |
| `OWNERSHIP_NONE` | 0 | No owner. | World spawns, and ashes with a timer |
| `OWNERSHIP_SELF` | 1 | The local player owns the stack. | Loot, and drops from the inventory |
| `OWNERSHIP_OTHER` | 2 | A player outside the group owns the stack. | A drop of an ironman outside the group |
| `OWNERSHIP_GROUP` | 3 | A member of the group of a group ironman owns the stack. | A drop of a group member |

The Javadoc gives no meaning. The meanings come from the names and from a
comment in the core plugin (Source), and a test in the game saw each value
on the expected kind of stack (Measured, see
[measurements.md](./measurements.md)).

- **No owner does not mean no timer.** World spawns have no timer, but
  ashes with `OWNERSHIP_NONE` had a timer of 49 ticks (Measured).
- **The client sets the ownership when the stack appears.** The core plugin
  uses the value from `ItemSpawned` since commit `413775860` (2024-05-08):
  "Now the ownership is determined at spawn time". (Source)
- **`OWNERSHIP_GROUP` needs no workaround.** Commit `e22d9374e`
  (2024-09-29) removed "the gim ownership workaround as this has been fixed
  by Jagex". (Source)

## How the core plugin uses ownership

The core plugin has an "Ownership filter" setting with three modes. The
source comment in `GroundItemsPlugin.shouldDisplayItem` is (Source):

```
All      -> none | self | other | group
Drops    -> self | group
Takeable -> none | self | group | (if a main then other)
```

- **Account type.** "Takeable" reads `client.getVarbitValue(VarbitID.IRONMAN)`
  (varbit 1777). A value of `0` is a normal account, which can take an
  item of another player. Any other value is an ironman type, which cannot.
  (Source) The varbit is `0` for a short time after a login or a world hop,
  also on an ironman (Measured, see
  [client-signals.md](../client-signals.md#the-account-type)).
- **Notifications and loot beams.** The core plugin shows these only for
  stacks that pass the ownership filter. (Source)

## Who dropped a stack

`TileItem` has no field for the player who dropped a stack. Its only owner
data is `getOwnership()`. (API)

A plugin can read the names of the group: `client.getClanSettings(
ClanID.GROUP_IRONMAN).getMembers()` gives a `ClanMember` with `getName()`.
(API) But a plugin cannot join a name to a stack from the ground alone:

- A drop of another player appears only when it becomes public, 100 ticks
  after the drop (Measured). The player can be far away by then.
- Loot appears on the tile of the monster, not on the tile of the player.
- In a crowd, many players stand near one stack.

The hub plugin `who-dropped-it` solves this in another way (Source):

1. Each client detects its own drops. A drop needs a "Drop" click, a
   decrease in the inventory, and a new stack with `OWNERSHIP_SELF`.
2. The client sends each drop (item, quantity, world, and tile) to the
   other members of its RuneLite Party, through `PartyService`.
3. A member shows a name only when a matching stack is on its own ground.

So it works only when each player runs the plugin in the same RuneLite
Party. It does not know about loot, or about a player who does not run it.
See [existing-plugins.md](./existing-plugins.md#who-dropped-it).

## Private items and the visible time

Ownership tells who owns a stack. Two other values tell who can see it:

- `getVisibleTime()` is the tick when other players can see the stack.
- `isPrivate()` is `true` for a stack that other players never see.

The core overlay colours the despawn timer with these rules (Source):

| Case | Timer colour |
| --- | --- |
| `isPrivate()` is `true` | Green (private) until the stack despawns. |
| The visible time is in the future | Green (private). |
| The visible time is in the past | Yellow (public) until the stack despawns. |

Commit `87a454b7a` (2024-04-17) says: "Untradable items have vistime=0".
(Source) The client now gives an untradeable drop `isPrivate()` = `true`,
and a visible time equal to the tick of the drop, not 0 (Measured). So
`isPrivate()` is the test to use.

Other players see a tradeable drop only from its visible time. A spade from
an ironman outside the group, and a jug from a group member, both appeared
with `visibleIn=0` and 200 ticks left (Measured). So a group member
probably does not see the drop of another member during its private ticks.
(Not verified, because the time of the drop is not in the log.)

## The ownership setting

The plugin setting "Ground items owned by" (config group `highlighter`,
key `groundItemOwnership`) is the default ownership of each filter. It
uses the rules of the "Owned by" node (see
[nodes/item.md](../filters/nodes/item.md#the-ownership)):

| Option | Lets through |
| --- | --- |
| Mine (the default) | `OWNERSHIP_SELF` |
| Mine and my group | `OWNERSHIP_SELF`, `OWNERSHIP_GROUP` |
| Anyone's | each value, also a world spawn with no owner |

- For one stack, a filter that the setting stops does not run. The next
  filter runs as usual (see
  [filters/README.md](../filters/README.md#the-ownership-setting)).
- A filter that holds an `item.ownership` or an `item.ownershipText` node
  runs on each stack. Its node decides, so a user adds one of these nodes
  for each other case. The node needs no wire to count.
- An item in the inventory, the equipment, or the bank has no ownership
  value, so the setting lets it through. NPCs do not change.
- A change of the setting runs the filters again for each stack on the
  ground at once.

## Not verified

1. Which other stacks have `OWNERSHIP_NONE`, apart from world spawns and
   ashes?
2. Does the client set `isPrivate()` for private items other than an
   untradeable drop?
3. What do varbit `IRONMAN` values other than `0` and `4` mean? See
   [client-signals.md](../client-signals.md#the-account-type).
