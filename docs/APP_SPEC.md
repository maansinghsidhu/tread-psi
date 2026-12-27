# TreadPsi (`tread-psi`) — Bespoke Commercial Google Play Specification

- **Global Portfolio Number:** App #54 of 150 (Wave 2 · Position #24/30)
- **Package ID:** `com.northfield.treadpsi`
- **Google Play Title (`<= 30` chars):** `TreadPsi: Bike PSI & Wax Log`
- **Cluster & Pillar:** `C2` — Endurance Sports, Precision Athletics, Climbing, Cycling & Dive Logs (Pillar C — High-Habit Prosumer, Study, Mastery & Creator Workbenches)
- **Research Rubric Score:** **90/100**
- **Firebase Blaze Project:** `fleet-03-maani`
- **Identity Platform Auth Tenant ID (`FIREBASE_TENANT_ID`):** `tread-psi-4mhl7`
- **Named Cloud Firestore Database ID (`FIRESTORE_DATABASE_ID`):** `tread-psi`
- **Privacy Policy URL:** `https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#tread-psi`

---

## 1. Market Research & Competitor Gap Evidence
- **Value Proposition:** Offline cycling tire pressure physics, gear-inch matrix & wax log.
- **Competitor Gap Verified:** Silca's tire pressure app draws 1-star Play reviews for behaving like a shopping storefront, forgetting all rider/bike inputs on every launch, omitting small wheel sizes (650/20-inch), and outputting unsafe MTB/gravel lows; ProBikeGarage requires Strava cloud lock-in just to track wax/chain mileage.
- **Primary ASO Keyword:** `bike tire pressure calculator`
- **Secondary ASO Keywords:** `gear inch cadence chart`, `chain wax mileage tracker`, `gravel cycling psi app`, `hookless tire pressure`

## 2. Strictly Bespoke UX & Visual Identity (ZERO Starter Templates Allowed)
- **UX Navigation Paradigm (Build Ground-Up):** **Multi-Bike Garage Hub & Physics Dial Workbench**
- **Design Archetype:** Tactile Instrument
- **Verified Light/Dark Brand Palette (`>= 4.5:1` WCAG Contrast):**
  - Light Surface: `#F3F5F4` · Dark Surface: `#101414`
  - Primary Accent: `#0D9488` · Secondary Accent: `#F59E0B`
- **Typography Pairing:** IBM Plex Mono + Space Grotesk (use `fontFeatureSettings = "tnum"` on all numeric metrics/calculators).
- **Signature Custom Compose `Canvas` / Interactive Control:** Dual-Wheel Contact Patch & Hookless Safety Gauge Canvas showing live front/rear PSI/Bar deformation curves with tactile detent sliders and ETRTO ceiling alerts
- **Native Android Superpower:** Jetpack Glance Home Screen Widget (Active Bike Front/Rear Target PSI & Chain Re-Wax Countdown) + App Shortcut for Quick Ride Mileage Log
- **Permissions Policy:** None (zero sensitive runtime permissions; use zero-permission Android Photo Picker where image import is needed)

## 3. Core Pure-Kotlin Domain Engine
Implements road/gravel/MTB casing-stiffness tire pressure physics (system weight distribution, measured rim internal width + tire width expansion, hookless ETRTO max-pressure clamp, surface roughness coefficient), exact gear-inch & rollout speed-at-cadence table (chainring teeth x cassette cog x wheel circumference), and hot-melt wax / drip-lube service interval odometer stored in Room (BikeProfileEntity, DrivetrainGearEntity, ChainWearLogEntity).

## 4. Two-Tier Commercial Value & Monetization (Google Play Billing Library v8)

### Generous Free Tier (100% Offline-Capable, Zero Forced Login, Zero Ads)
- 100% offline road/gravel/MTB tire pressure calculator that remembers your rider weight, rim width, and wheel size locally with zero ads or login
- Interactive gear-inch, gain-ratio, and speed-vs-cadence chart for 1x and 2x drivetrains with cross-chaining highlights
- Hot-melt chain wax & drivetrain mileage tracker with one-tap ride-distance increment and local CSV maintenance export
- Jetpack Glance Home Screen Widget displaying your active bike's front/rear target PSI/Bar and remaining km until next chain re-wax

### High-Converting Paid Pro Tier (`com.android.billingclient:billing-ktx:8.0.0`)
- **Play Billing Product IDs & Pricing:**
  - Monthly Subscription (`treadpsi_pro_monthly`): `$3.99/mo`
  - Annual Subscription (`treadpsi_pro_yearly`): `$27.99/yr` *(highlighted best-value plan)*
  - Lifetime One-Time Unlock (`treadpsi_pro_lifetime`): `$49.99`
- **Pro Features:**
- AI Tire Sidewall & Cassette Spec Scanner via Firebase AI Logic (gemini-2.5-flash) eliminating manual ETRTO and tooth-count entry
- Multi-bike garage backup & mechanic-shop sync via Firebase Auth and Cloud Firestore
- Printable Top-Tube Gear Ratio & Surface-Condition PSI Cheat-Sheet PDF (road/wet/gravel/mud quick-reference sticker)
- Unlimited multi-bike garage (Road, Gravel, MTB, Commuter), dual-chain wax rotation tracking, and wet/dry surface pressure presets
- **Firebase AI Logic (`com.google.firebase:firebase-ai` -> `gemini-2.5-flash`):**
  Tire Sidewall & Drivetrain Spec Reader (gemini-2.5-flash): parses an imported photo of a tire sidewall (ETRTO/TPI/hookless rating) and cassette/chainring to auto-populate structured JSON rim/tire widths, hookless pressure ceiling, and exact gear-ratio table.
  *(Must support deterministic offline/CI preview fallback when `google-services.json` is absent in untrusted PR CI or device is offline, and live `Firebase.ai.generativeModel("gemini-2.5-flash")` when `google-services.json` is present!)*
- **Multi-Device Cloud Sync (Identity Platform Tenant + Named Firestore DB):**
  - Tenant-scoped `FirebaseAuth`: `FirebaseAuth.getInstance().apply { tenantId = BuildConfig.FIREBASE_TENANT_ID }` + Google Credential Manager sign-in (strictly optional in Settings/Sync — never block cold start!).
  - Named `FirebaseFirestore`: `FirebaseFirestore.getInstance(FirebaseApp.getInstance(), BuildConfig.FIRESTORE_DATABASE_ID)` syncing owner-scoped collections (`bike_profiles`, `pressure_presets`, `chain_wax_logs`) under `/users/{uid}/records/<collection>/items/{docId}`, `/users/{uid}/backups/{docId}`, `/users/{uid}/preferences/{docId}`, and `/users/{uid}/ai_history/{docId}`.

## 5. Required Skills for This App's Dedicated Builder Chat
- `android-design-craft`
- `ui-ux-craft`
- `firebase-ai-logic-basics`
- `firebase-auth-basics`
- `firestore-rules-author`
- `android-qa-testing`
- `android-release-aso`
- `release-readiness-gate`

## 6. Mandatory Maestro KVM E2E Flows
- `.maestro/01-tire-pressure-physics-calc.yaml`
- `.maestro/02-gear-inch-cadence-chart.yaml`
- `.maestro/03-chain-wax-log-pro-sync.yaml`
