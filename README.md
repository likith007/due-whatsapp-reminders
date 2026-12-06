# Due WhatsApp Reminders (Android / Kotlin / Compose)

Android app for sending daily WhatsApp overdue payment reminders from an uploaded `.xlsx` report.

## What it does
- **One-time setup**: upload an Excel report, browse/search customers, select dedicated customers you handle, and link each one to a mobile number from phone Contacts (ACTION_PICK, no READ_CONTACTS permission). Mapping is saved permanently in Room DB (keyed by `Customer No.`).
- **Daily routine**: upload a fresh Excel report. The app parses it, deletes the temp copy immediately (and cleans old temp files), calculates **31–90 day** overdue total, shows only your saved dedicated customers with due > ₹0, lets you select them, and opens WhatsApp with a prefilled reminder.
- **Backup/Restore**: export/import saved customer mappings as JSON.

## Excel parsing rules
- Sheet 0, Row 0 = headers.
- Uses columns: `ASM Name` (1), `Customer No.` (2), `Customer Name.` (3), `City` (4), `31 - 45 Days` (7), `46 - 60 Days` (8), `61 - 90 Days` (9), `Virtual Account No` (17), `Bank IFSC Code` (18), `Beneficiary Name` (19), `Bank Name` (20).
- `total31To90 = (31-45) + (46-60) + (61-90)` (excludes 0-15, 16-30, Above 90).
- Skips blank rows and `Total` summary rows. Keeps rows where `total31To90 > 0`.
- Customer identity is based on `Customer No.` (handles numeric `.0` formatting). Names may duplicate; code does not.

## WhatsApp message
Sends the total 31–90 day due only (Indian number format, no decimals), plus payment details (Virtual A/C, IFSC, Beneficiary, Bank).

## Tech
- Kotlin + Jetpack Compose (Material 3)
- Room (local DB)
- Apache POI (`poi-ooxml`) for `.xlsx` parsing
- Gson for backup/restore JSON

## Build
Requires Android SDK + JDK 17.

```bash
# from project root
gradle :app:assembleDebug
```

APK output: `app/build/outputs/apk/debug/app-debug.apk`

## Notes
- Contact picker uses `Intent.ACTION_PICK` on `ContactsContract.CommonDataKinds.Phone.CONTENT_URI` (no broad contacts permission).
- Before saving a picked number, the app shows a confirmation dialog with name, customer code, city, and number.
- WhatsApp deep-link is opened via `https://wa.me/<91XXXXXXXXXX>?text=...` (prefers WhatsApp package when installed).
- Uploaded Excel is copied to cache, parsed, then deleted in a `finally` block; old temp report files are also cleaned.
