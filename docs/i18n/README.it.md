# TreadPsi — Manuale e Documentazione (Italiano)

**TreadPsi** (`com.northfield.treadpsi`) è uno strumento di telemetria ciclistica di precisione offline, sviluppato con Kotlin nativo, Jetpack Compose e Material 3. Progettato per ciclisti su strada, gravel, MTB e commuter che richiedono una fisica accurata della pressione dei pneumatici, tabelle esatte di sviluppo metrico e cadenza, e un monitoraggio meticoloso della ceratura a caldo della catena, senza account forzati, pubblicità o abbonamenti bloccati sugli strumenti essenziali.

## Funzionalità Principali

### Versione Gratuita (100% Offline, Zero Pubblicità, Zero Accessi Forzati)
- **Banco di Lavoro Fisica Pressione Pneumatici**: Modella la distribuzione dei pesi anteriore/posteriore, l'espansione della carcassa in base alla larghezza interna del cerchio, la geometria dell'impronta a terra (`700c`, `650b`, `29"`, `27.5"`, `26"`, `20"`), la rigidità della carcassa e il blocco di sicurezza ETRTO hookless a `72.5 PSI / 5.0 Bar`.
- **Matrice Velocità e Sviluppo Metrico**: Tabelle interattive per trasmissioni `1x` e `2x` che mostrano rapporto, pollici di sviluppo, guadagno Sheldon Brown, velocità alla cadenza e avvisi di incrocio catena.
- **Odometro Cera a Caldo e Chilometraggio Catena**: Registrazione del chilometraggio in un solo tocco con moltiplicatori ambientali di usura (`Asciuttto`, `Polveroso`, `Bagnato`, `Fango`), registrazione dell'usura con calibro catena ed esportazione CSV sicura.
- **Widget Home Screen Jetpack Glance e Scorciatoia Rapida**: Pressione target anteriore/posteriore e conto alla rovescia per la ceratura direttamente sulla schermata iniziale.

### TreadPsi Pro (Google Play Billing v8)
- **Scanner IA per Fianco Pneumatico e Cassetta** (`Gemini 2.5 Flash`): Importa la foto di un fianco o di una cassetta tramite il selettore foto Android senza permessi per precompilare larghezze ETRTO, sicurezza hookless e denti.
- **Garage Multi-Bici Illimitato e Rotazione Doppia Catena** (`Catena A` ↔ `Catena B`).
- **Promemoria PDF Stampabile per Tubo Orizzontale**: Esporta adesivi con telemetria di pressione e rapporti.
- **Sincronizzazione Cloud Opzionale**: Accesso Google protetto e backup cloud su Cloud Firestore.

## Privacy e Architettura
- **Zero Permessi Sensibili**: Utilizza il selettore foto Android a zero permessi.
- **Archiviazione Locale Offline-First**: Room SQLite + Jetpack DataStore.
- **13 Lingue Supportate**: Italiano, Inglese, Spagnolo, Portoghese, Francese, Tedesco, Giapponese, Coreano, Cinese Semplificato, Hindi, Indonesiano, Turco e Arabo (RTL).

## Licenza e Sviluppatore
Distribuito con licenza Apache-2.0 — **Northfield Software LTD** (`maanindersinghsidhu@gmail.com`).
Consulta [PRIVACY_POLICY.it.md](PRIVACY_POLICY.it.md) per i dettagli completi sulla privacy.
