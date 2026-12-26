# Wnees (ونيس)

An Android digital Tasbih (Masbaha) application built with Kotlin, Jetpack Compose, Clean Architecture, and MVI.

## Features

- **Multiple Tasbih Shapes**:
  - **Beaded Handle** (`BEADED_HANDLE`): Digital counter handle with interactive sliding 3D beads, reset & LED buttons, and tassel.
  - **Wooden Beads** (`WOODEN_BEADS`): Curved cord with interactive 3D wooden beads featuring natural wood-grain texture and drag/tap gestures.
  - **Digital Ring** (`DIGITAL_RING`): Classic wearable ring counter style with LCD screen, LED backlight, and tactile buttons.
- **Customization**:
  - Preset color palettes (`DEFAULT`, `EMERALD`, `NAVY`, `GOLD`, `BURGUNDY`, `PLUM`, `ONYX`) plus a custom color picker (`CUSTOM`) and background color selection.
  - Feedback sound options and LED display toggle.
- **Persistent Preferences**: Counter and customization settings persisted locally using Jetpack DataStore Preferences.
- **Daily / Custom Reminders**: Scheduled tasbih reminders powered by Android `AlarmManager` and `BroadcastReceiver`.

## Architecture

The project follows **Clean Architecture** with **MVI (Model-View-Intent)** in the presentation layer:

```
app/src/main/java/com/reading/wnees/
├── core/
│   └── common/                # DispatcherProvider and core DI module
└── feature/
    └── tasbih/
        ├── domain/            # Pure Kotlin models, repository/feedback/reminder interfaces, use cases
        ├── data/              # DataStore data source, repository impl, alarm scheduler, sound player, DI
        └── presentation/      # TasbihContract (State/Intent/Effect), TasbihViewModel, TasbihScreen, Canvas components
```

## Tech Stack

- **Language**: Kotlin (`2.2.10`)
- **UI**: Jetpack Compose + Material 3 (`Compose BOM 2026.02.01`), custom `Canvas` drawing
- **DI**: Hilt (`2.59.2`) with KSP (`2.3.5`)
- **Async**: Kotlin Coroutines & Flow
- **Storage**: AndroidX DataStore Preferences (`1.1.7`)
- **Testing**: JUnit 4, `kotlinx-coroutines-test`, Turbine (`1.2.1`), and fake implementations
- **SDK**: `minSdk 24`, `targetSdk 36`, `compileSdk 37`

## Build & Test

```bash
# Build debug APK
./gradlew assembleDebug

# Run unit tests
./gradlew testDebugUnitTest

# Run lint checks
./gradlew lintDebug
```
