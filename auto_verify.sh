#!/usr/bin/env bash
set -euo pipefail

# auto_verify.sh
# Automated verification pipeline for Vibe Dashboard Android.
# Runs unit tests, lint, debug/release builds, and APK signature verification.

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
cd "$SCRIPT_DIR"

APKSIGNER="${ANDROID_SDK_ROOT:-$ANDROID_HOME}/build-tools/35.0.0/apksigner"
RELEASE_APK="app/build/outputs/apk/release/app-release.apk"
DEBUG_APK="app/build/outputs/apk/debug/app-debug.apk"

echo "=== Vibe Dashboard Android — Automated Verification ==="
echo "Working directory: $(pwd)"
echo

echo "[1/5] Running unit tests..."
./gradlew test --no-daemon

echo "[2/5] Running lint..."
./gradlew lint --no-daemon

echo "[3/5] Building debug APK..."
./gradlew assembleDebug --no-daemon

echo "[4/5] Building signed release APK..."
./gradlew assembleRelease --no-daemon

echo "[5/5] Verifying release APK signature..."
if [ ! -f "$RELEASE_APK" ]; then
    echo "ERROR: Release APK not found at $RELEASE_APK"
    exit 1
fi
"$APKSIGNER" verify --verbose "$RELEASE_APK"

echo
echo "=== Verification Complete ==="
echo "Debug APK:  $DEBUG_APK"
echo "Release APK: $RELEASE_APK"
echo
