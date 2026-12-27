# AmpForge (`ampforge`) — Bespoke Commercial Google Play Specification

- **Global Portfolio Number:** App #1 of 150 (Wave 1 · Position #1/30)
- **Package ID:** `com.northfield.ampforge`
- **Google Play Title (`<= 30` chars):** `AmpForge: Conduit & Wire Calc`
- **Cluster & Pillar:** `A1` — MEP Trades: Electrical, HVAC, Plumbing, Refrigeration & Solar Installers (Pillar A — Field Trade & Solo-Business Estimators/Inspectors)
- **Research Rubric Score:** **94/100**
- **Firebase Blaze Project:** `fleet-02-maani`
- **Identity Platform Auth Tenant ID (`FIREBASE_TENANT_ID`):** `ampforge-xeet9`
- **Named Cloud Firestore Database ID (`FIRESTORE_DATABASE_ID`):** `ampforge`
- **Privacy Policy URL:** `https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#ampforge`

---

## 1. Market Research & Competitor Gap Evidence
- **Value Proposition:** NEC conduit fill, wire gauge & voltage-drop field quoter without ads or keyboard clutter
- **Competitor Gap Verified:** Play Store incumbents like ConduitLab, Conduit Fill & Electrical Calc, and Southwire Conduit Fill Calc suffer from keyboard/nav-bar overlap blocking input fields, outdated 2011/2014 NEC editions instead of 2023/2026 tables, intrusive banner/interstitial ads on job sites, and recurring subscriptions locking PDF/submittal exports.
- **Primary ASO Keyword:** `conduit fill calculator`
- **Secondary ASO Keywords:** `electrical wire size calculator`, `voltage drop calculator nec`, `electrician conduit calculator`

## 2. Strictly Bespoke UX & Visual Identity (ZERO Starter Templates Allowed)
- **UX Navigation Paradigm (Build Ground-Up):** **Split-Pane Field Clipboard**
- **Design Archetype:** High-Contrast Industrial Blueprint
- **Verified Light/Dark Brand Palette (`>= 4.5:1` WCAG Contrast):**
  - Light Surface: `#F6F7F9` · Dark Surface: `#0F1419`
  - Primary Accent: `#E65100` · Secondary Accent: `#1E88E5`
- **Typography Pairing:** Space Grotesk (Display/Headers) + JetBrains Mono (Tabular NEC/Ampacity Readouts) (use `fontFeatureSettings = "tnum"` on all numeric metrics/calculators).
- **Signature Custom Compose `Canvas` / Interactive Control:** Interactive cross-sectional conduit packing canvas rendering scaled THHN/XHHW conductor circles inside EMT/PVC/RMC wall thickness with live jam-ratio hazard band and drag-to-scrub cable length voltage-drop slider.
- **Native Android Superpower:** Quick Settings Tile ('Quick Conduit Fill') for one-tap launch from anywhere + Glance Home Widget displaying pinned jobsite raceway size and fill percentage
- **Permissions Policy:** None (zero sensitive runtime permissions; use zero-permission Android Photo Picker where image import is needed)

## 3. Core Pure-Kotlin Domain Engine
Deterministic NEC 2023/2026 Chapter 9 Table 1/4/5/8 & Annex C engine computing exact mixed-conductor cross-sectional fill percentages (40% 3+ wires, 31% 2 wires, 53% 1 wire), jam-ratio (D/d between 2.8 and 3.2) alerts, ambient & bundling derating (Table 310.15), and single/three-phase AC/DC voltage drop using exact Chapter 9 Table 9 impedance (R*cos(theta) + X*sin(theta)) for Cu/Al conductors in PVC, EMT, and steel raceways.

## 4. Two-Tier Commercial Value & Monetization (Google Play Billing Library v8)

### Generous Free Tier (100% Offline-Capable, Zero Forced Login, Zero Ads)
- 100% offline NEC 2023/2026 conduit fill, wire gauge, and 3%/5% voltage-drop calculator with zero login wall and zero ads
- Interactive cross-sectional conduit packing canvas with live jam-ratio warning indicator and keyboard-safe numeric keypad
- Full single-job conductor bundle & feeder run worksheet saved locally in Room database
- Instant plain-text & CSV material take-off share for supply-house counter orders

### High-Converting Paid Pro Tier (`com.android.billingclient:billing-ktx:8.0.0`)
- **Play Billing Product IDs & Pricing:**
  - Monthly Subscription (`ampforge_pro_monthly`): `$4.99/mo`
  - Annual Subscription (`ampforge_pro_yearly`): `$34.99/yr` *(highlighted best-value plan)*
  - Lifetime One-Time Unlock (`ampforge_pro_lifetime`): `$69.99`
- **Pro Features:**
- Firebase AI Logic (gemini-2.5-flash) spec-sheet/photo-to-feeder schedule parser and NEC compliance check
- Multi-device encrypted cloud backup & crew sync via Firebase Auth + Cloud Firestore
- Branded client/inspector-ready PDF submittal with conduit cross-section diagram and voltage-drop breakdown
- Unlimited multi-job project archive, custom utility/vendor wire presets, and side-by-side Cu vs. Al cost/ampacity matrix
- **Firebase AI Logic (`com.google.firebase:firebase-ai` -> `gemini-2.5-flash`):**
  Photo/panel-schedule extraction via Firebase AI Logic (gemini-2.5-flash) structured JSON: snap or import a handwritten estimator sheet or spec table photo to auto-populate conductor counts, insulation types (THHN/XHHW-2), and feeder lengths, plus an AI NEC 2023/2026 derating & code-note compliance audit summary.
  *(Must support deterministic offline/CI preview fallback when `google-services.json` is absent in untrusted PR CI or device is offline, and live `Firebase.ai.generativeModel("gemini-2.5-flash")` when `google-services.json` is present!)*
- **Multi-Device Cloud Sync (Identity Platform Tenant + Named Firestore DB):**
  - Tenant-scoped `FirebaseAuth`: `FirebaseAuth.getInstance().apply { tenantId = BuildConfig.FIREBASE_TENANT_ID }` + Google Credential Manager sign-in (strictly optional in Settings/Sync — never block cold start!).
  - Named `FirebaseFirestore`: `FirebaseFirestore.getInstance(FirebaseApp.getInstance(), BuildConfig.FIRESTORE_DATABASE_ID)` syncing owner-scoped collections (`conduit_jobs`, `feeder_runs`, `custom_wire_presets`) under `/users/{uid}/records/<collection>/items/{docId}`, `/users/{uid}/backups/{docId}`, `/users/{uid}/preferences/{docId}`, and `/users/{uid}/ai_history/{docId}`.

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
- `.maestro/01-conduit-fill-mixed-wire.yaml`
- `.maestro/02-voltage-drop-feeder-calc.yaml`
- `.maestro/03-pro-preview-export-toggle.yaml`
