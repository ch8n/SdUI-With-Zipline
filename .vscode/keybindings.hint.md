# IntelliJ / Android Studio keybindings in VS Code

## Extension (primary)

**IntelliJ IDEA Keybindings** — `k--kato.intellij-idea-keybindings`  
Ports the bulk of JetBrains shortcuts (navigation, refactor, debug, VCS, etc.).

Also: `editor.multiCursorModifier` = **`alt`** so **⌘+Click** = Go to Definition (IDEA-style). Multi-cursor = **⌥+Click**.

## User overrides (`~/Library/Application Support/Code/User/keybindings.json`)

| Shortcut | Action (VS Code) | IDEA-ish meaning |
|----------|------------------|------------------|
| **⌘F9** / **⌃F9** | Default build task | Make / Build |
| **⇧F10** / **⌃R** | Task `zipline: installDebug` | Run |
| **⌘⇧F9** | Task `zipline: build all` | Full host+guest build |
| **⌘⇧L** | Task logcat | Logcat-ish |
| **⌘⇧I** | Java project config update | Gradle sync-ish |
| **⌘D** | Duplicate line | Duplicate |
| **⌘Y** | Delete line | Delete line |
| **⌘⌥L** | Format document | Reformat |
| **⌃⌥O** | Organize imports | Optimize imports |
| **⇧F6** | Rename | Rename |
| **⌥F7** | Find references | Find usages |
| **⌘B** | Go to definition | Declaration |
| **⌘⌥B** | Go to implementation | Implementations |
| **⌘⇧A** | Command palette | Find Action |
| **⌘E** | Recent | Recent files |
| **⌘O** / **⌘P** | Quick Open | Go to file |
| **⌘1** | Explorer | Project |
| **⌘5** | Debug | Debug tool window |
| **⌘7** | Outline | Structure |
| **⌘9** | SCM | Git |
| **⌥F12** | Terminal | Terminal |
| **⌥↑/↓** | Expand/shrink selection | Extend selection |
| **⌘⇧↑/↓** | Move line | Move statement |

Reload window after install: **⌘⇧P** → `Developer: Reload Window`.

## Gaps

- **Double-Shift** (Search Everywhere) — not a valid VS Code chord; use **⌘⇧A** / **⌘P**.
- **⌃⌃** (Run Anything) — use Gradle sidebar or **⌘⇧P**.
- Compose Preview / Layout Inspector — still Android Studio (or `android studio …` when Studio is open).
