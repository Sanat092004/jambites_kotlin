# Jambites — Technical Architecture

## 1. High-Level Overview

```mermaid
flowchart TD
    UI["Jetpack Compose UI (Material 3 + Nav 3)"]
    VM["ViewModels (StateFlow UiState + Channel Events)"]
    DOM["Domain Layer (Models, PricingConfig, BillCalculator, OrderSimulationEngine)"]
    REPO["Repository Interfaces & Implementations"]
    DB["Room 2.8+ (KSP, Flow DAOs, SeedDataManager)"]
    DS["DataStore Preferences 1.3+"]
    MAP["MapLibre Compose 0.18 + OpenFreeMap / Canvas Radar Fallback"]
    WM["WorkManager 2.12 (Order Stage Notifications)"]
    DI["Koin 4.2+ (Pure Kotlin DSL)"]

    UI --> VM
    VM --> DOM
    VM --> REPO
    REPO --> DB
    REPO --> DS
    UI --> MAP
    DOM --> WM
    DI -. injects .-> VM
    DI -. injects .-> DOM
    DI -. injects .-> REPO
```

## 2. Kotlin-First Stack Baseline (Verify Exact Resolution in Phase 0)

| Layer | Technology | Target Baseline | Notes |
|---|---|---|---|
| Build System | AGP + Gradle + JDK | AGP `9.0.1`, Gradle `9.1.0+`, JDK `17` | AGP 9.0+ uses built-in Kotlin; omit legacy `org.jetbrains.kotlin.android` |
| Language & Codegen | Kotlin + KSP2 | Kotlin `2.4.21` (fallback `2.3.20`), KSP `2.3.15` | KSP2 versions independently of Kotlin |
| UI & Material | Compose BOM + Material 3 | BOM `2026.12.00`, M3 `1.5.0` | Edge-to-edge + predictive back |
| Navigation | Navigation 3 | `androidx.navigation3` `1.2.2` | `@Serializable` keys + `NavDisplay` (fallback to `navigation-compose` only if unresolvable conflict) |
| DI | Koin (Kotlin DSL) | `4.2.2` | `singleOf`, `factoryOf`, `viewModelOf`; no Hilt/Kapt |
| Persistence | Room + DataStore | Room `2.8.1`, DataStore `1.3.0` | `kotlinx.serialization` converters; `DataStore.Builder` |
| Time & Async | Kotlinx + Coroutines | `coroutines`, `serialization`, `datetime` | Avoid legacy `java.util.Date` / `SimpleDateFormat` |
| Maps | MapLibre Compose | `0.18.0` (`maplibre-compose-android`) | OpenFreeMap `https://tiles.openfreemap.org/styles/liberty` + `Canvas` fallback |
| Media & Background | Coil 3 + WorkManager | Coil `3.7.0`, WorkManager `2.12.0` | Local thumbnails/SVGs + stage notifications |
| Testing & Lint | Compose v2 Test + Turbine + MockK | JUnit, `StandardTestDispatcher`, Detekt or ktlint | Pick whichever static analyzer resolves cleanly with Gradle 9 |

*Target SDKs:* `minSdk = 26`, `compileSdk = 36` (fallback `35` if 36 absent locally), `targetSdk = 36`.

## 3. Module & Package Layout
Lean single `:app` module structured cleanly by layer and feature to keep Gradle RAM usage low on modest laptops:

```text
app/src/main/java/com/sanat/jambites/
├── JambitesApplication.kt
├── MainActivity.kt
├── core/
│   ├── di/                # Koin modules (app, database, domain, viewModel)
│   ├── designsystem/      # Themes, tokens, Typography, reusable components, vector art
│   ├── i18n/              # LocaleController, AppLanguage enum
│   ├── notifications/     # NotificationHelper, OrderStatusWorker (WorkManager)
│   └── util/              # Formatting (INR, tabular numbers, distance/ETA helpers)
├── domain/
│   ├── model/             # Immutable data classes, enums, DataResult<T>
│   ├── pricing/           # PricingConfig.kt, BillCalculator.kt
│   ├── repository/        # Repository interfaces
│   └── simulation/        # OrderSimulationEngine.kt, SimulationController.kt
├── data/
│   ├── local/             # Room DB, Entities, DAOs, Serialization TypeConverters
│   ├── preferences/       # UserPreferencesStore (DataStore 1.3+)
│   ├── seed/              # DelhiSeedData.kt, SeedDataManager.kt
│   └── repository/        # Repository implementations
├── navigation/            # JambitesRoute (@Serializable NavKey), NavDisplay host
└── feature/
    ├── safety/            # First-launch safety confirmation gate
    ├── corridor/          # Entry screen, MapLibre wrapper, Canvas Corridor Radar, rescue bundles
    ├── discover/          # Entity-split search, Express/In-stock/Veg/OTC filters
    ├── catalog/           # VendorDetailScreen, ProductDetailScreen (generic substitutes)
    ├── cart/              # Split-dispatch unified cart, coupons, bill card, demo checkout
    ├── rx/                # Local-only OpenDocument picker, sample Rx cards, 4-point checklist
    ├── tracking/          # Live map/radar tracking, jam-clear handoff banner, PIN handover
    ├── profile/           # Spotter card editor, settings, order history, credits
    └── demo/              # DemoControlsSheet bottom sheet
```

