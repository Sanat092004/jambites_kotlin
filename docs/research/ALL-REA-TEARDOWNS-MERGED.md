

========================================
FILE: all-11-apps-master-summary.md
========================================

# Master Teardown Synthesis — All 11 Consumer Apps (India)

> **Workspace:** `/home/sanat/.gemini/antigravity/scratch/rea-teardowns/`  
> **Scope & Safety:** Public web observation via REA (`capture_browser_scenario`, Chromium 159) + read-only Android package inventory (`list_adb_packages` on `10BE580N0B0009K`). Zero WAF/CAPTCHA bypasses, zero authentication, zero file uploads/prescriptions, zero real orders/bookings, zero proprietary APK decompilation. Personal IPs, coordinates, API keys/signatures, and opaque WAF blobs are redacted across all Markdown reports.

---

## 1. Portfolio Matrix — All 11 Apps at a Glance

| # | App | Batch | Archetype | Web Status (REA) | Bot / Edge Defense | Frontend Stack Observed | Tx / Load | Android Package (`10BE580N0B0009K`) |
|---|---|---|---|---|---|---|---|---|
| 1 | **Swiggy** | 1 | Food Marketplace | **Partial** (`/restaurants`, `/search` 200; `/dapi/menu/pl` **403**) | AWS WAF JS SDK | Webpack SPA + `styled-components` + DLS/BUI micro-chunks | 133 tx (~33s) | `in.swiggy.android` ✅ |
| 2 | **Zomato** | 1 | Food Marketplace | **Blocked** (`ERR_HTTP2_PROTOCOL_ERROR`) | Edge HTTP/2 rejection | *Unobserved* | 1 failed (~1.1s) | `com.application.zomato` (+ `district`) ✅ |
| 3 | **Bistro (by Blinkit)** | 1 | Rapid-Kitchen (10-min) | **Blocked** (`4xx` Access Denied) | Cloudflare WAF (shared Blinkit) | *Unobserved* | 2 tx (~4.8s) | `com.blinkit.bistro` ✅ |
| 4 | **Toing (by Swiggy)** | 1 | Budget-Tier Food | **Static Landing Only** (`200 OK`) | None | Webflow export + jQuery 3.5.1 | 32 tx (~31s) | `in.swiggy.android.toing` ✅ |
| 5 | **Blinkit** | 2 | Quick Commerce | **Blocked** (`4xx` Turnstile challenge) | Cloudflare Turnstile | *Unobserved* | 15 tx (~5.3s) | `com.grofers.customerapp` ✅ |
| 6 | **Zepto** | 2 | Quick Commerce | **Blocked** (`202` WAF token gate) | CloudFront + AWS WAF (`ap-south-1`) | *Unobserved* | 2 tx (~15.7s) | `com.zeptoconsumerapp` ✅ |
| 7 | **Tata 1mg** | 3 | Pharmacy & Health | **Open** (6 routes `200 OK`) | Cloudflare silent JS detection | **Vite + React PWA** (`2.0.3`, **SRI `sha384`**) | 165 tx (**3.6–5.8s**) | *Not installed* ❌ |
| 8 | **Apollo 24/7 / Pharmacy** | 3 | Pharmacy & Health | **Open / Split** (`apollopharmacy.in` 200; `apollo247.com` 40s `load` timeout) | None (*CSP header bug on `apollo247.com`*) | Dual **Next.js** (16+Webpack & Turbopack + `@layer`) | 173 tx (29.1s) | `com.apollo.patientapp` ✅ |
| 9 | **Uber** | 4 | Mobility | **Partial** (`/in/en/` 200; `m.uber.com` 40s timeout) | None on landing; auth gate for fares | **Fusion.js** (`/_static` + CloudFront `web-plan`) | 124 tx (23.6s) | `com.ubercab` ✅ |
| 10 | **Rapido** | 4 | Mobility | **Landing + Widget** (`200 OK`) | None | **Next.js App Router + Turbopack + Tailwind** (RSC) | **71 tx** (33.9s) | `com.rapido.passenger` ✅ |
| 11 | **Google Maps** | 4 | Maps & Routing | **Fully Open** (`200 OK`, live route + tiles) | None | **Wiz UI + Closure** (`mapcore_w3`, `pb=` preload) | **403 tx (6.95s!)** | `com.google.android.apps.maps` (system) ✅ |

**10 of 11 target apps** are already installed on the connected physical device (`10BE580N0B0009K`, `I2304`, 1260×2800 @ 480 dpi); only **Tata 1mg** is absent (and Tata 1mg had the strongest open public web experience in the entire study).

---

## 2. Web Architecture, Bundler & Performance Patterns

1. **Performance leaders vs. heaviest hydrators:**
   - **Fastest open complex apps:** **Google Maps** (`403` tx in **`6.95s`** — HTML-preloaded `pb=` protobuf RPC + streaming vector tiles `/maps/vt/stream`) and **Tata 1mg** (`165` tx in **`3.6–5.8s`** — Vite + React PWA with `modulepreload` + `fetchpriority="high"`).
   - **Heaviest request/hydration overhead:** **Apollo Pharmacy** (`173` tx, 29.1s; `apollo247.com` >40s `load`), **Swiggy** (`133` tx, ~28s `goto_start` incl. AWS WAF handshake), **Rapido** (`71` tx, 33.9s incl. duplicate `?_rsc` prefetches), **Toing** (`32` tx static Webflow page loading all **18 Montserrat weights/italics** + `loading="lazy"` on hero assets).
2. **Bundler ecosystem snapshot (directly observed across 7 open sites):**
   - **Next.js + Turbopack** (2): Apollo Pharmacy, Rapido
   - **Next.js 16 + Webpack** (1): Apollo 24/7
   - **Vite + React PWA + SRI `sha384`** (1): Tata 1mg *(only app with SRI integrity hashes observed!)*
   - **Webpack SPA + `styled-components`** (1): Swiggy
   - **Fusion.js + CloudFront micro-app** (1): Uber (`www` + `m.uber.com/go/home` `web-plan`)
   - **Wiz UI + Closure + `mapcore_w3`** (1): Google Maps
   - **Static Webflow + jQuery 3.5.1** (1): Toing
3. **Corporate infrastructure reuse caught in public web signals:**
   - **Swiggy family:** Swiggy main (`media-assets.swiggy.com`, AWS WAF) ↔ Toing (`media-assets.swiggy.com`, `swiggy-cbcc.webflow.css`, `swiggy.com/toing/support`).
   - **Eternal family:** Blinkit (`blinkit.com`, Cloudflare Turnstile) ↔ Bistro (`bistro.blinkit.com`, Cloudflare hard block) share the **exact same SEO/error fallback template**.
   - **Apollo family:** `apollopharmacy.in` (Turbopack), `apollo247.com` (Next.js 16 + Webpack), and `apollo247insurance.com` share `api.apollo247.com` / `apigateway.apollo247.in` / `images.apollo247.in`.
   - **Zepto:** `window.awsWafCookieDomainList` spans `zepto.com`, `zepto.co.in`, `zeptonow.com`, and internal `zeptonow.dev`.
4. **Notable web hygiene & security findings observed passively:**
   - **`apollo247.com`:** Malformed **`Content-Security-Policy:`** header directive name error logged in browser console.
   - **`apollopharmacy.in/circle-landing`:** Remained stuck on `img "loader"` after `20.5s`.
   - **`rapido.bike` footer:** `"Rapido customer ios app"` link passes an Android Play Store `af_dp` (`com.rapido.passenger`).
   - **`toingit.com`:** `loading="lazy"` on above-the-fold hero logo/badges + 18-variant Google Font request.
   - **`swiggy.com` error state:** Menu 403 `"RETRY"` button links back to `/` rather than retrying the failed route.
5. **Telemetry & Session-Replay footprint:**
   - **Session replay (`www.clarity.ms`):** Observed on **Apollo Pharmacy** (search/circle) and **Uber** (`/in/en/`).
   - **Heavy programmatic ad-tech inside healthcare:** **Tata 1mg** runs Google AdSense, GAM/DoubleClick, Funding Choices (`15` tx on `/`), and Bidcliq alongside RudderStack + Singular.
   - **Attribution links:** **AppsFlyer** (Apollo, Rapido) and **Singular** (Tata 1mg, Uber `MOTO` deep-link).

---

## 3. Navigation, Location Handling & IA Patterns

| Vertical | Dominant Entry Pattern | Location Handling Observed | Key UX Differentiator |
|---|---|---|---|
| **Food Delivery (Batch 1)** | Cuisine carousel → brand carousel → restaurant grid (Swiggy); download page (Toing) | IP-geolocated **Varanasi** (Swiggy) | **Entity-split autocomplete** (Dish vs. Restaurant on Swiggy); challenger sub-brands decouple rapid/budget promises from main marketplace |
| **Quick Commerce (Batch 2)** | Behind WAF on web (verify phone) | Verify on phone | Sub-10-min category switching + Cafe/Print/Super Saver sub-verticals |
| **Pharmacy & Health (Batch 3)** | Unified nav bar + hero quick-actions + condition/category grids | Hardcoded **`Gurgaon`** (Tata 1mg) vs. neutral **`Select Address`** (Apollo) | **Split carts** on Tata 1mg (`/cart` vs. `/labs/cart`); **3-domain split** + omnichannel physical store cards on Apollo |
| **Mobility & Maps (Batch 4)** | Lightweight Pickup/Drop comboboxes (no hero map!) on Uber/Rapido; live canvas on Google Maps | IP-geolocated **`Varanasi, IN`** (Uber); neutral (Rapido); `en-IN` (Maps) | **Two-wheeler parity across all 3**; along-route `EV charging`/`Gas` chips & keyboard-accessible map on Maps |

---

## 4. Pricing, Fee Transparency & Trust Cues

1. **Direct counter-positioning on drip pricing & markups:**
   - **Toing** explicitly weaponizes menu-markup fatigue on its landing page: *"Offline Prices — Pay what you see in the restaurant menu"*, *"Dishes start at ₹49 & most are under ₹250!"*, *"Free Delivery for all orders above ₹99"*.
   - **Tata 1mg** leads healthcare transparency with inline **substitute-savings cards** (`Augmentin 625 Duo` ₹189 vs. `Novaclav 625` ₹121 — **`36% lower price`**, unit `/tablet` coupon math, `NPPA Regulated`, `Jul, 2027` expiry, `Price Info` disclosure).
2. **Membership ecosystems across batches (observed + tagged secondary benchmarks):**
   - **Swiggy One**, **Zomato Gold** `(secondary)`, **Zepto Pass** `(secondary)`, **Tata 1mg Care Plan** (**`₹165/3 mo`** observed inline), **Apollo 24/7 Circle** `(secondary: ~₹199/12 mo)`.
3. **Why the phone walkthrough pass matters:** Across **Food (4/4)**, **Q-Comm (2/2)**, **Mobility booking (2/2)**, and **populated Pharmacy/Lab carts (2/2)**, exact live checkout add-on fees (**platform fee, handling fee, packaging fee, small-cart fee, rain/surge fee, Express surcharge, tolls**) are hidden behind WAFs, mobile-only flows, or login walls — making our single phone pass the highest-value next phase.

---

## 5. Login, Bot-Protection & Web-vs-Mobile Gap Map

- **Strictest web lockdowns:** **Quick Commerce & Zomato/Bistro** (`Blinkit` Cloudflare Turnstile, `Bistro` Cloudflare hard block, `Zepto` CloudFront + AWS WAF `202`, `Zomato` HTTP/2 edge refusal).
- **Selective API gating:** **Swiggy** (discovery/search `200`, menu/update **`403`** under AWS WAF).
- **Open public discovery, app/auth checkout:** **Uber** (autocomplete `200`, `Bike` deep-links to app, fares behind `m.uber.com`/auth), **Rapido** (landing `200`, booking funnels to app), **Apollo** (catalog/Rx empty UI `200`, cart/results need address/auth), **Tata 1mg** (6 routes `200`, Rx upload empty UI open without login).
- **Fully open end-to-end utility:** **Google Maps** (entire multi-modal route preview + tiles anonymous).

---

## 6. Batch Deliverables Index

