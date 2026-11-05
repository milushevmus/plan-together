# Plan Together

A native Android application helping two friends or partners find a small activity they both want to do, on one shared phone. A fresh project for IU Software Development (DLBSEPPSD01_E).

Set shared limits → enter two profiles → explore eligible plans → take turns choosing privately → reveal mutual favourites → save one plan → update its checklist and complete it. Sessions and saved content are stored locally in Room; this milestone needs no network or API key.

## Status and scope

The Android flow is implemented with 15 original activity templates, local Room persistence and bounded backend personalisation. Debug APK build, eight essential Android unit tests, six focused backend tests and Android lint have passed. Docker and the app's demo/fallback integration have been exercised. Actual findings and remaining limits are recorded in [the development log](DEVELOPMENT_LOG.md) and [verification notes](docs/VERIFICATION.md).

Currency is explicitly **EUR** for this milestone. Costs are estimates for **both people together**, stored as integer cents. Activities assume the materials stated in their descriptions; prices and durations are estimates, with no live venue, weather or booking data. [Data and matching rules](docs/DATA_MODEL.md) explain filtering, deterministic ranking, snapshots and resets.

The local FastAPI backend and Android HTTP integration now support deterministic demo personalisation and curated fallback. The provider can only select approved framing and verified interest focuses; original activity facts and steps stay curated. See [the contract](docs/PERSONALISATION_API.md) and [backend runbook](backend/README.md). Live Groq verification is tracked separately in the verification record. There are no accounts, remote invitations, synchronisation or maps. Private turns protect the shared-device UI; they do not secure data against someone inspecting the device/database.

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

   Recheck that path's version after Studio updates: on 21 October it contains JDK 25.0.3, which passed the recorded build; the historical 19 October setup used JDK 21.0.10. Pinned project dependencies were not upgraded. Earlier CloudDocs output stalled or acquired numbered duplicate files. Builds from a CloudDocs checkout now write generated classes/resources and reports into `~/Library/Caches/PlanTogether/<checkout-id>/`, while keeping the source in this folder. Ordinary checkouts keep the standard Gradle build directories.

4. Start an emulator or connect an Android device. Select it in Android Studio and run `app`, or use:

   ```sh
   ./gradlew :app:installDebug
   adb shell am start -n com.plantogether/.MainActivity
   ```

On 4 November, cleaning removed 73 numbered class copies, but numbered resource copies later returned to the synced output folder. `android/build.gradle.kts` therefore redirects build outputs for CloudDocs checkouts to a local cache, keyed by the checkout's canonical path. This also applies when building from Android Studio; sync the Gradle project after this configuration change. Old `android/app/build/` artifacts from this workspace are no longer the active outputs. `:app:clean` clears the active generated module output and keeps installed app sessions.

For ordinary checkouts, the APK is `android/app/build/outputs/apk/debug/app-debug.apk`, test reports are in `android/app/build/reports/tests/testDebugUnitTest/`, and lint's report is `android/app/build/reports/lint-results-debug.html`. For a CloudDocs checkout, replace `android/app/build/` with `~/Library/Caches/PlanTogether/<checkout-id>/app/`. Android Studio's Gradle model uses that location after sync. These files are generated and stay outside Git. First-time builds require access to Google Maven, Maven Central and Gradle's distribution service. Gradle 9.7.0 is pinned with its official SHA-256 checksum; dependency versions are explicit in the Gradle files. See [technical sources and compatibility decisions](docs/SOURCES.md).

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
    VM -->|Interests and eligible facts only; asynchronous| API[Stateless FastAPI in Docker Compose]
    API -->|Checked choices or curated fallback| VM
    API --> Provider[Deterministic fake / configurable Groq]
    Provider -->|Untrusted output validated by service| API
```

- `android/app/src/main/java/com/plantogether/domain/`: models, catalogue, matching and intersection; independent of Android UI/storage.
- `android/app/src/main/java/com/plantogether/data/`: Room DAO/database and aggregate repository. The exported Room schema is committed in `android/app/schemas/`.
- `android/app/src/main/java/com/plantogether/ui/`: reusable screen families and ViewModel actions. Only Sessions and session routes enter the navigation stack; private participant stages are stored session state.
- `docs/`: data rules, sources, verification and the small Backlog/Doing/Review/Done board.
- `backend/`: validated FastAPI models, provider boundary, focused standard-library unit tests, reproducible pinned dependencies and Docker image. `compose.yaml` binds the service to host loopback.
- `design/`: preserved initial wireframes and existing Miro board references. Open `design/wireframes/index.html` locally; these HTML drafts are static design references.

Android's eight tests cover matching/budget boundaries, ranking/distinctness/shortages, truthful relevance, exact mutual intersection and deletion waiting for in-progress storage writes without restoring removed sessions. Six focused backend cases cover valid output, conflicting/unapproved content, malformed output, provider failure/timeout/rate limit/cancellation, the wired HTTP validation boundary and Groq adapter error mapping using synthetic HTTP. There are no automated Room or Compose UI tests. The main flow, privacy, alternate states and restart persistence use a brief emulator walkthrough.

## Product wording

The English interface invites friends and partners to make time for each other, with short, supportive guidance throughout setup, handovers, choosing, reveal and completion. No-match and zero-choice states avoid pressure; controls still explain their concrete action. Data deletion, hard limits and demo/live/fallback provenance remain explicit. Stored candidate and saved-plan snapshots are retained; new runtime notices apply to newly prepared rounds.

## Local data and settings

Open the gear icon on Sessions to read what stays on the device and choose **Delete all local data**. A confirmation explains that all sessions, both profiles and choices, saved plans and checklist progress will be permanently removed. Cancel keeps them. Deletion cancels and joins pending personalisation jobs before clearing the stored aggregates; a new session can then be created normally. Navigation uses Material 3 icon buttons; candidate provenance is shown beneath expanded steps.

## Run with personalisation

From the repository root, run `docker compose up --build -d --wait`. Debug Android builds call `http://10.0.2.2:8000` (the emulator's host alias) on newly prepared rounds. No API key is needed. Provider output is visibly labelled **Demo personalisation · fake provider**, never live AI. Stopping the service leaves curated planning usable. While checking personalisation, **Continue with curated plans** freezes that round immediately.

Only debug resources permit HTTP to the emulator host alias and loopback. Release builds default to curated-only operation; a configured release backend must use HTTPS. Device forwarding, provider failure modes, Python setup and environment configuration are documented in [backend/README.md](backend/README.md).

## Project record

[Development plan](DEVELOPMENT_PLAN.md) is the scope/acceptance source of truth. [Development log](DEVELOPMENT_LOG.md) records actual work and obstacles. [Wireframe brief](WIREFRAME_BRIEF.md) preserves the initial interaction baseline. The repository is rooted in `plan-together/`; sibling university examination files and unrelated branding remain outside it. Secrets, local SDK/IDE configuration and build outputs are ignored.
