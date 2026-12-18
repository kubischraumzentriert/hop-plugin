#!/usr/bin/env bash
set -euo pipefail
root="$(cd "$(dirname "$0")/.." && pwd)"
hop="$(cd "${1:?Usage: test-examples-hop.sh HOP_HOME}" && pwd)"
python="${OPCUA_TEST_PYTHON:-python3}"
"$python" -c 'import asyncua, socket; sockets=[]; [(sockets.append(socket.socket()), sockets[-1].bind(("127.0.0.1", p))) for p in (4859,4860,4861)]; [s.close() for s in sockets]'
version="$(awk -F'[<>]' '/<version>/{print $3; exit}' "$root/pom.xml")"
tmp="$(mktemp -d)"
sources=()
pipeline=""
cleanup() {
  if [[ -n "$pipeline" ]]; then kill -- "-$pipeline" 2>/dev/null || true; wait "$pipeline" 2>/dev/null || true; fi
  for pid in "${sources[@]}"; do kill "$pid" 2>/dev/null || true; wait "$pid" 2>/dev/null || true; done
  rm -rf "$tmp"
}
trap cleanup EXIT
mkdir -p "$tmp/plugins" "$tmp/builtin/transforms" "$tmp/config/metadata" "$tmp/audit"
unzip -q "$root/target/hop-opcua-$version.zip" -d "$tmp/plugins"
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
export HOP_PLUGIN_BASE_FOLDERS="$tmp/builtin,$tmp/plugins"
export HOP_CONFIG_FOLDER="$tmp/config" HOP_AUDIT_FOLDER="$tmp/audit"
for pair in 4859:1001 4860:100001; do
  port="${pair%:*}"; offset="${pair#*:}"
  "$python" "$root/scripts/test-support/example-source.py" "$port" "$offset" > "$tmp/source-$port.log" 2>&1 &
  pid=$!; sources+=("$pid")
  for _ in {1..100}; do
    grep -q '^READY$' "$tmp/source-$port.log" && break
    kill -0 "$pid" 2>/dev/null || { cat "$tmp/source-$port.log" >&2; exit 1; }
    sleep 0.2
  done
  grep -q '^READY$' "$tmp/source-$port.log" || { cat "$tmp/source-$port.log" >&2; exit 1; }
done
setsid "$hop/hop-run.sh" -f "$root/examples/opcua/multi-source.hpl" -r local > "$tmp/multi.log" 2>&1 &
pipeline=$!
if ! "$python" "$root/scripts/test-support/example-readback.py"; then cat "$tmp/multi.log" >&2; exit 1; fi
if grep -q 'ERROR:' "$tmp/multi.log"; then cat "$tmp/multi.log" >&2; exit 1; fi
kill -- "-$pipeline" 2>/dev/null || true; wait "$pipeline" 2>/dev/null || true; pipeline=""
echo 'multi-source: PASS'
for fixture in analyze-inventory analyze-activity analyze-limit; do
  if ! "$hop/hop-run.sh" -f "$root/examples/opcua/$fixture.hpl" -r local > "$tmp/$fixture.log" 2>&1; then
    cat "$tmp/$fixture.log" >&2; exit 1
  fi
  if grep -q 'ERROR:' "$tmp/$fixture.log"; then cat "$tmp/$fixture.log" >&2; exit 1; fi
  case "$fixture" in
    analyze-inventory) expected="analysis_result = INVENTORY_COMPLETE" ;;
    analyze-activity) expected="analysis_result = VALUE_CHANGED" ;;
    analyze-limit) expected="analysis_status = LIMIT_NODE_COUNT" ;;
  esac
  grep -Fq "$expected" "$tmp/$fixture.log" || { cat "$tmp/$fixture.log" >&2; exit 1; }
  echo "$fixture: PASS"
done
