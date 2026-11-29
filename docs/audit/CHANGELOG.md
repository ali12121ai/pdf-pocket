# Changelog

## Iteration 2 — AUDIT repairs (2026-11-29)

- AUD-01: `removeFile` no longer removes from an empty `sampleFiles` list (crash fixed).
- AUD-02: page grid bounds thumbnails to 12 visible pages and recycles bitmaps on exit.
- AUD-03: `PdfViewModel.openDocument(uri)` registers and opens a document atomically; DocumentsScreen uses it.
- AUD-04: render/compress/scan-share temp files are unique; whole-cache FileProvider path removed.
- AUD-05: scanner luma buffer converted correctly to ARGB_8888; state posted to Main; edge detection path now reachable.
- AUD-06: Arabic OCR moved to a background executor; bitmap recycled after delivery.
- AUD-07: PDF/SAF file reads, writes and cursor queries moved to `Dispatchers.IO`.
- AUD-08: FileProvider exposes only `pdf-sessions/` and `scan-share/`.
- AUD-09: ads gated on UMP consent; interstitials called after real Save/Share; rewarded ads no longer grant without an ad.
- AUD-10: stale session directories purged on app start.
- AUD-11: corrupt/unopenable SAF streams handled without `!!`; merge uses temp-file memory setting.
- SEC-03: folder picker now requests READ permission only.
- AUD-13: OCR text field bound to ViewModel state.

Verification: debug build exit 0; 11 JVM tests pass; 8 instrumented tests pass; fixed-cache-name grep returns zero.
