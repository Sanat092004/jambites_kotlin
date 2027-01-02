# Jambites — Engineering, UX & Agent Rules

## 1. Agent Workflow Rules
1. Read `AGENTS.md`, `docs/rules.md`, and `docs/memory.md` at the start of each session before making changes.
2. Execute **one phase at a time** matching `docs/phases.md`. Keep changes scoped to the active phase and avoid speculative refactoring of unrelated completed phases.
3. After edits, run `./gradlew assembleDebug` (and the relevant unit test task once tests exist). Report exact command outcomes; do not claim a build or test passed unless verified in terminal output.
4. At the end of every phase (or bug-fix cycle), **update `docs/memory.md`**: mark phase status, log resolved versions/metrics, record deviations or workarounds, and name the next prompt to run.
5. **Apply the global Ponytail workflow (`https://github.com/DietrichGebert/ponytail.git`):** Keep every change the smallest complete solution — check for existing helpers first, avoid dead/duplicate code or speculative abstractions/wrappers, add a focused test for non-trivial logic, and end summaries with anything skipped/unchecked plus key risks.

## 2. Kotlin-First & Gradle Rules
- AGP `9.0+` built-in Kotlin: **do not** apply `org.jetbrains.kotlin.android` / `kotlin-android`.
- Use Kotlin Gradle DSL (`*.kts`) and `gradle/libs.versions.toml` for dependencies and versions.
- Use Koin pure Kotlin DSL (`singleOf`, `factoryOf`, `viewModelOf`) — avoid Hilt, Dagger, and Kapt.
- Use KSP2 for Room codegen; avoid Gson and avoid `java.util.Date` / `SimpleDateFormat` (prefer `kotlinx.serialization` and `kotlinx.datetime`).
- Keep `org.gradle.jvmargs=-Xmx2048m -XX:MaxMetaspaceSize=512m -Dfile.encoding=UTF-8` in `gradle.properties` for laptop RAM stability.
- Run `./gradlew assembleDebug --no-daemon` if memory spikes.

## 3. Architecture & Code Quality Rules
- Keep business rules (pricing, Rx validation, filtering, simulation) inside `domain/`, separate from Composables.
- Keep UI state immutable (`data class` + `StateFlow`) and handle configuration changes / process death safely via Room or `SavedStateHandle`.
- Put all user-facing strings in `res/values/strings.xml` and `res/values-hi/strings.xml` (no hardcoded display text in Composables).
- Use `Modifier` parameters cleanly, avoid deeply nested lambdas, and include meaningful `contentDescription` / semantics on interactive elements.
- Use `standardTestDispatcher` / Compose v2 test APIs, Turbine, and MockK for tests.

## 4. Teardown-Derived UX Rules
- **Fast entry, lightweight map:** Keep initial home snappy and make the 2W vs Car ETA delta immediately legible.
- **No buried drip pricing:** Itemize delivery, small-cart, packaging, platform, demo surge, and illustrative GST transparently before checkout.
- **Zero-dead-end resilience:** Keep `Retry` actions bound to the exact failed request/corridor rather than redirecting to Home; show `JambitesShimmerSkeleton` rather than indefinite spinners.
- **Neutral, editable location:** Allow instant corridor switching without locking users to one city.
- **Healthcare compliance cues:** Label OTC vs `Rx Required`, disclose unit math + expiry + full-strip rule, and keep Rx validation strictly local.

## 5. Privacy, Safety & Repository Hygiene
- Do not fabricate real patient/user records or bundle copyrighted third-party logos/APKs/screenshots. Sample prescriptions use local vector artwork clearly stamped `SAMPLE ONLY`.
- Do not commit keystores (`*.jks`, `*.keystore`), passwords, `local.properties`, or personal tokens/coordinates.
- Request `POST_NOTIFICATIONS` politely only after the user taps `Place Order`, with graceful fallback when denied.
- Keep copy calm, direct, and non-preachy (especially on the commuter Safety Gate).
- Target physical USB testing device `10BE580N0B0009K` (`I2304`, `1260×2800` @ `480 dpi`).