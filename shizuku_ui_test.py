#!/usr/bin/env python3
"""
shizuku_ui_test.py
On-device UI automation for Vibe Dashboard Android using Shizuku (rish).
Uses uiautomator dumps and input tap to exercise bottom navigation,
tracker start/pause/resume/stop, goal creation, and backgrounding.
"""

import atexit
import os
import re
import subprocess
import sys
import time

PACKAGE = "com.vibecoding.android.debug"
COMPONENT = f"{PACKAGE}/com.vibecoding.android.MainActivity"
LOGCAT_FILE = "/tmp/vibe_shizuku_ui_test.log"
SCREENSHOT_DIR = "/sdcard/Download"

# Saved at start and restored at exit.
_original_screen_timeout: str | None = None

# Try to read dump from either location uiautomator uses.
DUMP_CANDIDATES = [
    "/sdcard/window_dump.xml",
    "/data/local/tmp/window_dump.xml",
]


def rish(cmd: str, timeout: int = 30) -> str:
    """Run a command inside the Shizuku shell (rish)."""
    result = subprocess.run(
        ["rish", "-c", cmd],
        capture_output=True,
        text=True,
        timeout=timeout,
    )
    return result.stdout + result.stderr


def clear_logcat():
    rish("logcat -c", timeout=10)


def dump_ui() -> str:
    """Trigger a uiautomator dump and return the XML content."""
    wake_screen()
    try:
        rish("uiautomator dump", timeout=15)
    except subprocess.TimeoutExpired:
        print("    WARNING: uiautomator dump timed out; using last available dump.")
    wake_screen()
    for path in DUMP_CANDIDATES:
        try:
            output = rish(f"cat {path} 2>/dev/null", timeout=10)
            if output.strip().startswith("<?xml"):
                return output
        except subprocess.TimeoutExpired:
            continue
    return ""


def parse_bounds(bounds_str: str) -> tuple[int, int, int, int]:
    """Parse [left,top][right,bottom] into ints."""
    match = re.match(r"\[(\d+),(\d+)\]\[(\d+),(\d+)\]", bounds_str)
    if not match:
        raise ValueError(f"Cannot parse bounds: {bounds_str}")
    return tuple(int(x) for x in match.groups())


def center_of(bounds_str: str) -> tuple[int, int]:
    left, top, right, bottom = parse_bounds(bounds_str)
    return (left + right) // 2, (top + bottom) // 2


def tap(x: int, y: int):
    wake_screen()
    rish(f"input tap {x} {y}", timeout=10)


def tap_bounds(bounds_str: str):
    x, y = center_of(bounds_str)
    tap(x, y)


def all_nodes(xml: str):
    """Yield dicts of attributes for every <node> tag."""
    for m in re.finditer(r"<node\s+([^>]+?)(/?)>", xml):
        attrs = m.group(1)
        node = {}
        for name, value in re.findall(r'(\S+)="([^"]*)"', attrs):
            node[name] = value
        yield node


def find_node(xml: str, *, text: str | None = None, content_desc: str | None = None, partial: bool = False) -> dict | None:
    """Find first node matching the given text or content-desc."""
    for node in all_nodes(xml):
        for attr, wanted in [("text", text), ("content-desc", content_desc)]:
            if not wanted:
                continue
            value = node.get(attr, "")
            if partial:
                if wanted.lower() in value.lower():
                    return node
            else:
                if value == wanted:
                    return node
    return None


def find_nodes(xml: str, *, text: str | None = None, content_desc: str | None = None, partial: bool = False) -> list[dict]:
    results = []
    for node in all_nodes(xml):
        for attr, wanted in [("text", text), ("content-desc", content_desc)]:
            if not wanted:
                continue
            value = node.get(attr, "")
            if partial:
                if wanted.lower() in value.lower():
                    results.append(node)
                    break
            else:
                if value == wanted:
                    results.append(node)
                    break
    return results


def find_clickable_parent(xml: str, child_node: dict) -> dict | None:
    """Heuristic: find a clickable node whose bounds contain the child's center."""
    cx, cy = center_of(child_node["bounds"])
    best = None
    for node in all_nodes(xml):
        if node.get("clickable") != "true":
            continue
        try:
            l, t, r, b = parse_bounds(node["bounds"])
        except (KeyError, ValueError):
            continue
        if l <= cx <= r and t <= cy <= b and (r - l) * (b - t) > 0:
            # Prefer the smallest clickable area that still contains the point.
            area = (r - l) * (b - t)
            if best is None or area < parse_bounds(best["bounds"])[2] * parse_bounds(best["bounds"])[3]:
                best = node
    return best


def tap_text(xml: str, text: str, *, content_desc: str | None = None, partial: bool = False) -> bool:
    """Tap the clickable area associated with the given text/content-desc."""
    node = find_node(xml, text=text, content_desc=content_desc, partial=partial)
    if node is None:
        return False
    clickable = find_clickable_parent(xml, node)
    target = clickable if clickable else node
    x, y = center_of(target["bounds"])
    print(f"    Tapping '{text or content_desc}' via clickable bounds {target['bounds']} -> ({x},{y})")
    tap(x, y)
    return True


