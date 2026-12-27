# AmpForge (`com.northfield.ampforge`)

**AmpForge** ist ein Offline-fähiger, professioneller Begleiter für das Elektrohandwerk, der speziell für gewerbliche Elektriker, Kalkulatoren und Prüfer entwickelt wurde. Streng nach den Standards des **National Electrical Code (NEC 2023 & 2026)** gebaut, beseitigt AmpForge umständliche Nachschlagewerke und Tastaturüberladung durch eine kontrastreiche industrielle Blaupause-Oberfläche und eine interaktive Querschnitts-Rohrpackungsleinwand.

---

## 🌟 Hauptmerkmale

1. **Deterministische NEC-Kapitel-9-Engine**: Exakte Berechnung von Füllprozentsätzen für gemischte Leiterquerschnitte (40 % bei 3+ Leitern, 31 % bei 2 Leitern, 53 % bei 1 Leiter) unter Bezugnahme auf Tabelle 1, Tabelle 4, Tabelle 5, Tabelle 8 und Anhang C.
2. **Live-Klemmenverhältnis-Gefahrenwarnung**: Sofortige Erkennung und Markierung von Kabelklemmverhältnissen ($D/d$ zwischen 2,8 und 3,2).
3. **Umgebungs- und Bündelungs-Reduktionsfaktor**: Temperatur- und Bündelungskorrekturfaktor-Rechner gemäß NEC-Tabelle 310.15.
4. **Präziser Zuleitungs-Spannungsabfallrechner**: Einphasige und dreiphasige AC/DC-Spannungsabfallberechnung unter Verwendung exakter Impedanzparameter aus Kapitel 9, Tabelle 9 ($R\cos\theta + X\sin\theta$) für Kupfer- und Aluminiumleiter in PVC-, EMT- und starren Stahlrohren.
5. **Interaktive Rohrpackungsleinwand (`Canvas`)**: Skalierte Querschnittsdarstellung von THHN/XHHW-Leiterkreisen in Rohrwandungen.
6. **Native Android-Superkräfte**: Schnellwechselfeld (Quick Settings Tile) für Ein-Klick-Rohrfüllungsprüfungen und Glance-Startbildschirm-Widget, das den angehefteten Rohrzustand anzeigt.
7. **Monetarisierung mit zwei Stufen & Datenschutz**:
   - **Kostenlose Stufe**: 100 % offline fähig, keine Anmeldewände, keine Werbung, vollständige NEC-Rohr- und Spannungsabfallrechner.
   - **Pro-Stufe**: Firebase AI Logic Verteilerplanextraktion, Kunden-/Prüfer-PDF-Einreichungen und sichere Cloud Firestore-Synchronisierung über mehrere Geräte hinweg.

---

## 📋 NEC-Abdeckungsübersicht

| NEC-Abschnitt / -Tabelle | Geltungsbereich & Engineering-Standard |
|--------------------|--------------------------------|
| **Kapitel 9 Tabelle 1** | Maximaler prozentualer Querschnitt von Rohren und Schläuchen zum Füllen mit Leitern (1 Leiter 53 %, 2 Leiter 31 %, 3+ Leiter 40 %). |
| **Kapitel 9 Tabelle 4** | Abmessungen und prozentuale Füllung für EMT-, IMC-, RMC- und PVC-Rohre. |
| **Kapitel 9 Tabelle 5** | Abmessungen von isolierten Leitern und Geräteleitungen (THHN, THWN-2, XHHW-2). |
| **Kapitel 9 Tabelle 8** | Leitereigenschaften (DC-Widerstand bei 75 °C für blankes und beschichtetes Kupfer/Aluminium). |
| **Kapitel 9 Tabelle 9** | Wechselstromwiderstand und -reaktanz für 600V-Kabel in Rohren. |
| **Tabelle 310.15(C)(1)** | Anpassungsfaktoren für mehr als drei stromführende Leiter in einem Rohr oder Kabel. |

---

## 🛠️ Build- & Beitragsbefehle

AmpForge wurde mit **Kotlin, Jetpack Compose, Material 3 und Room** entwickelt und zielt auf `compileSdk 35` und `minSdk 26` ab.

- **JVM-Unit- & Robolectric-Tests ausführen**:
  ```bash
  ./gradlew testDebugUnitTest
  ```
- **FOSS-Debug-APK erstellen**:
  ```bash
  ./gradlew assembleFossDebug
  ```
- **Google Play Release-AAB erstellen**:
  ```bash
  ./gradlew bundlePlayRelease
  ```

---

## 🔒 Datenschutzgarantie
AmpForge erfordert **null sensible Laufzeitberechnungen**. Alle lokalen Rohrrechnungen und Room-Datenbankarbeitsblätter verbleiben streng auf dem Gerät. Cloud-Backup und Firebase AI-Funktionen sind unter Einstellungen streng optional.

---

## 📄 Lizenz
Lizenziert unter der **Apache License 2.0**. Copyright © 2026 Northfield Software LTD. Weitere Einzelheiten finden Sie unter [LICENSE](file:///D:/App_Factory/apps/ampforge/LICENSE).
