# Jambites — Project Memory (Update After Every Phase)

> Agents: Read this file before starting work and update **every relevant section** before finishing a prompt. Keep entries factual and concise; record exact versions and command outputs.

## 1. Project Snapshot
- **App:** Jambites (`com.sanat.jambites`)
- **Workspace:** `~/Downloads/Jambites-kotlin`
- **License:** MIT (Copyright 2026 Sanat Kumar Dhawan)
- **Current Status:** Phase 2 complete — Domain models, Pricing Engine, Room DB (KSP2), Delhi seed data, DataStore 1.3.0, repositories, Koin DI, and Phase 1 carry-over fixes build cleanly
- **Current Phase Completed:** Phase 2
- **Next Prompt to Run:** Prompt 3

## 2. Environment & Device Baseline
- **USB Device:** `10BE580N0B0009K` (`I2304`, `1260×2800` @ `480 dpi`) — verified connected; debug APK installed & cold-launched (`TotalTime: 1160 ms`)
- **JDK:** OpenJDK `25.0.5.1` (default, `/usr/lib/jvm/java-25-openjdk-amd64`); OpenJDK `21.0.13.1` also installed (`/usr/lib/jvm/java-21-openjdk-amd64`). Compile/JVM target set to `17`.
- **Android SDK / compileSdk / targetSdk:** `/home/sanat/Android/Sdk` · `build-tools/36.0.0` · `platforms/android-36` (auto-installed by Gradle) + `platforms/android-37.0` (pre-installed) · `compileSdk = 37`, `targetSdk = 36`, `minSdk = 26`
- **Gradle / AGP:** Gradle `9.3.1` (wrapper) / AGP `9.1.1` (built-in Kotlin; no `org.jetbrains.kotlin.android`)

## 3. Verified Dependency Versions (Updated in Phase 0)
- Kotlin: `2.4.21` (built-in AGP Kotlin; `plugin.compose` & `plugin.serialization` `2.4.21`)
- KSP2: `2.3.15` (`room.schemaLocation` + `room.generateKotlin=true`)
- Compose BOM / Material 3: `2026.12.00` (BOM-managed `material3`, `ui` `1.13.1`, `material-icons-extended`)
- Navigation 3 (or fallback): `androidx.navigation3:{navigation3-runtime,navigation3-ui}` `1.2.2` (+ `lifecycle-viewmodel-navigation3` `2.11.1`)
- Koin: `4.2.2` (`koin-bom`, `koin-core`, `koin-android`, `koin-androidx-compose`, `koin-androidx-workmanager`)
- Room / DataStore: Room `2.8.1` (`room-runtime`, `room-ktx`, `room-compiler`) / DataStore `1.3.0` (`datastore-preferences`)
- MapLibre Compose: `0.18.0` (`org.maplibre.compose:maplibre-compose` + `runtimeOnly maplibre-compose-runtime-opengl-android`)
- Coil 3 / WorkManager: Coil `3.7.0` (`coil-compose`) / WorkManager `2.12.0` (`work-runtime-ktx`)
- Kotlinx: `kotlinx-coroutines-android` `1.11.0`, `kotlinx-serialization-json` `1.13.0`, `kotlinx-datetime` `0.9.1`
- AndroidX Core/UI: `core-ktx` `1.20.0`, `appcompat` `1.8.0`, `core-splashscreen` `1.2.0`, `activity-compose` `1.13.1`, `lifecycle` `2.11.1`
- Testing: `junit` `4.13.2`, `androidx.test.ext:junit` `1.3.0`, `espresso-core` `3.7.0`, `kotlinx-coroutines-test` `1.11.0`, `turbine` `1.2.1`, `mockk` `1.14.13`, `ui-test-junit4` (BOM)
- Static analyzer (Detekt / ktlint): `org.jlleitschuh.gradle.ktlint` `15.0.0` (plugin resolved cleanly; execution scheduled in Phase 7)

