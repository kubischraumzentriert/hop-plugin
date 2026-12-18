#!/usr/bin/env bash
set -euo pipefail
root="$(cd "$(dirname "$0")/.." && pwd)"
hop="$(cd "${1:?Usage: test-server-hop.sh HOP_HOME}" && pwd)"
python="${OPCUA_TEST_PYTHON:-python3}"
"$python" -c 'import asyncua; import socket; s=socket.socket(); s.bind(("127.0.0.1",4858)); s.close()'
version="$(awk -F'[<>]' '/<version>/{print $3; exit}' "$root/pom.xml")"
tmp="$(mktemp -d)"
pid=""
cleanup() {
  if [[ -n "$pid" ]]; then kill -- "-$pid" 2>/dev/null || true; wait "$pid" 2>/dev/null || true; fi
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
setsid "$hop/hop-run.sh" -f "$root/examples/opcua/server-input.hpl" -r local > "$tmp/hop.log" 2>&1 &
pid=$!
if ! "$python" "$root/scripts/test-support/server-readback.py"; then cat "$tmp/hop.log" >&2; exit 1; fi
grep -q 'ERROR:' "$tmp/hop.log" && { cat "$tmp/hop.log" >&2; exit 1; }
echo 'server-input: PASS'
