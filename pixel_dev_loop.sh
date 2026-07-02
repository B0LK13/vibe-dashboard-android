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

usage() {
    echo "Usage:"
    echo "  $0 [adb_host[:port]]"
    echo "  $0 --pair <host:port> <pairing_code>"
    echo
    echo "Physical-device / emulator smoke-test loop for Vibe Dashboard Android."
    echo
    echo "Examples:"
    echo "  $0                           # Use any USB-attached device or running emulator"
    echo "  $0 192.168.1.42              # adb connect to a network Android device"
    echo "  $0 chromeos-flex.local:5555  # adb connect to a ChromeOS Flex/Android subsystem"
    echo
    echo "Wireless debugging / Shizuku pairing (Android 11+):"
    echo "  $0 --pair 192.168.1.42:42073 abcdefgh"
    echo "  $0 192.168.1.42:5555         # after pairing, connect normally"
    echo
    echo "You can also set ADB_HOST env var instead of passing an argument."
}

# Parse arguments.
ADB_HOST=""
PAIR_TARGET=""
PAIR_CODE=""

if [[ "${1:-}" == "--pair" ]]; then
    if [[ $# -lt 3 ]]; then
        echo "ERROR: --pair requires <host:port> <pairing_code>"
        usage
        exit 1
    fi
    PAIR_TARGET="$2"
    PAIR_CODE="$3"
    shift 3
    # After pairing, remaining arg (if any) is the connect target.
    ADB_HOST="${1:-${ADB_HOST:-}}"
elif [[ "${1:-}" == "-h" || "${1:-}" == "--help" ]]; then
    usage
    exit 0
else
    ADB_HOST="${1:-${ADB_HOST:-}}"
fi

echo "=== Vibe Dashboard Android — Pixel Dev Loop ==="
echo

# Pair first if requested (Android 11+ wireless debugging / Shizuku).
if [[ -n "$PAIR_TARGET" && -n "$PAIR_CODE" ]]; then
    echo "[0/6] Pairing with wireless ADB target $PAIR_TARGET..."
    if ! adb pair "$PAIR_TARGET" "$PAIR_CODE"; then
        echo "ERROR: adb pair $PAIR_TARGET failed."
        echo "Make sure wireless debugging is enabled and the pairing code is current."
        exit 1
    fi
fi

# Ensure a device is connected.
echo "[1/6] Checking for connected device..."

connect_network_device() {
    local host="$1"
    local connect_target="$host"

    # Append default adb TCP port if not provided.
    if [[ "$host" != *:* ]]; then
        connect_target="${host}:5555"
    fi

    echo "  Network ADB host requested: $host (connecting to $connect_target)"
    adb disconnect "$connect_target" >/dev/null 2>&1 || true

    if ! adb connect "$connect_target"; then
        echo "ERROR: adb connect to $connect_target failed."
        echo "Make sure the target device has ADB over network enabled."
        echo "On ChromeOS Flex: Settings > Developers > Linux development environment > Enable ADB debugging."
        return 1
    fi

    # Allow a few seconds for the connection to settle.
    local attempt=1
    while [[ $attempt -le 10 ]]; do
        if adb devices | grep -qE "^${connect_target//./\\.}.*device$"; then
            echo "  Network device connected: $connect_target"
            return 0
        fi
        echo "  Waiting for network device to come online... ($attempt/10)"
        sleep 1
        ((attempt++)) || true
    done

    echo "ERROR: Network device $connect_target did not come online."
    adb disconnect "$connect_target" >/dev/null 2>&1 || true
    return 1
}

if [[ -n "$ADB_HOST" ]]; then
    connect_network_device "$ADB_HOST" || exit 1
else
    if ! adb devices | grep -qE "^[0-9a-fA-F].*device$|^[0-9]+\\.[0-9]+\\.[0-9]+\\.[0-9]+:[0-9]+.*device$"; then
        echo "ERROR: No Android device or emulator detected."
        echo "Connect a Pixel/device, start an emulator, or pass an ADB network host."
        usage
        exit 1
    fi
fi

# Cleanup: disconnect the network ADB host on exit if we connected it.
cleanup() {
    if [[ -n "$ADB_HOST" ]]; then
        local disconnect_target="$ADB_HOST"
        [[ "$ADB_HOST" == *:* ]] || disconnect_target="${ADB_HOST}:5555"
        echo "  Disconnecting network ADB host $disconnect_target..."
        adb disconnect "$disconnect_target" >/dev/null 2>&1 || true
    fi
}
trap cleanup EXIT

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
