# Duesy Release Notes — v2.4.0

## Highlights
- **New premium brand identity:** custom geometric "Intelligent Ledger" D logo (emerald/mint) with adaptive round launcher icon, monochrome icon, and Android splash branding.
- **UI polish:** refreshed theme using the official Duesy brand palette; clearer dashboard branding and consistent status colors.
- **Search fix:** customer search is case-insensitive and supports partial/multi-word matching (e.g., `pet`, `pet shop`, `SHOP`) in Customers, Reminders, and contact picker.
- **Financial integrity preserved:** money remains integer-paise (`Long`) end-to-end; allocations/reversals and backup/restore flows unchanged.

## Verification
- `./gradlew :app:testDebugUnitTest :app:assembleRelease :app:bundleRelease` (see `DUESY_TEST_REPORT.md` for actual run details).

## Artifacts (local)
- APK: `app/build/outputs/apk/release/app-release.apk` (copy to `/storage/emulated/0/Apk/Duesy-v2.4.0-release.apk` when built)
- AAB: `app/build/outputs/bundle/release/app-release.aab`

## Notes
- Package ID unchanged: `in.likith007.duereminders`.
- Release signing uses local `keystore.properties` (not committed). Do not use debug signing for production.
- Existing user data preserved (Room v3 migrations intact; no destructive migration).
