# Datenschutzrichtlinie — AmpForge

**Gültigkeitsdatum:** 27. Dezember 2026  
**Entwickler:** Northfield Software LTD (89 Queens Head Road, Birmingham, UK)  
**Kontakt:** `maanindersinghsidhu@gmail.com`  
**Anwendungs-ID:** `com.northfield.ampforge`

---

## 1. Lokale Datenschutzarchitektur

AmpForge ist als **Offline-first** Elektroingenieur-Begleiter für NEC 2023 und NEC 2026 Rohrfüllungs- und Zuleitungs-Spannungsabfallberechnungen konzipiert:

- **Kein obligatorisches Konto:** Alle Kernrechner, benutzerdefinierten Kabelvoreinstellungen, CSV-/Materialauszugsexporte und Room-Datenbankarchive arbeiten lokal auf Ihrem Gerät, ohne ein Konto zu erstellen.
- **Keine Verhaltenswerbung oder Tracker:** AmpForge enthält keine Werbe-SDKs, keine Werbenetzwerke von Drittanbietern und kein Cross-App-Tracking.
- **Keine sensiblen Laufzeitberechtigungen:** AmpForge fordert weder Standort, Kontakte, Mikrofon, Anrufliste noch kontinuierliche Hintergrundsensoren an.

---

## 2. Optionale Funktionen & Datenverarbeitung

### A. Optionale Team-Cloud-Synchronisierung (Google-Anmeldung & Cloud Firestore)
Wenn Sie sich über **Einstellungen & Team-Cloud-Synchronisierung** anmelden:
- Die Authentifizierung erfolgt über **Google Credential Manager** und **Firebase Authentication** (mandantenisolierten Identity Platform Arbeitsbereich `ampforge-xeet9`).
- Ihre explizit synchronisierten Rohraufträge, Zuleitungsstrecken und Voreinstellungen werden in Ihrem privaten Benutzerpfad in Cloud Firestore (`ampforge`-Datenbank) gespeichert.
- **In-App-Löschung:** Sie können sowohl Ihre synchronisierten Cloud-Dokumente als auch Ihr Firebase-Auth-Konto jederzeit dauerhaft über **Cloud-Konto & synchronisierte Daten löschen** in den Einstellungen löschen. Lokale Room-Datenbankdateien auf Ihrem Gerät bleiben erhalten, es sei denn, Sie deinstallieren die App oder löschen den App-Speicher.

### B. Optionaler KI-Tafel- & Spezifikationsextraktor (Firebase AI Logic)
Wenn Sie auf **NEC 2026 extrahieren & prüfen** tippen:
- Nur der Verteilerplantext und das optionale Kalkulationsfoto, das Sie explizit anhängen, werden an **Firebase AI Logic** (`gemini-2.5-flash`) übermittelt, um Leiterquerschnitte, Rohrabmessungen und NEC-Reduktionsfaktor-Notizen zu analysieren.
- Wenn offline oder nicht konfiguriert, greift AmpForge sofort auf einen lokalen deterministischen Parser auf dem Gerät ohne Netzwerkaufrufe zurück.

### C. Google Play Billing
In-App-Abonnements (`ampforge_pro_monthly`, `ampforge_pro_yearly`) und lebenslange Freischaltungen (`ampforge_pro_lifetime`) werden ausschließlich von **Google Play** abgewickelt. Northfield Software LTD erhält oder speichert niemals Ihre Zahlungskarten- oder Bankdaten.

---

## 3. Datenaufbewahrung & Kontakt
Lokale Baustellendatensätze verbleiben unter Ihrer Kontrolle auf Ihrem Gerät. Cloud-Synchronisierungsdatensätze verbleiben, bis Sie sie in den Einstellungen löschen oder `maanindersinghsidhu@gmail.com` für Support kontaktieren.
