# Node templates

**Status:** in progress. The design is decided (the design canvas
"Node templates", with the Templates tab at the top of the editor).
The user asked for all phases to be built on the branch
`node-templates`, with no merge into master until a manual test.

A template is a set of nodes that the user saves one time and inserts
into many filters. An insert makes a linked instance. A save of the
template changes each linked instance. Decouple makes the nodes plain
nodes again.

## Decisions

1. **The filter file holds each node of an instance in full.** Each such
   node has one more field, `link`. The loader ignores it. So the engine
   does not change, and a filter from another user runs without the
   template. Rejected: one "template node" that the engine expands at
   load. It needs a new node kind, a load step that reads other files,
   and a filter that breaks when the template is missing.
2. **A linked instance is locked.** No setting change, no change to an
   inner wire, no delete of one node. The user can move the nodes, wire
   a free input or an output to a node outside, duplicate the instance,
   and delete all of it. Rejected: an override for each setting. It
   needs merge rules, and the user said lock (question on 2026-12-28).
3. **A save of a template updates each linked instance at once.** A
   confirm lists the filters first. A filter that is open with unsaved
   changes is not written. Its editor shows a bar to update it later.
4. **A delete of a template decouples each instance first.** No filter
   loses a node.
5. **Templates live in a tab along the top of the editor**, not in the
   palette (the user asked for this on 2026-12-28). The tab strip has the
   filter tab, the Templates tab (the library), and one tab for each
   template that the user edits. A template tab replaces a separate
   template editor window. A template is open in one tab at a time.
6. **The keys to change tabs are Ctrl Page Down and Ctrl Page Up**, as in
   `JTabbedPane`. Ctrl Tab is a focus key in Swing, and a plugin may not
   change the focus manager (the hub rule).
7. **No template inside a template**, and no "Link again". A selection
   that holds linked nodes can become a template, but its nodes stay as
   they are (the link box is off).
8. **The name rule of a template is the rule of a group name**: 1 to 40
   characters, unique with no case. The file name comes from the name.
   A rename changes the name, not the file, so each link stays.

## The files

```
highlighter/
  filters/rares.json      a filter, with linked nodes
  templates/              NEW
    worth-100k.json       one file for each template
```

A template file:

```json
{
  "format": 1,
  "name": "Worth 100k+",
  "version": 4,
  "nodes": [
    { "id": "price", "type": "item.gePrice", "x": 0, "y": 0 },
    { "id": "min", "type": "number", "value": 250000, "x": 0, "y": 120 },
    { "id": "big", "type": "compare.greater", "x": 216, "y": 40 }
  ],
  "connections": [
    { "from": "price.out", "to": "big.left" },
    { "from": "min.out", "to": "big.right" }
  ]
}
```

A linked node in a filter:

```json
{ "id": "min-2", "type": "number", "value": 250000, "x": 64, "y": 300,
  "link": { "template": "worth-100k.json", "instance": "i1",
            "node": "min", "version": 4 } }
```

```
template file 1 ──── N linked instance (in filters)      by link.template
instance      1 ──── N linked node                        by link.instance
template node 1 ──── 1 linked node of one instance        by link.node
```

## Data flows

**Create.** Selection → `Instances.template(file, ids, name)` → the
template JSON (positions from the top-left node, inner wires only, no
`link`) → `TemplateLibrary.create(name, json)` writes
`templates/<free>.json` at version 1 → if the link box is on,
`Instances.link(file, ids, templateFile, 1)` writes `link` on each node.

**Insert.** Templates tab → `Instances.insert(file, templateFile,
template, x, y)` → new IDs (the same rule as Duplicate), the inner wires,
a new instance ID, `link` on each node. One undo step.

**Update across filters.** Save in a template tab →
`TemplatePublish.plan(templateFile)` gives the filters and the counts →
confirm → `TemplatePublish.publish(templateFile, json, skip)`:

1. write the template with the next version;
2. for each filter that is not in `skip` (open with unsaved changes):
   `TemplateUpdates.apply(filterJson, templateFile, templateJson)`;
3. load the result; a filter that gives a load error is not written;
4. write each changed filter, and give the new text back;
5. an open editor with no unsaved changes takes the new text.

