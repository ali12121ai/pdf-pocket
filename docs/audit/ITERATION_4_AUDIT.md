# Iteration 4 — Audit

Source commit at start: `158ef9c` (verified in sync with origin/main). Working tree clean except audit docs.

## Independent investigations (4 parallel subagents + critic)
1. Scanner/OCR lifecycle — verified ImageProxy close and backpressure correct; found unrecycled bitmaps in ScanCropper and full-res Main decodes in Review/Pages; ML Kit recognizer never closed; analyzer ran behind non-camera stages; OCR had no in-flight guard.
2. Billing — P0: entitlement granted for pending purchases (no PURCHASED check); no startup restore; no reconnect; launch not gated on connection readiness; ack failures swallowed. No token logging; UMP gate already applied.
3. IO/memory — 13 Main-thread sites; merge streams; every mutation needs full PDDocument.load (no lazy API in pdfbox-android 2.x); cleanup verified.
4. Compatibility — targetSdk 35 behind 2026 Play requirement; BC 1.72 CVE set; x86_64 native libs shipped in release; no ABI filtering; R8 disabled; minor version staleness.

## Verified claims after fixes
All four reports cross-checked against source by the lead; fixes verified by build + tests + release artifact inspection.
