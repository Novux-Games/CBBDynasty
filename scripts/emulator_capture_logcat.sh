#!/usr/bin/env bash
# Capture device logcat and fail on app FATAL EXCEPTION (Play stability smoke).
set -euo pipefail

out="${1:-logcat.txt}"
pkg="${2:-dev.novux.dynasty.cbb}"

sdk_root="${ANDROID_HOME:-$HOME/Android/Sdk}"
export PATH="$sdk_root/platform-tools:$PATH"

adb logcat -d >"$out" || true

if grep -F "FATAL EXCEPTION" "$out" | grep -F "Process: $pkg," -q; then
  echo "FATAL EXCEPTION for $pkg in $out:" >&2
  grep -F "FATAL EXCEPTION" "$out" | grep -F "$pkg" || true
  exit 1
fi

echo "No FATAL EXCEPTION for $pkg in logcat ($(wc -l <"$out") lines)"