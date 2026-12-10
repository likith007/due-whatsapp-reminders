# Duesy Audit Report

Date: 2026-12-10  
Branch audited/updated: `feature/duesy-complete-upgrade` (based on `feat/v2.3.0-collections-intelligence` / v2.3.x work)  
Auditor: automated coding agent (OpenCode)

## 1. Repository / architecture
- **Type:** Android app (single `:app` module), Kotlin + Jetpack Compose (Material 3).
- **Package/App ID:** `com.example.duewhatsapp` (namespace) / `in.likith007.duereminders` (applicationId) — unchanged.
- **Build:** AGP/Kotlin/Gradle wrapper present; release signing reads `keystore.properties` (ignored). Minify/shrink disabled for release (POI compatibility note in Gradle).
- **Data:** Room DB (`due_whatsapp.db`, v3) + SharedPreferences (`AppPrefs`) + local JSON/report cache files.
- **Key modules/files:**
  - UI: `MainActivity.kt` (Compose screens/dialogs/navigation), `ui/theme/Theme.kt`
  - State: `MainViewModel.kt`
  - Data: `data/db/*` (entities/DAOs/AppDatabase/migrations), `data/repo/CustomerRepository.kt`, `data/money/Money.kt`
  - Utils: `ExcelParser.kt`, `BackupManager`/report cache (in repo/data layer), `Formatters.kt`, `MessageBuilder.kt`, `UpdateChecker.kt`

## 2. Existing features confirmed (preserved)
- Excel report import (`.xlsx`) with workbook inspection, sheet/header detection, auto/manual column mapping, preview/validation, duplicate-code merge, import history.
- Customer number management (manual + contact picker via ACTION_PICK; no READ_CONTACTS permission).
- WhatsApp reminder flow (prefilled message, manual send in WhatsApp), reminder history/status, cooldown/sort/filter.
- Dashboard summary (outstanding/overdue/urgent/collected/reminders today), scoped views (all/my/selected), saved filter views.
- Payments recording, allocation against latest snapshot, reversal with reason, customer ledger (billed/collected/balance).
- Promise-to-pay records and status updates (open/kept/broken), shown in dashboard/history context.
- Backup/export/import: JSON backup (legacy numbers + full backup payload support), restore validation/transactional restore.
- Update check via GitHub releases with APK package/signature verification before install.
- Privacy hardening: `android:allowBackup="false"`, backup/data-extraction rules exclude DB/prefs/files/external.

## 3. Financial accuracy audit (baseline)
- **Storage:** money stored as integer paise (`Long`) in entities/rows/models (`*Paise` fields). `Money.Paise` value class uses `Long`.
- **Parsing:** Excel numeric cells converted via `BigDecimal` HALF_UP at boundary (`paiseFromExcelDouble`); string amounts parsed with strict decimal handling (`Paise.fromRupeesString`).
- **Arithmetic:** totals use integer paise addition; no `Double`/`Float` money fields found in core money paths. Legacy `Formatters.inr(Double)` remains for compatibility but is not used for stored calculations.
- **Allocations/reversals:** payment insert creates allocation rows against latest snapshot (capped to outstanding); reversal marks payment/allocation reversed and excludes reversed from active collected totals.
- **Risks/limits noted:** release minify disabled (size/perf tradeoff); MainActivity is large (maintainability risk); no instrumented Room migration/UI tests in repo; no encrypted backup.

## 4. UI/UX audit
- Compose Material 3 UI with bottom navigation (Dashboard/Reminders/Customers/History/Settings).
- Prior issues fixed in recent releases: duplicate top menu/actions, backup reminder spam, case-sensitive search.
- Remaining UX debt: `MainActivity.kt` is monolithic; some hardcoded colors existed (partially normalized to brand/status palette in this pass); adaptive branding needed refresh to match requested "Intelligent Ledger" identity.

## 5. Security/privacy audit
- No READ_CONTACTS permission (contact picker intent used).
- Sensitive local data not backed up by Android backup.
- No secrets committed; keystore/local properties ignored.
- Update installs verify package name and signing certificate before install.
- Logs should avoid sensitive financial/customer data (no new sensitive logging added).

## 6. Build/test baseline (this pass)
- Existing unit tests present: `ExcelParserMappingTest`, `FormattersTest`, `MoneyTest`, `MessageBuilderTest`, `BackupManagerTest`, `SmokeTest`.
- See `DUESY_TEST_REPORT.md` for executed commands/results in this upgrade pass.

## 7. Changes made in this upgrade pass
- Created custom Duesy "Intelligent Ledger" vector brand assets (SVG + Android adaptive launcher + monochrome + wordmark).
- Integrated brand palette into theme/colors and Android splash/theme resources.
- Updated hardcoded status colors in UI to brand-consistent semantic colors.
- Added/updated brand/release/test documentation.

## 8. Known limitations / next steps
- `MainActivity.kt` still large; should be decomposed by screen/feature.
- No AES-256-GCM encrypted backup yet.
- No instrumented Room migration tests / Compose UI tests.
- R8/minify remains disabled for release due POI packaging risk; needs careful keep rules and verification.
- Full Play Store publishing requires Google Play Console account/$25 registration and manual/AUTOMATED console setup.
