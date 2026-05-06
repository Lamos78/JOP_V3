# JewelPro V3 — Current Status

Last updated: 2026-05-06

Sessione 2026-05-05: risolti problemi di compatibilità build e runtime per Samsung Tab A6, migrato a AGP 9.x DSL, eseguiti test e build verification. Creato file di sessione finale.

Sessione 2026-05-06: ottimizzato `LaserScreen` con workflow sequenziale a tre fasi, caricamento immagine full-res memory-safe, gestione runtime permessi camera e supporto multi-testo.

---

## Build Status

| Item | Status |
|---|---|
| Gradle sync | ✅ Clean |
| Debug APK build | ✅ Successful (:app:assembleDebug) |
| Unit tests | ✅ 9/9 passing |
| Device test (SM-T585) | ⚠️ Partial — 5 bugs open |
| AVD tablet emulator | ❌ Not yet configured |
| Samsung Tab A6 compatibility | ✅ Fixed — minSdk=21, desugaring enabled |
| AGP 9.x DSL migration | ✅ Complete |
| Build verification | ✅ Passed — no errors, warnings deprecati non bloccanti |

---

## Recent Fixes (2026-05-05)

### Build and Runtime Compatibility Fixes
- **Crash IDE (IllegalFormatConversionException)**: Risolto usando versioni stabili AGP 8.7.3 e Gradle 9.4.1 invece di versioni sperimentali.
- **Crash Runtime (NoClassDefFoundError: SpillingKt)**: Allineate versioni Kotlin a 2.0.21 in libs.versions.toml, rimosso conflitto con forzature manuali.
- **Incompatibilità Risorse (Adaptive Icons)**: Spostate icone adattive in mipmap-anydpi-v26 per supporto API < 26.
- **Compatibilità Samsung Tab A6**: Impostato minSdk=21, aggiunto coreLibraryDesugaring, Java 11, Gradle Wrapper 9.4.1-bin.
- **JVM Signature V Error**: Aggiornato Room a 2.7.0 per risolvere incompatibilità KSP2.
- **Allineamento Kotlin/KSP**: Aggiornato Kotlin a 2.3.21 e KSP a 2.3.7 con nuovo standalone versioning.
- **Migrazione AGP 9.x DSL**: Rimosso kotlin-android plugin, aggiornato gradle.properties con android.newDsl=true e android.builtInKotlin=true, migrato kotlinOptions al nuovo blocco kotlin { compilerOptions { ... } }.

---

---

## Modules Implementation Status

### Domain Layer
| File | Status | Notes |
|---|---|---|
| `GoldCalculator.kt` | ✅ Complete | E-Z array, formula, rounding |
| `CipherService.kt` | ✅ Complete | Full digit→letter map |
| `DiamondCalculator.kt` | ✅ Complete | cbrt, bidirectional |
| `GoldCalculatorTest.kt` | ✅ Passing | 3 scenarios + rounding |
| `CipherServiceTest.kt` | ✅ Passing | All 10 digits + decimals |
| `DiamondCalculatorTest.kt` | ✅ Passing | 1ct, 0.5ct, bidirectional |

### Data Layer
| File | Status | Notes |
|---|---|---|
| `Brand.kt` | ✅ Complete | logicType: 0=TypeA, 1=TypeB |
| `BatterySale.kt` | ✅ Complete | price always 10.0 |
| `FixedCost.kt` | ✅ Complete | |
| `BrandDao.kt` | ✅ Complete | Flow reads, suspend writes |
| `BatterySaleDao.kt` | ✅ Complete | includes getTotalRevenue() |
| `FixedCostDao.kt` | ✅ Complete | includes getTotalCosts() |
| `AppDatabase.kt` | ✅ Complete | KSP, Room 2.7, singleton |
| `LocalRepository.kt` | ✅ Complete | pure DAO delegation |

