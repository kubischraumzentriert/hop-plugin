#!/usr/bin/env bash
set -euo pipefail
root="$(cd "$(dirname "$0")/.." && pwd)"
hop="${1:?Usage: install.sh HOP_HOME}"
[[ -f "$hop/hop-run.sh" ]] || { echo "Invalid Hop installation" >&2; exit 1; }
version="$(awk -F'[<>]' '/<version>/{print $3; exit}' "$root/pom.xml")"
archive="$root/target/hop-opcua-$version.zip"
[[ -f "$archive" ]] || { echo "Run mvn package first" >&2; exit 1; }
dest="$hop/plugins/transforms/kubischopcua"
[[ ! -e "$dest" ]] || { echo "Existing plugin; move it to a backup before installing" >&2; exit 1; }
unzip -q "$archive" -d "$hop/plugins"
