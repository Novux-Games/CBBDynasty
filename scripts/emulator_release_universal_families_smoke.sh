#!/usr/bin/env bash
# Install R8 universal APK, run Families cold-start on device, assert no crash ([MEGA-QA-134]).
set -euo pipefail

repo_root="$(cd "$(dirname "$0")/.." && pwd)"
apk="${1:-$repo_root/android/app/build/outputs/sideload/release/universal.apk}"
logcat_out="${2:-$repo_root/android/logcat-release-smoke.txt}"

bash "$repo_root/scripts/install_android_sdk.sh" >/dev/null
sdk_root="${ANDROID_HOME:-$HOME/Android/Sdk}"
export PATH="$sdk_root/platform-tools:$PATH"

if [[ ! -f "$apk" ]]; then
  echo "APK not found: $apk (run scripts/build_release_universal_apk.sh first)" >&2
  exit 1
fi

pkg="com.dynasty.cbb"
test_runner="${pkg}.test/androidx.test.runner.AndroidJUnitRunner"
test_class="dev.novux.dynasty.cbb.ReleaseR8FamiliesSmokeTest"

adb wait-for-device
adb logcat -c
adb shell pm clear "$pkg" || true

echo "Installing universal release APK: $apk"
adb install -r "$apk"

cd "$repo_root/android"
./gradlew :app:assembleDebugAndroidTest --no-daemon -q

test_apk="$(ls -1 "$repo_root/android/app/build/outputs/apk/androidTest/debug/"*.apk | head -1)"
echo "Installing release androidTest: $test_apk"
adb install -r "$test_apk"

adb shell pm clear "$pkg"
adb logcat -c

echo "Running $test_class on installed universal release build"
adb shell am instrument -w \
  -e class "${test_class}#releaseColdStart_familiesPath_reachesHomeMenu" \
  "$test_runner"

bash "$repo_root/scripts/emulator_capture_logcat.sh" "$logcat_out" "dev.novux.dynasty.cbb"
echo "Release universal Families smoke OK"