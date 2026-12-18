#!/usr/bin/env bash
set -euo pipefail
root="$(cd "$(dirname "$0")/.." && pwd)"
hop="$(cd "${1:?Usage: test-server-hop.sh HOP_HOME}" && pwd)"
python="${OPCUA_TEST_PYTHON:-python3}"
"$python" -c 'import asyncua, socket; sockets=[]; [(sockets.append(socket.socket()), sockets[-1].bind(("127.0.0.1", p))) for p in (4859,4860,4861)]; [s.close() for s in sockets]'
version="$(awk -F'[<>]' '/<version>/{print $3; exit}' "$root/pom.xml")"
tmp="$(mktemp -d)"
pid=""
sources=()
cleanup() {
  if [[ -n "$pid" ]]; then kill -- "-$pid" 2>/dev/null || true; wait "$pid" 2>/dev/null || true; fi
  for source in "${sources[@]}"; do kill "$source" 2>/dev/null || true; wait "$source" 2>/dev/null || true; done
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
for kind in casting filling; do
  "$python" "$root/scripts/test-support/model-source.py" "$kind" > "$tmp/$kind.log" 2>&1 &
  source=$!; sources+=("$source")
  for _ in {1..100}; do
    grep -q '^READY$' "$tmp/$kind.log" && break
    kill -0 "$source" 2>/dev/null || { cat "$tmp/$kind.log" >&2; exit 1; }
    sleep 0.2
  done
  grep -q '^READY$' "$tmp/$kind.log" || { cat "$tmp/$kind.log" >&2; exit 1; }
done
setsid "$hop/hop-run.sh" -f "$root/examples/opcua/model-server-multi-source-read.hpl" -r local > "$tmp/hop.log" 2>&1 &
pid=$!
if ! "$python" "$root/scripts/test-support/model-readback.py"; then cat "$tmp/hop.log" >&2; exit 1; fi
if grep -q 'ERROR:' "$tmp/hop.log"; then cat "$tmp/hop.log" >&2; exit 1; fi