**Update of one instance.** `Instances.update(file, instance, template)`:
match each template node to a filter node by `link.node`; keep the ID
and the place of a match; give a new node the next free ID and its
template place from the instance origin; remove a node that the template
removed; copy the settings and the inner wires; keep each outside wire
whose node and port exist, whose type fits, whose input has no inner
wire, and that makes no cycle. Each other outside wire is in the result
as a dropped wire.

**Delete.** `TemplatePublish.delete(templateFile, skip)` →
`TemplateUpdates.decoupleAll` for each filter not in `skip` → delete the
template file. An instance in a skipped filter shows "Template missing".

## Workflows

- **Create:** select 2 or more nodes → right-click → "Save as
  template…", or the button in the inspector → popover: name, the count
  of nodes and wires, the link box → "Save template".
- **Insert:** the Templates tab → select a card → "Insert into <filter>"
  or Enter → the filter tab, the nodes at the centre, selected.
  "Insert as plain nodes" gives nodes with no `link`.
- **Use:** a dashed frame and a tab (link glyph, name, version) show the
  instance. A click on the tab selects all of it. The inspector of a
  linked node shows the lock banner and read-only settings.
- **Locked actions:** a wire drag that changes an inner wire does not
  start, and the hint line says why. A delete of part of an instance
  asks: "Cancel", "Decouple, then delete", "Delete N nodes".
- **Update:** "Edit template" opens a template tab → edit → "Save
  template" → the confirm with the list of filters → "Save and update".
- **Stale:** an instance with an older version than its template, or
  with no template, shows a bar over the canvas: "Update instance" and
  "Decouple" (only "Decouple" when the template is missing).
- **Decouple:** the inspector of the instance → "Decouple instance…" →
  confirm. One undo step.
- **Delete, rename:** the detail panel of the Templates tab, or the
  toolbar of a template tab.

## The seams under test

- `template.Instances`: `template`, `link`, `insert`, `instances`,
  `decouple`, `update`, `inner`, on a filter `JsonObject`.
- `editor.Graph`: the lock rules through `connect`, `disconnect`,
  `disconnectAll`, `setSetting`, `duplicate`, `partial`, and
  `nodes()` with no `link` in the settings.
- `editor.GraphCheck.idle` for a template: an open output is no warning.
- `template.TemplateLoader.load`.
- `template.TemplateUpdates`: `apply`, `decoupleAll`, `counts`.
- `library.TemplateLibrary` and `library.TemplatePublish`, with the
  `MemoryStore` of the tests.
- `editor.TabStrip`: the model of the tabs (open, close, select, next).
- `editor.InstanceFrames`: the frame and the tab of each instance, and
  the hit test of a tab.

The Swing panels have no unit tests. The user tests them in the game.

## The build, in phases

1. **Template files.** `Instances.template` and `link`, `TemplateLoader`,
   `TemplateNames`, `TemplateLibrary` (poll, create, save a version,
   rename, delete).
2. **Instances in a filter.** `insert`, `instances`, `decouple`,
   `update`; `GraphNode.link`; the lock rules in `Graph`; the template
   mode of `GraphCheck`.
3. **Updates across filters.** `TemplateUpdates`, `TemplatePublish`,
   `FilterLibrary.text`, and the plugin wiring on the executor.
4. **The tab strip and the Templates tab.** `TabStrip`, `EditorTabs`,
   `TemplatesView`, the template mode of `EditorView`, the save confirm,
   rename, delete, one tab for each template across windows.
5. **Instances on the canvas and in the inspector.** `InstanceFrames`,
   the frame and its tab, the locks in `GraphCanvas`, the inspector
   states, the "Save as template" popover, the partial delete question,
   the stale bar.
6. **Docs.** `docs/templates.md`, and the changes to the editor and
   format pages. Then this plan keeps only the manual test.

## The manual test

The user runs `./gradlew run` and checks each workflow above, and these
edge cases:

- a filter open with unsaved changes during a template save;
- a template file deleted outside the plugin;
- two instances of one template in one filter;
- "Edit template" in a second window;
- undo after an insert and after a decouple.
