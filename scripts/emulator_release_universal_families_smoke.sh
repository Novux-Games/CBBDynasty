#!/usr/bin/env bash
# Families cold-start on minified release via Gradle instrumentation ([MEGA-QA-134]).
set -euo pipefail

repo_root="$(cd "$(dirname "$0")/.." && pwd)"
logcat_out="${1:-$repo_root/android/logcat-release-instrumented.txt}"

export ANDROID_HOME="${ANDROID_HOME:-$HOME/Android/Sdk}"
export PATH="$ANDROID_HOME/platform-tools:$PATH"

adb wait-for-device
adb logcat -c

cd "$repo_root/android"
./gradlew :app:connectedReleaseAndroidTest \
  -PemulatorReleaseSmoke=true \
  -PreleaseSmokeDebuggable=true \
  -PreleaseSmokeTestOnly=true \
  --no-daemon

bash "$repo_root/scripts/emulator_capture_logcat.sh" "$logcat_out"
echo "Release R8 instrumented Families smoke OK"