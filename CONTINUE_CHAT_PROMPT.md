# Plan Together — continuation prompt

Historical handoff: prepared before the 21 October backend/demo implementation.
That increment is now implemented and verified; Groq live configuration/evaluation
remains pending. For current work use README, DEVELOPMENT_PLAN, DEVELOPMENT_LOG
and docs/VERIFICATION. The original prompt below is preserved as process history.

Prepared 21 October 2026. Paste this prompt into a new development chat opened in the same workspace.

---

Continue building **Plan Together**, my fresh native Android application for the IU Software Development course, DLBSEPPSD01_E. The complete curated Android milestone already works. The next task is the backend and bounded AI personalisation milestone. Inspect the actual checkout, preserve existing work and begin implementation; do not restart the concept, scaffold another app or stop after another plan.

## 1. Workspace, repository and reading order

Workspace root:

`/Users/mm/Library/Mobile Documents/com~apple~CloudDocs/IU/Semester7/Project Software Development`

Repository root:

`/Users/mm/Library/Mobile Documents/com~apple~CloudDocs/IU/Semester7/Project Software Development/plan-together`

Existing private GitHub repository: https://github.com/milushevmus/plan-together

The completed curated milestone was pushed to `main` as **`3dffa88`** on 19 October. Earlier increments are `75c2486` (first complete single-template flow) and `a162fb8` (three demonstration plans). These identify history, not instructions to reset the checkout. Check current Git status, applicable AGENTS.md instructions and the file tree first; preserve any newer code or uncommitted edits. Keep the repository inside `plan-together` so sibling university materials remain outside it.

Read these files before coding, relative to the repository root:

1. `DEVELOPMENT_PLAN.md` — authoritative scope, R1–R11 acceptance criteria and remaining milestones.
2. `DEVELOPMENT_LOG.md` — actual work, obstacles, fixes and verification history.
3. `README.md` — build/run instructions and current architecture.
4. `docs/DATA_MODEL.md` — implemented data, EUR/cents policy, matching, snapshots and reset rules.
5. `docs/VERIFICATION.md`, `docs/TASK_BOARD.md` and `docs/SOURCES.md`.
6. The relevant Android source and Gradle files listed below.

`BUILD_CHAT_PROMPT.md` is the preserved **pre-implementation** handoff. Its statements that application implementation has not started are historical. Current code, current plan/log and my latest direct instructions take precedence.

## 2. What already works

One Android phone is passed between two friends/partners. The working flow is:

Sessions → shared setup → Person 1 preferences → handover → Person 2 preferences → explore plans together → handover/Person 1 private choices → handover/Person 2 private choices → mutual reveal → explicitly choose and save a plan → checklist/completion → reopen from Sessions.

Implemented:

- Kotlin, Jetpack Compose, Material 3, Navigation Compose, ViewModel/StateFlow, Coroutines and Room; one app module with straightforward constructor injection.
- Fifteen original general activity templates; numeric duration and **total cost for both people**, in EUR integer cents. Currency is visibly fixed to EUR. No exchange rates, live prices or venue data.
- Hard filtering before deterministic interest/category-variety ranking. Up to three distinct suggestions; honest zero/one/two-plan states.
- Two separate profiles, private selection sets, named handovers, exact set intersection, zero-choice confirmation and round-reset confirmation.
- Frozen candidate snapshots and saved plan content, including source label, checklist IDs/progress and completion.
- Back, pause/resume, reopening and recreation gate private choices behind the current person's neutral handover. Individual private turns are not navigation destinations. This is shared-device UI privacy, not database security.

Historical verification on 19 October: APK build, Android lint and **seven essential unit tests passed**. A developer emulator walkthrough checked the main flow, privacy/back/recreation, invalid input, zero/one/two/three suggestions, no overlap, retry/reset and saved-plan restart persistence. Evidence is in `docs/VERIFICATION.md` and `docs/evidence/completed-plan.png`.

These are recorded results, not checks performed in this new chat or a user study. Physical-device testing, backend execution, Docker execution and live AI were not verified. No student usability feedback has been recorded. The Android app currently has no network permission or service client.

## 3. Useful implementation entry points

Under `android/app/src/main/java/com/plantogether/`:

- `domain/Models.kt`: `Session`, `Candidate`, `ActivityTemplate`, `SavedPlan`, profiles/settings, money parsing and persisted stages.
- `domain/Catalogue.kt` and `domain/Matching.kt`: original catalogue, hard constraints, deterministic preparation and mutual intersection.
- `data/SessionDatabase.kt` and `data/SessionRepository.kt`: Room schema version 1; one session aggregate encoded as versioned JSON per row. Repository mutations use a mutex and atomically replace the row.
- `ui/PlanViewModel.kt`: `prepared()` currently prepares curated candidates synchronously; setup/profile actions invoke it inside repository updates.
- `ui/PlanApp.kt`: reusable screens, source labels, exploration, handovers, selection, reveal and checklist.
- `MainActivity.kt`: locks private choices on creation and pause.

