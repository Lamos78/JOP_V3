# Specifiche Architetturali: Modulo Oro (GoldScreen & Calcolatore)

## 1. Modello Dati (Room DB & DataStore)

### Configurazione Globale (DataStore)
- `gold_fixing` (Double): Valore inserito la mattina.
- `default_rounding` (String): Default "PSYCHO_09".

### Entità Manifatture (`GoldManufacture` - Room Table)
- `code` (String, Primary Key) [Es: "E", "V", "Z21"]
- `value` (Double) [Es: 1.55, 7.75, 20.14]

### Entità Vendite Oro (`GoldSale` - Room Table)
- `id` (Long, PrimaryKey autogenerate)
- `timestamp` (Long): Data e ora della vendita.
- `weight` (Double): Peso dell'oggetto in grammi.
- `manuf_code` (String): Codice manifattura applicato o "CUSTOM".
- `cipherED_internal_cost` (String): Costo interno lordo passato attraverso `CipherService.encode()`.
- `final_retail_price` (Double): Prezzo effettivamente pagato dal cliente.
- `calculated_discount_percentage` (Double): Sconto calcolato per statistiche.

## 2. Flusso di Calcolo (Domain Layer)

Il calcolo deve avvenire nel `GoldCalculator` (100% Pure Kotlin, zero import Android).

1. **Costo Materia Prima ($C_m$):**
   $$C_m = (\text{Fixing} \times 0.750) + 0.57$$

2. **Interpolazione Lineare Inversa per ricarico ($k$):**
   $$k = \text{markup\_max} - \left( \frac{\text{manuf\_value} - \text{manuf\_min}}{\text{manuf\_max} - \text{manuf\_min}} \right) \times (\text{markup\_max} - \text{markup\_min})$$
   *Parametri stabili di negozio:* `manuf_min = 1.55`, `manuf_max = 20.14`, `markup_max = 2.2`, `markup_min = 1.7`.

3. **Prezzo Lordo Interno (Da Cifrare):**
   $$\text{Prezzo Lordo} = ((C_m + \text{manuf\_value}) \times \text{peso}) \times 1.22$$

4. **Prezzo Pubblico (Prima dell'arrotondamento):**
   $$\text{Prezzo Pubblico} = \text{Prezzo Lordo} \times k$$

## 3. Requisiti dell'Interfaccia Utente (Compose UI - Tab A6)

- **Titolo e Arrotondamento:** Rimossi i selettori attivi. Mostrare solo testo informativo. Default Titolo: `750`. Default Arrotondamento: `.09`.
- **Griglia Manifatture:** Griglia di bottoni (`FilterChip`) ad altezza fissa per i 29 codici. Dimensione target minima del tocco: `64dp`.
- **Campo Peso:** `OutlinedTextField` configurato con `KeyboardType.Number`.
- **Sezione Chiusura Vendita:** Campo di testo per digitare il prezzo finale in Euro concordato con il cliente. Al clic sul bottone "Registra Vendita", inviare i dati al ViewModel tramite coroutine asincrona (`viewModelScope.launch`) e resettare i campi di input.
- **Performance Alert:** Evitare l'uso di stati mutabili non memorizzati. Usare `rememberSaveable` per il peso e la manifattura selezionata per evitare lag di ricomposizione sul processore del Tab A6.