## 4. State Management & Navigation Contract
- **UDF per screen:** Immutable `UiState` exposed via `StateFlow`, user actions modeled as sealed `Intent`/`Action` (or clear ViewModel callbacks), and one-off events (snackbars, navigation hints) emitted via `Channel`/`SharedFlow`.
- **Resilient error wrapper:** `DataResult<T>` (`Success` / `Failure(reason, retryable)`), triggered optionally by `SimulationController.simulateErrorNextCall` so retry behavior stays pinned to the exact failed request.
- **Navigation 3 Keys (`@Serializable sealed interface JambitesRoute : NavKey`):**
  - `SafetyGate`
  - `CorridorHome` *(bottom tab)*
  - `Discover(initialCategory: String? = null, initialQuery: String = "")` *(bottom tab)*
  - `VendorDetail(vendorId: String)`
  - `ProductDetail(productId: String)`
  - `CartCheckout` *(bottom tab)*
  - `RxUpload`
  - `OrderTracking(orderId: String)`
  - `ProfileSpotter` *(bottom tab)*

## 5. Map Engine & Offline Fallback Strategy
- **MapLibre Compose `0.18.0` API notes:** Use `rememberMapState(baseStyle = BaseStyle.Uri(styleUrl), initialCameraPosition = CameraPosition(center = Position(latitude = ..., longitude = ...), zoom = 13.5))` passed to `MaplibreMap(state = mapState)`. Note: `center` replaces `target`; `pitch` replaces `tilt`. Verify exact package/parameter names during Phase 0/3 compilation.
- **Layers:** Corridor jam polyline (color by `JamSeverity`), dashed teal 2W bypass polyline, user car pin, safe lay-by pins, vendor markers ahead of user, and active rider marker.
- **Fallback (`CorridorRadarCanvas`):** Activated seamlessly when offline, when tile load errors/times out, or when `offlineRadarForced` is toggled via Demo Controls. Renders the same domain models (waypoints, severity hatching, mile markers `+250 m`, lay-bys, moving rider) purely in Compose `Canvas`.

## 6. Pricing Engine (`PricingConfig.kt` & `BillCalculator.kt`)
Single source of truth for illustrative demo pricing:
- `freeDeliveryThresholdInr = 99`, `standardDeliveryFeeInr = 19`
- `smallCartThresholdInr = 79`, `smallCartFeeInr = 12`
- `platformFeeInr = 5`
- `rainPeakSurgeFeeInr = 10` *(only when Demo Surge toggle active)*
- `packagingFoodInr = 7` *(waived on pharmacy-only baskets)*
- `gstFoodRate = 0.05`, `gstPharmacyRate = 0.12` *(clearly labeled as illustrative demo estimates)*
- **Coupons:** `JAMFREE` (min ₹49, saves ₹19 on ₹49–₹98; not needed at ₹99+ since delivery is already free), `COMMUTER25` (min ₹149), `FIRSTSTRIP` (pharmacy min ₹199)

## 7. Data Schema & Simulation Engine
- **Room entities:** `CorridorEntity`, `VendorEntity`, `ProductEntity`, `CartItemEntity`, `RxAttachmentEntity`, `OrderEntity`, `OrderEventEntity`, `PresetBundleEntity`. Atomic order creation + cart clearing wrapped in `@Transaction`.
- **Seed data:** 3 Delhi corridors (Central Delhi, South Ring Road, East ITO), 12+ vendors, 40+ bilingual EN/HI items (incl. `Augmentin 625 Duo` vs `Novaclav 625` and a second generic pair like `Pantoprazole 40mg`), 3 preset bundles. Idempotent `SeedDataManager.ensureSeeded()` supports instant Demo reset.
- **DataStore 1.3+:** Built via `DataStore.Builder` with app-scoped `CoroutineContext` (`SupervisorJob() + Dispatchers.IO`). Stores theme, language, safety flag, active corridor, spotter profile JSON, demo toggles, waypoint index, and moved distance.
- **`OrderSimulationEngine`:** App-scoped Coroutine + `StateFlow` state machine stepping `PLACED → CONFIRMED → PREPARING → RIDER_ASSIGNED → DISPATCHED → NEARBY → VERIFY_PIN → HANDED_OVER` (~6–8 s per step in auto mode, pauseable/steppable). Computes `JamHandoffSuggestion` whenever movement exceeds `300 m`.

## 8. Security, Privacy & Release Config
- `android:allowBackup="false"`, `INTERNET` used only for optional OpenFreeMap vector tiles.
- Rx files stay strictly on-device (`OpenDocument` URI preview with safe `try/catch` permission handling; 10 MB limit; MIME allowlist `image/jpeg`, `image/png`, `application/pdf`).
- Release build enables R8 (`isMinifyEnabled = true`, `isShrinkResources = true`) with ProGuard keep rules for `kotlinx.serialization`, Room, and MapLibre. Signing reads optional environment variables (`KEYSTORE_PATH`, `KEYSTORE_PASSWORD`, `KEY_ALIAS`, `KEY_PASSWORD`).