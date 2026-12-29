# Node templates

A template is a set of nodes that the user saves one time and inserts
into many filters. An insert makes a linked instance. A save of the
template changes each linked instance. Decouple makes the nodes of an
instance plain nodes again.

The code is in the package `template` (the logic on a JSON object), in
`library` (`TemplateLibrary`, `TemplatePublish`), and in `editor` (the
tabs, the Templates tab, and the instances on the canvas).

## The files

```
highlighter/
  filters/rares.json        a filter, with linked nodes
  templates/
    worth-100k.json         one file for each template
```

A template file has the shape of a filter file, with a `version` and no
`flow` or `stateScope`:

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

- The places start at the top-left node, at 0, 0.
- `TemplateLoader` checks a template with the checks of a filter, and with
  three more: a name, a whole `version` above 0, and no linked node.
- The file name comes from the name, by the rule of `FileNames.free`. A
  rename changes the name, not the file, so each link stays correct.
- The name rule is the rule of a group name, with the word "template":
  1 to 40 characters, unique with no case (`GroupNames.problem`).

A node of an instance holds all its fields, and one more, `link`:

```json
{ "id": "number", "type": "number", "value": 250000, "x": 64, "y": 300,
  "link": { "template": "worth-100k.json", "instance": "i1",
            "node": "min", "version": 4 } }
```

```
template file 1 ──── N instance (in filters)       by link.template
instance      1 ──── N linked node                 by link.instance
template node 1 ──── 1 linked node of an instance  by link.node
```

The filter loader ignores `link`. So the engine does not know about
templates, and a filter runs with no template file.

## The data flows

**Create.** The selection → `Instances.template(filter, ids, name)`, which
keeps only the wires inside the selection and removes each `link` →
`TemplateLibrary.create` writes `templates/<free>.json` at version 1. If
the link box is on, `Graph.link` makes the selection an instance (one undo
step).

**Insert.** `Graph.insert` (or `insertPlain`) → `Instances.insert`. The
new IDs use the rule of Duplicate: the last part of the type, then `-2`,
`-3`. The instance ID is the first free `i1`, `i2`. One undo step.

**Update of one instance.** `Instances.update(filter, instance,
template)`:

1. It matches each template node to a node of the instance by
   `link.node`. A match keeps its ID and its place.
2. A new template node gets a free ID, and its template place from the
   top-left of the instance. A node that the template removed goes away.
3. The settings and the inner wires come from the template.
4. An outside wire stays if its node and port exist, its type fits, the
   template does not wire that input, and it makes no cycle. Each other
   outside wire is in the result as a `DroppedWire`.
5. The letter ports of And and Or close their gaps.

**Update across filters.** A save in a template tab:

```
Swing:    TemplateSource.plan(file)        the filters open with unsaved changes
executor: TemplatePublish.plan(file)       each filter that holds an instance, with its count
Swing:    the confirm "Save and update"
executor: TemplatePublish.publish(file, json, skip)
            TemplateLibrary.save           the file at the next version
            TemplateUpdates.apply          each filter not in skip
            FilterLoader.load              a filter that does not load is not written
            FilterLibrary.save             each filter that changed
Swing:    each open editor with no unsaved changes takes the new text
```

**Delete.** `TemplatePublish.delete(file, skip)` decouples each instance
in each filter that is not in `skip`, then deletes the template file. An
instance in a skipped filter shows "Template missing".

The plugin polls `templates/` with `filters/`, each second, on the
executor. After a change, `publishTemplates()` sends the list, and the filters that
use each template (`TemplatePublish.usage`), to each editor window on the
Swing thread. Each `FilterUse` holds the file, the name, and the count of instances of
one filter.
The list is in the order of the name, with no case.

## The tab strip

Each editor window has a tab strip at the top. `TabStrip` is the model.

```
┌ [Rares] [Templates (3)] [⊂⊃ Worth 100k+ ×] ───────────────────────────┐
```

- The filter tab and the Templates tab always stay. A template tab has a
  close button. A close of the active tab makes the tab on its left
  active.
