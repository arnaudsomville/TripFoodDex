#!/usr/bin/env bash
set -euo pipefail

ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
cd "$ROOT"

if ! command -v java >/dev/null 2>&1; then
  echo "JDK 17+ is required. Install Temurin/OpenJDK 17 and retry." >&2
  exit 1
fi
if ! command -v gradle >/dev/null 2>&1; then
  echo "Gradle 8.9 is required. Install Gradle 8.9, or run the GitHub Actions workflow." >&2
  exit 1
fi
if [[ -z "${ANDROID_HOME:-}" && -z "${ANDROID_SDK_ROOT:-}" ]]; then
  echo "Set ANDROID_HOME or ANDROID_SDK_ROOT to your Android SDK directory." >&2
  exit 1
fi

SDK="${ANDROID_SDK_ROOT:-${ANDROID_HOME}}"
if [[ ! -d "$SDK/platforms/android-35" ]]; then
  echo "Android SDK Platform 35 is missing. Install it with: sdkmanager 'platforms;android-35' 'build-tools;35.0.0'" >&2
  exit 1
fi

gradle --no-daemon clean assembleDebug
printf '\nAPK generated: %s\n' "$ROOT/app/build/outputs/apk/debug/app-debug.apk"
