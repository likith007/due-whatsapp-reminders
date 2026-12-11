# Duesy Test Report

Date: 2026-12-11  
Branch: `feature/duesy-premium-ui-recs` (v2.6.0)

## Executed

| Check | Command | Result |
|---|---|---|
| Kotlin compile (debug) | `gradle :app:compileDebugKotlin --console=plain` | PASS (warnings only) |
| Unit tests + release build | `gradle :app:testDebugUnitTest :app:assembleRelease :app:bundleRelease --console=plain` | PASS (BUILD SUCCESSFUL) |

## Not executed
- Instrumented/Compose UI tests (no emulator/device connected in this environment).
- Manual on-device visual QA across multiple screen sizes.

## Notes
- No DB schema/migration changes (Room schema remains v3).
- Money handling remains integer paise (`Long`); no float/double money logic added.
- Release keystore `release/duewhatsapp-release.jks` referenced by `keystore.properties` was not present in workspace; release APK/AAB were produced unsigned and a debug-keystore-signed APK was generated for testing.
