# VOID Download Manager

A dark, clean, and minimalist high-performance media downloader and download manager for Android.

## Overview

**VOID** is built with modern Android practices using **Jetpack Compose** and **Material Design 3**. It offers an intuitive pitch-black UI designed for power users, providing multi-segmented acceleration, download queuing, download history management, and custom engine settings.

## Features

- **Downloader**: Fast, multi-segmented downloading engine with speed tracking and real-time progress visuals.
- **Queue & Manager**: Pause, resume, retry, or cancel downloads seamlessly.
- **History Log**: Track completed and failed downloads with detailed logs and search/clear capabilities.
- **Engine Core & Updates**: In-app management and dynamic engine update support.
- **Minimalist Aesthetic**: Pitch-black dark UI theme with high-contrast accent colors and spacious responsive design.

## Tech Stack

- **UI Framework**: Jetpack Compose with Material 3 components
- **Language**: Kotlin
- **Architecture**: MVVM / Clean Architecture separation (`core`, `feature`, `di`, `navigation`)
- **Database**: Room for local download persistence
- **Networking**: Retrofit & OkHttp
- **Asynchronous Execution**: Kotlin Coroutines & Flow
- **Navigation**: Jetpack Navigation Compose

## Project Structure

```text
app/src/main/java/labs/voidapp/oxfnd/
├── core/
│   ├── designsystem/   # PitchBlack M3 theme and reusable custom UI components
│   ├── download/       # Domain, data, Room DB entity/DAO, and HTTP client logic
│   └── engine/         # Native engine bridge and release updater
├── di/                 # Dependency injection modules
├── feature/            # UI routes, screens, and ViewModels (downloader, history, settings)
├── navigation/         # NavHost graph and destination routes
└── presentation/       # Home screen with bottom navigation bar
```

## Getting Started

### Prerequisites

- Android Studio Jellyfish or newer
- JDK 17
- Android SDK 34+

### Building

Build the project using Gradle:

```bash
gradle assembleDebug
```

Run tests using Gradle:

```bash
gradle test
```
