# AmpForge (`com.northfield.ampforge`)

**AmpForge** est un compagnon professionnel hors ligne pour le commerce électrique, conçu spécifiquement pour les électriciens commerciaux, les estimateurs et les inspecteurs. Construit strictement selon les normes du **Code Électrique National (NEC 2023 & 2026)**, AmpForge élimine les tableaux de correspondance fastidieux et l'encombrement du clavier grâce à une interface de plan industriel à haut contraste et un canevas interactif de remplissage de conduits.

---

## 🌟 Fonctionnalités Clés

1. **Moteur Déterministe NEC Chapitre 9** : Calcul exact des pourcentages de remplissage de section transversale de conducteurs mixtes (40 % pour 3 fils et plus, 31 % pour 2 fils, 53 % pour 1 fil) en référence aux Tableaux 1, 4, 5, 8 et à l'Annexe C.
2. **Alerte de Risque de Coincement en Direct** : Détection et signalement immédiats des rapports de coincement dans les chemins de câbles ($D/d$ entre 2,8 et 3,2).
3. **Correction Environnementale et de Regroupement** : Calculateur de facteurs de correction de température et de regroupement selon le Tableau NEC 310.15.
4. **Calculateur de Chute de Tension de Précision** : Calcul de la chute de tension CA/CC monophasée et triphasée utilisant les paramètres d'impédance exacts du Tableau 9 du Chapitre 9 ($R\cos\theta + X\sin\theta$) pour les conducteurs en Cuivre et Aluminium dans les conduits PVC, EMT et acier rigide.
5. **Canevas Interactif de Remplissage de Conduit (`Canvas`)** : Représentation à l'échelle des sections transversales des cercles de conducteurs THHN/XHHW à l'intérieur des parois des conduits.
6. **Superpouvoirs Android Natifs** : Vignette de paramètres rapides pour les vérifications de remplissage de conduit en un toque et widget d'écran d'accueil Glance affichant l'état du chemin de câbles épinglé.
7. **Monétisation à Deux Niveaux et Confidentialité** :
   - **Niveau Gratuit** : 100 % hors ligne, sans barrière de connexion, sans publicité, calculateurs complets de conduits et de chute de tension.
   - **Niveau Pro** : Extraction de tableaux électriques par Firebase AI Logic, soumissions PDF pour clients/inspecteurs et synchronisation sécurisée Cloud Firestore multi-appareils.

---

## 📋 Résumé de la Couverture NEC

| Section / Tableau NEC | Portée et Norme d'Ingénierie |
|-----------------------|------------------------------|
| **Chapitre 9 Tableau 1** | Pourcentage maximal de section transversale de conduit et de tube pour le remplissage avec des conducteurs (1 fil 53 %, 2 fils 31 %, 3+ fils 40 %). |
| **Chapitre 9 Tableau 4** | Dimensions et pourcentage de remplissage pour les conduits EMT, IMC, RMC et PVC. |
| **Chapitre 9 Tableau 5** | Dimensions des conducteurs isolés et fils de luminaires (THHN, THWN-2, XHHW-2). |
| **Chapitre 9 Tableau 8** | Propriétés des conducteurs (résistance CC à 75 °C pour cuivre/aluminium nu et revêtu). |
| **Chapitre 9 Tableau 9** | Résistance CA et réactivité pour câbles 600V en chemins de câbles. |
| **Tableau 310.15(C)(1)** | Facteurs d'ajustement pour plus de trois conducteurs transportant du courant dans un conduit ou câble. |

---

## 🛠️ Commandes de Build et de Contribution

AmpForge est développé avec **Kotlin, Jetpack Compose, Material 3 et Room**, ciblant `compileSdk 35` et `minSdk 26`.

- **Exécuter les Tests Unitaires JVM et Robolectric** :
  ```bash
  ./gradlew testDebugUnitTest
  ```
- **Assembler l'APK de Débogage FOSS** :
  ```bash
  ./gradlew assembleFossDebug
  ```
- **Assembler l'AAB de Version Google Play** :
  ```bash
  ./gradlew bundlePlayRelease
  ```

---

## 🔒 Garantie de Confidentialité

AmpForge ne requiert **aucune autorisation d'exécution sensible**. Tous les calculs de conduits locaux et les feuilles de calcul Room restent strictement sur l'appareil. La sauvegarde cloud et les fonctionnalités d'IA Firebase sont strictement optionnelles dans les Paramètres.

---

## 📄 Licence

Sous licence **Apache License 2.0**. Copyright © 2026 Northfield Software LTD. Voir [LICENSE](file:///D:/App_Factory/apps/ampforge/LICENSE) pour plus de détails.