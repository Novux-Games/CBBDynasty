#!/usr/bin/env bash
# Surface a bounded failure summary in the Actions check annotations.
set -euo pipefail
log=$(mktemp)
trap 'unlink "$log"' EXIT
if "$@" 2>&1 | tee "$log"; then
  exit 0
else
  status=$?
fi
summary=$(grep -Ei 'failed|exception|error|^>|^e:|^ +at |not found' "$log" | grep -v '^> Task' | tail -20 || true)
summary=${summary:-$(tail -10 "$log")}
summary=${summary:0:3500}
summary=${summary//%/%25}
summary=${summary//$'\r'/%0D}
echo "::error::${summary//$'\n'/%0A}"
exit "$status"
