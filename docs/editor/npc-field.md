# The NPC field

This page tells how the user chooses the NPC of a "Match NPC" node. The code
is in `NpcField`, `NpcRows`, and `NpcNames`. The node is in
[npcs.md](../npcs.md).

The setting `npc` of a "Match NPC" node shows a search field, not a number
field.

```
NPC
┌ ⌕ Vorkath                    8061 ┐
├ IN THE SCENE                      ┤
├ Vorkath  VORKATH_SLEEPING    8059 ┤
├ ALL NPCS                          ┤
├ Vorki    POH_VORKATH_PET     8025 ┤
├ Vorkath  VORKATH · lvl 732   8061 ┤   orange: the active row
└ N NPCs, 1 in the scene            ┘
```

- At rest, the field shows the name and the id of the NPC.
- When the field gets focus, it opens the list. The list starts with the
  group "In the scene": one row for each id that the tracker holds now.
  Then the group "All NPCs" holds each NPC in id order. With no NPC in
  the scene, the list has no headings.
- A row shows the name, the gameval name, the level when it is more than
  0, and the id. The gameval name tells two forms with one name apart.
- To type replaces the text. The list then holds the matches only, 500
  at most. `NpcNames.search` gives them: the exact name or gameval name
  first, then the names that start with the text, then the names that
  hold it. For digits, the exact id, then the ids that start with those
  digits. Each group is in id order. The scene group holds the NPCs of
  the scene that match.
- Digits with no match get a row at the top, so the user can choose any
  id. A chosen id that is not in the list also gets a row at the top.
- ↑ and ↓ move the active row, and skip the headings. Enter chooses the
  row. Esc closes the list and shows the chosen NPC again.
- A click on a row chooses it. A choice saves the number in the graph.
- `NpcRows.of` makes the rows, the active row, and the count line. It
  takes plain values, so `NpcRowsTest` reaches it.

## The names

```
first NPC field ──▶ NpcNames.load(): npcs.tsv from the plugin jar, on the Swing thread
                ──▶ clientThread.invoke(): client.getNpcDefinition(id) for 1,000 ids,
                    then clientThread.invokeLater() for the next 1,000
                ──▶ the Swing thread: NpcNames.named(names), then each waiting field shows them
```

- `npcs.tsv` holds one line for each constant of
  `net.runelite.api.gameval.NpcID`: the id, a tab, and the name of the
  constant. `scripts/npc-names.sh` makes it (see
  [development.md](../development.md#the-npc-names)).
- The names and the levels come from the client, the first time that an
  NPC field opens. The plugin keeps them for the session.
- Until the names come, a row shows the gameval name only, and the
  search reads the gameval names.
- After the names come, an id whose name is empty or `null` is not in the
  list. The user can still type its id.
- The plugin reads RuneLite data only. It copies no list from the wiki or
  from another plugin.
- Not verified: the time to read 17,005 definitions, and whether a batch
  of 1,000 stops a frame.
