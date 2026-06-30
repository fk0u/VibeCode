# VibeCode 🚀

**A VS Code-like code editor for Android — fully offline, powerful, and beautiful.**

VibeCode is a professional code editor built for Android phones and tablets, designed to be the best mobile IDE alternative for developers who don't have access to a laptop. Powered by **Monaco Editor** (the same engine behind VS Code) running offline via WebView.

## ✨ Features

### Code Editor (Monaco)
- **Full Monaco Editor** — syntax highlighting for 100+ languages
- **IntelliSense** — word-based suggestions and parameter hints
- **Multi-tab editing** — switch between files seamlessly
- **Minimap** — code overview on the right side
- **Multi-cursor** — edit multiple locations simultaneously
- **Bracket matching** — with colorized bracket pairs
- **Code folding** — collapse/expand code regions
- **Find & Replace** — with regex support
- **Theme support** — VS Dark, VS Light, High Contrast Dark/Light
- **Auto-save** — automatic file saving after edits

### File Explorer
- **Tree view** — hierarchical file/folder display
- **CRUD operations** — create, rename, delete files and folders
- **SAF integration** — open any folder via Android's Storage Access Framework
- **File icons** — VS Code-style file type icons

### Terminal
- **Shell execution** — run commands directly on device
- **Command history** — scroll through previous commands
- **Built-in commands** — `cd`, `pwd`, `clear`
- **Color-coded output** — errors in red, system messages in blue

### Git (JGit)
- **Local git operations** — init, add, commit, status, log, diff
- **Branch display** — current branch shown in status bar
- **No external dependencies** — pure Java implementation via JGit

### Adaptive UI
- **Phone** — drawer sidebar, full-width editor
- **Tablet** — persistent sidebar + editor + bottom panel
- **Split-screen** — full multi-window support

## 🏗️ Architecture

```
Clean Architecture + MVVM + Hilt
├── Domain Layer   — Models, Repository Interfaces
├── Data Layer     — SAF File Ops, JGit, ProcessBuilder
├── UI Layer       — Jetpack Compose + Material 3
└── Assets         — Monaco Editor (offline bundle)
```

## 🔧 Tech Stack

| Component | Technology |
|-----------|-----------|
| Language | Kotlin 100% |
| UI Framework | Jetpack Compose + Material 3 |
| Editor Engine | Monaco Editor (WebView) |
| DI | Hilt |
| Git | JGit |
| Storage | SAF + DataStore |
| Adaptive Layout | WindowSizeClass |
| Min SDK | 24 (Android 7.0) |
| Target SDK | 35 |

## 📦 Build & Run

### Prerequisites
- **Android Studio** Ladybug or newer
- **JDK 17**
- **Android SDK** with API 35

### Step 1: Download Monaco Editor

Before building, you need to download the Monaco Editor bundle:

```bash
# Option A: Use the setup script (requires Python 3)
python scripts/setup_monaco.py

# Option B: Manual download
# 1. Download Monaco Editor from:
#    https://registry.npmjs.org/monaco-editor/-/monaco-editor-0.52.2.tgz
# 2. Extract the 'min' directory to:
#    app/src/main/assets/monaco/monaco-editor/min/
```

The key file that must exist: `app/src/main/assets/monaco/monaco-editor/min/vs/loader.js`

### Step 2: Build

```bash
# Debug build
./gradlew assembleDebug

# Install on connected device
./gradlew installDebug
```

### Step 3: Run
Launch **VibeCode** on your device, tap **Open Folder**, and start coding!

## 📁 Project Structure

```
app/src/main/
├── assets/monaco/           # Monaco Editor bundle (offline)
│   ├── editor.html          # Editor HTML wrapper
│   └── monaco-editor/min/   # Monaco JS bundle
├── java/com/vibecode/app/
│   ├── MainActivity.kt      # Entry point
│   ├── VibeCodeApp.kt       # Hilt Application
│   ├── di/                   # Dependency Injection
│   ├── domain/               # Models & Interfaces
│   ├── data/                 # Implementations
│   ├── ui/
│   │   ├── theme/            # Material 3 Theme
│   │   ├── screen/           # Main Screen (adaptive)
│   │   ├── component/        # UI Components
│   │   └── viewmodel/        # ViewModels
│   └── util/                 # Utilities
└── res/                      # Android Resources
```

## 🎨 Themes

| Theme | Description |
|-------|-------------|
| `vs-dark` | Default dark theme (VS Code Dark+) |
| `vs` | Light theme (VS Code Light+) |
| `hc-black` | High Contrast Dark |
| `hc-light` | High Contrast Light |

## 📝 License

MIT License — see [LICENSE](LICENSE) for details.

## 🙏 Credits

- [Monaco Editor](https://github.com/microsoft/monaco-editor) by Microsoft
- [JGit](https://www.eclipse.org/jgit/) by Eclipse Foundation
- Built with [Jetpack Compose](https://developer.android.com/jetpack/compose) and [Material 3](https://m3.material.io/)
