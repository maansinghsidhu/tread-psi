# TreadPsi — Offline Reifendruck, Übersetzungsmatrix &amp; Wachs-Log

**TreadPsi** (`com.northfield.treadpsi`) ist ein präzises Radsport-Telemetrie-Instrument aus nativem Kotlin, Jetpack Compose und Material 3. Entwickelt für Rennrad-, Gravel-, MTB- und Pendler-Radfahrer, die exakte Reifendruckphysik, Übersetzungs- und Trittfrequenztabellen sowie Heißwachs-Wartung ohne erzwungene Konten, Werbung oder Abos suchen.

## Hauptfunktionen

### Kostenlose Stufe (100% Offline, Keine Werbung, Kein Anmeldezwang)
- **Reifendruck-Arbeitsplatz**: Berechnet Gewichtsverteilung, Karkassenausdehnung, Aufstandsflächengeometrie (`700c`, `650b`, `29"`, `27.5"`, `26"`, `20"`), Steifigkeit und ETRTO Hookless-Sicherheitslimits (`72,5 PSI / 5,0 Bar`).
- **Übersetzungs- &amp; Geschwindigkeitsmatrix**: Interaktive `1x`- und `2x`-Tabellen für Kettenblätter und Kassetten mit Übersetzung, Entfaltung, Sheldon Brown Gain Ratio, Geschwindigkeit und Kreuzketten-Warnungen.
- **Kettenwachs-Kilometerzähler**: Ein-Tipp-Kilometererfassung mit Umwelt-Verschleißfaktoren (`Trocken`, `Staubig`, `Nass`, `Schlamm`) und formelsicherem CSV-Export.
- **Jetpack Glance Startbildschirm-Widget &amp; Shortcut**: Aktiver Reifendruck und Wachs-Countdown direkt auf dem Homescreen.

### TreadPsi Pro (Google Play Billing v8)
- **KI-Reifenflanken- &amp; Kassetten-Scanner** (`Gemini 2.5 Flash`): Importiere ein Reifen- oder Kassettenfoto über den berechtigungsfreien Android Foto-Picker, um ETRTO-Breiten und Zähne automatisch zu erkennen.
- **Unbegrenzte Multi-Bike-Garage &amp; Doppelketten-Rotation** (`Kette A` ↔ `Kette B`).
- **Druckbarer Oberrohr-Spickzettel**: Exportiere Druck- und Übersetzungsaufkleber als PDF.
- **Optionaler Multi-Device Cloud-Sync**: Google Sign-In &amp; isoliertes Cloud Firestore-Backup.

## Datenschutz &amp; Architektur
- **Keine sensiblen Berechtigungen**: Verwendet den berechtigungsfreien Android Foto-Picker.
- **Offline-First Lokaler Speicher**: Room SQLite + Jetpack DataStore.
- **13 Sprachen unterstützt**: Deutsch, Englisch, Spanisch, Portugiesisch (Brasilien), Französisch, Italienisch, Japanisch, Koreanisch, Chinesisch (vereinfacht), Hindi, Indonesisch, Türkisch und Arabisch (RTL).

## Lizenz &amp; Entwickler
Lizenziert unter Apache-2.0 — **Northfield Software LTD** (`maanindersinghsidhu@gmail.com`).
Siehe [PRIVACY_POLICY.de.md](PRIVACY_POLICY.de.md) für vollständige Datenschutzdetails.