- A tab with unsaved changes shows a dot after its name.
- Ctrl+Page Down and Ctrl+Page Up go to the next and the previous tab, as
  in `JTabbedPane`. Ctrl+Tab is a focus key in Swing, and a hub plugin may
  not change the focus manager. The scroll panes of the window give these
  keys back to the window.
- A template is open in one tab at a time, in all windows. "Edit
  template" in a second window brings the first window to the front.
- The close of a window warns when the filter tab or a template tab has
  unsaved changes.

## The Templates tab

A grid of cards, a search field, and a detail panel. A card shows a small
picture of the nodes, the name, the version, the count of nodes, and the
count of filters that use it. A template that does not load says "Does
not load", and its errors show in the detail panel.

The detail panel has three parts, from the top: the stats (name,
version, counts of nodes and wires, and the file), the "Used in" box, and
the buttons. The box header gives the totals, "3 filters · 5 instances",
or "No filter". Each row of the box is one filter, with its count of
instances. A click on a row opens the editor of that filter, or brings its
window to the front on the filter tab. The row of the filter of this
window says "This window". After 6 rows, the box scrolls.

| Control | What it does |
| --- | --- |
| Insert into <filter> | A linked instance at the centre of the canvas, selected. Enter or a double-click on a card does the same. |
| Insert as plain nodes | Copies with no `link`. |
| Edit template | Opens the template tab. |
| Rename… | A new name, by the name rule. The file stays. |
| Delete template… | "Delete the template 'X'? The instances in N filters become plain nodes. You cannot undo this." |

## A template tab

The editor in template mode. The toolbar has the name, the version, the
count of filters, "Delete template", "Edit as JSON", and "Save
template". A click on "Used in N filters" opens a menu of those filters,
and an item opens the editor of that filter. It has no flow, no state scope, and no preview. The status
line shows `templates/<file>`. An open output is no warning in a
template, because a wire outside the instance can use it.

"Save template" with instances in filters asks first: "Save 'X' and
update N instances in M filters?", with the list of filters. A filter
that is open with unsaved changes is in the list, with "not updated".
After the save, the status line names each filter that was not updated,
and why.

## Instances on the canvas

- A dashed grey frame holds each instance, with a tab on its top-left:
  the link glyph, the name, and the version. The frame is orange when the
  whole instance is selected. `InstanceFrames` gives the frame and the
  tab, and the hit test of a tab.
- A click on the tab selects the whole instance. A drag of the tab moves
  it.
- The inner wires are locked. A drag that would change one does not
  start, and the status line says "The wires inside a template instance
  are locked." The ports of a locked input do not light up.
- An outside wire into a free input, or from an output, is allowed.
- "Disconnect all" keeps the inner wires.
- Duplicate of a whole instance gives a new instance. Duplicate of part
  of an instance gives plain nodes.
- A delete of part of an instance asks: "Cancel", "Decouple, then
  delete", or "Delete N nodes" (the whole instance).
- The node menu has "Save as template…" (2 or more nodes), and for a
  linked node "Select the instance" and "Decouple instance…".

## The inspector of an instance

A linked node, or a selection of one whole instance, shows a dashed card
with the template name, the version, the lock text, and the actions
"Select the instance", "Edit template", "Update instance" (when it is
old), and "Decouple instance…". Each setting of a linked node shows as
locked text. A group of 2 or more nodes has "Save as template…".

"Save as template…" opens a popover: the name, the counts of nodes and
inner wires, and the link box. The link box is off when the selection
holds a linked node, because a template cannot hold an instance.

## Old and missing templates

An instance with an older version than its template, or with no
template, makes a bar show over the canvas. The bar has "Select",
"Update instance", and "Decouple". With no template, it has only
"Select" and "Decouple". "Update instance" is one undo step, and the
status line counts the outside wires that it removed.

## Why this shape

- The filter file holds each node in full. A "template node" that the
  loader expands needs a new node kind, a load step that reads other
  files, and a filter that breaks when the template is gone.
- An instance is locked, with no override for each setting. Overrides
  need merge rules.
- No template inside a template, and no "Link again". A selection with
  linked nodes can become a template, but its nodes stay as they are.
- A delete of a template decouples first, so no filter loses a node.
