import argparse
import json
import os
import subprocess
import sys
import time
from pathlib import Path

sys.path.insert(0, str(Path(__file__).parent))

from collectors.git_collector import collect_new_commits, get_current_branch

PACKAGE = "com.vibecoding.android"
RECEIVER = f"{PACKAGE}/com.vibecoding.android.data.telemetry.TelemetryBroadcastReceiver"
POLL_INTERVAL_SECONDS = 60


def send_event_adb(event: dict, dry_run: bool = False) -> None:
    json_payload = json.dumps(event, separators=(",", ":"))
    cmd = [
        "adb", "shell", "am", "broadcast",
        "-n", RECEIVER,
        "--es", "event_json", json_payload
    ]
    if dry_run:
        print("DRY-RUN:", json.dumps(event, indent=2))
        return
    try:
        subprocess.run(cmd, check=True, stdout=subprocess.PIPE, stderr=subprocess.PIPE)
    except subprocess.CalledProcessError as e:
        print(f"ADB broadcast failed: {e.stderr.decode()}", file=sys.stderr)


def run_bridge(repo_paths: list[str], dry_run: bool = False) -> None:
    last_refs = {path: None for path in repo_paths}
    print(f"Watching repos: {repo_paths}")
    while True:
        for repo_path in repo_paths:
            commits = collect_new_commits(repo_path, since_ref=last_refs[repo_path])
            for commit in commits:
                send_event_adb(commit.to_envelope(), dry_run=dry_run)
            if commits:
                last_refs[repo_path] = commits[-1].commit_hash
        if dry_run:
            break
        time.sleep(POLL_INTERVAL_SECONDS)


def main() -> None:
    parser = argparse.ArgumentParser(description="Vibe Dashboard telemetry bridge")
    parser.add_argument("--repo", action="append", help="Git repo path to watch ( repeatable)")
    parser.add_argument("--dry-run", action="store_true", help="Print events instead of sending")
    args = parser.parse_args()

    repos = args.repo or [os.getcwd()]
    valid_repos = [r for r in repos if os.path.isdir(os.path.join(r, ".git"))]
    if not valid_repos:
        print("No valid Git repositories provided.", file=sys.stderr)
        sys.exit(1)

    run_bridge(valid_repos, dry_run=args.dry_run)


if __name__ == "__main__":
    main()
