# TreadPsi — Offline Bike Tire Pressure, Gear Matrix & Wax Log

**TreadPsi** (`com.northfield.treadpsi`) is a precision cycling telemetry instrument built with native Kotlin, Jetpack Compose, and Material 3. Designed for road, gravel, MTB, and commuter cyclists who want accurate tire pressure physics, exact gear-inch/cadence tables, and hot-melt chain wax tracking without forced accounts, ads, or subscription lock-in on core tools.

## Key Capabilities

### Free Tier (100% Offline, Zero Ads, Zero Forced Sign-In)
- **Tire Pressure Physics Workbench**: Models front/rear weight split, rim internal width casing expansion, wheel diameter contact-patch geometry (`700c`, `650b`, `29"`, `27.5"`, `26"`, `20"`), casing stiffness, and ETRTO hookless `72.5 PSI / 5.0 Bar` safety clamping.
- **Gear-Inch & Cadence Speed Matrix**: Interactive `1x` and `2x` chainring/cassette tables showing ratio, gear inches, Sheldon Brown gain ratio, speed at cadence, and cross-chaining alerts.
- **Hot-Melt Wax & Chain Mileage Odometer**: One-tap ride mileage logging with environmental wear multipliers (`Dry`, `Dusty`, `Wet`, `Mud`), chain checker wear logging, and formula-safe CSV export.
- **Jetpack Glance Home Screen Widget & Quick Ride Shortcut**: Live active bike front/rear target PSI/Bar and re-wax countdown right on your home screen.

### TreadPsi Pro (Google Play Billing v8)
- **AI Tire Sidewall & Cassette Scanner** (`Gemini 2.5 Flash`): Import a tire sidewall or cassette photo via the zero-permission Android Photo Picker to auto-populate ETRTO widths, hookless safety, and gear teeth.
- **Unlimited Multi-Bike Garage & Dual-Chain Wax Rotation** (`Chain A` ↔ `Chain B`).
- **Printable Top-Tube Cheat-Sheet PDF**: Export surface pressure & gear-ratio telemetry stickers.
- **Optional Multi-Device Cloud Sync**: Tenant-isolated Google Sign-In & Cloud Firestore garage backup.

## Privacy & Architecture
- **Zero Sensitive Permissions**: Uses the zero-permission Android Photo Picker.
- **Offline-First Local Storage**: Room SQLite + Jetpack DataStore.
- **13 Languages Supported**: English, Spanish, Portuguese (Brazil), French, German, Italian, Japanese, Korean, Simplified Chinese, Hindi, Indonesian, Turkish, and Arabic (RTL).

## License & Developer
Licensed under Apache-2.0 — **Northfield Software LTD** (`maanindersinghsidhu@gmail.com`).
See [PRIVACY_POLICY.md](PRIVACY_POLICY.md) for complete privacy details.
