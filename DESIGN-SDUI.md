# Server-Driven UI (SDUI) System Design Document

**Project**: `zipline-ui` (Medication Reminder KMP Application)  
**Status**: Draft / Step 1 Source of Truth  
**Target Screen**: Today Screen (v1)  
**Infrastructure**: Cash App Zipline over Kotlin/JS (QuickJS)

---

## 1. Executive Summary & Architectural Vision

This document defines the production-quality system design for **Server-Driven UI (SDUI)** over Cash App Zipline in `zipline-ui`.

The primary objective is to allow the medication adherence **Today Screen** layout, banners, dose cards, call-to-actions, and messaging to be dynamically controlled, hot-swapped, and updated from a Kotlin/JS guest bundle executing in QuickJS—**without needing a native app release (APK/IPA update)**.

---

## 2. Goals & Non-Goals

### 2.1 Goals
- **Dynamic Layout & Messaging**: Host application renders the Today screen dynamically based on a UI node schema tree produced by the Kotlin/JS guest service.
- **Hot-Swappable UI Updates**: Manifest polling (~500ms in dev / configurable in prod) re-evaluates UI layout and re-emits updated UI trees instantly into `@Composable` screens.
- **Clean Architecture Compliance**: Presentation layer (`composeApp/.../presentation`) renders host UI nodes without importing Zipline or infrastructure contracts. Domain layer remains pure Kotlin. Data/Core bridge Zipline interfaces into domain repositories.
- **Type-Safe, Zipline-Safe Schema**: Schema uses Kotlin `@Serializable` primitives, lists, and a string type-discriminator field model optimized for Zipline JS serialization.
- **Host-Handled Actions**: Interactive elements (marking doses taken/skipped, navigation, refresh) emit structured action payloads (`SduiAction`) handled by host domain use cases.
- **Graceful Fallbacks**: Offline support, fallback host-side layout tree, and resilient rendering for unknown node types.

### 2.2 Non-Goals
- **No Guest `@Composable` Execution**: The Kotlin/JS QuickJS guest does not run Compose Multiplatform runtime. Guest only projects declarative UI tree DTOs.
- **No Unrestricted Dynamic Logic**: Closed component catalog for Today screen v1. Guest cannot inject arbitrary web views, raw CSS, or unvalidated canvas code.
- **No Medicines Form SDUI in v1**: Scope is restricted to the **Today Screen** layout in v1. Medicines list and editor retain standard native Compose views for now.

---

## 3. Core Architectural Constraints

1. **Zipline Bridge Constraints**:
   - `ZiplineService` methods can only accept and return `@Serializable` Kotlin data classes, primitives, `List`s, `Map`s, or other `ZiplineService` instances.
   - Polymorphic sealed hierarchies in Kotlin/JS QuickJS can encounter serialization overhead or edge-case compatibility issues. Therefore, the UI node model uses a **flat field model with string type discriminators** (`type: String`).
2. **KMP & Platform Constraints**:
   - **Android & iOS**: Execute real QuickJS engine via `ZiplineLoader` fetching live manifest over HTTP.
   - **Desktop JVM**: Zipline host engine is disabled on desktop JVM. Uses a static host stub (`DesktopTodaySduiUseCase`) to maintain fast Compose Hot Reload capability.
3. **Clean Architecture Boundary Rules**:
   ```
   [ Presentation (Compose UI + Voyager) ]
                    │
                    ▼
           [ Domain Port ] ◄──── [ Data Layer ] ────► [ Core (Zipline Host Adapter) ]
                                                             │
                                                             ▼
                                                    [ Server (JS Guest) ]
   ```

---

## 4. End-to-End Architecture Diagram

