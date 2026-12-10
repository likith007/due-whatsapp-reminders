# Duesy Test Report

Date: 2026-12-10  
Branch: `feature/duesy-complete-upgrade`

## Executed checks

| Check | Command | Result |
|---|---|---|
| Kotlin compile (debug) | `gradle :app:compileDebugKotlin --console=plain` | PASS (earlier in this pass after logo/theme updates) |
| Unit tests + release APK (v2.3.2 search-fix build) | `gradle :app:testDebugUnitTest :app:assembleRelease --console=plain` | PASS (BUILD SUCCESSFUL) |
| Unit tests + release APK + AAB (v2.3.3 icon/branding build) | `gradle :app:testDebugUnitTest :app:assembleRelease :app:bundleRelease --console=plain` | PASS (after one transient Gradle/KSP cache mismatch; clean `app/build` rerun succeeded) |

## Notes
- The transient failure was a Gradle/KSP incremental snapshot cache mismatch after version/resource changes (`:app:kspDebugKotlin` snapshot diff). Resolution: `gradle --stop` + remove `app/build` + rerun; build passed.
- Instrumented/UI tests were not executed in this environment (no connected Android device/emulator confirmed for instrumentation run here).
- Lint/static analysis: no dedicated lint task was run beyond normal build/unit-test tasks in this pass.

## Functional confidence (code-verified)
- Money uses integer paise (`Long`) for stored/calculated values; Excel double conversion uses BigDecimal HALF_UP at boundary.
- Payment allocation/reversal logic exists in repository; reversed allocations excluded from active collected totals.
- Backup export/import/restore paths exist with validation/transactional restore.
- Excel import supports preview/mapping/validation and duplicate handling.
