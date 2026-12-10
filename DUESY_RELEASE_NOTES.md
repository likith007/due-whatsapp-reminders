# Duesy Release Notes — v2.4.0

## Highlights
- **New premium brand identity:** custom geometric "Intelligent Ledger" D logo (emerald/mint) with adaptive round launcher icon, monochrome icon, and Android splash branding.
- **UI polish:** refreshed theme using the official Duesy brand palette; clearer dashboard branding and consistent status colors.
- **Search fix:** customer search is case-insensitive and supports partial/multi-word matching (e.g., `pet`, `pet shop`, `SHOP`) in Customers, Reminders, and contact picker.
- **Financial integrity preserved:** money remains integer-paise (`Long`) end-to-end; allocations/reversals and backup/restore flows unchanged.

## Verification
- `./gradlew :app:testDebugUnitTest :app:assembleRelease :app:bundleRelease` (see `DUESY_TEST_REPORT.md` for actual run details).

## Artifacts (v2.4.0, signed)
- APK: `Duesy-v2.4.0-release.apk` (SHA256: `3038276b0a4aae61ce239330ee70b01a3f1785c3572fd1cb900fc7c97ad41b83`)
- AAB: `Duesy-v2.4.0-release.aab` (SHA256: `6cee6456e9f7230bff7af1b1fbda8e190f56f916dc1045eb40bf51689e2bdc2b`)

## Notes
- Package ID unchanged: `in.likith007.duereminders`.
- Release signing uses local `keystore.properties` (not committed). Do not use debug signing for production.
- Existing user data preserved (Room v3 migrations intact; no destructive migration).
