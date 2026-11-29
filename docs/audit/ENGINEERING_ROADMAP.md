# Engineering Roadmap

Bounded loop: max 4 iterations, stagnation threshold 1. Iteration 2 fixes all verified P0 and the highest-confidence P1 items. Iteration 3 is the independent critique/repair pass. Iteration 4 is final audit/handover.

## Iteration 2 — critical and high-priority repairs

| Issue | Task | Acceptance criteria |
|---|---|---|
| AUD-01 | Guard `removeFile` against empty `sampleFiles` | JVM/instrumented test or code trace shows no crash when removing a SAF-loaded file |
| AUD-02 | Render only visible page-grid thumbnails; bound cache | Grid renders at most `visibleCount + 1` bitmaps; no full-document loop |
| AUD-03 | Atomic open: register URI then open viewer in one coroutine | `PdfViewModel.openDocument(uri)` used by DocumentsScreen; no race |
| AUD-04 | Unique temp files for render/compress/scan-share | `File.createTempFile` used; deleted in `finally`; no fixed cache names remain |
| AUD-05 | Correct luma→RGB_565 conversion; post analyzer state to Main; throttle | Edge detection reaches `Document found` path; no Compose state write off-main |
| AUD-06 | OCR Tesseract on background executor; bitmap recycled | Arabic OCR still passes; result posted to Main |
| AUD-07 | Move all file/cursor I/O to `Dispatchers.IO` | Grep shows no `readBytes`/`writeBytes`/`FileProvider.getUriForFile`/cursor query on Main coroutine path |
| AUD-08 | Narrow FileProvider to dedicated result dirs only | `file_paths.xml` has no `cache-path path='.'` |
| AUD-09 | Consent gate + real ad call after Save/Share + no reward on ad failure | `canRequestAds()` gates load/show; Result screens call `onUserAction`/`maybeShowInterstitial`; rewarded failure does not grant |
| AUD-10 | Purge stale session dirs on app start | `PdfSessionStore.clearAll` called from `MainActivity` |
| AUD-11 | Guard corrupt PDFs and `!!` on SAF streams | All stream opens use `runCatching`/elvis; merge uses temp-file mode |

## Iteration 3 — independent critique
Fresh evaluator pass on the iteration-2 diff; verify original problems solved, no new leaks/dead ends, edge cases, security implications, testability. Repair anything found.

## Iteration 4 — final audit and handover
Re-run build, unit tests, instrumented tests, release signing/alignment; write FINAL_AUDIT_REPORT.md and CHANGELOG.md.

## Deferred / owner decision required
- Real AdMob IDs and Privacy Policy URL (publisher action; never invent).
- IAP receipt validation/restore (requires publisher/server decision).
- Physical-device camera and large-PDF benchmarks (hardware unavailable).
