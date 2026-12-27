# Datenschutzerklärung — TreadPsi

**Gültig ab:** 27. Dezember 2026  
**Entwickler:** Northfield Software LTD (Maani Singh)  
**Registrierte Anschrift:** 89 Queens Head Road, Birmingham, Vereinigtes Königreich  
**Kontakt-E-Mail:** maanindersinghsidhu@gmail.com  
**Paket-ID:** `com.northfield.treadpsi`

## 1. Offline-First Datenschutzversprechen
TreadPsi wurde entwickelt, um für den Reifendruckrechner, die Übersetzungsmatrix und das Kettenwachs-Log zu 100% offline zu funktionieren.
- **Keine Werbung &amp; keine Tracking-SDKs:** TreadPsi enthält keine Werbe-SDKs oder Verhaltens-Tracker.
- **Keine sensiblen Berechtigungen:** TreadPsi fordert weder Standort, Kontakte, Mikrofon, Kamera noch allgemeinen Speicherzugriff an. Beim Importieren eines Fotos für den optionalen KI-Scanner wird der berechtigungsfreie Android Foto-Picker verwendet, sodass nur auf das von Ihnen ausgewählte Bild zugegriffen wird.

## 2. Lokal auf Ihrem Gerät gespeicherte Daten
Ihre Fahrradprofile, Fahrer-/Radgewichte, Felgen- und Reifengeometrien, Kettenblatt-/Ritzeldaten, Wachsprotokolle und Einstellungen werden lokal in einer Room SQLite-Datenbank und im Jetpack DataStore gespeichert. Sie können Ihre Daten jederzeit als CSV- oder JSON-Backups exportieren oder Fahrräder löschen.

## 3. Optionale Pro-Dienste
Wenn Sie sich für die Nutzung optionaler TreadPsi Pro-Funktionen entscheiden:
- **Google Play Billing:** Abonnements und Lifetime-Freischaltungen werden direkt über Google Play abgewickelt. TreadPsi sieht oder speichert niemals Zahlungskartennummern.
- **KI-Flanken- &amp; Antriebsscanner (Pro):** Ausgewählte Fotos werden direkt an Firebase AI Logic (`gemini-2.5-flash`) gesendet, ausschließlich um Reifen- und Antriebsspezifikationen für Ihr aktives Fahrradprofil zu extrahieren.
- **Optionaler Cloud-Sync (Pro):** Wenn Sie sich in den Einstellungen freiwillig mit Google anmelden, werden Ihre Garagendaten verschlüsselt und in einer mandantenisolierten Cloud Firestore-Datenbank (`fleet-03-maani` / `tread-psi`) gespeichert, die ausschließlich mit Ihrer Benutzer-ID (`/users/{uid}/...`) verknüpft ist. Sie können sich jederzeit abmelden oder den Sync stoppen.

## 4. Datenslöschung &amp; Support
Um die Löschung optionaler Cloud-synchronisierter Daten zu beantragen oder Datenschutzfragen zu stellen, kontaktieren Sie **maanindersinghsidhu@gmail.com** oder schreiben Sie an Northfield Software LTD, 89 Queens Head Road, Birmingham, UK.