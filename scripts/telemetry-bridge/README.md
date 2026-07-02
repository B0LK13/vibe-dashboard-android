# Vibe Dashboard Telemetry Bridge

A small Python host agent that polls local Git repositories for new commits and forwards normalized telemetry envelopes to the Vibe Dashboard Android app via `adb` broadcast.

## Setup

Requires:

- Python 3.10+
- `git` on the host PATH
- `adb` on the host PATH when sending events to a device

No additional Python packages are required.

## Usage

Run from the `scripts/telemetry-bridge` directory.

### Dry-run against a repo (no device required)

```bash
python3 bridge.py --repo /path/to/your/repo --dry-run
```

### Watch the current directory

```bash
python3 bridge.py --dry-run
```

### Watch multiple repos

```bash
python3 bridge.py --repo /path/to/repo-one --repo /path/to/repo-two --dry-run
```

### Send events to a device

With an Android device or emulator connected and the Vibe Dashboard app installed:

```bash
python3 bridge.py --repo /path/to/your/repo
```

The bridge polls each repository every 60 seconds and sends one JSON envelope per new commit.

## Event envelope

Each commit produces an envelope like:

```json
{
  "id": "git-<commit-hash>",
  "timestamp": "2026-07-02T12:34:56Z",
  "source": "GIT",
  "type": "git.commit.created",
  "repoPath": "~/projects/my-app",
  "projectId": null,
  "durationMs": null,
  "status": null,
  "title": "commit subject",
  "summary": "3 file(s) changed, 42 insertion(s)(+), 7 deletion(s)(-)",
  "payloadJson": "{\"filesChanged\":3,\"insertions\":42,\"deletions\":7,\"commitHash\":\"<commit-hash>\"}"
}
```

Repository paths are redacted to a `~` prefix when they fall under the user's home directory.

## Privacy

- All collection is local to the host machine.
- The redacted repo path never includes the absolute home directory.
- No network requests are made by the bridge; events are delivered over `adb` to the local device.
- See the main project `PRODUCT_SPECIFICATION.md` for the app-side privacy policy.

## Troubleshooting

### "No valid Git repositories provided"

Make sure the path you pass with `--repo` contains a `.git` directory.

### `adb` command not found

Ensure the Android SDK platform-tools are installed and `adb` is on your PATH, or run in `--dry-run` mode to verify the collector without a device.

### No commits printed in dry-run

- Verify the repo has at least one commit (`git log --oneline`).
- If you previously passed `--repo` with a stale value, the collector returns commits in the range `<last-ref>..HEAD`; run without a stored state to get the full history.

### Events not received on device

- Confirm the device is connected (`adb devices`).
- Confirm the Vibe Dashboard package `com.vibecoding.android` is installed.
- The receiver class is `com.vibecoding.android.data.telemetry.TelemetryBroadcastReceiver`.
