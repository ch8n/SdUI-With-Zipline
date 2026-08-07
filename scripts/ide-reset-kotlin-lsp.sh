#!/usr/bin/env bash
# Reset VS Code / Cursor Kotlin language-server state for this KMP repo.
# Fixes: false red squiggles, failed Gradle import, broken Cmd+click (Go to Definition).
#
# Usage (from repo root):
#   bash scripts/ide-reset-kotlin-lsp.sh
# Or VS Code task: "ide: reset Kotlin LS"

set -euo pipefail

ROOT="$(cd "$(dirname "$0")/.." && pwd)"
cd "$ROOT"

JDK_HOME="${JAVA_HOME:-/opt/homebrew/opt/openjdk@17/libexec/openjdk.jdk/Contents/Home}"
export JAVA_HOME="$JDK_HOME"
export PATH="$JAVA_HOME/bin:$PATH"

echo "==> JDK: $JAVA_HOME"
java -version

echo "==> Stop Gradle daemons (clear IDE-tainted workers)"
./gradlew --stop || true

echo "==> Pre-warm K/N commonizer (IDE import often fails mid-commonize)"
./gradlew \
  :core:commonizeNativeDistribution \
  :composeApp:commonizeNativeDistribution \
  --quiet

echo "==> Clear JetBrains Kotlin LS + fwcd workspace caches for this folder"
# VS Code / Cursor workspaceStorage is hashed; match by workspace.json path
clear_ws_caches() {
  local base="$1"
  [[ -d "$base" ]] || return 0
  find "$base" -type f -name 'workspace.json' 2>/dev/null | while read -r wj; do
    if grep -q "$ROOT" "$wj" 2>/dev/null || grep -q "SdUI-With-Zipline\|zipline-ui\|SWZ" "$wj" 2>/dev/null; then
      local dir
      dir="$(dirname "$wj")"
      echo "    clearing $dir/JetBrains.kotlin-server"
      rm -rf "$dir/JetBrains.kotlin-server" "$dir/fwcd.kotlin" 2>/dev/null || true
      # Stale Eclipse Java model can also block navigation into .kt sources
      if [[ -d "$dir/redhat.java" ]]; then
        echo "    clearing $dir/redhat.java (will reimport on reload)"
        rm -rf "$dir/redhat.java"
      fi
    fi
  done
}

clear_ws_caches "$HOME/Library/Application Support/Code/User/workspaceStorage"
clear_ws_caches "$HOME/Library/Application Support/Cursor/User/workspaceStorage"

echo "==> Remove fwcd.kotlin if present (dual LS breaks KMP diagnostics + Cmd+click)"
if command -v code >/dev/null 2>&1; then
  code --uninstall-extension fwcd.kotlin 2>/dev/null || true
  code --install-extension JetBrains.kotlin-server 2>/dev/null || true
fi
if command -v cursor >/dev/null 2>&1; then
  cursor --uninstall-extension fwcd.kotlin 2>/dev/null || true
  cursor --install-extension JetBrains.kotlin-server 2>/dev/null || true
fi

echo ""
echo "Done."
echo "Next in VS Code / Cursor:"
echo "  1. Command Palette → Developer: Reload Window"
echo "  2. Open any .kt file; wait for JetBrains Gradle import (status bar)"
echo "  3. If still stuck: Command Palette → Kotlin: Clear Caches and Restart Language Server"
echo "  4. Cmd+click should jump to project sources after import finishes"
echo ""
echo "Note: JetBrains Kotlin for VS Code is Alpha; full KMP is still maturing."
echo "      Android / JVM / commonMain navigation works after a clean import;"
echo "      iOS-only edges may still be limited until KMP support lands."
