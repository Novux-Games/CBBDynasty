#!/usr/bin/env bash
# CI: debug + release universal Families emulator smoke ([MEGA-QA-119], [MEGA-QA-134]).
set -euo pipefail

api_level="${1:-34}"
repo_root="$(cd "$(dirname "$0")/.." && pwd)"
logcat_main="$repo_root/android/logcat.txt"
logcat_release="$repo_root/android/logcat-release-smoke.txt"

export ANDROID_HOME="${ANDROID_HOME:-$HOME/Android/Sdk}"
export PATH="$ANDROID_HOME/platform-tools:$PATH"

adb wait-for-device
adb logcat -c

cd "$repo_root/android"
./gradlew :app:assembleDebug :app:assembleDebugAndroidTest :app:connectedDebugAndroidTest \
  -Pandroid.testInstrumentationRunnerArguments.class=dev.novux.dynasty.cbb.Api34AppLaunchSmokeTest \
  --no-daemon

export VERSION_CODE
VERSION_CODE="$(bash "$repo_root/scripts/resolve_app_version_code.sh")"
export VERSION_CODE
echo "Release smoke versionCode=$VERSION_CODE (API $api_level)"

bash "$repo_root/scripts/build_release_universal_apk.sh"
bash "$repo_root/scripts/emulator_release_universal_families_smoke.sh" \
  "$repo_root/android/app/build/outputs/sideload/release/universal.apk" \
  "$logcat_release"

adb logcat -d >"$logcat_main"
bash "$repo_root/scripts/emulator_capture_logcat.sh" "$logcat_main" "dev.novux.dynasty.cbb"

echo "Emulator Families smoke complete (API $api_level)"