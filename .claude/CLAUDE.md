# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Project Overview

Mejourney is a travel-blog Android app (author "merail" / Meshcherov Rail). It shows travel posts (covers + content with photos) grouped by country / place / year, with anonymous Firebase Auth, push notifications (Messaging), Crashlytics, Analytics, Remote Config (snowfall effect toggle), and offline caching via Room.

- **Min SDK**: 30, **Target/Compile SDK**: 36, **JVM**: 17
- **Application ID / namespace**: `merail.life.mejourney`
- **Public GitHub**: https://github.com/merail/mejourney (branch `develop`)
- **RuStore**: https://www.rustore.ru/catalog/app/merail.life.mejourney
- **Backend (Ktor, self-hosted, open source)**: https://github.com/merail/mejourney-server

## Build Commands

```bash
./gradlew assembleDebug                          # Debug build
./gradlew test                                   # All unit tests
./gradlew :app:connectedDebugAndroidTest         # Instrumented tests (MockK + Hilt runner)
```

- Kotlin 2.1.10, AGP 8.7.3, Compose BOM 2025.12.00, KSP, Hilt 2.56, Room 2.8.4, Ktor client 3.1.3, Firebase BOM 34.6.0, Coil 2.7.0, SplashScreen 1.2.0, Baseline Profile 1.4.1.
- Version catalog: `gradle/libs.versions.toml`. Configuration cache is enabled. Type-safe project accessors are enabled.

## Architecture

Clean, modular architecture with `api` / `impl` separation and offline-first data layer.

### Modules

The Gradle convention plugin lives in `plugin/convention` (included build via `pluginManagement { includeBuild("plugin") }`), plugin id `convention.library.plugin` (class `LibraryConventionPlugin`). It applies `com.android.library` + Kotlin Android, sets namespace `merail.life.<module-path>`, compileSdk 36, minSdk 30, JVM toolchain 17, and injects `BuildConfig` fields from `local.properties`.

| Module | Role |
|--------|------|
| `:app` | Composition root: Hilt, Compose UI, Firebase (Auth/Messaging/Crashlytics/Analytics/Remote Config), baseline profile |
| `:core` | Shared utils: logging (`MejourneyLogger`), error types, extensions, mappers, navigation routes, permission requester |
| `:domain` | Shared constants (`ServerConstants.ACCESS_TOKEN = "X-Mejourney-Token"`), test tags, home-element fields |
| `:design` | Compose theme (Color/Type/Theme), reusable components, Coil extensions, styles |
| `:data:api` | Repository interfaces + models |
| `:data:impl` | Room database (offline-first) + Ktor server client (OkHttp engine) |
| `:data:test` | Test-double repository for instrumentation tests |
| `:home` | Home feature: tabs (countries/places/years), selector, content screens |
| `:error` | Error dialog + error navigation |
| `:auth:api` / `:auth:impl` | Anonymous Firebase Auth + Remote Config (snowfall flag) |
| `:profiling` | Baseline profile generator + startup benchmarks |

### Data flow

`data/impl` exposes a three-layer structure: `ServerHttpClient` (Ktor client config with retries/timeouts) → `ServerApi` (raw HTTP calls) → `ServerRepository` (implements `IServerRepository`). All classes are `internal`; only `IServerRepository` from `:data:api` is exposed.

`ServerHttpClient` has `expectSuccess = true` and sends `X-Mejourney-Token` from `BuildConfig.ACCESS_TOKEN`. Timeouts are 15 s; retry on server errors (max 3) and exceptions (max 3, exponential).

## Configuration (local.properties)

The server URL and token are not committed. They come from `local.properties` (read by the convention plugin and `app/build.gradle.kts`):

```
domainUrl=https://mejourney.duckdns.org
accessToken=<X-Mejourney-Token value>
```

The convention plugin exposes them as `BuildConfig.DOMAIN_URL` and `BuildConfig.ACCESS_TOKEN`. Never commit `local.properties` or real token values.

## Server API

- `GET /covers` → list of cover DTOs.
- `GET /content?coverId=<id>` → content DTO.
- Auth header on every request: `X-Mejourney-Token: <accessToken>`.

## Auth

Anonymous sign-in via Firebase Auth (`AuthRepository.authorize()`, retries twice). Remote Config key `isSnowfallEnabled` toggles the snowfall effect on the home screen.

## Signing (release)

`app/build.gradle.kts` release signing reads env vars `RELEASE_KEYSTORE_FILE`, `RELEASE_KEYSTORE_PASSWORD`, `RELEASE_KEY_ALIAS`, `RELEASE_KEY_PASSWORD`, or falls back to `keystore.keystore` + `local.properties` keys (`releaseKeystorePassword`, `releaseKeystoreAlias`, `releaseKeyPassword`). `versionCode`/`versionName` come from Gradle properties `VERSION_CODE` / `VERSION_NAME`.

## Code Style

- Kotlin official code style (`kotlin.code.style=official`)
- Code comments: minimal, English only.
- Commit messages: single line, English, no body / no Co-Authored-By.
