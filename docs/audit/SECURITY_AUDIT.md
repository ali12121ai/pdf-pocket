# Security Audit — PDF Pocket

Verified against source at HEAD `3c736d9`. User documents treated as confidential.

## Positive controls (verified)
- SAF-only document access; no broad storage permission (`AndroidManifest.xml`).
- `android:allowBackup="false"`, no exported components except launcher.
- `FileProvider` grant URI permissions for sharing; no document names/content in analytics (`data/Analytics.kt`).
- Room migration v1→v2 drops `qr_history` and preserves `recent_files`; migration test passes.
- Signing keystore and passwords are in gitignored `local.properties`, not committed.

## Findings
| ID | Severity | Finding | Disposition |
|---|---|---|---|
| AUD-08 | P1 | `file_paths.xml:4` exposes whole cache via `<cache-path path='.'>` | Fix in iteration 2 |
| AUD-09 | P1 | Ads initialize without `canRequestAds()` consent gate | Fix in iteration 2 |
| SEC-02 | P2 | Google test AdMob IDs ship in release | Documented; requires owner's real IDs before publish |
| SEC-03 | P2 | Folder picker takes persistent WRITE grant it never uses | Fix: request READ-only tree flag |
| SEC-04 | P2 | IAP entitlement client-only, no restore, grants on OK without checking purchase state | Documented; receipt validation needs server/publisher decision |
| SEC-05 | P2 | Unbounded in-memory parsing of untrusted PDFs (pdfbox-android 2.0.27.0) | Partially mitigated by AUD-04/AUD-07/AUD-11; CVE scan blocked |
| SEC-06 | P3 | Release `isMinifyEnabled=false`; SDK-merged AD_ID/adservices permissions | Documented, not fixed |
| SEC-07 | P3 | OCR text copied to clipboard | Documented; user-initiated action |

Redaction: signing credential values read from `local.properties` are not reproduced here.