### UI Layer
| File | Status | Notes |
|---|---|---|
| `Color.kt` | ✅ Complete | Tiffany + Midnight palette |
| `Theme.kt` | ✅ Complete | dark-only |
| `Type.kt` | ✅ Complete | Playfair + Roboto Mono scale |
| `EzButtonRow.kt` | ✅ Complete | 13 buttons E→Z |
| `MainViewModel.kt` | ✅ Complete | pricing, cipher, repository |
| `GoldScreen.kt` | ⚠️ Bug | See bugs #1 #2 #3 below |
| `BatteryScreen.kt` | ✅ Working | |
| `AdminScreen.kt` | ✅ Working | CSV/backup stubs active |
| `DiamondScreen.kt` | ❌ Crashes | See bug #4 |
| `LaserScreen.kt` | ⚠️ Partial | Camera permissions risolte, drag bounds in rifinitura |
| `MainActivity.kt` | ✅ Working | NavigationRail active |

### Utility Layer
| File | Status | Notes |
|---|---|---|
| `DpiCalibration.kt` | ✅ Complete | DataStore, credit card slider |
| `CsvExporter.kt` | ✅ Complete | FileProvider configured |
| `BackupManager.kt` | ✅ Complete | AES-256 optional |
| `FontManager.kt` | ✅ Complete | built-in + external scan |

---

## Open Bugs (from first device test)

### Bug #1 — Psychological Rounding (GoldCalculator / GoldScreen)
- **Current**: rounds to centesimi (€272.05)
- **Expected**: rounds to unit with suffix (€275.00 for `.05` mode)
- **Fix location**: `GoldCalculator.applyPsychologicalRounding()`

### Bug #2 — Cipher shows retail price instead of internal cost
- **Current**: `getCipherDisplay()` receives final retail price
- **Expected**: cipher applied to internal production cost only
- **Fix location**: `MainViewModel` — separate cost from retail price

### Bug #3 — Fixing input in GoldScreen
- **Current**: fixing entered every time in GoldScreen
- **Expected**: fixing entered once per day in Admin → saved to DataStore → read by GoldScreen
- **Fix location**: `AdminScreen` (add fixing input) + `GoldScreen` (remove input, read from DataStore) + `MainViewModel`

### Bug #4 — DiamondScreen crashes on open
- **Current**: immediate crash
- **Cause**: unknown — crash log not yet filtered
- **Fix location**: TBD after log analysis
- **Command to get log**:
  ```bash
  adb logcat -d | findstr -i "jewelprov3\|FATAL\|AndroidRuntime"
  ```

### Bug #5 — LaserScreen camera permissions
- **Current**: gestione runtime permessi `CAMERA` implementata in `LaserScreen.kt`
- **Status**: ✅ Risolto su API 27
- **Note**: errori in italiano e supporto `FileProvider` per acquisizione full-res.

### Bug #6 — LaserScreen drag bounds
- **Current**: testo draggable gestito, ma clamping offset è ancora in rifinitura
- **Status**: ⚠️ Parzialmente risolto
- **Fix location**: `LaserScreen.kt` — completare bounds clamping nel gesture handler

---

## AVD Configuration (to create)

| Setting | Value |
|---|---|
| Device profile | Nexus 10 or Generic 10.1 WXGA |
| Resolution | 1280 × 800 |
| API Level | 27 (Android 8.1 — matches SM-T585) |
| RAM | 1536 MB |
| VM Heap | 256 MB |
| Internal Storage | 4 GB |

---

## Next Steps (priority order)

1. Configure AVD (API 27 tablet)
2. Get filtered crash log for DiamondScreen
3. Fix Bug #3 (Fixing → DataStore) — architectural change
4. Fix Bug #2 (Cipher on cost, not retail price)
5. Fix Bug #1 (Psychological rounding logic)
6. Fix Bug #4 (DiamondScreen crash — after log)
7. Validate LaserScreen camera runtime permission flow on API 27
8. Fix Bug #6 (Drag bounds clamping)
9. Complete `LaserWorkflow` enum and workflow transitions
10. UX review pass (Luigi's UX document pending)
11. Gradle deprecation cleanup (warnings in build output)
12. Font management UI in AdminScreen
13. Multi-module architecture migration (future)
