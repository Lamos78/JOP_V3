# Sistema di Cifratura Duale — JewelPro V3

Il sistema di cifratura di JewelPro V3 è progettato per mascherare i costi interni di produzione e acquisto, mostrandoli esclusivamente all'operatore in un formato testuale codificato. A partire dalla versione 3.0, il sistema supporta due cifrari simultanei.

---

## 1. I Cifrari

### Sistema 1: Storico (Legacy)
Utilizzato per il salvataggio nel Database e per la compatibilità con i report esistenti.
- **Mappa**: `0123456789` → `XDOREMIFA N`
- **Caratteristiche**: Basato su una sequenza arbitraria di lettere.

| Cifra | 0 | 1 | 2 | 3 | 4 | 5 | 6 | 7 | 8 | 9 |
|-------|---|---|---|---|---|---|---|---|---|---|
| Lettera | X | D | O | R | E | M | I | F | A | N |

### Sistema 2: Alfabetico (Mnemonico)
Aggiunto per facilitare la lettura immediata basata sulle iniziali dei numeri in italiano (U=Uno, D=Due, T=Tre, etc.).
- **Mappa**: `0123456789` → `XUDTQCS$ON`
- **Caratteristiche**: Mnemonico, più rapido da interpretare per nuovi operatori.

| Cifra | 0 | 1 | 2 | 3 | 4 | 5 | 6 | 7 | 8 | 9 |
|-------|---|---|---|---|---|---|---|---|---|---|
| Lettera | X | U | D | T | Q | C | S | $ | O | N |

---

## 2. Visualizzazione UI (Dual Display)

In tutte le schermate operatore (`GoldScreen`, `AdminScreen`, `BatteryScreen`), il costo viene mostrato nel formato **Dual Display**:

**Formato**: `ID: [Sistema 1] ([Sistema 2])`

**Esempio (Costo 123.45 €):**
- Sistema 1: `DOR.EM`
- Sistema 2: `UDT.QC`
- **Display**: `ID: DOR.EM (UDT.QC)`

---

## 3. Implementazione Tecnica

### Trans-codifica Dinamica
Per mantenere il database leggero e retrocompatibile, il secondo codice **non viene salvato nel database**. 
1. Il sistema salva solo il codice del **Sistema 1** nel DB.
2. In fase di visualizzazione, il sistema esegue una "trans-codifica":
   - Decodifica il Sistema 1 in cifre numeriche.
   - Codifica le cifre nel Sistema 2.
   - Mostra entrambi.

Questo garantisce che anche le vendite effettuate mesi fa mostrino automaticamente il nuovo codice alfabetico senza bisogno di migrazioni dati.

### Privacy del Cliente
- La cifratura viene applicata **esclusivamente al costo interno** (Internal Cost).
- Il prezzo al pubblico (Retail Price) **non viene mai cifrato**.
- I codici sono visualizzati con un font di dimensioni ridotte o con opacità al 40% per non attirare l'attenzione del cliente durante la vendita.

---

## 4. Riferimenti Codice
- **Logica**: `com.luigi.jewelprov3.domain.calculators.CipherService`
- **Test**: `com.luigi.jewelprov3.domain.calculators.CipherServiceTest`
- **ViewModel**: `MainViewModel.getCipherDisplay(Double)`
