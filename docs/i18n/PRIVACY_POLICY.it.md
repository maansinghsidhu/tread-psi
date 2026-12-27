# Informativa sulla Privacy — TreadPsi

**Data di entrata in vigore:** 27 dicembre 2026  
**Sviluppatore:** Northfield Software LTD (Maani Singh)  
**Indirizzo Registrato:** 89 Queens Head Road, Birmingham, Regno Unito  
**Email di Contatto:** maanindersinghsidhu@gmail.com  
**ID Pacchetto:** `com.northfield.treadpsi`

## 1. Promessa di Privacy Offline-First
TreadPsi è progettato per funzionare al 100% offline per il calcolatore della pressione dei pneumatici, la matrice dei rapporti e l'odometro della cera a caldo.
- **Zero Pubblicità e SDK di Analisi di Terze Parti:** TreadPsi non contiene SDK pubblicitari, tracker comportamentali o beacon di telemetria.
- **Zero Permessi di Runtime Sensibili:** TreadPsi non richiede permessi di posizione, contatti, microfono, fotocamera o archiviazione estesa. Quando si importa una foto per lo scanner IA opzionale, TreadPsi utilizza il selettore foto Android a zero permessi, garantendo l'accesso esclusivamente alla singola immagine selezionata.

## 2. Dati Memorizzati Localmente sul Dispositivo
I profili delle bici, i pesi, la geometria dei cerchi e dei pneumatici, i denti della trasmissione, i registri della cera e le preferenze vengono salvati localmente in un database Room SQLite sul dispositivo e in Jetpack DataStore. È possibile esportare i dati come backup CSV o JSON oppure eliminare bici e registri in qualsiasi momento all'interno dell'app.

## 3. Servizi Pro Opzionali
Se si sceglie di utilizzare le funzioni opzionali di TreadPsi Pro:
- **Google Play Billing:** Gli abbonamenti e gli sblocchi a vita sono gestiti direttamente da Google Play. TreadPsi non vede né memorizza mai i numeri di carta di pagamento.
- **Scanner IA per Pneumatici e Trasmissione (Pro):** Le foto selezionate vengono inviate direttamente a Firebase AI Logic (`gemini-2.5-flash`) esclusivamente per estrarre le specifiche del pneumatico e della trasmissione nel profilo della bici attiva.
- **Sincronizzazione Cloud Opzionale (Pro):** Effettuando l'accesso volontario con Google Credential Manager nelle Impostazioni, i profili del garage e i registri della cera vengono crittografati in transito e archiviati in un database Cloud Firestore isolato (`fleet-03-maani` / `tread-psi`) associato esclusivamente al proprio ID utente (`/users/{uid}/...`). È possibile uscire o interrompere la sincronizzazione in qualsiasi momento.

## 4. Cancellazione dei Dati e Supporto
Per richiedere la cancellazione dei dati sincronizzati sul cloud o per qualsiasi domanda sulla privacy, contattare **maanindersinghsidhu@gmail.com** o scrivere a Northfield Software LTD, 89 Queens Head Road, Birmingham, UK.
