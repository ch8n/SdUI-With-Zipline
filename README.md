# zipline-ui

**Public playground** for [Cash App Zipline](https://github.com/cashapp/zipline) on **Kotlin Multiplatform** (Android-first), with **Compose Multiplatform** host UI.

The host app loads **dynamic Kotlin/JS guest code** over the network and talks to it through `ZiplineService` APIs — so you can change “backend” guest logic without shipping a new store build.

> Not an official Cash App sample. Bootstrapped from [santimattius/kmp-zipline-example](https://github.com/santimattius/kmp-zipline-example) (standalone Maven deps). Official monorepo samples (`cashapp/zipline`, `cashapp/redwood` Treehouse) need their parent repos.

## What this playground is for

- Learn Zipline host + guest split on a real Android app
- Experiment with dynamic Kotlin/JS delivery (`manifest.zipline.json` + `.zipline` artifacts)
- Wire Compose UI → shared services → network-loaded guest code
- Optional next step: full **dynamic native UI** via Cash App **Treehouse** (Redwood + Zipline)

## Modules

| Module | Role |
|--------|------|
| `composeApp` | Compose Multiplatform host UI (Android + iOS targets) |
| `core` | Shared `ZiplineService` + host `ZiplineLoader` |
| `server` | Kotlin/JS guest (Zipline Gradle plugin) → served artifacts |

## Stack

- Zipline **1.17.0**
- Kotlin **2.0.21** · AGP **8.5.2** · Compose Multiplatform **1.7.0**
- JVM toolchain **17**

## Prerequisites

- **JDK 17**
- **Android SDK** (platform **34** + build-tools) and `local.properties` with `sdk.dir=…` (file is gitignored)
- Optional: [Android CLI](https://developer.android.com/tools/agents/android-cli) (`android`) for emulator/SDK helpers

Example env (macOS Homebrew):

```bash
export JAVA_HOME="$(/usr/libexec/java_home -v 17 2>/dev/null || echo /opt/homebrew/opt/openjdk@17/libexec/openjdk.jdk/Contents/Home)"
export ANDROID_HOME="${ANDROID_HOME:-$HOME/Library/Android/sdk}"
export ANDROID_SDK_ROOT="$ANDROID_HOME"
export PATH="$JAVA_HOME/bin:$ANDROID_HOME/platform-tools:$PATH"
```

Create `local.properties` at the repo root:

```properties
sdk.dir=/path/to/your/Android/sdk
```

## Build

```bash
./gradlew :server:compileDevelopmentExecutableKotlinJsZipline :composeApp:assembleDebug
```

- Debug APK: `composeApp/build/outputs/apk/debug/composeApp-debug.apk`
- Zipline guest output: `server/build/zipline/Development/` (includes `manifest.zipline.json`)

## Run (dynamic guest)

1. **Serve guest artifacts** on port **8080**:

   ```bash
   python3 -m http.server 8080 --directory server/build/zipline/Development
   ```

   Manifest URL: `http://localhost:8080/manifest.zipline.json`

2. **Install the host app**:

   ```bash
   ./gradlew :composeApp:installDebug
   ```

Emulator → host loopback is usually `10.0.2.2:8080` (see `Dependencies.android.kt`).  
Physical device → use your machine’s LAN IP for the manifest URL.

## VS Code (optional)

Workspace hints under `.vscode/`:

- Recommended extensions (Kotlin by JetBrains, Java/Gradle pack, IntelliJ keybindings, …)
- Tasks: assemble / install / compile guest / serve guest

Copy/adapt JDK & SDK paths in your own User settings or shell env — committed workspace files stay portable where possible.

IntelliJ-style shortcuts: install [`k--kato.intellij-idea-keybindings`](https://marketplace.visualstudio.com/items?itemName=k--kato.intellij-idea-keybindings).

**Note:** There is no full Jetpack Compose `@Preview` in VS Code. Use an emulator/device, or Android Studio for previews/profiler.

## Ideas / next experiments

- [ ] Rebrand packages from `com.santimattius.*` to your namespace  
- [ ] Bump Zipline host/runtime pair  
- [ ] Explore Treehouse / Redwood for dynamic widgets  
- [ ] CI that builds guest + host on every PR  

## License / credit

Upstream example: [santimattius/kmp-zipline-example](https://github.com/santimattius/kmp-zipline-example).  
Zipline: [cashapp/zipline](https://github.com/cashapp/zipline) (Apache-2.0).

This playground is shared for learning and experimentation.
