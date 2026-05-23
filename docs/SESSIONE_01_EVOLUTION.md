# Session 1 Evolution: Allineamento Logica e UX Oro

## Stato dell'Arte & Decisioni Prese (2026-05-23)

### 1. Gestione Livello 0 (Fixing Mattiniero)
- **Decisione:** All'avvio, blocco overlay se l'ultimo fixing inserito non corrisponde alla data odierna.
- **Risoluzione Tecnica:** Per aprire i link di Italpreziosi/Kitco senza violare la regola offline-first (Zero permessi internet), l'app userà un `Intent.ACTION_VIEW` per delegare l'apertura degli URL al browser di sistema del Samsung Tab A6.

### 2. Struttura UX Home (Livello 1) vs Admin (Livello 2)
- **Contraddizione Risolta:** La Home conterrà solo 5 bottoni macro orientati al cliente/operatività rapida (Oro, Diamanti, Laser, Batterie, Vendita Libera).
- **Admin Compartmentalization:** Tutti gli 11 bottoni originari di gestione (Costi, Fornitori, Pricing, Gestione Tabelle) vengono spostati sotto la Dashboard Admin, accessibile esclusivamente tramite Long Press di 2 secondi sul Logo Principale.

### 3. Pricing & Algoritmo Oro (GoldScreen)
- **Allineamento Database:** Sostituito il vecchio sistema a 13 bottoni teorici. L'app utilizzerà la tabella reale di negozio composta da 29 codici di manifattura (da E a Z21) mappati nel file JSON delle specifiche tecniche.
- **Ottimizzazione UI:** Rimozione della barra di scorrimento orizzontale. Implementazione di una griglia compatta di bottoni per i codici stabili (E-Z) + un bottone "Custom" per l'inserimento manuale in € del valore della manifattura per casi rari.
- **Titolo & Arrotondamento:** Titolo impostato di default a 750 (18kt) con dropdown nascosto per eccezioni. Arrotondamento psicologico impostato di default a `.09` (livello unità, senza centesimi visibili nel retail) e rimosso dalla schermata pubblica (gestito globalmente da Admin).

### 4. Psicologia della Vendita e Privacy
- **Focus UX:** L'operatore inserisce il prezzo finale pattuito in euro (€). Il calcolo della percentuale di sconto avviene in background a puro scopo statistico.
- **Data Obfuscation:** I costi interni vengono salvati nel DB e gestiti nei report intermedi esclusivamente in formato Cifrato (`CipherService`). La decifratura in chiaro avviene solo all'interno dell'ambiente Admin protetto.