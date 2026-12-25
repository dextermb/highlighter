# The filter files

This page tells where the plugin keeps its files, and what each file holds.

## The storage folder

```
~/.runelite/plugin-data/highlighter/
  order.json            the order of the filters, and which are on
  filters/
    runes.json          one file for each filter
  state/
    <account>/          one folder for each account
      runes.json        the saved state of a filter, if its scope is "persisted"
```

- `Plugin.getPluginDirectory()` gives the folder. It needs
  `internalName = "highlighter"` in `@PluginDescriptor` (see
  [plugin-files.md](../plugin-files.md)).
- The state has its own folder. So a write of state does not make the poll
  load the filter again, and a text edit of a filter cannot lose state.
- `<account>` is the RuneScape profile key, with each character that is not
  a letter, a digit, `.`, `_`, or `-` changed to `_`.
- Each write goes to a `.part` file first, then moves over the old file.
  So a reader never sees half a file.
- A delete in the editor removes the filter file, its entry in
  `order.json`, and its state file in each account folder (see
  [editor/file-actions.md](../editor/file-actions.md#delete-filter)). A new filter with the same file
  name starts with an empty state.

## A filter file

A graph is not a tree, so the file holds a list of nodes and a list of
wires.

```json
{
  "format": 1,
  "name": "Runes",
  "flow": "pass",
  "stateScope": "logout",
  "nodes": [
    { "id": "name",  "type": "item.name", "x": 40, "y": 60 },
    { "id": "match", "type": "text.wildcard", "pattern": "*rune*", "x": 260, "y": 60 },
    { "id": "qty",   "type": "item.quantity" },
    { "id": "min",   "type": "number", "value": 100 },
    { "id": "big",   "type": "compare.greater" },
    { "id": "both",  "type": "logic.and" },
    { "id": "style", "type": "style.textColour", "colour": "#FF00FF" }
  ],
  "connections": [
    { "from": "name.out",  "to": "match.text" },
    { "from": "qty.out",   "to": "big.left" },
    { "from": "min.out",   "to": "big.right" },
    { "from": "match.out", "to": "both.a" },
    { "from": "big.out",   "to": "both.b" },
    { "from": "both.out",  "to": "style.when" }
  ]
}
```

| Field | Required | Meaning |
| --- | --- | --- |
| `format` | no | The version of the file. It is `1`. |
| `name` | no | The name in the sidebar. With no name, the sidebar shows the file name. |
| `flow` | yes | `pass` or `stop` (see [README.md](./README.md#the-order-of-filters)). |
| `stateScope` | yes | `logout`, `bank`, `session`, or `persisted`, with no case (see [state.md](./state.md)). |
| `nodes` | yes | A list of nodes. Each has a unique `id`, a `type`, and the settings of that type (see [nodes.md](./nodes.md)). |
| `connections` | yes | A list of wires, from `<id>.out` to `<id>.<input>`. |

- A graph can hold many nodes of one type. Each has its own `id`.
- `x` and `y` are the place of a node in the editor. The loader ignores
  them. A node with no place gets one in a grid when the editor opens it.
- The editor keeps each field that it does not know.

## The load

`FilterLoader.load(json)` never throws. It gives a filter and a list of
errors. Each error names the node or the wire, and the field.

1. **A file that is not JSON, is empty, or is not one object** gives one
   error and no filter.
2. **A missing or bad field** gives an error, for example `The file has no
   'flow'`, or `Node 'min' has a 'value' that is not a number: abc`.
3. **An unknown node type** gives an error that names the node.
4. **Type checks.** A wire from an output that does not exist, into an
   input that does not exist, or from a type that does not fit the input,
   gives an error. So the evaluator needs no type checks while it runs.
5. **No cycles.** A graph with a cycle gives an error that names a node in
   it. So each run has a fixed number of steps.
6. **Data, not code.** The loader makes each node from a registry of
   factories in `Nodes`. It does not make code, load classes, or use
   reflection.

The engine reads a wire by the node ID only. This is correct because each
node has one output, `out`.

## The poll

The plugin polls the folder each second, on the background executor.
`Filepath` has no watch service (see [plugin-files.md](../plugin-files.md)).

```
every 1 s:
  if the stamp (time and size) of order.json changed: read it again
  list filters/*.json
  a new or changed file ──▶ load it
  a missing file        ──▶ remove its filter
  something changed     ──▶ publish the rows to the sidebar and the filters to the tracker
```

- A file that does not load keeps its last good version, which still runs.
  The sidebar shows the error.
- A file with no entry in `order.json` goes to the bottom of the list,
  turned on. An entry for a missing file goes away.
- When the plugin writes a file, it keeps the new stamp. So the next poll
  does not load that file again.
- A bad `order.json` reads as an empty order, so each filter is on, in the
  order of the file names.

## order.json

```json
{
  "format": 1,
  "filters": [
    { "file": "clues.json", "enabled": true },
    { "file": "runes.json", "enabled": true },
    { "file": "junk.json",  "enabled": false }
  ]
}
```

An entry with no `enabled` is on.

## A state file

```json
{ "format": 1, "counters": { "seen": 3 }, "variables": { "last": 5 } }
```

The keys are node IDs. A bad, empty, or missing state file reads as an
empty state.