## 4. Phase Progress Checklist
- [x] Phase 0 — Scaffold, version catalog, MIT `LICENSE`
- [x] Phase 1 — Design system, Daylight/Dark themes, EN/HI
- [x] Phase 2 — Domain, `PricingConfig`, Room, Delhi seed, DataStore, Koin
- [ ] Phase 3 — Nav 3, Safety Gate, Corridor Home, MapLibre + Radar fallback
- [ ] Phase 4 — Discover, Entity-split search, Vendor & Generic Substitute PDP
- [ ] Phase 5 — Split-dispatch Cart, Bill breakdown, Coupons, Local Rx Upload
- [ ] Phase 6 — Spotter Profile, Simulation Engine, Tracking, Handoff, WorkManager
- [ ] Phase 7 — Demo Controls, a11y/resilience audit, Unit/UI tests, Lint, R8
- [ ] Phase 8 — GitHub Actions CI/Release, Release Checklist, README, Resume Notes

## 5. Key Decisions & Deviations Log
| Date | Decision / Deviation | Reason |
|---|---|---|
| 2026-12-27 | Offline-first, MapLibre + Canvas Radar fallback, Koin + Nav 3, unified split-dispatch cart, Delhi seed, EN/HI, Daylight High-Glare + Dark | Confirmed product scoping aligned with 11-app teardown and recruiter APK usability |
| 2026-12-27 | Upgraded AGP `9.0.1` → `9.1.1`, Gradle `9.1.0` → `9.3.1`, and `compileSdk` `36` → `37` (kept `targetSdk = 36`, `minSdk = 26`) | `checkDebugAarMetadata` flagged 39 errors: Compose BOM `2026.12.00` (`ui 1.13.1`), Coil `3.7.0`, Lifecycle `2.11.1`, `core-ktx 1.20.0`, and MapLibre Compose `0.18.0` require `compileSdk 37` and AGP `9.1.0+`; `android-37.0` was pre-installed locally |
| 2026-12-27 | Used `org.maplibre.compose:maplibre-compose:0.18.0` + `runtimeOnly` `maplibre-compose-runtime-opengl-android:0.18.0` | Official MapLibre Compose `0.18.0` Android artifact requires an explicit native graphics runtime (OpenGL chosen for broad device compatibility) |
| 2026-12-27 | Used `org.jlleitschuh.gradle.ktlint:15.0.0` | Gradle 9 compatible static analyzer plugin; resolved cleanly during Gradle sync |
| 2026-12-27 | Switched `MainActivity` from `ComponentActivity` to `AppCompatActivity` | Ensures live `LocaleController` (`LocaleManager` on API 33+, `AppCompatDelegate` on API 26–32) EN/HI switching works seamlessly across all supported SDKs |
| 2026-12-27 | Verified all 9 Phase 1 components & `DesignSystemShowcase` wired into `MainActivity` | Enables immediate Daylight/Dark/System + EN/HI visual QA on `10BE580N0B0009K` prior to Nav 3 shell in Phase 3 |
| 2026-12-27 | Replaced `LocaleManager.applicationLocales` / `AppCompatDelegate` runtime switch with DataStore-backed `DataStoreLocaleController` + reactive `ProvideAppLocale` (`createConfigurationContext`) | Eliminates OS `Activity.recreate()` black flash and scroll-position reset on `EN ↔ हि` toggle while keeping `res/xml/locales_config.xml` intact |
| 2026-12-27 | Built DataStore `1.3.0` via `DataStore.Builder(FileStorage(PreferencesFileSerializer, ...), appScope.coroutineContext)` with `ReplaceFileCorruptionHandler` | Uses official DataStore 1.3+ builder API with app-scoped `SupervisorJob() + Dispatchers.IO` and corruption safety |
| 2026-12-27 | Used `Double` for INR selling/MRP/bill calculations rounded via `BillCalculator.roundCurrency(...)` | Supports exact MRP decimals like `₹196.65` (Augmentin 625 Duo) and illustrative GST estimates (`0.05` / `0.12`) cleanly across Room and `kotlinx.serialization` |

