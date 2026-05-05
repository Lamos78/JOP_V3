# JewelPro V3 — Project Summary

Last reviewed: 2026-05-05

## Identity

| Field | Value |
|---|---|
| App Name | JewelPro V3 |
| Package | `com.luigi.jewelprov3` |
| Repository | `github.com/Lamos78/JOP_V3` |
| Local Path | `C:\03_AI_SENDBOX\APK Negozio\JOP_V3` |
| Target Device | Samsung Galaxy Tab A6 (SM-T585, Android 8.1, API 27) |
| Min SDK | API 21 |
| Offline | 100% — no network permissions, ever |

---

## Purpose

Dual-role professional app for a jewelry store:

1. **Operator tool** (internal, hidden from customer):
   - Gold pricing engine with degressive E-Z markup
   - Internal cost encoding via Cipher System
   - Diamond weight/diameter calculator
   - Fixed costs management and margin dashboard
   - Battery sales ledger
   - Laser engraving preview simulator

2. **Customer-facing output**:
   - Only the final retail price is ever shown externally
   - Cipher costs, margins, and internal data are never visible to the customer

---

## Tech Stack

| Layer | Technology |
|---|---|
| Language | Kotlin 2.3.21 |
| UI | Jetpack Compose + Material3 |
| Architecture | MVVM + Clean Architecture (single module) |
| Local DB | Room 2.7.0 (KSP annotation processor) |
| Preferences | DataStore Preferences |
| Async | Kotlin Coroutines + Flow |
| DI | Manual (no Hilt yet) |
| Build | Gradle with `libs.versions.toml` version catalog |
| Tests | JUnit4 unit tests |

---

## Core Business Logic

### Gold Pricing Formula
```
FinalPrice = ((Fixing + 0.57) * Titolo + 6 + ManufactureValue) * EZ_Multiplier * 1.22
```
- `Fixing`: daily gold rate, entered once in Admin → stored in DataStore
- `0.57`: fixed refining cost (€/gram)
- `Titolo`: gold purity — UI shows `750`, ViewModel converts to `0.750` before GoldCalculator
- `6`: fixed base constant
- `EZ_Multiplier`: degressive multiplier from 13-button E-Z system

### E-Z Degressive Markup (13 steps)
```kotlin
val EZ_MULTIPLIERS = List(13) { i -> 2.2 - i * ((2.2 - 1.7) / 12.0) }
// E=2.2, F=2.1583, ... K=1.95, ... Z=1.7
```
Buttons labeled: **E F G H I J K L M N O P Z**

### Cipher System (internal cost encoding)
```
0→X  1→D  2→O  3→R  4→E  5→M  6→I  7→F  8→A  9→N
Example: 12.50 → DO.MX
```
Applied only to internal costs. Never shown to customer.

### Psychological Rounding
Rounds to nearest unit with suffix:
- `.00` → €270.00
- `.05` → €275.00
- `.09` → €279.00

### Diamond Calculator
```kotlin
diameter = 6.5 * cbrt(carats)   // weight → diameter
carats   = (diameter / 6.5).pow(3.0)  // diameter → weight
```

---

## UI Theme

| Role | Value |
|---|---|
| Primary / Accent | Tiffany Blue `#0ABAB5` |
| Background | Midnight Navy `#0F172A` |
| Surface | Dark Slate `#1E293B` |
| On-surface | Off White `#F1F5F9` |
| Titles | Playfair Display (serif, premium) |
| Numerics | Roboto Mono (monospaced, aligned) |
| Body | Roboto Regular |
| Type scale base | 28sp titles / 16sp body / 24sp primary numbers |

---

## Security & Privacy

- Cipher System masks all internal costs from customer view
- Admin section accessible only via 2-second long press on logo
- Backup: unencrypted by default (offline app), optional AES-256/CBC/PKCS5Padding with PIN
- No network permissions declared or used

---

## Key Architectural Decisions

1. Titolo conversion (`750 → 0.750`) happens **only in ViewModel**, never in UI or GoldCalculator
2. GoldCalculator and CipherService are **pure Kotlin objects** — zero Android imports
3. Fixing stored in **DataStore**, entered once per day in Admin, not in GoldScreen
4. FontManager abstracts built-in and external fonts — LaserScreen never loads fonts directly
5. External fonts loaded from `/sdcard/JewelProV3/fonts/` at runtime — no APK update needed
6. Floyd-Steinberg dithering always runs on `Dispatchers.Default` — never on main thread
7. All write operations in DAOs are `suspend` functions; reads return `Flow<>`
