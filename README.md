# Duesy (Smart Collections)

Duesy is an Android app for small business collections. It imports an Excel dues report, tracks saved customer WhatsApp numbers locally, records payments, and helps you send WhatsApp payment reminders safely (manual send in WhatsApp).

**Brand:** “The Intelligent Ledger” — custom geometric D logo (emerald/mint), adaptive round launcher icon and splash branding. See `DUESY_BRAND_GUIDELINES.md`.

## What's new in v2.4.0
- **Premium brand refresh**: new “Intelligent Ledger” D monogram, emerald/mint palette, adaptive round launcher icon, monochrome icon, and Android 12+ splash branding.
- **Smarter search**: case-insensitive, partial/multi-word customer search across Customers, Reminders, and the contact picker (e.g. `pet`, `pet shop`, `SHOP`).

## v2.3.2
- **Smarter search**: customer search is now case-insensitive and matches partial/multi-word text (e.g. `pet`, `pet shop`, `SHOP` all find `Pet Shop`) across Customers, Reminders, and the contact picker.

## v2.3.1
- **Promise follow-up on Dashboard**: shows overdue/today promise-to-pay items in the selected dashboard scope, with quick jump to History.
- **Payment method picker**: record payments with a clear method (Cash/UPI/Bank transfer/Cheque/Card/Other) instead of free-form typing.
- **Saved filter views**: save/apply/delete quick views for Dashboard and Reminders (scope, due filters, sort, cooldown, city/ASM/search).
- **Polish**: backup reminder snoozes after "Backup now"; in-app instructions/docs refreshed.

## v2.3.0 — Collections Intelligence & Financial Integrity
- **Advanced Excel import**: pick the sheet, detect the header row automatically, and auto-map columns. Sheet/header/mapping are previewed and can be adjusted manually before importing.
- **Header aliases + validation**: tolerates common header names (`Customer Code`, `Customer Name`, `0-15`, `16 to 30`, `90+`, `Total Outstanding`, etc.) and reports blocking/warning issues in the preview.
- **Payment allocation ledger**: payments are allocated against the latest report snapshot and stored as separate allocation rows. Reversed payments stay in the ledger for audit but are excluded from collections.
- **Customer reconciliation**: customer details show *Billed → Collected → Balance* plus open promises, with a one-tap **Reverse** action (with optional reason).
- **Promise-to-pay**: record promised amount and due date per customer; open/overdue promises are summarized in History and the customer ledger.
- **Full versioned backup/restore**: exports numbers, report snapshots + rows, payments, allocations, reminder history, templates, promises and import history. Restore is validated and runs in a single transaction (rollback-safe).
- **Report comparison**: History compares the latest two imported report totals and highlights the change.
- **Privacy hardening**: automatic cloud/device backup is disabled for local financial data (`allowBackup=false` + backup/extraction rules).
- **Safer updater**: points at the canonical repo and verifies the downloaded APK package name + signing certificate against the installed app before install.
- **Integer-paise everywhere**: UI money rendering now uses integer paise; legacy floating-point money accessors removed.
- **Cleaner navigation**: removed the duplicate top-bar menu; all actions now live in Settings.

> Note: Still planned: optional AES-256-GCM passphrase-encrypted backups, full `MainActivity` decomposition, instrumented Room migration tests, and re-enabling R8/minify for release.

## Core features
- Import `.xlsx` dues reports (any sheet, auto/manual column mapping).
- Deduplicate by customer code and merge duplicate rows safely.
- Save customer mobile numbers once (manual or contact picker, no `READ_CONTACTS` permission).
- WhatsApp reminder with prefilled message (you press Send in WhatsApp), with sort and reminder cooldown.
- Dashboard/Reminders filters (scope, due buckets, sort, cooldown) for focused follow-up.
- Local backup/import of saved numbers; full backup export/restore JSON.
- Themes: System default (Auto), Green, Blue, Dark, High Contrast.
- Auto-update check via GitHub Releases (Settings → Check for update).

## Privacy
- Data stays on-device (Room + local files). No server upload.
- WhatsApp is opened only when you tap send.
- Android cloud/device backup of app data is disabled by default.

## Excel format
Use the in-app **Download Excel Template** for the standard layout, or import a report with a recognizable header row. Duesy detects the header row across the first rows of the selected sheet and maps columns automatically; you can override any mapping in the import preview. Rows with missing customer code/invalid amounts are skipped and reported.

## Build (signed release)
Requirements: Android SDK platform 37.1 + build-tools 36.0.0, JDK 21 (17+), and the included Gradle wrapper (9.9.3).

```bash
./gradlew :app:assembleRelease
```

APK output:
`app/build/outputs/apk/release/app-release.apk`

Signing is read from local `keystore.properties` (ignored by git). Do not commit keystore/secrets.

> On Termux/arm64 the SDK's bundled `aapt2` is x86-64 only; set
> `android.aapt2FromMavenOverride=/path/to/aarch64/aapt2` in `~/.gradle/gradle.properties`.

## Test
```bash
./gradlew :app:testDebugUnitTest
```

## Code quality
```bash
./gradlew :app:detekt :app:ktlintCheck   # static analysis (baselined)
./gradlew :app:jacocoTestReport          # unit-test coverage
```

## Tech
- Kotlin + Jetpack Compose (Material 3)
- Room (SQLite) with non-destructive migrations (v1 → v2 → v3)
- Apache POI (`poi-ooxml`) for XLSX parsing
- Gson for backup JSON
- GitHub Releases for updates
