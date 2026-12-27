# Privacy Policy — AmpForge

**Effective Date:** December 27, 2026  
**Developer:** Northfield Software LTD (89 Queens Head Road, Birmingham, UK)  
**Contact:** `maanindersinghsidhu@gmail.com`  
**Application ID:** `com.northfield.ampforge`

---

## 1. Local-First Privacy Architecture

AmpForge is designed as an **offline-first** electrical engineering companion for NEC 2023 and NEC 2026 conduit fill and feeder voltage-drop calculations:

- **Zero Mandatory Account:** All core calculators, custom wire presets, CSV/take-off exports, and Room database archives work locally on your device without creating an account.
- **No Behavioral Ads or Trackers:** AmpForge contains zero advertising SDKs, zero third-party ad networks, and zero cross-app tracking.
- **Zero Sensitive Runtime Permissions:** AmpForge does not request location, contacts, microphone, call log, or continuous background sensors.

---

## 2. Optional Features & Data Processing

### A. Optional Crew Cloud Sync (Google Sign-In & Cloud Firestore)
If you choose to sign in via **Settings & Crew Cloud Sync**:
- Authentication uses **Google Credential Manager** and **Firebase Authentication** (tenant-isolated Identity Platform workspace `ampforge-xeet9`).
- Your explicitly synced conduit jobs, feeder runs, and presets are stored in your private user path inside Cloud Firestore (`ampforge` database).
- **In-App Deletion:** You may permanently delete both your synced cloud documents and your Firebase Auth account at any time using **Delete Cloud Account & Synced Data** inside Settings. Local Room database files on your device remain intact unless you uninstall the app or clear app storage.

### B. Optional AI Panel & Spec Extractor (Firebase AI Logic)
When you tap **Extract & Audit NEC 2026**:
- Only the panel schedule text and optional estimator sheet image you explicitly attach are transmitted to **Firebase AI Logic** (`gemini-2.5-flash`) to parse wire gauges, raceway sizes, and NEC derating notes.
- If offline or unprovisioned, AmpForge falls back immediately to a local deterministic parser on-device with zero network calls.

### C. Google Play Billing
In-app subscriptions (`ampforge_pro_monthly`, `ampforge_pro_yearly`) and lifetime unlocks (`ampforge_pro_lifetime`) are processed exclusively by **Google Play**. Northfield Software LTD never receives or stores your payment card or bank account details.

---

## 3. Data Retention & Contact

Local jobsite records stay on your device under your control. Cloud sync records remain until you delete them in Settings or contact `maanindersinghsidhu@gmail.com` for support.
