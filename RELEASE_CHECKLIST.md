# Release Checklist — Vibe Dashboard Android

## Build & Signing

- [ ] Release keystore configured (`app/signing/release.keystore` exists and `local.properties` has credentials).
- [ ] `signingConfigs.release` points to valid credentials.
- [ ] `./gradlew assembleRelease` succeeds.

## Shrinking & Obfuscation

- [ ] ProGuard/R8 rules added for Hilt, Room, Compose, Vico, Gson.
- [ ] R8 Kotlin metadata warnings investigated and documented.
- [ ] Release APK size is reasonable (< 50 MB).
- [ ] Release build launches without crash.

## Install & Upgrade

- [ ] Fresh install of release APK succeeds.
- [ ] Upgrade from previous debug/release build preserves session/goal/insight data.
- [ ] Rollback behavior is documented.

## Privacy & Permissions

- [ ] No unexpected network permissions.
- [ ] No telemetry or analytics without explicit opt-in.
- [ ] `android:allowBackup` documented and tested.
- [ ] Data export works and writes only to user-selected location.

## QA

- [ ] Physical-device/emulator smoke test passed.
- [ ] Tracker start/pause/resume/stop verified.
- [ ] Backgrounding and restoration verified.
- [ ] Goal creation and progress verified.
- [ ] Navigation across all tabs verified.
- [ ] Haptics verified.
- [ ] Widget adds/updates correctly.

## Documentation

- [ ] Release notes drafted.
- [ ] Known limitations documented.
- [ ] `README.md` updated with install instructions and current feature set.
- [ ] `PRODUCT_SPECIFICATION.md` reflects MVP scope.

## Verification Scripts

- [ ] `auto_verify.sh` created and passes.
- [ ] `pixel_dev_loop.sh` created and passes (or emulator equivalent).

## Final Gate

- [ ] `MVP_GAP_ANALYSIS.md` has no open P0/P1 items.
- [ ] `ROADMAP.md` has no incomplete MVP tasks.
- [ ] `EVIDENCE_LOG.md` contains all verification evidence.
- [ ] Git working tree is clean and all changes committed.