Room schemas are committed under `android/app/schemas/`. Seven logic tests are under `android/app/src/test/`.

Do not put network calls inside the repository's locked update transform or block the UI thread. Add only the small asynchronous boundary needed for personalisation. A late response must not overwrite a newer edited/reset round or alter candidates after private choices have begun. Preserve old saved sessions and checklist IDs; use backward-compatible JSON defaults or explicit migration if models change. Never clear application data or use destructive migration as a shortcut.

## 4. Immediate implementation target

Build a working **Android → local FastAPI service → deterministic fake provider → validated personalisation or curated fallback** flow, with Docker Compose and accurate source labels. It must work without live provider credentials. Keep offline curated planning usable throughout.

Proceed incrementally:

1. Document a concise request/response contract in `docs/` based on the existing eligible candidate IDs and facts. Make routine schema decisions yourself and explain the important choices briefly.
2. Implement a small Python FastAPI service under `backend/`, validated models, a simple provider boundary and deterministic fake provider.
3. Add the essential validation/fallback unit tests, reproducible dependency setup, `.env.example`, Dockerfile and Docker Compose configuration. Keep credentials ignored.
4. Run the service/container and integrate the Android app. Verify the emulator/device-to-host address and HTTP configuration for this environment; do not assume that the phone's `localhost` means the Mac. Keep any local-development cleartext allowance scoped appropriately, rather than enabling it throughout release configuration.
5. Verify successful demo personalisation, provider failure and unreachable-service fallback through the app, then saved-content reopening. Update the project record and keep the existing curated requirements intact.
6. After the fake-provider path works, add/configure the Groq adapter using current official documentation. Verify actual credentials, model availability and the account's real limits before claiming live success. Keep the model/provider configurable. If credentials are absent, finish and verify the independent backend/container/app work and state precisely what remains blocked; do not make credentials a prerequisite for this milestone's development.

Do not stop after writing the contract, adding an unused HTTP client or building a backend that the app never calls. If an environment limitation blocks one check, record the exact failure and continue useful independent work.

## 5. Personalisation and fallback boundaries

The Android matcher remains the eligibility authority. Send only the eligible templates and participant/settings information actually needed for personalisation. Do not send private selections, checklist contents or unrelated session data. Avoid unnecessary identifying fields. The backend needs no accounts or persistent database.

The model may personalise wording and demonstrably bounded variations. It must not:

- Introduce unknown/duplicate activities, omit required candidates contrary to the contract or pad a shortage with an invented plan.
- Change duration, total EUR cost/currency, setting, intensity, categories or exclusions.
- Invent venues, live prices, weather, bookings, required purchases or extra activity steps that change the supplied facts.
- Claim an interest match unsupported by the supplied tags.

Validate structure **and consistency with the permitted template facts**. Schema-valid JSON or echoed numeric facts do not prove that arbitrary generated prose/steps are safe. Keep immutable catalogue facts and curated steps authoritative; constrain personalisation to fields/approved variations that can actually be validated, retaining curated content when a variation cannot be checked reliably. A prompt instruction or second model opinion alone is not enforcement.

Timeout, rate limit, provider exception, malformed/conflicting output and unreachable backend must leave the session usable with curated content. Apply bounded timeouts, handle cancellation and discard stale results. Never mutate the shared candidate set between participants' turns or regenerate saved content on reopening.

Persist the exact displayed content and truthful source label. Distinguish deterministic **demo/fake-provider personalisation**, actual live AI and curated fallback. Do not label fake output as real AI or claim live evaluation from it. Keep failure messages concise and understandable. Provider keys stay on the backend, outside the APK, repository, logs and chat output. Do not log full participant inputs. Use local environment configuration rather than asking me to paste secrets into the conversation.

## 6. Deliberately minimal verification

I explicitly requested only the necessary tests. Keep the seven existing Android tests and add a small group of deterministic backend unit cases for:

- Valid output using the allowed candidate IDs/content.
- Unknown/conflicting template facts and unapproved variations, with missing/duplicate IDs if the contract requires them.
- Malformed output.
- Provider failure/timeout/rate-limit handling and curated fallback.

Use fake providers with no API key or network requirement. Do not add automated Room integration tests, Compose UI tests, broad ViewModel coverage, a separate contract-test suite, tests of generated models/getters/library internals or a large testing framework. Another test needs a specific core defect/requirement as its reason.

