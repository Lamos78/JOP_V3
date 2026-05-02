# JewelPro V3 — Architecture

## Overview

Single-module Android app following **Clean Architecture** principles with MVVM presentation layer.
Data flows strictly in one direction: `UI → ViewModel → Repository → DAO → Room`.
Business logic lives exclusively in `domain/`. UI layer has zero business logic.

---

## Layer Map

```
┌─────────────────────────────────────────┐
│               UI LAYER                  │
│  Compose Screens + ViewModel            │
│  ui/screens/  ui/viewmodels/            │
│  ui/components/  ui/theme/              │
└────────────────┬────────────────────────┘
                 │ calls
┌────────────────▼────────────────────────┐
│            DOMAIN LAYER                 │
│  Pure Kotlin — zero Android imports     │
│  domain/calculators/                    │
│  domain/model/                          │
└────────────────┬────────────────────────┘
                 │ uses
┌────────────────▼────────────────────────┐
│             DATA LAYER                  │
│  Room DB + DAOs + Entities              │
│  data/local/  data/repository/          │
└─────────────────────────────────────────┘
```

---

## Folder Structure

```
app/src/main/java/com/luigi/jewelprov3/
│
├── data/
│   ├── local/
│   │   ├── dao/
│   │   │   ├── BatterySaleDao.kt      Flow reads, suspend writes
│   │   │   ├── BrandDao.kt
│   │   │   └── FixedCostDao.kt
│   │   ├── entities/
│   │   │   ├── BatterySale.kt         @Entity, data class
│   │   │   ├── Brand.kt
│   │   │   └── FixedCost.kt
│   │   └── AppDatabase.kt             Singleton, RoomDatabase, KSP
│   └── repository/
│       └── LocalRepository.kt         Pure delegation to DAOs
│
├── domain/
│   ├── calculators/
│   │   ├── GoldCalculator.kt          Pure Kotlin object
│   │   ├── DiamondCalculator.kt       Pure Kotlin object, cbrt
│   │   └── CipherService.kt           Pure Kotlin object
│   └── model/
│       └── GoldPrice.kt               Data model
│
├── ui/
│   ├── components/
│   │   └── EzButtonRow.kt             13 E-Z buttons composable
│   ├── screens/
│   │   ├── GoldScreen.kt              Operator pricing screen
│   │   ├── DiamondScreen.kt           Weight/diameter visualizer
│   │   ├── LaserScreen.kt             Engraving simulator
│   │   ├── BatteryScreen.kt           Quick sale logger
│   │   └── AdminScreen.kt             Hidden dashboard
│   ├── theme/
│   │   ├── Color.kt                   Tiffany + Midnight palette
│   │   ├── Theme.kt                   Dark-only MaterialTheme
│   │   └── Type.kt                    Playfair + Roboto Mono scale
│   └── viewmodels/
│       └── MainViewModel.kt           AndroidViewModel, StateFlow
│
├── util/
│   ├── DpiCalibration.kt              DataStore px/mm ratio
│   ├── CsvExporter.kt                 CSV generation + FileProvider
│   ├── BackupManager.kt               Room DB backup + AES-256
│   └── FontManager.kt                 Built-in + external font loader
│
└── MainActivity.kt                    NavigationRail / BottomBar

app/src/test/java/com/luigi/jewelprov3/
└── domain/calculators/
    ├── GoldCalculatorTest.kt
    ├── DiamondCalculatorTest.kt
    └── CipherServiceTest.kt
```

---

## Data Flow Examples

### Gold Price Calculation
```
GoldScreen (UI)
  → user inputs: fixing string, titolo string, manifattura string, ezIndex, roundingMode
  → calls: MainViewModel.calculateGoldPrice(fixing, titoloInput=750, ...)
    → converts: titolo = 750 / 1000.0 = 0.750          ← ONLY HERE
    → calls: GoldCalculator.calculateRetailPrice(fixing, 0.750, ...)
    → calls: GoldCalculator.applyPsychologicalRounding(price, mode)
    → calls: CipherService.encode(internalCost)          ← on cost, NOT on retail price
  → GoldScreen displays: retailPrice + cipherString
```

### Battery Sale
```
BatteryScreen (UI)
  → tap button "CR2032"
  → calls: MainViewModel.insertSale(BatterySale(model="CR2032", saleDate=now, price=10.0))
    → calls: LocalRepository.insertSale(sale)
      → calls: BatterySaleDao.insertSale(sale)           ← suspend
  → allSales Flow updates automatically → UI recomposes
```

---

## Room Database

```kotlin
@Database(
    entities = [Brand::class, BatterySale::class, FixedCost::class],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun brandDao(): BrandDao
    abstract fun batterySaleDao(): BatterySaleDao
    abstract fun fixedCostDao(): FixedCostDao
    // Thread-safe singleton via companion object + @Volatile
}
```

Database name: `jewelprov3_database`
Migration strategy: `fallbackToDestructiveMigration()` for v1

---

## ViewModel Responsibilities

`MainViewModel` (single ViewModel for v1):
- Exposes `Flow<List<T>>` for all Room entities
- Contains `calculateGoldPrice()` — the ONLY place titolo is converted
- Contains `getCipherDisplay()` — encodes **internal cost**, never retail price
- Uses `viewModelScope` for all coroutine launches
- Receives `Application` context for AppDatabase instantiation

---

## Key Constraints (enforced always)

| Rule | Where enforced |
|---|---|
| No network calls, no internet permission | AndroidManifest.xml |
| No Android imports in domain/ | GoldCalculator, DiamondCalculator, CipherService |
| Titolo conversion only in ViewModel | MainViewModel.calculateGoldPrice() |
| Cipher only on internal cost | MainViewModel.getCipherDisplay() |
| Heavy processing on Dispatchers.Default | LaserScreen Floyd-Steinberg |
| DB writes are suspend | All DAO write methods |
| DB reads return Flow | All DAO read methods |
| Tests in test/, never in main/ | Enforced by folder structure |

---

## Admin Access (Hidden)

```kotlin
Modifier.pointerInput(Unit) {
    detectTapGestures(
        onLongPress = { /* navigate to AdminScreen */ }
    )
}
// Minimum 2 seconds long press on app logo
// No visible button, no label, no hint in customer-facing UI
```

---

## Font System

```
FontManager.getAvailableFonts(context)
  ├── Built-in: FontFamily.Monospace ("Tecnico")
  ├── Built-in: FontFamily.Serif ("Elegante")
  ├── Built-in: FontFamily.SansSerif ("Moderno")
  └── External: scan /sdcard/JewelProV3/fonts/ for .ttf/.otf
               load with Typeface.createFromFile()
               wrapped in try/catch — skip failures silently
```

Future font additions require only changes to `FontManager.kt`.
`LaserScreen.kt` never changes for new fonts.
