# Duesy Release Notes — v2.5.0

## Highlights
- **Premium emerald-gradient UI pass**: refined top bar and dashboard hero with Deep Emerald → Emerald → Mint gradient.
- **Intelligent auto-hiding navigation**: top bar and bottom navigation hide on downward scroll and reappear on upward scroll/top/tab change; stays visible while keyboard is open.
- **Floating quick actions**: animated FAB for Import Excel, Add customer, and Reminders.
- **Brand consistency**: Duesy Intelligent Ledger identity (custom D monogram, adaptive round icon, splash, emerald/mint palette) retained and polished.

## Safety
- No destructive DB migration (Room v3 intact). Existing data preserved.
- Money calculations remain integer paise (`Long`).
- Package ID unchanged: `in.likith007.duereminders`.
- Release signing uses local `keystore.properties` (not committed).

## Verification
- `gradle :app:compileDebugKotlin --console=plain` — PASS
- `gradle :app:testDebugUnitTest :app:assembleRelease :app:bundleRelease --console=plain` — PASS

## Artifacts (local build)
- `Duesy-v2.5.0-debug-signed.apk` (debug keystore signed; release keystore `release/duewhatsapp-release.jks` was not present in workspace at build time)
  - SHA256: `2c1d898ca6bb9cffff5327fda9483e6af2a14c9c0aac0e9a0eab499cc21e7acb`
- `Duesy-v2.5.0-release-unsigned.aab` (unsigned)
  - SHA256: `bee0d40ec451005f2d75656522b1cb859cf67c337958a0066e5f2bbd8fd5e635`

> For Play Store / production update, sign with the original release keystore (not committed).
