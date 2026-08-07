# zipline-ui — Medicine Reminder playground

**Kotlin Multiplatform** medicine reminder app with **SQLite (SQLDelight)**, **MVVM + Clean Architecture**, polished **Compose Multiplatform** UI, and **Cash App Zipline** hot-swappable guest rules.

> Public playground — not an official Cash App sample. Bootstrapped from [santimattius/kmp-zipline-example](https://github.com/santimattius/kmp-zipline-example).

## Features

- **Today** — pending / taken / skipped doses, progress, mark Taken or Skip
- **Medicines** — add / edit / delete with daily schedule time
- **SQLite** via SQLDelight (`MedReminder.db`)
- **Zipline hotswap** — guest `MedicineRulesService` supplies adherence tips + dose labels without reinstalling the host APK

## Architecture

```
presentation/   Voyager screens + ScreenModels (MVVM)
domain/         models, repository interfaces, use cases
data/           SQLDelight repository + DriverFactory (expect/actual)
core/           MedicineRulesService + Zipline host loader
server/         Kotlin/JS guest bound as MedicineRulesService
```

## Modules

| Module | Role |
|--------|------|
| `composeApp` | Host UI + SQLDelight + domain/data |
| `core` | Shared Zipline service API + host loader |
| `server` | Hot-swappable JS guest |

## Stack

- Zipline **1.17.0** · SQLDelight **2.0.2**
- Kotlin **2.0.21** · AGP **8.5.2** · Compose Multiplatform **1.7**
- Voyager · Koin · kotlinx-datetime · JVM **17**

## Prerequisites

- **JDK 17**
- **Android SDK** + `local.properties` → `sdk.dir=…` (gitignored)

```bash
export JAVA_HOME="$(/usr/libexec/java_home -v 17 2>/dev/null || echo /opt/homebrew/opt/openjdk@17/libexec/openjdk.jdk/Contents/Home)"
export ANDROID_HOME="${ANDROID_HOME:-$HOME/Library/Android/sdk}"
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

4. **Hot-swap tip text**: edit `server/.../MedicineRules.kt` → recompile server → host reloads manifest (~500ms poll) and shows the new adherence tip without a new Play Store build.

```bash
./gradlew :server:compileDevelopmentExecutableKotlinJsZipline
# leave python http.server running; open/refresh the app
```

## Packages / application id

| Piece | Value |
|-------|--------|
| Application id | `com.ch8n.medreminder` |
| App / host code | `com.ch8n.medreminder` |
| Zipline core | `com.ch8n.medreminder.core` |
| Guest server | `com.ch8n.medreminder.server` |
| SQLDelight | `com.ch8n.medreminder.data.local.db` |

## License / credit

Playground for learning Zipline + KMP. Original skeleton: santimattius/kmp-zipline-example.
