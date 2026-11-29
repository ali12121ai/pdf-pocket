# Project Architecture

Source root: `C:/Users/munaa/pdfpocket-release`. Verified against code at HEAD `3c736d9`.

## Modules and dependency direction

```
app  ──▶ core-ui ──▶ (Compose Material3, ThemePreference)
 ├──▶ pdf ──▶ data ──▶ Room 2.7.1
 ├──▶ scan ──▶ data, pdf, CameraX 1.3.4, ML Kit, tess-two
 ├──▶ ads ──▶ data, Play Services Ads/UMP, Billing 8.1.0
 └──▶ data
```

No cycle detected. `pdf` and `scan` both expose Compose screens; `app` owns `MainActivity`, NavHost and bottom navigation.

## Entry points and navigation

`MainActivity.onCreate` initialises AdMob/UMP/Billing, loads theme, then renders `NavHost` with four routes:
`tools` → `PdfToolScreen`, `scan` → `ScanScreen`, `history` → `HistoryScreen`, `settings` → `SettingsScreen`.
Bottom bar hidden on `scan` (edge-to-edge camera).

## State and persistence

- `PdfViewModel` (AndroidViewModel, keyed by unique session id) owns `PdfUiState`: file infos, page count, selected indices, output **path** (cache file), status, password flags. Session files live under `cacheDir/pdf-sessions/<session>/`.
- `ScanViewModel` owns scan pages as in-memory `ByteArray` list plus `output ByteArray` in `StateFlow` (memory risk).
- Room `PocketDatabase` v2 with `recent_files`; `MIGRATION_1_2` drops `qr_history`. Room schemas 1 and 2 exported.
- `FolderStore` persists SAF tree URIs in SharedPreferences.
- `ThemePreference`, ads-removed entitlement: SharedPreferences.

## PDF engine

`PdfRepository` wraps PDFBox Android for merge/split/rotate/crop/number/watermark/encrypt/decrypt, PdfRenderer for page rendering and JPEG compression, CameraX/tess-two for scan/OCR. All public suspend functions use `withContext(Dispatchers.IO)`.

## File access and sharing

SAF `OpenDocument`, `OpenMultipleDocuments`, `OpenDocumentTree`, `CreateDocument` only. No broad storage permission. `FileProvider` with authorities `${applicationId}.fileprovider` shares cache results; file paths XML exposes `pdf-sessions/` and cache root.

## Known structural risks (see SYSTEM_AUDIT.md)

Main-dispatcher file I/O in ViewModels, fixed cache filenames, heavy OCR on listener thread, ads not wired to real completion events.
