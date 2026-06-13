# Stato Sviluppo JewelPro V3 — Revisione Maggio 2026

Questo documento riassume lo stato attuale di avanzamento dell'applicazione, distinguendo tra moduli completi, parziali o ancora da implementare.

---

## 1. SCHEDE PIENE E FUNZIONANTI (✅ 100%)

Questi moduli sono completi, testati e pronti per l'uso operativo.

| Scheda | Funzionalità | Note |
|:---|:---|:---|
| **Motore Oro** (`GoldScreen`) | Calcolo V3 dinamico, mappatura manifatture (E-Z + Extra), Arrotondamento Psicologico, Vendita nel Ledger. | **Update**: Implementato Dual Cipher (Storico + Mnemonico). |
| **Dashboard Admin** (`AdminScreen`) | Riepilogo vendite, gestione Fixing Oro globale, Backup Database (Cifrato/Chiaro), Dual Cipher dinamico sul registro. | Gestione Fixing ora centralizzata in DataStore. |
| **Visualizzatore Diamanti** (`DiamondScreen`) | Conversione bidirezionale Peso (ct) ↔ Diametro (mm). Visualizzazione grafica del diametro in scala. | Risolto crash di inizializzazione API 27. |
| **Vendita Batterie** (`BatteryScreen`) | Selezione modelli frequenti, dropdown modelli rari, registrazione rapida vendita a 10€. | Integrata nel tab "SERVIZI". |

---

## 2. SCHEDE DA COMPLETARE O IN RIFINITURA (⚠️ 70-90%)

Moduli con logica core funzionante ma che richiedono rifiniture UX o correzioni bug minori.

| Scheda | Stato Attuale | Interventi Necessari |
|:---|:---|:---|
| **Incisore Laser** (`LaserScreen`) | Caricamento immagini, gestione permessi camera, posizionamento testo draggable. | **Rifinitura**: Migliorare il clamping (limiti) del trascinamento del testo per evitare che esca dall'area visibile. |
| **Arrotondamento** | Logica di arrotondamento presente. | **Rifinitura**: Verifica finale su alcuni casi limite del sistema `.09` per conformità totale allo standard del negozio. |

---

## 3. SCHEDE VUOTE O PLACEHOLDER (❌ 0-10%)

Moduli previsti nell'architettura ma non ancora implementati o presenti solo come interfaccia vuota.

| Scheda | Tipologia | Descrizione |
|:---|:---|:---|
| **Vendita Libera** (`FreeSaleScreen`) | Placeholder | Form per inserimento manuale di articoli non categorizzati (es. oggettistica, orologi). |
| **Gems Visualizer V3** (`GemsScreen`) | Placeholder | Attualmente punta a DiamondScreen, ma la versione V3 estesa per pietre di colore non è implementata. |
| **Laboratorio** | Placeholder | Gestione riparazioni e schede lavoro (all'interno del tab SERVIZI). |

---

## 4. INFRASTRUTTURA TECNICA (BACKEND)

- **Database (Room)**: ✅ Schema V2 pronto. Supporto per Inventario Oro, No-Oro e SalesLedger.
- **Cifratura**: ✅ Sistema Duale (CipherService) completo e testato.
- **Settings**: ✅ DataStore implementato per Fixing e Calibrazione DPI.
- **Export**: ⚠️ CSV Exporter da allineare al nuovo schema del SalesLedger.

---

## 5. PROSSIMI OBIETTIVI PRIORITARI
1.  **Refactoring Vendita Libera**: Creazione del form per vendite generiche.
2.  **Fix Clamping Laser**: Perfezionare la stabilità del testo nell'anteprima incisione.
3.  **Allineamento Export CSV**: Aggiornare il report per includere i dati del Dual Cipher.
