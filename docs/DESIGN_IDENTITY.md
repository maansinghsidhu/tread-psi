# TreadPsi — Design Identity & Tactile Instrument System

- **Package:** `com.northfield.treadpsi`
- **Archetype:** **Tactile Instrument** (Precision Cycling Workshop Gauge & Drivetrain Telemetry Workbench)
- **Navigation Paradigm:** **Multi-Bike Garage Hub & Physics Dial Workbench**
  - Persistent top instrument bezel with active bike switcher pill, `PSI ↔ BAR` unit toggle, AI Sidewall Scanner trigger, and Settings/Garage controls.
  - 3 focused workbench modes (`Pressure`, `Drivetrain`, `Wax & Log`) keeping zero-clutter telemetry front and center.

## 1. Color System (`ui/theme/Color.kt`) — Verified >= 4.5:1 WCAG AA Contrast

### Light Theme (Machined Alloy Paper)
- `background` / `surface`: `#F3F5F4`
- `surfaceContainerLow`: `#EAEFED`
- `surfaceContainer`: `#E1E8E5`
- `surfaceContainerHigh`: `#D5DFDB`
- `onBackground` / `onSurface`: `#0F1716` (~16.0:1 on `#F3F5F4`)
- `onSurfaceVariant`: `#3D4C49` (~8.3:1 on `#F3F5F4`)
- `primary`: `#0A6E65` with `onPrimary`: `#FFFFFF` (6.1:1 contrast; `5.5:1` on `#F3F5F4`)
- `primaryContainer`: `#CCFBF1` with `onPrimaryContainer`: `#042F2C` (>12:1)
- `secondary`: `#9A5B04` with `onSecondary`: `#FFFFFF` (5.5:1 contrast)
- `secondaryContainer`: `#FEF3C7` with `onSecondaryContainer`: `#451A03` (>12:1)
- `error`: `#B91C1C` with `onError`: `#FFFFFF` (6.4:1)

### Dark Theme (Anodized Carbon Bench)
- `background` / `surface`: `#101414`
- `surfaceContainerLow`: `#161C1B`
- `surfaceContainer`: `#1C2423`
- `surfaceContainerHigh`: `#242E2C`
- `onBackground` / `onSurface`: `#ECF2F0` (~15.5:1 on `#101414`)
- `onSurfaceVariant`: `#B1C0BC` (~9.1:1 on `#101414`)
- `primary`: `#2DD4BF` with `onPrimary`: `#04201C` (10.2:1 contrast)
- `primaryContainer`: `#0D9488` with `onPrimaryContainer`: `#031A17` (4.9:1)
- `secondary`: `#F59E0B` with `onSecondary`: `#241600` (9.4:1 contrast)
- `secondaryContainer`: `#78350F` with `onSecondaryContainer`: `#FEF3C7` (>9:1)
- `error`: `#F87171` with `onError`: `#3B0909` (>6:1)

### Brand Accent Tokens (Used for Gauge Arcs & Canvas Telemetry)
- `BrandTeal = #0D9488` (Primary Accent)
- `BrandAmber = #F59E0B` (Secondary Warning / Hookless Ceiling Accent)
- Material You dynamic color is available as an **optional** toggle in Settings (defaulting to `false` so TreadPsi's Tactile Instrument palette is unmistakable on first launch).

## 2. Typography (`ui/theme/Type.kt`)
- **Display & Headings:** `Space Grotesk` (bundled in `res/font/`) — geometric machined precision for bike titles, mode headers, and section callouts.
- **Telemetry & Controls:** `IBM Plex Mono` with `fontFeatureSettings = "tnum"` on every PSI, Bar, km/h, mph, gear-inch, gain-ratio, and wax odometer readout so numbers never jitter as sliders move.
- **Font Scaling Resilience:** All instrument cards and dials support up to `150%` (`1.5x`) system `fontScale` without clipping or overlapping labels (using `FlowRow` / wrap-friendly rows and flexible min-heights).

## 3. Signature Interactive Control & Micro-Interaction
- **`DualWheelContactPatchCanvas`**: Bespoke Compose `Canvas` telemetry instrument displaying:
  - Live Front & Rear cross-section tire contact-patch deformation arcs reacting smoothly via `animateFloatAsState` to calculated PSI/Bar and casing stiffness.
  - Concentric dual pressure gauge arcs with **ETRTO Hookless Ceiling** (`72.5 PSI / 5.0 BAR`) amber/red threshold arc and pinch-flat floor zone.
  - Tactile detent sliders triggering `HapticFeedbackType.TextHandleMove` on weight, width, and cadence steps.

## 4. Native Android Superpowers
1. **Jetpack Glance Home Screen Widget (`TreadPsiGlanceWidget`)**: Theme-aware resizable widget showing Active Bike name, Front/Rear target PSI or Bar, and remaining km until next chain re-wax.
2. **App Shortcut (`shortcuts.xml`)**: `"Quick Ride Log"` launching directly into the Wax & Log odometer to log ride distance in one tap.

## 5. Accessibility & Zero-Permission Privacy
- Minimum `48.dp` touch targets on all controls, chips, and icon buttons.
- Explicit `contentDescription` on icons and `Canvas` telemetry summaries (`semantics { contentDescription = ... }`).
- Zero sensitive permissions required (Android Photo Picker `PickVisualMedia` requires no storage/camera permissions).
