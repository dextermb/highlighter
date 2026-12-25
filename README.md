# Highlighter

Highlight items with filters that you build as node graphs.

One filter can style an item in each of these places:

- **On the ground**: text colour, background, border, ground marker,
  label, beam, icon, despawn countdown, sound, notification, and the order
  and colour of its menu entries.
- **In the inventory, the bank, and the equipment**: an outline, and a
  short label on the item.

The **Place** nodes keep a filter to one place: On ground, In bank, In
inventory, or Equipped. The **Charges** nodes give the charges of an item,
for example 4 for an Amulet of glory(4).

Each filter is a JSON file in `~/.runelite/plugin-data/highlighter/filters/`.
Build a filter in the graph editor, or edit the file in a text editor. The
sidebar puts the filters into groups, sets their order, and turns each one
on or off.

The documentation is in [docs/README.md](docs/README.md).

## Build a filter

1. If the Highlighter sidebar has no group, click **+ New group**.
2. Click **+** on the header of a group.
3. Type a name for the filter, then click OK.
4. Click **✎** on the new row to open the editor.
5. Drag each node from the palette to the canvas.
6. Drag from an output port to an input port to connect two nodes.
7. Select a node, then change its settings in the panel on the right.
8. Set **Flow** and **State resets** in the toolbar.
9. Turn on **Preview** to see the result on the stacks near you and on
   the items in your inventory.
10. Click **Save**.

The diagrams below use the names from the palette. The word in brackets is
the `id` of the node, for example `[name]`. A letter after an arrow is the
input port: `A`, `B`, `a`, `b`, `When`, `Text`, or `Count`.

## The sidebar order of the examples

The filters run from the top of the sidebar to the bottom. When two filters
set the same property, the lower filter wins. A filter with the flow
**Stop** ends the run of its own group for each item that it matches. The
filters in the next group still run.

```
▾ Ground
  ⠿ ☑ Clues            Stop   at the top: no filter below it in Ground changes a clue
  ⠿ ☑ Valuable loot    Pass
  ⠿ ☑ Alch profit      Pass
  ⠿ ☑ Larran's keys    Pass
  ⠿ ☑ Junk             Pass   at the bottom of Ground: it wins over the filters above
▾ Items you have
  ⠿ ☑ Charges          Pass
  ⠿ ☑ Bank valuables   Pass
```

The ground style nodes draw only on the ground. The inventory nodes draw
only in the inventory, the bank, and the equipment. So the two groups do
not change the styles of the other group.

The item values in the examples come from the OSRS Wiki on 2026-12-20.
Grand Exchange prices change each day, but High Alchemy values do not.

## Example 1: Clue scrolls

Show each clue scroll, and each item that gives a clue scroll, in gold. Add
a beam, the item icon, a sound, and a notification.

The OSRS Wiki gives six tiers: beginner, easy, medium, hard, elite, and
master. Clue bottles, clue nests, and clue geodes give the same tiers, and
a skill gives a scroll box. The pattern does not match "Clue scroll (Song
of the Elves)", because that quest item has no tier.

```
[name] Item name ──▶ Text [clue] Regex match ──┬──▶ When  Text colour   #FFD700
                                                ├──▶ When  Beam          #FFD700
                                                ├──▶ When  Icon
                                                ├──▶ When  Sound         keep the default
                                                └──▶ When  Notification  "A clue scroll is on the ground"

pattern  ^(clue scroll|scroll box|clue bottle|clue nest|clue geode) \((beginner|easy|medium|hard|elite|master)\)$

Flow: Stop          State resets: At logout
```

1. Set **Flow** to **Stop**.
2. Drag the Clues row to the top of the sidebar.

A regex match ignores case, so `clue scroll` also matches `Clue scroll`.

## Example 2: Valuable loot in two tiers

Show a stack worth 100,000 gp or more in orange. Show a stack worth
1,000,000 gp or more in pink, with a beam, a ground marker, and a
notification. The label gives the name and the value of the stack.

