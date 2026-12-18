#!/usr/bin/env bash
set -euo pipefail
root="$(cd "$(dirname "$0")/.." && pwd)"
hop="${1:?Usage: test-hop.sh HOP_HOME}"
hop="$(cd "$hop" && pwd)"
: "${OPCUA_TEST_ENDPOINT:?Set OPCUA_TEST_ENDPOINT to a test server endpoint}"
[[ -f "$hop/hop-run.sh" ]] || { echo "Invalid Hop installation" >&2; exit 1; }
version="$(awk -F'[<>]' '/<version>/{print $3; exit}' "$root/pom.xml")"
archive="$root/target/hop-opcua-$version.zip"
[[ -f "$archive" ]] || { echo "Run mvn package first" >&2; exit 1; }
tmp="$(mktemp -d)"
trap 'if [[ "${KEEP_HOP_TEST_DIR:-0}" == 1 ]]; then echo "Test files: $tmp"; else rm -rf "$tmp"; fi' EXIT
mkdir -p "$tmp/plugins" "$tmp/config/metadata" "$tmp/audit" "$tmp/pipelines"
unzip -q "$archive" -d "$tmp/plugins"
# Keep the installed copy out of the scan so the candidate is always tested.
mkdir -p "$tmp/builtin/transforms"
for entry in "$hop/plugins/"*; do
  [[ "$(basename "$entry")" == transforms ]] && continue
  ln -s "$entry" "$tmp/builtin/$(basename "$entry")"
done
for entry in "$hop/plugins/transforms/"*; do
  [[ "$(basename "$entry")" == kubischopcua ]] && continue
  ln -s "$entry" "$tmp/builtin/transforms/$(basename "$entry")"
done
for kind in pipeline-run-configuration execution-info-location execution-data-profile; do
  cp -R "$hop/config/projects/default/metadata/$kind" "$tmp/config/metadata/"
done
python3 - "$root/examples/opcua" "$tmp/pipelines" <<'PY'
import os, sys
from pathlib import Path
import xml.etree.ElementTree as ET
source, dest = map(Path, sys.argv[1:])
for name in ("read-bootstrap.hpl", "read-injection.hpl", "read-polling.hpl", "read-dynamic.hpl", "read-trigger.hpl"):
    tree = ET.parse(source / name)
    for endpoint in tree.iter("endpoint"):
        endpoint.text = os.environ["OPCUA_TEST_ENDPOINT"]
    for item in tree.iter("item"):
        if item.text == "opc.tcp://localhost:4840":
            item.text = os.environ["OPCUA_TEST_ENDPOINT"]
    tree.write(dest / name, encoding="utf-8", xml_declaration=True)
PY
export HOP_PLUGIN_BASE_FOLDERS="$tmp/builtin,$tmp/plugins"
export HOP_CONFIG_FOLDER="$tmp/config" HOP_AUDIT_FOLDER="$tmp/audit"
for fixture in ${HOP_TEST_FIXTURES:-read-bootstrap read-injection read-polling read-dynamic}; do
  log="$tmp/$fixture.log"
  if ! "$hop/hop-run.sh" -f "$tmp/pipelines/$fixture.hpl" -r local >"$log" 2>&1; then
    cat "$log" >&2; exit 1
  fi
  if grep -q 'ERROR:' "$log"; then cat "$log" >&2; exit 1; fi
  if [[ "$fixture" == read-bootstrap ]]; then
    grep -Fq 'node_id = i=2259' "$log"
  elif [[ "$fixture" == read-polling ]]; then
    [[ "$(grep -Fc 'node_id = i=2259' "$log")" == 3 ]] || { cat "$log" >&2; exit 1; }
    [[ "$(grep -Fc 'node_id = i=2258' "$log")" == 3 ]] || { cat "$log" >&2; exit 1; }
    for capture in 1 2 3; do
      [[ "$(grep -Fc "capture_id = $capture" "$log")" == 2 ]] || { cat "$log" >&2; exit 1; }
    done
  elif [[ "$fixture" == read-trigger ]]; then
    for capture in 1 2 3; do
      [[ "$(grep -Fc "capture_id = $capture" "$log")" == 2 ]] || { cat "$log" >&2; exit 1; }
    done
  elif [[ "$fixture" == read-dynamic ]]; then
    [[ "$(grep -Fc 'opcua_node_id = i=2259' "$log")" == 2 ]] || { cat "$log" >&2; exit 1; }
    [[ "$(grep -Fc 'opcua_node_id = i=2258' "$log")" == 2 ]] || { cat "$log" >&2; exit 1; }
    for capture in 1 2; do
      [[ "$(grep -Fc "opcua_capture_id = $capture" "$log")" == 2 ]] || { cat "$log" >&2; exit 1; }
    done
  else
    grep -Fq 'node_id = i=2258' "$log"
  fi
  echo "$fixture: PASS"
done
