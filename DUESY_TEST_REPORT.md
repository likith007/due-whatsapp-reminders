# Duesy Test Report

Date: 2026-12-10  
Branch: `feature/duesy-premium-complete-ui` (v2.5.0)

## Executed

| Check | Command | Result |
|---|---|---|
| Kotlin compile (debug) | `gradle :app:compileDebugKotlin --console=plain` | PASS |
| Unit tests | `gradle :app:testDebugUnitTest --console=plain` | PASS |
| Release APK + AAB | `gradle :app:assembleRelease :app:bundleRelease --console=plain` | PASS (BUILD SUCCESSFUL) |

## Not executed
- Instrumented/Compose UI tests (no emulator/device connected in this environment).
- Manual on-device visual QA across multiple screen sizes.

## Notes
- Existing unit tests cover money/formatting, Excel mapping, backup, message builder.
- Financial storage remains integer paise (`Long`); no float/double money logic added.
- No DB schema changes/migrations added in this pass.
