# Performance Report — PDF Pocket

No benchmark harness exists; results below are code-evidenced unless marked [measured].

## Baseline [measured]
- Build: `BUILD SUCCESSFUL in 54s`; JVM 10 tests pass; instrumented 8 tests pass on emulator-5554.

## Findings
| ID | Severity | Finding | Impact |
|---|---|---|---|
| AUD-02 | P0 | Page grid renders every page into retained bitmaps | OOM on ordinary large PDFs |
| AUD-04 | P1 | Fixed cache filenames | Concurrent ops overwrite each other; correctness + retry cost |
| AUD-05 | P1 | Edge detection buffer underflow + off-main Compose writes | Auto-crop never works; potential UI thread corruption |
| AUD-06 | P1 | Tesseract on ML Kit listener thread | ANR risk on scan result |
| AUD-07 | P1 | File/cursor I/O on Main | Jank when opening/saving large files |
| AUD-11 | P1 | Full-document byte arrays + main-memory merger | Peak memory multiples of file size |
| PERF-07 | P2 | Camera coroutine outlives composition | Leaked work after leaving Scan |

## Planned mitigations (iteration 2)
Unique temp files, IO dispatchers for all file work, visible-only thumbnails, background OCR, fixed luma buffer, session-cache purge.

## Not measured
Startup time, open latency, peak heap, frame rate, battery. A follow-up benchmark pass is recommended after iteration 2.
