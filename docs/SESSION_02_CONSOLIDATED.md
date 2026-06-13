Questo file è strutturato per essere la memoria cristallizzata da passare direttamente a una nuova chat o per dare il contesto definitivo alle tue AI, mantenendo perfettamente allineati il lavoro sul tablet e l'addestramento del Gem sul laptop[cite: 7, 8].

Markdown
# Session 2 Consolidated: Sistema Duale, Flussi BI e Vendita Libera (JewelPro V3)

## 1. Stato Avanzamento & Infrastruttura Consolidata (Maggio 2026)

### 1.1 Orientamento e UX di Bancone (Landscape)
- **Scelta di Design:** L'applicazione è rigidamente progettata per l'uso in **Landscape (Orizzontale)**, ottimizzando l'ergonomia sul tablet Samsung Tab A6 da 10.1".
- **Visualizzazione "Prezzo Gigante":** Al centro dello schermo viene mostrato il prezzo retail finale a caratteri cubitali (es. `€ 259`), garantendo massima leggibilità e trasparenza visiva sul bancone.
- **Privacy Operatore:** Il costo interno dell'oggetto e i dati sensibili di margine vengono renderizzati in piccolo, sotto la linea dello sconto, con font ridotto o opacità al 40% (etichetta `ID: ...`), risultando invisibili al cliente ma immediati per l'operatore.

### 1.2 Il Sistema di Cifratura Duale (Dual Display)
Per agevolare sia gli operatori storici sia i nuovi collaboratori, il `CipherService` esegue una trans-codifica dinamica in memoria al momento della visualizzazione, senza appesantire il database Room con inutili migrazioni di schema[cite: 7]:
- **Sistema 1 (Storico/Legacy):** Salvato nativamente nel database Room (`0123456789` → `XDOREMIFA N`)[cite: 7].
- **Sistema 2 (Alfabetico/Mnemonico):** Calcolato a runtime basandosi sulle iniziali dei numeri in italiano (`0123456789` → `XUDTQCS$ON`)[cite: 7].
- **Formato UI:** Mostrato come `ID: [Sistema 1] ([Sistema 2])` -> Esempio: `ID: DOR.EM (UDT.QC)`[cite: 7].

---

## 2. Integrazione Modulo "VENDITA LIBERA" (Merci No-Oro)

Il modulo gestisce la vendita di oggettistica, orologi e brand tradizionali non regolati dal motore oro o da listini dinamici.

### 2.1 Regole di Pricing e Caricamento Standard (Laptop-Driven)
- **Formula di Ricarico Standard (PC-Side):** 
  $$\text{Prezzo Pubblico Teorico} = (\text{Prezzo Costo Netto} \times 1.22) \times 2$$[cite: 8]
- **Regola Rigorosa delle Unità Intere:** Eliminazione totale dei centesimi variabili. I prezzi retail per le merci standard terminano tassativamente con la desinenza **`.00`**[cite: 8].
- **Allineamento Psicologico Inferiore:** L'arrotondamento sul laptop tronca i decimali all'unità inferiore più vicina (es. da 100.00€ calcolati scende a **99.00€** commerciali)[cite: 8].
- **Eccezione Brand a Prezzo Imposto (Es. Brosway):** L'algoritmo sul laptop esegue un bypass dei moltiplicatori, associando direttamente al codice prodotto il prezzo ufficiale preso dal listino B2B, eseguendo preventivamente il *Data Cleaning* (esclusione di astucci, shopper e garanzie a costo zero per non inquinare l'inventario del tablet)[cite: 8].

### 2.2 Workflow Operativo al Bancone (Tablet-Side)
1. L'operatore digita manualmente un codice alfanumerico corto (es. `BR01`) tramite la tastiera del tablet[cite: 2, 4].
2. L'app interroga la tabella Room `NoGoldInventory`.
3. Se il codice è presente, la UI mostra il prezzo retail ufficiale (`prezzo_pubblico`) estratto dal file di sincronizzazione generato dal PC[cite: 8].
4. Sotto il box dello sconto compare il costo interno cifrato in modalità *Dual Display*[cite: 7].
5. L'operatore inserisce nel campo "Prezzo Finale" la cifra intera effettivamente pattuita con il cliente (es. `110`).
6. Al click su **VENDI**, l'app aggiorna in modo asincrono lo stock e scrive la transazione nel registro vendite.

---

## 3. Gestione dei "Sospesi" (Conto Metallo Fornitori)

Per i documenti di scarico/conto lavorazione privi di fatturazione immediata dell'IVA e con maggiorazione preventiva del titolo (es. indicazione a 800 m/m)[cite: 8]:
- **Isolamento sul PC:** Il Gem sul laptop registra puramente il carico e lo scarico del **peso fisico reale** associato al fornitore e al codice di manifattura, ignorando i valori monetari transitori della nota di consegna per evitare sfasamenti temporali con la futura fattura differita[cite: 8].
- **Tracciato di Sincronizzazione Dedicato:** Gestito tramite il file dedicato `sync_gold_stock.csv` con i campi: `fornitore`, `codice_manifattura`, `peso_reale`, `identificativo_nota`, `data_carico`[cite: 8].

---

## 4. Schema di Interscambio Dati (Laptop ── Tablet)

### 4.1 Importazione in App (`sync_import.csv`)
Struttura fissa generata dall'AI Agent del Laptop (Gem) e iniettata tramite l'area Admin del tablet per popolare Room[cite: 8]:
```csv
id_prodotto,fornitore,codice_corto,prezzo_costo_cifrato,prezzo_pubblico,categoria,data_caric
Nota: prezzo_costo_cifrato contiene unicamente il codice del Sistema 1 (Storico)[cite: 7, 8].

4.2 Esportazione da App (SalesLedger Room Table)
La tabella di registro vendite, che cresce a ogni transazione e viene esportata a fine mese per la Business Intelligence su PC, mantiene questa struttura rigida:

sale_id (Long, PK Autogenerate)

timestamp (Long) -> System.currentTimeMillis()

item_type (Enum: GOLD, NO_GOLD, BATTERY, LAB_SERVICE)

item_code_ref (String, Nullable) -> Codice corto dell'oggetto o stringa descrittiva del servizio laboratorio (es. "LAB_SALDATURA")

weight_sold (Double, Nullable) -> Solo per categoria GOLD

ciphered_cost_internal (String) -> Costo interno originario memorizzato esclusivamente cifrato in Sistema 1

[cite: 7]

final_price_paid (Double) -> Cifra netta arrotondata pagata dal cliente


***

Questo file cattura perfettamente la logica duale di cifratura[cite: 7], il trattamento avanzato dei sospesi/conto metallo[cite: 8] e la struttura di vendita No-Oro[cite: 8]. Puoi salvarlo e usarlo come base di partenza per qualsiasi sessione futura.