<p align="center">
  <img src="branding/duesy-logo-primary.svg" alt="Duesy logo" width="120" />
</p>

<h1 align="center">Duesy — Smart Collections</h1>
<p align="center"><strong>The Intelligent Ledger</strong> for small-business dues, reminders, and collections.</p>

<p align="center">
  <img alt="Platform" src="https://img.shields.io/badge/Platform-Android-087F5B" />
  <img alt="UI" src="https://img.shields.io/badge/UI-Jetpack%20Compose-42D6A4" />
  <img alt="Version" src="https://img.shields.io/badge/Version-2.6.0-17231F" />
  <img alt="License" src="https://img.shields.io/badge/License-MIT-728078" />
</p>

<p align="center">
  <a href="https://github.com/likith007/duesy-smart-collections/releases/latest">Download latest release</a> ·
  <a href="DUESY_BRAND_GUIDELINES.md">Brand guidelines</a> ·
  <a href="CHANGELOG.md">Changelog</a>
</p>

Duesy is a privacy-first Android app for tracking customer dues and collecting payments. Import an Excel dues report, keep customer contacts local, record payments with an auditable ledger, and send WhatsApp reminders manually (you review and send in WhatsApp).

## What's New in v2.6.0

- **Actionable dashboard** — stat cards deep-link to filtered work queues; aging snapshot (0-30/31-60/61-90/90+).
- **Faster collection flow** — quick actions + animated FAB, clearer empty states, clear-filters controls.
- **Payment bottom sheet** — record payments with remaining-after-payment preview (paise-safe, no silent invalid-to-zero).
- **Promise-to-pay tracking** — set promise date/amount from customer detail; track open/overdue/kept/broken in History.
- **Reminder preview** — edit WhatsApp message before launch; confirm sent/not sent; recent reminder timeline in customer detail.
- **Exports** — Payments CSV and Overdue Report CSV via local SAF export.
- **UI/accessibility polish** — scrollable detail dialogs, copy payment details, clearer icon labels, loading skeletons.

## Highlights

- **Smart dashboard** — outstanding, collected, overdue, 90+ urgent, reminders today, promise follow-ups, and recent payments.
- **Excel import that fits real reports** — sheet/header detection, auto/manual column mapping, preview, validation, duplicate merge, and import history.
- **Accurate money handling** — amounts stored as integer paise (`Long`); BigDecimal used only at parse/format boundaries.
- **Payment ledger** — record payments, allocate to outstanding, reverse with reason, and view billed/collected/balance reconciliation.
- **Promise-to-pay tracking** — set promise date/amount, track open/kept/broken status.
- **Reliable reminders** — WhatsApp prefilled message (manual send), cooldown, reminder history, follow-up notes.
- **Fast search** — case-insensitive, partial, multi-word customer search across Customers, Reminders, and pickers.
- **Backup & restore** — full local JSON backup/restore with validation and transactional restore.
- **Privacy by default** — no READ_CONTACTS permission (system contact picker), Android backup disabled for app data, no sensitive logs.

## Brand

Duesy uses the **Intelligent Ledger** identity: a custom geometric **D** monogram with ledger lines and a collection check accent.

| Token | Value | Use |
|---|---:|---|
| Primary Emerald | `#087F5B` | Primary actions / brand |
| Secondary Mint | `#42D6A4` | Progress / accents |
| Dark Background | `#101B18` | Dark surfaces |
| Light Background | `#F5FAF7` | App background |
| Primary Text | `#17231F` | Main text |
| Secondary Text | `#728078` | Supporting text |
| Success / Warning / Error | `#16865D` / `#E59A32` / `#D94848` | Status |

See [`DUESY_BRAND_GUIDELINES.md`](DUESY_BRAND_GUIDELINES.md) and [`branding/`](branding/).

## Screens & Workflow

1. **Import report** (Dashboard) — pick `.xlsx`, confirm mapping, import.
2. **Add numbers** (Customers) — save manually or pick from contacts.
3. **Remind** (Reminders) — review prefilled WhatsApp message and send manually.
4. **Record payment** (Customer/ledger) — choose method, allocate, reverse if needed with reason.
5. **Track promises** — set promise date/amount and mark kept/broken.
6. **Backup** (Settings) — export/import full backup JSON.

## Excel Import

Use the in-app **Download Excel Template** or import a report with a recognizable header row. Duesy detects headers, auto-maps columns (with manual override), validates rows, merges duplicate customer codes, and shows an import summary. Invalid rows are reported (not silently corrupted).

## Build (Signed Release)

**Requirements:** Android SDK Platform 34/36+, Build-Tools, JDK 17+ (JDK 21 used here), Gradle wrapper.

```bash
./gradlew :app:testDebugUnitTest :app:assembleRelease :app:bundleRelease
```

Outputs:
- APK: `app/build/outputs/apk/release/app-release.apk`
- AAB: `app/build/outputs/bundle/release/app-release.aab`

Signing is read from local `keystore.properties` (gitignored). **Do not commit keystore/secrets.**

> On Termux/arm64 the SDK's bundled `aapt2` may be x86-64 only; set `android.aapt2FromMavenOverride=/path/to/aarch64/aapt2` in `~/.gradle/gradle.properties`.

## Test

```bash
./gradlew :app:testDebugUnitTest
```

See [`DUESY_TEST_REPORT.md`](DUESY_TEST_REPORT.md) for executed results.

## Project Docs

- [`DUESY_AUDIT_REPORT.md`](DUESY_AUDIT_REPORT.md) — repository audit and baseline
- [`DUESY_BRAND_GUIDELINES.md`](DUESY_BRAND_GUIDELINES.md) — logo/color/usage rules
- [`CHANGELOG.md`](CHANGELOG.md) — release history
- [`DUESY_RELEASE_NOTES.md`](DUESY_RELEASE_NOTES.md) — latest release notes
- [`DUESY_TEST_REPORT.md`](DUESY_TEST_REPORT.md) — actual test/build evidence

## Tech

- Kotlin + Jetpack Compose (Material 3)
- Room (SQLite), non-destructive migrations (v1→v2→v3)
- Apache POI (`poi-ooxml`) for XLSX parsing
- Gson for backup JSON
- Android Storage Access Framework (SAF)

## Privacy & Security

- No customer data uploaded by the app.
- No READ_CONTACTS permission (ACTION_PICK).
- Android Auto Backup / device transfer disabled for app data; local backup is user-controlled.
- Update APK installs verify package name and signing certificate before install.
- Financial values use integer paise; no floating-point money math.

## License

MIT — see [LICENSE](LICENSE).
