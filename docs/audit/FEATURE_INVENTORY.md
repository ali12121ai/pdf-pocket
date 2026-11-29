# Feature Inventory

Verified from code at HEAD `3c736d9`; not from docs.

## Navigation
- Tools tab: hero, View PDF tile, 12 tool tiles.
- Scan tab: full-screen camera, edge detection, review, pages grid, Export PDF, Recognise text, Copy text, discard prompt.
- History tab: local recent files (QR section removed).
- Settings tab: theme (System/Light/Dark), ads toggle, rewarded ad, remove-ads IAP, banner, test interstitial.

## ToolKey enum (`ToolSheet.kt:62-75`)
1. MERGE — multi-select, per-file password, remove/reorder (up/down), `Merge N files · M pages`.
2. EXTRACT — page grid, default none selected.
3. DELETE — page grid, default none, refuses delete-all.
4. ORGANISE — rotate selected / reverse all.
5. COMPRESS — whole document, presets Small/Balanced/Best.
6. CROP — margin points, page grid.
7. NUMBER — page numbers by original index.
8. WATERMARK — text, page grid.
9. TO_IMAGES — one JPEG per selected page.
10. UNLOCK — password inline.
11. PROTECT — new password inline.
12. IMAGES_TO_PDF — multi-image picker.

Shared result screen: Save (SAF), Share (FileProvider), Preview (in-memory viewer), Done.

## Documents screen
Recents (Room), persisted folders (SAF tree), MediaStore query, search, lazy thumbnail rows, honest empty state, Add folder, Browse files, inline password dialog for locked PDFs.

## PDF engine (`PdfRepository`)
`pageCount`, `merge`, `rotate`, `reverse`, `movePage`, `extractIndices`, `rotateIndices`, `cropIndices`, `numberIndices`, `watermarkIndices`, `imagesForIndices`, `isEncrypted`, `decrypt`, `protect`, `deletePages`, `cropPages`, `addPageNumbers`, `textWatermark`, `renderPage`, `pagesToImages`, `imagesToPdf`, `compress`, `extractPages`.

## Tests
JVM: `P12RulesTest`, `PdfMergeTest`, `PdfPageOpsTest`, `PdfSecurityTest` (10 total).
Instrumented: `FilePipelineTest`, `OcrLanguageTest`, `PdfSecurityDeviceTest`, `PdfStampTest`, `PdfViewerTest`, `RoomMigrationTest`, `ScanCropperTest` (8 total).
