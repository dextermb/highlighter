# Any number of inputs on And and Or

Status: awaiting go-ahead. The two main decisions are settled with the
user. The port names and the compaction (decisions 3 and 4) wait for a
yes.

## The aim

`logic.and` and `logic.or` have the two inputs `a` and `b` now. To join
three conditions, the user must chain two nodes. After this change, one
node takes any number of boolean wires.

## Decisions

1. **The ports grow by themselves.** The node shows each wired port, and
   one free port below them. A wire into the free port makes a new free
   port. The file holds no new setting, because the wires give the number
   of ports. (Chosen by the user. Rejected: a number setting `inputs`,
   because it adds a field that the user must keep in step with the
   wires.)
2. **An empty port does not count.** And is `true` when it has one or more
   wires and each wired input is `true`. Or is `true` when one wired input
   is `true`. A node with no wire gives `false`. (Chosen by the user. The
   free port makes "empty reads false" impossible, because each And would
   be `false`.)
   - The effect on an old filter: an And with one wire gave `false` for
     each item. Now it gives the value of its wire. An Or does not change.
     An And with two wires does not change.
3. **The port names are letters: `a` to `z`, then `aa`, `ab`, and so
   on**, as the columns of a spreadsheet. So `a` and `b` keep their names,
   and each old file loads with no migration. The editor shows the labels
   "A", "B", ... "AA". (Proposed. Rejected: numbers such as `in1`, because
   then `a` and `b` need a migration.)
4. **The editor keeps the ports dense.** After a wire goes away
   (disconnect, a deleted node, or a wire moved to another port), the
   editor renames the wires into that node so that they use `a`, `b`,
   `c` with no gap. The order of the wires does not change. (Proposed.
   Without it, a disconnect from `b` of three wires leaves an empty port
   between two wired ports.)
5. **The loader accepts any letter port.** A wire into `logic.and.<name>`
   loads when `<name>` is one or more lowercase letters. A file that a
   user writes by hand with a gap (for example `a` and `d`) loads and runs.
   The editor closes the gap at the first wire change.

## Data flow

```
file JSON ──▶ FilterLoader ──▶ Nodes.inputType(type, port)
                                  logic.and / logic.or: any [a-z]+ port is "boolean"
                              ──▶ Filter.sources   "<id>.<port>" ──▶ source id

run:  logic.and.output(evaluation)
        evaluation.wiredInputs()   values of each wired port of this node
        no wires          ──▶ false
        And: all are true ──▶ true
        Or:  one is true  ──▶ true
```

- `Filter` gets a way to list the wired ports of one node. The loader can
  build this list once, so a run does not scan all the sources.

```
editor:  Graph wires ──▶ Ports.of(node, wires) ──▶ ordered map port ──▶ type
           fixed node:    NodeCatalog.inputs(type), as now
           growing node:  a .. the last wired port, then one free port
                          at least 2 ports, so a new node shows A and B
```

- `GraphCanvas` asks `Ports.of` in each place where it now asks
  `NodeCatalog.inputs(type)`: the height of a node, the place of a wire
  end, the hit test of a port, the rings in a wire drag, and the draw of
  the ports.
- `Graph.connect` checks the type with `NodeCatalog.inputType(type,
  port)`, which knows the growing types.

## Workflows

- Add an And node: it shows A and B, as now.
- Wire into A, then B: the node shows C as a free port, and gets one row
  taller.
- Wire into C: the node shows D.
- Disconnect B of A, B, C: the wire of C moves to B. The node shows A, B,
  and the free port C.
- Drag a wire from a wired port to another port of the same node: the
  ports stay dense after the move.

## The build

Tests first, with JUnit, as the project does now.

1. Engine, unit tests in `NodeTableTest`:
   - And with three wires, each `true`, gives `true`. One `false` gives
     `false`.
   - Or with three wires gives `true` when only the third is `true`.
   - And with one wire `true` gives `true`.
   - And and Or with no wire give `false`.
2. Loader, in `FilterLoaderTest`:
   - A wire into `and.c` and into `and.aa` loads.
   - A wire into `and.c1` or `and.C` is a load error.
   - A wire into `not.b` is still a load error.
3. Port names: a small pure class (for example `LetterPorts`) with
   `name(int index)` and `index(String name)`, tested at 0 → `a`,
   25 → `z`, 26 → `aa`, 701 → `zz`, 702 → `aaa`.
4. Editor, in `GraphTest` and a new `PortsTest`:
   - A new And node has the ports `a`, `b`.
   - With wires into `a` and `b`, the ports are `a`, `b`, `c`.
   - `connect` into `c` works. `connect` into `c` of a Not node fails.
   - A disconnect of `b` of three wires leaves the wires in `a` and `b`,
     in the old order.
   - A delete of the source node of `a` moves the other wires up.
5. Wiring in `GraphCanvas`, with no new behaviour that a unit test can
   reach.
6. Docs:
   - `docs/filters/nodes.md`: the ports table, and the rule for a
     missing value.
   - `docs/editor/window.md`: the free port, and the dense ports.
   - `docs/decisions/filters.md`: decisions 1 to 4, with the rejected
     options.
7. Delete this plan when the code lands.

## How to verify

- `./gradlew test` is green in the worktree, and again after the merge.
- In the development client, the user adds an And node with three
  conditions, and sees the highlight only when all three are true. The
  user changes it to Or, and disconnects a middle wire.