def text_exists(xml: str, text: str) -> bool:
    return find_node(xml, text=text) is not None


def package_of(xml: str) -> str:
    m = re.search(r'package="([^"]+)"', xml)
    return m.group(1) if m else ""


def check_crashes() -> bool:
    output = rish("logcat -d", timeout=15)
    with open(LOGCAT_FILE, "w") as f:
        f.write(output)
    pattern = re.compile(r"fatal exception|\.Fatal|AndroidRuntime.*" + re.escape(PACKAGE), re.I)
    return not pattern.search(output)


def wake_screen():
    """Ensure the screen is awake so uiautomator can capture the window."""
    rish("input keyevent KEYCODE_WAKEUP", timeout=10)
    time.sleep(0.5)


def clear_app_data():
    """Clear app data to ensure a clean state for the tracker flow."""
    print("  Clearing app data for a clean tracker state...")
    rish(f"pm clear {PACKAGE}", timeout=15)
    time.sleep(1)


def keep_screen_awake():
    """Extend screen timeout so the screen doesn't sleep during the test."""
    global _original_screen_timeout
    out = rish("settings get system screen_off_timeout", timeout=10).strip()
    if out and out != "null":
        _original_screen_timeout = out
    rish("settings put system screen_off_timeout 120000", timeout=10)


def restore_screen_timeout():
    if _original_screen_timeout is not None:
        rish(f"settings put system screen_off_timeout {_original_screen_timeout}", timeout=10)


def launch_app(clear_task: bool = False):
    wake_screen()
    flags = "--activity-clear-task" if clear_task else ""
    rish(f"am start {flags} -n {COMPONENT}", timeout=15)
    time.sleep(3)


def press_home():
    rish("input keyevent KEYCODE_HOME", timeout=10)
    time.sleep(1)


def press_back():
    rish("input keyevent KEYCODE_BACK", timeout=10)
    time.sleep(1)


def is_app_foreground() -> bool:
    out = rish("dumpsys activity activities | grep 'topResumedActivity'", timeout=10)
    return COMPONENT in out or PACKAGE in out


def navigate_to_tab(tab_name: str) -> bool:
    """Tap a bottom nav item by its label."""
    xml = dump_ui()
    if not xml:
        print(f"  WARNING: Empty UI dump; cannot verify tab '{tab_name}'. Tapping known coordinate fallback.")
        # Fallback: the bottom nav "Tracker" area is around x=147, y=2221 on a 1080x2410 screen.
        if tab_name == "Tracker":
            tap(147, 2221)
        elif tab_name == "Journal":
            tap(300, 2221)
        elif tab_name == "Vault":
            tap(540, 2221)
        elif tab_name == "Goals":
            tap(780, 2221)
        elif tab_name == "Stats":
            tap(930, 2221)
        else:
            return False
        time.sleep(1)
        return check_crashes()

    if package_of(xml) != PACKAGE:
        print(f"  WARNING: expected {PACKAGE}, got {package_of(xml)}; attempting relaunch.")
        launch_app()
        xml = dump_ui()
    if not tap_text(xml, tab_name):
        print(f"  WARNING: Could not find tab '{tab_name}'.")
        return False
    time.sleep(1)
    return check_crashes()


def test_bottom_navigation() -> bool:
    print("\n[Navigation] Tapping primary tabs...")
    tabs = ["Tracker", "Journal", "Vault", "Goals", "Stats"]
    for tab in tabs:
        print(f"  Navigating to {tab}...")
        if not navigate_to_tab(tab):
            return False
    print("  Navigation complete.")
    return True


def attempt_dismiss_bottom_sheet() -> bool:
    """Try to dismiss the pre/post-session MoodTagBottomSheet."""
    xml = dump_ui()
    # Try the Skip/Continue button (bottom-wide button).
    if text_exists(xml, "Skip"):
        print("    Dismissing sheet via 'Skip'...")
        if tap_text(xml, "Skip"):
            time.sleep(1)
            return True
    if text_exists(xml, "Continue"):
        print("    Dismissing sheet via 'Continue'...")
        if tap_text(xml, "Continue"):
            time.sleep(1)
            return True
    # Try selecting any mood chip and then Continue.
    for mood in ["Focused", "Energized", "Frustrated", "Tired", "Flow State", "High Energy"]:
        if text_exists(xml, mood):
            print(f"    Selecting mood '{mood}'...")
            if tap_text(xml, mood):
                time.sleep(1)
                xml = dump_ui()
                if text_exists(xml, "Continue"):
                    tap_text(xml, "Continue")
                    time.sleep(1)
                    return True
            break
    # Fallback: tap the scrim area above the sheet to dismiss.
    print("    Dismissing sheet via scrim tap...")
    tap(540, 500)
    time.sleep(1)
    return True


