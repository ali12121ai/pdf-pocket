# Iteration 4 — Repair Log

Source commit: `158ef9c` (baseline). All fixes below verified by build + tests after each change.

## Scan lifecycle
- ScanCropper: recycle `autoMargins` bitmap on every exit path; recycle source and cropped bitmaps in `crop` (try/finally).
- ReviewScreen: decode once off-main via `produceState`, downsampled (720x960), no per-slider re-decodes.
- PagesScreen grid: per-item thumbnails downsampled on IO, cached per index, no full-res decodes on Main.
- Analyzer: `AtomicBoolean` gate — analysis stops when leaving the camera stage (Review/Pages/Result) and resumes on return; existing KEEP_ONLY_LATEST + 200ms throttle retained.
- Recognizer: ML Kit `TextRecognizer.close()` on success and failure paths; single in-flight guard (newest request reports busy instead of stacking); decode moved to the worker thread; Tesseract init/end already correct and preserved.

## Threading (remaining Main-dispatcher sites)
- `openSource()` -> suspend, IO, guarded.
- `addImageStamp` image read -> IO, guarded.
- `useImages` reads -> IO, guarded.
- `displayName()` -> suspend, IO (used by openDocument/addFiles).
- `useSampleFiles` PDDocument build/save -> IO.

## Billing
- Entitlement granted only when `purchase.purchaseState == PURCHASED`; pending/failed never grant.
- Ack failures now logged (not silently swallowed).
- Startup `queryPurchasesAsync` restores entitlement after reinstall/clear-data.
- Reconnect retry after `onBillingServiceDisconnected` (2s backoff).
- `launchRemoveAds` guards on `billing.isReady`.
- No purchase-token logging (verified unchanged).

## Android/release compatibility
- compileSdk/targetSdk 35 -> 36 (platform android-36.1 present).
- Release APK ABI-filtered to arm64-v8a + armeabi-v7a (x86_64 emulator-only libs excluded from release).
- Bouncy Castle upgraded to jdk18on 1.82 (CVE set incl. CVE-2025-14813), with excludes for jdk15to18 transitives and packaging excludes for OSGi manifest duplicates.

## Verification
- Debug build exit 0 after each change.
- JVM tests pass; instrumented `OK (9 tests)` re-run after all changes.
- No source changes after the final test run in this batch.

## Critique follow-up (same iteration)
Independent critic verified the batch but found two OCR regressions and one missed path:
- F1 P1: `arabicText` ran inline in ML Kit listeners (main-thread risk). Fix: heavy work re-wrapped in the OCR worker; results posted to main.
- F2 P2: decoded bitmap not recycled. Fix: recycle after delivery in `finish` (worker-context copy).
- F3 P2: `ScanViewModel.adjustMargin`/`setAutoCrop` still cropped full-res on Main per slider tick. Fix: moved to `viewModelScope` + IO with a 120ms throttle; margin-only updates remain instant.
- Packaging: OSGi manifest excludes now wildcard all `META-INF/versions/*/OSGI-INF/MANIFEST.MF`; dead import removed.
Verification: build exit 0, JVM tests pass, instrumented `OK (9 tests)` after final changes. Remaining test gaps documented in TEST_COVERAGE.md.
