#!/usr/bin/env bash
# Install emulator system image for API level (MEGA-QA-119 matrix).
set -euo pipefail

api_level="${1:-34}"
repo_root="$(cd "$(dirname "$0")/.." && pwd)"
bash "$repo_root/scripts/install_android_sdk.sh" >/dev/null

SDK_ROOT="${ANDROID_HOME:-$HOME/Android/Sdk}"
export ANDROID_HOME="$SDK_ROOT"
export ANDROID_SDK_ROOT="$SDK_ROOT"
export PATH="$SDK_ROOT/cmdline-tools/latest/bin:$SDK_ROOT/platform-tools:$SDK_ROOT/emulator:$PATH"

pkg="system-images;android-${api_level};google_apis;x86_64"

for _ in $(seq 1 100); do echo y; done | sdkmanager --licenses >/dev/null 2>&1 || true
sdkmanager --install \
  "emulator" \
  "platform-tools" \
  "platforms;android-${api_level}" \
  "$pkg"

echo "API ${api_level} emulator system image ready"