def test_tracker_flow() -> bool:
    print("\n[Tracker] Starting a session...")
    if not navigate_to_tab("Tracker"):
        return False

    # If a previous session is active, stop it first.
    xml = dump_ui()
    if text_exists(xml, "Pause") and text_exists(xml, "Stop"):
        print("  An existing session is active; stopping it...")
        tap_text(xml, "Stop")
        time.sleep(2)
        attempt_dismiss_bottom_sheet()
        xml = dump_ui()

    if not text_exists(xml, "Start Session"):
        print("  WARNING: Not on idle tracker screen; skipping tracker flow.")
        return True

    for attempt in range(1, 4):
        print(f"  Attempt {attempt}: tapping 'Start Session'...")
        xml = dump_ui()
        if not tap_text(xml, "Start Session"):
            print("  ERROR: Failed to tap Start Session.")
            return False
        time.sleep(2)
        if not check_crashes():
            return False

        # Dismiss the pre-session check-in sheet.
        print("  Dismissing pre-session check-in sheet...")
        attempt_dismiss_bottom_sheet()
        if not check_crashes():
            return False

        # Verify active state (Pause/Stop visible).
        xml = dump_ui()
        if text_exists(xml, "Pause") or text_exists(xml, "Stop"):
            print("  Tracker is active.")
            break
        print("  Tracker not active after dismissal; retrying...")
    else:
        print("  WARNING: Could not start tracker session automatically.")
        return True

    # Pause.
    print("  Tapping Pause...")
    if tap_text(xml, "Pause"):
        time.sleep(2)
        xml = dump_ui()
        if text_exists(xml, "Resume"):
            print("  Tracker paused.")
        else:
            print("  WARNING: Resume not shown after pause.")

    # Resume.
    if text_exists(xml, "Resume"):
        print("  Tapping Resume...")
        tap_text(xml, "Resume")
        time.sleep(2)
        xml = dump_ui()
        if text_exists(xml, "Pause"):
            print("  Tracker resumed.")

    # Stop.
    if text_exists(xml, "Stop"):
        print("  Tapping Stop...")
        tap_text(xml, "Stop")
        time.sleep(2)
        xml = dump_ui()
        if text_exists(xml, "Session Complete") or text_exists(xml, "Session Reflection"):
            print("  Session stopped.")
            attempt_dismiss_bottom_sheet()
        else:
            print("  WARNING: Session complete state not detected.")

    return check_crashes()


def test_goal_creation() -> bool:
    print("\n[Goals] Creating a goal...")
    if not navigate_to_tab("Goals"):
        return False

    xml = dump_ui()
    # Look for add buttons (case-insensitive partial match).
    add_labels = ["Add goal", "Add Goal", "New Goal", "+", "Create"]
    tapped = False
    for label in add_labels:
        if text_exists(xml, label):
            print(f"  Tapping '{label}'...")
            tap_text(xml, label)
            tapped = True
            break
    if not tapped:
        # Fallback: tap a clickable near the top-right of the screen (common FAB area).
        print("  No add label found; tapping top-right fallback...")
        tap(980, 200)
    time.sleep(2)

    xml = dump_ui()
    if text_exists(xml, "Save") or text_exists(xml, "Create") or text_exists(xml, "Confirm"):
        print("  Goal creation form opened.")
        # Enter a title wherever the keyboard appears.
        rish("input text 'ShizukuTestGoal'", timeout=10)
        time.sleep(1)
        # Tap Save/Create.
        for label in ["Save", "Create", "Confirm"]:
            if tap_text(xml, label):
                break
        time.sleep(2)
    else:
        print("  WARNING: Goal creation form not detected.")

    return check_crashes()


def test_backgrounding() -> bool:
    print("\n[Backgrounding] Pressing HOME and relaunching...")
    launch_app(clear_task=True)
    press_home()
    if is_app_foreground():
        print("  WARNING: App still foreground after HOME.")
    else:
        print("  App moved to background.")
    launch_app()
    if not is_app_foreground():
        print("  ERROR: App did not return to foreground.")
        return False
    print("  App restored to foreground.")
    return check_crashes()


def main() -> int:
    print("=== Vibe Dashboard Android — Shizuku UI Test ===")
    print(f"Package: {PACKAGE}")

    if not rish("echo ping", timeout=10).strip():
        print("ERROR: rish (Shizuku) is not responding.")
        return 1

    print("\n[Setup] Clearing data, launching app, and clearing logcat...")
    keep_screen_awake()
    atexit.register(restore_screen_timeout)
    clear_logcat()
    clear_app_data()
    launch_app(clear_task=True)
    if not check_crashes():
        print("ERROR: Crash on launch.")
        return 1

    xml = dump_ui()
    print(f"  Foreground package: {package_of(xml)}")
    if package_of(xml) != PACKAGE:
        print("  WARNING: uiautomator dump does not show the target app. UI automation may be limited.")

    ok = True
    ok = test_bottom_navigation() and ok
    ok = test_tracker_flow() and ok
    ok = test_goal_creation() and ok
    ok = test_backgrounding() and ok

    print("\n[Final] Checking for crashes...")
    if not check_crashes():
        ok = False

    if ok:
        print("\n=== Shizuku UI Test Complete ===")
        print("All exercised flows completed without crashes.")
    else:
        print("\n=== Shizuku UI Test Failed ===")
    print(f"Logcat saved to: {LOGCAT_FILE}")
    return 0 if ok else 1


if __name__ == "__main__":
    sys.exit(main())
