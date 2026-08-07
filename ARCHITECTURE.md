# Architecture & Package Structure

This document outlines the architecture, layer boundaries, MVVM patterns, and Zipline integration points for **SdUI-With-Zipline (SWZ)**.

---

## 1. Layers Overview

| Layer | Path | Role & Responsibilities |
|-------|------|-------------------------|
| **Presentation** | `composeApp/.../presentation/` | Compose Multiplatform UI views & Voyager ViewModels (`StateScreenModel`). Pure UI & view state handling. |
| **Domain** | `composeApp/.../domain/` | Pure Kotlin business models (`TodayDose`), repository interfaces (`MedicineRulesRepository`), and use cases (`GetTodayDoses`). Zero framework/infrastructure imports. |
| **Data** | `composeApp/.../data/` | Implementations of domain repositories (`MedicineRepositoryImpl`, `MedicineRulesRepositoryImpl`). Wraps databases (SQLDelight) and infrastructure (`MedicineRulesUseCase`). |
| **Core (Infrastructure)** | `core/...` | Infrastructure bridge. Contains Zipline API contracts (`MedicineRulesService`), engine loader (`host.kt`), and platform host adapters (`AndroidMedicineRulesUseCase`, `IosMedicineRulesUseCase`). |
| **Server (JS Guest)** | `server/...` | Kotlin/JS guest implementation (`MedicineRules.kt`) compiled to a Zipline JS bundle (QuickJS on host). Executes adherence rules dynamically. |
| **Platform** | `composeApp/.../[androidMain\|iosMain\|desktopMain]` | Platform specific wiring: SQLDelight `DriverFactory`, Koin `platformModule`, and platform host adapter instantiation. |

---

## 2. Dependency Rule

Dependencies enforce strict Clean Architecture boundaries:

```
[ Presentation ]  --->  [ Domain ]  <---  [ Data ]  --->  [ Core (Infrastructure) ]
                                             ^                        ^
                                             |                        |
                                    [ Platform Modules ]     [ Server (JS Guest) ]
```

### Strict Rules:
- **Domain is Pure**: Domain code depends **only** on Kotlin stdlib / Coroutines. It contains **no** imports from `core`, `server`, `app.cash.zipline`, or `app.cash.sqldelight`.
- **Presentation talks ONLY to Domain**: Presentation (ViewModels & Screens) consumes Domain interfaces and use cases. It **never** imports `com.ch8n.medreminder.core.*` or Zipline types.
- **Data wraps Infrastructure**: Data layer bridges infrastructure adapters (`MedicineRulesUseCase`) into clean Domain interfaces (`MedicineRulesRepository`).

---

## 3. MVVM Boundary

The application uses **Voyager** for navigation and ViewModel management:

- **View (Screen)**: Compose `@Composable` functions (e.g., `TodayContent`, `MedicinesScreen`). Dumb UI components collecting `StateFlow` from ViewModels.
- **ViewModel**: Voyager `StateScreenModel` classes (e.g., `TodayViewModel`, `MedicinesViewModel`). Manages screen UI state (`TodayUiState`) and delegates business operations to domain repositories / use cases.
- **Model**: Domain models (`TodayDose`, `AdherenceSummary`) and repository interfaces (`MedicineRulesRepository`).

---

## 4. Zipline Map

Zipline allows hot-swappable Kotlin/JS code to run inside the native host application.

```
+-----------------------------------------------------------------------------------+
| GUEST (server module)                                                             |
| com.ch8n.medreminder.server.MedicineRules (Implements MedicineRulesService)       |
+-----------------------------------------------------------------------------------+
                                         | (Zipline JS Bundle)
                                         v
+-----------------------------------------------------------------------------------+
| CONTRACT (core module)                                                            |
| com.ch8n.medreminder.core.MedicineRulesService : ZiplineService                   |
+-----------------------------------------------------------------------------------+
                                         |
                                         v
+-----------------------------------------------------------------------------------+
| HOST ADAPTER (core module)                                                        |
| AndroidMedicineRulesUseCase / IosMedicineRulesUseCase (Loads manifest over HTTP & runs QuickJS)  |
+-----------------------------------------------------------------------------------+
                                         |
                                         v
+-----------------------------------------------------------------------------------+
| DATA LAYER (composeApp commonMain)                                                |
| com.ch8n.medreminder.data.rules.MedicineRulesRepositoryImpl                       |
+-----------------------------------------------------------------------------------+
                                         |
                                         v
+-----------------------------------------------------------------------------------+
| DOMAIN LAYER (composeApp commonMain)                                              |
| com.ch8n.medreminder.domain.repository.MedicineRulesRepository                    |
+-----------------------------------------------------------------------------------+
                                         |
                                         v
+-----------------------------------------------------------------------------------+
| PRESENTATION LAYER (composeApp commonMain)                                        |
| com.ch8n.medreminder.presentation.today.TodayViewModel                            |
+-----------------------------------------------------------------------------------+
```

### Component Details:

| Zipline Role | Class / File | Package / Module | Responsibility |
|--------------|--------------|------------------|----------------|
| **Contract (Interface)** | `MedicineRulesService` | `com.ch8n.medreminder.core` (`core`) | `ZiplineService` interface defining `adherenceTip()` & `formatDoseLabel()`. |
| **Guest Implementation** | `MedicineRules` | `com.ch8n.medreminder.server` (`server`) | Kotlin/JS implementation running in JS engine. |
| **Guest Entry Point** | `js.kt` | `com.ch8n.medreminder.server` (`server`) | Binds `MedicineRules` instance to Zipline environment. |
| **Host Engine Loader** | `startZipline()` in `host.kt` | `com.ch8n.medreminder.core` (`core`) | Initializes Zipline host & polls manifest for updates. |
| **Host Adapter (Android)** | `AndroidMedicineRulesUseCase` | `com.ch8n.medreminder.core` (`core`) | Android loader fetching from `http://10.0.2.2:8080/manifest.zipline.json`. |
| **Host Adapter (iOS)** | `IosMedicineRulesUseCase` | `com.ch8n.medreminder.core` (`core`) | iOS loader fetching from `http://localhost:8080/manifest.zipline.json`. |
| **Desktop / JVM Host** | `JvmMedicineRulesUseCase` / `DesktopMedicineRulesUseCase` | `core` jvmMain + `composeApp` desktop | Real Zipline host; desktop DI loads `http://127.0.0.1:8080/manifest.zipline.json`. |
| **Data Adapter** | `MedicineRulesRepositoryImpl` | `com.ch8n.medreminder.data.rules` (`composeApp`) | Adapts `MedicineRulesUseCase` flows into Domain `MedicineRulesRepository`. |
| **Domain Interface** | `MedicineRulesRepository` | `com.ch8n.medreminder.domain.repository` (`composeApp`) | Pure Domain interface exposing `tip`, `doseLabel`, and adherence commands. |
| **ViewModel Consumer** | `TodayViewModel` | `com.ch8n.medreminder.presentation.today` (`composeApp`) | Consumes `MedicineRulesRepository` to expose UI state. |

---

## 5. Developer Guide: Where to Make Changes

### "Where do I change adherence tip logic or dose formatting?"
👉 Modify `server/src/commonMain/kotlin/com/ch8n/medreminder/server/MedicineRules.kt`.
Recompile the JS guest bundle with:
```bash
./gradlew :server:compileDevelopmentExecutableKotlinJsZipline
```
The running Android app will hot-swap the new rules automatically without needing an APK update.

### "Where do I change database schema or local persistence?"
👉 Modify SQLDelight definitions in `composeApp/src/commonMain/sqldelight/com/ch8n/medreminder/data/local/db/` or update `MedicineRepositoryImpl.kt` in `composeApp/src/commonMain/kotlin/com/ch8n/medreminder/data/local/`.

---

## 6. Desktop vs Android Differences

- **Android / iOS / Desktop (JVM)**: Real Zipline host via QuickJS (`AndroidMedicineRulesUseCase` / `IosMedicineRulesUseCase` / `JvmMedicineRulesUseCase`).
  - Android emulator: `http://10.0.2.2:8080/manifest.zipline.json`
  - iOS / Desktop: `http://127.0.0.1:8080/manifest.zipline.json` (or `localhost`)
- **Desktop** still uses Compose Hot Reload (`./gradlew :composeApp:hotRunDesktop --auto`). Guest hot-swap needs the Zipline HTTP server on **8080** serving `server/build/zipline/Development`.

---

## 7. Directory Tree

```
SdUI-With-Zipline/
├── ARCHITECTURE.md
├── README.md
├── composeApp/                     # Main KMP application module
│   ├── src/
│   │   ├── commonMain/
│   │   │   └── kotlin/com/ch8n/medreminder/
│   │   │       ├── data/
│   │   │       │   ├── local/      # SQLDelight repository & DriverFactory
│   │   │       │   └── rules/      # MedicineRulesRepositoryImpl (wraps MedicineRulesUseCase)
│   │   │       ├── di/             # Koin shared & presentation modules
│   │   │       ├── domain/
│   │   │       │   ├── model/      # Pure domain models (TodayDose, etc.)
│   │   │       │   ├── repository/ # Pure domain repository interfaces (MedicineRulesRepository)
│   │   │       │   └── usecase/    # Domain use cases (GetTodayDoses, etc.)
│   │   │       └── presentation/   # Voyager ScreenModels & Compose UI
│   │   │           ├── medicines/  # MedicinesScreen & MedicinesViewModel
│   │   │           └── today/      # TodayScreen & TodayViewModel
│   │   ├── androidMain/            # Android platform module & MedicineRulesUseCase DI
│   │   ├── desktopMain/            # Desktop platform module & DesktopMedicineRulesUseCase stub
│   │   └── iosMain/                # iOS platform module & MedicineRulesUseCase DI
├── core/                           # Zipline API & host infrastructure module
│   └── src/
│       ├── commonMain/             # MedicineRulesService & sdui/ (TodaySduiService, SduiNode schema)
│       ├── hostMain/               # host.kt (startZipline engine)
│       ├── androidMain/            # AndroidMedicineRulesUseCase
│       └── iosMain/                # IosMedicineRulesUseCase
└── server/                         # Kotlin/JS guest module
    └── src/
        ├── commonMain/             # MedicineRules.kt & sdui/ (TodaySduiGuest)
        └── jsMain/                 # js.kt (Zipline guest entry point)
```

---

## 8. Server-Driven UI (SDUI) Architecture

For the complete Server-Driven UI system design, Zipline QuickJS bridge contracts, component node schema catalog, host action dispatch lifecycle, and layer placement details, see [DESIGN-SDUI.md](DESIGN-SDUI.md).

