# Server-Driven UI (SDUI) System Design Document

**Project**: `SdUI-With-Zipline` (**SWZ**) — Medication Reminder KMP Application 
**Status**: Draft / Step 1 Source of Truth  
**Target Screen**: Today Screen (v1)  
**Infrastructure**: Cash App Zipline over Kotlin/JS (QuickJS)

---

## 1. Executive Summary & Architectural Vision

This document defines the production-quality system design for **Server-Driven UI (SDUI)** over Cash App Zipline in **SdUI-With-Zipline (SWZ)**.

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
   - **Desktop JVM**: Real JVM Zipline host / service integration available (`JvmMedicineRulesUseCase` / localhost:8080 development server support).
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

## 5. Presentation Schema = Design System Catalog

### 5.0 Principle (source of truth)

**The presentation schema is the design-system contract.** Guest code does not invent domain mega-widgets (`PROGRESS_CARD`, `BANNER`, free-form field dumps). It **composes screens and new UI** only from:

1. **Design-system components** — 1:1 with host `Pixel*` + catalog compounds (`DesignSystemCatalog` / `SduiNodeTypes`).
2. **Layout scaffolding** — `COLUMN` / `ROW` / `SPACER` / `TEXT` so you can build any screen tree.

| Layer | Owns | Does not own |
|-------|------|----------------|
| `TodayPayload` (domain snapshot) | counts, dose rows, medicine names | layout, styling, components |
| Guest (`TodaySduiGuest` / future screens) | map domain → **DS tree** | host Compose, domain use cases |
| Host `SduiRenderNode` | map `type` → Pixel* / compounds | business rules, payload shape |

**How to create a new component or screen:** compose existing catalog nodes (or add one host composable + one `SduiNodeTypes` entry + one `when` branch). Prefer composition over new opaque types.

Factories: `SduiDs` in `:core` (`pixelCard`, `doseCard`, `column`, …).

### 5.1 Layout scaffolding & Form Controls

| Node Type | Host | Key props |
|-----------|------|-----------|
| `COLUMN` | Column | `children`, `alignment`, `spacing` |
| `ROW` | Row | `children`, `alignment`, `spacing` |
| `BOX` | Box | `children` |
| `DIVIDER` | HorizontalDivider | `padding` |
| `SPACER` | Spacer | `height`, `width` |
| `TEXT` | Material Text | `text`, `style`, `color` |
| `TEXT_FIELD` | OutlinedTextField | `title` (label), `text` (value), `description` (placeholder), `action` |
| `LAZY_COLUMN` | LazyColumn | `children`, `spacing`, `height` |
| `LAZY_ROW` | LazyRow | `children`, `spacing`, `height` |
| `GRID` | Column of Rows (non-lazy) | `children`, `spacing`, `extras.columns` |
| `LAZY_GRID` | LazyVerticalGrid | `children`, `spacing`, `height`, `extras.columns` |

