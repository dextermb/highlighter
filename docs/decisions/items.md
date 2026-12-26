# Decisions: the inventory, the place nodes, and item lookup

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
