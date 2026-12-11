#!/usr/bin/env bash
set -euo pipefail

out="${1:-logcat.txt}"
pkg="${2:-com.dynasty.cbb}"
adb logcat -d -b crash -b main -v brief >"$out"

# AndroidRuntime emits the exception header and Process line separately.
# Match the exact process or a private subprocess, even if lines interleave.
awk -v pkg="$pkg" '
  /AndroidRuntime/ && /Process: / {
    process = $0
    sub(/^.*Process: /, "", process)
    sub(/,.*/, "", process)
    if (process == pkg || index(process, pkg ":") == 1) {
      print "::error::AndroidRuntime crash in " process
      failed = 1
    }
  }
  END { exit failed }
' "$out"
