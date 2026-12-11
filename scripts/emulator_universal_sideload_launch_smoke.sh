#!/usr/bin/env bash
# Install bundletool universal APK and cold-start without instrumentation ([MEGA-QA-134]).
set -euo pipefail

repo_root="$(cd "$(dirname "$0")/.." && pwd)"
apk="${1:-$repo_root/android/app/build/outputs/sideload/release/universal.apk}"
logcat_out="${2:-$repo_root/android/logcat-release-smoke.txt}"

export ANDROID_HOME="${ANDROID_HOME:-$HOME/Android/Sdk}"
export PATH="$ANDROID_HOME/platform-tools:$PATH"

if [[ ! -f "$apk" ]]; then
  echo "APK not found: $apk (run scripts/build_release_universal_apk.sh first)" >&2
  exit 1
fi

pkg="com.dynasty.cbb"
activity="dev.novux.dynasty.cbb.MainActivity"

adb wait-for-device
adb logcat -c
adb shell pm clear "$pkg" || true

echo "Installing universal release APK: $apk"
adb install -r "$apk"

adb logcat -c
adb shell am start -n "$pkg/$activity"
sleep 20

adb logcat -d >"$logcat_out"
bash "$repo_root/scripts/emulator_capture_logcat.sh" "$logcat_out" "dev.novux.dynasty.cbb"
echo "Universal sideload launch smoke OK"