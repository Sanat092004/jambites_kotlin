# Jambites — Product Requirements Document (PRD)

## 1. Product Summary
**Jambites** is an offline-first, Kotlin-first Android application (package `com.sanat.jambites`, MIT License) that delivers snacks, beverages, and essential medicines directly to commuters stuck in urban traffic jams (seeded around Delhi corridors). It turns idle jam time into a fast, transparent, safety-aware ordering experience.

## 2. Problem Statement
Urban traffic congestion leads to:
- Long idle times for commuters stuck between junctions
- Limited access to drinking water, snacks, and urgent OTC/Rx essentials while stranded
- Poor utilization of nearby vendor reach during peak congestion hours

## 3. Target Users & Goals
1. **Primary User — Stranded Commuter / Passenger:** Needs low-friction corridor ordering, clear two-wheeler ETA savings over car traffic, upfront prices without drip-fee surprises, and safe handoff coordination.
2. **Secondary User — Android Recruiter / Reviewer:** Installs the signed APK from GitHub Releases and expects an immediately working demo with no backend login, no API keys, and clear architecture polish.

## 4. Confirmed Product Decisions
| Area | Decision |
|---|---|
| Data & Backend | Fully self-contained offline-first demo (Room + DataStore + pre-seeded Delhi corridors + Kotlin `Flow` simulation) |
| Maps | OpenStreetMap vector tiles via MapLibre Compose (OpenFreeMap, no billing key) + Compose `Canvas` Corridor Radar fallback |
| Demo Mode | Customer app + built-in **Demo Controls** bottom sheet (jam severity, +500 m jump, stage step, surge, error retry, offline radar, reset) |
| Cart Structure | Unified cart with clearly tagged **Food & Beverages Dispatch** vs **Pharmacy Dispatch** split sections |
| Medicine Flow | OTC ordering + client-side, local-only simulated Rx upload UI (4-point checklist, 10 MB cap, 4 sample Rx previews) |
| Safety & Localization | Safety confirmation gate + preset bundles, Car/Bike Spotter Profile + 4-digit PIN, Dynamic Jam-Clear Handoff (>300 m), EN + हिंदी (`values-hi`), Daylight High-Glare + Dark Mode |
| Corridor City & Stack | Delhi corridors, Kotlin-first stack (Koin, Navigation 3, Kotlinx libs), MIT License, USB testing on `10BE580N0B0009K` |
| Pricing Baseline | Build now with configurable `PricingConfig.kt`; fee values remain easy to adjust later if phone walkthrough captures change |

## 5. Teardown-Informed Feature Matrix (11-App Research)
Based on public web captures and Android package inventory in `docs/research/ALL-REA-TEARDOWNS-MERGED.md` (note: live logged-in mobile checkout fees were gated behind WAF/HTTP2/auth walls on several apps and remain illustrative demo constants until verified on phone)[cite: 1]:

| Research App | Adopted Pattern for Jambites | Anti-Pattern Avoided |
|---|---|---|
| Swiggy | Entity-split search (Items vs Vendors), 5–10 min ETA range cards, coordinate-aware listings | Error `RETRY` redirecting to `/` and dropping context |
| Zomato | Veg/Dietary filter benchmark *(mobile checkout unobserved on web)* | Opaque multi-step checkout fees |
| Bistro (by Blinkit) | Focused rapid-snack assortment separate from bloated catalogs | Heavy discovery friction for hurried commuters |
| Toing (by Swiggy) | Anti-markup positioning ("Offline Prices"), low anchor items (₹49–₹249), low free-delivery threshold (₹99) | Lazy-loading hero assets & shipping 18 font weights |
| Blinkit | Rapid-basket threshold progress cues *(secondary fee benchmarks)* | Revealing small-cart/handling/rain surge fees late |
| Zepto | Low free-delivery cue & quick-snack emphasis *(secondary benchmarks)* | Account-varying opaque dynamic fees |
| Tata 1mg | Inline generic substitute card (e.g., `Augmentin 625 Duo` vs `Novaclav 625`, ~36% lower, unit `/tablet` math), `NPPA Regulated`, `Prescription required`, batch expiry, EN/HI PDP toggle, explicit `Price Info` disclaimer | Hardcoded default city & ad-tech inside healthcare flows |
| Apollo 24/7 / Pharmacy | Neutral address selection, `In-stock` + `Express` filters, 4-point Rx checklist (`Doctor`, `Date`, `Patient`, `Medicine`), `10 MB` cap, 4 sample Rx previews, full-strip notice, store `Call` / `Report an issue` actions | Infinite loading spinner & malformed CSP header |
| Uber | Lightweight map-free entry concept, `Pickup now`/`Schedule ahead` clarity, disambiguated autocomplete recovery rows, Step 3 rider/vehicle verification + `Rate and tip` | Heavy redirect latency before showing prices |
| Rapido | First-class two-wheeler positioning ("Beat traffic, ride quicker"), top-level safety focus | Mismatched store deep-link metadata |
| Google Maps | `Two-wheeler` vs `Driving` ETA delta (e.g., `12 min` vs `16 min` for `4.6 km`), `Search along the route...` chips, plain traffic labels, explicit disabled states, Indic font readiness | Overcrowding minimal commuter views with unnecessary layers[cite: 1] |