## 6. Known Issues, Gotchas & Workarounds
- Debug build logs `Unable to strip ... libandroidx.graphics.path.so, libdatastore_shared_counter.so, libjniMaplibreNativeC.so, libmaplibre-native-c.so` (benign warning from prebuilt native libs; APK installs and runs normally).
- SDK warning: `SDK XML versions up to 3 but an SDK XML file of version 4 was encountered` (harmless mismatch between AGP and local SDK metadata).
- MapLibre native libs bring debug APK size to ~64 MB unstripped; Phase 7 R8 + ABI splits/shrinking will evaluate release size.
- `app/src/main/res/xml/locales_config.xml` uses `generateLocaleConfig = false` so the explicit EN/HI config stays source-controlled.

## 7. Build, Test & Release Metrics
- Debug APK size: `65 MB` (`app/build/outputs/apk/debug/app-debug.apk`, unstripped with MapLibre OpenGL native libs)
- Release APK size (R8): *pending*
- Unit tests passed/total: *pending*
- Compose UI tests compiled/passed: *pending*
- Static analysis status: `ktlint 15.0.0` plugin configured (check run pending Phase 7)

## 8. Session Log
- **2026-12-27 (Init):** Created `AGENTS.md` and `docs/{prd,architecture,rules,design,phases,memory}.md`. Ready for Prompt 0.
- **2026-12-27 (Phase 0):** Scaffolded Gradle 9.3.1 / AGP 9.1.1 Kotlin-first Android project (`com.sanat.jambites`, MIT `LICENSE`), version catalog, package skeleton, `JambitesApplication` (Koin), `MainActivity` (edge-to-edge + SplashScreen + shell), `AndroidManifest.xml`, EN/HI strings + `locales_config.xml`, and adaptive amber/charcoal road-pin icons. Resolved `checkDebugAarMetadata` by bumping AGP `9.1.1` / Gradle `9.3.1` / `compileSdk = 37` (`targetSdk = 36`, `minSdk = 26`). `./gradlew assembleDebug --no-daemon` succeeded (`39 actionable tasks`, configuration cache stored, `64 MB` debug APK). Installed and cold-launched on `10BE580N0B0009K` (`I2304`, `TotalTime: 1160 ms`). Next: Prompt 1.
- **2026-12-27 (Phase 1):** Built `ThemeMode` (`DAYLIGHT_HIGH_GLARE` default, `DARK`, `SYSTEM`) + M3 color schemes + `JambitesColors` via `CompositionLocalProvider`, `JambitesTypography` (`tabular()` `tnum` helper + Devanagari-safe line height), `JambitesSpacing`/`JambitesShapes`/`JambitesShapeTokens`/`JambitesElevation`, `JambitesFormat` utility, `AppLanguage` + `AndroidLocaleController` (Koin-bound), expanded bilingual `res/values/strings.xml` + `res/values-hi/strings.xml` (`res/xml/locales_config.xml`), all 9 reusable components (`EtaDeltaPill`, `DispatchBadge`, `PriceAnchorTag`, `FeeProgressBar`, `JambitesShimmerSkeleton`/`JambitesCardSkeleton`, `ResilientErrorBanner`, `EmptyStateCard`, `JambitesTopBar`, `SampleVectorArtwork` incl. `TrafficPinArt`, `CategoryTileArt`, and 4 `SAMPLE ONLY` `SamplePrescriptionArt` cards), and `DesignSystemShowcase` with Daylight/Dark/Hindi `@Preview`s wired into `MainActivity`. `./gradlew assembleDebug --offline --no-daemon` succeeded (`39s`, `16 executed, 23 up-to-date`). Next: Prompt 2.
- **2026-12-27 (Phase 1 Device QA Fixes on `10BE580N0B0009K`):** (1) Verified theme switching uses pure reactive Compose state with no `Activity.recreate()`, added `window.setBackgroundDrawable(...)` sync inside `JambitesTheme` `SideEffect` so the underlying DecorView matches instantly, and added distinct theme icon/border tints (`primaryText`/`pharmacyBlue`/`expressTeal`) plus localized `"Theme: Daylight/Dark/System"` snackbar feedback (note: `LocaleManager.applicationLocales` still triggers an OS Activity recreate on EN/HI toggle, now masked by matching light/dark splash backgrounds); (2) moved `.alpha(0.42f)` off the parent column in `SamplePrescriptionArt` onto only the blurred Rx header/metadata lines so the 4th card's `"Unreadable sample · Retake"` / `"अस्पष्ट नमूना · फिर से लें"` line renders at 100% opacity in `colors.jamCrimson` (`#F87171` in Dark Mode on `#3B1517`, ~5.7:1 contrast); (3) replaced `Icons.Rounded.Bolt` (`13.dp`) on `EXPRESS` `DispatchBadge` with sharper `Icons.Rounded.ElectricBolt` (`15.dp`); (4) switched `values/themes.xml` splash & `windowBackground` to `#FAFAFA` and added `values-night/themes.xml` (`#0E1113`), and updated `DesignSystemShowcase` `LazyColumn` to use `contentPadding` bottom `navigationBars + 56.dp` (+ trailing `16.dp` spacer) with `consumeWindowInsets` so the 4th Rx card clears the gesture pill cleanly. `./gradlew assembleDebug --offline --no-daemon` succeeded (`27s`, `6 executed, 33 up-to-date`). Next: Prompt 2.
- **2026-12-27 (Phase 2):** Implemented immutable Kotlin domain models (`domain/model/{Corridor,Vendor,Product,Cart,Rx,Order,UserPreferences}.kt` + `DataResult<T>`, using `kotlinx.datetime.LocalDate` — no `java.util.Date` / `SimpleDateFormat`), `PricingConfig.kt` + `BillCalculator.kt` (split `FOOD_BEV`/`PHARMACY` subtotals, MRP + generic substitute savings, waived food packaging on pharmacy-only carts, optional demo surge, illustrative 5%/12% GST, and transparent `JAMFREE`/`COMMUTER25`/`FIRSTSTRIP` coupons with explicit locked reasons), Room DB (`JambitesDatabase` v1, 8 entities, 5 Flow-returning DAOs, `@Transaction` atomic `placeOrderAtomic`, `kotlinx.serialization` TypeConverters — no Gson, exported schema `app/schemas/.../1.json` `25 KB`), `DelhiSeedData.kt` (**3 corridors** with 3 safe lay-bys each, **15 fictional vendors**, **48 bilingual EN/HI items** incl. 2 generic-substitute Rx pairs `Augmentin 625 Duo`/`Novaclav 625` and `Pan 40`/`Pantocare 40 Generic`, **3 quick bundles**), idempotent `SeedDataManager`, `UserPreferencesStore` (DataStore `1.3.0` `DataStore.Builder`), 6 repository interfaces/impls, `SimulationController` (one-shot `simulateErrorNextCall`), and Koin DI (`appModule`, `databaseModule`, `repositoryModule`) wired in `JambitesApplication`. Included all 3 Phase 1 carry-over fixes: reactive `ProvideAppLocale` + DataStore-backed `DataStoreLocaleController` (no `Activity.recreate()` flash), `SnackbarHostState.showSingleSnackbar(...)` helper, and `sample_rx_med_2` / `PriceAnchorTag` updated to `× 10` (`₹121` / `MRP ₹145`, `₹12.10/tab`). `./gradlew assembleDebug --offline --no-daemon` succeeded (`46s`, `15 executed, 24 up-to-date`, zero KSP/Room errors, `65M` debug APK). Next: Prompt 3.