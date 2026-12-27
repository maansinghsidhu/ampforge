# Politique de Confidentialité — AmpForge

**Date d'entrée en vigueur :** 27 décembre 2026  
**Développeur :** Northfield Software LTD (89 Queens Head Road, Birmingham, R-U)  
**Contact :** `maanindersinghsidhu@gmail.com`  
**ID de l'application :** `com.northfield.ampforge`

---

## 1. Architecture de Confidentialité Local-First

AmpForge est conçu comme un compagnon d'ingénierie électrique **local-first** (priorité au local) pour les calculs de remplissage de conduits et de chute de tension des alimentateurs NEC 2023 et NEC 2026 :

- **Zéro Compte Obligatoire :** Tous les calculateurs principaux, préréglages de câbles personnalisés, exportations CSV/métrés et archives de bases de données Room fonctionnent localement sur votre appareil sans création de compte.
- **Aucune Publicité Comportementale ni Traceur :** AmpForge ne contient aucun SDK publicitaire, aucun réseau publicitaire tiers et aucun suivi inter-applications.
- **Zéro Autorisation Sensible à l'Exécution :** AmpForge ne demande ni la localisation, ni les contacts, ni le microphone, ni l'historique des appels, ni de capteurs d'arrière-plan continus.

---

## 2. Fonctionnalités Optionnelles et Traitement des Données

### A. Synchronisation Cloud Optionnelle pour Équipe (Google Sign-In & Cloud Firestore)
Si vous choisissez de vous connecter via **Paramètres et Sync Cloud** :
- L'authentification utilise **Google Credential Manager** et **Firebase Authentication** (espace de travail Identity Platform isolé par locataire `ampforge-xeet9`).
- Vos chantiers de conduits, parcours d'alimentateurs et préréglages explicitement synchronisés sont stockés dans votre répertoire utilisateur privé au sein de Cloud Firestore (base de données `ampforge`).
- **Suppression dans l'Application :** Vous pouvez supprimer définitivement vos documents cloud synchronisés ainsi que votre compte Firebase Auth à tout moment via **Supprimer le Compte Cloud et les Données** dans les Paramètres. Les fichiers de base de données Room locaux sur cet appareil sont conservés, sauf si vous désinstallez l'application ou effacez son stockage.

### B. Extracteur Optionnel de Tableaux et Devis par IA (Firebase AI Logic)
Lorsque vous appuyez sur **Extraire et Auditer NEC 2026** :
- Seuls le texte du tableau électrique et la photo optionnelle de la feuille de devis que vous joignez explicitement sont transmis à **Firebase AI Logic** (`gemini-2.5-flash`) pour analyser les calibres de fils, les tailles de conduits et les notes de déclassement NEC.
- En mode hors ligne ou non configuré, AmpForge bascule immédiatement sur un analyseur déterministe local sur l'appareil sans aucun appel réseau.

### C. Facturation Google Play
Les abonnements intégrés (`ampforge_pro_monthly`, `ampforge_pro_yearly`) et les déblocages à vie (`ampforge_pro_lifetime`) sont traités exclusivement par **Google Play**. Northfield Software LTD ne reçoit ni ne stocke jamais les détails de votre carte de paiement ou de votre compte bancaire.

---

## 3. Conservation des Données et Contact

Les enregistrements de chantiers locaux restent sur votre appareil sous votre contrôle. Les enregistrements de synchronisation cloud persistent jusqu'à ce que vous les supprimiez dans les Paramètres ou que vous contactiez `maanindersinghsidhu@gmail.com` pour obtenir de l'aide.