> **Note on Lazy layout nesting**: Do not nest `LAZY_COLUMN`, `LAZY_ROW`, or `LAZY_GRID` inside a parent `verticalScroll` container (such as in `TodaySduiContent`'s outer scroll view) without specifying explicit `height`. Unbounded vertical height constraints inside scrollable parent containers will cause Compose layout measurement errors. Guests should use `COLUMN` / `GRID` inside `verticalScroll` screens or host screens will drop outer scrolling when root is a `LAZY_*` layout type.
> 
> **Note on LocalTodaySdui Pipeline**: In production, `LocalTodaySdui` provides host environment context & Zipline service state down the Compose composition tree so Today screen components receive reactive SDUI updates.
> 
> **Note on Form SDUI Trees**: Forms (e.g. `SduiFormScreens.buildMedicineForm`) construct pure declarative `SduiNode` trees exposing structure, inputs, day selection chips, color pickers, and save buttons. Host form actions (`form_*`) update state flow reactively.

### 5.2 Layer A: Design-system primitives (`Pixel*`)

| Node Type | Host | Key props |
|-----------|------|-----------|
| `PIXEL_CARD` | `PixelCard` | `padding`, `borderWidth`, `color`, `children` |
| `PIXEL_BADGE` | `PixelBadge` | `text`, `color` |
| `PIXEL_PROGRESS` | `PixelProgressBar` | `progress` (0–100), `segments`, `color` |
| `PIXEL_BUTTON` | `PixelButton` | `text`, `action`, `variant`, `enabled` |
| `PIXEL_ICON_FRAME` | `PixelIconFrame` | `symbol`, `color` |
| `PIXEL_CHIP` | `PixelChip` | `text`, `selected`, `action` |

### 5.3 Layer B: Design-system compounds (catalog cards)

These exist because the host already has named components. Content props use **generic DS fields** (`title` / `text` / `description` / `status`), not domain names.

| Node Type | Host pattern | Key props |
|-----------|--------------|-----------|
| `DOSE_CARD` | dose surface | `id` (dose id), `title` (medicine), `text` (dosage), `description` (notes), `status`, `extras.scheduledTime`, `children` (`PIXEL_BUTTON`) |
| `EMPTY_STATE` | `EmptyState` | `title`, `description`, `text` (CTA label), `action` |
| `MEDICINE_CARD` | medicine list row | `title`, `text`, `symbol`, `extras.scheduleLabel` / `colorTag`, `children` |

**Not catalog types (compose instead):** progress header → `PIXEL_CARD` + `TEXT` + `PIXEL_PROGRESS` + `PIXEL_BADGE`s; tip banner → `PIXEL_CARD` + `PIXEL_ICON_FRAME` + `TEXT`. See `TodaySduiGuest`.

### 5.4 Semantic Color Tokens

Tokens map directly to `Theme.kt` color scheme roles rather than raw hex values in guest trees:

- `PRIMARY`: RetroTeal accent (`0xFF0E7C7B` light / `0xFF32D3C0` dark)
- `ON_PRIMARY`: On primary text/icon color (`0xFFFFFFFF`)
- `SECONDARY`: Secondary retro tone
- `ON_SURFACE`: Main body ink color (`0xFF191C1E` light / `0xFFE8ECEF` dark)
- `ON_SURFACE_MUTED`: Muted secondary text (`0xFF686E74` light / `0xFF9BA3AF` dark)
- `SUCCESS`: Taken status color (`0xFF278F59`)
- `WARNING`: Pending status color (`0xFFD97706`)
- `ERROR` / `DANGER`: Skipped / error status color (`0xFFDC2626`)
- `SURFACE`: Surface background
- `SURFACE_VARIANT`: Elevated/variant surface paper color

### 5.5 Text Styles & Typography Roles

Text styles map to Material3 typography roles defined in `Theme.kt`:

- `DISPLAY_SMALL`: 32.sp bold monospace time header
- `HEADLINE_SMALL`: 24.sp bold screen/section greeting header
- `TITLE_LARGE`: 18.sp bold card/section title
- `BODY_LARGE`: 15.sp normal body text
- `BODY_MEDIUM`: 13.sp normal secondary body text
- `LABEL_LARGE`: 13.sp bold monospace label
- `LABEL_MEDIUM`: 11.sp medium monospace progress header label
- `LABEL_SMALL`: 10.sp bold monospace badge/button label

*Backward-compatibility aliases*: `HEADER_1` -> `HEADLINE_SMALL`, `HEADER_2` -> `TITLE_LARGE`, `BODY` -> `BODY_MEDIUM`, `CAPTION` -> `LABEL_SMALL`, `OVERLINE` -> `LABEL_MEDIUM`.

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
    // Content
    val text: String? = null,
    val title: String? = null,
    val description: String? = null,
    val symbol: String? = null,
    val status: String? = null,
    // Tokens
    val style: String? = null,
    val color: String? = null,
    val icon: String? = null,
    val variant: String? = null,
    // Layout
    val alignment: String? = null,
    val spacing: Int? = null,
    val height: Int? = null,
    val width: Int? = null,
    val padding: Int? = null,
    val borderWidth: Int? = null,
    // Indicators / input
    val progress: Int? = null,
    val segments: Int? = null,
    val selected: Boolean? = null,
    val enabled: Boolean? = null,
    // Interaction + tree
    val action: SduiAction? = null,
    val children: List<SduiNode> = emptyList(),
    /** Escape hatch for rare component props (scheduledTime, colorTag, …). */
    val extras: Map<String, String> = emptyMap(),
)
```

---

## 7. Host-Handled Actions Contract

Interactions inside SDUI components (e.g. clicking "Mark Taken", empty-state CTA, chip taps) emit an `SduiAction` object up to the host ViewModel (`action.arg` carries ids such as doseId).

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
| `form_update_field` | field name (`name`, `dosageText`, `notes`, `hour`, `minute`) | Updates specified field in `MedicineFormViewModel` state (payload carries `value`). |
| `form_toggle_day` | `bitIndex` (0..6) | Toggles weekday selection bitmask in `MedicineFormViewModel`. |
| `form_set_color` | `colorTag` ("mint", "coral", etc.) | Updates selected color tag token in `MedicineFormViewModel`. |
| `form_save` | N/A | Triggers form validation and `addMedicine`/`updateMedicine` save logic. |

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
   - Inside the Kotlin/JS guest module (`server`), `TodaySduiGuest` internally delegates string tip calculation to `MedicineRules`, composing the text directly into `PIXEL_CARD` (tip card) and `DOSE_CARD` nodes inside the returned `SduiNode` tree.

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
| Desktop / JVM Zipline host | `com.ch8n.medreminder.core` / desktop DI | `:core` + `:composeApp` | Real QuickJS host + OkHttp manifest poll; static tree only as offline fallback. |
| `SduiRenderNode.kt` | `com.ch8n.medreminder.presentation.today.sdui` | `:composeApp` | Recursive `@Composable` renderer mapping `SduiNode` to Compose layout. |
| `TodayViewModel` | `com.ch8n.medreminder.presentation.today` | `:composeApp` | Consumes `TodaySduiRepository`, emits UI state, dispatches `SduiAction`. |

---

## 12. Desktop Host Strategy

On **Desktop JVM**, Zipline host runs via QuickJS + OkHttp against a local guest HTTP server (default `http://127.0.0.1:8080/manifest.zipline.json`), same contract as mobile. Compose Hot Reload (`./gradlew :composeApp:hotRunDesktop --auto`) stays compatible when guest assets are served from `server/build/zipline/Development`.