```
┌─────────────────────────────────────────────────────────────────────────┐
│ GUEST LAYER (:server)                                                   │
│ com.ch8n.medreminder.server.sdui.TodaySduiGuest                         │
│ Implements TodaySduiService (ZiplineService)                            │
│ Function: renderTodayScreen(payload: TodayPayload): SduiNode            │
└────────────────────────────────────┬────────────────────────────────────┘
                                     │ (Zipline JS RPC Bridge)
                                     ▼
┌─────────────────────────────────────────────────────────────────────────┐
│ CONTRACT LAYER (:core)                                                  │
│ com.ch8n.medreminder.core.sdui.TodaySduiService : ZiplineService        │
└────────────────────────────────────┬────────────────────────────────────┘
                                     │
                                     ▼
┌─────────────────────────────────────────────────────────────────────────┐
│ HOST ADAPTER LAYER (:core)                                              │
│ AndroidSduiUseCase / IosSduiUseCase                                     │
│ - Starts ZiplineLoader & polls manifest                                 │
│ - Re-emits TodayPayload state to TodaySduiService                       │
│ - Exposes StateFlow<SduiNode>                                           │
└────────────────────────────────────┬────────────────────────────────────┘
                                     │
                                     ▼
┌─────────────────────────────────────────────────────────────────────────┐
│ DATA LAYER (:composeApp/data)                                           │
│ com.ch8n.medreminder.data.sdui.TodaySduiRepositoryImpl                  │
│ Bridges Core SduiUseCase -> Domain TodaySduiRepository                   │
└────────────────────────────────────┬────────────────────────────────────┘
                                     │
                                     ▼
┌─────────────────────────────────────────────────────────────────────────┐
│ DOMAIN LAYER (:composeApp/domain)                                       │
│ com.ch8n.medreminder.domain.repository.TodaySduiRepository              │
│ Pure Kotlin interface re-exposing StateFlow<SduiNode>                   │
└────────────────────────────────────┬────────────────────────────────────┘
                                     │
                                     ▼
┌─────────────────────────────────────────────────────────────────────────┐
│ PRESENTATION LAYER (:composeApp/presentation)                           │
│ 1. TodayViewModel: Consumes TodaySduiRepository & dispatches SduiAction │
│ 2. SduiRenderNode: Recursive @Composable catalog renderer               │
└─────────────────────────────────────────────────────────────────────────┘
```

---

## 5. UI Node Schema & Closed Catalog (Today Screen v1)

The SDUI catalog for Today Screen v1 consists of **8 closed component types**. Each node in the tree is represented by the Zipline-safe data class `SduiNode`.

### 5.1 Closed Node Catalog

| Node Type (`type`) | Description | Key Attributes / Usage |
|--------------------|-------------|------------------------|
| `COLUMN` | Vertical layout container | `children`, `alignment` (START, CENTER, END), `spacing` (dp) |
| `ROW` | Horizontal layout container | `children`, `alignment` (START, CENTER, END), `spacing` (dp) |
| `TEXT` | Standard typography | `text`, `style` (HEADER_1, HEADER_2, BODY, CAPTION, OVERLINE), `color` (PRIMARY, SECONDARY, ACCENT, SUCCESS, WARNING, ERROR) |
| `SPACER` | Empty dimension spacer | `height` (dp), `width` (dp) |
| `BANNER` | Tip / adherence card | `title`, `description`, `icon` (INFO, CHECK, LIGHTBULB, ALERT), `variant` (INFO, SUCCESS, WARNING) |
| `DOSE_CARD` | Medication dose item | `doseId`, `medicineName`, `dosageLabel`, `scheduledTime`, `status` (PENDING, TAKEN, SKIPPED) |
| `BUTTON` | Interactive CTA button | `text`, `action` (`SduiAction`), `variant` (PRIMARY, SECONDARY, TEXT, OUTLINED), `enabled` |
| `EMPTY_STATE` | Placeholder for empty dose list | `title`, `subtitle`, `action` (`SduiAction`) |

---

## 6. Zipline-Safe Field Model Specification

To guarantee seamless JSON serialization across QuickJS Kotlin/JS and Host platforms without reflection or complex polymorphic registration overhead, `SduiNode` uses a unified, flat field structure with type discriminators.

### 6.1 `SduiNode` Model
```kotlin
package com.ch8n.medreminder.core.sdui

import kotlinx.serialization.Serializable

@Serializable
data class SduiNode(
    val type: String,
    val id: String,
    val text: String? = null,
    val title: String? = null,
    val description: String? = null,
    val style: String? = null,
    val color: String? = null,
    val icon: String? = null,
    val variant: String? = null,
    val alignment: String? = null,
    val spacing: Int? = null,
    val height: Int? = null,
    val width: Int? = null,
    val doseId: String? = null,
    val medicineName: String? = null,
    val dosageLabel: String? = null,
    val scheduledTime: String? = null,
    val status: String? = null,
    val enabled: Boolean? = null,
    val action: SduiAction? = null,
    val children: List<SduiNode> = emptyList(),
    val extras: Map<String, String> = emptyMap(),
)
```

---

## 7. Host-Handled Actions Contract

Interactions inside SDUI components (e.g. clicking "Mark Taken", tapping a Banner button, clicking "Add Medicine" on an Empty State) emit an `SduiAction` object up to `TodayViewModel`.

### 7.1 Action Data Structure
```kotlin
package com.ch8n.medreminder.core.sdui

import kotlinx.serialization.Serializable

@Serializable
data class SduiAction(
    val type: String,
    val arg: String? = null,
    val payload: Map<String, String> = emptyMap(),
)
```

### 7.2 Action Type Catalog & Host Dispatch Logic

| Action Type (`type`) | `arg` Parameter | Host Domain Handling |
|----------------------|-----------------|----------------------|
| `mark_taken` | `doseId` (String) | Calls `MarkDoseTaken(doseId)` use case, re-refreshes today's doses database snapshot. |
| `mark_skipped` | `doseId` (String) | Calls `MarkDoseSkipped(doseId)` use case, re-refreshes today's doses database snapshot. |
| `open_medicines` | N/A | Voyager navigator pushes `MedicinesScreen`. |
| `refresh` | N/A | Calls `TodayViewModel.refresh()`. |

