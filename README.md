# AmpForge (`com.northfield.ampforge`)

**AmpForge** is an offline-first professional electrical trade companion engineered specifically for commercial electricians, estimators, and inspectors. Built strictly to the **National Electrical Code (NEC 2023 & 2026)** standards, AmpForge eliminates cumbersome lookup tables and keyboard clutter with a high-contrast industrial blueprint interface and an interactive cross-sectional conduit packing canvas.

---

## 🌟 Key Features

1. **Deterministic NEC Chapter 9 Engine**: Exact calculation of mixed-conductor cross-sectional fill percentages (40% for 3+ wires, 31% for 2 wires, 53% for 1 wire) referencing Table 1, Table 4, Table 5, Table 8, and Annex C.
2. **Live Jam-Ratio Hazard Alert**: Immediate detection and flagging of raceway jam ratios ($D/d$ between 2.8 and 3.2).
3. **Ambient & Bundling Derating**: Temperature and bundling correction factor calculator per NEC Table 310.15.
4. **Precision Feeder Voltage Drop Calculator**: Single-phase and three-phase AC/DC voltage drop computation utilizing exact Chapter 9 Table 9 impedance parameters ($R\cos\theta + X\sin\theta$) for Copper and Aluminum conductors across PVC, EMT, and rigid steel raceways.
5. **Interactive Conduit Packing Canvas (`Canvas`)**: Scaled cross-sectional rendering of THHN/XHHW conductor circles inside raceway walls.
6. **Native Android Superpowers**: Quick Settings Tile for one-tap conduit fill checks and Glance Home Widget displaying pinned raceway status.
7. **Two-Tier Monetization & Privacy**:
   - **Free Tier**: 100% offline-capable, zero login walls, zero ads, full NEC conduit & voltage-drop calculators.
   - **Pro Tier**: Firebase AI Logic panel schedule extraction, client/inspector PDF submittals, and secure multi-device Cloud Firestore sync.

---

## 📋 NEC Coverage Summary

| NEC Section / Table | Scope & Engineering Standard |
|--------------------|--------------------------------|
| **Chapter 9 Table 1** | Maximum percent of cross section of conduit and tubing for filling with conductors (1 wire 53%, 2 wires 31%, 3+ wires 40%). |
| **Chapter 9 Table 4** | Dimensions and percentage fill for EMT, IMC, RMC, and PVC raceways. |
| **Chapter 9 Table 5** | Dimensions of insulated conductors and fixture wires (THHN, THWN-2, XHHW-2). |
| **Chapter 9 Table 8** | Conductor properties (DC resistance at 75°C for bare and coated copper/aluminum). |
| **Chapter 9 Table 9** | AC resistance and reactance for 600V cables in raceways. |
| **Table 310.15(C)(1)** | Adjustment factors for more than three current-carrying conductors in a raceway or cable. |

---

## 🛠️ Build & Contribution Commands

AmpForge is built with **Kotlin, Jetpack Compose, Material 3, and Room**, targeting `compileSdk 35` and `minSdk 26`.

- **Run JVM Unit & Robolectric Tests**:
  ```bash
  ./gradlew testDebugUnitTest
  ```
- **Assemble FOSS Debug APK**:
  ```bash
  ./gradlew assembleFossDebug
  ```
- **Assemble Google Play Release AAB**:
  ```bash
  ./gradlew bundlePlayRelease
  ```

---

## 🔒 Privacy Guarantee
AmpForge requires **zero sensitive runtime permissions**. All local conduit calculations and Room database worksheets remain strictly on-device. Cloud backup and Firebase AI features are strictly opt-in under Settings.

---

## 📄 License
Licensed under the **Apache License 2.0**. Copyright © 2026 Northfield Software LTD. See [LICENSE](file:///D:/App_Factory/apps/ampforge/LICENSE) for details.
