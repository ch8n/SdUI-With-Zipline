# SdUI-With-Zipline (SWZ)

**Kotlin Multiplatform** medicine reminder app with **Server-Driven UI (SDUI)**, **SQLite (SQLDelight)**, **MVVM + Clean Architecture**, polished **Compose Multiplatform** UI, and **Cash App Zipline** hot-swappable guest rules / trees.

| | |
|--|--|
| **Full name** | SdUI-With-Zipline |
| **Short** | **SWZ** |
| **Focus** | SDUI over Zipline (QuickJS) + local SQLDelight host |

> Public playground — not an official Cash App sample. Bootstrapped from [santimattius/kmp-zipline-example](https://github.com/santimattius/kmp-zipline-example).

## Features

- **Today** — pending / taken / skipped doses, progress, mark Taken or Skip (SDUI-driven tree)
- **Medicines** — add / edit / delete with daily schedule time
- **SQLite** via SQLDelight (`MedReminder.db`)
- **Zipline hotswap** — guest services (`MedicineRulesService`, SDUI guest) update without reinstalling the host APK

## Architecture

For complete architectural guidelines, Clean Architecture + MVVM layer boundaries, and Zipline host/guest component mappings, see [ARCHITECTURE.md](ARCHITECTURE.md).

For the SDUI schema, host action dispatch, and Zipline bridge contracts, see [DESIGN-SDUI.md](DESIGN-SDUI.md).

## Modules

| Module | Role |
|--------|------|
| `composeApp` | Host UI + SQLDelight + domain/data |
| `core` | Shared Zipline service API + host loader |
| `server` | Hot-swappable JS guest |

## Stack

- Zipline **1.21.0** · SQLDelight **2.0.2**
- Kotlin **2.1.21** · AGP **8.5.2** · Compose Multiplatform **1.8.2**
- Voyager · Koin · kotlinx-datetime · JVM **17** · compileSdk **35**

## Prerequisites

- **JDK 17**
- **Android SDK** + `local.properties` → `sdk.dir=…` (gitignored)

```bash
# Canonical JDK 17 (same path as ~/.zshrc and ~/.gradle/gradle.properties — avoids extra daemons)
export JAVA_HOME="/opt/homebrew/opt/openjdk@17/libexec/openjdk.jdk/Contents/Home"
export ANDROID_HOME="${ANDROID_HOME:-/opt/homebrew/share/android-commandlinetools}"
export PATH="$JAVA_HOME/bin:$ANDROID_HOME/platform-tools:$PATH"
```

## Build

```bash
./gradlew :server:compileDevelopmentExecutableKotlinJsZipline :composeApp:assembleDebug
```

- APK: `composeApp/build/outputs/apk/debug/composeApp-debug.apk`
- Guest: `server/build/zipline/Development/` (`manifest.zipline.json`)

## Run with KMM / Zipline hotswap

1. **Compile guest + host** (above).
2. **Serve guest artifacts** on port **8080**:

   ```bash
   python3 -m http.server 8080 --directory server/build/zipline/Development
   ```

3. **Install host** (emulator uses `10.0.2.2:8080`):

   ```bash
   ./gradlew :composeApp:installDebug
   ```

4. **Hot-swap tip text / SDUI guest**: edit `server/...` → recompile server → host reloads manifest (~500ms poll) without a new Play Store build.

```bash
./gradlew :server:compileDevelopmentExecutableKotlinJsZipline
# leave python http.server running; open/refresh the app
```

## Compose Hot Reload

Iterate on the **common** Compose UI from a **desktop JVM** sandbox without rebuilding the Android app or restarting the process. Hot Reload provisions its own JetBrains Runtime (JBR), so you keep working with the project's JDK 17 toolchain.

- Official docs: https://kotlinlang.org/docs/multiplatform/compose-hot-reload.html#use-compose-hot-reload
- Plugin: `org.jetbrains.compose.hot-reload` **1.1.1** (works with Compose Multiplatform **1.8.x**; `1.2.0+` needs CMP 1.10+)

### Prerequisites

- **JDK ≤ 21** for the JBR compatibility check (project stays on toolchain 17; Foojay in `settings.gradle.kts` provisions JBR).
- Desktop target: `composeApp` → `jvm("desktop")` (already configured).

### How to run (commands)

**Always run detached** (background + log). Do **not** block the agent shell / chat on a foreground `hotRunDesktop` process. Foreground is only for a human who wants the Gradle TTY in their own terminal.

From the repo root:

```bash
# 1) Env (once per shell) — must match ~/.gradle/gradle.properties org.gradle.java.home
export JAVA_HOME="/opt/homebrew/opt/openjdk@17/libexec/openjdk.jdk/Contents/Home"
export ANDROID_HOME="${ANDROID_HOME:-/opt/homebrew/share/android-commandlinetools}"
export PATH="$JAVA_HOME/bin:$ANDROID_HOME/platform-tools:$PATH"

# 2) Detached run with automatic reload (default — agents MUST use this):
nohup ./gradlew :composeApp:hotRunDesktop --auto > /tmp/swz-hot-reload.log 2>&1 &
# follow logs:  tail -f /tmp/swz-hot-reload.log
# stop:         pkill -f 'composeApp:hotRunDesktop'   # or kill the gradle PID

# 3) Foreground only if you are babysitting the process yourself:
# ./gradlew :composeApp:hotRunDesktop --auto

# 4) Manual UI reload (if needed):
./gradlew :composeApp:hotReloadDesktopMain
```

What you get:

| Detail | Value |
|--------|--------|
| Window title | **SWZ (Hot Reload)** |
| Frame | **Mobile portrait** `390 × 844` dp (resizable) |
| Always on top | Yes — easier to edit + watch |
| Auto-reload | Save Compose / common code (`⌘S` / Ctrl+S) |

### Related commands

```bash
# Plain desktop run (no hot reload agent)
./gradlew :composeApp:desktopRun

# Explicit main class
./gradlew :composeApp:hotRunDesktop --auto --mainClass com.ch8n.medreminder.MainKt

# Compile desktop only (no window)
./gradlew :composeApp:compileKotlinDesktop
```

### IDE (optional)

**IntelliJ / Android Studio** (best KMP support): open `composeApp/src/desktopMain/.../Main.kt` → gutter **Run** → **Run '…' with Compose Hot Reload** (same as `hotRunDesktop`).

**VS Code / Cursor** (workspace is pre-configured under `.vscode/`):

| Rule | Why |
|------|-----|
| Use **Kotlin by JetBrains** only (`JetBrains.kotlin-server`) | Official LS; owns diagnostics + Cmd+click |
| Do **not** install `fwcd.kotlin` | Dual LS → false errors + broken Go to Definition on KMP |
| JDK 17 | Pinned in `.vscode/settings.json` + `gradle.properties` |

If red squiggles return or **Cmd+click** does not jump to project `.kt` sources:

```bash
bash scripts/ide-reset-kotlin-lsp.sh
# then in the IDE: Developer: Reload Window
# wait for JetBrains Gradle import (status bar), then try Cmd+click again
```

VS Code tasks: `ide: reset Kotlin LS`, `ide: prewarm commonizer`.

> JetBrains Kotlin for VS Code is still **Alpha**; full KMP is maturing. After a clean import, **commonMain / Android / JVM** navigation works. Prefer IntelliJ/AS for heavy iOS expect/actual work.

### What runs on desktop

- Full SQLDelight stack via JDBC SQLite (`DriverFactory` desktop → `MedReminder.db` under `java.io.tmpdir`).
- Koin from `desktopMain/Main.kt` (`sharedModules` + `presentationModule` + desktop `platformModule`).
- `MedicineRulesUseCase` uses **real Zipline** on desktop (`DesktopMedicineRulesUseCase` → `JvmMedicineRulesUseCase`) loading `http://127.0.0.1:8080/manifest.zipline.json`.

> **Note:** **Compose UI hot reload** (CHR) and **Zipline guest hot-swap** are different pipes. On desktop you can run both: serve guest on **8080** + `hotRunDesktop --auto`. Guest tip/label/SDUI changes still need `:server:compile…Zipline` after editing guest Kotlin.

## Packages / application id

| Piece | Value |
|-------|--------|
| Application id | `com.ch8n.medreminder` |
| App / host code | `com.ch8n.medreminder` |
| Zipline core | `com.ch8n.medreminder.core` |
| Guest server | `com.ch8n.medreminder.server` |
| SQLDelight | `com.ch8n.medreminder.data.local.db` |
| Display name | **SWZ** (SdUI-With-Zipline) |

## License / credit

Playground for learning SDUI + Zipline + KMP. Original skeleton: santimattius/kmp-zipline-example.
