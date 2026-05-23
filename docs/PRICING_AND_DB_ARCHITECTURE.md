# Specifiche Tecniche: Architettura Database e Flussi Logici (JewelPro V3)

## 1. Struttura dei Dati (Room DB & DataStore Local)

Per massimizzare le prestazioni hardware sul processore del Samsung Tab A6 ed eliminare la complessità di relazioni nidificate, l'applicazione utilizzerà un unico Database Room composto da 3 tabelle principali isolate e altamente indicizzate, affiancato da un'istanza DataStore per le configurazioni globali.

### 1.1 Configurazione Globale (Jetpack DataStore)
Persistenza di coppie chiave-valore per stati globali primitivi:
- `gold_fixing` (Double): Quotazione Oro Puro ($24kt$) aggiornata la mattina all'avvio.
- `default_rounding` (String): Metodo di arrotondamento predefinito fisso su `"PSYCHO_09"`.

### 1.2 Entità `GoldInventory` (Magazzino Oro Offline)
Traccia la consistenza fisica e lo storico finanziario degli oggetti in oro. Non memorizza prezzi monetari di listino variabili.
- `item_code` (String, Primary Key, Indexed): Codice identificativo alfanumerico corto (es. Iniziale Fornitore + Progressivo).
- `weight_grams` (Double): Peso effettivo dell'oggetto.
- `manufacture_code` (String): Codice della lavorazione (es. "E", "V", o stringa libera "Z21" inserita a mano se oltre la Z).
- `purchase_fixing_rate` (Double): Quotazione dell'oro al grammo del giorno in cui l'oggetto è stato acquistato (fondamentale per l'analisi dei margini storici su Laptop).

### 1.3 Entità `NoGoldInventory` (Magazzino Orologi, Argento, Brand)
Gestisce i prodotti associati alle tre categorie di pricing retail (*A Cartellino*, *Ricarico Libero*, *Prezzo Consigliato*).
- `item_code` (String, Primary Key, Indexed): Codice alfanumerico corto sul cartellino dell'oggetto.
- `supplier_id` (String): Identificativo del fornitore.
- `cost_net` (Double): Prezzo di fattura privo di IVA (estratto da PC tramite AI Agent).
- `pricing_type` (Enum: `CARTELLINO`, `RICARICO_LIBERO`, `CONSIGLIATO`): Regola di calcolo associata al brand/fornitore.
- `retail_price_official` (Double): Prezzo finale al pubblico pre-calcolato ed elaborato sul laptop (importato via CSV).
- `stock_quantity` (Int): Quantità disponibile in negozio (0 o 1 per pezzi unici).

### 1.4 Entità `SalesLedger` (Registro Unico delle Vendite - Sola Scrittura)
Tabella cumulativa che traccia ogni transazione in uscita dal negozio. È il file primario esportato a fine mese per la Business Intelligence sul laptop.
- `sale_id` (Long, Primary Key Autogenerate)
- `timestamp` (Long): Data e ora esatta dell'operazione (`System.currentTimeMillis()`).
- `item_type` (Enum: `GOLD`, `NO_GOLD`, `BATTERY`, `LAB_SERVICE`)
- `item_code_ref` (String, Nullable): Codice dell'oggetto venduto o stringa descrittiva del servizio laboratorio (es. "LAB_SALDATURA").
- `weight_sold` (Double, Nullable): Peso in grammi (valorizzato solo per la categoria `GOLD`).
- `ciphered_cost_internal` (String): Costo interno lordo originario dell'oggetto o della prestazione d'opera, convertito in stringa alfanumerica cifrata tramite `CipherService` prima della scrittura.
- `final_price_paid` (Double): Cifra intera effettivamente pagata dal cliente al bancone (priva di centesimi).

---

## 2. Flussi Logici e Funzionalità Core (Domain Layer)

### 2.1 Algoritmo di Pricing Oreficeria (GoldScreen)
Il calcolo viene eseguito istantaneamente nel dominio a ogni variazione di peso o manifattura, basandosi sui parametri stabili di negozio:
- `manuf_min = 1.55` €, `manuf_max = 20.14` €
- `markup_max = 2.2`, `markup_min = 1.7`
- `fixed_costs = 0.57` €, `tax_rate = 1.22` (IVA)

1. **Costo Materia Prima ($C_m$):**
   $$C_m = (\text{gold\_fixing} \times 0.750) + 0.57$$
2. **Calcolo Ricarico Dinamico Degressivo ($k$) tramite Interpolazione Inversa:**
   $$k = \text{markup\_max} - \left( \frac{\text{manuf\_value} - \text{manuf\_min}}{\text{manuf\_max} - \text{manuf\_min}} \right) \times (\text{markup\_max} - \text{markup\_min})$$
3. **Prezzo Lordo Interno (Da Cifrare):**
   $$\text{Prezzo Lordo} = ((C_m + \text{manuf\_value}) \times \text{peso}) \times 1.22$$
4. **Prezzo al Pubblico Teorico:**
   $$\text{Prezzo Pubblico} = \text{Prezzo Lordo} \times k$$
5. **Output UI:** Il prezzo al pubblico viene mostrato troncato dei centesimi e arrotondato a unità intera (default `.09`). Il Prezzo Lordo Interno viene passato a `CipherService.encode()` e mostrato all'operatore in formato alfanumerico (es. `DO.MX`).

### 2.2 Sotto-Modulo Servizi: Batterie (Stateless)
- Nessuna lettura dal magazzino. Al tap sul widget, il sistema genera un inserimento diretto nel `SalesLedger`: `item_type = BATTERY`, `ciphered_cost_internal = "X"` (o costo effettivo della cella cifrato), `final_price_paid = 10.00`.

### 2.3 Sotto-Modulo Servizi: Laboratorio (Stateless & Passivo)
- Interfaccia priva di database di persistenza per le schede aperte o i dati dei clienti (ottimizzazione GDPR e CPU). 
- L'operatore compila manualmente i campi al momento della consegna dell'oggetto riparato. Il campo di testo "Costo Interno" applica il `CipherService` in tempo reale durante la digitazione. Al clic su "Registra e Consegna", i dati vengono iniettati direttamente nel `SalesLedger` e i campi della UI vengono distrutti (azzerati).

---

## 3. Direttive per lo Sviluppo UI (Jetpack Compose)

- **Ottimizzazione Tab A6:** Tutti gli stati di calcolo intermedi devono essere isolati tramite `remember` e `derivedStateOf`. Evitare operazioni di formattazione stringa stringente o cicli sul thread principale della UI (`MainThread`).
- **Gestione Tastiere:** I campi di input numerici (`peso`, `prezzo finale scambiato`) devono forzare l'apertura del tastierino numerico Android tramite `KeyboardOptions(keyboardType = KeyboardType.Number)`.
- **Target di Tocco:** La griglia dei bottoni delle manifatture (E-Z) deve rispettare la dimensione minima di `64dp` per garantire un'interazione touch fluida e priva di falsi tocchi durante le fasi di vendita convulse.