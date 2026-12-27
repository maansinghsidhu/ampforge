# AmpForge (`com.northfield.ampforge`)

**AmpForge** è un compagno di impianti elettrici professionali offline-first progettato specificamente per elettricisti commerciali, preventivisti e ispettori. Costruito rigorosamente secondo gli standard del **National Electrical Code (NEC 2023 & 2026)**, AmpForge elimina ingombranti tabelle di consultazione e confusione di tastiera con un'interfaccia blueprint industriale ad alto contrasto e una tela interattiva di riempimento condotti a sezione trasversale.

---

## 🌟 Caratteristiche Principali

1. **Motore Deterministico NEC Capitolo 9**: Calcolo esatto delle percentuali di riempimento a sezione trasversale per conduttori misti (40% per 3+ fili, 31% per 2 fili, 53% per 1 filo) facendo riferimento alla Tabella 1, Tabella 4, Tabella 5, Tabella 8 e Appendice C.
2. **Avviso di Pericolo Rapporto di Inceppamento in Tempo Reale**: Rilevamento immediato e segnalazione dei rapporti di inceppamento della canalina ($D/d$ tra 2.8 e 3.2).
3. **Derating Ambientale e di Fascio**: Calcolatore del fattore di correzione per temperatura e raggruppamento secondo la Tabella NEC 310.15.
4. **Calcolatore di Precisione della Caduta di Tensione dell'Alimentatore**: Calcolo della caduta di tensione AC/DC monofase e trifase utilizzando parametri di impedenza esatti del Capitolo 9 Tabella 9 ($R\cos\theta + X\sin\theta$) per conduttori in rame e alluminio in canaline PVC, EMT e acciaio rigido.
5. **Tela Interattiva di Imballaggio Condotti (`Canvas`)**: Rendering in scala della sezione trasversale dei cerchi dei conduttori THHN/XHHW all'interno delle pareti della canalina.
6. **Superpoteri Nativi Android**: Quick Settings Tile per controlli rapidi del riempimento dei condotti con un solo tocco e Glance Home Widget che mostra lo stato della canalina fissata.
7. **Monetizzazione a Due Livelli e Privacy**:
   - **Livello Gratuito**: 100% compatibile offline, nessuna schermata di login obbligatoria, zero annunci, calcolatori completi di condotti e caduta di tensione NEC.
   - **Livello Pro**: Estrazione di schemi quadri Firebase AI Logic, presentazioni PDF per clienti/ispettori e sincronizzazione Cloud Firestore multi-dispositivo sicura.

---

## 📋 Riepilogo Copertura NEC

| Sezione / Tabella NEC | Ambito e Standard Ingegneristico |
|--------------------|--------------------------------|
| **Capitolo 9 Tabella 1** | Percentuale massima della sezione trasversale di condotti e tubi per il riempimento con conduttori (1 filo 53%, 2 fili 31%, 3+ fili 40%). |
| **Capitolo 9 Tabella 4** | Dimensioni e riempimento percentuale per canaline EMT, IMC, RMC e PVC. |
| **Capitolo 9 Tabella 5** | Dimensioni dei conduttori isolati e dei cavi per apparecchi (THHN, THWN-2, XHHW-2). |
| **Capitolo 9 Tabella 8** | Proprietà dei conduttori (resistenza DC a 75°C per rame e alluminio nudi e rivestiti). |
| **Capitolo 9 Tabella 9** | Resistenza AC e reattanza per cavi da 600V in canaline. |
| **Tabella 310.15(C)(1)** | Fattori di correzione per più di tre conduttori portatori di corrente in una canalina o cavo. |

---

## 🛠️ Comandi di Compilazione e Contributo

AmpForge è realizzato con **Kotlin, Jetpack Compose, Material 3 e Room**, mirato a `compileSdk 35` e `minSdk 26`.

- **Esegui test unitari JVM e Robolectric**:
  ```bash
  ./gradlew testDebugUnitTest
  ```
- **Assembla APK di debug FOSS**:
  ```bash
  ./gradlew assembleFossDebug
  ```
- **Assembla AAB di rilascio Google Play**:
  ```bash
  ./gradlew bundlePlayRelease
  ```

---

## 🔒 Garanzia di Privacy
AmpForge richiede **zero permessi di runtime sensibili**. Tutti i calcoli locali dei condotti e i fogli di lavoro del database Room rimangono rigorosamente sul dispositivo. Il backup su cloud e le funzionalità Firebase AI sono rigorosamente opzionali nelle Impostazioni.

---

## 📄 Licenza
Concesso in licenza sotto la **Licenza Apache 2.0**. Copyright © 2026 Northfield Software LTD. Vedere [LICENSE](file:///D:/App_Factory/apps/ampforge/LICENSE) per i dettagli.