```
[value] Stack GE value ──┬──▶ A [big]  At least  ◀── B [100k] Number 100000
                         ├──▶ A [huge] At least  ◀── B [1m]   Number 1000000
                         └──▶ b [text] Format text "{a} ({b} gp)"  ◀── a [name] Item name

[big]  ──┬──▶ When  Text colour    #FFA500
         ├──▶ When  Border         #FFA500, width 2
         └──▶ When  Label          ◀── Text [text]

[huge] ──┬──▶ When  Text colour    #FF00FF
         ├──▶ When  Beam           #FF00FF
         ├──▶ When  Ground marker  #FF00FF
         └──▶ When  Notification   ◀── Text [text]

Flow: Pass          State resets: At logout
```

1. Add the orange **Text colour** node first.
2. Add the pink **Text colour** node after it.

A stack of 1,000,000 gp matches both tiers. Both nodes set the text colour,
and the later node in the file wins. So the stack shows in pink. A stack of
1,500 Nature runes, at 136 gp each, is worth 204,000 gp. The label shows
"Nature rune (204,000 gp)" in orange.

## Example 3: High Alchemy profit

Show an item that gives a profit when you cast High Level Alchemy on it.
The profit is the High Alchemy value, minus the GE price of the item,
minus the GE price of one Nature rune.

| Item | HA value | GE price | Profit |
| --- | --- | --- | --- |
| Rune 2h sword | 38,400 | 37,542 | 722 |
| Rune platelegs | 38,400 | 37,400 | 864 |
| Rune full helm | 21,120 | 20,039 | 945 |

```
[ha]   HA value   ──▶ A ┐
[ge]   GE value   ──▶ B ┴─ [margin] Subtract ──▶ A ┐
[rune] Number 136 ───────────────────────────▶ B ┴─ [profit] Subtract ──┐
                                                                         │
[profit] ──┬──▶ A [gain]   Greater than  ◀── B [zero] Number 0          │
           └──▶ b [text]   Format text "{a}: alch +{b} gp"  ◀── a [name] Item name

[ge]     ──▶ A [traded] Greater than  ◀── B [zero]

[gain]   ──▶ a ┐
[traded] ──▶ b ┴─ [both] And ──┬──▶ When  Text colour  #00FF00
                               └──▶ When  Label        ◀── Text [text]

Flow: Pass          State resets: At logout
```

1. Set the **Number** in `[rune]` to the GE price of a Nature rune today.

An item that you cannot trade has a GE value of 0. The `[traded]` node
stops such an item from showing a false profit. A Rune full helm on the
ground shows "Rune full helm: alch +945 gp" in green.

## Example 4: Larran's keys on a Wilderness Slayer task

Count the Larran's keys that drop for you on one trip. A Krystilia Slayer
task gives these keys, and each key opens a Larran's chest. The count goes
back to 0 when you open the bank. Each key shows a despawn pie, and a red
border in its last 60 seconds.

The item ID of Larran's key is 23490 (`ItemID.SLAYER_WILDERNESS_KEY`).

```
[id]    Item id    ──▶ A [key] Equals  ◀── B [23490] Number 23490
[key]   ──▶ a ┐
[owner] Owned by ──▶ b ┴─ [mine] And      Owned by: Mine on, My group off, Anyone's off

[mine]  ──┬──▶ Count [keys] Counter ──▶ a [text] Format text "Keys this trip: {a}"
          ├──▶ When  Text colour        #FF4040
          ├──▶ When  Label              ◀── Text [text]
          └──▶ When  Despawn countdown  Pie, Start of label, #FF4040

[ticks] Despawn ticks ──▶ A [soon] Less than  ◀── B [100] Number 100
[mine] ──▶ a ┐
[soon] ──▶ b ┴─ [late] And ──▶ When  Border  #FF0000, width 3

Flow: Pass          State resets: At the bank
```

1. Set **State resets** to **At the bank**.
2. Select the **Owned by** node.
3. Turn on **Mine**, then turn off **My group** and **Anyone's**.

