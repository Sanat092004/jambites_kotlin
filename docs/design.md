# Jambites — Design System & UX Specification

## 1. Visual Identity & Tone
- **Personality:** Crisp, calm, commuter-friendly utility with subtle road-signal urgency (Traffic Amber + Deep Charcoal + Express Teal).
- **Icon/Motif:** Stylized amber road-pin + lightning/bite silhouette built procedurally in XML/Compose (no third-party logos).
- **Copy Voice:** Short, practical, scannable for passengers and stopped drivers in traffic jams.

## 2. Theme Modes & Color Tokens
Supports `ThemeMode`: `DAYLIGHT_HIGH_GLARE` *(default for Delhi sun legibility)*, `DARK` *(night low-glare)*, and `SYSTEM`.

| Token | Daylight High-Glare | Dark Mode | Usage |
|---|---|---|---|
| `background` | `#FAFAFA` | `#0E1113` | App screen canvas |
| `surface` / card | `#FFFFFF` | `#171C20` | Cards, sheets, inputs |
| `border` | `#1F2421` (`1.5.dp`) | `#2A3238` (`1.dp`) | Crisp high-glare outlines |
| `onSurface` | `#111312` | `#F3F5F7` | Primary text (target >= 4.5:1) |
| `primary` (Amber) | `#D97706` (`#B45309` text) | `#F59E0B` | Primary CTAs, active tabs, warnings |
| `expressTeal` | `#0F766E` | `#2DD4BF` | 2-wheeler bypass lane, `EXPRESS` chips |
| `jamCrimson` | `#B91C1C` | `#F87171` | `STANDSTILL`/`HEAVY` jam alerts, Rx required |
| `clearEmerald` | `#15803D` | `#4ADE80` | `CLEAR` road, savings, verified badges |
| `pharmacyBlue` | `#1D4ED8` | `#60A5FA` | Pharmacy dispatch group, OTC/Rx trust cards |

## 3. Typography, Spacing & Touch Ergonomics
- **Tabular numerals:** Apply `fontFeatureSettings = "tnum"` on prices, MRP, unit math (`/tab`), ETAs, countdown timers, and 4-digit PINs.
- **Indic legibility:** Use Devanagari-safe system/Noto fallback with generous line height so हिंदी matras and conjuncts do not clip.
- **Layout grid:** `4.dp` base unit (`JambitesSpacing`: `xs=4`, `sm=8`, `md=12`, `lg=16`, `xl=24`), rounded cards (`14.dp`–`18.dp`), chips (`999.dp` pill).
- **In-car ergonomics:** Interactive touch targets `>= 48.dp`; respect `WindowInsets.navigationBars`, edge-to-edge system bars, and `imePadding()`.
- **Viewport target:** Verified on `1260×2800` @ `480 dpi` (`10BE580N0B0009K`).

## 4. Core Reusable Components (`core/designsystem/component/`)
1. `EtaDeltaPill` — Side-by-side `2W ETA vs Car ETA` pill showing minutes saved.
2. `DispatchBadge` — Compact pills for `FOOD & BEV`, `PHARMACY`, `EXPRESS`, `OTC`, `Rx REQ`.
3. `PriceAnchorTag` — Selling price, strikethrough MRP, optional `OFFLINE PRICE`, and unit math.
4. `FeeProgressBar` — Progress bar toward `₹99` free delivery with remaining amount copy.
5. `JambitesShimmerSkeleton` — Subtle animated placeholder for loading states (avoids bare infinite spinners).
6. `ResilientErrorBanner` — Inline error reason + `Retry` button tied directly to the failed callback.
7. `EmptyStateCard` — Icon, concise title, explanation, single reset/recovery CTA.
8. `JambitesTopBar` — Compact corridor selector pill, `DEMO` pill, `EN/हि` toggle, theme toggle icon.
9. `SampleVectorArtwork` — `CategoryTileArt`, `TrafficPinArt`, and 4 `SamplePrescriptionArt` cards stamped `SAMPLE ONLY`.

## 5. Screen Hierarchy Highlights
- **Top-level Bottom Tabs** (visible only on 4 roots): `Corridor` · `Order` · `Cart` (live item count badge) · `Profile`.
- **Corridor Home:** Jam Status Hero (`EtaDeltaPill`) → Collapsible Map/Radar hero (~50–55% top) with `Map | Radar` pill → Along-the-route filter chips → One-tap Rescue Bundles row → Vendors Ahead list.
- **Discover:** Sticky search bar → Entity-split rows (`Items` then `Vendors`) → Filter strip (`In-stock`, `Express`, `Under ₹99`, `Veg`, `OTC`, Sort) → `Under ₹99 Corridor Bites` shelf.
- **Product / Medicine PDP:** Artwork + Badges + inline `EN | हि` toggle → Price/MRP/Unit math + `Price Info` → Composition link + Generic Substitute side-by-side card → Expiry/Return/Full-strip trust strip → Sticky bottom bar.
- **Cart:** Free-delivery bar → `Food & Bev Dispatch` section → `Pharmacy Dispatch` section (+ Rx alert banner if needed) → Quick add-ons → Coupons → Spotter card preview → Itemized Bill Details → Simulated payment selector → `Place Order`.
- **Live Tracking:** Live Map/Radar → Conditional Jam-Clear Handoff banner (`>300 m`) → 8-stage stepper → Rider + Spotter verification card → 4-digit PIN handover card → Compact Demo strip.

## 6. Bilingual Localization (`EN` & `हिंदी`)
- Files: `res/values/strings.xml`, `res/values-hi/strings.xml`, `res/xml/locales_config.xml`.
- Keep Hindi natural and concise (commuter-friendly phrasing rather than stiff literal translations).
- Toggle via `LocaleController` (`LocaleManager` / `AppCompatDelegate` compatibility) synced with DataStore `AppLanguage`.