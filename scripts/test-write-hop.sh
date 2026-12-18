#!/usr/bin/env bash
set -euo pipefail
root="$(cd "$(dirname "$0")/.." && pwd)"
hop="$(cd "${1:?Usage: test-write-hop.sh HOP_HOME}" && pwd)"
python="${OPCUA_TEST_PYTHON:-python3}"
"$python" -c 'import asyncua'
version="$(awk -F'[<>]' '/<version>/{print $3; exit}' "$root/pom.xml")"
archive="$root/target/hop-opcua-$version.zip"
[[ -f "$archive" && -f "$hop/hop-run.sh" ]] || { echo "Build the plugin and provide a Hop installation" >&2; exit 1; }
tmp="$(mktemp -d)"
server_pid=""
cleanup() {
  if [[ -n "$server_pid" ]]; then kill "$server_pid" 2>/dev/null || true; wait "$server_pid" 2>/dev/null || true; fi
  rm -rf "$tmp"
}
trap cleanup EXIT
mkdir -p "$tmp/plugins" "$tmp/builtin/transforms" "$tmp/config/metadata" "$tmp/audit"
unzip -q "$archive" -d "$tmp/plugins"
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
# This server binds only to loopback. Never use an existing server for write tests.
"$python" "$root/scripts/test-support/write-test-server.py" > "$tmp/server.log" 2>&1 &
server_pid=$!
for _ in {1..100}; do
  grep -q '^READY$' "$tmp/server.log" && break
  kill -0 "$server_pid" 2>/dev/null || { cat "$tmp/server.log" >&2; exit 1; }
  sleep 0.2
done
grep -q '^READY$' "$tmp/server.log" || { cat "$tmp/server.log" >&2; exit 1; }
export HOP_PLUGIN_BASE_FOLDERS="$tmp/builtin,$tmp/plugins"
export HOP_CONFIG_FOLDER="$tmp/config" HOP_AUDIT_FOLDER="$tmp/audit"
for fixture in write-single write-input; do
  if ! "$hop/hop-run.sh" -f "$root/examples/opcua/$fixture.hpl" -r local > "$tmp/$fixture.log" 2>&1; then
    cat "$tmp/$fixture.log" >&2; exit 1
  fi
  if grep -q 'ERROR:' "$tmp/$fixture.log"; then cat "$tmp/$fixture.log" >&2; exit 1; fi
  if [[ "$fixture" == write-single ]]; then
    "$python" "$root/scripts/test-support/write-test-server.py" 42
    [[ "$(grep -Fc 'opcua_write_success =' "$tmp/$fixture.log")" == 1 ]] || { cat "$tmp/$fixture.log" >&2; exit 1; }
    "$hop/hop-run.sh" -f "$root/examples/opcua/write-bad-stop.hpl" -r local > "$tmp/bad-stop.log" 2>&1 || true
    grep -Fq 'OPC UA Write returned' "$tmp/bad-stop.log" || { cat "$tmp/bad-stop.log" >&2; exit 1; }
    "$python" "$root/scripts/test-support/write-test-server.py" 42
    echo 'write-bad-stop: PASS'
  else
    "$python" "$root/scripts/test-support/write-test-server.py" 44
    [[ "$(grep -Fc 'opcua_write_success =' "$tmp/$fixture.log")" == 3 ]] || { cat "$tmp/$fixture.log" >&2; exit 1; }
    grep -Eq 'opcua_write_success = (false|N|0)' "$tmp/$fixture.log" || { cat "$tmp/$fixture.log" >&2; exit 1; }
  fi
  echo "$fixture: PASS"
done