Run backend unit tests, Android's relevant build/unit/lint checks and a small manual integration walkthrough. Verify successful demo content, invalid/unavailable provider, unreachable service, truthful source labels and persistence after restart. Confirm that second-person privacy and the existing round remain intact after adding asynchronous work. A few actual live examples come only when a real provider is configured; record the real provider/model and whether each result was live or fallback.

Record commands, actual results, limitations and fixes in `docs/VERIFICATION.md` and `DEVELOPMENT_LOG.md`. A successful APK build is not proof the app launched; `docker compose config` is not proof a container ran; a fake response is not a live AI example.

## 7. Environment and known setup issue

Recheck current tools, dependencies, Docker daemon and available devices rather than treating these historical observations as current state.

The last working Android setup used Android Studio JDK 21.0.10, SDK/API 37, minSdk 24, Gradle 9.7.0 with an official checksum, AGP 9.3.3, Kotlin/Compose compiler 2.4.20, Compose BOM 2026.09.00, Navigation Compose 2.10.2, Room 2.8.5 and KSP 2.3.12. Versions are pinned; do not upgrade them without a demonstrated integration/compatibility need. Select compatible stable Python/backend dependencies using current official primary sources and record sources as used.

Known Android commands from the repository's `android/` folder:

```sh
JAVA_HOME='/Applications/Android Studio.app/Contents/jbr/Contents/Home' ./gradlew :app:assembleDebug
JAVA_HOME='/Applications/Android Studio.app/Contents/jbr/Contents/Home' ./gradlew :app:testDebugUnitTest :app:lintDebug
```

Android SDK was at `/Users/mm/Library/Android/sdk`; package/activity is `com.plantogether/.MainActivity`. A `Pixel_10_Pro` AVD running Android 17/API 37 was used. The initial software-rendered emulator later stalled under memory pressure. A cold start with `-gpu host -no-snapshot-load -no-snapshot-save` recovered it without erasing data. That AVD enforced 3 GB even when less was requested. ADB also initially required execution outside the sandbox restriction on listening sockets. Use appropriate tool permissions; do not mistake these setup failures for application test failures or reset stored sessions to hide them. Temporary walkthrough helpers in `/private/tmp` are not guaranteed to still exist.

Docker CLI had been observed earlier, but the backend milestone has not checked its current daemon or run containers. Verify Python, Docker and Compose now. Define the backend's actual install/test/run commands and document them; there is no existing backend command to assume.

## 8. Scope, course context and working style

Tutor approval of the concept was reported by me earlier. Build on this fresh application; do not copy the rejected older journal app or unrelated Housemates code/branding. `Feature graphic.png` beside the repository belongs to Housemates. Preserve original university PDFs and tutor correspondence locally, outside Git and external design boards.

The initial Miro board is https://miro.com/app/board/uXjVEaWERp4=/ — reuse it only if inspection is genuinely helpful; do not create another board. `WIREFRAME_BRIEF.md`, `design/README.md`, `design/wireframes/manifest.json` and `design/wireframes/miro-board.json` describe eight reusable screen families illustrated by 18 native frames. Local HTML is static design reference, not an alternative application platform. Keep the working Compose interfaces and record sensible integration refinements.

Accounts, remote invitations/devices, larger groups, maps, live venue/weather data, booking, preference learning, cloud deployment and complex agent frameworks are future scope. The initial backend is a local Docker service with one small personalisation purpose.

Maintain the lightweight Backlog/Doing/Review/Done board in `docs/TASK_BOARD.md`, with one main implementation task in Doing. Continue incrementally, make ordinary implementation decisions, keep useful source comments and record meaningful milestones in the shared log. Update README, architecture, data/contract documentation and source list as implementation changes. Keep meaningful Git history in the existing repository; preserve user edits and repository visibility.

The oral project presentation later needs approximately 15 minutes, PDF slides and a GitHub link on the title slide. The provisional target was 28 October 2026, not a confirmed university deadline; use the actual current date and preserve a presentation/rehearsal buffer. Do not import research-essay or written-project-report requirements into this oral assessment. We will prepare the process/personal-learning reflection together from real work and discussions; do not fabricate feedback or assign me a separate reflection-writing task.

Keep progressing without asking approval for routine file edits, sensible dependencies or each implementation step. Ask only for a material product decision or a real blocker. Distinguish completed work from plans and historical checks from current checks. At the end, report what actually works, what ran, what remains limited and the next concrete action, with relevant file links.

**Begin by inspecting the current checkout and environment, then implement the bounded backend/fake-provider increment and carry it through Docker and Android integration while preserving the working curated flow.**
