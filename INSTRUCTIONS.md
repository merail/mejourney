# Mejourney

## Overview

Mejourney is an Android travel guide app built around Meshcherov Rail's travel blog. It is a standard
single-app Android project written in Kotlin with Jetpack Compose (not a Kotlin Multiplatform project), so
please write everything in this file and in PRs in English.

- Stack: Kotlin 2.1, AGP 8.7, Compose (BOM 2025.12), Hilt, Navigation Compose, Room, Ktor 3, kotlinx.serialization.
- `compileSdk 36`, `targetSdk 36`, `minSdk 30`.
- Multi-module layout with an api/impl split: `app`, `core`, `domain`, `design`, `data` (`:data:api`, `:data:impl`),
  `auth` (`:auth:api`, `:auth:impl`), `error`, `home`, `profiling`.
- The build logic is extracted into the `plugin/` included build with its own convention plugins and
  `settings.gradle.kts`.

## Build and checks

```bash
./gradlew assembleDebug            # debug APK
./gradlew installDebug             # build and install on a connected device
./gradlew test                     # unit tests
./gradlew lint                     # Android lint
./gradlew :<module>:assembleDebug  # a single module
```

The project is developed on macOS and Windows. On Windows use `.\gradlew.bat` from PowerShell or `./gradlew`
from Git Bash.

## Working with the code

- New modules are registered in `settings.gradle.kts`; dependencies and versions go through the version catalog
  in `gradle/libs.versions.toml`, never hardcoded in build scripts.
- Layers: `app` depends on everything; `design` holds the theme and UI components; `domain` contains the model
  and business rules without Android dependencies; `data` and `auth` provide api/impl pairs with Hilt bindings;
  `error` holds shared error types.
- Design decisions and known limitations are described in `README.md` and in the git history; check the current
  branch before starting a large change.

## Git

- Never commit, push, merge or rebase unless the user explicitly asks for it.
- Work in the branch of the current task; do not switch branches or change the MR base without being told to.
