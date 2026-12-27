# Jambites — Phased Build Roadmap & Acceptance Gates

Commit to Git after every phase passes its acceptance gate. Update `docs/memory.md` at the end of every phase.

| Phase | Prompt | Primary Deliverable | Verification Gate | Suggested Commit |
|---|---|---|---|---|
| 0 | Prompt 0 | Gradle 9 / AGP 9.0.1 scaffold, `libs.versions.toml`, package tree, MIT `LICENSE` | `./gradlew assembleDebug` + USB install check | `chore(phase-0): scaffold kotlin-first project` |
| 1 | Prompt 1 | Daylight High-Glare + Dark themes, core components, EN/HI strings | `./gradlew assembleDebug` + previews compile | `feat(phase-1): design system and en-hi i18n` |
| 2 | Prompt 2 | Domain models, `PricingConfig` / `BillCalculator`, Room DB, 3 Delhi corridors, DataStore, Koin | `./gradlew assembleDebug` (zero KSP/Room errors) | `feat(phase-2): domain, pricing, room, and seed data` |
| 3 | Prompt 3 | Nav 3 shell, Safety Gate, Corridor Home, MapLibre + `Canvas` Radar fallback | `./gradlew assembleDebug` + MapLibre API clean | `feat(phase-3): nav3, safety gate, corridor map and radar` |
| 4 | Prompt 4 | Entity-split Discover, filters, Vendor Detail, Product/Substitute PDP | `./gradlew assembleDebug` | `feat(phase-4): discover, vendor, and generic substitute pdp` |
| 5 | Prompt 5 | Unified split-dispatch Cart, transparent bill, coupons, local 4-point Rx upload | `./gradlew assembleDebug` (`@Transaction` + `OpenDocument` OK) | `feat(phase-5): split cart, bill engine, and rx upload` |
| 6 | Prompt 6 | Spotter Profile, `OrderSimulationEngine`, Live Tracking, Jam-Clear Handoff, WorkManager notifications | `./gradlew assembleDebug` | `feat(phase-6): spotter, tracking simulation, and notifications` |
| 7 | Prompt 7 | Demo Controls sheet, a11y/resilience audit, unit + Compose UI tests, lint/Detekt, R8 release | `./gradlew testDebugUnitTest assembleDebug assembleRelease` | `test(phase-7): demo controls, tests, lint, and r8` |
| 8 | Prompt 8 | GitHub Actions (`ci.yml`, `release.yml`), signing checklist, `README.md`, `RESUME_NOTES.md`, `CHANGELOG.md` | `./gradlew testDebugUnitTest` + `.gitignore` audit | `docs(phase-8): ci-cd, release guide, and portfolio docs` |

## Cross-Phase Definition of Done
- Compiles cleanly on latest debug build (`assembleDebug`).
- New UI text lives in both `strings.xml` and `values-hi/strings.xml`.
- No infinite spinners, no dead-end retries, and no hardcoded personal/secret data.
- `docs/memory.md` updated with completed work, exact test/build numbers, issues encountered, and next prompt number.