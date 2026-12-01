# Iteration 4 — Performance Report

- Release APK 63.3 MB -> 45.6 MB via ABI filtering (x86_64 excluded) — measured artifact size.
- Bitmap lifecycle: full-res decodes removed from composition paths (Review/Pages); ScanCropper recycles; OCR off-main with in-flight guard; analyzer gated off behind non-camera stages.
- Remaining unmeasured: startup time, large-PDF open/render benchmarks, battery. Code-evidenced improvements only beyond APK size.
