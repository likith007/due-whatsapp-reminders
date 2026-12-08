# Due Reminders (Android / Kotlin / Compose)

Simple Android app to upload daily customer outstanding Excel (`.xlsx`) reports and send WhatsApp payment reminders.

## Features
- Upload `.xlsx` report (or Share/Open Excel into the app).
- Remembers last uploaded report locally (until next upload/share).
- Two tabs: **Reminders** and **Add Numbers**.
- Save customer mobile numbers once (Room DB, keyed by **Customer No.**).
- Contact picker uses Android `ACTION_PICK` (no `READ_CONTACTS` permission). Manual number entry also supported.
- Reminders filter: **Total Outstanding (All days)** / **Overdue (31+ days)** / **Above 90 days (Urgent)** / **0-30 days (Not due yet)**.
- Search customers by name/code in Reminders and Add Numbers.
- WhatsApp message preview before opening WhatsApp.
- Sent badge/status stays for 24 hours after sending.
- Backup/Restore saved number mappings (JSON).
- In-app update check (GitHub latest release).
- Data stays on device (no server upload).

## Excel Template (Common Format)
Use the included template: **[`DueReminders_Excel_Template.xlsx`](./DueReminders_Excel_Template.xlsx)**

### How to use
1. Download/open `DueReminders_Excel_Template.xlsx`.
2. Fill customer rows (one row per customer).
3. Keep the same column positions (app reads fixed columns from the first sheet).
4. Save as `.xlsx` and upload/share to the app.

### Required columns (fixed positions)
| Column | Header | Required | Notes |
|---|---|---|---|
| A | Sr No | No | Ignored |
| B | ASM Name | Recommended | Shown in app |
| C | Customer No. | **Yes** | Unique customer code (used for saved number mapping) |
| D | Customer Name. | **Yes** | Customer name |
| E | City | Recommended | Shown/filter use |
| F | 0 - 15 Days | Amount | 0 if none |
| G | 16 - 30 Days | Amount | 0 if none |
| H | 31 - 45 Days | Amount | 0 if none |
| I | 46 - 60 Days | Amount | 0 if none |
| J | 61 - 90 Days | Amount | 0 if none |
| K | Above 90 Days | Amount | 0 if none |
| L | Total (Optional) | No | App calculates total |
| M-Q | (Unused) | No | Keep empty |
| R | Virtual Account No | Recommended | Used in WhatsApp message |
| S | Bank IFSC Code | Recommended | Used in WhatsApp message |
| T | Beneficiary Name | Recommended | Used in WhatsApp message |
| U | Bank Name | Recommended | Used in WhatsApp message |

### Important rules
- First sheet is read (`Sheet 0`), header row is row 1.
- `Customer No.` must be present and should be unique per customer.
- If same `Customer No.` appears multiple times, app merges amounts.
- Rows with blank customer/name or total outstanding = 0 are skipped.
- `Total Outstanding = 0-15 + 16-30 + 31-45 + 46-60 + 61-90 + Above 90`.

## WhatsApp reminder
- App opens WhatsApp with a prefilled message (you press Send).
- Uses total/outstanding/overdue amounts based on customer dues.
- Payment details (A/C, IFSC, Beneficiary, Bank) are included when available.

## Privacy / Trust
- No server, no login, no data upload.
- Excel is copied to temp cache, parsed, then deleted.
- Contact number is picked via Android picker (no contacts permission).
- Signed release APKs are published on GitHub Releases.

## Build (debug)
Requires Android SDK + JDK 17.

```bash
gradle :app:assembleDebug
```

## Release build (signed)
Configure local `keystore.properties` + keystore file (not committed), then:

```bash
gradle :app:assembleRelease
```
