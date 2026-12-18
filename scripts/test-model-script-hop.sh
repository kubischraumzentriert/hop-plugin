#!/usr/bin/env bash
set -euo pipefail
root="$(cd "$(dirname "$0")/.." && pwd)"
hop="$(cd "${1:?Usage: test-server-hop.sh HOP_HOME}" && pwd)"
python="${OPCUA_TEST_PYTHON:-python3}"
"$python" -c 'import asyncua, socket; sockets=[]; [(sockets.append(socket.socket()), sockets[-1].bind(("127.0.0.1", p))) for p in (4862,)]; [s.close() for s in sockets]'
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

python3 - "$root/examples/opcua/model-server-multi-source-read-script.hpl" "$tmp/example.hpl" "$root/scripts/test-support/model-readback.py" "$tmp/readback.py" <<'PY2'
from pathlib import Path
import sys
a,b,c,d=map(Path,sys.argv[1:])
b.write_text(a.read_text().replace("<port>4861</port>","<port>4862</port>"))
d.write_text(c.read_text().replace(":4861/model/",":4862/model/"))
PY2
setsid "$hop/hop-run.sh" -f "$tmp/example.hpl" -r local > "$tmp/hop.log" 2>&1 &
pid=$!
if ! "$python" "$tmp/readback.py"; then cat "$tmp/hop.log"; exit 1; fi
if grep -q 'ERROR:' "$tmp/hop.log"; then cat "$tmp/hop.log"; exit 1; fi
echo 'JavaScript model routing: PASS'
