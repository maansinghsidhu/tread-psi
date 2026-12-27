# TreadPsi — Pression des Pneus, Matrice de Braquets et Suivi de Cire

**TreadPsi** (`com.northfield.treadpsi`) est un instrument de télémétrie cycliste de précision développé en Kotlin natif, Jetpack Compose et Material 3. Conçu pour les cyclistes sur route, gravel, VTT et urbains recherchant une physique de pression exacte, des tables de braquets et un suivi de cire fondue sans comptes obligatoires, publicités ou verrouillage d'abonnement.

## Fonctionnalités clés

### Version Gratuite (100% Hors Ligne, Zéro Pub, Zéro Connexion)
- **Atelier de Pression des Pneus** : Modèle la répartition des poids, l'expansion de la carcasse, la géométrie de contact (`700c`, `650b`, `29"`, `27.5"`, `26"`, `20"`), la rigidité et le plafond de sécurité hookless ETRTO (`72,5 PSI / 5,0 Bar`).
- **Matrice de Braquets et Vitesse** : Tables interactives `1x` et `2x` affichant rapport, pouces de développement, gain Sheldon Brown, vitesse par cadence et alertes de croisement de chaîne.
- **Odomètre de Cire de Chaîne** : Enregistrement rapide des sorties avec multiplicateurs d'usure environnementale (`Sec`, `Poussière`, `Mouillé`, `Boue`) et export CSV sécurisé.
- **Widget d'Écran d'Accueil et Raccourci** : Pression active et compte à rebours de cire directement sur l'écran d'accueil.

### TreadPsi Pro (Google Play Billing v8)
- **Lecteur IA de Flanc et Cassette** (`Gemini 2.5 Flash`) : Importez une photo de pneu ou de cassette via le sélecteur Android sans permission pour renseigner les largeurs ETRTO et dentures.
- **Garage Multi-Vélo Illimité et Rotation de Double Chaîne** (`Chaîne A` ↔ `Chaîne B`).
- **PDF Anti-sèche pour Tube Horizontal** : Exprimez vos autocollants de pression et braquets.
- **Synchronisation Cloud Optionnelle** : Connexion Google et sauvegarde Cloud Firestore isolée.

## Confidentialité et Architecture
- **Zéro Permission Sensible** : Utilise le sélecteur de photos sans permission d'Android.
- **Stockage Local Hors Ligne** : Room SQLite + Jetpack DataStore.
- **13 Langues Prises en Charge** : Français, anglais, espagnol, portugais du Brésil, allemand, italien, japonais, coréen, chinois simplifié, hindi, indonésien, turc et arabe (RTL).

## Licence et Développeur
Sous licence Apache-2.0 — **Northfield Software LTD** (`maanindersinghsidhu@gmail.com`).
Consultez [PRIVACY_POLICY.fr.md](PRIVACY_POLICY.fr.md) pour les détails complets de confidentialité.