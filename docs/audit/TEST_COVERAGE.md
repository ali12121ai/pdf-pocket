# Test Coverage Matrix

Baseline: 10 JVM tests + 8 instrumented tests pass. Coverage is concentrated in pure PDF primitives and repository tests.

| Feature | Existing test | Gap |
|---|---|---|
| Merge page counts | `PdfMergeTest`, `P12RulesTest.v1MergeSumsPagesFromIndependentFixtures` | No concurrent merge / SAF URI failure test |
| Extract by indices | `P12RulesTest.v2ExtractUsesOriginalPageIndicesAndSizes` | No corrupt PDF test |
| Selection rules | `P12RulesTest.v3DestructiveDefaultsAreSafe` | UI integration not covered |
| Per-page ops | `P12RulesTest.v4PerPageOperationsOnlyTouchSelectedPages` | No huge document test |
| Session isolation | `P12RulesTest.p12SessionsAreIsolatedAndDisposable` | No ViewModel-level session test |
| Room migration | `RoomMigrationTest` 1→2 | Passes |
| Scan cropper | `ScanCropperTest`, `OcrLanguageTest` | No live camera-edge detection test |
| PDF viewer | `PdfViewerTest` | No large-PDF memory test |
| Ads/IAP | none | Reward, consent, interstitial cadence untested |
| Documents search/folders | none | UI and SAF fallback untested |
| Error paths | `PdfSecurityTest`, `PdfSecurityDeviceTest` | Corrupt file, denied permission, failed save untested |

## Regression tests added
- Iteration 2: `P12RulesTest.auditSessionStorePurgesStaleDirectories` (session purge).
- Iteration 3: `OpenDocumentTest.openDocumentRegistersUriAndEncryptedPdfCanBeUnlocked` (critical encrypted-open regression).

## Current status
11 JVM tests pass; 9 instrumented tests pass. Gaps remain for camera/lifecycle, ad consent, large documents and concurrent operations.