- **Batch 1 (Food):** [swiggy.md](file:///home/sanat/.gemini/antigravity/scratch/rea-teardowns/swiggy.md) · [zomato.md](file:///home/sanat/.gemini/antigravity/scratch/rea-teardowns/zomato.md) · [bistro.md](file:///home/sanat/.gemini/antigravity/scratch/rea-teardowns/bistro.md) · [toing.md](file:///home/sanat/.gemini/antigravity/scratch/rea-teardowns/toing.md) · [batch-1-comparison.md](file:///home/sanat/.gemini/antigravity/scratch/rea-teardowns/batch-1-comparison.md)
- **Batch 2 (Q-Comm):** [blinkit.md](file:///home/sanat/.gemini/antigravity/scratch/rea-teardowns/blinkit.md) · [zepto.md](file:///home/sanat/.gemini/antigravity/scratch/rea-teardowns/zepto.md) · [batch-2-comparison.md](file:///home/sanat/.gemini/antigravity/scratch/rea-teardowns/batch-2-comparison.md)
- **Batch 3 (Pharmacy):** [tata-1mg.md](file:///home/sanat/.gemini/antigravity/scratch/rea-teardowns/tata-1mg.md) · [apollo-24-7.md](file:///home/sanat/.gemini/antigravity/scratch/rea-teardowns/apollo-24-7.md) · [batch-3-comparison.md](file:///home/sanat/.gemini/antigravity/scratch/rea-teardowns/batch-3-comparison.md)
- **Batch 4 (Mobility & Maps):** [uber.md](file:///home/sanat/.gemini/antigravity/scratch/rea-teardowns/uber.md) · [rapido.md](file:///home/sanat/.gemini/antigravity/scratch/rea-teardowns/rapido.md) · [google-maps.md](file:///home/sanat/.gemini/antigravity/scratch/rea-teardowns/google-maps.md) · [batch-4-comparison.md](file:///home/sanat/.gemini/antigravity/scratch/rea-teardowns/batch-4-comparison.md)
- **Phone Walkthrough Queue:** [phone-walkthrough-checklist.md](file:///home/sanat/.gemini/antigravity/scratch/rea-teardowns/phone-walkthrough-checklist.md)


========================================
FILE: apollo-24-7.md
========================================

# Apollo 24/7 & Apollo Pharmacy — Public Web Teardown (Batch 3: Pharmacy & Health)

> **Scope & Safety:** Public web observation only via REA (`capture_browser_scenario` using Chromium 159 / Brave headless launcher). No authentication, no file uploads, no real prescriptions or personal health data touched, no order/booking submission, no bot-protection bypass, no proprietary APK decompilation.

---

## 1. App Availability & Gates

- **Two-domain web split observed:**
  - `https://www.apollo247.com/` (Health super-app web — Doctors, Lab Tests, Health Records, SBI Card) → **HTTP `200 OK`**, streamed `523` network events, then hit the `40,000 ms` Playwright `load` timeout (partial Evidence retained cleanly).
  - `https://www.apollopharmacy.in/` (Pharmacy storefront — Medicines, OTC, Prescription Upload, Circle) → **`200 OK`**, completed cleanly (`173` tx, `29.1s`).
  - `https://www.apollopharmacy.in/search-medicines/Augmentin%20625` → **`200 OK`** (`111` tx, `18.9s`; filter shell rendered, results pending address selection/fetch).
  - `https://www.apollopharmacy.in/upload-prescription` → **`200 OK`** (`107` tx, `19s`; empty public upload UI observed).
  - `https://www.apollopharmacy.in/circle-landing` → **`200 OK`** (`97` tx, `20.5s`; still displaying `img "loader"` at 3s settle).
- **Third linked domain observed:** `apollo247insurance.com/health-insurance` (Health Insurance vertical).
- **Bot protection / Login gates:** **None** observed on public browsing, search shell, or prescription upload landing screen. Account login (`Login to your account`) is deferred to checkout/order/E-Prescription access.
- **Observed region / city default:** **`Select Address`** (no city hardcoded on `apollopharmacy.in`, unlike Tata 1mg's `Gurgaon` default or Swiggy's IP-geolocated `Varanasi`). Note `apollo247.com` document response headers include edge geo-enrichment (`client-city-lat-long`, `client-device`, `client-browser-type`).
- **Mobile app availability (directly observed via `adb`):**
  - `com.apollo.patientapp` (Apollo 24/7) — **installed** on connected device `10BE580N0B0009K` (physical USB, `I2304`, 1260×2800 @ 480 dpi).

---

## 2. Navigation & Information Architecture (IA) Map

### Persistent Top Header (`apollopharmacy.in`)
| Item | Target | Domain Scope |
|---|---|---|
| Delivery Address (`Select Address`) | Location picker (`LocationManager`) | Stays on pharmacy |
| `Search Medicines` | Search input (`SearchRoot`) | Stays on pharmacy |
| `Cart Icon` (`0`) | `/medicines-cart` | **Pharmacy-specific cart** |
| `Login` | Account modal (`LoginNudge`) | Auth |

### Cross-Domain Vertical Navigation Bar
| Nav Item | Target | Domain |
|---|---|---|
| `Buy Medicines` | `/` | `apollopharmacy.in` |
| `Find Doctors` | `https://apollo247.com/specialties` | **Crosses to `apollo247.com`** |
| `Lab Tests` | `https://apollo247.com/lab-tests` | **Crosses to `apollo247.com`** |
| `Circle Membership` | `/circle-landing` | `apollopharmacy.in` |
| `Health Records` | `https://apollo247.com/health-records/prescription` | **Crosses to `apollo247.com`** |
| `Credit Card` (`New`) | `https://apollo247.com/apollo-sbi-credit-card?...` | **Crosses to `apollo247.com`** |
| `Buy Insurance` (`New`) | `https://apollo247insurance.com/health-insurance` | **Crosses to `apollo247insurance.com`** |

### Category Row & Homepage Modules
- **9 Category links:** `Apollo Products`, `Baby Care`, `Nutritional Drinks & Supplements`, `Women Care`, `Personal Care`, `Ayurveda`, `Health Devices`, `Home Essentials`, `Health Condition` (`/shop-by-category/otc`).
- **4 Hero Action Cards:**
  1. `Get 20%* off on Medicines` → `Upload Now` (`/upload-prescription`)
  2. `Doctor Appointment` → `Book Now` (`apollo247.com/specialties`)
  3. `Health Insurance` → `Explore Plans` (`apollo247insurance.com/health-insurance`)
  4. `Lab Tests` → `AT HOME` (`apollo247.com/lab-tests`)
- **Promotional & Brand Rails:** `Generics Banner` (`/search-medicines`), SBI Credit Card banner, Ask Apollo (`apollo247.com/ask-apollo`), Momverse, Popular Brands (Dhootapapeshwar, AVP, Himalaya, Kottakkal Ayurveda, Rasayanam, Zandu, UR Life).
- **Physical Store Locator Cards (Omnichannel differentiator!):** `Apollo Pharmacy` cards with `Closed` status badge, `Get Directions`, `Call Pharmacy`, and **`Report an issue with this pharmacy`** (`escalations icon`).

### Search & Filter UI (`/search-medicines/Augmentin%20625`)
- **Observed filter controls:** `In-stock`, **`Express`** (rapid hyperlocal store dispatch), `Sort By: Relevance`.
- **Promo strip:** `"Extra 15% Off with Bank Offers"`.
- *(Product card results had not finished rendering before settle without a selected delivery address; mark generic/substitute card comparison for phone walkthrough on `com.apollo.patientapp`.)*

---

## 3. End-to-End Core Flow (Public UI Observed)

| Step | Route | Observed State / Transition |
|---|---|---|
| 1. Storefront Entry | `apollopharmacy.in/` | Shows `Select Address`, 4 quick-action tiles, omni-channel nearby pharmacy cards. |
| 2. Search Shell | `/search-medicines/Augmentin%20625` | Renders `In-stock` / `Express` filters + `Sort By: Relevance` + Bank Offers strip. Product cards pending address selection. |
| 3. Prescription Upload (empty state only) | `/upload-prescription` | Publicly viewable without login: `"Choose from gallery"` OR `"Select from E-Prescription"`, 4-element validity checklist (`Doctor Details`, `Date of Prescription`, `Patient Details`, `Medicine Details`), **`10 MB` max file size**, 4 sample prescription images, govt. regulations notice (*"We Dispense Full Strips of Medicines"*). *(Stopped before selecting any file.)* |
| 4. Membership Landing | `/circle-landing` | Still showing `img "loader"` at 3s post-load (client-side fetch pending). |
| 5. Lab Tests / Teleconsult / Cart Checkout | *Pending phone walkthrough* | `apollo247.com` timed out at 40s `load` event; capture live mobile unified/split cart & bill breakdown on `com.apollo.patientapp`. |

---

## 4. Pricing, Fees, & Trust / UX Cues

- **Directly observed on web:**
  - **Rx discount teaser:** `"Get 20%* off on Medicines"` (linked to `/upload-prescription`).
  - **Bank promo strip:** `"Extra 15% Off with Bank Offers"`.
  - **Generics merchandising:** Dedicated `"Generics Banner"` linking to `/search-medicines`.
  - **Compliance & trust cues:** 4-point prescription validity checklist, `10 MB` cap, 4 sample Rx previews, `"*As Per Govt. Regulations We Dispense Full Strips of Medicines"`, pharmacist validation disclaimer, physical store cards with escalation reporting (`Report an issue with this pharmacy`).
  - **AI / Digital Health branding:** `Ask Apollo` (`/ask-apollo`) + `transparent-pricing-web-pharmacy-2x.png` asset observed in `apollo247.com` network trace.
- **Secondary public benchmark context (verify live on phone — not REA-observed):**
  - **Apollo 24/7 Circle Membership:** Typically ~₹199/12 months (shorter promo tiers from ₹99–₹149). Free delivery above eligible MOV (~₹199), free doorstep lab sample collection (30-min slots in select cities), extra cashback/discounts on meds, labs, & consults.
  - **Delivery / Express speed:** 2-hour or 19-min rapid delivery promoted in select metros (Delhi-NCR, Bengaluru, Hyderabad, Kolkata) via omnichannel Apollo Pharmacy stores.
- **Pending phone verification:** Exact delivery fee below threshold, handling/packaging/platform fees, Express delivery surcharge, brand-vs-generic substitute pricing card on Augmentin 625, lab collection fee & slot picker, and whether Circle stacks with coupons.

---

## 5. Technical Observations (Public Web Capture Only)

- **Dual Next.js Micro-Frontend Architecture (directly observed!):**
  - **`www.apollo247.com`:** **Next.js 16 App Router + Webpack** (`assets.apollo247.com/production/web-patients-ssr-nextjs16/_next/static/chunks/webpack-ff07d4002e2b45e2.js`, `app/layout-...js`).
  - **`www.apollopharmacy.in`:** **Next.js + Turbopack** (`assets.apollopharmacy.in/production/aph-pharmacy-frontend/_next/static/chunks/turbopack-058bi2q42etg3.js`) with React inline style hoisting (`data-precedence="aph-inline"` + `@layer common, ui-lib-v2;`) exposing component CSS module names (`ServerCartManager`, `PostATCUpsellNudgeModal`, `LocationManager`, `WhatsappBanner`, `LoginNudge`, `MegaMenu`, `keen-slider`).
- **Observed Security Header Bug (`www.apollo247.com`):**
  - Browser console reported: `The Content-Security-Policy directive name 'Content-Security-Policy:' contains one or more invalid characters.` (indicates a malformed/double-prefixed CSP header value).
- **Edge & Geo Headers (`www.apollo247.com`):**
  - `strict-transport-security`, `x-content-type-options`, `x-frame-options`, `x-xss-protection`, `referrer-policy`, `cache-id`, `cache-status`, **`client-city-lat-long`**, **`client-device`**, **`client-browser-type`**.
- **Shared Backend API Origins Observed:**
  - `https://api.apollo247.com` (`5` tx on pharmacy home)
  - `https://apigateway.apollo247.in` (`4` tx on pharmacy home)
  - `https://cms.apollo247.com` (`1` tx on pharmacy home)
  - `https://apmsl.apollo247.in` (`1` tx on `/circle-landing`)
- **CDN & Media Optimization:**
  - `images.apollo247.in` with ImageKit-style query transforms (`?tr=q-40,f-webp,w-1300,dpr-1,c-at_max`).
- **Observability, Session Replay & Marketing:**
  - **DebugBear RUM** (`cdn.debugbear.com`)
  - **Microsoft Clarity** (`www.clarity.ms` — observed on search & circle routes!)
  - **AppsFlyer Web SDK** (`websdk.appsflyer.com`)
  - CloudFront asset (`d2r1yp2w7bby2u.cloudfront.net` — CleverTap web SDK CDN)
  - Google Ads / DoubleClick / GTM / GA4.
- **Performance Notes:**
  - `apollopharmacy.in/` loaded **`173` tx** (`67` scripts, `64` images, `17` fetch, `15` stylesheets, `5` xhr) in `29.1s`.
  - `apollo247.com/` emitted **`523` events** before hitting the `40s` `load` deadline.
  - `/circle-landing` showed a loading spinner (`img "loader"`) after `20.5s`.

---

## 6. Evidence Log & Gaps

| Finding Area | REA Tool & Evidence ID |
|---|---|
| `apollo247.com` Next.js 16 + CSP bug + geo headers | `capture_browser_scenario` timeout partial Evidence (`ev_d78d69c80bd9d091ed1ecb7442b040e3d61e7e9702e42962e849ba850cccb94f`), slices via `inspect_analysis_view` |
| `apollopharmacy.in/` IA, 173 tx, Turbopack | `capture_browser_scenario` (`ev_778ce13a2097ae9e6331e07e2af903b6ca9590a2873efd64b854ff47ee336202`), DOM slice `ev_f63962e2be8d369ce93c95569cad264e16de61fc80a96dd10694db766a3fe429` |
| Search shell (`/search-medicines/Augmentin%20625`) | `capture_browser_scenario` (`ev_8c80053754e7bbac2857210511ee254314fe7f16cd816fbcd8f1b935c9a463ef`), summary `ev_4a83968c279546e79cc8177ff13f699f332f889de6504a211ce23e0e41b82445` |
| `/upload-prescription` empty UI | `capture_browser_scenario` (`ev_3013ba324a1aa2b286f255d291d264eff36c332d6523b384a6084df1527d9f75`) |
| `/circle-landing` loader state | `capture_browser_scenario` (`ev_f6a4343bcc1c1f0504ea1d488e786009560937042eb275d655e5b0da5cccd2c5`), summary `ev_8255494ee59bc3979c8be60056d629fe0916f88c4f22a722521e6d996964f5b9` |
| Installed Android package | `list_adb_packages` (`ev_ffb762e99d54b114dfa941a07de2ca11f5c48a4c83a8da0bda560894fa0ad160`) → `com.apollo.patientapp` |

### Gaps for Manual Phone Walkthrough (`com.apollo.patientapp`)
*(Tracked in [phone-walkthrough-checklist.md](file:///home/sanat/.gemini/antigravity/scratch/rea-teardowns/phone-walkthrough-checklist.md))*
1. Confirm **unified vs. split cart** inside the native app (Pharmacy vs. Lab Tests vs. Doctor Consult).
2. Search `"Augmentin 625"` on phone → compare brand price, Rx label, generic/substitute card, and `Express` ETA badge vs. Tata 1mg.
3. Capture **Pharmacy cart bill breakdown** (handling/packaging/delivery/Express fee, Circle upsell, coupon rules) — stop before payment.
4. Capture **Lab Tests slot selection & bill breakdown** (home sample collection fee, time slots, report ETA) — stop before booking.
5. Check **Apollo Circle Membership** live price & perks screen (since web `/circle-landing` stayed on loader).


========================================
FILE: batch-1-comparison.md
========================================

# Batch 1 Comparison Matrix — Food Delivery Apps

> **Apps Covered:** Swiggy · Zomato · Bistro (by Blinkit) · Toing (by Swiggy)  
> **Evidence Basis:** Direct REA public web captures (`capture_browser_scenario` in headless Chromium 159) + connected device inventory (`list_adb_packages` on `10BE580N0B0009K`). Where web access was blocked or mobile-only, secondary public context is explicitly tagged `(secondary)` and live verification gaps are noted for manual phone walkthrough.

---

## 1. Strategic Archetype & Product Positioning

| Dimension | Swiggy | Zomato | Bistro (by Blinkit) | Toing (by Swiggy) |
|---|---|---|---|---|
| **Archetype** | Multi-vertical **Marketplace** | Multi-vertical **Marketplace** | **Rapid-Kitchen** (10-min in-house micro-kitchens) `(secondary)` | **Budget-Tier** Marketplace (value / offline-price promise) |
| **Parent Group** | Swiggy Limited | Eternal (Zomato / Blinkit) | Blinkit (Eternal subsidiary) | Swiggy Limited (confirmed via `swiggy.com/toing/support` & `media-assets.swiggy.com`) |
| **Core Promise** | Broad selection (679 cities, 20–45 min observed), Instamart & Dineout ecosystem | Broad restaurant selection + Dining Out / District ecosystem `(secondary)` | Meals, snacks & beverages in ~10 mins from dark-store kitchens `(secondary)` | *"Lowest Item Prices Guaranteed"*, dishes from ₹49 (most < ₹250), offline menu prices, free delivery > ₹99 |
| **Supply Model** | 3P restaurants & QSR chains + cloud kitchens | 3P restaurants & QSR chains + District dining `(secondary)` | Centralized in-house micro-kitchens `(secondary)` | Budget/value restaurant menu parity `(web claim; verify on phone)` |
| **Android Package** (on `10BE580N0B0009K`) | `in.swiggy.android` | `com.application.zomato` (+ `com.application.zomato.district`) | `com.blinkit.bistro` | `in.swiggy.android.toing` |

---

## 2. Public Web Accessibility & Gate Posture

| Dimension | Swiggy | Zomato | Bistro (by Blinkit) | Toing (by Swiggy) |
|---|---|---|---|---|
| **URL Tested** | `swiggy.com/restaurants`, `/search`, restaurant route | `zomato.com/`, `/varanasi/delivery` | `bistro.blinkit.com/` | `toingit.com/` |
| **HTTP / Edge Outcome** | `200 OK` on `/restaurants` & `/search`; **`403`** on `/dapi/menu/pl` & `/dapi/restaurants/list/update` | **`net::ERR_HTTP2_PROTOCOL_ERROR`** (662–1,128 ms) | **`4xx` Cloudflare Block Page** (shared Blinkit template) | **`200 OK`** (static landing page, 0 errors) |
| **Bot / WAF Protection** | **AWS WAF JS SDK** (`edge.sdk.awswaf.com`: `challenge.js`, `verify`, `telemetry`) | Edge HTTP/2 fingerprint refusal | **Cloudflare WAF** (`security@blinkit.com`, Ray ID) | **None** |
| **Web Ordering Usable?** | **Partial** — discovery & search autocomplete open; menu blocked in headless Chromium | **No** (blocked in REA; secondary reports confirm mobile-first/app-only checkout) | **No** (blocked on web; mobile-only app) | **No** (static marketing & app-download page only) |
| **City Default Observed** | **Varanasi** (IP-geolocated; 679 cities listed) | *Unobserved* | *Unobserved* (shared Blinkit template lists 21 metro/tier-1 cities) | *Unobserved* |

---

## 3. Navigation, IA & UX Differentiation

| Dimension | Swiggy | Zomato | Bistro (by Blinkit) | Toing (by Swiggy) |
|---|---|---|---|---|
| **Entry Screen (Web)** | Persistent banner (Logo, Location, Corporate, Search, Offers `NEW`, Help, Sign In) + cuisine carousel + chain carousel + restaurant grid | *Pending phone walkthrough* | *Pending phone walkthrough* | Hero download page (`"Khaana flying. Price toing!"`) + 3 value pillars + dish gallery + Play/App Store CTAs |
| **Search Experience** | Dedicated `/search` splitting **Dish** vs. **Restaurant** autocomplete rows + `"See all results"` | *Pending phone walkthrough* | *Pending phone walkthrough* | Mobile app only |
| **Error State Observed** | Clean fallback (`"Uh-oh! Sorry! This should not have happened. Please retry."`) with `RETRY` → `/` (loses restaurant context) | Transport-level failure | Branded Blinkit `access denied` page with `mailto:security@blinkit.com` | N/A |
| **Cross-Ecosystem Links** | Swiggy One, Instamart, Dineout, Corporate, Partner, Ride | District (`com.application.zomato.district` installed) | Reuses Blinkit footer copy (`"10 minutes (or less)"`, `"#1 instant delivery service in India"`) | Links to `swiggy.com/toing/support` |

---

## 4. Pricing, Fees & Trust Cues (Observed vs. Phone Verification Queue)

| Fee / Cue | Swiggy | Zomato | Bistro (by Blinkit) | Toing (by Swiggy) |
|---|---|---|---|---|
| **ETA Copy Observed** | `20-25 mins` to `40-45 mins` range on cards | *Phone check* | Shared Blinkit template: `"10 minutes (or less)"` | Not shown on web |
| **Price Transparency Claim** | Standard marketplace cards + `Offers NEW` nav badge | *Phone check* | *Phone check* (canteen/value positioning `(secondary)`) | **Explicitly attacks markup:** `"Offline Prices — Pay what you see in the restaurant menu"`, `"₹49 start / most < ₹250"` |
| **Free Delivery / Membership** | Swiggy One (`/swiggy-super`) linked in footer; threshold *phone check* | Zomato Gold `(secondary)`: free delivery ≤7 km on MOV (excl. rain surge) | *Phone check* | **Explicitly on web:** `"Free Delivery for all orders above ₹99"` |
| **Platform Fee** | *Phone check* | `~₹14.90` + GST `(secondary; verify live)` | *Phone check* (check Blinkit-style handling fee) | *Phone check* (verify if waived or charged) |
| **Packaging / GST / Surge / Small-Cart** | *Phone check* | *Phone check* | *Phone check* | *Phone check* |

---

## 5. Web Architecture & Telemetry Comparison

| Technical Layer | Swiggy | Zomato | Bistro (by Blinkit) | Toing (by Swiggy) |
|---|---|---|---|---|
| **Frontend Stack** | Client SPA · **Webpack** chunk-split (`ce32b60d0dbd5c4`) · **styled-components** | *Blocked* | *Blocked* | **Static Webflow export** (`webflow.js` + **jQuery 3.5.1**) |
| **Design System / CSS** | Dedicated DLS & BUI micro-chunks (`vendors-dls~web-*`, `vendors-bui~*`) | *Blocked* | *Blocked* | `normalize.css` + `webflow.css` + `swiggy-cbcc.webflow.css` |
| **CDN & Image Pipeline** | `media-assets.swiggy.com` · Cloudinary transforms (`fl_lossy,f_auto,q_auto,w_660`) | *Blocked* | *Blocked* | **Shared** `media-assets.swiggy.com` (`f_auto,q_auto`) |
| **Fonts** | Preloaded `Gilroy` WOFF2 (4 weights) | *Blocked* | *Blocked* | Google WebFont Loader loading **all 18 Montserrat variants** (heavy) |
| **API Endpoints Observed** | `/dapi/restaurants/list/v5`, `/dapi/restaurants/list/update`, `/dapi/landing/PRE_SEARCH`, `/dapi/restaurants/search/suggest`, `/dapi/menu/pl` | *Blocked* | *Blocked* | None (static) |
| **Telemetry / Analytics** | First-party `analytics.swiggy.com/message-set` + **New Relic** (`nr-full-1.288.1`) + GTM/GA/Ads/Meta | *Blocked* | *Blocked* | **GA4 only** (`G-F2DW2V3JG5`) |
| **Requests (Initial Load)** | **133 tx** (`/restaurants`), **101 tx** (`/search`) | 1 failed (`HTTP/2 error`) | 2 tx (`document` + `script`) | **32 tx** (all `2xx`) |
| **Performance Flags** | Heavy hydration + WAF handshake (~28s `goto_start`) | Edge fail-fast | Edge fail-fast | `loading="lazy"` on hero logo/badges; 18-variant font request |

---

## 6. Key Batch 1 Insights

1. **Both incumbents spun out *focused* challenger apps to avoid cannibalizing their core marketplace UI/unit economics** — Swiggy launched **Toing** (attacking restaurant menu markups & high MOVs directly with *"Offline Prices"* and *"> ₹99 free delivery"*), while Eternal/Blinkit launched **Bistro** (attacking delivery time via dark-store micro-kitchens).
2. **Infrastructure reuse is visible directly from public web assets:** Toing runs as a lightweight Webflow export reusing `media-assets.swiggy.com` and `swiggy-cbcc.webflow.css`, while Bistro shares Blinkit's Cloudflare WAF block template and SEO footer under `blinkit.com`.
3. **Public web surfaces are steadily narrowing toward app-first ordering:** Only Swiggy still serves live discovery + search autocomplete publicly on desktop web (and even its menu API `/dapi/menu/pl` is AWS-WAF-gated in headless browsers). Zomato, Bistro, and Toing all funnel core ordering to native Android/iOS apps.
4. **All 4 Batch 1 apps are ready for phone-side checkout fee audits** on the connected Android device (`10BE580N0B0009K`).

---

## 7. Next Action: Manual Phone Walkthrough Checklist (Batch 1)

Since web checkout is gated or mobile-only across all four apps, open each app on `10BE580N0B0009K` (stop before placing any order/payment) and we can capture screens via `capture_adb_screen`:
- [ ] **Swiggy (`in.swiggy.android`):** Restaurant menu → Cart bill breakdown (GST, platform fee, packaging, delivery, Swiggy One, coupon, Bolt shelf check).
- [ ] **Zomato (`com.application.zomato`):** Home tabs & Veg Mode → Menu → Cart bill breakdown (GST, platform fee, packaging, delivery, rain/surge, Gold).
- [ ] **Bistro (`com.blinkit.bistro`):** Serviceability check → Home grid → Cart bill breakdown (handling, delivery, packaging, ETA copy).
- [ ] **Toing (`in.swiggy.android.toing`):** Same-dish price comparison vs. Swiggy → Cart bill breakdown (< ₹99 vs. ≥ ₹99 free delivery, platform/packaging fee check).


========================================
FILE: batch-2-comparison.md
========================================

# Batch 2 Comparison Matrix — Quick Commerce Apps

> **Apps Covered:** Blinkit · Zepto  
> **Evidence Basis:** Direct REA public web captures (`capture_browser_scenario` in headless Chromium 159) + connected device inventory (`list_adb_packages` on `10BE580N0B0009K`). Where web access hit WAF/anti-bot challenges, no bypass was attempted; secondary public context is explicitly tagged `(secondary)` and live verification gaps are tracked in [phone-walkthrough-checklist.md](file:///home/sanat/.gemini/antigravity/scratch/rea-teardowns/phone-walkthrough-checklist.md).

---

## 1. Strategic Positioning & Ecosystem

| Dimension | Blinkit | Zepto |
|---|---|---|
| **Archetype** | Multi-category **10-min Quick Commerce** | Multi-category **10-min Quick Commerce** |
| **Parent Group** | Eternal (Zomato / Blinkit / Bistro / District) | Zepto Marketplace Pvt. Ltd. (Kiranakart Technologies) `(secondary)` |
| **Web Domains Observed** | `blinkit.com` (shares Cloudflare template with `bistro.blinkit.com`) | `zeptonow.com` (WAF allowlist also declares `zepto.com`, `zepto.co.in`, `zeptonow.dev`) |
| **Adjacent Verticals** | **Bistro** (10-min food), Print Store / Electronics / Pharmacy `(secondary)` | **Zepto Cafe** (10-min food/beverages), **Super Saver** `(secondary)` |
| **Android Package** (on `10BE580N0B0009K`) | `com.grofers.customerapp` | `com.zeptoconsumerapp` |

---

## 2. Public Web Accessibility & Anti-Bot Posture

| Dimension | Blinkit (`blinkit.com`) | Zepto (`www.zeptonow.com`) |
|---|---|---|
| **HTTP / Edge Outcome** | **`4xx` Cloudflare Challenge Page** (`challenges.cloudflare.com`, `brunhild.challenges.cloudflare.com`) | **`HTTP 202` AWS WAF Challenge Page** (`x-amzn-waf-action` via CloudFront) |
| **WAF / CDN Provider** | **Cloudflare** (interactive Turnstile / managed challenge) | **Amazon CloudFront + AWS WAF** (`ap-south-1` Mumbai token endpoint) |
| **Challenge Behavior** | Rendered `"access denied"` + `"please complete the challenge below:"` + shared Blinkit SEO footer (`15` tx, `76` console msgs) | Returned empty `- document` calling `AwsWafIntegration.getToken()` → `reload(true)`; `challenge.js` failed with `net::ERR_INTERNET_DISCONNECTED` (`2` tx, `1` page error) |
| **Web Capture Result** | Stopped immediately (no anti-CAPTCHA bypass) | Stopped immediately (no WAF bypass) |
| **Domain / Template Leakage Observed** | Reuses exact template across `blinkit.com` & `bistro.blinkit.com` (same `"#1 instant delivery service in India"` footer & Ray ID format) | `window.awsWafCookieDomainList` exposes `zepto.com`, `zepto.co.in`, `zeptonow.com`, and **`zeptonow.dev`** |

*(Cross-batch comparison: Swiggy also uses AWS WAF JS SDK, while Eternal/Blinkit/Bistro standardized on Cloudflare. Neither Blinkit nor Zepto yielded live public web catalog data in headless Chromium — contrasting sharply with Swiggy `/restaurants` and `/search` returning `200 OK`.)*

---

## 3. Pricing, Fee Structures & Trust Cues (Observed vs. Phone Verification Queue)

| Fee / Cue | Blinkit | Zepto |
|---|---|---|
| **Speed Claim** | **Observed (footer):** `"10 minutes (or less)"` | *Phone check* `(secondary: 10-min promise)` |
| **Handling / Platform Fee** | `~₹4–₹20+` dynamic `(secondary; verify live)` | Promoted ₹0 handling fee during late-2025 push; **check live 2026 bill** `(secondary)` |
| **Delivery Fee & Free-Delivery Threshold** | `~₹30` standard; free above dynamic threshold `(secondary)` | Promoted free delivery **≥ ₹99**; `~₹15–₹30+` below threshold `(secondary)` |
| **Small-Cart Fee** | `~₹20–₹25` under ~₹199 `(secondary)` | *Phone check* (verify under ₹99) |
| **Surge / Rain / Late-Night Fee** | Dynamic weather/peak surge `(secondary)` | Promoted waived previously; **verify live peak/rain state** `(secondary)` |
| **Loyalty / Promo Hooks** | *Phone check* | **Zepto Pass** & **Free Cash** wallet promos `(secondary)` |
| **Drip-Pricing Comparison Hook** | Compare `< ₹199` vs. `≥ ₹199` live bill on phone | Compare `< ₹99` vs. `≥ ₹99` vs. `≥ ₹199` live bill on phone |

---

## 4. Web Architecture & Telemetry Comparison

| Technical Layer | Blinkit | Zepto |
|---|---|---|
| **Edge / CDN** | Cloudflare | Amazon CloudFront (`x-amz-cf-id`, `x-amz-cf-pop`) |
| **Bot Defense** | Cloudflare Turnstile / Managed Challenge | AWS WAF JS Token Integration (`ap-south-1`, `gokuProps` redacted) |
| **Document Status** | `4xx` (`1,084 ms` `goto_start`) | `202` (`316 ms` document, `11,551 ms` `goto_start`) |
| **App JS / Bundler / API Shapes** | *Unobserved* (behind Cloudflare challenge) | *Unobserved* (behind AWS WAF challenge) |
| **NoScript UX** | Generic blocked message + SEO fallback footer | Explicit `"JavaScript is disabled — verify you're not a robot"` message |

---

## 5. Key Batch 2 Insights

1. **Quick commerce enforces stricter edge anti-bot walls on public web than food marketplaces:** Both Blinkit (Cloudflare Turnstile) and Zepto (AWS WAF `202` token gate) block automated browsing at the **very first document request** — before any catalog HTML, bundle metadata, or city picker loads.
2. **Infrastructure fingerprints mirror corporate families across Batch 1 + Batch 2:**
   - **Eternal group:** `blinkit.com` and `bistro.blinkit.com` both sit behind **Cloudflare** with the exact same fallback SEO footer.
   - **Swiggy group:** `swiggy.com` runs **AWS WAF**, while `toingit.com` sits unprotected as a static Webflow export on `media-assets.swiggy.com`.
   - **Zepto:** **CloudFront + AWS WAF** in `ap-south-1` (Mumbai), with `zeptonow.dev` listed in its public cookie domain array.
3. **Both apps are ready for controlled side-by-side live fee audits** on `10BE580N0B0009K` (`com.grofers.customerapp` and `com.zeptoconsumerapp`) — testing identical basket values (< ₹99, ~₹150, ≥ ₹200) is where the sharpest competitive fee contrast will appear.


========================================
FILE: batch-3-comparison.md
========================================

# Batch 3 Comparison Matrix — Pharmacy & Health Apps

> **Apps Covered:** Tata 1mg (`www.1mg.com`) · Apollo 24/7 & Apollo Pharmacy (`www.apollo247.com` / `www.apollopharmacy.in`)  
> **Evidence Basis:** Direct REA public web captures (`capture_browser_scenario` in headless Chromium 159) + connected device inventory (`list_adb_packages` on `10BE580N0B0009K`). Secondary public info is explicitly tagged `(secondary)`. **No real prescriptions or personal health data were touched or uploaded.**

---

## 1. Medicine Search, Filtering & Rx / OTC Labeling

| Dimension | Tata 1mg (`www.1mg.com`) | Apollo 24/7 & Pharmacy (`apollopharmacy.in`) |
|---|---|---|
| **Default City / Location** | Hardcoded **`Gurgaon`** (editable + GPS icon) | Neutral **`Select Address`** (no city forced; `apollo247.com` emits `client-city-lat-long` edge header) |
| **Autocomplete Behavior (`"Augmentin 625"`)** | Direct drug PDP match (`Augmentin 625 Duo Tablet, strip of 10`) + **cross-vertical `"Search in lab tests"` bridge** | Dedicated `/search-medicines/<query>` route; results pending address selection in headless session |
| **Brand vs. Salt / Composition Search** | Explicit clickable `Composition: Amoxycillin (500mg) + Clavulanic Acid (125mg)` → `/generics/amoxycillin-clavulanic-acid-400256` | Dedicated `"Generics Banner"` linking to `/search-medicines` *(salt-level PDP check queued for phone)* |
| **Search Filters Observed** | Category mega-menu (9 verticals), Health Resource Center, Disease/Concern browsing | **`In-stock`**, **`Express`** (rapid local store dispatch), **`Sort By: Relevance`** |
| **Rx vs. OTC Labeling** | Explicit **`Prescription required`** badge + **`NPPA Regulated`** link (`/information/nppa-circulars`) + **CDSCO adverse-event reporting banner** | Govt.-regulation full-strip notice on upload page (*"dispense medicines only if the prescription is valid"*, *"Full Strips of Medicines"*) |
| **Language Toggle on PDP** | **`English - EN` / `हिंदी - HI`** directly on medicine PDP | *Unobserved on web; check on phone* |

---

## 2. Generic / Substitute Suggestions & Savings Display

| Dimension | Tata 1mg | Apollo Pharmacy / 24/7 |
|---|---|---|
| **Inline Substitute Nudge** | Prominent **`36% cheaper alternative available`** banner directly below Marketer name | *Pending phone walkthrough (results require address)* |
| **Side-by-Side Comparison Card** | **Observed live:** `Augmentin 625 Duo` (GSK, `₹189`, MRP `₹196.65`, `₹16.1/tab` w/ coupon) vs. **`Novaclav 625`** (Cipla Ltd, **`₹121`**, **`₹10.3/tab`**, **`36% lower price`**, one-click `ADD`) | *Pending phone walkthrough on `com.apollo.patientapp`* |
| **Promo Tier Framing** | Shows **effective unit price after tiered coupons** (`₹161` w/ `1MGNEWPLUS` > `₹1200`; `₹174` w/ `1MGNEW` > `₹300`) directly inside comparison card | Hero banner shows `"Get 20%* off on Medicines"` + search strip `"Extra 15% Off with Bank Offers"` |

---

## 3. Prescription Upload & Teleconsult Flow UX *(Empty/Public Screens Only)*

| Dimension | Tata 1mg (`/done-in-one/prescription-order`) | Apollo Pharmacy (`/upload-prescription`) |
|---|---|---|
| **Login Gate to View UI?** | **No** (publicly viewable; `"Continue"` disabled until file added) | **No** (publicly viewable) |
| **Upload Sources** | `"Upload prescription"` (drag/drop or `"Select files"`) **OR** `"Select from your past prescriptions"` | `"Choose from gallery"` **OR** `"Select from E-Prescription"` |
| **Accepted File Spec** | **`JPG, PNG and PDF`** (no explicit MB limit shown on empty screen) | **`10 MB` Maximum File Size** (no file extensions listed in text) |
| **Validity Checklist & Examples** | Link: `"What is a valid prescription?"` + encryption/pharmacist reassurance | **Visual 4-point checklist** (`Doctor Details`, `Date of Prescription`, `Patient Details`, `Medicine Details`) + **4 sample prescription thumbnails** + full-strip dispensing rule |
| **Teleconsult Entry Point** | `/online-doctor-consultation` — **₹199 starting**, `Talk within 30 min`, `Free follow up for 3 days`, `Get a valid prescription`, **free with Care Plan** | `apollo247.com/specialties` (`Doctor Appointment` hero card; cross-domain handoff from pharmacy; `Ask Apollo` banner) |
| **Assisted Offline Channels** | Toll-free callback (`1800-212-2323` on PDP) + **Phone Call / Quick Order / WhatsApp** on `/labs/` | Physical **Apollo Pharmacy store cards** (`Get Directions`, `Call Pharmacy`, `Report an issue`) + `WhatsappBanner` module |

---

## 4. Pharmacy vs. Diagnostics / Lab-Test Separation

| Dimension | Tata 1mg | Apollo 24/7 & Pharmacy |
|---|---|---|
| **Domain Structure** | **Single domain** (`www.1mg.com`) with sub-paths (`/`, `/labs/`, `/online-doctor-consultation`, `/cancer-care`, `/ayurveda`) | **Multi-domain split:** `apollopharmacy.in` (Pharmacy) · `apollo247.com` (Doctors, Labs, Health Records, SBI Card) · `apollo247insurance.com` (Insurance) |
| **Cart Architecture** | **Separate carts observed:** Pharmacy = **`/cart`**, Lab Tests = **`/labs/cart`** | Pharmacy = **`/medicines-cart`** on `apollopharmacy.in` *(check native app `com.apollo.patientapp` for unified vs. split Lab cart)* |
| **Lab Trust Badges** | `NABL Labs`, `CAP Accredited`, `National Reference Lab`, `Bharose ka Badge`, doctor-verified reports, `75+ cities` | *Pending `apollo247.com/lab-tests` phone walkthrough* |
| **Slot Selection & Home Collection** | *Pending populated `/labs/cart` check* | *Pending `com.apollo.patientapp` check* `(secondary: Circle promotes 30-min home sample slots in select cities)` |

---

## 5. Cart Fee Breakdowns, Memberships & Delivery Promises

| Fee / Cue | Tata 1mg | Apollo 24/7 & Pharmacy |
|---|---|---|
| **Membership Plan** | **Care Plan** — observed **`₹165` (3 months)**: Extra 4% off + Free Delivery + Free Doctor Consultations | **Apollo 24/7 Circle** — web `/circle-landing` stuck on loader; `(secondary: ~₹199/12 mo, promo tiers ₹99–₹149; free delivery ≥ ₹199 + free lab sample collection)` |
| **Delivery ETA Copy** | Observed on PDP: **`Get by 11pm, Today`** (same-day city fulfillment) | `Express` filter observed on search; `(secondary: 2-hr or 19-min rapid delivery in select metros via retail pharmacies)` |
| **Batch / Expiry & Returns** | **`Product expires after Jul, 2027`** (min 3-mo shelf life), **`7 day free return`**, `Cash on delivery available` | *Pending phone check* |
| **Fee Transparency Copy** | Explicit PDP disclaimer: *"Any additional charges, including packaging, handling, shipping or delivery charges, will be clearly disclosed before purchase."* | Asset `transparent-pricing-web-pharmacy-2x.png` observed; exact fees pending phone cart |
| **Populated Cart Exact Fees** | *Pending walkthrough* | *Pending walkthrough* |

---

## 6. Public Web Bundle, Security & Architecture Comparison

| Technical Layer | Tata 1mg (`www.1mg.com`) | Apollo (`apollo247.com` + `apollopharmacy.in`) |
|---|---|---|
| **Framework & Bundler** | **Vite + React PWA** (`pwa-app/production/dweb/2.0.3`), per-component JS + CSS splits | **Dual Next.js stack:** `apollo247.com` = **Next.js 16 + Webpack**; `apollopharmacy.in` = **Next.js + Turbopack** with React inline `@layer` style hoisting |
| **Subresource Integrity (SRI)** | **Yes** (`integrity="sha384-..."` on preloaded core modules!) | No SRI attributes observed in inline chunks |
| **Bot Defense / Edge** | **Cloudflare silent JS Detection** (`jsd/oneshot`, non-blocking) | No WAF challenge; **`apollo247.com` has a malformed CSP header** (`'Content-Security-Policy:'` invalid directive name error in console) |
| **Public APIs / Backends** | `www.1mg.com/pwa-dweb-api/api/v5/cities` | `api.apollo247.com`, `apigateway.apollo247.in`, `cms.apollo247.com`, `apmsl.apollo247.in` |
| **Image CDN** | **Gumlet** (`onemg.gumlet.io`) | `images.apollo247.in` (**ImageKit-style** `?tr=q-40,f-webp,w-1300,dpr-1,c-at_max`) |
| **Telemetry / Analytics / Ads** | **RudderStack**, **Singular**, Cloudflare Insights, Meta Pixel, **heavy ad-tech** (AdSense `ca-pub-8841434586234905`, GAM/DoubleClick, Funding Choices, Bidcliq) | **DebugBear RUM**, **Microsoft Clarity** (session replay on search/circle!), **AppsFlyer Web SDK**, CleverTap CloudFront CDN, Google Ads/GTM/GA4 |
| **Initial Load Weight** | **165 tx** (`/`, PDP, `/cart`), **161 tx** (`/labs/`) — **very fast (`3.6–5.8s`)** despite high request count (50 CSS + 77 JS on `/cart`) | **173 tx** (`apollopharmacy.in/`, `29.1s`); **`523` events** on `apollo247.com/` before `40s` `load` timeout |
| **Android Device Status (`10BE580N0B0009K`)** | **Not installed** (strong web access compensated) | **Installed:** `com.apollo.patientapp` |

---

## 7. Key Batch 3 Insights

1. **Healthcare sites stay dramatically more open on public web than food/q-comm:** Neither Tata 1mg nor Apollo blocked public discovery behind hard CAPTCHAs/AWS WAF walls — SEO traffic for medicine compositions, generic substitutes, and drug monographs is too valuable to wall off.
2. **Two starkly different architectural philosophies:** Tata 1mg is a **single-domain Vite PWA** (fast 3.6–5.8s load, SRI-hardened, heavy programmatic ad-tech monetization, **explicitly separate `/cart` vs. `/labs/cart`**). Apollo runs a **multi-domain Next.js ecosystem** migrating from Webpack (`apollo247.com`, Next.js 16) to Turbopack (`apollopharmacy.in`), plus omnichannel retail pharmacy store integration and Microsoft Clarity session replay.
3. **Strongest observed conversion UX in Batch 3:** Tata 1mg's **Augmentin 625 vs. Novaclav 625** substitute-savings widget combines clinical composition trust, **`36% lower price`**, effective per-tablet coupon pricing, Care Plan upsell, expiry date, and NPPA/CDSCO regulatory reassurance in a single view.
4. **Observable hygiene findings:** `apollo247.com` emits a malformed `Content-Security-Policy` directive prefix error on page load, and `apollopharmacy.in/circle-landing` hung on a spinner after 20.5s.


========================================
FILE: batch-4-comparison.md
========================================

# Batch 4 Comparison Matrix — Mobility & Maps Apps

> **Apps Covered:** Uber (`uber.com/in/en/` + `m.uber.com`) · Rapido (`rapido.bike`) · Google Maps (`google.com/maps`)  
> **Evidence Basis:** Direct REA public web captures (`capture_browser_scenario` in headless Chromium 159) + connected device inventory (`10BE580N0B0009K`). Route testing used **generic public landmarks only** (*India Gate, New Delhi → New Delhi Railway Station*); coordinates, API keys, signatures, and client details redacted.

---

## 1. Pickup / Drop Location Input & Autocomplete UX

| Dimension | Uber | Rapido | Google Maps |
|---|---|---|---|
| **Location Inputs on Web** | `Pickup location` + `Dropoff location` comboboxes + `Auto-fill my location` + `Clear value` + `Pickup now` / `Schedule ahead` | `Pickup location` + `Drop location` comboboxes + `Book Ride` CTA | `Starting point` + `Destination` + **`Reverse`** + **`Add destination`** (multi-stop) + `Leave now` / `Options` |
| **Autocomplete Verified?** | **Yes** — `POST /api/pudoLocationSearch` (`200 OK`); accessible ARIA `listbox "Menu"` with **8 options** (5 disambiguated landmarks + `Allow location access`, `Search in a different city`, `Search for <query>`) | Retry hit transient `ERR_INTERNET_DISCONNECTED` *(verify on phone)* | Pre-resolved full postal addresses + pin/along-route search (`Search along the route...`, `Gas`, `EV charging`, `Hotels`) |
| **City Default Observed** | IP-geolocated **`Varanasi, IN`** (+ `Change city`) | Neutral (no city shown; claims `400+ cities`) | Locale `<html lang="en-IN">` (`Map data ©2026 India`) |
| **Pin-Refinement Map** | Deferred to `m.uber.com` / native app | Deferred to native app | Interactive keyboard-accessible map canvas + `500 m` scale bar + Street View |

---

## 2. Route & Mode Comparison

| Mode / Capability | Uber (`www.uber.com/in/en/`) | Rapido (`www.rapido.bike/`) | Google Maps (`dir/...`) |
|---|---|---|---|
| **Bike / Two-Wheeler** | **Yes** (`Bike` — Singular deep-link `MOTO` → steers to app) | **Yes** (`Bike-Taxi` — flagship headline vertical) | **Yes** (**`Two-wheeler 12 min · 4.6 km`** — dedicated India routing mode!) |
| **Auto-Rickshaw** | *Not shown on desktop hero* (check `com.ubercab` on phone) | **Yes** (`Auto`) | *Check ride-share tab on phone* |
| **Cab / Car** | **Yes** (`Ride`, `Reserve` up to 90 days, `Intercity`, `Airport`) | **Yes** (`Cab`) | **Yes** (`Driving 16 min · 4.6 km` + alternate traffic corridors) |
| **Transit / Metro** | Not surfaced on landing | **`Metro Ticket`** (*"Rides to and from the metro"*) | **`Transit 22 min`** (native mode radio button) |
| **Walking / Cycling** | N/A | N/A | **`Walking 54 min`** · `Cycling not available` [disabled] |
| **Parcel / Adjacent** | **`Parcel`** (`m.uber.com/go/connect/pickup`) | **`Parcel`** (*"Quick, secure & insured"*), **`Travel and Stay`** | `Explore nearby`: `Restaurants`, `Hotels`, `Bars`, `Coffee` |

---

## 3. Fare, ETA & Trust / Safety UX Cues

| Dimension | Uber | Rapido | Google Maps |
|---|---|---|---|
| **Public Upfront Fare on Web?** | **No** (hands off to `m.uber.com/looking` → login) | **No** (funnels to app via AppsFlyer) | **No** cab fare shown in default `Best travel modes` view *(check Transit fare & Ride-share tab on phone)* |
| **ETA Display Observed** | *Behind booking flow* | *Behind booking flow* | Live comparative ETAs right in radio bar (`12 min` 2W, `16 min` drive, `22 min` transit, `54 min` walk) + distance (`4.6 km` / `5.3 km`) + traffic phrasing |
| **Tipping / Surge / Tolls / Taxes** | Journey stepper explicitly mentions **`Rate and tip`**; live surge/tolls/taxes pending phone check | Live surge/wait/coins/pass pending phone check | No surge/fees; check toll & fuel-efficient route badges on phone |
| **Trust & Safety UX Cues** | Step 3: *"Verify your driver's name, vehicle details and your destination, then enter the vehicle"* | Top nav + footer **`/Safety`** link; **`insured`** parcel copy; separated Terms for Bike-Taxi vs. Cabs/Auto | `Map data ©2026 India`; explicit disabled-mode labels (`not available`); keyboard pan a11y; minimal ad clutter |

---

## 4. Map Rendering, Architecture & Public Web Constraints

| Technical Layer | Uber | Rapido | Google Maps |
|---|---|---|---|
| **Frontend Stack** | **Fusion.js** (`/_static/client-main`, `client-vendor`, `client-runtime` + CloudFront **`web-plan`** for `m.uber.com`) | **Next.js App Router + Turbopack + Tailwind CSS** (RSC `?_rsc` prefetching!) | **Google Wiz UI + Closure** (`/maps/_/MapsWizUi`, `/maps/_/js/`, PWA manifest) |
| **Map SDK / Tile Signals on Initial Load** | No map canvas on `/in/en/` (hero collage); `cn-geo1.uber.com` (`11` tx) + `getMapHeroEnabledProducts` RPC | No map canvas on `/` (static hero SVGs/PNGs) | **Full live hybrid tile engine:** `mapcore` + **`mapcore_w3`** worker, `loadSv`/`loadSvVtl`, **`/maps/vt/stream`** (XHR vector tiles), **`/maps/vt/pb=`** (Roadmap tiles), `mt0.google.com`, `streetviewpixels-pa.googleapis.com` |
| **Preload / API Pattern** | RPC `POST /api/*` (`pudoLocationSearch`, `getExperiments`, `getProductSuggestions`, `bootstrap.json`) | `GET /api/marketing-config` + RSC prefetches (some duplicate prefetches) | **`<link rel="preload" as="fetch">` protobuf-in-URL** (`/maps/preview/directions?...&pb=...`) eliminating JS waterfall |
| **Analytics / Attribution** | **Tealium iQ**, **Microsoft Clarity**, Google Sign-In, Bing UET, Meta Pixel, **Singular** deep links | **AppsFlyer OneLink** (`m.rapido.cc` — note iOS footer link bug points to Play Store ID!), GA4, GTM, Meta, **LinkedIn Insight Tag** | Minimal background telemetry (`ogads-pa`, `play.google.com`) |
| **Bot Defense / Login Gates** | No WAF block; fare quotes behind `m.uber.com` / `auth.uber.com`; **Bike deep-links to app** | No WAF block; booking funnels to native app | No WAF block; **full directions/tiles anonymous** (`Sign in` only for Saved/Recents/Send-to-phone) |
| **Load Weight & Speed** | `124` tx (`23.6s` on `/in/en/`; `m.uber.com/go/home` timed out at `40s`) | **`71` tx** (`33.9s`, **`1` CSS file**, `0` failures) | **`403` tx** (`279` tile images, `77` XHR) in **`6.95s`!** |
| **Android Device (`10BE580N0B0009K`)** | **Installed:** `com.ubercab` | **Installed:** `com.rapido.passenger` | **Installed (system):** `com.google.android.apps.maps` |

---

## 5. Key Batch 4 Insights

1. **Google Maps is in a league of its own on web performance & openness:** Despite firing **`403` network requests** (279 map/icon tiles, 77 XHR), it loaded an interactive multi-modal route comparison in **`6.95s`** with zero login wall — driven by HTML-level `<link rel="preload">` protobuf RPCs (`pb=`) and streaming vector tiles (`/maps/vt/stream`).
2. **Ride-hailing apps intentionally keep their landing pages map-free:** Both Uber and Rapido avoid loading heavy WebGL/tile engines on the initial marketing/booking entry form, replacing them with lightweight location comboboxes and handing map/pin-refinement off to separate web bundles (`m.uber.com` CloudFront `web-plan`) or native mobile apps via attribution links (Singular / AppsFlyer).
3. **Two-wheeler parity across India:** Google Maps (`Two-wheeler`), Uber (`Bike` / `MOTO` deep-link), and Rapido (`Bike-Taxi`) all treat two-wheelers as a first-class Indian mobility mode — yet only **Rapido** surfaces **Auto** and **Metro Ticket** on its desktop hero, while **Uber** leads with **Reserve (90-day advance)** and **Airport/Intercity** positioning.
4. **All 3 Batch 4 apps are installed** on `10BE580N0B0009K` and ready for one controlled landmark-to-landmark fare & pin-refinement phone comparison.


========================================
FILE: bistro.md
========================================

# Bistro (by Blinkit) — Public Web Teardown (Batch 1: Food Delivery)

> **Scope & Safety:** Public web observation only via REA (`capture_browser_scenario` using Chromium 159 / Brave headless launcher). No Cloudflare/WAF bypass, no authentication, no proprietary APK decompilation. Observed client IP address has been redacted.

---

## 1. App Availability & Gates

- **Primary public web URL tested:** `https://bistro.blinkit.com/`
- **Observed response:** **Cloudflare WAF Block Page** (`4xx` on document/subresource; `2` total transactions: 1 `document`, 1 `script`).
  - Heading: `"access denied"` / `"sorry, you have been blocked!"`
  - Support contact: `security@blinkit.com` (prefilled `mailto:` with Cloudflare Ray ID and redacted client IP).
  - Footer **reuses Blinkit's shared error/SEO template** verbatim: `"#1 instant delivery service in India"` (`"Cities we currently serve: Agra, Ahmedabad, Bengaluru, Chandigarh, Chennai, Delhi, Faridabad, HR-NCR, Hyderabad, Jaipur, Jalandhar, Kanpur, Kolkata, Lucknow, Mathura, Meerut, Mohali, Mumbai, Panchkula, Pune, UP-NCR"`).
- **Web vs. Mobile availability (secondary public context):** Bistro is positioned as a **mobile-only rapid-kitchen app** ("Bistro: Food in minutes" on Google Play and Apple App Store) operated by Blinkit (Zomato/Eternal's quick-commerce arm).
- **Mobile app availability (directly observed via `adb`):**
  - `com.blinkit.bistro` — **installed** on connected device `10BE580N0B0009K` (physical USB, `I2304`, 1260×2800 @ 480 dpi).
- **Observed region / city default:** *Unobserved on web* due to Cloudflare block. Secondary public listings cite Gurugram, New Delhi, Noida, and Bengaluru (select dark-kitchen neighborhoods). Verify serviceability for current phone location during manual walkthrough.

---

## 2. Navigation & Information Architecture (IA) Map

- **Directly observed via REA:** *Blocked before app UI rendered* (only Cloudflare block template observed).
- **To be captured via manual phone walkthrough (`com.blinkit.bistro`):**
  - Entry screen: single-brand dark-kitchen storefront vs. multi-restaurant marketplace.
  - Core tabs / categories (e.g., Quick Bites, Meals/Thalis, Bowls, Beverages/Coffee, Desserts, Combos).
  - Search & dietary filter layout (Veg/Egg/Non-Veg, prep-time/calorie badges, customization limits).
  - Serviceability / out-of-zone empty state (important if current city is outside Bistro's dark-kitchen footprint).

---

## 3. End-to-End Core Flow

| Step | Observed Status | Notes |
|---|---|---|
| 1. Web Landing (`bistro.blinkit.com`) | **Blocked (Cloudflare `4xx` Access Denied)** | Shared Blinkit Cloudflare template returned in 621 ms (`duration_ms: 4810` incl. settle). |
| 2. Browse / Menu / Cart / Checkout | **Pending manual phone walkthrough** | Use installed `com.blinkit.bistro` on `10BE580N0B0009K`; stop before placing any order or payment. |

---

## 4. Pricing, Fees, & Trust / UX Cues

- **Directly observed via REA:** *None* (blocked on Cloudflare edge). Note that the shared Blinkit fallback footer reinforces the `"10 minutes (or less)"` instant-delivery trust promise even on `bistro.blinkit.com`.
- **Secondary public benchmark context (verify live on phone — not REA-observed):**
  - **Model:** In-house micro-kitchens embedded in/near Blinkit dark stores rather than third-party restaurant aggregation.
  - **Pricing & fees to verify on phone checkout:** Canteen/value item pricing, handling fee (Blinkit-style), delivery fee / free-delivery cart threshold, small-cart fee, surge/rain fee, packaging charge (or waived/included), GST rate, coupon/bundle promos, live ETA copy (single-kitchen dispatch).

---

## 5. Technical Observations (Public Web Capture Only)

- **CDN / WAF Layer (directly observed):**
  - Origin `https://bistro.blinkit.com` sits behind **Cloudflare** (explicit `"Cloudflare Ray ID"` in block template: `a7087f8a3ae1f563`).
  - Only **2 network transactions** completed (`1` `document`, `1` `script`; `1` `2xx`, `1` `4xx`; `1` console message).
  - Subdomain shares Blinkit's fallback HTML template/contentinfo footer (`security@blinkit.com`), indicating shared edge routing/WAF configuration under `blinkit.com`.
- **Frontend framework / bundler / API shapes / performance:** *Unobserved* due to Cloudflare block.

---

## 6. Evidence Log & Gaps

| Finding Area | REA Tool & Evidence ID |
|---|---|
| `https://bistro.blinkit.com/` Cloudflare block | `capture_browser_scenario` (`ev_629dcb85ed1a9be789446bf950bac4e3dd63d62c8dd255e02f36a8ac6e47991c`), summary `ev_16198b7f183b8e0a0dd731ec3c84ac9bcdcf7bb300bcf3b8f16a0ffad3a0ff11` |
| Installed Android package | `list_adb_packages` (`ev_ffb762e99d54b114dfa941a07de2ca11f5c48a4c83a8da0bda560894fa0ad160`) → `com.blinkit.bistro` |

### Gaps for Manual Phone Walkthrough (`com.blinkit.bistro`)
1. Check whether the current city/locality is serviceable or displays a dark-kitchen waitlist/unserviceable empty state.
2. Capture home feed IA (single-kitchen category grid vs. restaurant cards), search, dietary tags, and dish cards.
3. Capture cart / checkout bill screen (stop before payment): item price, packaging, handling fee, delivery fee, GST, small-cart fee, surge fee, coupons, ETA wording.
4. Note cross-navigation or shared login/identity cues with Blinkit/Zomato.


========================================
FILE: blinkit.md
========================================

# Blinkit — Public Web Teardown (Batch 2: Quick Commerce)

> **Scope & Safety:** Public web observation only via REA (`capture_browser_scenario` using Chromium 159 / Brave headless launcher). Encountered a Cloudflare anti-bot challenge — **stopped immediately** without attempting to solve, wait out, or bypass it. Observed client IP address has been redacted. No authentication, no order placement, no proprietary APK decompilation.

---

## 1. App Availability & Gates

- **Primary public web URL tested:** `https://blinkit.com/`
- **Observed response:** **Cloudflare Anti-Bot Challenge Gate** (`4xx` on document, `15` total transactions incl. `challenges.cloudflare.com` and `brunhild.challenges.cloudflare.com`).
  - Heading/copy: `"access denied"` / `"sorry, you have been blocked!"` → `"please complete the challenge below:"`
  - Cloudflare Ray ID: `a708875f8a2924b2` (client IP **redacted**).
  - Footer rendered SEO/brand fallback copy: `"#1 instant delivery service in India"` / `"Shop on the go and get anything delivered in 10 minutes (or less)."`
- **Cross-property observation:** Shares the **exact same Cloudflare fallback HTML template & city footer** seen on `bistro.blinkit.com` (Batch 1), differing only in policy action (`blinkit.com` serves an interactive Cloudflare challenge, whereas `bistro.blinkit.com` served a hard `access denied` block with `mailto:security@blinkit.com`).
- **Observed region / city default:** *Unobserved* (blocked before app hydration). Fallback footer lists 21 cities: Agra, Ahmedabad, Bengaluru, Chandigarh, Chennai, Delhi, Faridabad, HR-NCR, Hyderabad, Jaipur, Jalandhar, Kanpur, Kolkata, Lucknow, Mathura, Meerut, Mohali, Mumbai, Panchkula, Pune, UP-NCR.
- **Mobile app availability (directly observed via `adb`):**
  - `com.grofers.customerapp` (Blinkit — retains original Grofers package ID) — **installed** on connected device `10BE580N0B0009K` (physical USB, `I2304`, 1260×2800 @ 480 dpi).

---

## 2. Navigation & Information Architecture (IA) Map

- **Directly observed via REA:** *Blocked before app UI rendered* (only Cloudflare challenge page + SEO footer observed).
- **To be captured via manual phone walkthrough (`com.grofers.customerapp`):**
  - Entry screen & address/ETA header (`X mins`).
  - Top horizontal category tabs (All, Electronics, Beauty, Decor, Kids, Pharmacy/Fresh, Print Store, etc.).
  - Core bottom navigation tabs (Home, Order Again / Categories, Print / Bistro cross-link if present, Profile/Cart bar).
  - Home discovery layout: Bestsellers, Shop by Category grid, seasonal/occasion rails.
  - Search & filter layout (voice search, brand/pack-size/price/discount filters, out-of-stock substitutes).

---

## 3. End-to-End Core Flow

| Step | Observed Status | Notes |
|---|---|---|
| 1. Web Landing (`blinkit.com`) | **Blocked (Cloudflare Challenge Gate)** | `challenges.cloudflare.com` Turnstile/managed challenge served (`duration_ms: 5269`). Stopped per anti-CAPTCHA guardrail. |
| 2. Search / PDP / Cart / Checkout | **Pending manual phone walkthrough** | Use installed `com.grofers.customerapp` on `10BE580N0B0009K`; stop before placing any order or payment. |

---

## 4. Pricing, Fees, & Trust / UX Cues

- **Directly observed via REA (fallback footer only):**
  - **Speed promise:** `"delivered in 10 minutes (or less)"`, `"#1 instant delivery service in India"`.
  - **Catalog breadth cue:** Groceries, fresh fruits & veggies, cakes & bakery, meats & seafood, cosmetics, mobiles & accessories, electronics, baby care, pet food, diapers, organic & gourmet.
- **Secondary public benchmark context (verify live on phone — not REA-observed):**
  - **Handling / platform fee:** Typically reported around ₹4–₹20+ per order (varies by city/time/volume).
  - **Delivery fee:** Often free above dynamic cart threshold; standard fee reported around ₹30 below threshold.
  - **Small-cart fee:** Reported around ₹20–₹25 on very small baskets (e.g., under ₹199).
  - **Surge / rain / peak demand fee:** Dynamic surcharge during heavy rain, festivals, or rider shortages.
  - **Check on phone:** High-demand/rain fee wording, free-delivery progress bar, cash handling fee (if COD), bag/packaging fee, donation/tip opt-in/out, MRP vs. selling price strikethroughs, and whether Blinkit displays a live ETA/distance disclaimer.

---

## 5. Technical Observations (Public Web Capture Only)

- **CDN / WAF Layer (directly observed):**
  - Protected by **Cloudflare** managed challenge/Turnstile.
  - Network breakdown (`15` transactions total, `3` unfinished at 5.3s):
    - `https://blinkit.com` (`6` tx)
    - `https://challenges.cloudflare.com` (`8` tx)
    - `https://brunhild.challenges.cloudflare.com` (`1` tx)
  - Resource types: `7` script, `3` document, `2` fetch, `2` xhr, `1` image (`9` `2xx`, `1` `3xx`, `2` `4xx`, `3` unknown).
  - Console noise: **`76` console events** emitted during the Cloudflare challenge page load.
- **Frontend framework / bundler / API shapes / performance:** *Unobserved* due to Cloudflare challenge gate.

---

## 6. Evidence Log & Gaps

| Finding Area | REA Tool & Evidence ID |
|---|---|
| `https://blinkit.com/` Cloudflare challenge gate | `capture_browser_scenario` (`ev_1ee886c80e358e96df33fef88f33a92835c8687f516e9941fa491da1e15a5121`), summary `ev_8c0c5221f87430441025eebc12be577a702d91c3024e67934116958ff6236407` |
| Installed Android package | `list_adb_packages` (`ev_ffb762e99d54b114dfa941a07de2ca11f5c48a4c83a8da0bda560894fa0ad160`) → `com.grofers.customerapp` |

### Gaps for Manual Phone Walkthrough (`com.grofers.customerapp`)
*(Tracked in [phone-walkthrough-checklist.md](file:///home/sanat/.gemini/antigravity/scratch/rea-teardowns/phone-walkthrough-checklist.md))*
1. Entry screen, top category vertical switcher, and ETA header copy (with personal address cropped/redacted).
2. Search results & PDP (pack-size variants, MRP vs. Blinkit price, delivery ETA, "frequently bought together", return/replacement policy).
3. Checkout bill breakdown (stop before payment): small-cart test (< ₹199) AND standard basket (≥ ₹199) to compare Handling Fee, Delivery Fee, Small Cart Fee, Surge/Rain Fee, Tips, and Cash/Bag charges.
4. Empty/out-of-stock/unserviceable or Print Store/Bistro cross-link cues if surfaced.


========================================
FILE: google-maps.md
========================================

# Google Maps — Public Web Teardown (Batch 4: Mobility & Maps)

> **Scope & Safety:** Public web observation only via REA (`capture_browser_scenario` using Chromium 159 / Brave headless launcher). Route preview tested solely between two generic public landmarks (`India Gate, New Delhi` → `New Delhi Railway Station`). Exact latitude/longitude coordinates, API keys, and signatures are **omitted/redacted**. No login, no GPS/home/work addresses, no booking, no proprietary APK decompilation.

---

## 1. App Availability & Gates

- **Primary public web URL tested:** `https://www.google.com/maps/dir/India+Gate,+New+Delhi/New+Delhi+Railway+Station`
- **Observed status:** **`200 OK`**, complete interactive map + multi-modal directions rendered publicly in **`6.95 seconds`** (`403` tx, `0` bot/WAF blocks, **no login required**).
- **Login gates:** Full route planning, map exploration, layers, Street View entry, and mode comparisons work anonymously. `Sign in` (`accounts.google.com`) is only needed for Saved places, Recents, timeline, and `"Send directions to your phone"` handoff.
- **Observed region / locale:** `<html lang="en-IN">` (India region; `"Map data ©2026 · India"`).
- **Mobile app availability (directly observed via `adb`):**
  - `com.google.android.apps.maps` — **installed** (system package) on connected device `10BE580N0B0009K` (physical USB, `I2304`, 1260×2800 @ 480 dpi).

---

## 2. Navigation & Information Architecture (IA) Map

### Side Rail (Compact Persistent Controls)
- `Menu`, `Saved`, `Recents`, active route shortcut (`New Delhi 16 min`), `2 places New Delhi & Delhi`, `Get app`.

### Directions Panel (Left Drawer, Collapsible)
1. **Travel Mode Radio Group (`7` options):**
   - `Best travel modes` *(selected default)*
   - **`Driving`** (`16 min`)
   - **`Two-wheeler`** (`12 min` — India-specific mode!)
   - **`Transit`** (`22 min`)
   - **`Walking`** (`54 min`)
   - `Cycling not available` *(disabled)*
   - `Flights not available` *(disabled)*
2. **Origin / Destination Controls:**
   - Starting point combobox (`India Gate, Kartavya Path, New Delhi 110001`) + `Search`
   - Destination combobox (`New Delhi, Bhavbhuti Marg, Kamla Market, Ajmeri Gate, New Delhi 110055`) + `Search`
   - **`Reverse starting point and destination`** button
   - **`Add destination`** (multi-stop routing)
3. **Along-Route Stop Search Region:**
   - `Search along the route...`, quick chips: `Gas`, **`EV charging`**, `Hotels`, `Next page`.
4. **Departure & Sharing Controls:**
   - `Leave now`, `Options`, `Send directions to your phone`, `Copy link`.
5. **Ranked Route Cards:**
   - **`Two-wheeler · 12 min · 4.6 km`** via Copernicus Marg & Maharaja Ranjeet Singh Marg — *"Fastest route, despite the usual traffic"* (`Details`, `Preview`).
   - **`Two-wheeler · 13 min · 5.3 km`** via Copernicus Marg & Pandit Deendayal Upadhyay Marg — *"Heavy traffic, as usual"*.
   - **`Driving · 16 min · 4.6 km`** via Copernicus Marg & Maharaja Ranjeet Singh Marg — *"Fastest route, despite the usual traffic"*.
6. **Destination Discovery Strip (`"Explore nearby New Delhi"`):**
   - Chips: `Restaurants`, `Hotels`, `Bars`, `Coffee`, `More`.

### Map Canvas & Overlay Controls
- Accessible map surface: `application "Map · Use arrow keys to pan the map. · Get details about a place by pressing its corresponding number key."`
- Bottom-right controls: `Show Your Location`, `Zoom in`, `Zoom out`, `Browse Street View images`, `Street View`, `Layers`, `500 m` scale bar, legal footer (`India`, `Terms`, `Privacy`, `Send Product Feedback`).
- Cross-device prompt: *"New! Continue your trip, tap the notification on your phone to get directions"* + `Dismiss`.

---

## 3. End-to-End Core Flow (Public Web Observed)

| Step | Action / State | Observed Behavior |
|---|---|---|
| 1. Route Entry | `GET /maps/dir/India+Gate,+New+Delhi/New+Delhi+Railway+Station` | Preloads directions protobuf RPC in `<head>` before JS executes. |
| 2. Interactive Map & Modes | Settle `5s` | Renders `279` tile/image requests + 7-mode selector (`Two-wheeler 12 min`, `Driving 16 min`, `Transit 22 min`, `Walking 54 min`). |
| 3. Alternative Routes | Side panel | Ranks fastest vs. heavy-traffic alternate corridors with distance + traffic label (`Details` / `Preview`). |
| 4. Turn-by-turn / Voice / Live Ride Handoff | *Pending phone walkthrough* | Desktop web offers `Preview` & `Send directions to your phone`; live GPS navigation + India-specific **Cab/Ride-share tab** (Uber/Rapido cross-estimates if surfaced) checked on `com.google.android.apps.maps`. |

---

## 4. Pricing, Fees, & Trust / UX Cues

- **Transit / Ride-hailing / Toll Pricing:**
  - *Not displayed* in the default `"Best travel modes"` desktop summary card for this route (no toll-road tag shown on this urban 4.6 km route). Check **Transit fare** + **Ride-hailing partner tab** + **toll-road estimate** during phone walkthrough.
- **Trust & Utility Cues (directly observed):**
  - Traffic condition phrasing: *"Fastest route, despite the usual traffic"* vs. *"Heavy traffic, as usual"*.
  - Disabled-mode transparency: `Cycling not available` / `Flights not available` explicitly labeled rather than hidden.
  - Scale bar (`500 m`), regional copyright (`Map data ©2026 India`), keyboard pan accessibility instructions.
  - **No surge pricing, platform fees, or ads** cluttering the primary route comparison cards (`1` minor `ogads-pa.clients6.google.com` & `tpc.googlesyndication.com` call in background).

---

## 5. Technical Observations (Public Web Capture Only)

- **Architecture & Framework:** **Google Wiz UI + Closure-style modular JS** (`/maps/_/MapsWizUi`, `/maps/_/js/k=maps.m.en...`, `/maps/_/ss/...`) with PWA manifest (`/maps/preview/pwa`).
- **Preloaded Directions RPC (Zero-waterfall optimization):**
  - `<link rel="preload" as="fetch" href="/maps/preview/directions?authuser=0&hl=en&gl=in&pb=...&sig=...">` initiates directions fetching *directly from HTML parsing* using Google's compact **`pb=` protobuf-in-query** encoding *(signature & coordinates redacted)*.
- **Map Rendering & Tile Architecture:**
  - Explicit modular engine bundles: **`mapcore`**, **`mapcore_w3`** (worker/3D-WebGL rendering stack), **`loadSv`** (Street View), **`loadSvVtl`** (Street View Vector Tiles).
  - **Hybrid tile pipeline:**
    - `GET /maps/vt/pb=...` — Roadmap tile pyramid (`z/x/y` + experiment flags, `en`/`in` localized labels)
    - `XHR /maps/vt/stream` — Streaming vector tiles (`3` XHR streams observed in initial window)
    - `GET /maps/vt/icon` — Vector/POI icon sprites (`13` requests observed in first 100 tx)
    - `mt0.google.com` (`13` tx), `maps.gstatic.com` (`12` tx), `streetviewpixels-pa.googleapis.com` (`1` tx).
- **Indic Typography Readiness:** Inline CSS custom property `--noto-ff` configures **8 Noto Sans Indic UI fonts** (Devanagari, Bengali, Telugu, Tamil, Gujarati, Kannada, Malayalam, Gurmukhi).
- **Performance Notes:** **`403` network transactions** (`279` images/tiles, `77` XHR, `21` scripts, `10` stylesheets, `4` fonts, `3` fetch) yet completed in just **`6.95 seconds`** — dramatically faster than every marketplace/commerce web app in Batches 1–3 despite 2.5× more HTTP requests! (`396` `2xx`, `1` failed, `6` unknown).

---

## 6. Evidence Log & Gaps

| Finding Area | REA Tool & Evidence ID |
|---|---|
| Directions UI, 7 modes, 403 tx | `capture_browser_scenario` (`ev_257e86d3be102099bbe4869bceaad2a40190aaae3d0f4fb8eb6514159302b6f2`) |
| Preloaded `pb=` RPC, `mapcore_w3`, Indic fonts | `inspect_analysis_view` (`ev_c93e7142f0f3d9ca9e7a3504913813cea672291534c92f6da7f1a3950e5362dd`) |
| Installed Android system package | `list_adb_packages` (`scope: "system"`) → `com.google.android.apps.maps` |

### Gaps for Manual Phone Walkthrough (`com.google.android.apps.maps`)
*(Tracked in [phone-walkthrough-checklist.md](file:///home/sanat/.gemini/antigravity/scratch/rea-teardowns/phone-walkthrough-checklist.md))*
1. Route preview for the same two generic public landmarks on mobile — check **Transit fare**, **Cab/Ride-share tab** (partner pricing/ETAs if surfaced), and **toll / fuel-efficient route badges**.
2. Inspect **two-wheeler mode UI** (flyover/narrow-lane cues, landmark-guided navigation preview).
3. Inspect **Layers sheet** (Traffic, Satellite, Public Transport, Air Quality/AQI, Street View) and **turn-by-turn Preview screen** (stop before starting live GPS navigation).


========================================
FILE: phone-walkthrough-checklist.md
========================================

# Running Phone Walkthrough Checklist (`10BE580N0B0009K`)

> **Purpose:** Consolidate every mobile-only screen, WAF/login-gated flow, and live cart/bill breakdown gap across all batches so we can capture everything cleanly via `capture_adb_screen` in **one pass after Batch 4**.
>
> **Redaction rule:** Crop, blur, or omit **personal name, saved address/flat number, phone number, email, order history IDs, and payment instrument digits** before writing findings into Markdown. **Always stop before placing any order, payment, or real booking.**

---

## Batch 1 — Food Delivery (All 4 Installed)

### 1. Swiggy (`in.swiggy.android`)
- **Why needed:** Public web allowed `/restaurants` and `/search` (`200 OK`), but `/dapi/menu/pl` and `/dapi/restaurants/list/update` returned `403` under AWS WAF.
- **Screens to capture:**
  - [ ] Home entry screen (location header cropped/redacted, bottom tabs, **Bolt** rapid-delivery tab/rail if present).
  - [ ] Restaurant menu page (categories, Veg/Non-Veg toggle, Bestseller tags, item prices, customization modal).
  - [ ] Search + filter chips (Sort, Rating 4.0+, Fast Delivery, Offers, Pure Veg).
  - [ ] Cart & **"Bill Details"** screen (stop before payment): Item Total, Delivery Fee, Platform Fee, GST & Restaurant Charges, Packaging Charge, Coupon applied, Swiggy One benefit, Tip selector, Rain/Surge notice.

### 2. Zomato (`com.application.zomato` · bonus: `com.application.zomato.district`)
- **Why needed:** `www.zomato.com` and `/varanasi/delivery` returned `net::ERR_HTTP2_PROTOCOL_ERROR`; consumer ordering is mobile-first/app-only.
- **Screens to capture:**
  - [ ] Home entry screen (tabs: Delivery / Dining / District / Quick if present, **Veg Mode** toggle, city/address cropped).
  - [ ] Search + filter bar + restaurant card density (ETA, rating, offers).
  - [ ] Restaurant menu page (prices, strikethroughs, customization sheet).
  - [ ] Cart & **"Bill Details"** screen (stop before payment): Item Total, Delivery Fee, Platform Fee, Packaging Charge, GST, Small-Cart/Long-Distance Fee, Rain/Surge Fee, Zomato Gold upsell & exclusions, Coupon UX, ETA wording.

### 3. Bistro by Blinkit (`com.blinkit.bistro`)
- **Why needed:** `bistro.blinkit.com` returned a Cloudflare `4xx` block page; mobile-only rapid-kitchen app.
- **Screens to capture:**
  - [ ] Serviceability gate (either live storefront OR out-of-zone waitlist/empty state).
  - [ ] Home feed IA (single-kitchen category grid, prep-time/calorie cues, combo cards).
  - [ ] Item detail / customization sheet (if serviceable).
  - [ ] Cart & **"Bill Details"** screen (stop before payment): Item prices, Handling Fee, Delivery Fee, Packaging Fee, GST, Small-Cart Fee, Surge Fee, ETA wording (`X mins`).
  - [ ] Any shared login / Blinkit / Zomato identity or cross-promo cues (redact phone/email).

### 4. Toing by Swiggy (`in.swiggy.android.toing`)
- **Why needed:** `www.toingit.com` is a static Webflow download page; mobile-only ordering.
- **Screens to capture:**
  - [ ] Serviceability / city availability screen & home discovery layout.
  - [ ] Same-dish / same-restaurant **price parity check vs. Swiggy** (testing `"Offline Prices"` claim).
  - [ ] Cart & **"Bill Details"** for basket **< ₹99** (check delivery + small-cart fee).
  - [ ] Cart & **"Bill Details"** for basket **≥ ₹99** (verify `"Free Delivery > ₹99"`, platform fee, packaging charge, GST, surge fee, ETA wording, coupons).
  - [ ] Check whether Swiggy SSO / One membership carries over (redact personal info).

---

## Batch 2 — Quick Commerce (Both Installed)

### 5. Blinkit (`com.grofers.customerapp`)
- **Why needed:** `blinkit.com` returned a Cloudflare Turnstile anti-bot challenge (`challenges.cloudflare.com`).
- **Screens to capture:**
  - [ ] Home entry screen (ETA header, top vertical tabs: All / Electronics / Beauty / Pharmacy / Print Store / Bistro link if any; redact address).
  - [ ] Search results & PDP (pack-size variants, MRP vs. selling price, discount badge, replacement/return cue).
  - [ ] Cart & **"Bill Details"** for basket **< ₹199** (capture Small-Cart Fee, Delivery Fee, Handling Fee, Surge/Rain Fee, Bag Fee, Donation/Tip defaults).
  - [ ] Cart & **"Bill Details"** for basket **≥ ₹199** (verify free-delivery threshold & remaining fees; stop before payment).
  - [ ] Out-of-stock / substitute or COD fee disclosure (if shown).

### 6. Zepto (`com.zeptoconsumerapp`)
- **Why needed:** `www.zeptonow.com` returned an `HTTP 202` AWS WAF JS challenge (`ap-south-1.token.awswaf.com`).
- **Screens to capture:**
  - [ ] Home entry screen (ETA header, vertical switcher: Zepto / Zepto Cafe / Super Saver; redact address).
  - [ ] Search results & PDP (pack sizes, MRP vs. selling price, **Free Cash** eligibility tags, compare 2 identical staples vs. Blinkit).
  - [ ] Cart & **"Bill Details"** for basket **< ₹99** (check delivery/small-cart/handling fees).
  - [ ] Cart & **"Bill Details"** for basket **≥ ₹99** and **≥ ₹199** (verify whether handling, delivery, rain/surge, or processing fees show ₹0 vs. charged; check Zepto Pass & Free Cash toggle rules; stop before payment).

---

## Batch 3 — Pharmacy & Health

### 7. Tata 1mg *(Not installed on `10BE580N0B0009K` — web walkthrough or optional install)*
- **Why needed:** Public web already covered homepage, search autocomplete, Augmentin 625 vs. Novaclav 625 substitute card, empty Rx upload UI, `/labs/` catalog, teleconsult landing, and empty `/cart`.
- **Remaining gaps (can check in regular browser or install app if mobile parity desired):**
  - [ ] Populated **Pharmacy cart (`/cart`)** bill breakdown (stop before payment/login): non-Care Plan free-delivery threshold, delivery fee, handling/packaging/platform fee, Care Plan (`₹165/3 mo`) toggle effect.
  - [ ] Populated **Lab Tests cart (`/labs/cart`)** (stop before booking/login): home sample collection fee, time slot picker, fasting/prep notice, confirmation of strict cart separation from Pharmacy.
  - [ ] Login gate triggered after clicking `"Continue"` on Rx flow or Checkout (**do NOT upload any real prescription or health document**).

### 8. Apollo 24/7 (`com.apollo.patientapp` — Installed)
- **Why needed:** `apollo247.com` timed out at `40s` `load`, `/circle-landing` stayed on a spinner, and search cards on `apollopharmacy.in` required selecting a delivery address first.
- **Screens to capture on `10BE580N0B0009K` (redact name, phone, address, health records!):**
  - [ ] Home entry screen & vertical switcher (Buy Medicines / Lab Tests / Consult / Records / Circle).
  - [ ] Search `"Augmentin 625"` → product card, **Rx required label**, **`Express` ETA badge**, and whether a **generic/substitute savings card** is shown (head-to-head vs. Tata 1mg).
  - [ ] **Cart architecture check:** unified vs. separate carts for Pharmacy vs. Lab Tests.
  - [ ] **Pharmacy cart bill breakdown** (stop before payment): delivery threshold, Express surcharge, handling/packaging/platform fees, Circle discount, coupon UX.
  - [ ] **Lab Tests slot selection & bill breakdown** (stop before booking): home collection fee, earliest slot window.
  - [ ] **Apollo Circle Membership** pricing & perks screen.
  - [ ] Empty prescription upload screen only (**do NOT open, upload, or transcribe real prescriptions**).

---

## Batch 4 — Mobility & Maps (All 3 Installed)

> **Landmark rule:** Use two **generic public landmarks** (e.g., *India Gate → New Delhi Railway Station*, or two public landmarks in the active city). **Never capture personal GPS home/work pins, name, phone number, emails, or trip history.** Stop strictly **before** confirming any ride, booking, or starting live navigation.

### 9. Uber (`com.ubercab` — Installed)
- **Why needed:** `m.uber.com/looking` redirected to `/go/home` and timed out at `40s`; fare comparison, Auto/Bike availability, surge/toll disclosures, and pin-refinement map live behind login/app.
- **Screens to capture on `10BE580N0B0009K`:**
  - [ ] Home entry screen (shortcuts: Ride, Reserve, Intercity, Parcel, Rentals/Metro if present; redact saved places).
  - [ ] Pickup/Drop autocomplete + **pin-refinement map** (driver ETA markers, pickup spot snap guidance).
  - [ ] **Mode & Fare Preview screen (stop before booking!):** Bike / Auto / Uber Go / Sedan / Premier / XL fares, ETAs, surge warning, toll/airport fee notice, payment switcher (Cash/UPI/Uber Cash), Uber One if shown.
  - [ ] Safety toolkit sheet (PIN verification, SOS shield, Share trip) & cancellation/wait-fee info.

### 10. Rapido (`com.rapido.passenger` — Installed)
- **Why needed:** Desktop web funnels booking to mobile app; retry autocomplete hit transient network error.
- **Screens to capture on `10BE580N0B0009K`:**
  - [ ] Home entry screen (Bike-Taxi, Auto, Cab, Parcel, Metro Ticket, Travel & Stay; redact saved places).
  - [ ] Pickup/Drop autocomplete + **pin-refinement map** (nearby captain markers).
  - [ ] **Mode & Fare Preview screen (stop before booking!):** Bike-Taxi vs. Auto vs. Cab fares (same landmarks as Uber!), ETA, surge/rain banner, Rapido Coins / Power Pass / tip selector.
  - [ ] Safety sheet (helmet cue, PIN, SOS, Share ride) & fare breakdown/cancellation policy.

### 11. Google Maps (`com.google.android.apps.maps` — System App Installed)
- **Why needed:** Web captured full directions & vector tile architecture; mobile adds live navigation preview, transit fare, ride-hailing partner tab, and India-specific two-wheeler cues.
- **Screens to capture on `10BE580N0B0009K`:**
  - [ ] Same two public landmarks → mobile mode tabs (`Driving`, `Two-wheeler`, `Transit`, `Walking`, **`Ride-share / Cab`** partner tab if shown).
  - [ ] **Transit fare** + alternate routes + toll / fuel-efficient badges.
  - [ ] **Two-wheeler route details** (flyover / narrow-lane guidance cues).
  - [ ] **Layers sheet** (Traffic, Satellite, Public Transport, Air Quality/AQI, Street View).


========================================
FILE: rapido.md
========================================

# Rapido — Public Web Teardown (Batch 4: Mobility & Maps)

> **Scope & Safety:** Public web observation only via REA (`capture_browser_scenario` using Chromium 159 / Brave headless launcher). No login, no GPS/home/work addresses, no ride confirmation/booking, no bot-check bypass, no proprietary APK decompilation.

---

## 1. App Availability & Gates

- **Primary public web URL tested:** `https://www.rapido.bike/` (`200 OK`, complete capture, **`71` tx**, `33.9s`, **0 failed requests**, **no WAF/bot block**).
- **Web vs. Mobile availability:** Marketing storefront + interactive pickup/drop combobox widget (`Book Ride`). Full live ride booking, driver matching, and fare confirmation funnel to mobile apps via AppsFlyer OneLink (`m.rapido.cc` / `rapido.onelink.me`).
- **Minor web link defect observed:** Footer `"Rapido customer ios app"` link passes an Android Play Store deep-link parameter (`af_dp=https://play.google.com/store/apps/details?id=com.rapido.passenger`) instead of an iOS App Store URL.
- **Retry note:** A second launch to test pickup autocomplete hit a transient `net::ERR_INTERNET_DISCONNECTED` before document load; autocomplete/fare check queued for phone walkthrough on `com.rapido.passenger`.
- **Observed region / city default:** Neutral (no city hardcoded or IP-geolocated on the landing page; claims `"Present across 400+ cities and counting"`).
- **Mobile app availability (directly observed via `adb`):**
  - `com.rapido.passenger` — **installed** on connected device `10BE580N0B0009K` (physical USB, `I2304`, 1260×2800 @ 480 dpi).

---

## 2. Navigation & Information Architecture (IA) Map

### Persistent Header
- Logo: `Rapido` (`/`)
- Primary nav (`Main`): `Home` (`/`), `About Us` (`/About`), `Safety` (`/Safety`), `Careers` (`/Careers`), `Blog` (`/Blog?page=1`), `Press` (`/Press`), `Contact Us` (`/Contact`)
- Right CTA: **`Download App`** button.

### Hero Booking Widget (`"India's #1 Ride-hailing App"`)
- Tagline: `"Quick, Affordable rides at your doorstep"`
- **`Pickup location`** combobox (`revampIconFrom.svg`)
- **`Drop location`** combobox (`revampIconTo.svg`)
- Primary CTA: **`Book Ride`** button.

### Service Grid (`"Our Services"` — 6 India Mobility Verticals)
| Service | Tagline Observed |
|---|---|
| **Bike-Taxi** | *"Beat traffic, ride quicker"* |
| **Auto** | *"Everyday autos, made easy"* |
| **Cab** | *"Comfort for every journey"* |
| **Parcel** | *"Quick, secure & insured deliveries"* |
| **Travel and Stay** | *"One app, entire journey"* |
| **Metro Ticket** | *"Rides to and from the metro"* |

### Value Pillars & Dual-Sided App Funnel
- **What we offer:** `Quick Pickup` · `Best Fares` · `Never Too Far` (400+ cities)
- **Supply-side acquisition:** `"Earn with Rapido — Become a Rapido Captain"` → `Start Earning` (`Rapido Captain: Drive & Earn` via `rapido.onelink.me`)
- **Footer legal split:** Explicitly separates `Customer Terms - Bike Taxi` vs. `Customer Terms - Cabs and Auto` (and matching `Captain Terms`).

---

## 3. End-to-End Core Flow

| Step | Route / Action | Observed Status |
|---|---|---|
| 1. Landing (`www.rapido.bike/`) | `GET /` | **`200 OK`** (`71` tx). Displays Pickup/Drop comboboxes, 6 services, Captain funnel. |
| 2. Pickup Autocomplete | Fill `"India Gate, New Delhi"` | *Unobserved on web* (transient `ERR_INTERNET_DISCONNECTED` on retry). |
| 3. Mode / Fare Preview / Booking | Mobile app (`com.rapido.passenger`) | **Pending manual phone walkthrough** using generic public landmarks; stop strictly before confirming any ride. |

---

## 4. Pricing, Fees, & Trust / UX Cues

- **Directly observed on web:**
  - **Value positioning:** `"Quick, Affordable rides at your doorstep"`, `"Best Fares — Affordable prices designed for everyday rides"`.
  - **Parcel trust cue:** `"Quick, secure & insured deliveries"`.
  - **Dedicated Safety navigation:** `/Safety` linked in both top header and footer.
  - **No upfront fare numbers** displayed on the public landing page.
- **Pending phone verification (`com.rapido.passenger`):** Bike-Taxi vs. Auto vs. Cab fare comparison, base/distance/surge/wait-time charges, Rapido Coins / Power Pass / coupon banners, parcel insurance details, Metro Ticket integration, helmet/PIN safety prompts, Captain tip options, and cancellation fee disclosure.

---

## 5. Technical Observations (Public Web Capture Only)

- **Architecture & Bundler:** **Next.js App Router + Turbopack + Tailwind CSS** (`bg-background`, `data-precedence="next"`, `turbopack-3-ry682tkyiqk.js`, single compiled CSS bundle `43xwhm3ewlb4w.css`, `theme-color: #f9c935`).
- **React Server Components (RSC) Prefetching:** Actively prefetched `?_rsc` payloads for `/`, `/About`, `/Safety`, `/Careers`, `/Blog?page=1`, `/Press`, `/Contact` (prefetching routes twice on initial load — slight duplicate RSC noise!).
- **Public API Observed:** `GET https://www.rapido.bike/api/marketing-config` (`200 OK`).
- **No Map SDK on Landing Page:** Uses static hero imagery (`banner_image_new.png`, `revampIconFrom.svg`, `revampIconTo.svg`) rather than embedding a map canvas.
- **Analytics, Attribution & Pixels:**
  - **AppsFlyer OneLink** (`m.rapido.cc`, `rapido.onelink.me`) for web-to-app attribution (`af_xp=qr`, `is_retargeting=true`).
  - **GTM** (`GTM-T7XSWFH`), **GA4** (`G-K6N92JJQ02`), Google Ads (`AW-597165744`), **Meta Pixel** (`857628661017736`), **LinkedIn Insight Tag** (`snap.licdn.com`, `px.ads.linkedin.com`).
- **Fonts & Assets:** Preloaded self-hosted Next.js WOFF2 fonts (`/_next/static/media/*.woff2`), all service images served directly from `www.rapido.bike/images/` (no separate image transformation CDN observed).
- **Performance Notes:** Lightest non-static site in the study — **`71` tx** (`23` fetch incl. RSC prefetches, `21` scripts, `21` images, **`1` stylesheet**), `0` failed requests, `0` WAF challenges.

---

## 6. Evidence Log & Gaps

| Finding Area | REA Tool & Evidence ID |
|---|---|
| `https://www.rapido.bike/` IA, 71 tx, Turbopack/RSC | `capture_browser_scenario` (`ev_4a86e0be80ae7ac0bce2c0d62cc74bb870b321d7375b1d253d5f9b621fab6fc6`), DOM slice `ev_14a8ba3bbafeeb057f7d9bc8e333b8e5bbae6fb211434d685b41bf946ce1b13d` |
| Retry autocomplete error | `capture_browser_scenario` (`execution_failure` — transient `net::ERR_INTERNET_DISCONNECTED` before document load) |
| Installed Android package | `list_adb_packages` (`ev_ffb762e99d54b114dfa941a07de2ca11f5c48a4c83a8da0bda560894fa0ad160`) → `com.rapido.passenger` |

### Gaps for Manual Phone Walkthrough (`com.rapido.passenger`)
*(Tracked in [phone-walkthrough-checklist.md](file:///home/sanat/.gemini/antigravity/scratch/rea-teardowns/phone-walkthrough-checklist.md))*
1. Enter two **generic public landmarks** (matching Uber walkthrough!) — capture pickup pin-refinement map & live nearby captains markers.
2. **Mode & Fare Preview screen (stop strictly before booking!):** Bike-Taxi vs. Auto vs. Cab (Economy/Premium) fares, ETAs, surge/rain banner, Rapido Coins/Pass, Metro Ticket entry, Parcel card.
3. Safety toolkit cues (PIN, helmet cue, SOS, Share Ride) & fee breakdown/cancellation policy sheet.


========================================
FILE: swiggy.md
========================================

# Swiggy — Public Web Teardown (Batch 1: Food Delivery)

> **Scope & Safety:** Public web observation only via REA (`capture_browser_scenario` using Chromium 159 / Brave headless launcher). No authentication, no checkout/order placement, no proprietary APK decompilation, and no WAF/bot-check bypass attempted.

---

## 1. App Availability & Gates

- **Primary public web URL observed:** `https://www.swiggy.com/restaurants` (200 OK), `https://www.swiggy.com/search` (200 OK), `https://www.swiggy.com/city/varanasi/dominos-pizza-godaulia-rest74540` (SPA route rendered, API gated).
- **Root landing (`https://www.swiggy.com/`):** Timed out before initial state in the default 15–20s launch capture (16,043 ms); `/restaurants` and `/search` settled in ~28s due to AWS WAF JS SDK initialization and client bundle hydration.
- **Mobile app availability:** Android package `in.swiggy.android` confirmed installed on connected device `10BE580N0B0009K` (physical USB, `I2304`, 1260×2800 @ 480 dpi). Footer also links Google Play (`in.swiggy.android`) and iOS App Store (`id989540920`).
- **Observed region / city default:** IP-geolocated to **Varanasi** (localities shown: Sigra, Mahmoorganj, Godaulia, Nadesar, Bhelupur, Chetganj, Shivpura, Gadoliya, Lanka). Footer lists "Available in: 679 cities" (Bangalore, Gurgaon, Hyderabad, Delhi, Mumbai, Pune featured).
- **Login & WAF gates:**
  - Discovery listing (`/restaurants`) and search autocomplete (`/search`) load publicly **without login**.
  - `POST /dapi/restaurants/list/update` and `GET /dapi/menu/pl` returned **HTTP 403** in headless Chromium alongside AWS WAF SDK (`edge.sdk.awswaf.com`) telemetry calls. We did **not** attempt to bypass AWS WAF.
  - Persistent header `Sign In` trigger is visible for account/auth flows (lazy-loads `auth` chunk).

---

## 2. Navigation & Information Architecture (IA) Map

### Persistent Top Banner
| Item | Type | Target / Behavior |
|---|---|---|
| Swiggy Logo | Link | `/` |
| Location selector (`Other `) | Button | Opens location search/picker (`searchLocation` chunk) |
| Swiggy Corporate | Link | `/corporate` |
| Search | Link | `/search` |
| Offers `NEW` | Link | `/offers-near-me` |
| Help | Link | `/support` |
| Sign In | Interactive item | Auth drawer/modal (`auth` chunk) |

### `/restaurants` Discovery Layout (Vertical Stack)
1. **Horizontal Cuisine Carousel — "What's on your mind?"**
   - Prev/Next carousel buttons + 20 curated food category tiles: Pizza, Cake, Burger, Dessert, Biryani, Roll, Momos, Chinese, Noodles, South Indian, Samosa, Pasta, Dosa, Pastry, Waffle, Chhole Bhatoore, Coffee, Tea, Kachori, Pav Bhaji.
2. **Horizontal Chain Carousel — "Top restaurant chains in Varanasi"** (`data-testid="top_brands"`)
   - Prev/Next buttons + 20 brand cards (e.g., Pind Balluchi, The Good Bowl, Domino's Pizza, Burger King, KFC, McDonald's, Subway, The Belgian Waffle Co., Pizza Hut, Keventers, Baskin Robbins, Grameen Kulfi, Tandoor Villa, Cafe Coffee Day, Kwality Wall's, NIC Ice Creams, La Pino'z Pizza, Sweet Truth, Faasos, The Biryani Life).
   - Card fields: Thumbnail image, Restaurant name, Rating (`4.1`–`4.7`), Delivery ETA range (`20-25 mins` to `40-45 mins`), Cuisine tags, Locality.
3. **Grid Listing — "Restaurants with online food delivery in Varanasi"** (`data-testid="restaurant_list"`)
   - `Sort By` control at top (triggers `/dapi/restaurants/list/update`).
   - Same card metadata density as chain carousel.
4. **SEO Cross-Linking Footer Modules**
   - "Best Places to Eat Across Cities" (11 city links + `Show More`)
   - "Best Cuisines Near Me" (11 cuisine links + `Show More`)
   - "Explore Every Restaurants Near Me" (2 links)
   - App install banner ("For better experience, download the Swiggy app now")
   - Multi-column corporate footer: Company (About Us, Swiggy Corporate, Careers, Team, **Swiggy One**, **Swiggy Instamart**, **Swiggy Dineout**), Contact us, Legal, Life at Swiggy, Available in (679 cities), Social Links.

### `/search` Layout
- Dedicated search textbox: `"Search for restaurants and food"` + `"Clear search text"` button.
- Autocomplete suggestions distinguish **Dish** vs. **Restaurant** entities with thumbnail (`img renderer`) and a footer action `"See all results for '<query>'"`.
- For query `"Biryani"`: returned 11 suggestions (4 Dish rows: Biryani, Chicken Biryani, Chicken Dum Biryani, Biryani Rice, Hyderabadi Chicken Biryani — actually 5 Dish rows; 5 Restaurant rows: Behrouz Biryani, Dum Safar Biryani, Chaska Biryani, Thalaiva Biryani, The Biryani Life; plus 1 "See all results" button).

---

## 3. End-to-End Core Flow (Observed vs. Gated)

| Step | Route / Action | Observed State Transition |
|---|---|---|
| 1. Discovery | `GET /restaurants` | Loads Varanasi listing via `GET /dapi/restaurants/list/v5` (200 OK). |
| 2. Search | `GET /search` → fill `"Biryani"` | Loads `PRE_SEARCH` (200 OK), then live autocomplete via `GET /dapi/restaurants/search/suggest` (200 OK). |
| 3. Restaurant Selection | Click `Domino's Pizza` card in `[data-testid="restaurant_list"]` | Client-side navigation to `/city/varanasi/dominos-pizza-godaulia-rest74540`, lazy-loading `menupl` and `vendors-bui~Menu` chunks. |
| 4. Menu Fetch | `GET /dapi/menu/pl?...` | **Blocked (HTTP 403)** in headless session → UI transitions to full-page error fallback. |
| 5. Add-to-Cart / Checkout | *Not reached on web* | **Gap:** Requires manual phone walkthrough (`in.swiggy.android`) or interactive non-headless browser session. Stop before placing order/payment. |

---

## 4. Pricing, Fees, & Trust / UX Cues

- **Observed on discovery cards:**
  - **Ratings:** Decimal star rating (`3.9`–`4.7`).
  - **ETA wording:** Explicit 5-to-10-minute range format, e.g., `20-25 mins`, `25-30 mins`, `35-40 mins`, `40-45 mins`.
  - **Membership / ecosystem cues:** Swiggy One (`/swiggy-super`), Swiggy Instamart (`/instamart`), Swiggy Dineout (`/dineout`) surfaced in footer; `Offers NEW` badge promoted in top nav.
- **Error state observed:**
  - When `/dapi/menu/pl` returns 403, page keeps persistent top banner and renders: `"Uh-oh! Sorry! This should not have happened. Please retry."` with a `"RETRY"` link pointing to `/` (loses restaurant context rather than retrying the failed menu call directly).
- **Not observed (gated behind menu/cart):**
  - Item-level prices, GST/taxes, restaurant packaging charges, delivery fee distance slabs, surge/rain fees, platform fee amount, coupon application UX, and Swiggy One free-delivery threshold. **Marked for manual phone verification.**

---

## 5. Technical Observations (Public Web Capture Only)

- **Architecture & Bundler:** Client-rendered SPA with **Webpack chunk splitting** served from `https://media-assets.swiggy.com/dweb/js/` sharing build hash `ce32b60d0dbd5c4`.
  - Core bundles: `manifest`, `vendor`, `app`.
  - Route/feature lazy chunks: `listing`, `searchLocation`, `auth`, `seoHome`, `trackingNudge`, `search`, `menupl`.
  - **Design System (DLS) & BUI micro-chunking:** `vendors-dls~web-core`, `vendors-dls~web-icons`, `vendors-dls~web-recipe-food-web`, `vendors-dls~web-common`, `vendors-dls~web-recipe-common-web`, `vendors-dls~web-theme`, `vendors-dls~web-food-icons`, `vendors-dls-mxn`, `vendors-dls~web-recipe-do-web`, `vendors-bui~Menu`, `vendors-bui~common`, `vendors-bui~RestaurantHelpers`, `vendors-bui~Restaurant`, `vendors-seo`, `vendors-ui~github.com`.
- **Styling:** CSS-in-JS via **styled-components** (hashed classes such as `sc-dlfnOL ipuZJn`, `sc-knLfAh fLhrzf`, `sc-khAmxB gRuhaC`).
- **Typography & Media Optimization:**
  - Preloaded `Gilroy` WOFF2 fonts (`Medium`, `SemiBold`, `Bold`, `ExtraBold`) from `media-assets.swiggy.com/dls-web-assets/dls/fonts/`.
  - Cloudinary-style CDN URL transforms: `fl_lossy,f_auto,q_auto,w_660` (thumbnails) and `c_scale,w_715` (OG image).
  - Resource hints: `preconnect` to `analytics.swiggy.com`, `media-assets.swiggy.com`, `b67f7794189c.edge.sdk.awswaf.com`; `dns-prefetch` for 10+ ad/analytics domains.
- **Public API Shapes Observed (param names only, no tokens/cookies):**
  - `GET https://www.swiggy.com/dapi/restaurants/list/v5?lat&lng&is-seo-homepage-enabled&page_type` → `200`
  - `POST https://www.swiggy.com/dapi/restaurants/list/update` → `403` (headless session)
  - `GET https://www.swiggy.com/dapi/landing/PRE_SEARCH?lat&lng` → `200`
  - `GET https://www.swiggy.com/dapi/restaurants/search/suggest?lat&lng&str&trackingId&includeIMItem` → `200`
  - `GET https://www.swiggy.com/dapi/menu/pl?page-type&complete-menu&lat&lng&restaurantId&catalog_qa&submitAction` → `403` (headless session)
  - `POST https://analytics.swiggy.com/message-set` → `200` (first-party event bus)
- **Bot Protection / Security:** AWS WAF JS SDK (`b67f7794189c.edge.sdk.awswaf.com/b67f7794189c/3dddb029b68f/{challenge.js, inputs, verify, telemetry}`).
- **Observability & Marketing Pixels:**
  - New Relic RUM (`nr-mini-v1.js`, `nr-full-1.288.1.min.js`, `bam.nr-data.net`, `insights-collector.newrelic.com/v1/accounts/737486/events`).
  - Google Tag Manager / GA / DoubleClick / Google Ads / Meta Pixel.
- **Performance Notes:**
  - `/restaurants` loaded **133 transactions** (65 images, 35 scripts, 22 fetch, 5 fonts, 1 xhr, 1 document); 6 requests still unfinished at 33s mark.
  - `/search` loaded **101 transactions** (31 images, 35 scripts, 25 fetch).
  - Heavy initial JS execution + WAF handshake caused ~28s `goto_start` duration on both routes.
- **Location Handling:** Coordinates (`lat`, `lng`) passed as query parameters on every discovery, pre-search, autocomplete, and menu API call. No interactive map canvas rendered on the initial listing view.

---

## 6. Evidence Log & Gaps

| Finding Area | REA Tool & Evidence ID |
|---|---|
| `/restaurants` DOM, IA, 133 network tx | `capture_browser_scenario` (`ev_a495ece475beb10ea99c2be53f2b92ada73e2f05ae0fc5c592d6aecfc7dada3b`), summary `ev_26ad2166f7a36a923aa53f3d95448f8161c042be64776a9938be886eb47fbefd`, DOM slices `ev_bb638edf6097d8f5940600fc997adf8106626cab740cd3a1c5091bfa77b84b61` & `ev_5a765000149e27444844e162c68466ed5ae5c2e2a2f60af157da684ad48fa21a` |
| `/search` autocomplete & `PRE_SEARCH` / `suggest` APIs | `capture_browser_scenario` (`ev_052d2ff648205630ba9229ea08cc3734473ff8a7b8f2d78a0b2d71ec461a5493`), summary `ev_08864ab53fb504a5d8d6c97e54f6f48771a6bbbb2dd2abc45fcaee7365279be0` |
| Click into Domino's Pizza menu, 403 gate & error UI | `capture_browser_scenario` (`ev_acd292c631c0280a09ad825194162c8895ed9f68ced1bbb965934771b376178d`), summary `ev_f3500796025872fbe49e276844ee857f15a8f6ff6af511ee3c0258110c6e9887` |
| Connected Android app presence | `list_adb_packages` (`ev_ffb762e99d54b114dfa941a07de2ca11f5c48a4c83a8da0bda560894fa0ad160`) → `in.swiggy.android` |

### Gaps for Manual Phone Walkthrough (`in.swiggy.android`)
1. Restaurant menu browsing (categories, Veg/Non-Veg toggles, Bestseller tags, customization modal).
2. Exact item pricing vs. Swiggy **Bolt** (rapid-delivery) shelf/tab if available in city.
3. Cart / checkout bill breakdown: Item Total, Delivery Fee, Platform Fee, GST & Restaurant Charges, Packaging Fee, Coupon savings, Swiggy One benefits, Tip selector, Rain/Surge notice.
4. Order tracking map / ETA copy states (without placing an order — stop at checkout bill screen).


========================================
FILE: tata-1mg.md
========================================

# Tata 1mg — Public Web Teardown (Batch 3: Pharmacy & Health)

> **Scope & Safety:** Public web observation only via REA (`capture_browser_scenario` using Chromium 159 / Brave headless launcher). No authentication, no file uploads, no real prescriptions or personal health data touched, no order/booking submission, no bot-protection bypass, no proprietary APK decompilation.

---

## 1. App Availability & Gates

- **Primary public web URLs observed (all `200 OK`, no interactive bot block):**
  - `https://www.1mg.com/` (Homepage — 165 tx, 5.8s)
  - `https://www.1mg.com/drugs/augmentin-625-duo-tablet-138629` (Rx Medicine PDP — 165 tx, 5.5s)
  - `https://www.1mg.com/done-in-one/prescription-order` (Prescription upload UI — empty state only, 86 tx, 3.6s)
  - `https://www.1mg.com/labs/` (Diagnostics / Lab Tests — 161 tx)
  - `https://www.1mg.com/online-doctor-consultation` (Teleconsult — 80 tx)
  - `https://www.1mg.com/cart` (Empty Pharmacy cart — 165 tx, 3.7s)
- **Bot protection:** **Cloudflare silent JS Detection** (`/cdn-cgi/challenge-platform/h/g/jsd/oneshot/...` + `/cdn-cgi/rum`) runs passively in the background and passes cleanly in headless Chromium without blocking users.
- **Login gates:** None observed for browsing, search, medicine PDPs, substitute comparisons, prescription-upload landing screen, labs catalog, teleconsult landing, or empty cart. Account auth (`Login | Signup`) is deferred to checkout/submission.
- **Observed region / city default:** Hardcoded default **`Gurgaon`** in the city textbox (with GPS icon for user override — contrasts with Swiggy's IP-geolocated Varanasi default).
- **Mobile app availability (checked via `adb`):** `Tata 1mg` is **not installed** among the 121 third-party packages on connected device `10BE580N0B0009K` (web covers public discovery thoroughly; mobile install optional if phone-only checkout comparison is desired).

---

## 2. Navigation & Information Architecture (IA) Map

### Primary Top Navigation Bar
| Vertical | Target | Notes |
|---|---|---|
| `MEDICINES` | `/` | Default pharmacy storefront |
| `LAB TESTS` | `/labs/` | Switches context + **switches cart icon to `/labs/cart`** |
| `CONSULT DOCTORS` | `/online-doctor-consultation` | Teleconsultation funnel |
| `CANCER CARE` | `/cancer-care/home` | Dedicated specialty vertical |
| `AYURVEDA` | `/ayurveda` | Dedicated traditional wellness vertical |
| `PARTNERSHIPS` / `CORPORATES` | `/partnerships`, `/partnerships/corporate-wellness` | B2B links |
| `CARE PLAN SAVE MORE` | `/subscription-plan/myplan` | Subscription upsell |
| Utility row | `Login \| Signup`, `Offers`, Cart icon, `Need Help?` | Persistent utility bar |

### Search & Category Bar
- City picker (`Enter your city`: `Gurgaon` + GPS icon)
- Unified search box: `"Search for Medicines and Health Products"`
- Quick-order strip: `"QUICK BUY! Get up to 25% off on medicines*"` → `Quick order` (`/done-in-one/prescription-order`)
- Mega-menu row (9 entries): `Health Resource Center`, `Winter Care`, `Vitamins & Nutrition`, `Fitness & Health`, `Personal Care Products`, `Healthcare Devices`, `Ayurveda`, `Homeopathy`, `Pet Care`.

### Homepage Discovery Rails
- Hero promotional carousel (13 slides + pause button) + **CDSCO pharmacovigilance adverse-effect reporting banner** (`adrmsipc.in`).
- `"Join 1mg Care plan"` banner.
- `"Popular categories"` (24 tiles, incl. Pollution Essentials, Sexual Wellness, Pet Care, Diabetes, Cardiac Care, Mental Wellness).
- `"Shop by health concerns"` (9 tiles).
- `"Full body health checkups"` cross-sell widget (e.g., *Comprehensive Gold Full Body Checkup* `₹2499` / MRP `₹4998`, 50% off; *Good Health Silver Package* `₹749` / MRP `₹1498`, 50% off) with `Tata 1mg Labs` & `SAFE` badges.

### Search Autocomplete (`"Augmentin 625"`)
- Direct **drug match:** `Augmentin 625 Duo Tablet` (`strip of 10 tablets`) → `/drugs/augmentin-625-duo-tablet-138629`.
- **Cross-vertical bridge row:** `Augmentin 625 — Search in lab tests` → `/labs` (links pharmacy search into diagnostics).

### Pharmacy vs. Diagnostics Cart Separation (Observed!)
- **`/` (Pharmacy):** Cart icon links to **`/cart`**.
- **`/labs/` (Diagnostics):** Cart icon links to **`/labs/cart`** — **separate carts** (and `/labs/` adds 3 assisted booking channels: `Book via Phone Call`, `Quick Order`, `Book via Whatsapp`).

---

## 3. End-to-End Core Flow (Public UI Observed)

| Step | Route | Observed State / Transition |
|---|---|---|
| 1. Discovery | `/` | City default `Gurgaon`; category rails + lab checkup cross-sell. |
| 2. Search | Fill `"Augmentin 625"` | Autocomplete returns branded drug PDP link + `"Search in lab tests"` bridge. |
| 3. Brand vs. Salt / Substitute PDP | `/drugs/augmentin-625-duo-tablet-138629` | Displays **EN/HI language toggle**, `Composition` link (`/generics/amoxycillin-clavulanic-acid-400256`), **`Prescription required`** & **`NPPA Regulated`** badges, **`36% cheaper alternative available`** nudge, and inline **Substitute Savings comparison card** (`Augmentin 625 Duo` `₹189` vs. `Novaclav 625` `₹121` by Cipla Ltd, one-click `ADD`). |
| 4. Prescription Upload (empty state only) | `/done-in-one/prescription-order` | Publicly viewable without login: `"Upload prescription"` (`JPG, PNG and PDF`), drag-and-drop / `"Select files"`, `"Select from your past prescriptions"`, disabled `"Continue"` button, encryption & pharmacist-validation reassurance, `"What is a valid prescription?"` link. *(Stopped before selecting any file.)* |
| 5. Teleconsult Landing | `/online-doctor-consultation` | Care Plan free-consult pitch + `"Starting at ₹199"`, `"Talk within 30 min"`, `"Free follow up for 3 days"`, `"Get a valid prescription"`, `30L+ Total Consultations`, `22+ Specialities`. |
| 6. Empty Cart | `/cart` | `"Your cart is empty — We have all the medicines and healthcare products that you need."` + `"Find medicines"` CTA (`/`). |
| 7. Populated Cart / Checkout Bill | *Pending interactive check* | Needs populated cart walkthrough (fee breakdown, shipping threshold, handling/packaging charges) — stop before payment/submission. |

---

## 4. Pricing, Fees, & Trust / UX Cues

- **Medicine Pricing & Substitute Savings (directly observed on Augmentin 625 PDP):**
  - Brand (`Augmentin 625 Duo Tablet`, GSK, 10 tabs): `MRP ₹196.65` → **`₹189`** (`4% off`, inclusive of applicable taxes; unit price `₹16.1/tablet` shown for promo tier).
  - Tiered coupons inline: **`1MGNEWPLUS`** → `₹161` on orders > `₹1200`; **`1MGNEW`** → `₹174` on orders > `₹300`.
  - Generic substitute (`Novaclav 625 Tablet`, Cipla Ltd, 10 tabs): **`₹121`** (`₹10.3/tablet`; `₹103` on orders > `₹1200`) — **`36% lower price`**.
  - Payment/wallet promos: Mobikwik UPI cashback (min ₹599), first-order ₹50 back.
- **Membership / Care Plan (directly observed):**
  - Inline PDP upsell: **`"Get Extra 4% off + Free Delivery at ₹165 (3 months)"`** + free doctor consultation on `/online-doctor-consultation`.
- **Regulatory, Safety & Fulfillment Trust Cues (directly observed):**
  - **`Prescription required`** badge + **`NPPA Regulated`** (`Show Details` → `/information/nppa-circulars`)
  - **`Genuine Authenticity Assured`** + **`CDSCO side-effect reporting banner`**
  - **`Product expires after Jul, 2027`** (3-month minimum shelf life from dispatch)
  - **`7 day free return`** + **`Cash on delivery available`** + **`5,888 people bought recently`**
  - **`Get by 11pm, Today`** ETA promise
  - **Fee transparency disclaimer (`Price Info`):** *"MRP may vary by batch. Any additional charges, including packaging, handling, shipping or delivery charges, will be clearly disclosed before purchase."*
  - **Diagnostics trust badges (`/labs/`):** `NABL Labs`, `CAP Accredited`, `National Reference Lab`, `Bharose ka Badge`, home sample collection, doctor-verified reports, `75+ cities`.
  - **Assisted ordering:** Toll-free callback (`1800-212-2323`) on PDP; Phone Call / Quick Order / WhatsApp on `/labs/`.
- **Fee values pending populated-cart check:** Exact delivery fee threshold (non-Care Plan), handling/packaging/platform fee amounts, and lab home-collection fee.

---

## 5. Technical Observations (Public Web Capture Only)

- **Architecture & Bundler:** **Vite + React PWA** served from `https://assets.1mg.com/pwa-app/production/dweb/2.0.3/static/client/assets/`.
  - Core chunks use `modulepreload`, `fetchpriority="high"`, and **Subresource Integrity (`integrity="sha384-..."`)**: `main`, `vendor-react`, `vendor-router`, `vendor-ads`, `vendor-network`, `HomePage`.
  - Granular **per-component JS + CSS code splitting** observed (e.g., `Carousel`, `PrimaryButton`, `Tag`, `OSBannerSlide`, `ListOfProductsCarousel`, `Dialog`, `ErrorScreen`, `BatchedImpressionWrapper`, `CallbackStickyFooter`, `SaleCounter`, `VerticalProductTile`, `Price`, `RatingBadge`, `ToolTip`, `TextualButton`, `FixedBannerWidget`, `DFPSlide`).
- **CDN & Media:** Images served from **`onemg.gumlet.io`** (Gumlet).
- **Public API Observed:** `GET https://www.1mg.com/pwa-dweb-api/api/v5/cities` (`200 OK`).
- **Bot Defense / Edge:** Cloudflare silent JS Detection (`jsd/oneshot`) + Cloudflare RUM (`/cdn-cgi/rum`) + Cloudflare Web Analytics (`static.cloudflareinsights.com`).
- **Analytics, Attribution & Ad Monetization:**
  - **Heavy ad-tech footprint** (unusual for healthcare storefronts): Google AdSense (`ca-pub-8841434586234905`), Google Ad Manager / DoubleClick (`securepubads.g.doubleclick.net`, `pagead2.googlesyndication.com`), `fundingchoicesmessages.google.com` (`15` tx on homepage!), `clients.bidcliq.com`.
  - Analytics/attribution: **RudderStack** (`cdn.rudderlabs.com`, `api.rudderstack.com`), **Singular** (`web-sdk-cdn.singular.net`), Meta Pixel (`fbevents.js`), GTM/GA4.
- **Performance Notes:** Fast `goto_start` (`902–1,498 ms`), total `3.6–5.8s`, though **very high request count** (`165` tx on `/`, PDP, and `/cart`; `161` tx on `/labs/`) due to per-component CSS/JS splits (`50` stylesheets + `77` scripts on `/cart`!) plus ad-tech scripts.

---

## 6. Evidence Log & Gaps

| Finding Area | REA Tool & Evidence ID |
|---|---|
| Homepage IA, 165 tx, Vite/SRI/CDN | `capture_browser_scenario` (`ev_f3d4c94ad817bf218532f595974fa6b4c0db0c9c0a61e29a1fc16f8f29921cdb`), DOM slice `ev_b39700dfc8a112e813fe4bf319bc9033c5da47ec3cee14d06796677e43c20171` |
| Search autocomplete (`Augmentin 625`) | `capture_browser_scenario` (`ev_0950d5de344e33cf9d1dd754a95658178a0a98f4040be0fa7de02d24f47c5035`) |
| Augmentin 625 PDP + Novaclav 625 substitute | `capture_browser_scenario` (`ev_5e3b0180a17ddb7d40508ac15d0fe6b14573f68f24031df5fe5797c5ce08e575`) |
| Prescription upload empty state | `capture_browser_scenario` (`ev_09366ed62a55b03d2c93b33f0a946ae6e4544ab74f26f00c334e0fb619b13354`), summary `ev_6529ddd2d6f266500ea4066cd8c588c1704587e2c86541fd71928af7e36be8d0` |
| `/labs/` catalog & separate `/labs/cart` | `capture_browser_scenario` (`ev_6c5aac6a9c86df05d6b4924c89c42eb8888c16d7a292ecb6722bb75375085530`) |
| `/online-doctor-consultation` | `capture_browser_scenario` (`ev_fa94c0a6c260e861affd6a19a30d8aa43d7cf7ac6b843738dff2450d7d3a3a7f`) |
| Empty `/cart` state | `capture_browser_scenario` (`ev_b5d455f41691f5138a6124776edc029421da3c6e35ac3772f383f75daf55f3dd`), summary `ev_01ecf54dab6b9168312503dc2a840e581d3b9171b486277c38f2be988ede1355` |
| Connected Android check | `list_adb_packages` (`ev_ffb762e99d54b114dfa941a07de2ca11f5c48a4c83a8da0bda560894fa0ad160`) → **not installed** on `10BE580N0B0009K` |

### Gaps for Later Walkthrough
*(Tracked in [phone-walkthrough-checklist.md](file:///home/sanat/.gemini/antigravity/scratch/rea-teardowns/phone-walkthrough-checklist.md))*
1. Populated **Pharmacy cart** bill breakdown (handling/packaging/shipping fee thresholds for non-Care Plan vs. Care Plan).
2. Populated **Lab Tests cart (`/labs/cart`)** slot selection & home-collection fee (stop before booking/login).
3. Login gate triggered after clicking `"Continue"` on Rx upload or proceeding from cart (do NOT upload any real prescription).
4. Optional: install Tata 1mg on `10BE580N0B0009K` only if mobile-app-exclusive UX comparison is desired.


========================================
FILE: toing.md
========================================

# Toing (by Swiggy) — Public Web Teardown (Batch 1: Food Delivery)

> **Scope & Safety:** Public web observation only via REA (`capture_browser_scenario` using Chromium 159 / Brave headless launcher). No authentication, no order placement, no proprietary APK decompilation.

---

## 1. App Availability & Gates

- **Primary public web URL observed:** `https://www.toingit.com/` (`200 OK`, complete capture, **no WAF block**).
- **Web vs. Mobile availability:** **Mobile-only ordering.** The website is a static marketing & app-download landing page with zero web browsing, search, menu, or checkout flow.
- **Mobile app availability (directly observed via `adb` & web CTAs):**
  - Android: `in.swiggy.android.toing` — **installed** on connected device `10BE580N0B0009K` (physical USB, `I2304`, 1260×2800 @ 480 dpi). Play Store link: `https://play.google.com/store/apps/details?id=in.swiggy.android.toing`.
  - iOS: `https://apps.apple.com/in/app/toing-food-delivery/id6748918399`.
- **Corporate ownership confirmation (observed on page):** Support link routes directly to `https://www.swiggy.com/toing/support`, and all static assets/CSS/JS/images load from `https://media-assets.swiggy.com`.
- **Observed region / city default:** *Unobserved on web* (static page; no geolocation or city picker). Requires manual phone walkthrough.
- **Login gates:** None on landing page; ordering requires downloading and signing into the native mobile app.

---

## 2. Navigation & Information Architecture (IA) Map

### Web Landing Page (`www.toingit.com`)
1. **Hero Section**
   - Toing logo (`Pink OT Logo.png` from `media-assets.swiggy.com`)
   - Headline (`h1`): `"Khaana flying. Price toing!"`
   - Dual app store CTAs: Google Play badge (`in.swiggy.android.toing`) & Apple App Store badge (`id6748918399`).
2. **Value Proposition Section (`h1`: `"What you get to enjoy"`)**
   - **Offline Prices, Online Convenience** — `"Pay what you see in the restaurant menu"`
   - **Lowest Prices of Items** — `"Dishes start at ₹49 & most are under ₹250!"`
   - **Get Free Delivery for all orders** — `"Save on every order above ₹99"`
3. **Dish Showcase Section (`h1`: `"All your favourite dishes"`)**
   - Visual dish gallery (static showcase images from `media-assets.swiggy.com`).
4. **Footer**
   - Legal & Help links: `Privacy` (`/privacy-policy`), `Terms & Conditions` (`/terms-and-conditions`), `Help & Support` (`https://www.swiggy.com/toing/support`).
   - Repeat dual app store CTAs.

*(No web tabs, search bar, filters, cart, or restaurant cards exist on `www.toingit.com`.)*

---

## 3. End-to-End Core Flow

| Step | Observed Status | Notes |
|---|---|---|
| 1. Web Landing (`www.toingit.com`) | **Completed (`200 OK`)** | Static download landing page; 32 transactions, 0 errors. |
| 2. App Store Handoff | **Linked (`in.swiggy.android.toing` / `id6748918399`)** | Core ordering flow lives strictly in the mobile app. |
| 3. Discovery / Menu / Cart / Checkout | **Pending manual phone walkthrough** | Use installed `in.swiggy.android.toing` on `10BE580N0B0009K`; stop before placing any order or payment. |

---

## 4. Pricing, Fees, & Trust / UX Cues

- **Directly observed marketing claims on `www.toingit.com`:**
  - **Meta description / positioning:** `"Lowest Item Prices Guaranteed"`.
  - **Menu parity claim:** `"Offline Prices, Online Convenience — Pay what you see in the restaurant menu"` (directly targets user distrust of marketplace menu markups!).
  - **Anchor pricing:** `"Dishes start at ₹49 & most are under ₹250!"`.
  - **Free delivery threshold:** `"Get Free Delivery for all orders — Save on every order above ₹99"` (unusually low threshold compared to typical marketplace minimums).
- **Not observed (mobile-only — verify on phone checkout):**
  - Actual platform fee (or waived?), packaging charges, GST treatment, small-cart fee under ₹99, rain/surge fees, whether offline menu parity holds vs. Swiggy listings, coupon stacking, ETA copy, and whether Swiggy One carries over.

---

## 5. Technical Observations (Public Web Capture Only)

- **Architecture & Builder:** **Static Webflow export** (`data-wf-page="68a6aead03cffa3d2e246e52"`, `data-wf-site="64b56e2122c3e9e5491fed06"`, `.w-webflow-badge` hidden via inline CSS), served from Swiggy's CDN:
  - `normalize.css?dt=110925`
  - `webflow.css?dt=110925`
  - `swiggy-cbcc.webflow.css?dt=110925` (reused Swiggy Webflow landing-page project stylesheet)
  - `jquery-3.5.1.min.dc5e7f18c8.js` (hosted on `media-assets.swiggy.com/webflow_images/js/`)
  - `webflow.js?dt=110925`
- **Typography & Media Optimization:**
  - Loads Google WebFont Loader (`ajax.googleapis.com/ajax/libs/webfont/1.6.26/webfont.js`) requesting **all 18 weights/italic variants of Montserrat** (`100`–`900`, normal + italic) — causes unnecessary font weight overhead (6 font requests observed).
  - Applies `loading="lazy"` on **above-the-fold hero logo and store badges** (anti-pattern for LCP).
  - Favicons/OG images use Swiggy's Cloudinary-style CDN transform (`f_auto,q_auto,h_96,w_96`).
- **Analytics & Security:**
  - **GA4 only** (`gtag/js?id=G-F2DW2V3JG5`).
  - **No AWS WAF**, **no New Relic**, **no API/XHR calls** to Swiggy backend (pure static site).
- **Performance Notes:**
  - Total: **32 transactions** (25 to `media-assets.swiggy.com`; 15 images, 6 fonts, 4 scripts, 4 stylesheets, 1 document, 1 fetch, 1 other), **100% 2xx**, zero failures.
  - Note: Initial `goto_start` still reported `27,153 ms` (likely slow/stalled third-party font/script load before browser `load` event completed in headless session; 0 console errors).
- **Location / Map Handling:** None on web.

---

## 6. Evidence Log & Gaps

| Finding Area | REA Tool & Evidence ID |
|---|---|
| `https://www.toingit.com/` DOM, copy, 32 tx | `capture_browser_scenario` (`ev_8048e215460d092111750769adf214dc1fbacb8032d3176af616715f3ca68bd3`), summary `ev_208f55b569bea33711572e9499dea2d3689182c2cec9c36343272620f94bd2d4`, DOM slice `ev_678411fb6ed47d9347ea0b6176402a76926dc77f116f892ba57b4a0c14fa0370` |
| Installed Android package | `list_adb_packages` (`ev_ffb762e99d54b114dfa941a07de2ca11f5c48a4c83a8da0bda560894fa0ad160`) → `in.swiggy.android.toing` |

### Gaps for Manual Phone Walkthrough (`in.swiggy.android.toing`)
1. Verify serviceability / active city list vs. Swiggy's main app.
2. Compare same restaurant/dish item prices on **Toing** vs. **Swiggy** to validate the `"Offline Prices"` claim.
3. Capture checkout bill screen (stop before payment): platform fee (if any), packaging charge, GST, delivery fee below ₹99 vs. free above ₹99, small-cart/surge fees, coupon UX, and ETA range.
4. Check whether Toing uses shared Swiggy SSO/wallet/saved addresses and note visual differentiation (pink/green playful branding).


========================================
FILE: uber.md
========================================

# Uber — Public Web Teardown (Batch 4: Mobility & Maps)

> **Scope & Safety:** Public web observation only via REA (`capture_browser_scenario` using Chromium 159 / Brave headless launcher). Route autocomplete tested solely with a generic public landmark (`India Gate, New Delhi`). No login, no GPS/home/work addresses, no booking/ride confirmation, no bot-check bypass, no proprietary APK decompilation.

---

## 1. App Availability & Gates

- **Primary public web URLs tested:**
  - `https://www.uber.com/in/en/` → **`200 OK`**, complete capture (`124` tx, `23.6s`).
  - `https://m.uber.com/looking` → Redirected to `https://m.uber.com/go/looking` → `https://m.uber.com/go/home` (served from `d3i4yxtzktqr9n.cloudfront.net/web-plan/`), then hit the `40s` `load` deadline (partial Evidence retained).
- **Login & deep-link gates:**
  - Landing page, city hub, and **Pickup/Dropoff autocomplete** (`POST /api/pudoLocationSearch`) work **publicly without login**.
  - `"See prices"` hands off to `m.uber.com/looking` (live fare quotes typically gate behind `auth.uber.com` sign-in on web; `"Log in to check your activity"` also links to `auth.uber.com/login-redirect`).
  - **`Bike` (Moto)** card uses a **Singular mobile deep link** (`rides.sng.link/...` → `uber://?action=setPickup&product_classifications=MOTO`), falling back to `uber.com/go/home?flow_type=focused&product_classifications=MOTO` — indicating Uber steers two-wheeler booking strongly toward the native app.
- **Observed region / city default:** IP-geolocated to **`Varanasi, IN`** with `"Change city"` button right above the hero heading.
- **Mobile app availability (directly observed via `adb`):**
  - `com.ubercab` — **installed** on connected device `10BE580N0B0009K` (physical USB, `I2304`, 1260×2800 @ 480 dpi).

---

## 2. Navigation & Information Architecture (IA) Map

### Persistent Top Navigation
- Left: `Uber` homepage logo, `Ride` (`m.uber.com/looking`), `Drive` (`drivers.uber.com`), `Travel` (`/in/en/city-hub/`), `Business` (`/in/en/business/`), `About` dropdown.
- Right: `EN` language selector, `Help` (`help.uber.com`), `Log in` (`auth.uber.com`), `Sign up`.

### Hero Booking Widget (`"Go anywhere"`)
- Detected city chip: `Varanasi, IN` + `Change city`.
- Ride timing toggle: **`Pickup now`** (with separate `"Schedule ahead"` → `m.uber.com/reserve`).
- **`Pickup location`** combobox + **`Auto-fill my location`** button + **`Clear value`** button.
- **`Dropoff location`** combobox.
- Primary CTA: **`See prices`** (`m.uber.com/looking`).
- Secondary link: `"Log in to check your activity"`.

### Mode Exploration Grid (`"Explore what you can do with Uber"`)
| Mode | Target | Positioning Copy Observed |
|---|---|---|
| **Ride** | `m.uber.com/looking/` | Request a ride, hop in, and go. |
| **Reserve** | `m.uber.com/reserve/` | Book up to **90 days ahead**. |
| **Bike** | Singular deep link (`MOTO`) | Affordable motorbike rides in minutes. |
| **Intercity** | `m.uber.com/looking/` | Outstation cabs anytime at your door. |
| **Parcel** | `m.uber.com/go/connect/pickup` | Same-day item delivery. |
| **Airport** | `m.uber.com/looking/` | Rides with room for luggage. |

*(Note: **Auto** was not shown as a separate hero tile on `/in/en/` desktop landing — check `com.ubercab` on phone for city-specific Auto / Uber Go / Premier / Bike lineup.)*

---

## 3. End-to-End Core Flow (Public UI Observed)

| Step | Action / Route | Observed State / Transition |
|---|---|---|
| 1. Landing | `GET /in/en/` | Shows `Varanasi, IN`, `Go anywhere` widget, 6 mode cards, 5-step ride journey gallery. |
| 2. Pickup Autocomplete | Fill `"India Gate, New Delhi"` in `Pickup location` | Calls `POST /api/pudoLocationSearch` (`200 OK`); renders accessible ARIA `listbox "Menu"` announcing **`"8 options available"`**: 5 disambiguated address rows (`Kartavya Path`, `Chanakyapuri`, `Delhi High Court`, etc.) + 3 recovery rows (`Allow location access`, `Search in a different city`, `Search for India Gate, New Delhi`). |
| 3. Fare & Mode Selection | `See prices` → `m.uber.com/looking` | Redirected to `m.uber.com/go/home` (`web-plan` Fusion.js app); timed out at `40s` `load` deadline. |
| 4. Live Fare Breakdown & Pin Refinement | *Pending manual phone walkthrough* | Capture on `com.ubercab` using generic public landmarks (**India Gate → New Delhi Railway Station**); stop strictly before confirming any ride. |

---

## 4. Pricing, Fees, & Trust / UX Cues

- **Directly observed on web:**
  - **No public upfront fare range** on the landing page (requires advancing to `m.uber.com/looking` / auth).
  - **Tipping cue** in the 5-step ride journey stepper (`"Rate and tip"` — *"leave feedback about your trip, and you'll also be able to tip your driver"*).
  - **Safety / Verification cues:** Step 3 (`"Meet your driver"`) explicitly instructs riders: *"Verify your driver's name, vehicle details and your destination, then enter the vehicle."*
  - **Advance scheduling assurance:** `"Book your ride up to 90 days ahead"` (Reserve).
- **Pending phone verification (`com.ubercab`):** Upfront cab vs. auto vs. bike fare comparison, base/distance/time breakdown, surge multiplier warning, toll/parking/airport surcharge disclosures, Uber Pass/One if active, PIN verification banner, SOS/Share-trip safety button, cancellation fee policy, and payment/cash/UPI options.

---

## 5. Technical Observations (Public Web Capture Only)

- **Architecture & Bundler:** **Uber Fusion.js / Webpack-style client bundle** served from `/_static/`:
  - Core: `client-main-styles-...css`, `client-main-...js`, `client-vendor-...js`, `client-runtime-...js` + 25+ numbered lazy route/widget chunks (`client-49438-...js`, etc.).
  - Booking web app (`m.uber.com/go/home`): separate **`web-plan`** bundle hosted on **`d3i4yxtzktqr9n.cloudfront.net/web-plan/`** (`client-main`, `client-vendor`, CSS + JS chunks).
- **Public RPC API Shapes Observed (param names only, no tokens/cookies):**
  - `GET https://www.uber.com/bootstrap.json?referrer&_bmd` (`200`)
  - `POST https://www.uber.com/api/getCurrentUser?localeCode` (`200`)
  - `POST https://www.uber.com/api/getExperiments?localeCode` (`200`)
  - `POST https://www.uber.com/api/getMapHeroEnabledProducts?localeCode` (`200`)
  - `POST https://www.uber.com/api/getProductSuggestions?localeCode` (`200`)
  - `POST https://www.uber.com/api/getMerchandisingAdAvailability?localeCode` (`200`)
  - `POST https://www.uber.com/api/fetchNotifications` (`200`)
  - `POST https://www.uber.com/api/isWebview` (`200`)
  - `POST https://www.uber.com/api/pudoLocationSearch` (`200` — Pickup/Dropoff autocomplete!)
  - First-party telemetry: `POST /_track`, `GET /_uwa`, `POST /_events`.
- **Map / Geo Infrastructure Signals:**
  - `cn-geo1.uber.com` (`11` tx — geo/map telemetry & asset routing)
  - `POST /api/getMapHeroEnabledProducts`
  - Static assets: `tb-static.uber.com` (`19` tx), `mobile-content.uber.com` (`2` tx), `d1a3f4spazzrp4.cloudfront.net`.
  - No WebGL map canvas rendered on the initial `/in/en/` landing form (collage image used instead to keep landing fast).
- **Tag Management, Replay & Ads:**
  - **Tealium iQ** (`tags.tiqcdn.com/utag/uber/main/prod/utag.js` + `utag.1810`, `1845`, `1909`)
  - **Microsoft Clarity** (`www.clarity.ms`)
  - Google Sign-In (`accounts.google.com`, `3` tx), Bing UET (`bat.bing.com`), Meta Pixel, Google Ads/DoubleClick.
- **Performance Notes:** `124` tx (`44` scripts, `35` images, `30` fetch, `2` stylesheets) in `23.6s`; `6` failed requests (likely blocked ad/tracker pings or unauthenticated endpoints).

---

## 6. Evidence Log & Gaps

| Finding Area | REA Tool & Evidence ID |
|---|---|
| `uber.com/in/en/` IA, 124 tx, Fusion.js RPC APIs | `capture_browser_scenario` (`ev_408081726388c5ba3bc2790f5d5b3b26e0edf13911855ef9fe8f81c1f8b30350`) |
| Pickup autocomplete (`India Gate, New Delhi`) & `pudoLocationSearch` | `capture_browser_scenario` (`ev_1af768fc365707c9226d200e28fff1175410b4ccda945ca436d9c963e0a34f37`) |
| `m.uber.com/looking` → `/go/home` `web-plan` CloudFront bundle | `capture_browser_scenario` timeout partial Evidence (`ev_9feb2763587d3b1a6d215522914d31103df1a523a09f39974cdf97ddb2e8a953`) |
| Installed Android package | `list_adb_packages` (`ev_ffb762e99d54b114dfa941a07de2ca11f5c48a4c83a8da0bda560894fa0ad160`) → `com.ubercab` |

### Gaps for Manual Phone Walkthrough (`com.ubercab`)
*(Tracked in [phone-walkthrough-checklist.md](file:///home/sanat/.gemini/antigravity/scratch/rea-teardowns/phone-walkthrough-checklist.md))*
1. Enter two **generic public landmarks** (e.g., *India Gate → New Delhi Railway Station*, or two public landmarks in the active city) — capture pin-refinement map screen + driver ETA pins.
2. **Mode & Fare Preview screen (stop strictly before booking!):** compare Bike / Auto / Uber Go / Go Sedan / Premier / XL fares, ETA chips, surge banner, toll/airport fee notice, payment mode switcher (Cash/UPI/Uber Cash).
3. Safety toolkit cues (PIN verification, SOS shield, Share Ride Status) and Cancellation/Wait-time fee info sheet.


========================================
FILE: zepto.md
========================================

# Zepto — Public Web Teardown (Batch 2: Quick Commerce)

> **Scope & Safety:** Public web observation only via REA (`capture_browser_scenario` using Chromium 159 / Brave headless launcher). Encountered an **AWS WAF** `HTTP 202` JS challenge gate — stopped immediately without attempting to bypass it. Opaque WAF challenge token blobs (`window.gokuProps`) are redacted. No authentication, no order placement, no proprietary APK decompilation.

---

## 1. App Availability & Gates

- **Primary public web URL tested:** `https://www.zeptonow.com/`
- **Observed response:** **AWS WAF `HTTP 202` Challenge Page** (`x-amzn-waf-action` response header via Amazon CloudFront `x-amz-cf-id` / `x-amz-cf-pop`).
  - Browser fetched `challenge.js` from `ap-south-1.token.awswaf.com`, which failed with `net::ERR_INTERNET_DISCONNECTED`, leaving `- document` empty (`10` bytes accessibility tree) with `1` console error + `1` `page-error`.
  - We did **not** retry with modified headers, proxies, or WAF bypasses.
- **Multi-domain footprint observed inside WAF script:** `window.awsWafCookieDomainList` lists `['zepto.com', 'zepto.co.in', 'zeptonow.com', 'zeptonow.dev']` (confirming shared WAF protection across consumer and dev domains).
- **Web vs. Mobile availability (secondary public context):** `zeptonow.com` is the primary consumer web domain alongside `zepto.com` (corporate/brand/legal) and native iOS/Android apps.
- **Mobile app availability (directly observed via `adb`):**
  - `com.zeptoconsumerapp` — **installed** on connected device `10BE580N0B0009K` (physical USB, `I2304`, 1260×2800 @ 480 dpi).
- **Observed region / city default:** *Unobserved on web* due to AWS WAF challenge gate.

---

## 2. Navigation & Information Architecture (IA) Map

- **Directly observed via REA:** *Blocked before app UI rendered* (only AWS WAF challenge HTML received).
- **To be captured via manual phone walkthrough (`com.zeptoconsumerapp`):**
  - Entry screen & ETA/address bar (redact personal address).
  - Top vertical switcher (e.g., **Zepto** vs. **Zepto Cafe** / **Super Saver** tabs if present in city).
  - Core bottom navigation tabs (Home, Categories, Cafe/Deals, Cart/Checkout bar).
  - Discovery rails, Free Cash / coupon banners, flash deals.
  - Search & filter structure (brands, pack size, dietary tags, price/discount sorting).

---

## 3. End-to-End Core Flow

| Step | Observed Status | Notes |
|---|---|---|
| 1. Web Landing (`www.zeptonow.com`) | **Blocked (`HTTP 202` AWS WAF Challenge)** | CloudFront returned `x-amzn-waf-action` challenge (`316 ms` document); `challenge.js` failed with `net::ERR_INTERNET_DISCONNECTED`. |
| 2. Browse / Search / PDP / Cart / Checkout | **Pending manual phone walkthrough** | Use installed `com.zeptoconsumerapp` on `10BE580N0B0009K`; stop before placing any order or payment. |

---

## 4. Pricing, Fees, & Trust / UX Cues

- **Directly observed via REA:** *None* (blocked before app UI rendered).
- **Secondary public benchmark context (verify live on phone — not REA-observed):**
  - **Handling / Surge fee positioning:** Zepto aggressively promoted zero handling/convenience/rain/surge fees following its late-2025 capital raise, though dynamic hyper-local tests (micro-market fees, account-frequency differences, peak/rain surges) continue to be reported in 2026. **Must verify live on phone bill!**
  - **Free delivery threshold:** Reported as low as **₹99** in promotional rollouts (below ₹99 delivery fee typically ~₹15–₹30+).
  - **Zepto Pass / loyalty:** Subscription membership unlocking lower free-delivery limits and extra grocery discounts (non-refundable terms on `zepto.com`).
  - **Check on phone:** Live **"View Bill"** breakdown on both small cart (< ₹99) and standard cart (≥ ₹99 / ≥ ₹199), any **Zepto Cash / Free Cash** minimum-cart gating, handling fee, processing/COD fee, rain/late-night fee, item price parity vs. Blinkit, Super Saver mode toggle, and ETA copy.

---

## 5. Technical Observations (Public Web Capture Only)

- **Edge / CDN / WAF Stack (directly observed):**
  - **Amazon CloudFront** (headers observed: `x-amz-cf-id`, `x-amz-cf-pop`, `x-cache`, `via`, `server`, `date`).
  - **AWS WAF Token/Challenge Integration** (header observed: `x-amzn-waf-action`; `HTTP 202 Accepted` on `GET /`).
  - WAF script origin: `https://277df17f54ea.f4d9c26b.ap-south-1.token.awswaf.com/277df17f54ea/76db29b85d0f/9794e3608ed6/challenge.js` (Mumbai `ap-south-1` region).
  - Cookie domain allowlist: `zepto.com`, `zepto.co.in`, `zeptonow.com`, `zeptonow.dev`.
  - Challenge mechanism: `AwsWafIntegration.saveReferrer()` → `checkForceRefresh()` → `getToken()` / `forceRefreshToken()` → `window.location.reload(true)`.
  - Opaque `window.gokuProps` (`key`, `iv`, `context`) values **redacted** from report.
- **NoScript Fallback Copy:** `"JavaScript is disabled — In order to continue, we need to verify that you're not a robot."`
- **Network Breakdown:** Only **2 transactions** (`1` `document` returning `202`, `1` `script` failing with `net::ERR_INTERNET_DISCONNECTED`), `1` console message, `1` page error, `duration_ms: 15706`.
- **Frontend framework / bundler / API shapes / performance:** *Unobserved* due to AWS WAF gate.

---

## 6. Evidence Log & Gaps

| Finding Area | REA Tool & Evidence ID |
|---|---|
| `https://www.zeptonow.com/` AWS WAF `202` gate | `capture_browser_scenario` (`ev_6e68a3a73603c662f77b90f152f1712f4feea3bd87951f40c375dcacd2e2e940`), summary `ev_dd853ab63e013f7a437f6ab4ce62835fc084b75029bd3f3c36f80465e79af389` |
| WAF DOM (`awsWafCookieDomainList`, `AwsWafIntegration`) | `inspect_analysis_view` (`ev_252f65740c7c17e4fb2bda6d7729af8969a933f42281ae1e4957ac2b2191a4b4`) |
| CloudFront/WAF response headers & failed script tx | `inspect_analysis_view` (`ev_04a5d4a2faa3c1daf5a2e8accea894167c62b7653569771c9a2075016796c13f`) |
| Installed Android package | `list_adb_packages` (`ev_ffb762e99d54b114dfa941a07de2ca11f5c48a4c83a8da0bda560894fa0ad160`) → `com.zeptoconsumerapp` |

### Gaps for Manual Phone Walkthrough (`com.zeptoconsumerapp`)
*(Tracked in [phone-walkthrough-checklist.md](file:///home/sanat/.gemini/antigravity/scratch/rea-teardowns/phone-walkthrough-checklist.md))*
1. Entry screen, vertical tabs (Zepto / Cafe / Super Saver), ETA header copy (redact personal address).
2. Search results & PDP (pack-size variants, MRP vs. selling price, Free Cash promo badges, replacement terms).
3. Live **"View Bill"** breakdown on both small cart (< ₹99) and ≥ ₹99 / ≥ ₹199 baskets — specifically check whether handling fee, delivery fee, small-cart fee, rain/surge fee, or COD fee currently show ₹0 vs. non-zero.
4. Zepto Pass / Free Cash eligibility banner & minimum-order UX.


========================================
FILE: zomato.md
========================================

# Zomato — Public Web Teardown (Batch 1: Food Delivery)

> **Scope & Safety:** Public web observation only via REA (`capture_browser_scenario` using Chromium 159 / Brave headless launcher). No HTTP/2/TLS spoofing, no bot-protection bypass, no authentication, no proprietary APK decompilation.

---

## 1. App Availability & Gates

- **Web endpoints tested via REA:**
  - `https://www.zomato.com/` → **Failed** with `net::ERR_HTTP2_PROTOCOL_ERROR` in 1,128 ms before initial page state rendered.
  - `https://www.zomato.com/varanasi/delivery` → **Failed** with `net::ERR_HTTP2_PROTOCOL_ERROR` in 662 ms before initial page state rendered.
- **Gate classification:** Edge / CDN HTTP/2 protocol rejection on headless Chromium requests (no HTML, JS bundle, or DOM received). We did **not** attempt to spoof TLS/HTTP/2 fingerprints or bypass the edge gate.
- **Web vs. Mobile availability (secondary public context — not directly observed in REA capture):** Public reports confirm Zomato has largely phased out consumer web checkout and directs users to its mobile apps (`iOS`/`Android`) for ordering, positioning `zomato.com` primarily around discovery, reviews, and dining out.
- **Mobile app availability (directly observed via `adb`):**
  - `com.application.zomato` (Zomato) — **installed** on connected device `10BE580N0B0009K` (physical USB, `I2304`, 1260×2800 @ 480 dpi).
  - `com.application.zomato.district` (District by Zomato — dining out/events companion) — also confirmed **installed** on the device.
- **Observed region / city default:** *Unobserved on web* due to HTTP/2 edge rejection. Requires manual phone walkthrough.

---

## 2. Navigation & Information Architecture (IA) Map

- **Directly observed via REA:** *Unavailable on web* (no DOM received from `www.zomato.com`).
- **To be captured via manual phone walkthrough (`com.application.zomato`):**
  - Entry screen and default location/address header.
  - Core bottom navigation tabs (Delivery vs. Dining/District, Veg Mode toggle, Money/Gold, Profile/History).
  - Home discovery layout: mood/cuisine carousels, "Offers" / "Flash Sale" / "Bolt-equivalent / Quick Delivery" shelves, restaurant cards.
  - Search & filter structure (Pure Veg, Rating 4.0+, Fast Delivery, Price/Offers, Cuisine chips, Sort).

---

## 3. End-to-End Core Flow

| Step | Observed Status | Notes |
|---|---|---|
| 1. Landing (`www.zomato.com`) | **Blocked (`net::ERR_HTTP2_PROTOCOL_ERROR`)** | Edge refused headless Chromium HTTP/2 stream immediately. |
| 2. City Delivery Listing (`/varanasi/delivery`) | **Blocked (`net::ERR_HTTP2_PROTOCOL_ERROR`)** | Same edge rejection on direct city route. |
| 3. Search / Menu / Cart / Checkout | **Pending manual phone walkthrough** | Use installed `com.application.zomato` on `10BE580N0B0009K`; stop before placing any order or payment. |

---

## 4. Pricing, Fees, & Trust / UX Cues

- **Directly observed via REA:** *None* (blocked before page render).
- **Secondary public benchmark context (verify live on phone — not REA-observed):**
  - **Platform fee:** Reported around ₹14.90/order (before GST) in India across successive upward revisions from ₹5 → ₹6 → ₹10 → ₹12 → ₹14.90. Applies even to Zomato Gold members.
  - **Zomato Gold membership:** Free delivery within ~7 km on eligible partner restaurants above minimum order value (typically ₹99–₹199), excluding self-delivery chains; rain/weather surge fee waivers removed for Gold members; extra % discounts at partner restaurants and dining-out perks.
  - **Other fee line items to verify on phone checkout:** Packaging charges, GST on food & fees, distance-based delivery fee, small-cart fee, long-distance fee, rain/high-demand surge fee, tip selector, coupon stacking rules, Veg Mode / Pure Veg Fleet cues, ETA wording.

---

## 5. Technical Observations (Public Web Capture Only)

- **Transport / Edge layer observed:**
  - `GET https://www.zomato.com/` and `GET https://www.zomato.com/varanasi/delivery` both failed at the transport layer with `net::ERR_HTTP2_PROTOCOL_ERROR` after sending standard Chromium client hints (`accept-language`, `sec-ch-ua`, `sec-ch-ua-mobile`, `sec-ch-ua-platform`, `upgrade-insecure-requests`, `user-agent`).
  - Fail-fast rejection time (~662–1,128 ms) is consistent with edge CDN/WAF HTTP/2 fingerprinting rather than slow origin rendering. (Contrast with Swiggy, where AWS WAF served a JS challenge in-browser and allowed `/restaurants` and `/search` listing APIs to return 200 OK.)
- **Frontend framework / bundler / API shapes / performance:** *Unobserved* due to transport-level rejection.

---

## 6. Evidence Log & Gaps

| Finding Area | REA Tool & Evidence / Error |
|---|---|
| `https://www.zomato.com/` HTTP/2 error | `capture_browser_scenario` (`execution_failure` — `request-1` `net::ERR_HTTP2_PROTOCOL_ERROR`, 1,128 ms) |
| `https://www.zomato.com/varanasi/delivery` HTTP/2 error | `capture_browser_scenario` (`execution_failure` — `request-1` `net::ERR_HTTP2_PROTOCOL_ERROR`, 662 ms) |
| Installed Android packages | `list_adb_packages` (`ev_ffb762e99d54b114dfa941a07de2ca11f5c48a4c83a8da0bda560894fa0ad160`) → `com.application.zomato`, `com.application.zomato.district` |

### Gaps for Manual Phone Walkthrough (`com.application.zomato`)
1. Confirm entry screen tabs, default location/city, Veg Mode toggle, and "Healthy / Quick / Everyday" discovery shelves.
2. Capture search + filter chips + restaurant menu card hierarchy (prices, strikethrough discounts, customization sheets).
3. Capture checkout bill screen (stop before payment): item total, GST, platform fee, packaging charge, delivery fee, rain/surge fee, small-cart fee, Gold upsell, coupon screen, ETA copy.
4. Confirm whether Zomato displays a "Zomato Quick" / 10–15 min food lane or redirects rapid snacks to Bistro (`com.blinkit.bistro`).
