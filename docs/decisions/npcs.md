# Decisions: NPCs

Each decision gives the reason for a choice, and the option that was
rejected when the choice was close. The numbers run across all the
pages of [decisions.md](../decisions.md). The behaviour is in
[npcs.md](../npcs.md).

## The graph

132. **One graph for items and NPCs** (the user, 2026-12-27). A filter
     can hold item chains and NPC chains, as ground and inventory share
     one graph. Rejected: a subject for each filter. It gives a shorter
     palette, but one idea, such as "Vorkath and its drops", then needs
     two filters.
133. **Each run has a subject.** `Evaluation` holds `ItemValues` or
     `NpcValues`. An item node in an NPC run gives no value, and an NPC
     node in an item run gives no value.
134. **A style node acts only in a run of its subject.** Without this
     rule, a "Yes / no" constant into "Text colour" with `stop` would
     match each NPC and stop its group.
135. **The subject check is a load error.** A wire from an NPC node to an
     item style can never match, so it is a mistake. Rejected: a warning
     only.
136. **No skip of a filter for the other subject.** A style node of the
     other subject returns before it reads an input, so the run does no
     work for it. Rejected: a set of subjects for each filter, which the
     engine reads to skip it. It adds state for no gain.
137. **The type ids share the prefix `npc.`** The palette puts a node with
     no output under "NPC style". Rejected: `npcStyle.*`. It is long, and
     the inventory nodes already show that a style can share a prefix with
     its subject.
138. **"NPC" comes after "Item lookup"** in the palette, so that the two
     item headings stay together.

## The values

139. **`npc.name` removes the colour tags,** as NPC Indicators and Better
     NPC Highlight do.
140. **`npc.level` gives no value for level 0,** with the checkbox "No
     value gives 0". So "At most 10" does not match a banker.
141. **`npc.size`, `npc.follower`, and `npc.dead`** (the user,
     2026-12-27). `isDead()` changes with no event, so the tick run reads
     it.
142. **"Match NPC" holds one id** (the user, 2026-12-27). A list can come
     later. Rejected: an "NPC" constant that gives a number for "Equals".
     It needs three nodes for one test.

## The styles

143. **Three style nodes: outline, tile, and hide.** The core NPC
     Indicators and Entity Hider plugins do the same things, so the hub
     accepts them.
144. **One tile node with four shapes** (the user, 2026-12-27). The
     setting `shape` holds `tile`, `trueTile`, `southWestTile`, or
     `southWestTrueTile`. Rejected: four tile nodes.
145. **Hide NPC stops the model only** (the user, 2026-12-27). The
     outline and the tile of a hidden NPC still draw, so a filter can hide
     a large pet and keep its tile.
146. **The hide is a set lookup.** The draw listener runs for each
     renderable in each frame, so it reads a set that the tracker keeps.
147. **No menu nodes for NPCs.** The hub forbids a conditional removal of
     a menu entry by NPC type, and the menu nodes act on ground items.
148. **Not built: the target, the animation, the health, and the
     projectiles of an NPC.** Each can show a boss mechanic, an attack
     timer, or the player that an NPC attacks.

## The runtime

149. **The tracker keeps the result of each NPC,** as `StackTracker` does
     for a stack. The overlay only draws it.
150. **Each tick reads each NPC again.** A scene holds few NPCs, and the
     read is a few calls on the client thread. It catches a death, a form
     change with no event, and a change of state.
151. **An NPC does not call `appeared`.** So an NPC does not change a
     counter or a variable, and it plays no sound and sends no
     notification, as an inventory item does (decision 60).

## The NPC field

152. **The NPC field copies the item field,** as a popover, not a dialog.
153. **The NPCs of the scene come first.** The game has 60 ids with a
     goblin name, so the scene is the fast way to choose the form in front
     of the player.
154. **The gameval names come from `npcs.tsv` in the plugin jar,** made
     with `javap` on `NpcID`, as `sounds.tsv` is. The plugin does not use
     reflection.
155. **The names and the levels come from the client** (the user,
     2026-12-27). `client.getNpcDefinition` gives them, in batches of
     1,000 for each frame, so no frame stops for long.
156. **RuneLite data only** (the user, 2026-12-27). The plugin copies no
     source code and no entity list from another plugin. Rejected: the
     wiki API and MOID (`chisel.weirdgloop.org/moid/`). Both have the
     names, but RuneLite gives the same data with no web request.

## The slayer task

157. **Ask the core Slayer plugin** (the user, 2026-12-27).
     `npc.slayerTask` reads `SlayerPluginService.getTargets()`, so the
     plugin copies no list of task names and NPC names. Rejected: read
     varps 394 and 395, and match the names with our own list. It needs a
     copy of the `Task` enum of the core plugin. Rejected: match the task
     name alone against the NPC name. It fails for many tasks, for
     example "Kalphite" and the Kalphite Queen.
158. **The core Slayer plugin must be on** (the user, 2026-12-27). With it
     off, the node gives `false` for each NPC.
159. **One node only** (the user, 2026-12-27). "Task name" and "Kills
     left" can come later, from the same service.
160. **The flag goes into `NpcValues`.** The plugin sets it on the client
     thread, so the filter package stays free of RuneLite types, and a
     test builds `NpcValues` with a plain flag.
