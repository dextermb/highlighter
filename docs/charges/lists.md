# The charge lists

This page tells how to add an item to `KnownCharges`, how to make
`WikiCharges` again, and where the data comes from. The rule that reads
the two lists is in
[charges.md](../charges.md#the-two-lists-and-the-rule).

## Add an item that is missing

If Charges gives no value, or a wrong value, for an item:

1. Find the gameval constant of the item, for example in
   `net.runelite.api.gameval.ItemID`.
2. Add one line to `filter/KnownCharges.java`. Use the wiki name, with
   the version in parentheses when the page has versions:

   ```java
   count(ItemID.ECTOPHIAL, 1, "Ectophial (Full)");
   unlimited(ItemID.ARDY_CAPE_EASY, "Ardougne cloak 1");
   ```

3. Give the source in the pull request: a wiki page that shows the
   count, or a screenshot from the game.
4. Run `./gradlew test`. The tests stop a second row for one item, an item
   that is both a count and unlimited, and a count below 0.

## Make the wiki list again

Run `python3 -I scripts/wiki-charges.py` from the plugin root, after
`./gradlew test` has put the `runelite-api` jar in the Gradle cache. The
script:

1. Reads the gameval `ItemID` constants with `javap -constants` from the
   newest `runelite-api` jar, by version number. A text sort puts 1.13.9
   after 1.13.10.
2. Gets `item_name`, `item_id`, and `version_anchor` of each item from
   the wiki API, `action=bucket` on `infobox_item`, in pages of 5,000.
3. Writes `filter/WikiCharges.java`, sorted by constant.
4. Checks each row of `KnownCharges`. It prints a row whose constant has a
   different wiki name, a row whose item is not on the wiki, and a row
   that the wiki now gives with the same count, so that a developer can
   remove it.

The script sends 4 requests to the wiki, with the client name
`highlighter-wiki-charges`, and no data about the user. It waits at least
1 second between two requests. If the wiki answers 429 or 503, it waits
for the time in `Retry-After`, at most 2 minutes, or else 2, 4, 8, and 16
seconds. It stops after 5 tries.

## The credit

`WikiCharges` comes from the
[Old School RuneScape Wiki](https://oldschool.runescape.wiki), whose text
is under CC BY-NC-SA 3.0. `KnownCharges` was checked against the wiki
pages. Both lists hold item IDs and counts only, which are facts. Not
verified: the legal position of a list of facts.

The message patterns of `ChargedItem` come from the `Transcript:` pages
of the same wiki (see [messages.md](./messages.md#the-messages)).
