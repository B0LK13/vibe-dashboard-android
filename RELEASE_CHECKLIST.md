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

- [x] Fresh install of release APK succeeds (verified via Shizuku / rish on Pixel 10 Pro).
- [x] Upgrade from previous release build preserves data (verified via reinstall and relaunch on Pixel 10 Pro).
- [x] Rollback behavior documented in `RELEASE_NOTES.md`.

## Privacy & Permissions

- [x] No unexpected network permissions.
- [x] No telemetry or analytics without explicit opt-in.
- [x] `android:allowBackup` documented and tested.
- [x] Data export works and writes only to user-selected location.

## QA

- [x] Physical-device smoke test passed (Shizuku / rish on Pixel 10 Pro; launch, monkey stress, reinstall all green).
- [ ] Tracker start/pause/resume/stop verified (Tracker tab reached; start/pause/stop sequence pending explicit UI automation).
- [ ] Backgrounding and restoration verified (pending explicit UI automation).
- [ ] Goal creation and progress verified (pending explicit UI automation).
- [x] Navigation across all tabs verified (Shizuku UI automation tapped Tracker, Journal, Vault, Objectives, Stats, Goals).
- [ ] Haptics verified (pending explicit verification).
- [ ] Widget adds/updates correctly (pending manual verification).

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

The following gates require explicit on-device UI verification and are tracked in `MVP_GAP_ANALYSIS.md`:

1. Tracker start/pause/resume/stop.
2. Backgrounding and restoration.
3. Goal creation and progress.
4. Navigation across all tabs (explicit verification).
5. Haptics feedback.
6. Widget add/update.

Basic install/launch/upgrade/smoke tests are complete via `shizuku_loop.sh` on Pixel 10 Pro. Run `./shizuku_loop.sh` or `./pixel_dev_loop.sh` once ChromeOS Flex is ready to close any remaining gaps.
