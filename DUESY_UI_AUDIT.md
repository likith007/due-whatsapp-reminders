# DUESY UI Audit (v2.4.0 baseline -> v2.5.0 premium pass)

## Audited
- Branch base: `origin/main` (v2.4.0) on 2026-12-10.
- Stack: Kotlin + Jetpack Compose (Material 3), single-activity (`MainActivity.kt`) UI, Room v3, StateFlow ViewModel.
- Screens/components: Dashboard, Reminders, Customers, History, Settings; dialogs for payment/promise/import/reverse/backup/theme/update.

## Findings
- **Persistent nav/slider issue:** top app bar and bottom navigation were always visible; a custom scroll indicator was rendered as a persistent UI element when scrolling (auto-hiding existed but still prominent). This reduced usable space and felt cluttered.
- **Branding:** v2.4.0 already had the custom "Intelligent Ledger" D logo and emerald/mint palette; some surfaces still looked flat/utility-like.
- **Dashboard:** useful metrics existed but hero lacked premium gradient hierarchy; quick actions were plain.
- **Navigation behavior:** no scroll-direction-aware hide/show behavior.
- **Consistency:** hardcoded legacy colors remained in a few places (mostly normalized earlier); dialogs/sheets still default Material but functional.
- **Data/finance safety:** money uses integer paise (`Long`), allocations/reversals/backup/restore present; no destructive migration found.

## Changes implemented in this pass
- Added intelligent nav visibility: top bar + bottom nav auto-hide on downward scroll, reappear on upward scroll, always visible at top/tab change, and kept visible when IME is open.
- Upgraded top brand bar to premium emerald gradient (`#065F46 -> #087F5B -> #42D6A4`).
- Upgraded dashboard hero to premium emerald-gradient card with clearer outstanding/collected hierarchy.
- Added compact floating quick-action FAB (Import/Add customer/Reminders) with animated expand/collapse and safe insets.
- Preserved all existing business logic, Room schema/migrations, backup/restore, payment ledger, reminders, and search behavior.

## Remaining (not fully rewritten)
- `MainActivity.kt` remains monolithic (should be split by screen/components).
- Not every dialog converted to bottom sheet; forms kept functional to avoid regressions.
- No new instrumented Compose/UI or migration tests added in this environment.
- R8/minify remains disabled due POI packaging risk.
