# Informativa sulla privacy — AmpForge

**Data di entrata in vigore:** 27 dicembre 2026  
**Sviluppatore:** Northfield Software LTD (89 Queens Head Road, Birmingham, Regno Unito)  
**Contatto:** `maanindersinghsidhu@gmail.com`  
**ID applicazione:** `com.northfield.ampforge`

---

## 1. Architettura della privacy Local-First

AmpForge è progettato come un compagno di ingegneria elettrica **offline-first** per calcoli di riempimento condotti NEC 2023 e NEC 2026 e caduta di tensione degli alimentatori:

- **Nessun account obbligatorio:** Tutti i calcolatori principali, i preset di cavi personalizzati, le esportazioni CSV/computo e gli archivi del database Room funzionano localmente sul tuo dispositivo senza creare un account.
- **Nessun annuncio comportamentale o tracker:** AmpForge non contiene SDK pubblicitari, reti pubblicitarie di terze parti e tracciamento tra app.
- **Zero permessi di runtime sensibili:** AmpForge non richiede posizione, contatti, microfono, registro chiamate o sensori di background continui.

---

## 2. Funzionalità opzionali ed elaborazione dei dati

### A. Sincronizzazione cloud team opzionale (Google Sign-In & Cloud Firestore)
Se scegli di accedere tramite **Impostazioni e sincronizzazione cloud team**:
- L'autenticazione utilizza **Google Credential Manager** e **Firebase Authentication** (spazio di lavoro Identity Platform isolato dal tenant `ampforge-xeet9`).
- I lavori di condotto, le linee di alimentazione e i preset esplicitamente sincronizzati sono memorizzati nel tuo percorso utente privato all'interno di Cloud Firestore (database `ampforge`).
- **Eliminazione in-app:** Puoi eliminare permanentemente sia i documenti cloud sincronizzati che il tuo account Firebase Auth in qualsiasi momento utilizzando **Elimina account cloud e dati sincronizzati** nelle Impostazioni. I file del database Room locali sul tuo dispositivo rimangono intatti a meno che tu non disinstalli l'app o cancelli la memoria dell'app.

### B. Estrattore opzionale di quadri e specifiche IA (Firebase AI Logic)
Quando tocchi **Estrai e verifica NEC 2026**:
- Solo il testo dello schema del quadro e la foto del foglio di preventivo opzionale che alleghi esplicitamente vengono trasmessi a **Firebase AI Logic** (`gemini-2.5-flash`) per analizzare sezioni dei cavi, dimensioni delle canaline e note di derating NEC.
- Se offline o non configurato, AmpForge passa immediatamente a un parser NEC deterministico locale sul dispositivo senza chiamate di rete.

### C. Google Play Billing
Gli abbonamenti in-app (`ampforge_pro_monthly`, `ampforge_pro_yearly`) e lo sblocco a vita (`ampforge_pro_lifetime`) sono elaborati esclusivamente da **Google Play**. Northfield Software LTD non riceve né memorizza mai i dettagli della tua carta di pagamento o del conto bancario.

---

## 3. Conservazione dei dati e contatti
I record di cantiere locali rimangono sul tuo dispositivo sotto il tuo controllo. I record di sincronizzazione cloud rimangono finché non li elimini nelle Impostazioni o contatti `maanindersinghsidhu@gmail.com` per ricevere supporto.
