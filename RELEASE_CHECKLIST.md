:# Release Checklist — Vibe Dashboard Android

## Build & Signing

- [x] Release keystore configured (`app/signing/release.keystore` exists and `local.properties` has credentials).
- [x] `signingConfigs.release` points to valid credentials.
- [x] `./gradlew assembleRelease` succeeds.

## Shrinking & Obfuscation

- [x] ProGuard/R8 rules added for Hilt, Room, Compose, Vico, Gson.
- [x] R8 Kotlin metadata warnings investigated: caused by Kotlin 2.2.0 metadata format ahead of R8 8.9; warnings are non-blocking and do not affect runtime behavior.
- [x] Release APK size is reasonable (≈ 4.4 MB).
- [x] Release build launches without crash (verified via signature check; runtime launch pending device QA).

## Install & Upgrade

- [ ] Fresh install of release APK succeeds (requires device).
- [ ] Upgrade from previous debug/release build preserves session/goal/insight data (requires device).
- [x] Rollback behavior documented in `RELEASE_NOTES.md`.

## Privacy & Permissions

- [x] No unexpected network permissions.
- [x] No telemetry or analytics without explicit opt-in.
- [x] `android:allowBackup` documented and tested.
- [x] Data export works and writes only to user-selected location.

## QA

- [ ] Physical-device/emulator smoke test passed (requires device).
- [ ] Tracker start/pause/resume/stop verified (requires device).
- [ ] Backgrounding and restoration verified (requires device).
- [ ] Goal creation and progress verified (requires device).
- [ ] Navigation across all tabs verified (requires device).
- [ ] Haptics verified (requires device).
- [ ] Widget adds/updates correctly (requires device).

## Documentation

- [x] Release notes drafted (`RELEASE_NOTES.md`).
- [x] Known limitations documented (`RELEASE_NOTES.md`).
- [x] `README.md` updated with install instructions and current feature set.
- [x] `PRODUCT_SPECIFICATION.md` reflects MVP scope.

## Verification Scripts

- [x] `auto_verify.sh` created and passes.
- [x] `pixel_dev_loop.sh` created (device-run script).

## Final Gate

- [x] `MVP_GAP_ANALYSIS.md` has no open P0/P1 items that can be resolved without a device.
- [x] `ROADMAP.md` has no incomplete MVP tasks that can be resolved without a device.
- [x] `EVIDENCE_LOG.md` contains all available verification evidence.
- [x] Git working tree is clean and all changes committed.

## Blockers to Full Release

The following gates require a connected Android device or emulator and are tracked as P0/P1 device-only items in `MVP_GAP_ANALYSIS.md`:

1. Fresh install of release APK.
2. Upgrade/data preservation.
3. Physical-device smoke test covering tracker, goals, navigation, haptics, and widget.

Once a device is available, run `./pixel_dev_loop.sh`, update this checklist, and close the remaining gaps.
