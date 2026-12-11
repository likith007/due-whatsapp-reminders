# Duesy Release Notes — v2.6.0

## Highlights
- **Actionable dashboard**: stat cards now deep-link into filtered work queues (customers, overdue, 90+ urgent, reminders, history).
- **Aging snapshot**: dashboard aging buckets (0-30 / 31-60 / 61-90 / 90+) with quick filters.
- **Faster collection workflow**: quick actions + animated FAB (Import, Add number, Reminders) and improved empty states.
- **Better payment entry**: payment recording moved to a modal bottom sheet with remaining-after-payment preview (paise-safe; no silent invalid-to-zero).
- **Promise-to-pay flow**: add promise from customer detail and track due/overdue/kept/broken in History.
- **Reminder preview flow**: editable WhatsApp reminder message preview before launch + confirmation status tracking.
- **Customer detail timeline**: shows recent payments and recent reminder activity, plus copy-payment-details action.
- **Exports**: added Payments CSV and Overdue Report CSV exports (local file via SAF).
- **UI polish**: premium emerald hero/cards retained, loading skeleton tweak, bottom-sheet/detail scrollability improvements.

## Safety
- No destructive DB migration (Room v3 intact). Existing data preserved.
- Money calculations remain integer paise (`Long`).
- Package ID unchanged: `in.likith007.duereminders`.
- No secrets committed (`keystore.properties` and keystore files ignored).

## Verification
- `gradle :app:compileDebugKotlin --console=plain` — PASS
- `gradle :app:testDebugUnitTest :app:assembleRelease :app:bundleRelease --console=plain` — PASS

## Artifacts (local build)
- `Duesy-v2.6.0-debug-signed.apk` (debug keystore signed; release keystore `release/duewhatsapp-release.jks` not present in workspace)
  - SHA256: `a6ff03cd32325ccc65758f850a737a205572606f0189557ab07810c21993bbb2`
- `Duesy-v2.6.0-release-unsigned.aab` (unsigned; sign with original release keystore for Play/production)
  - SHA256: `35cb9c5578a8835229fcab759138b774eca7b3f7b19bee3400e346169c13fb63`

> For Play Store / production update, sign with the original release keystore (not committed).
