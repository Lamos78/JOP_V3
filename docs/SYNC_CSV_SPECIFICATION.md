# Specifiche Tecniche Interscambio Dati (Laptop ⟷ Tablet)

Questo documento definisce il formato dei file CSV per la sincronizzazione del magazzino "No-Oro" e l'esportazione delle vendite. Serve come istruzione per l'AI Agent lato Laptop (Gemini) per preparare i dati correttamente.

---

## 1. Importazione in App (`sync_import.csv`)

L'AI Agent del laptop deve generare questo file processando le fatture fornitori (PDF/CSV).

### Struttura del File
| Colonna | Tipo | Descrizione |
| :--- | :--- | :--- |
| `fornitore` | String | Nome del fornitore (es. "Brosway", "Les Cadeaux") |
| `codice_corto` | String | Codice identificativo articolo (es. "BPC69") |
| `prezzo_costo_cifrato` | String | Costo netto cifrato in **Sistema 1** (Legacy: 0-9 → XDOREMIFA N) |
| `prezzo_pubblico` | Double | Prezzo retail finale (sempre con desinenza `.00`) |
| `categoria` | String | E.g. "Argento", "Orologeria", "Acciaio" |
| `quantita` | Integer | Numero di unità da caricare |
| `timestamp` | Long | `System.currentTimeMillis()` della creazione riga |

### Regole Operative per l'AI Laptop (Data Cleaning)
1.  **Filtraggio Omaggi**: Escludere tassativamente righe con prezzo o descrizione riconducibile a: *Astucci, Shopper, Certificati, Garanzie, Espositori*.
2.  **Cifratura**: Il costo netto (senza IVA) deve essere convertito usando la mappa:
    `0:X, 1:D, 2:O, 3:R, 4:E, 5:M, 6:I, 7:F, 8:A, 9:N`
    *Esempio: 14.50 € → "DOR.MX"*
3.  **Pricing (Se non imposto)**: Se la fattura non ha un prezzo pubblico (es. Les Cadeaux), applicare:
    `Prezzo = (Costo Netto * 1.22) * 2` -> Arrotondare all'unità inferiore (es. 99.00).
5.  **Ricerca Prezzi Web**: Qualora la fattura non riporti il prezzo pubblico (es. orologeria o brand specifici), l'AI è autorizzata e istruita a utilizzare i link B2B o i siti ufficiali forniti dall'operatore per recuperare il listino aggiornato e popolare la colonna `prezzo_pubblico`.

---

## 2. Esportazione da App (`sales_export.csv`)

Generato dal Tablet a fine mese/sessione per la Business Intelligence.

### Struttura del File
| Colonna | Descrizione |
| :--- | :--- |
| `timestamp` | Data e ora della vendita |
| `item_type` | GOLD, NO_GOLD, BATTERY, LAB_SERVICE |
| `item_code_ref` | Codice dell'oggetto venduto |
| `ciphered_cost_internal` | Costo originario in Sistema 1 |
| `final_price_paid` | Prezzo effettivamente pagato dal cliente |

---

## 3. Gestione Conflitti e Scorte (Tablet Side)

- **Chiave Unica**: La combinazione `fornitore` + `codice_corto` identifica univocamente un prodotto.
- **Logica di Incremento**: 
  - Se un articolo è già presente in Room, il Tablet mostrerà un popup: *"Articolo [Codice] già presente. Aggiungere [X] unità alle [Y] esistenti?"*.
  - In caso di accettazione, la quantità viene sommata.
- **Riconoscimento Duplicati nel CSV**: Se nello stesso file di import appaiono due righe identiche, viene processata solo l'ultima basandosi sul `timestamp`.

---

## Esempio Riga CSV Import
`Brosway,BPC69,DR.XX,34.00,Acciaio,1,1714400000000`
