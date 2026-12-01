# Iteration 4 — Security Report

- Billing: entitlement now gated on `PURCHASED`; pending/failed never grant; ack errors logged; startup restore; no purchase-token logging (verified).
- Bouncy Castle upgraded jdk15to18 1.72 -> jdk18on 1.82 (published CVE set), excludes clean, runtime exercised by on-device encrypt/decrypt test.
- FileProvider still limited to `pdf-sessions/` and `scan-share/`; no broad storage permission.
- Remaining accepted items (unchanged): local-only entitlement persistence (no server verification — publisher decision), real AdMob IDs still required, test IDs ship in release build by design until replaced.
