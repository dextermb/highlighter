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
    other names (see [charges.md](../charges.md#the-measurement)).
68. **No charges is no value, not 0.** A watering can with 0 charges is a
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
79. **The Barrows items give no value.** The wiki gives no count for
    them, only the wear in the name. Rejected: the 1,000 of Charges
    Improved, because it is the unit of that plugin.
80. **Credit to the wiki.** `WikiCharges` comes from the OSRS Wiki, and
    `KnownCharges` was checked on its pages. The lists hold item IDs and
    counts, which are facts, and no data from another plugin.
81. **`KnownCharges` is Java, not a text file.** The compiler checks each
    `ItemID` constant, and the plugin needs no file read. A constant name
    in a text file needs reflection to become an ID.
82. **The wiki rules are narrow.** Only "Uncharged" and "(N)" as a
    version. A number or a word such as "Broken" as a version gives many
    numbers that are not charges (see
    [charges.md](../charges.md#the-third-measurement-the-wiki-rules)).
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
