# Measure an item that degrades

The plugin counts the charges of an item that degrades only when a person
with the item measured its messages in the game. The wiki quotes the
messages of only some items, in its `Transcript:` pages (see
[messages.md](./messages.md)), and the plugin takes no message text from
another plugin. This page tells a tester how to make the measurement.

For an item whose charges come from game messages, such as Xeric's
talisman, see [messages.md](./messages.md#confirm-an-experimental-item).

## What you need

- A copy of this repository, and Java 11 or newer.
- A Jagex account that can log in to the development client (see
  [development.md](../development.md)).
- The item to measure, for example a piece of moon armour, crystal armour,
  or a Serpentine helm.

## Run the development client

Highlighter logs the events that a measurement needs, through the class
`WearLog`. It logs at `DEBUG`, so the lines show only in a client that runs
with `--debug`. RuneLite runs at `INFO` for a normal player, so a normal
player never gets these lines.

1. Run `./gradlew run`. The client starts with `--debug`.
2. Log in.
3. Do the steps for your item, below.
4. Close the client.
5. Run `grep -E "WearLog|Barrows wear" ~/.runelite/logs/client.log`.

The logs do not click, do not add a menu entry, and send nothing to a
server.

## The steps

Do the steps that fit your item. Write down the item name, and the time
of each step.

1. **Check.** Click "Check" on the item in the inventory, then on the
   item while you wear it.
2. **Two copies.** If you have two copies of one item at two states,
   check both.
3. **Combat.** Wear the item and check it. Fight for about 10 minutes,
   then check it again. Breaks between kills are fine.
4. **Only attacked.** Turn off auto retaliate. Check the item, let a
   monster attack you for some minutes, then check it again.
5. **A change of state.** If you can, use the item until its name or
   picture changes, for example from "New" to "Used", or until it breaks.
   Then check it again.
6. **Charge it.** If the item takes charges, add some, and check it again.

## What Highlighter logs

| Line | When |
| --- | --- |
| `clicked Check itemId=… target=…` | Each Check click. The target is the item name. |
| `chat type=… message=…` | Each game message, and each spam and message box line. Chat from players is not logged. |
| `worn …` and `worn slot …` | The worn items at the start, and each slot that changes. |
| `hitsplat mine=… target=…` | Each hitsplat from you or on you. Another player shows only as "other player". |
| `varbit CHARGES_…` | Each `CHARGES_` varbit that is not 0 at login, and each change. |
| `Barrows wear …` | Each point that a worn Barrows piece loses, with its new charges. |

## What to send

Send the output of the `grep` command, with the item name and the time of
each step. Send it to the developers as an issue on the repository.

**Caution:** do not send the whole `client.log`. It holds your RuneScape
profile key, and lines from other plugins. The `grep` output holds only
the lines of this page.

## What the developers do with it

The developers read the Check message and the change of state from the
log, and add the item with its own switch in the settings, for example
"Track moon armour". The Barrows pieces were measured this way (see
[barrows.md](./barrows.md#the-measurement)).
