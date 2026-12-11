#!/usr/bin/env bash
# API 34 x86_64 emulator packages for MEGA-QA-119 smoke CI.
set -euo pipefail
repo_root="$(cd "$(dirname "$0")/.." && pwd)"
bash "$repo_root/scripts/install_android_emulator_api.sh" 34