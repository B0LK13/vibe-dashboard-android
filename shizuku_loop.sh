#!/usr/bin/env bash
set -euo pipefail

# shizuku_loop.sh
# On-device smoke-test loop for Vibe Dashboard Android using Shizuku (rish).
# This is used when adb is not available but the device has Shizuku running.

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
cd "$SCRIPT_DIR"

PACKAGE="com.vibecoding.android"
DEBUG_PACKAGE="${PACKAGE}.debug"
DEBUG_APK="app/build/outputs/apk/debug/app-debug.apk"
RELEASE_APK="app/build/outputs/apk/release/app-release.apk"
LOGCAT_FILE="/tmp/vibe_dashboard_shizuku_smoke_test.log"
MONKEY_EVENTS=200
MAX_RETRIES=7

usage() {
    echo "Usage: $0 [debug|release]"
    echo
    echo "Run the on-device smoke test loop via Shizuku (rish)."
    echo "Defaults to the release APK if no argument is given."
}

if [[ "${1:-}" == "-h" || "${1:-}" == "--help" ]]; then
    usage
    exit 0
fi

FLAVOR="${1:-release}"
case "$FLAVOR" in
    debug)
        APK="$DEBUG_APK"
        TARGET_PACKAGE="$DEBUG_PACKAGE"
        COMPONENT="${DEBUG_PACKAGE}/com.vibecoding.android.MainActivity"
        ;;
    release)
        APK="$RELEASE_APK"
        TARGET_PACKAGE="$PACKAGE"
        COMPONENT="${PACKAGE}/.MainActivity"
        ;;
    *)
        echo "ERROR: Unknown flavor '$FLAVOR'. Use 'debug' or 'release'."
        usage
        exit 1
        ;;
esac

if ! command -v rish >/dev/null 2>&1; then
    echo "ERROR: rish (Shizuku shell) not found in PATH."
    echo "Install Shizuku and make sure rish is available."
    exit 1
fi

echo "=== Vibe Dashboard Android — Shizuku Dev Loop ==="
echo "Flavor: $FLAVOR"
echo "Package: $TARGET_PACKAGE"
echo

APK_BASENAME="vibe-${FLAVOR}-shizuku.apk"
DEVICE_APK="/sdcard/Download/${APK_BASENAME}"
RISH_TMP="/data/local/tmp/${APK_BASENAME}"

# Copy APK to shared device storage.
echo "[1/7] Staging APK on device..."
cp "$APK" "$DEVICE_APK"

# Install via rish. rish has its own /data/local/tmp, so pipe the file in.
install_apk() {
    local reinstall="${1:-}"
    local flag=""
    [[ "$reinstall" == "reinstall" ]] && flag="-r"

    echo "  Installing ${APK_BASENAME}..."
    if ! cat "$DEVICE_APK" | rish -c "cat > '$RISH_TMP' && pm install --user 0 $flag '$RISH_TMP'" >/dev/null 2>&1; then
        echo "ERROR: Failed to install $APK_BASENAME via Shizuku."
        return 1
    fi
    echo "  Install successful."
}

launch_app() {
    echo "  Launching $COMPONENT..."
    rish -c "am start -n '$COMPONENT'" >/dev/null 2>&1
}

wait_for_activity() {
    local attempt=1
    while [[ $attempt -le $MAX_RETRIES ]]; do
        local state
        state=$(rish -c "dumpsys activity activities | grep -A2 '$COMPONENT' | head -5" 2>/dev/null || true)
        if echo "$state" | grep -q "topResumedActivity.*$COMPONENT"; then
            echo "  Activity is top resumed."
            return 0
        fi
        echo "  Waiting for activity to resume... ($attempt/$MAX_RETRIES)"
        sleep 1
        ((attempt++)) || true
    done
    return 1
}

check_crashes() {
    if rish -c "logcat -d" 2>/dev/null | grep -iE "fatal exception|\.Fatal|AndroidRuntime.*$TARGET_PACKAGE" >/dev/null; then
        echo "ERROR: Crash detected in logcat."
        return 1
    fi
    return 0
}

run_monkey() {
    echo "  Running monkey stress test ($MONKEY_EVENTS events)..."
    rish -c "monkey -p '$TARGET_PACKAGE' -v $MONKEY_EVENTS --throttle 200" >"/tmp/vibe_shizuku_monkey.log" 2>&1 || true
    echo "  Monkey log saved to /tmp/vibe_shizuku_monkey.log"
}

# Uninstall the opposite flavor to avoid FileProvider authority conflicts.
OPPOSITE_PACKAGE=""
if [[ "$FLAVOR" == "release" ]]; then
    OPPOSITE_PACKAGE="$DEBUG_PACKAGE"
else
    OPPOSITE_PACKAGE="$PACKAGE"
fi
echo "  Ensuring conflicting package $OPPOSITE_PACKAGE is not installed..."
rish -c "pm uninstall '$OPPOSITE_PACKAGE'" >/dev/null 2>&1 || true

echo "[2/7] Fresh install..."
install_apk

echo "[3/7] Verifying package..."
if ! rish -c "pm path '$TARGET_PACKAGE'" 2>/dev/null | grep -q "package:"; then
    echo "ERROR: Package $TARGET_PACKAGE not found after install."
    exit 1
fi

echo "[4/7] Launch and smoke test..."
rish -c "logcat -c" >/dev/null 2>&1 || true
launch_app
sleep 2
if ! wait_for_activity; then
    echo "ERROR: Activity did not become top resumed after fresh install."
    exit 1
fi

if ! check_crashes; then
    exit 1
fi

echo "[5/7] Stress test with monkey..."
rish -c "logcat -c" >/dev/null 2>&1 || true
run_monkey
sleep 2
if ! check_crashes; then
    echo "ERROR: Crash detected during monkey stress test."
    exit 1
fi

echo "[6/7] Upgrade / reinstall preservation test..."
rish -c "am force-stop '$TARGET_PACKAGE'" >/dev/null 2>&1 || true
rish -c "logcat -c" >/dev/null 2>&1 || true
install_apk reinstall
sleep 1
launch_app
sleep 2
if ! wait_for_activity; then
    echo "ERROR: Activity did not become top resumed after upgrade/reinstall."
    exit 1
fi

if ! check_crashes; then
    echo "ERROR: Crash detected after upgrade/reinstall."
    exit 1
fi

echo "[7/7] Capturing final logcat..."
rish -c "logcat -d" > "$LOGCAT_FILE" 2>&1

echo
if check_crashes; then
    echo "=== Shizuku Dev Loop Complete ==="
    echo "All checks passed for $FLAVOR build."
    echo "Logcat saved to: $LOGCAT_FILE"
    echo
else
    echo "=== Shizuku Dev Loop Failed ==="
    echo "Check logcat: $LOGCAT_FILE"
    exit 1
fi