## 6. Functional Requirements (v1.0)
1. **Safety Gate:** First-launch prompt (*"Order only when safely stopped or as a passenger"*), passenger vs parked buttons, optional persist flag, immediate EN/HI switcher.
2. **Corridor Entry & Jam Map:** Switch between 3 seeded Delhi corridors (*Central Delhi: India Gate → New Delhi Railway Station*, *South Ring Road: AIIMS Flyover → Dhaula Kuan*, *East ITO: ITO → Sarai Kale Khan*). Show jam severity badge, 2W vs Car ETA delta, MapLibre map with automatic/manual Compose `Canvas` Corridor Radar fallback, along-the-route filter chips, 3 one-tap Rescue Bundles, and ordered Vendors Ahead list.
3. **Entity-Split Discovery & Filters:** Debounced Room search splitting Matching Items vs Matching Vendors; filters for `In-stock`, `Express (<=12 min)`, `Under ₹99`, `Veg only`, `OTC Only`, and sorting (`Fastest`, `Nearest`, `Lowest Price`); clean empty state with filter reset.
4. **Vendor & Product PDP:** Store info with simulated `Call Store` dialog and `Report an Issue` sheet. PDP with inline `EN | हि` toggle, selling price vs MRP, unit math, `Price Info` disclosure, clickable salt composition, side-by-side generic substitute switch card, expiry, return policy, and full-strip notice.
5. **Unified Split-Dispatch Cart & Bill Engine:** Free-delivery progress bar (`₹99`), tagged `Food & Beverages Dispatch` vs `Pharmacy Dispatch` sections, quick add-ons, 3 transparent coupons (`JAMFREE` min `₹49` for `₹49–₹98` baskets, `COMMUTER25` min `₹149`, `FIRSTSTRIP` pharmacy min `₹199`), spotter card preview, Dynamic Jam-Clear toggle, fully itemized bill breakdown (illustrative demo GST/fees), simulated payment selector, and atomic Room order placement.
6. **Local-Only 4-Point Rx Upload:** Explicit local-privacy banner, `OpenDocument` picker (`JPG`/`PNG`/`PDF`, `10 MB` cap), 4 local vector `SAMPLE ONLY` Rx cards, interactive 4-point checklist gating confirmation, full-strip notice, and Room attachment persistence.
7. **Spotter Profile & History:** Live windshield badge preview (type, color swatch, make/model, last 4 plate chars, landmark note, regenerable 4-digit PIN), theme/language toggles, safety reset, past order history with reorder action, licenses/credits, and Demo Controls launcher.
8. **Live Order Tracking & Dynamic Jam-Clear Handoff:** Simulated rider moving along 2W bypass polyline across 8 order stages (`PLACED` → `HANDED_OVER`), real-time ETA countdown, `>300 m` movement detection suggesting nearest safe lay-by handoff, 4-digit PIN verification, simulated `Rate & Tip` summary, and `WorkManager` local notifications with deep-link.
9. **Demo Controls Bottom Sheet:** Severity selector, `+500 m` jam jump, advance stage / jump to PIN, surge toggle (`+₹10`), simulate next error (verifies retry), force offline radar, and reset seed data.

## 7. Non-Functional Requirements
- **Offline resilience:** Core browse, search, cart, Rx sample flow, Radar, tracking, and demo tools work without internet connectivity.
- **Performance:** Smooth startup and modest Gradle build memory budget (`-Xmx2048m`); skeleton shimmers instead of infinite spinners.
- **Accessibility & Readability:** Touch targets `>= 48.dp`, content descriptions on controls, tabular numerals for prices/timers/PINs, Daylight High-Glare contrast `>= 4.5:1`.
- **Distribution:** Signed R8-minified release APK published on GitHub Releases via GitHub Actions, accompanied by SHA-256 checksum, README, and portfolio notes.

## 8. Explicit Non-Goals (v1.0)
- Live backend server, user authentication, OTP, or real payment processing
- Uploading real medical prescriptions or transmitting personal data off-device
- Separate Rider/Driver companion APK
- Bundling third-party brand logos, copyrighted imagery, or decompiled app assets