# Decisions: the inventory and charges

Each decision gives the reason for a choice, and the option that was
rejected when the choice was close. The numbers run across all the
pages of [decisions.md](../decisions.md).

## The inventory

56. **The same filters style the inventory.** One graph styles the ground
    and the inventory, so the user does not build a condition twice.
    Rejected: a filter with a `target` of `ground` or `inventory`.
57. **Their own nodes.** `inventory.outline` and `inventory.label` draw in
    the inventory only, and the ground nodes on the ground only. A slot is
    36 × 32 pixels, so a ground label does not fit. Rejected: the ground
    nodes also draw in the inventory.
58. **A node for each place.** "On ground", "In bank", "In inventory",
    and "Equipped" are under the heading "Place", above Item. Each item is
    in one place, so a filter can keep to one interface. This replaces
    the first choice, `item.onGround` only, because a user asked for a
    bank-only and an inventory-only filter. Rejected: no node for the
    equipment, and the equipment as "In inventory". Rejected: a "Place"
    value from the group names, because a group name is free text
    (decision 47).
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
65. **A value is a ground stack by default.** `ItemValues.place` is
    `GROUND` unless the code sets it. Only the inventory overlay and the
    preview set another place, so a test or a call site that does not
    know about the inventory stays correct.

## Charges

66. **`item.charges` gives fixed charges only.** A fixed count is a fact
    of the item ID, so it is the same on the ground and in the inventory.
    Rejected: the counts from chat messages, because a ground stack sends
    none, and the charge plugins already show them for the player's own
    items.
