# Baseline Report

Date: 2026-11-29. Source root: `C:/Users/munaa/pdfpocket-release`. Git HEAD `3c736d9`.

## Build
`gradle --no-daemon :app:assembleDebug :app:assembleDebugAndroidTest :app:testDebugUnitTest`
→ `BUILD SUCCESSFUL in 54s`, exit 0.

## Tests
- JVM unit tests: pass (10 tests).
- Instrumented tests on `emulator-5554` (Pixel_10_Pro): `OK (8 tests)`, exit 0.
- First install attempt failed with `INSTALL_FAILED_UPDATE_INCOMPATIBLE` because a release-signed APK was on the device; resolved by `adb uninstall` before installing debug APK. This is an environment artifact, not a code defect.

## Signing / packaging (verified in previous session, re-run pending after fixes)
`apksigner verify --verbose app-release.apk` → `Verifies`, v1 false, v2 true.
`zipalign -c -P 16 4 app-release.apk` → exit 0.

## Runtime observations
Emulator camera preview is black; camera HAL instability caused transient `Process crashed` on some instrumented runs, but a clean rerun completed all 8 tests.

## Baseline quality
Build/test green. No measured startup, memory or rendering benchmarks exist yet; performance findings are code-evidenced, not measured.
