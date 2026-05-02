# AGENTS.md — AI Agent Instructions for JewelPro V3

This file contains permanent, binding instructions for all AI agents working on this project:
**Gemini (Android Studio / VS Code), Claude, GitHub Copilot, or any other AI assistant.**

Read this file entirely before writing any code, modifying any file, or making any suggestion.

---

## 1. PROJECT IDENTITY

- **App**: JewelPro V3 — professional Android app for a jewelry store
- **Package**: `com.luigi.jewelprov3`
- **Single source of truth**: `JEWELRY_OS_PRO_V3_SYSTEM_PROMPT.md`
- **This file** (`AGENTS.md`): permanent AI behavior rules
- **Status tracking**: `docs/memory/CURRENT_STATUS.md`

---

## 2. ABSOLUTE RULES (never violate)

### Offline-first
- The app has **zero network permissions**. Never add internet-related code, imports, or permissions.
- No Firebase, no REST calls, no cloud sync, no analytics, ever.

### Customer privacy
- The customer **never** sees: internal costs, cipher values, margins, fixing rate, manufacture costs.
- Only the final retail price (`FinalPrice`) is shown in customer-facing contexts.
- Cipher display is operator-only. Never pass retail price to `CipherService`.

### Language
- All **UI strings** (labels, buttons, messages, placeholders): **Italian**
- All **code, comments, variable names, function names**: **English**
- No exceptions.

### Architecture boundaries
- `domain/` layer: **pure Kotlin only** — zero Android imports (`Context`, `Activity`, etc.)
- `GoldCalculator`, `DiamondCalculator`, `CipherService` must never import anything from `android.*`
- UI layer has **zero business logic** — all calculations happen in ViewModel or domain layer

### Titolo conversion
- The titolo conversion (`750 → 0.750`) happens **only in `MainViewModel.calculateGoldPrice()`**
- Never convert in UI, never convert in GoldCalculator
- GoldCalculator always receives the decimal value

### Cipher usage
- `CipherService.encode()` is called **only on internal production cost**
- Never call it on the retail price (`FinalPrice`)
- This is enforced in `MainViewModel.getCipherDisplay()`

### Threading
- Floyd-Steinberg dithering: always `Dispatchers.Default`, never main thread
- Room writes: always `suspend` functions
- Room reads: always return `Flow<>`
- Heavy I/O (backup, export): always `Dispatchers.IO`

---

## 3. ARCHITECTURE RULES

### Layer dependencies (strict)
```
UI → ViewModel → Repository → DAO → Room
UI → ViewModel → Domain (calculators)
util/ → can be used by any layer
```
**Violations**: UI never accesses DAO directly. Domain never accesses Repository.

### ViewModel
- Single `MainViewModel` extends `AndroidViewModel`
- Use `viewModelScope` for all coroutines
- Expose `StateFlow` or `Flow` to UI — never raw mutable state

### Room
- All entities: `data class` with `@Entity`, `@PrimaryKey(autoGenerate = true)`
- All DAOs: `interface` with `@Dao`
- No business logic inside entities or DAOs

### FontManager
- `LaserScreen` never loads fonts directly — always calls `FontManager.getAvailableFonts()`
- New fonts require changes only to `FontManager.kt`

---

## 4. CODING STANDARDS

### Naming
```kotlin
// Classes: PascalCase
class GoldCalculator

// Functions: camelCase, descriptive verbs
fun calculateRetailPrice()
fun applyPsychologicalRounding()

// Constants: UPPER_SNAKE_CASE
val EZ_MULTIPLIERS: List<Double>
const val CREDIT_CARD_WIDTH_MM = 85.6f

// UI strings: always in strings.xml or inline Italian
Text("Calcolo Oro")
```

### Compose
- Use `remember` and `derivedStateOf` to minimize recomposition
- Avoid deep composition trees in pricing screens
- All composables accept `modifier: Modifier = Modifier` as parameter
- Minimum touch target: 48dp, preferred 64dp for tablet use

