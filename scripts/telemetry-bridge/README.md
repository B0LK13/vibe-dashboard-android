# Vibe Dashboard Telemetry Bridge

A host-side Python agent that watches local Git repositories and sends normalized telemetry envelopes to the Vibe Dashboard Android app via ADB broadcast.

## Overview

The bridge is entirely local and opt-in. It runs on your development machine, polls configured Git repositories for new commits, and broadcasts JSON events to the app's `TelemetryBroadcastReceiver`. No data leaves your machine except through the ADB connection you control.

## Setup

Requirements:
- Python 3.10+
- `adb` available on your PATH
- An Android device or emulator with Vibe Dashboard installed

No additional Python packages are required; the bridge uses only the standard library.

## Usage

Watch the current directory and print events instead of sending them:

```bash
cd scripts/telemetry-bridge
python3 bridge.py --dry-run
```

Watch specific repositories:

```bash
python3 bridge.py --repo ~/projects/app --repo ~/projects/library --dry-run
```

Send events to a connected device:

```bash
python3 bridge.py --repo ~/projects/app
```

The bridge polls every 60 seconds and remembers the last commit hash it sent per repository.

## Privacy

- Telemetry is opt-in and disabled by default in the app.
- Event payloads contain commit metadata only: hash, title, files changed, insertions, deletions.
- Full diffs, file contents, secrets, and sensitive paths are never collected.
- Repository paths are redacted to a `~`-prefixed form before transmission.

## Troubleshooting

- **"No valid Git repositories provided"**: ensure the path contains a `.git` directory.
- **"ADB broadcast failed"**: check that a device is connected (`adb devices`) and the app is installed.
- **No commits appear**: verify the repository has commits and the bridge can read them (`git log`).
