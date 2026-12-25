#!/usr/bin/env bash
set -euo pipefail

root="$(cd "$(dirname "$0")/.." && pwd)"
out="$root/src/main/resources/com/dextermb/highlighter/sound/sounds.tsv"

jar="${1:-}"
if [[ -z "$jar" ]]; then
	jar="$(find "$HOME/.gradle/caches/modules-2/files-2.1/net.runelite/runelite-api" -name 'runelite-api-*.jar' \
		! -name '*-sources.jar' ! -name '*-javadoc.jar' | sort -V | tail -n 1)"
fi
if [[ -z "$jar" || ! -f "$jar" ]]; then
	echo "No runelite-api jar. Run ./gradlew test first, or give the path of the jar." >&2
	exit 1
fi

mkdir -p "$(dirname "$out")"
javap -cp "$jar" -constants net.runelite.api.gameval.SoundEffectID \
	| sed -nE 's/.*static final int ([A-Za-z0-9_]+) = ([0-9]+);/\2\t\1/p' \
	| sort -n -k1,1 > "$out"

echo "$(wc -l < "$out" | tr -d ' ') sounds from $(basename "$jar") to ${out#"$root"/}"
