# Audit Ledger

Root read: `C:/Users/munaa/pdfpocket-release`. Git HEAD at start: `3c736d9`. `git status --short` clean at start.

## Frame
PDF Pocket is an offline Android PDF utility: viewer, page tools, merge, scan/OCR, local history, ad-supported with optional IAP. Core journeys: View PDF → Documents → Viewer; tool tile → pick → review → result; Scan → camera → review → pages → export/OCR; History/Settings.

## Baseline
- Build: `:app:assembleDebug :app:assembleDebugAndroidTest :app:testDebugUnitTest` BUILD SUCCESSFUL (54s).
- Instrumented: `OK (8 tests)` on emulator-5554 after uninstalling release-signed APK (signature mismatch with debug build).
- Release (prior session, re-verification pending): v2 signature, zipalign 16KB exit 0.

## Surface map
To be filled from source: 6 Gradle modules, 45 Kotlin files, 7 instrumented tests, 4 JVM tests, 4 bottom-bar routes, Room v2 with `recent_files`, SAF folder grants, FileProvider, AdMob/UMP/Billing.

## Findings
(none yet — discovery phase)

## Iteration 2 verification
- build exit 0; 11 JVM tests; 8 instrumented tests; fixed-cache-name grep 0 hits.
- All AUD-01..AUD-11 implemented. Awaiting independent critique (Stage F) before final sign-off.

## Iteration 3
Independent critique rejected iteration-2 sign-off; P0 URI-registration regression confirmed and fixed; all P1 residuals fixed. Final verification: build 0, 11 JVM + 9 instrumented tests pass, release v2 + zipalign pass.

## Not yet checked
Physical-device camera, real AdMob/Billing responses, large-PDF benchmarks, third-party CVE scan.



## R1 findings (parent inspection, before subagent synthesis)

- **R1-01 · P1 · Likely** — Main-dispatcher file I/O. `PdfViewModel.kt:105-124` (`unlockFileAt`), `:127-161` (`addFiles`), `:250-254` (`applyResult` → `storeOutput`), `:578-580` (`save`), `ScanViewModel.kt:149-151`, `FileGateway.kt:21-25`. Whole PDF bytes are read from SAF URIs and written to cache/SAF targets on `viewModelScope.launch` (Main). Large files can jank/ANR. Fix: move writes/reads to `Dispatchers.IO` via `withContext`.
- **R1-02 · P1 · Verified by code** — Fixed cache filenames cause cross-session collisions: `PdfRepository.kt:189` (`pages-source.pdf`), `:314` (`viewer-page.pdf`), `:336` (`viewer-source.pdf`), `:440` (`compress-source.pdf`), `ScanScreen.kt:208` (`scan-share.pdf`). Two simultaneous operations overwrite each other → wrong/corrupt output. Fix: `File.createTempFile` + delete in `finally`.
- **R1-03 · P1 · Likely** — OCR on wrong thread. `Recognizer.kt:22-33` runs `arabicText()` (TessBaseAPI init + recognition, `:36-59`) inside ML Kit success/failure listeners, which are delivered on the main thread unless configured; no `Bitmap.recycle()`. Fix: background executor, post result to Main, recycle bitmap.
- **R1-04 · P1 · Verified by code** — Ad revenue loop is dead in production: `maybeShowInterstitial()` is only called from a Settings test button (`SettingsScreen.kt:76-77`) and internal debug panel (`AdController.kt:226-228`); no call after real Save/Share/Result. `showRewarded()` grants the reward when no ad is loaded (`AdController.kt:129-135`). Fix: call after successful Save/Share on Result screens; do not reward on load failure.
- **R1-05 · P2 · Verified by code** — `PdfSessionStore.kt:1-21` cleans only the current session; stale session directories accumulate across app restarts. Fix: purge dirs older than 24 h on app start.
- **R1-06 · P2 · Verified by code** — `AdController.kt:138-139` stores remove-ads entitlement only in local SharedPreferences; trivially forgeable. Offline-first design makes server validation optional, but no receipt verification exists. Record as accepted risk / roadmap item.
- **R1-07 · P2 · Likely** — `DocumentsScreen.kt:99-140` performs folder and MediaStore cursor queries directly in `LaunchedEffect` (Main). Fix: `withContext(Dispatchers.IO)`.

## Iteration 4 — reconciliation (2026-12-01)
- Git: HEAD `158ef9c`, remote `origin` = `github.com:ali12121ai/pdf-pocket.git`, fetch clean, 0 ahead / 0 behind.
- LOOP_STATE inconsistencies corrected: iteration field now 4; phase set to RECONCILIATION; R1-01..R1-05/R1-07 marked resolved with evidence; R1-06 kept as accepted risk (publisher decision).
- Prior history preserved; nothing erased.
