# Decisions: filters, state, storage, the runtime, and no value

Each decision gives the reason for a choice, and the option that was
rejected when the choice was close. The numbers run across all the
pages of [decisions.md](../decisions.md).

## The filters

1. **A node graph, not stacked blocks.** A node graph can keep state, and
   Watchdog shows that a hub plugin can have one (see
   [existing-plugins.md](../ground-items/existing-plugins.md#watchdog)).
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
    [plugin-files.md](../plugin-files.md)).
23. **The plugin polls each second.** Rejected: `WatchService`, because it
    needs `Filepath.Unchecked`.
24. **Order and on/off are in `order.json`, next to the filters.**
    Rejected: the RuneLite config, because it moves with the RuneLite
    profile and the filter files do not, so the two could disagree.
25. **No filter setting is in the config.** Each setting of a filter is
    in its file, and the order and on/off are in `order.json` (decision
    24). The RuneLite config, group `highlighter`, holds only the choices
    of the user that are not part of a filter: "Track Barrows wear"
    (decision 95), "Sound list in folders" (decision 107), and "Ground
    items owned by" (decision 183). This replaces the first choice, a
    plugin with no config.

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

## No value gives 0

122. **A checkbox on each node gives 0 in place of no value** (the user,
     2026-12-26). The key is `noValueIsZero`, and it goes into the filter
     file, so a shared filter acts the same for each user. Rejected: one
     switch in the RuneLite settings, because it changes every saved
     filter of one user at the same time.
123. **Off by default.** A file without the key reads as `false`, so a
     saved filter does not change.
124. **Each node that can give no value has the checkbox,** except
     `text.regexGroup` and `item.ownershipText`, which give words, not
     numbers. A regex group usually goes into `text.toNumber`.
125. **An unlimited item keeps no value** at `item.charges`, and
     "Infinity" at `item.chargesText`, so "Charges at most 1" does not
     match Ardougne cloak 1.
126. **The rule is on the output, not the inputs.** A math node with a
     missing input gives 0, so each node has the same rule. A filter can
     tick the checkbox on the node before it to get the other result.
     Rejected: a missing input reads as 0.
127. **Divide by 0 gives 0** with the checkbox, because the node gives no
     value for it without the checkbox.

## And and Or

161. **And and Or take any number of wires** (the user, 2026-12-27). One
     node joins three or more conditions, so the user does not chain two
     nodes.
162. **The ports grow by themselves.** The wires give the number of ports,
     so the file holds no new setting. Rejected: a number setting
     `inputs`, because the user must keep it in step with the wires.
163. **An empty port does not count.** The free port is always empty, so
     "an empty port reads `false`" makes each And `false`. An And with
     one wire gave `false` before, and now gives the value of its wire.
     Other old filters do not change.
164. **The port names are letters, as the columns of a spreadsheet.** So
     `a` and `b` keep their names, and an old file needs no migration. A
     name has four letters at most, so its number fits an `int`.
     Rejected: names such as `in1`, because `a` and `b` would need a
     migration.
165. **The editor closes each gap.** After a wire goes away, the wires
     below it move up one port, in the same order. Without this, a
     disconnect from B of three wires leaves an empty port between two
     wired ports. The loader still takes a file with a gap, so a file
     that a user writes by hand loads.
183. **"Ground items owned by" is a default for each filter** (the user,
     2026-12-30). The setting skips a filter for a stack of another
     owner, and a filter with an ownership node decides on its own. So
     the default Mine keeps the screen clear, and a user adds an "Owned
     by" node to a filter for each other case. The options follow the
     rules of the node, so Mine does not let through a world spawn.
     Rejected: a rule for each stack before all filters, because then no
     filter can show the drop of another player. Rejected: a start value
     for a new "Owned by" node, because it does not change a filter with
     no ownership node. Rejected: the "Takeable" mode of the core plugin,
     because varbit `IRONMAN` is `0` for a short time after a login.
