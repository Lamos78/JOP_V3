# Report Finale Sessione: JewelPro V3
**Protocollo Refactoring LaserScreen V3 - Memoria di Sessione**

* **Data:** 15/05/2026
* **Hardware Target:** Samsung Tab A6 (API 27, 2GB RAM)
* **Status:** Fase 1 (Crop) ottimizzata ma da rifinire; Fasi 2 e 3 da ricostruire secondo nuova architettura a 4 stadi.

---

## 1. Progressi Implementati
* **Consolidamento Bitmap 'Base Zero':** Implementata logica per eliminare matrici di rotazione e liberare RAM tramite `.recycle()`.
* **Sistema Coordinate:** Passaggio a coordinate percentuali centrate (`0,0` al centro) per garantire una precisione 1:1.
* **Rotazione EXIF:** Risolto il problema delle foto caricate "sdraiate" (storte).
* **UX Crop:** Implementato sistema "Edge-based" (trascinamento dei bordi) con inizializzazione dinamica corretta.

---

## 2. Analisi Criticità Residue (Debito Tecnico)
* **Fluidità Crop:** L'overlay deve passare alla tecnica "Clear Mode" con `nativeCanvas` per eliminare il lag residuo.
  * *Nota:* La fluidità del crop aumenta al rimpicciolirsi dell'area poiché il sistema sta ancora ricalcolando l'overlay in modo inefficiente anziché usare due livelli statici separati.
* **Fase 2 (Designer):** Mancano le anteprime dei font nel testo inserito (`LazyRow`) e la distinzione visiva tra i blocchi.
* **Fase 3 (Placement):** I testi non sono attualmente selezionabili o spostabili individualmente (regressione da risolvere).

---

## 3. Architettura per Nuova Sessione
Per ottimizzare drasticamente l'uso della RAM sul Tab A6, la struttura deve evolvere in **4 Sotto-Schede** concatenate e isolate:

1. **CropScreen:** Solo acquisizione e ritaglio (Ottimizzazione Zero-Lag).
2. **TextDesigner:** Laboratorio font con anteprima reale delle scritte (`LazyRow`).
3. **PlacementScreen:** Composizione multi-blocco con coordinate percentuali centrate.
4. **OutputScreen:** Render finale e condivisione (con Dithering impostato su `OFF` di default).

---

## Prompt di Ripristino Contesto (Copia/Incolla per AI)
```text
Riprendiamo il refactoring di LaserScreen.kt per JewelPro V3 (Tab A6, 2GB RAM).
Abbiamo consolidato la logica 'Base Zero' e le coordinate percentuali centrate.
Situazione attuale: La Fase 1 (Crop) ha una UX corretta (Edge-based) ma soffre ancora di lag.
Task prioritario: Ottimizzazione 'Zero-Lag' usando nativeCanvas + Xfermode CLEAR.
Task successivi: Ricostruire Fase 2 (Designer) con anteprime font e Fase 3 (Placement) con gestione multi-testo individuale.
Usa il file LaserScreen.kt più recente come riferimento.