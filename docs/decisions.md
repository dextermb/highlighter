# Decisions

This page gives the reason for each main choice in the design, and the
option that was rejected when the choice was close.

## The filters

1. **A node graph, not stacked blocks.** A node graph can keep state, and
   Watchdog shows that a hub plugin can have one (see
   [existing-plugins.md](./ground-items/existing-plugins.md#watchdog)).
2. **A text form of each graph.** Each filter is a JSON file that users
   can import, or edit in a text editor.
3. **Our own node graph.** We wrote the model, the evaluator, and the
   editor. Rejected: a copy of the Watchdog package. Watchdog pushes values
   on change, but this design pulls the values of one stack, so our
   package is smaller.
4. **Many nodes of one type.** A graph can hold any number of nodes of one
   type. Each node has its own `id`.
5. **Pass or stop.** Each filter is `pass` (the next filter runs) or `stop`
   (no more filters of its group run for that stack, see decision 47).
6. **The lower filter wins.** `loot-filters` uses the same rule, so its
   users know it. Rejected: "the higher filter wins".
7. **Wildcards and regular expressions.** The text nodes include a regular
   expression, with a limit of 100,000 steps on each match. There is no
   cache of results, because the limit bounds each run and a cache would
   have no size limit.
8. **Ownership has three options.** Mine, My group, and Anyone's. A filter
   for one named player is not possible, because a stack does not say who
   dropped it.
9. **Hide from the menu means move down.** The hub rules forbid the
   removal of menu entries, so "Move down in menu" moves them below "Walk
   here". "Move up in menu" is the opposite, inside the item entries (see
   decision 39).
10. **No import from the core Ground Items plugin.** The plugin does not
    make a first filter from the lists of the core plugin.
11. **Few settings on the alert and menu nodes.** The loot beam has a
    colour only, the icon shows the item image, a sound has an ID, a
    notification has a message, and a menu node has a colour or a number at
    most. Each is the smallest setting that does the job.
12. **An opacity is a percent.** A user who edits the file reads a percent
    more easily than a value from 0 to 255.
13. **No colour constant.** No input takes a colour, so the node would have
    no use.
14. **A separate node formats a text.** `text.format` builds a text from
    the values of other nodes, and a label or a notification takes that
    text through a wire, because the text can also feed other nodes, for
    example `text.contains`.
    Rejected: a template on the label node, which needs fewer nodes for a
    simple label.
15. **The overlay draws only what a filter sets.** A stack that no filter
    styles shows nothing, so the plugin works next to the core Ground Items
    plugin.

## State

16. **Each filter sets its own scope:** `logout`, `bank`, `session`, or
    `persisted`. A missing scope is a load error, so that a user chooses
    one.
17. **Persisted state is for each account,** and waits for
    `RuneScapeProfileChanged`, because no account is known at the login
    screen.
18. **A world hop does not clear `logout` state.** A hop does not go
    through `LOGIN_SCREEN`, so this needs no extra code.
19. **`bank` means the bank, a deposit box, or the shared bank.**
20. **Only a new stack changes state.** A normal run reads the state but
    does not change it, because the plugin runs each graph again at each
    tick and each change of the filters.
21. **JSON files, not SQLite.** `sqlite-jdbc` loads native code through
    JNI, which the hub forbids. A driver also does its own file I/O
    outside `Filepath`. The state is a few numbers for each filter.

## Storage

22. **Filters are files in the plugin data folder,**
    `~/.runelite/plugin-data/highlighter/`, one file for each filter.
    RuneLite gives plugins `plugin-data`, not `plugins` (see
    [plugin-files.md](./plugin-files.md)).
23. **The plugin polls each second.** Rejected: `WatchService`, because it
    needs `Filepath.Unchecked`.
24. **Order and on/off are in `order.json`, next to the filters.**
    Rejected: the RuneLite config, because it moves with the RuneLite
    profile and the filter files do not, so the two could disagree.
25. **The plugin has no config.** Each setting is in a filter file or in
    `order.json`.

## The runtime

26. **One record for each stack.** A filter reads each stack on its own,
    so the tracker keeps one record for each `TileItem`.
27. **The result once, at each change.** A filter runs when a stack
    changes, not in the overlay. `loot-filters` does the same.
28. **Ticks only.** The tracker counts all time in game ticks, not with the
    wall clock. The core plugin mixes the two.
29. **Each tick runs every stack.** A scene holds few stacks, so a list of
    the stacks that read the time is not worth its code.
30. **The last save ends.** `shutDown()` calls `shutdown()`, not
    `shutdownNow()`, so that the last save of `persisted` state ends. It
    does not wait for it.

## The editor

31. **A preview that the user can turn on and off.** The editor shows the
    result of the open graph for each stack on the ground now.
32. **A drag, with a double-click as a second way.** The design of the
    sidebar and the editor shows a drag. So the sidebar moves a filter with
    a drag of its handle, and the palette adds a node with a drag to the
    canvas. A double-click on a palette type also adds a node, because a
    drag is slow for many nodes.
33. **A filter delete asks first, and takes the saved state.** A dialog
    asks, then the file goes for good. Rejected: a `deleted/` folder. The
    state files of each account go too, so a new filter with the same file
    name does not start with old counters.
34. **Two ownership nodes, both under Item.** "Owned by" (`item.ownership`)
    gives yes or no, and "Ownership text" (`item.ownershipText`) gives a
    word for a label. The yes/no node does not move to Logic: the Logic
    nodes combine inputs, and the heading comes from the type id, so a move
    breaks each saved filter. The names tell the two nodes apart, and the
    palette shows them side by side. The name "Owner" was rejected, because
    it reads as the name of a player.

## The menu

35. **Mute and menu text colour set one property.** "Mute menu text" is the
    grey `#808080`, and "Menu text colour" is any colour. So the lower
    filter wins, as for each other style. Rejected: mute always wins,
    because that is a second rule that a user must learn.
36. **The option and the name change colour.** A muted entry then looks
    fully faded. Rejected: the name only, which is the default of the core
    Ground Items plugin.
37. **Our menu colour comes after the core plugin.** The colour comes in
    `MenuOpened`, after the core plugin colours a name, and its text has
    no closing tag, so the core plugin can still read it.
38. **No colour on the hovered entry.** The entry under the mouse keeps the
    hover colour of the game, so the user can see which entry a click
    takes. The top-left text with the menu closed is the entry under the
    mouse, so it keeps its usual colours too.
39. **Move up only among the item entries.** The sort never moves an item
    across an entry of another type, so an item never goes above an NPC, an
    object, a player, or "Walk here". `loot-filters` does the same, and the
    hub accepts it (see [menu.md](./ground-items/menu.md)). A move above an
    NPC or an object has no precedent for ground items.
40. **A new node for move up.** `menu.prioritise` is a new type, so each
    saved filter with `menu.deprioritise` still loads. Rejected: one node
    with an "up" or "down" setting, which needs a migration of each saved
    file.
41. **A priority from 1 to 100, with no wire.** A higher number goes higher.
    No negative number, because "Move down in menu" already moves an item
    down. A wired number, for example the stack value, can come later
    without a break of a saved file.
42. **Move down wins, and two stacks take the highest priority.** A
    deprioritised entry is not sorted. An entry cannot tell which of two
    stacks of one item on one tile it takes, so it gets the highest
    priority of the two.

## The sound field

43. **The names come from `SoundEffectID`.** The class
    `net.runelite.api.gameval.SoundEffectID` has a name for almost each
    sound: 13,562 names for the IDs 0 to 13682, in `runelite-api` 1.13.10.
    Rejected: the OSRS Wiki list of sound IDs. It stops at 26 February
    2025, and its licence does not let the plugin copy it.
44. **A resource file, not reflection.** The hub forbids reflection, so
    the plugin cannot read the fields of the class at run time.
    `scripts/sound-names.sh` writes the names into `sounds.tsv`, and the
    file is in the repository (see
    [development.md](./development.md#the-sound-names)). Rejected: a Gradle
    task that writes the file at build time, because the hub builds the
    plugin, and a custom task makes the review harder.
45. **Play plays when the game sounds are muted.** The Play button uses
    `playSoundEffect(id, SoundEffectVolume.MEDIUM_HIGH)`. The Javadoc says
    that this overload plays "even if the player's sound effect volume is
    muted", and uses the volume of the player when it is not muted. So a
    user always hears the sound that they test. The alert of a Sound node
    still uses `playSoundEffect(id)`.
46. **The file keeps the number.** The search only helps the user to find
    the ID. A filter file still holds `"soundId": 2114`, so no saved filter
    changes.

## Groups

47. **A group is a stop scope only.** A `stop` ends the run of its own
    group, and the next group runs. A group does not limit where its
    filters run, and its name is free text with no meaning to the plugin.
    Rejected: a "Shows on" setting on each group, and a "Place" item
    value from the group names.
48. **Groups are sections of the sidebar.** Each group has a header, with
    its filters under it. Rejected: a group tag on each row of one mixed
    list, because the order of a run is then hard to see.
49. **Each filter is in exactly one group.** There is no "no group" state,
    so the rules have no special case.
50. **The groups are in `order.json`.** The order and the on/off state are
    there already. A filter file stays the same, so an imported filter
    brings no group from another user. Rejected: a `group` field in each
    filter file.
51. **An old `order.json` reads as one group, "Filters".** So a `stop`
    works as it did before groups, with no migration step.
52. **A group has a name and a collapsed state only.** No on/off switch for
    a group. The user turns each filter off.
53. **A delete moves the filters.** They go to the group above, or below
    for the first group. No filter file is deleted, and the last group
    cannot be deleted.
54. **Two ways to move a group.** A drag of the header, or "Move group up"
    and "Move group down" in its menu, as decision 32 gives a second way
    for the palette.
55. **Two calls in the engine.** `applyGroups(groups, item)` runs the
    groups, and `apply(filters, item)` runs one list as one group. Java
    erases `List<Filter>` and `List<FilterGroup>` to one type, so the two
    calls cannot share a name.

## The inventory

56. **The same filters style the inventory.** One graph styles the ground
    and the inventory, so the user does not build a condition twice.
    Rejected: a filter with a `target` of `ground` or `inventory`.
57. **Their own nodes.** `inventory.outline` and `inventory.label` draw in
    the inventory only, and the ground nodes on the ground only. A slot is
    36 × 32 pixels, so a ground label does not fit. Rejected: the ground
    nodes also draw in the inventory.
58. **`item.onGround`, not a place value.** It keeps a filter on the
    ground only, or in the interfaces only. Rejected: "In inventory",
    because the bank and the equipment are also not the ground. Rejected:
    a "Place" value from the group names, because a group name is free
    text (decision 47).
59. **The flow does not change.** A `stop` filter that matches an
    inventory item stops its group for that item. A user who wants a
    ground-only stop adds `item.onGround`.
60. **No state change from the inventory.** It does not call `appeared`,
    so no counter, sound, or notification comes from it (decision 20).
61. **The result once for each tick.** `InventoryStyles` keeps a `Display`
    for each item ID and quantity, and clears at each tick, as decision 29
    asks. It clears at 2,048 results.
62. **Our own outline cache.** `OutlineCache` keeps 1,024 images, the
    image used longest ago first to go. Rejected:
    `ItemManager.getItemOutline`, because its 128 images are too few for
    the bank, and other plugins share them.
63. **Three places.** The inventory with its side panels, the equipment,
    and the bank. No style on a bank placeholder. Rejected: the values of
    the real item with a quantity of 0, because a "quantity at least 1"
    condition then fails for a reason that the user does not see.
64. **Three label corners.** `bottomLeft` (the default, as Item
    Identification), `bottomRight`, and `topRight`. The game draws the
    quantity in the top-left corner. The label is not cut.
65. **A value is a ground stack by default.** `ItemValues.onGround` is
    `true` unless the code sets it. Only the inventory sets `false`, so a
    test or a call site that does not know about the inventory stays
    correct.
