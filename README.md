# KMPMusicPlayer

KMPMusicPlayer is a Kotlin Multiplatform (KMP) sample that fetches free music tracks from the Jamendo API and plays them on Android, with a shared codebase prepared for iOS. It demonstrates a modern stack with Compose Multiplatform UI, Koin dependency injection, Ktor networking, SQLDelight caching, and Coil for image loading.

Note: The Android app includes a foreground service for audio playback. The iOS target is set up and renders the shared `App()` composable through a SwiftUI wrapper; UI/feature parity may be incomplete.


## Screenshots

### Android
[<img src="docs/screenshots/Screenshot_home.png" width="250"/>](docs/screenshots/Screenshot_home.png)
[<img src="docs/screenshots/Screenshot_home2.png" width="250"/>](docs/screenshots/Screenshot_home2.png)
[<img src="docs/screenshots/Screenshot_home_miniplayer.png" width="250"/>](docs/screenshots/Screenshot_home_miniplayer.png)
[<img src="docs/screenshots/Screenshot_notification_permission.png" width="250"/>](docs/screenshots/Screenshot_notification_permission.png)
[<img src="docs/screenshots/Screenshot_player.png" width="250"/>](docs/screenshots/Screenshot_player.png)

## Overview
- Platforms: Android and iOS (Kotlin Multiplatform)
- UI: Compose Multiplatform (Android currently implements screens under `androidMain`)
- Networking: Ktor Client 3.x
- DI: Koin 4.x
- Caching/DB: SQLDelight 2.x
- Images: Coil 3.x
- Build: Gradle (Kotlin DSL) with Wrapper 8.14.3, Kotlin 2.2.21, AGP 8.13.1


## Requirements
- macOS (recommended) for developing both Android and iOS; Windows/Linux supported for Android only
- Android Studio (latest) with Android SDK
- Xcode (15+ recommended) for iOS builds/run
- JDK 17 (required by AGP 8.x)

## Environment variables and configuration
- Jamendo API client ID is required.
  - The project reads `CLIENT_ID` from `local.properties` via BuildConfig (see `composeApp/build.gradle.kts`).
  - Create (or edit) a `local.properties` file at the project root with:
    ```properties
    CLIENT_ID=your_jamendo_client_id
    ```
  - Do not commit real secrets. Consider using a secure mechanism for CI/distribution.
- iOS signing: `iosApp/Configuration/Config.xcconfig` contains `TEAM_ID`. Set your Apple Developer Team ID in Xcode for signing.


## Setup
1) Clone the repo
   ```bash
   git clone <this-repo-url>
   cd KMPMusicPlayer
   ```
2) Install JDK 17 and ensure `JAVA_HOME` points to it
3) Add `CLIENT_ID` to `local.properties` as described above
4) Open the project in Android Studio for Android development and in Xcode for iOS app target


## Build and run

### Android
- From Android Studio: use the Run/Debug configuration for the Android app.
- From terminal:
  ```bash
  # assemble a debug APK
  ./gradlew :composeApp:assembleDebug

  # install on a connected device/emulator (task provided by the Android application plugin)
  ./gradlew :composeApp:installDebug
  ```

Notes
- The app requests `POST_NOTIFICATIONS` at runtime on Android 13+ for its foreground playback notification.
- The playback `Service` is defined as `com.hraj9258.kmpmusicplayer.audio.MusicService` in the Android manifest.


Alternatively, you can build the KMP iOS framework from Gradle (used by the Xcode project under the hood):
```bash
./gradlew :composeApp:assemble
```

## Tech stack
- Language: Kotlin (Multiplatform)
- UI: Compose Multiplatform (Material3)
- DI: Koin (`SharedModules`, `platformModule`)
- Networking: Ktor Client with JSON serialization and logging (`HttpClientFactory`)
- Images: Coil 3 (`coil3.compose`)
- Persistence: SQLDelight (see `composeApp/src/commonMain/sqldelight/...` and `Database*` classes)
- Build system: Gradle (Kotlin DSL)
- Android: AGP 8.13.1, minSdk 24, targetSdk 36
- iOS: `iosArm64` and `iosSimulatorArm64` targets producing a static framework named `ComposeApp`


### Architecture and entry points
- Shared DI: `composeApp/src/commonMain/kotlin/.../di/`
  - `initKoin` wires `SharedModules` + `platformModule`
  - `platformModule` provides platform engines (OkHttp on Android, Darwin on iOS) and DB drivers
- Networking: `MusicApiService` calls Jamendo API (`https://api.jamendo.com/v3.0`) using `CLIENT_ID`
- Repository: `TrackRepository` handles caching with SQLDelight and network fetch
- Android UI entry: `MainActivity` sets content to `TrackListScreenRoot()` with `KmpMusicPlayerTheme`
- iOS UI entry: `iOSApp` SwiftUI -> `ContentView` -> `ComposeView` -> `MainViewController()` -> shared `App()` composable
  - Note: The shared `App()` composable is currently empty; Android-specific UI lives in `androidMain`
- Audio playback (Android): `audio/MusicService` provides foreground playback and progress updates


## Project structure
```
KMPMusicPlayer/
├─ composeApp/
│  ├─ build.gradle.kts
│  └─ src/
│     ├─ commonMain/
│     │  ├─ kotlin/com/hraj9258/kmpmusicplayer/
│     │  │  ├─ App.kt
│     │  │  ├─ core/data/HttpClientFactory.kt
│     │  │  ├─ di/{Modules.kt, initKoin.kt}
│     │  │  └─ music/{data,domain,presentation}
│     │  └─ sqldelight/com/hraj9258/AppDatabase.sq
│     ├─ androidMain/
│     │  ├─ AndroidManifest.xml
│     │  └─ kotlin/com/hraj9258/kmpmusicplayer/
│     │     ├─ MusicApp.kt (Application with Koin init)
│     │     ├─ MainActivity.kt (Android entry point)
│     │     ├─ audio/MusicService.kt (foreground playback)
│     │     └─ music/presentation/... (Android UI screens)
│     └─ iosMain/
│        └─ kotlin/com/hraj9258/kmpmusicplayer/
│           ├─ MainViewController.kt
│           └─ di/Modules.ios.kt (platform-specific DI)
├─ iosApp/
│  ├─ iosApp.xcodeproj
│  └─ iosApp/
│     ├─ iOSApp.swift (SwiftUI App entry)
│     └─ ContentView.swift (bridges to Compose)
├─ build.gradle.kts (root)
├─ settings.gradle.kts
├─ gradle.properties
├─ gradle/libs.versions.toml
└─ gradlew / gradlew.bat / gradle-wrapper
```

## References
- Kotlin Multiplatform: https://www.jetbrains.com/help/kotlin-multiplatform-dev/
- Compose Multiplatform: https://www.jetbrains.com/lp/compose-multiplatform/
- Ktor Client: https://ktor.io
- Koin: https://insert-koin.io
- SQLDelight: https://sqldelight.github.io/sqldelight/latest/
- Jamendo API: https://developer.jamendo.com/v3.0