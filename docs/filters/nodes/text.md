# The text nodes

This page tells how the text nodes match, read, and build a text. The
ports of each node are in [nodes.md](../nodes.md#the-ports).

All text nodes that compare or match ignore case.

- `text.wildcard`: `*` matches any text, and `?` matches one character.
  The match does not go back, so it needs no work limit.
- `text.regex`: a Java regular expression, compiled once at load, with no
  case. A pattern that does not compile is a load error. `find()` is used,
  so the pattern can match part of the text.
- `text.regexGroup`: the same pattern rules as `text.regex`. It gives
  the text of one group, with the case of the input. Group 0 is the whole
  match. No match, or a group that is not in the match, gives no value.
- `text.toNumber`: removes the spaces at each end and each `,`, then
  reads an optional `-` and digits. Any other text, or a number that does
  not fit in a `long`, gives no value. So `1,234` from `text.format`
  reads back as 1234.
- `text.fromNumber` ("Number to text"): shows a number with digit groups,
  as `text.format` does, for example `1,234`. No value gives no value. So
  `text.toNumber` reads its text back.
- `text.toNumber` and `text.fromNumber` give 0 and `"0"` in place of no
  value when "No value gives 0" is ticked (see
  [nodes.md](../nodes.md#no-value-gives-0)).

## The group of a regex group

`group` is a number from 0 to the number of groups in the pattern. The
loader checks it against `Matcher.groupCount()`, so a bad group is a load
error:

```
Node 'count' has a 'group' of 3, but its pattern has 1 group
```

A group name is not possible. Java 11 cannot list the names of a
pattern, so a bad name shows only at run time.

```
name.out    ──▶ count.text     pattern "\(t(\d)\)", group 1
count.out   ──▶ format.a       template "{a} left"
format.out  ──▶ tag.text       ──▶ "4 left" on "Amulet of glory (t4)"

name.out    ──▶ wear.text      pattern "(\d+)$", group 1
wear.out    ──▶ number.text    text.toNumber
number.out  ──▶ most.left      compare.lessOrEqual, right 25
most.out    ──▶ tag.when       ──▶ a label on "Ahrim's hood 25"
```

## The limit on a regular expression

A regular expression can take a very long time on some input, and a filter
runs on the client thread. So the matcher reads its input through
`LimitedText`, a `CharSequence` that counts each `charAt` call. After
100,000 calls it stops the match. `text.regex` then gives `false`, and
`text.regexGroup` gives no value. `Filter.getRuntimeErrors()` names the
node.

The test uses `^(a|a)+\1x` on 30 `a` characters and `!`. JDK 17 runs the
usual example `(a+)+b` fast, but a back-reference stops that optimisation.

There is no cache of results for each text. The limit bounds each run, and
a cache would have no size limit.

## The format node

`text.format` builds a text from the values of other nodes. Each of `{a}`,
`{b}`, `{c}`, and `{d}` in the `template` takes the value of that input.

```
name.out   ──▶ format.a        template "{a} ({b} gp)"
alch.out   ──▶ format.b        ──▶ "Nature rune (1,234 gp)"
format.out ──▶ label.text
```

- A number shows with digit groups: `1,234,567`.
- A boolean shows as `true` or `false`.
- An input with no wire, or with no value, shows as empty text.
- Text in `{ }` that does not name `a` to `d` stays as it is.
