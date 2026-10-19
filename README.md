# Plan Together

A native Android application helping two friends or partners find a small activity they both want to do, on one shared phone. A fresh project for IU Software Development (DLBSEPPSD01_E).

Set shared limits → enter two profiles → explore eligible plans → take turns choosing privately → reveal mutual favourites → save one plan → update its checklist and complete it. Sessions and saved content are stored locally in Room; this milestone needs no network or API key.

## Status and scope

The curated Android flow is implemented with 15 original activity templates. Debug APK build, seven essential unit tests and Android lint have passed. The emulator walkthrough and its actual findings are recorded in [the development log](DEVELOPMENT_LOG.md) and [verification notes](docs/VERIFICATION.md).

Currency is explicitly **EUR** for this milestone. Costs are estimates for **both people together**, stored as integer cents. Activities assume the materials stated in their descriptions; prices and durations are estimates, with no live venue, weather or booking data. [Data and matching rules](docs/DATA_MODEL.md) explain filtering, deterministic ranking, snapshots and resets.

Backend and live AI personalisation are the next milestone. There are no accounts, remote invitations, synchronisation or maps. Private turns protect the shared-device UI; they do not secure data against someone inspecting the device/database.

## Build, test and run

1. Install Android Studio, JDK 21, Android SDK Platform 37 (`platforms;android-37.0`) and SDK Build Tools 36.0.0 or newer. Accept the SDK licences using Android Studio's SDK Manager. The project's minimum Android version is API 24.
2. Open **`android/`** in Android Studio and set its Gradle JDK to JDK 21. Let Studio create the ignored `android/local.properties` with your SDK path, or set `ANDROID_HOME` to your installed SDK. Do not commit machine-specific paths.
3. From `android/`, run:

   ```sh
   ./gradlew :app:assembleDebug
   ./gradlew :app:testDebugUnitTest :app:lintDebug
   ```

   On this Mac, Android Studio's JDK can be selected for one command with:

   ```sh
   JAVA_HOME='/Applications/Android Studio.app/Contents/jbr/Contents/Home' ./gradlew :app:assembleDebug
   ```

4. Start an emulator or connect an Android device. Select it in Android Studio and run `app`, or use:

   ```sh
   ./gradlew :app:installDebug
   adb shell am start -n com.plantogether/.MainActivity
   ```

The APK is `android/app/build/outputs/apk/debug/app-debug.apk`. Test reports are in `android/app/build/reports/tests/testDebugUnitTest/`; lint's report is `android/app/build/reports/lint-results-debug.html`. These generated files are ignored. First-time builds require access to Google Maven, Maven Central and Gradle's distribution service. Gradle 9.7.0 is pinned with its official SHA-256 checksum; dependency versions are explicit in the Gradle files. See [technical sources and compatibility decisions](docs/SOURCES.md).

## Architecture

One Android app module uses Kotlin, Jetpack Compose, Material 3, Navigation Compose, ViewModel/StateFlow, Coroutines and Room, with straightforward constructor injection.

```mermaid
flowchart LR
    People[Two people on one phone] --> UI[Compose screens and Navigation]
    UI --> VM[PlanViewModel / StateFlow]
    VM --> Repo[SessionRepository]
    Repo <--> Room[(Room: persisted session snapshots)]
    VM --> Match[Deterministic constraint matching]
    Catalogue[15 curated templates] --> Match
    Match --> VM
    VM -. Later: eligible template facts .-> API[FastAPI in Docker Compose]
    API -. Validated personalisation or fallback .-> VM
    API -. Server-side credentials .-> Provider[Configurable model provider]
```

- `android/app/src/main/java/com/plantogether/domain/`: models, catalogue, matching and intersection; independent of Android UI/storage.
- `android/app/src/main/java/com/plantogether/data/`: Room DAO/database and aggregate repository. The exported Room schema is committed in `android/app/schemas/`.
- `android/app/src/main/java/com/plantogether/ui/`: reusable screen families and ViewModel actions. Only Sessions and session routes enter the navigation stack; private participant stages are stored session state.
- `docs/`: data rules, sources, verification and the small Backlog/Doing/Review/Done board.
- `design/`: preserved initial wireframes and existing Miro board references. Open `design/wireframes/index.html` locally; these HTML drafts are static design references.

Tests deliberately cover only matching/budget boundaries, ranking/distinctness/shortages, truthful relevance and exact mutual intersection. There are no automated Room or Compose UI tests. The main flow, privacy, alternate states and restart persistence use a brief emulator walkthrough.

## Project record

[Development plan](DEVELOPMENT_PLAN.md) is the scope/acceptance source of truth. [Development log](DEVELOPMENT_LOG.md) records actual work and obstacles. [Wireframe brief](WIREFRAME_BRIEF.md) preserves the initial interaction baseline. The repository is rooted in `plan-together/`; sibling university examination files and unrelated branding remain outside it. Secrets, local SDK/IDE configuration and build outputs are ignored.