### Error handling
- Wrap all file/IO operations in `try/catch`
- Return `null` on failure, show `Toast` with Italian error message
- Never let exceptions propagate to the UI unhandled

---

## 5. TESTING RULES

### Location
- Unit tests: **always** in `app/src/test/java/com/luigi/jewelprov3/`
- Instrumented tests: `app/src/androidTest/java/com/luigi/jewelprov3/`
- **Never** place test files in `main/`

### Coverage requirements
- Every new calculator function must have a corresponding unit test
- Tests must verify: boundary values, typical values, edge cases (zero, negative)
- Use `assertEquals(expected, actual, delta)` for Double comparisons — always specify delta

### Test naming
```kotlin
@Test
fun `calculateRetailPrice returns correct price for ezIndex 0`() { }
```

---

## 6. COMMIT RULES

### Format
```
[Scope] Action — brief description

Examples:
GoldCalculator — fix psychological rounding to unit level
LaserScreen — add bounds clamping to drag gesture
AdminScreen — move fixing input to DataStore
Room — migrate KAPT to KSP, upgrade to 2.7
```

### When to commit
- After each module is implemented **and verified** (build + tests green)
- Before asking AI to rewrite or significantly modify an existing file
- After every bug fix, individually

### Never commit
- Broken builds
- Test files in wrong directory
- Files with unresolved TODO that should be resolved

---

## 7. AI WORKFLOW RULES

### Before writing any code
1. Read `JEWELRY_OS_PRO_V3_SYSTEM_PROMPT.md` entirely
2. Read `AGENTS.md` (this file)
3. Check `docs/memory/CURRENT_STATUS.md` for open bugs and next steps
4. Confirm understanding of the task
5. **Flag all ambiguities before writing code** — do not invent details silently

### File creation
- Folder structure: created **manually or via terminal** — never by AI autonomously
- File content: AI-generated, one module at a time
- After generation: human verifies in Android Studio before commit

### When Gemini is used
- Always attach `JEWELRY_OS_PRO_V3_SYSTEM_PROMPT.md` as context
- Use Android Studio Gemini (not VS Code) for implementation — it has Gradle context
- One module per session — do not ask Gemini to generate the entire codebase

### When Claude is used
- Strategy, architecture decisions, prompt preparation, bug analysis
- Review generated code for correctness against spec
- Prepare precise prompts for Gemini

---

## 8. KNOWN DECISIONS (do not reopen without discussion)

| Decision | Rationale |
|---|---|
| Single module for now | Complexity not justified at current scale |
| No Hilt/DI framework | Manual DI is sufficient for single-module single-ViewModel |
| KSP over KAPT | Better Kotlin 2.x compatibility, faster build |
| Room 2.7 | Required for Kotlin 2.1+ metadata compatibility |
| Dark theme only | Jewelry store context — no light mode needed |
| No light theme | Consistent premium dark aesthetic |
| `cbrt()` over `pow(1.0/3.0)` | Higher numerical precision for cubic root |
| Flow over LiveData | Modern Kotlin-first reactive approach |

---

## 9. OPEN ISSUES (as of 2026-04-29)

See `docs/memory/CURRENT_STATUS.md` for full bug list.

Priority bugs:
1. Fixing → must be in Admin/DataStore, not GoldScreen input
2. Cipher → must encode internal cost, not retail price
3. Psychological rounding → must round to unit, not centesimi
4. DiamondScreen → crashes (log needed)
5. LaserScreen camera → runtime permission missing (API 27)
6. LaserScreen drag → bounds clamping needed

---

## 10. FILES TO NEVER MODIFY WITHOUT EXPLICIT INSTRUCTION

| File | Reason |
|---|---|
| `JEWELRY_OS_PRO_V3_SYSTEM_PROMPT.md` | Single source of truth — only updated after architectural decisions |
| `AGENTS.md` | This file — updated only by project owner |
| `gradle/libs.versions.toml` | Version catalog — changes require full Gradle sync verification |
| `AndroidManifest.xml` | Permissions and FileProvider — changes have security implications |
| `AppDatabase.kt` | DB version and schema — changes require migration strategy |
