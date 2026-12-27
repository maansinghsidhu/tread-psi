# Politique de Confidentialité — TreadPsi

**Date d'entrée en vigueur :** 27 décembre 2026  
**Développeur :** Northfield Software LTD (Maani Singh)  
**Adresse enregistrée :** 89 Queens Head Road, Birmingham, Royaume-Uni  
**E-mail de contact :** maanindersinghsidhu@gmail.com  
**ID du paquet :** `com.northfield.treadpsi`

## 1. Engagement de Confidentialité Hors Ligne
TreadPsi est conçu pour fonctionner 100% hors ligne pour son calculateur de pression, sa matrice de braquets et son odomètre de cire.
- **Zéro Publicité et SDK de Suivi :** TreadPsi ne contient aucun SDK publicitaire ni traqueur comportemental.
- **Zéro Permission Sensible :** TreadPsi ne demande aucune localisation, contact, micro, caméra ou stockage étendu. Lors de l'importation d'une photo pour le scanner IA optionnel, il utilise le sélecteur de photos sans permission d'Android pour n'accéder qu'à l'image choisie.

## 2. Données Stockées Localement sur Votre Appareil
Vos profils de vélos, poids, géométrie de jantes et pneus, dentures, suivis de cire et préférences sont enregistrés localement dans une base de données Room SQLite et Jetpack DataStore. Vous pouvez exporter vos données sous forme de sauvegardes CSV ou JSON ou supprimer des vélos à tout moment.

## 3. Services Pro Optionnels
Si vous choisissez d'utiliser les fonctionnalités optionnelles de TreadPsi Pro :
- **Google Play Billing :** Les abonnements sont traités directement par Google Play. TreadPsi ne voit ni ne stocke jamais les numéros de carte de paiement.
- **Lecteur IA de Flanc et Transmission (Pro) :** Les photos sélectionnées sont envoyées directement à Firebase AI Logic (`gemini-2.5-flash`) uniquement pour extraire les spécifications vers votre profil de vélo actif.
- **Synchronisation Cloud Optionnelle (Pro) :** Si vous vous connectez volontairement avec Google dans les réglages, vos données sont chiffrées et stockées dans une base de données Cloud Firestore isolée (`fleet-03-maani` / `tread-psi`) liée exclusivement à votre ID utilisateur (`/users/{uid}/...`). Vous pouvez vous déconnecter ou arrêter la synchronisation à tout moment.

## 4. Suppression des Données et Support
Pour demander la suppression des données synchronisées dans le cloud ou poser une question de confidentialité, contactez **maanindersinghsidhu@gmail.com** ou écrivez à Northfield Software LTD, 89 Queens Head Road, Birmingham, Royaume-Uni.