---

## 8. Host-to-Guest Payload Snapshot (`TodayPayload`)

The Guest JS implementation is **stateless and functional**:
```kotlin
fun renderTodayScreen(payload: TodayPayload): SduiNode
```

When local SQLite database state changes (e.g. dose marked taken, new medicine added), the host snapshot is passed into `TodayPayload` and sent across Zipline RPC to generate a fresh `SduiNode` tree.

### 8.1 Data Classes
```kotlin
package com.ch8n.medreminder.core.sdui

import kotlinx.serialization.Serializable

@Serializable
data class TodayPayload(
    val dateLabel: String,
    val summary: AdherenceSummaryPayload,
    val doses: List<DosePayload>,
)

@Serializable
data class AdherenceSummaryPayload(
    val totalCount: Int,
    val takenCount: Int,
    val pendingCount: Int,
    val skippedCount: Int,
)

@Serializable
data class DosePayload(
    val id: String,
    val medicineId: String,
    val medicineName: String,
    val dosageText: String,
    val scheduledTime: String,
    val status: String, // "PENDING", "TAKEN", "SKIPPED"
)
```

---

## 9. Hot-Swap & State Lifecycle

```
[ Local Database Update ] ──► [ GetTodayDoses UseCase ]
                                         │
                                         ▼
                                 [ TodayPayload ]
                                         │
                                         ▼
┌─────────────────────────────────────────────────────────────────┐
│ Zipline Host Loader (Manifest Poll ~500ms)                      │
│ - On Manifest Change / Poll:                                    │
│   1. Load new JS bundle into QuickJS                            │
│   2. Take TodaySduiService                                      │
│   3. Invoke todaySduiService.renderTodayScreen(currentPayload)  │
│   4. Emit new SduiNode to StateFlow<SduiNode>                   │
│   5. Close previous Zipline instance                            │
└────────────────────────────────┬────────────────────────────────┘
                                 │
                                 ▼
                   [ StateFlow<SduiNode> Re-emits ]
                                 │
                                 ▼
               [ TodayScreen Compose Recomposition ]
```

---

## 10. Service Architecture Decision: Split vs. Merge

### Decision: Dedicated `TodaySduiService` (Separate from `MedicineRulesService`)

#### Rationale:
1. **Single Responsibility Principle**:
   - `MedicineRulesService` provides low-level micro-rules (adherence tip string calculation, label formatting).
   - `TodaySduiService` provides high-level screen layout composition (`renderTodayScreen(payload: TodayPayload): SduiNode`).
2. **Backward Compatibility & Phased Migration**:
   - Keeping `MedicineRulesService` intact prevents breaking existing guest implementations or host unit tests during the SDUI transition.
3. **Internal Integration in Guest**:
   - Inside the Kotlin/JS guest module (`server`), `TodaySduiGuest` internally delegates string tip calculation to `MedicineRules`, composing the text directly into `BANNER` and `DOSE_CARD` nodes inside the returned `SduiNode` tree.

---

## 11. Layer Placement Matrix

| Item / File | Package | Module | Responsibility |
|-------------|---------|--------|----------------|
| `TodaySduiService` | `com.ch8n.medreminder.core.sdui` | `:core` | Zipline contract interface defining `renderTodayScreen`. |
| `SduiNode`, `SduiAction`, `TodayPayload` | `com.ch8n.medreminder.core.sdui` | `:core` | Zipline-safe `@Serializable` DTO models. |
| `TodaySduiUseCase` | `com.ch8n.medreminder.core.sdui` | `:core` | Host engine loader interface managing Zipline lifecycle and emitting `StateFlow<SduiNode>`. |
| `AndroidTodaySduiUseCase` | `com.ch8n.medreminder.core.sdui` | `:core` | Android platform implementation using `ZiplineLoader`. |
| `IosTodaySduiUseCase` | `com.ch8n.medreminder.core.sdui` | `:core` | iOS platform implementation using `ZiplineLoader`. |
| `TodaySduiGuest` | `com.ch8n.medreminder.server.sdui` | `:server` | Kotlin/JS guest implementation of `TodaySduiService`. |
| `js.kt` | `com.ch8n.medreminder.server` | `:server` | Binds `TodaySduiGuest` to Zipline environment. |
| `TodaySduiRepository` | `com.ch8n.medreminder.domain.repository` | `:composeApp` | Pure domain interface exposing `StateFlow<SduiNode>` & `updatePayload()`. |
| `TodaySduiRepositoryImpl` | `com.ch8n.medreminder.data.sdui` | `:composeApp` | Data repository adapting `TodaySduiUseCase` to domain. |
| `DesktopTodaySduiUseCase` | `com.ch8n.medreminder.desktop` | `:composeApp` | Desktop JVM host stub returning static fallback `SduiNode` tree. |
| `SduiRenderNode.kt` | `com.ch8n.medreminder.presentation.today.sdui` | `:composeApp` | Recursive `@Composable` renderer mapping `SduiNode` to Compose layout. |
| `TodayViewModel` | `com.ch8n.medreminder.presentation.today` | `:composeApp` | Consumes `TodaySduiRepository`, emits UI state, dispatches `SduiAction`. |

