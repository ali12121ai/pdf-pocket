# System Audit — PDF Pocket

Source root `C:/Users/munaa/pdfpocket-release`, HEAD `3c736d9`. Audit date 2026-11-29.
Three parallel domain audits were cross-checked against live code by the parent; subagent self-reports are not treated as evidence until verified.

## Consolidated verified findings

| ID | Severity | Finding | Evidence |
|---|---|---|---|
| AUD-01 | P0 | Merge Remove file crashes on an empty sampleFiles list | PdfViewModel.kt:76-79 — sampleFiles.removeAt(index.coerceAtMost(sampleFiles.lastIndex)) with lastIndex=-1. useSampleFiles() has no callers. |
| AUD-02 | P0 | Page grid renders and retains every page bitmap | ToolSheet.kt:325-335 — loops 0 until pageCount, ~15 MB/page at 2x ARGB_8888. |
| AUD-03 | P0 | Document open races viewer ahead of file registration | DocumentsScreen.kt:236-238 — addFiles() and openViewer() launch independent coroutines; openViewer can read empty uris. |
| AUD-04 | P1 | Fixed cache filenames allow cross-session overwrites | PdfRepository.kt:189,314,336,440; ScanScreen.kt:208. |
| AUD-05 | P1 | Scanner edge detection never completes | ScanScreen.kt:154-168 — ByteArray(w*h) copied into RGB_565 bitmap needing 2*w*h bytes; exception swallowed; Compose state written from analyzer thread. |
| AUD-06 | P1 | Arabic OCR runs Tesseract on ML Kit listener thread | Recognizer.kt:22-33,36-59 — no background executor; bitmap not recycled. |
| AUD-07 | P1 | File I/O runs on Main dispatcher | PdfViewModel.kt:105-161,250-254,578-580; ScanViewModel.kt:149-151; FileGateway.kt:21-25; DocumentsScreen.kt:99-140. |
| AUD-08 | P1 | FileProvider exposes entire cache root | file_paths.xml:4 — <cache-path path='.'> makes all cache files shareable. |
| AUD-09 | P1 | Ads not wired to real completions; consent gate absent; rewarded failure grants reward | AdController.kt:60-127,129-135; SettingsScreen.kt:71,76-77; no canRequestAds() call. |
| AUD-10 | P2 | Session cache directories never purged on restart | PdfSessionStore.kt:1-21. |
| AUD-11 | P1 | Untrusted/corrupt PDFs can crash via unguarded parsing and !! | PdfViewModel.kt:137,204,228; PdfRepository.kt:45 main-memory merge. |
| AUD-12 | P2 | Room instances built in composables are never closed | HistoryScreen.kt:40; DocumentsScreen.kt:63. |
| AUD-13 | P2 | OCR edits are discarded | ScanScreen.kt:369-381 — ocrInput local text field separate from ui.ocrText. |

## Root-cause clusters
1. **In-memory document model** — bytes/bitmaps held in state and fixed cache files (AUD-02, 04, 07, 11). Fix direction: session cache files, unique temp files, IO dispatchers.
2. **Composable-owned resources** — DB instances, camera scopes and state written from background threads (AUD-05, 12).
3. **Business wiring gaps** — ads, OCR edit binding, merge file-list symmetry, open flow race (AUD-01, 03, 09, 13).
4. **Security surface** — FileProvider path breadth and consent gating (AUD-08, 09).

## Truth-in-reporting notes
- Subagent claimed "no interstitial in normal flow" — **confirmed** by grep: `maybeShowInterstitial` only in Settings/test code.
- Subagent claimed "scanner auto-crop throws every frame" — **confirmed** by RGB_565 buffer-size calculation at `ScanScreen.kt:154-161`.
- Subagent claimed "Remove file always crashes" — **confirmed**: `sampleFiles` is empty for SAF-loaded files, so `lastIndex=-1`.
- Subagent claimed "Tesseract runs on main thread" — **confirmed by code path** (ML Kit listener); not runtime-measured. Labelled Likely for ANR impact.
- Parent finding R1-06 (local-only IAP entitlement) is **accepted risk** for an offline-first app; documented in SECURITY_AUDIT.md, not fixed in this iteration.
- No runtime memory profiling was performed; P0 memory findings are code-evidenced, not benchmarked.

## Not checked
Physical-device camera, real AdMob/Billing responses, third-party CVE scan, large-document benchmark, accessibility with screen reader.
