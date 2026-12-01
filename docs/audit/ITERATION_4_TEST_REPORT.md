# Iteration 4 — Test Report

## Commands executed (this iteration)
- `gradle --no-daemon :app:assembleDebug :app:testDebugUnitTest :app:assembleDebugAndroidTest` -> BUILD SUCCESSFUL.
- `adb install` debug APK + androidTest APK; `am instrument -w` -> `OK (9 tests)` after each fix batch.
- `gradle :app:assembleRelease` -> BUILD SUCCESSFUL; `apksigner verify --verbose` -> v2 true; `zipalign -c -P 16 4` -> exit 0; release APK 45.6 MB, libs only arm64-v8a + armeabi-v7a.

## Coverage status
- JVM: 11 tests (rules, merge, page ops, security, session purge).
- Instrumented: 9 tests (file pipeline, OCR languages, open-document regression, security device, stamp, viewer, Room migration, cropper, misc).
- Gaps (unchanged, documented): billing flows, analyzer gate, OCR busy/thread paths, downsample decodes, large-document benchmarks, physical-device camera.

## Honesty note
Test results above are reproduced this iteration (fresh emulator boot), not copied from history. Pending-purchase and real-ad behavior cannot be exercised without a Play/AdMob account; compile-time + code-review evidence only.