---

## 12. Desktop Sandbox & Stub Strategy

On **Desktop JVM**, Zipline engine hosting is disabled to maintain support for Compose UI Hot Reload (`./gradlew :composeApp:hotRunDesktop`).

### Strategy:
1. `DesktopTodaySduiUseCase` is instantiated in `desktopMain`.
2. When `updatePayload(payload)` is called on Desktop, `DesktopTodaySduiUseCase` executes a local Kotlin fallback function `renderDesktopFallbackSdui(payload: TodayPayload): SduiNode`.
3. This generates an identical default `SduiNode` tree without requiring QuickJS or HTTP Zipline manifest servers running during desktop development.

---

## 13. Resilience, Error Handling & Failure Modes

1. **Manifest Load / Network Failure**:
   - If Zipline fails to fetch `manifest.zipline.json` or encounters a JS execution error, host `TodaySduiUseCase` catches the exception and falls back to a locally constructed default `SduiNode` tree.
2. **Unknown Node Type**:
   - If JS guest emits an unrecognized `type` (e.g. from a newer guest version), `SduiRenderNode` safely ignores the node or renders a fallback invisible container (`Spacer(0.dp)`), preventing UI crashes.
3. **Malformed Payload / Deserialization Failure**:
   - Host logs error silently and retains the last valid re-emitted `SduiNode` tree.

---

## 14. Phased Implementation Roadmap

- **Step 1 (Completed)**: Architecture & System Design Specification (`DESIGN-SDUI.md`).
- **Step 2 (Completed)**: Core Schema & Service Contracts implementation in `:core` and `:server` (`TodaySduiService`, `SduiNode`, `TodayPayload`, `TodaySduiGuest`).
- **Step 3 (Next)**: Host Engine & Data Layer wiring (`TodaySduiUseCase`, `AndroidTodaySduiUseCase`, `DesktopTodaySduiUseCase`, `TodaySduiRepositoryImpl`).
- **Step 4**: Presentation RenderNode & Today Screen Hybrid integration (`SduiRenderNode` @Composable registry & `TodayViewModel` action handler).

---

## 15. Explicit v1 Schema API Specification (Ready for Code)

This section provides the exact Kotlin source interface and data class signatures ready for direct implementation in Step 2.

```kotlin
// File: core/src/commonMain/kotlin/com/ch8n/medreminder/core/sdui/TodaySduiService.kt
package com.ch8n.medreminder.core.sdui

import app.cash.zipline.ZiplineService

interface TodaySduiService : ZiplineService {
    fun renderTodayScreen(payload: TodayPayload): SduiNode
}
```

```kotlin
// File: core/src/commonMain/kotlin/com/ch8n/medreminder/core/sdui/SduiModels.kt
package com.ch8n.medreminder.core.sdui

import kotlinx.serialization.Serializable

@Serializable
data class SduiNode(
    val type: String,
    val id: String,
    val text: String? = null,
    val title: String? = null,
    val description: String? = null,
    val style: String? = null,
    val color: String? = null,
    val icon: String? = null,
    val variant: String? = null,
    val alignment: String? = null,
    val spacing: Int? = null,
    val height: Int? = null,
    val width: Int? = null,
    val doseId: String? = null,
    val medicineName: String? = null,
    val dosageLabel: String? = null,
    val scheduledTime: String? = null,
    val status: String? = null,
    val enabled: Boolean? = null,
    val action: SduiAction? = null,
    val children: List<SduiNode> = emptyList(),
    val extras: Map<String, String> = emptyMap(),
)

@Serializable
data class SduiAction(
    val type: String,
    val arg: String? = null,
    val payload: Map<String, String> = emptyMap(),
)

@Serializable
data class TodayPayload(
    val dateLabel: String,
    val summary: AdherenceSummaryPayload,
    val doses: List<DosePayload>,
)

@Serializable
data class AdherenceSummaryPayload(
    val totalCount: Int,
    val takenCount: Int,
    val pendingCount: Int,
    val skippedCount: Int,
)

@Serializable
data class DosePayload(
    val id: String,
    val medicineId: String,
    val medicineName: String,
    val dosageText: String,
    val scheduledTime: String,
    val status: String,
)
```