The counter adds 1 when a key appears. Then the plugin runs the filters
again, so the third key shows "Keys this trip: 3". 100 ticks is 60
seconds. The preview starts each counter at 0, so the preview shows
"Keys this trip: 0".

A Larran's key is worth about 121,533 gp, so the Valuable loot filter also
matches it. The Larran's keys filter is lower in the list, so its label,
colour, and border win. A key that drops for another player shows only the
orange style of the Valuable loot filter.

## Example 5: Junk at the bottom of the list

Hide the label and the beam of junk that a filter above can style. Move the
menu entries of the junk under "Walk here", so that a left click on the
tile does not take the junk. Noted bones are not junk, so the filter keeps
their labels.

```
[name]  Item name ──▶ Text [junk] Regex match ──▶ a ┐
[noted] Noted ──▶ In [loose] Not ──────────────▶ b ┴─ [both] And ──┬──▶ When  Hide label     Label and beam
                                                                     └──▶ When  Move down in menu

pattern  ^(bones|big bones|ashes|vial|jug|bucket)$

Flow: Pass          State resets: At logout
```

1. Set **Flow** to **Pass**.
2. Drag the Junk row to the bottom of the sidebar.

The Junk filter is the lowest filter, so it wins over each filter above it.
The ground marker of a filter above stays, because **Hide label** does not
hide a ground marker. The menu entries stay in the menu, but they move
below "Walk here".

## Example 6: The charges of the items that you carry

Show the charges of each item in your inventory and your equipment. Show a
red outline on an item with 1 charge or less. The bank shows no charges,
because the filter asks for the inventory or the equipment.

```
[charges] Charges ──┬──▶ A [has] At least  ◀── B [zero] Number 0
                    └──▶ A [low] At most   ◀── B [one]  Number 1

[inv]  In inventory ──▶ a ┐
[worn] Equipped     ──▶ b ┴─ [carried] Or

[has]     ──▶ a ┐
[carried] ──▶ b ┴─ [show] And ──▶ When  Inventory label  ◀── Text [text] Charges text
                                        Top right, #FFFFFF

[show] ──▶ a ┐
[low]  ──▶ b ┴─ [warn] And ──▶ When  Inventory outline  #FF0000

Flow: Pass          State resets: At logout
```

1. Set the **Position** of the Inventory label to **Top right**. The game
   draws the quantity in the top-left corner.

An item with no charges, such as Bones, gives no value. A compare with no
value gives "no", so `[has]` stops a label on Bones. A real 0, such as an
uncharged Amulet of glory, gives "0" and a red outline. An Amulet of
glory(4) shows "4" with no outline.

## Example 7: Valuable items in the bank

Outline each stack in the bank that is worth 1,000,000 gp or more. The
same items in your inventory have no outline.

```
[value] Stack GE value ──▶ A [big] At least  ◀── B [1m] Number 1000000

[big]  ──▶ a ┐
[bank] In bank ──▶ b ┴─ [both] And ──┬──▶ When  Inventory outline  #FF00FF
                                      └──▶ When  Inventory label    "1m+", Bottom left, #FF00FF

Flow: Pass          State resets: At logout
```

To show the outline in the inventory and the equipment too, remove
`[bank]` and `[both]`. Then wire `[big]` into the two **When** inputs. Use **On ground** in the same
way to keep a filter, and its **Stop**, to the ground only.

## Find more

- [docs/filters/nodes.md](docs/filters/nodes.md) gives each node, its
  ports, and its settings.
- [docs/inventory.md](docs/inventory.md) tells where the inventory nodes
  draw, and how the plugin finds the place of an item.
- [docs/charges.md](docs/charges.md) tells where the charges of an item
  come from.
- [docs/filters/state.md](docs/filters/state.md) tells how a counter and a
  variable change, and when they clear.
- [docs/filters/format.md](docs/filters/format.md) gives the JSON of a
  filter file, for a filter that you write in a text editor.
- [docs/editor.md](docs/editor.md) tells what each control in the sidebar
  and the editor does.
