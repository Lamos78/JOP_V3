# Session 1 Evolution: Allineamento Logica, UX e Database (JewelPro V3)

## 1. Stato dell'Arte & Decisioni Strategiche (2026-05-23)

### 1.1 Architettura Multi-Livello (Sicurezza e UX)
- **Livello 0 (Splash & Validazione):** All'avvio mattiniero, l'app verifica se l'ultimo fixing memorizzato corrisponde alla data odierna. In caso negativo, un overlay di blocco costringe l'operatore a inserire manualmente il valore corrente dell'oro 24kt. *Nota di sviluppo:* L'implementazione di tasti per l'apertura tramite `Intent.ACTION_VIEW` dei siti di quotazione (*Italpreziosi*/*Kitco*) è posticipata alla fase di pre-deploy; l'attuale schermata di alpha-test prevede solo il blocco e l'input numerico.
- **Livello 1 (Home Screen - Client Facing):** La Home è ottimizzata per il Samsung Tab A6 e conterrà esclusivamente 4 macro-bottoni puliti ed eleganti:
  1. **ORO** (Calcolatore rapido a fixing)
  2. **VENDITA LIBERA** (Inserimento codici alfanumerici corti per prodotti No-Oro)
  3. **SERVIZI** (Contenitore passivo che raggruppa il cambio *Batterie* a tariffa fissa e le prestazioni di *Laboratorio*)
  4. **GEMS** (Evoluzione della vecchia scheda Diamanti. Strumento puramente visivo/estetico per mostrare al cliente le proporzioni millimetriche reali delle pietre sul display 10.1". I calcoli complessi sul Rapaport e la gestione dei preziosi incassati sono rimandati a causa della complessità del cartellino dei fornitori).
- **Livello 2 (Admin Dashboard - Operatore):** Tutte le funzioni di back-office, gestione tabelle dei costi fissi, anagrafica fornitori e regole di pricing/ricarico vengono rimosse dalla visuale pubblica e relegate sotto la Dashboard Admin, accessibile esclusivamente tramite un *Long Press di 2 secondi sul Logo Principale* nella Home.

### 1.2 Ottimizzazione Modulo e Pricing Oro (GoldScreen)
- **Database Manifatture Dinamico:** L'app utilizzerà le corrispondenze reali del negozio (29 codici totali, da E a Z21).
- **Interfaccia Utente Reattiva:** Si implementerà una griglia compatta di bottoni fissi per le lettere da `E` a `Z` (le manifatture utilizzate nel 99% dei casi) con un touch target minimo di `64dp` per garantire fluidità sul Tab A6. Le manifatture speciali oltre la Z (Z2-Z21) verranno gestite tramite un bottone d'eccezione **"Custom"** che sbloccherà l'input numerico manuale del valore in €/grammo.
- **Parametri Silenti:** Il titolo dell'oro è rigidamente impostato a `750` (18kt), con un menu a comparsa nascosto solo per rare eccezioni. L'arrotondamento psicologico è impostato di default a `.09` (a livello di unità intera, senza centesimi visibili) ed è completamente rimosso dalla UI pubblica; la configurazione globale risiede in `DataStore`.

### 1.3 Psicologia della Vendita e Riservatezza dei Dati
- **Input Prezzo Finito:** In fase di chiusura vendita, l'operatore inserisce esclusivamente il prezzo monetario finale in Euro (€) pattuito con il cliente (allineandosi alla percezione di "buon affare" tipica del retail oreficeria). L'app calcolerà la percentuale di sconto applicata in background a puro scopo statistico.
- **Cifratura del Costo Interno:** Tutti i valori di costo netto interno visualizzati sullo schermo dell'operatore o salvati nelle tabelle dei report intermedi devono essere codificati tramite la mappa di sostituzione alfanumerica stabilita (`CipherService`). I dati verranno decifrati in chiaro solo all'interno dell'ambiente Admin protetto.

## 2. Semplificazione Radicale dei Moduli Accessori (Scheda SERVIZI)

### 2.1 Sotto-Modulo Batterie
- Prezzo di vendita fisso a **10€** (servizio sostituzione incluso). La scheda sotto "Servizi" conterrà una griglia a slot rapidi senza alcuna gestione complessa di database di magazzino in-app. Al tap, l'operatore registra direttamente l'uscita nel registro vendite.

### 2.2 Sotto-Modulo Laboratorio (Stateless & Sola Esportazione)
- Per evitare complicanze burocratiche legate alle normative sulla privacy (GDPR / gestione dati dei clienti) e preservare le prestazioni hardware, il modulo Laboratorio è completamente **privo di database interno di persistenza**.
- Non esiste un archivio delle riparazioni in entrata o in lavorazione. La schermata conterrà un form passivo ad inserimento manuale (Tipo Servizio, Costo Interno Cifrato in tempo reale tramite `CipherService` e Prezzo Finale al Cliente). I dati verranno compilati e processati solo nel momento esatto della consegna e del pagamento, generando direttamente una riga in uscita verso il registro vendite unico (`SalesLedger`) prima di resettare la schermata.

## 3. Filosofia di Interscambio Dati (Laptop ── App)
L'applicazione sul tablet funge unicamente da terminale operativo offline per l'aggiornamento del magazzino e la registrazione delle vendite. 
Tutta la fase pesante di Business Intelligence (elaborazione delle fatture tramite AI Agent sul PC, gestione dei tre tipi di pricing No-Oro [*Cartellino*, *Ricarico Libero*, *Consigliato*], calcolo dei trend di rotazione del magazzino e analisi profonde dei margini) viene **esternalizzata sul laptop**, elaborando i file CSV importati/esportati via cavo o SD.