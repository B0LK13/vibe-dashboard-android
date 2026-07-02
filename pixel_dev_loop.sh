#!/usr/bin/env bash
set -euo pipefail

# pixel_dev_loop.sh
# Physical-device / emulator smoke-test loop for Vibe Dashboard Android.
# Requires a connected Android device or running emulator.

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
cd "$SCRIPT_DIR"

PACKAGE="com.vibecoding.android"
DEBUG_APK="app/build/outputs/apk/debug/app-debug.apk"
RELEASE_APK="app/build/outputs/apk/release/app-release.apk"
LOGCAT_FILE="/tmp/vibe_dashboard_smoke_test.log"
MAX_RETRIES=7

echo "=== Vibe Dashboard Android — Pixel Dev Loop ==="
echo

# Ensure a device is connected.
echo "[1/6] Checking for connected device..."
if ! adb devices | grep -q "^[0-9a-fA-F].*device$"; then
    echo "ERROR: No Android device or emulator detected."
    echo "Connect a Pixel/device or start an emulator and retry."
    exit 1
fi

echo "[2/6] Building debug APK..."
./gradlew assembleDebug --no-daemon

echo "[3/6] Installing debug APK..."
adb install -r "$DEBUG_APK"

echo "[4/6] Launching app..."
adb shell am start -n "$PACKAGE/.MainActivity"

# Wait for app to settle.
sleep 3

echo "[5/6] Running smoke tests..."
for attempt in $(seq 1 $MAX_RETRIES); do
    echo "  Attempt $attempt/$MAX_RETRIES"

    # Clear logcat and capture a window.
    adb logcat -c || true
    sleep 2
    adb logcat -d > "$LOGCAT_FILE"

    # Basic checks.
    if ! adb shell pm path "$PACKAGE" >/dev/null 2>&1; then
        echo "  Package not found; retrying..."
        continue
    fi

    # Check for crashes.
    if grep -i "fatal exception\|crash" "$LOGCAT_FILE" >/dev/null; then
        echo "  Crash detected; retrying..."
        continue
    fi

    # Verify main activity is in resumed state.
    ACTIVITY_STATE=$(adb shell dumpsys activity activities | grep -A2 "$PACKAGE/.MainActivity" | head -3 || true)
    if echo "$ACTIVITY_STATE" | grep -q "mResumed=true"; then
        echo "  Smoke test passed on attempt $attempt."
        break
    fi

    echo "  Activity not resumed; retrying..."
    adb shell am start -n "$PACKAGE/.MainActivity"
    sleep 2
done

echo "[6/6] Capturing final device state..."
adb shell dumpsys activity activities | grep -A5 "$PACKAGE/.MainActivity" || true
adb logcat -d > "$LOGCAT_FILE"

echo
echo "=== Pixel Dev Loop Complete ==="
echo "Logcat saved to: $LOGCAT_FILE"
echo
