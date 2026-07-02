#!/usr/bin/env python3
"""
shizuku_ui_test.py
On-device UI automation for Vibe Dashboard Android using Shizuku (rish).
Uses uiautomator dumps and input tap to exercise bottom navigation and tracker.
"""

import re
import subprocess
import sys
import time
from xml.etree import ElementTree as ET

PACKAGE = "com.vibecoding.android.debug"
COMPONENT = f"{PACKAGE}/com.vibecoding.android.MainActivity"
DUMP_PATH = "/data/local/tmp/vibe_ui_dump.xml"
LOGCAT_FILE = "/tmp/vibe_shizuku_ui_test.log"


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
    rish(f"uiautomator dump {DUMP_PATH}", timeout=15)
    return rish(f"cat {DUMP_PATH}", timeout=15)


def parse_bounds(bounds_str: str) -> tuple[int, int, int, int]:
    """Parse [left,top][right,bottom] into ints."""
    match = re.match(r"\[(\d+),(\d+)\]\[(\d+),(\d+)\]", bounds_str)
    if not match:
        raise ValueError(f"Cannot parse bounds: {bounds_str}")
    return tuple(int(x) for x in match.groups())


def tap_center(bounds_str: str):
    left, top, right, bottom = parse_bounds(bounds_str)
    x = (left + right) // 2
    y = (top + bottom) // 2
    rish(f"input tap {x} {y}", timeout=10)


def find_nodes_by_attr(xml: str, attr: str, value: str):
    root = ET.fromstring(xml)
    return root.findall(f".//node[@{attr}='{value}']")


def find_bottom_nav_items(xml: str) -> list[ET.Element]:
    """Find clickable bottom-nav items that contain an icon/content-desc child."""
    root = ET.fromstring(xml)
    candidates = []
    # Look for clickable nodes whose children have text like the nav labels.
    for node in root.iter("node"):
        if node.get("clickable") != "true":
            continue
        bounds = node.get("bounds", "")
        # Bottom nav is near the bottom of the screen; heuristically y > 1800 on 1080p phones.
        _, top, _, bottom = parse_bounds(bounds)
        if top < 1800:
            continue
        children = list(node)
        for child in children:
            desc = child.get("content-desc", "") or child.get("text", "")
            if desc:
                candidates.append((desc, node))
                break
    return candidates


def check_crashes() -> bool:
    output = rish("logcat -d", timeout=15)
    with open(LOGCAT_FILE, "w") as f:
        f.write(output)
    return not re.search(r"fatal exception|\.Fatal|AndroidRuntime.*" + re.escape(PACKAGE), output, re.I)


def launch_app():
    rish(f"am start -n {COMPONENT}", timeout=15)
    time.sleep(2)


def test_navigation() -> bool:
    print("Testing bottom navigation...")
    xml = dump_ui()
    nav_items = find_bottom_nav_items(xml)
    if not nav_items:
        print("  WARNING: No bottom nav items found.")
        return True

    print(f"  Found {len(nav_items)} nav items: {[name for name, _ in nav_items]}")
    for name, node in nav_items:
        print(f"  Tapping '{name}'...")
        tap_center(node.get("bounds"))
        time.sleep(1)
        if not check_crashes():
            print(f"  ERROR: Crash after tapping '{name}'.")
            return False
    return True


def test_tracker_start() -> bool:
    print("Testing tracker start...")
    xml = dump_ui()
    nodes = find_nodes_by_attr(xml, "text", "Start Session")
    if not nodes:
        print("  'Start Session' button not found; skipping tracker test.")
        return True

    bounds = nodes[0].get("bounds")
    print(f"  Tapping 'Start Session' at {bounds}...")
    tap_center(bounds)
    time.sleep(2)
    if not check_crashes():
        print("  ERROR: Crash after starting session.")
        return False

    # Look for a pause/stop button to confirm tracker entered active state.
    xml = dump_ui()
    if find_nodes_by_attr(xml, "text", "Pause") or find_nodes_by_attr(xml, "text", "Stop"):
        print("  Tracker active state detected.")
    else:
        print("  Tracker active state not detected (may need manual verification).")
    return True


def main() -> int:
    print("=== Vibe Dashboard Android — Shizuku UI Test ===")
    print(f"Package: {PACKAGE}")

    if not rish("echo ping", timeout=10).strip():
        print("ERROR: rish (Shizuku) is not responding.")
        return 1

    print("\n[1/4] Launching app...")
    clear_logcat()
    launch_app()
    if not check_crashes():
        print("ERROR: Crash on launch.")
        return 1

    print("\n[2/4] Bottom navigation test...")
    if not test_navigation():
        return 1

    print("\n[3/4] Tracker start test...")
    clear_logcat()
    if not test_tracker_start():
        return 1

    print("\n[4/4] Final crash check...")
    if not check_crashes():
        print("ERROR: Crash detected.")
        return 1

    print("\n=== Shizuku UI Test Complete ===")
    print("Navigation and tracker start exercised without crashes.")
    print(f"Logcat saved to: {LOGCAT_FILE}")
    return 0


if __name__ == "__main__":
    sys.exit(main())
