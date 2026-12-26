#!/usr/bin/env python3
import glob
import json
import os
import re
import subprocess
import sys
import time
import urllib.error
import urllib.parse
import urllib.request

WIKI = "https://oldschool.runescape.wiki/api.php"
AGENT = "highlighter-wiki-charges"
ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
FILTER = os.path.join(ROOT, "src/main/java/com/dextermb/highlighter/filter")
OUT = os.path.join(FILTER, "WikiCharges.java")
KNOWN = os.path.join(FILTER, "KnownCharges.java")
CACHE = os.path.expanduser("~/.gradle/caches/modules-2/files-2.1/net.runelite/runelite-api")
NAME_RULE = re.compile(r"\((\d+)\)$")
NUMBERED_VERSION = re.compile(r"\([a-z]?(\d+)\)")
PAGE = 5000
GAP = 1.0
TRIES = 5
last_request = [0.0]


def version_key(path):
    match = re.search(r"-(\d+(?:\.\d+)*)\.jar$", path)
    return [int(part) for part in match.group(1).split(".")] if match else []


def item_constants():
    jars = [path for path in glob.glob(os.path.join(CACHE, "*", "*", "runelite-api-*.jar"))
            if not path.endswith(("-sources.jar", "-javadoc.jar"))]
    if not jars:
        sys.exit("No runelite-api jar in the Gradle cache. Run ./gradlew test first.")
    jar = max(jars, key=version_key)
    text = subprocess.run(["javap", "-cp", jar, "-constants", "net.runelite.api.gameval.ItemID"],
                          check=True, capture_output=True, text=True).stdout
    ids, constants = {}, {}
    for name, value in re.findall(r"static final int ([A-Z0-9_]+) = (-?\d+);", text):
        ids[name] = int(value)
        constants.setdefault(int(value), name)
    return os.path.basename(jar), ids, constants


def fetch(url):
    for attempt in range(TRIES):
        wait = last_request[0] + GAP - time.monotonic()
        if wait > 0:
            time.sleep(wait)
        last_request[0] = time.monotonic()
        try:
            request = urllib.request.Request(url, headers={"User-Agent": AGENT})
            with urllib.request.urlopen(request, timeout=60) as response:
                return response.read()
        except urllib.error.HTTPError as error:
            if error.code not in (429, 503) or attempt == TRIES - 1:
                raise
            retry = error.headers.get("Retry-After", "")
            pause = min(int(retry), 120) if retry.isdigit() else 2 ** (attempt + 1)
            print("The wiki answered %d. Wait %d seconds, then try again." % (error.code, pause))
            time.sleep(pause)
    sys.exit("The wiki did not answer after %d tries." % TRIES)


def wiki_items():
    items, offset = {}, 0
    while True:
        query = ("bucket('infobox_item').select('item_name','item_id','version_anchor')"
                 ".limit(%d).offset(%d).run()" % (PAGE, offset))
        url = WIKI + "?" + urllib.parse.urlencode({"action": "bucket", "format": "json", "query": query})
        rows = json.loads(fetch(url))["bucket"]
        for row in rows:
            if "item_name" not in row:
                continue
            for item_id in row.get("item_id") or []:
                if item_id.lstrip("-").isdigit():
                    items[int(item_id)] = (row["item_name"], (row.get("version_anchor") or "").strip())
        if len(rows) < PAGE:
            return items
        offset += PAGE


def name_rule(name):
    match = NAME_RULE.search(name)
    return int(match.group(1)) if match else None


def wiki_rule(version):
    if version.lower() == "uncharged":
        return 0
    match = NUMBERED_VERSION.fullmatch(version)
    return int(match.group(1)) if match else None


def shown(name, version):
    return "%s (%s)" % (name, version) if version else name


def known_rows(ids):
    if not os.path.exists(KNOWN):
        return []
    rows = []
    for kind, constant, rest in re.findall(r"\b(count|unlimited)\(ItemID\.([A-Z0-9_]+),\s*([^;]*)\);", open(KNOWN).read()):
        if constant not in ids:
            sys.exit("KnownCharges names %s, which is not in ItemID." % constant)
        parts = re.match(r'(?:(\d+),\s*)?"(.*)"$', rest.strip())
        if not parts:
            sys.exit("KnownCharges has a row that the script cannot read: %s" % constant)
        rows.append((kind, constant, ids[constant], int(parts.group(1)) if parts.group(1) else None, parts.group(2)))
    return rows


def main():
    jar, ids, constants = item_constants()
    items = wiki_items()
    counts, no_constant = {}, 0
    for item_id, (name, version) in items.items():
        if name_rule(name) is not None:
            continue
        count = wiki_rule(version)
        if count is None:
            continue
        if item_id not in constants:
            no_constant += 1
            continue
        counts[item_id] = count

    lines = ["// Made by scripts/wiki-charges.py from the OSRS Wiki, so do not edit it; see docs/charges/lists.md.",
             "package com.dextermb.highlighter.filter;", "",
             "import java.util.HashMap;", "import java.util.Map;",
             "import net.runelite.api.gameval.ItemID;", "", "final class WikiCharges", "{",
             "\tstatic final Map<Integer, Integer> COUNTS = new HashMap<>();", "", "\tstatic", "\t{"]
    for item_id in sorted(counts, key=lambda each: constants[each]):
        lines.append("\t\tCOUNTS.put(ItemID.%s, %d);" % (constants[item_id], counts[item_id]))
    lines += ["\t}", "", "\tprivate WikiCharges()", "\t{", "\t}", "}", ""]
    with open(OUT, "w") as out:
        out.write("\n".join(lines))
    print("%s, %d wiki item IDs, %d counts written, %d skipped with no ItemID constant"
          % (jar, len(items), len(counts), no_constant))

    for kind, constant, item_id, count, label in known_rows(ids):
        name, version = items.get(item_id, (None, ""))
        if name is None:
            print("KnownCharges %s: the wiki has no item %d." % (constant, item_id))
            continue
        if label != shown(name, version):
            print("KnownCharges %s: the row says \"%s\", but the wiki says \"%s\"." % (constant, label, shown(name, version)))
        if kind == "count" and count in (name_rule(name), counts.get(item_id)):
            print("KnownCharges %s: the wiki now gives %d, so the row can go." % (constant, count))


if __name__ == "__main__":
    main()
