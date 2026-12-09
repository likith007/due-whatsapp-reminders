# Duesy (Smart Collections)

Duesy is an Android app for small business collections. It imports an Excel dues report, tracks saved customer WhatsApp numbers locally, records payments, and helps you send WhatsApp payment reminders safely (manual send in WhatsApp).

## What's new in v2.2.0
- New **Smart Collections** base: Dashboard / Reminders / Customers / History / Settings navigation.
- Safer import flow with **preview + validation summary** before saving a report snapshot.
- **Report snapshots + import history** stored locally (Room) for traceability.
- **Integer-paise money handling** for imported/report amounts (avoids floating-point money errors).
- **Payment recording** (amount/method/reference/note) with basic allocation against latest outstanding and duplicate-payment guard.
- **Reminder activity log** with explicit statuses (pending / WhatsApp launched / user-confirmed sent / not sent / failed).
- WhatsApp reminder flow now asks for **send confirmation when you return** (no silent "sent" assumption on launch alone).
- **Full JSON backup export** (numbers + snapshots + payments + reminder history) plus existing numbers backup/import.
- Safer Room migration path from v1 (`saved_customers`) to v2 schema (no destructive fallback).

> Note: v2.2.0 is an incremental foundation release. Some advanced Smart Collections items (column-mapping UI, customer ledger/comparison screens, encrypted backups, full reminder templates UI) are still planned.

## Core features
- Import `.xlsx` dues report (Sheet 1, expected template columns).
- Deduplicate by customer code and merge duplicate rows safely.
- Save customer mobile numbers once (manual or contact picker, no `READ_CONTACTS` permission).
- WhatsApp reminder with prefilled message (you press Send in WhatsApp).
- Filters for Total / Overdue 31+ / Above 90 / 0-30 (not due).
- Local backup/import of saved numbers; full backup export JSON.
- Light/dark themes (Green/Blue/High Contrast).
- Auto-update check via GitHub Releases (manual check in menu/settings).

## Privacy
- Data stays on-device (Room + local files). No server upload.
- WhatsApp is opened only when you tap send.

## Excel format
Use the in-app **Download Excel Template**. Default parser expects the existing report column layout (customer code/name, ageing buckets, bank details). Rows with missing customer code/invalid amounts are skipped and reported in import preview.

## Build (signed release)
Requirements: Android SDK, JDK 17, Gradle.

```bash
gradle :app:assembleRelease
```

APK output:
`app/build/outputs/apk/release/app-release.apk`

Signing is read from local `keystore.properties` (ignored by git). Do not commit keystore/secrets.

## Test
```bash
gradle :app:testDebugUnitTest
```

## Tech
- Kotlin + Jetpack Compose (Material 3)
- Room (SQLite)
- Apache POI (`poi-ooxml`) for XLSX parsing
- Gson for backup JSON
- GitHub Releases for updates