67. **The charges come from the name, after two lists.**
    `Charges.of(id, name)` reads `\((\d+)\)$` from the unnoted name
    when neither list holds the ID (decision 75). Rejected: a copy
    of all 827 known counts, because the rule reads 626 of them right
    and none wrong. Rejected: `(\d+)`, because it gives a number for 1,068
    other names (see [charges/name-rule.md](../charges/name-rule.md#the-measurement)).
68. **No charges is no value, not 0,** unless the node has
    `noValueIsZero` (decision 122). A watering can with 0 charges is a
    real 0, and a bone has no charges.
69. **The charges of one item, not of the stack.** A filter that wants
    the total uses `math.multiply` with `item.quantity`.
70. **A regex group gives text, one group a node.** Each node has one
    output. The text goes into `text.format` or a label. It uses the
    rules of `text.regex`, and keeps the case of the input.
71. **A group by number only, checked at load.** Rejected: a group name,
    because Java 11 cannot list the names of a pattern, so a bad name
    shows only at run time.
72. **Text to number reads a whole number.** It removes the spaces at
    each end and each `,`, so the text of `text.format` reads back.
    Rejected: `k` and `m`, and a decimal point, because a filter number is
    a whole number.
73. **A setting label depends on the node type.** `NodeLabels.setting`
    takes the type, because `group` is "My group" on `item.ownership` and
    "Group" on `text.regexGroup`.
74. **Number to text uses digit groups.** It shows a number as
    `text.format` shows `{a}`, so the two nodes agree, and
    `text.toNumber` reads the text back. Rejected: a setting for plain
    digits, because no filter needs one yet.
75. **Two lists, then the name rule.** `KnownCharges` is kept by hand
    by the developers and the community, and wins. `WikiCharges` is made
    by `scripts/wiki-charges.py` from the wiki, and never edited. Both use
    the gameval `ItemID` constants. Rejected: lists from other plugins, at
    the user's request. Rejected: a request to the wiki at run time,
    because it sends the IP address of the user to a third party.
76. **Unlimited is a set, not a number.** Charges gives no value for an
    unlimited item, so "Charges at most 1" does not match it. Rejected:
    the largest `long`, because Number to text then shows
    "9,223,372,036,854,775,807".
77. **"Charges text" gives "Infinity".** It is a second node, as "Owned
    by" and "Ownership text" are. It shows a count with digit groups, as
    Number to text does. The word, not "∞", because the game font does
    not draw "∞" (Not verified).
78. **A daily count gives no value.** "Ardougne cloak 2" and "3" have a
    daily count of farm teleports, which only the chat messages give, for
    the player's own cloak (decision 66).
79. **A Barrows piece gives 1,000 when repaired and 0 when broken.**
    The wiki states 1,000 points in 4 quarters of 250. At 100 to 25, the
    count comes from the Check (decision 87). Rejected before: the 1,000
    of Charges Improved, because it came from that plugin.
80. **Credit to the wiki.** `WikiCharges` comes from the OSRS Wiki, and
    `KnownCharges` was checked on its pages. The lists hold item IDs and
    counts, which are facts, and no data from another plugin.
81. **`KnownCharges` is Java, not a text file.** The compiler checks each
    `ItemID` constant, and the plugin needs no file read. A constant name
    in a text file needs reflection to become an ID.
82. **The wiki rules are narrow.** Only "Uncharged" and "(N)" as a
    version. A number or a word such as "Broken" as a version gives many
    numbers that are not charges (see
    [charges/name-rule.md](../charges/name-rule.md#the-third-measurement-the-wiki-rules)).
83. **The script waits between requests.** At least 1 second, and the
    `Retry-After` time on a 429, so that a run does not use up the quota
    of the wiki.

## The place nodes

84. **One `Place` value, not a flag for each place.** `ItemValues.place`
    is `GROUND`, `INVENTORY`, `BANK`, or `EQUIPMENT`, and each place node
    compares it with one value. So two place nodes cannot both be true.
85. **The type id `item.onGround` stays.** Saved filters use it, and a
    rename needs a migration. The new nodes also take the `item.` prefix,
    and `NodeLabels.heading` sends the four types to "Place". Rejected: a
    `place.` prefix, because the four nodes then have two prefixes.
86. **The place comes from the interface of the widget.** The bank and
    the shared bank are `BANK`, the equipment is `EQUIPMENT`, and each
    other interface is `INVENTORY`. A side panel, such as the bank side
    or the deposit box, shows the items of the inventory.

## Barrows wear

See [charges/barrows.md](../charges/barrows.md).

87. **The player clicks "Check", and the plugin reads the message.** The
    plugin adds no menu entry and sends nothing to the server.
88. **The click names the piece, and the message gives the percentage.**
    The message names the slot, so it cannot tell an Echo piece from
    Ahrim's, and a worn piece gives item ID -1 in the click.
89. **One value for each piece: the points left in its quarter.** The
    game shares the progress of all copies of a piece (the wiki), and the
    tier of each copy comes from its item ID.
90. **The count down: the strategy of Charges Improved.** One shared
    counter of the ticks in combat, and 1 point from each worn piece at
    each 90th tick. "In combat" is any `isMine()` hitsplat, or a splash on
    the player, in the last 8 ticks. It fits 25 of the 30 Checks and
    degrades of run 2. Rejected: a counter for each piece, own hits only,
    and 1 point at each start of combat, which fits 17.
91. **A degrade gives 250 points.** The new quarter starts full (the wiki,
    and the measurement), so the count is exact at each degrade.
92. **No value before a Check**, as for any item with no known count.
    Rejected: "?", as Charges Improved shows.
93. **The points go in `wear/<account>.json`,** with the plugin's own
    files, not in the RuneLite config. `state/<account>/` holds only filter
    state, so the file has its own folder.
94. **Only Barrows.** Moon armour, the Serpentine helm, and the items that
    lose a charge for each attack wait for a measurement of their Check
    messages. Rejected: the message text of Charges Improved, because it
    is data from another plugin.
95. **A switch in the RuneLite settings turns the wear tracking off.** It
    is on by default, because it sends nothing to a server. The config
    group is `highlighter`, the `internalName` of the plugin, which the hub
    keeps unique.

## Can have charges and can degrade

96. **Two yes or no nodes, not one.** `item.canHaveCharges` and
    `item.canDegrade` tell the kind of item, and `logic.or` joins them
    when a filter needs both. So a label can show the charges of a glory
    and "Check" on a Barrows piece.
97. **A Barrows piece can have charges before a Check,** when the wear
    tracking is on. The node tells that the plugin can count the item, not
    whether a count is known. `item.charges` with
    no value tells that the count is not known.
98. **Each form of a Barrows piece can degrade,** from repaired to broken.
    A repaired piece degrades when it is worn, and a broken piece is
    repaired again. Rejected: only the pieces at 100 to 25.
99. **The switch "Track Barrows wear" turns both nodes off for the pieces
    that it counts.** A label rule on "Can degrade" with Charges text
    showed its default text "Label" when the switch was off, because the
    count had no value (the user, 2026-12-25). Rejected: nodes that tell
    only a fact of the item ID.

## Item lookup

111. **Two value nodes, to match `item.gePrice` and `item.haPrice`.**
     `lookup.gePrice` and `lookup.haPrice` read an item that is not the
     stack, under the heading "Item lookup". Rejected: one node with a
     choice of `ge` or `ha`.
112. **A tradeable flag for the stack and for the lookup.**
     `item.tradeable` and `lookup.tradeable` read `isGeTradeable()`,
     because a filter that tests "Tradeable" wants to know if the GE price
     is real. Rejected: `isTradeable()`, trade between two players.
113. **No GE price is no value, not 0,** unless the node has
     `noValueIsZero` (decision 122), for `item.gePrice`,
     `item.stackGeValue`, and `lookup.gePrice`. The three GE nodes agree.
     A saved filter such as "GE value less than 100" stops matching an
     item with no price. The rule follows the price table, not the
     tradeable flag, because the price table also prices some items that
     you cannot trade. Rejected: 0 for the stack, because the GE nodes
     would then disagree for the same item.
114. **The HA value is always a number,** as `item.haPrice` was before.
115. **A noted ID reads the unnoted item,** as the item values do.
116. **No input port for the ID.** The setting is the only source. A port
     that replaces the setting waits until a filter needs one.
117. **The values are read at run time, through `ItemLookup`.** Rejected:
     a `number` constant made at load, because the load runs on the
     executor, not on the client thread, and the price changes every 30
     minutes. Rejected: a price table in `ItemValues`, because each stack
     would hold the same table.
118. **The preview gets a snapshot.** The plugin copies the values of the
     IDs of the graph on the client thread, because the preview runs on
     the Swing thread and `ItemManager` reads a composition.
119. **A search field chooses the item, over the price table.** It is safe
     on the Swing thread and adds no work on the client thread. A typed
     ID gets its name from the client thread. Rejected: a number field.
     Rejected: a list of all items, read on the client thread, because
     its cost is not measured.
120. **A new lookup node names Nature rune,** because High Alchemy is the
     main use.
121. **No new network request.** `ItemManager` already holds the price
     table from the RuneLite service, so the plugin needs no opt-in
     setting.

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