### Strategy:
1. Desktop host adapter loads the Zipline manifest and polls for guest updates (mirrors Android/iOS host path).
2. Guest tree is still pure `SduiNode` DTOs — no guest `@Composable`.
3. If the local guest server is down, host falls back to a static default `SduiNode` tree so desktop CHR can still run UI work.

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
- **Step 3 (Completed)**: Host Engine & Data Layer wiring (`TodaySduiUseCase`, `AndroidTodaySduiUseCase`, `DesktopTodaySduiUseCase`, `TodaySduiRepositoryImpl`).
- **Step 4 (Completed / Form Integration)**: Presentation RenderNode & Today Screen Hybrid integration (`SduiRenderNode` @Composable registry & `TodayViewModel` action handler). Medicine Form SDUI tree builder (`SduiFormScreens`) & `MedicineFormSduiContent` rendering pipeline fully wired.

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
    // Content
    val text: String? = null,
    val title: String? = null,
    val description: String? = null,
    val symbol: String? = null,
    val status: String? = null,
    // Tokens
    val style: String? = null,
    val color: String? = null,
    val icon: String? = null,
    val variant: String? = null,
    // Layout
    val alignment: String? = null,
    val spacing: Int? = null,
    val height: Int? = null,
    val width: Int? = null,
    val padding: Int? = null,
    val borderWidth: Int? = null,
    // Indicators / input
    val progress: Int? = null,
    val segments: Int? = null,
    val selected: Boolean? = null,
    val enabled: Boolean? = null,
    // Interaction + tree
    val action: SduiAction? = null,
    val children: List<SduiNode> = emptyList(),
    /** Escape hatch for rare component props (scheduledTime, colorTag, …). */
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
    val notes: String? = null,
)
```
