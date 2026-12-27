# Privacy Policy — TreadPsi

**Effective Date:** December 27, 2026  
**Developer:** Northfield Software LTD (Maani Singh)  
**Registered Address:** 89 Queens Head Road, Birmingham, United Kingdom  
**Contact Email:** maanindersinghsidhu@gmail.com  
**Package ID:** `com.northfield.treadpsi`

## 1. Core Offline-First Privacy Promise
TreadPsi is engineered to work 100% offline for its tire pressure calculator, gear-inch cadence matrix, and hot-melt chain wax odometer.
- **Zero Ads & Zero Third-Party Analytics SDKs:** TreadPsi contains no advertising SDKs, behavioral trackers, or telemetry beacons.
- **Zero Sensitive Runtime Permissions:** TreadPsi requests no location, contacts, microphone, camera, or broad storage permissions. When importing a photo for the optional Pro AI Tire Sidewall Scanner, TreadPsi uses Android's zero-permission Photo Picker so you grant access only to the single image you choose.

## 2. Data Stored Locally on Your Device
Your bike profiles, rider/bike weights, rim and tire geometry, drivetrain teeth, chain wax logs, and preferences are stored locally in an on-device Room SQLite database and Jetpack DataStore. You can export your data as CSV or JSON backups or delete bikes and logs at any time inside the app.

## 3. Optional Pro Services
If you choose to use optional TreadPsi Pro features:
- **Google Play Billing:** Subscriptions and lifetime unlocks are processed directly by Google Play. TreadPsi never sees or stores payment card numbers.
- **AI Tire Sidewall & Drivetrain Scanner (Pro):** Selected photos are sent directly to Firebase AI Logic (`gemini-2.5-flash`) solely to extract tire and drivetrain specifications into your active bike profile.
- **Optional Cloud Sync (Pro):** If you voluntarily sign in with Google Credential Manager in Settings, your garage profiles and wax logs are encrypted in transit and stored in a tenant-isolated Cloud Firestore database (`fleet-03-maani` / `tread-psi`) scoped exclusively to your authenticated user ID (`/users/{uid}/...`). You may sign out or stop syncing at any time.

## 4. Data Deletion & Support
To request deletion of optional cloud-synced records or ask any privacy question, contact **maanindersinghsidhu@gmail.com** or write to Northfield Software LTD, 89 Queens Head Road, Birmingham, UK.
