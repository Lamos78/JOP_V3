Riprendo un progetto in corso. Contesto:

APP:
- Nome: JewelProV3 — app Android nativa per gioielleria
- Package: com.luigi.jewelprov3
- Stack: Kotlin 1.9+, Jetpack Compose, MVVM, Room, DataStore
- Min SDK: API 26 | Target: Samsung Tab A6
- Lingua UI: italiano | Codice e commenti: inglese
- Modalità: 100% offline, nessun permesso di rete

AMBIENTE:
- Android Studio Panda (ultima versione)
- VS Code con Gemini Code Assist + Claude estensione
- Cartella di lavoro: C:\03_AI_SENDBOX\APK Negozio\JOP_V3
- Git inizializzato, repository GitHub privato: Lamos78/JOP_V3

RIFERIMENTO:
- Il file JEWELRY_OS_PRO_V3_SYSTEM_PROMPT.md nella cartella JOP_V3 
  è l'unica fonte di verità per architettura, logiche e UI.
  Allegalo sempre come contesto prima di rispondere.

STATO ATTUALE:
- Progetto Android creato, Gradle sync verde ✅
-

REGOLE SEMPRE ATTIVE:
- Il cliente non vede mai costi interni, cipher, o margini
- Nessuna chiamata di rete in nessun caso
- Ottimizzare per hardware datato (Tab A6)
- Prima di scrivere codice: conferma la struttura e segnala ambiguità

# NOTE SESSIONE — JewelProV3
Aggiornato: 08/04/2026

## STATO PROGETTO

### ✅ Completato
- Git + GitHub configurati (repo: Lamos78/JOP_V3)
- Progetto Android creato, Gradle sync ok
- Struttura cartelle completa (data/domain/ui/util)
- GoldCalculator.kt — formula E-Z, rounding, unit test
- CipherService.kt — mappa cifratura, unit test
- DiamondCalculator.kt — cbrt, bidirezionale, unit test
- File di test spostati in app/src/test/ (posizione corretta)

### ⚠️ Da verificare
- Eseguire i test in Android Studio (devono essere tutti verdi)
- Aggiornare libs.versions.toml se mancano dipendenze JUnit

### 🔲 Prossimi moduli (in ordine)
1. Room entities: Brand.kt, BatterySale.kt, FixedCost.kt
2. Room DAOs: BrandDao, BatterySaleDao, FixedCostDao
3. AppDatabase.kt
4. LocalRepository.kt
5. MainViewModel.kt
6. UI screens (GoldScreen per primo)

## DECISIONI ARCHITETTURALI PRESE
- Titolo: UI mostra 750, ViewModel converte /1000.0 prima di 
  passare a GoldCalculator
- Test sempre in app/src/test/ mai in main/
- Commit dopo ogni modulo verificato
- Un modulo alla volta con Gemini

## PROMPT DI RIEPILOGO PER NUOVE SESSIONI
Vedi file JEWELRY_OS_PRO_V3_SYSTEM_PROMPT.md

