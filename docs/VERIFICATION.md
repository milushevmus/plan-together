# Plan Together verification

19 October 2026. Checks performed by the assistant on the local development environment; this is not a user study or student feedback.

## Build and essential tests

From `android/`, using Android Studio JDK 21.0.10:

```sh
JAVA_HOME='/Applications/Android Studio.app/Contents/jbr/Contents/Home' ./gradlew :app:assembleDebug :app:testDebugUnitTest :app:lintDebug --console=plain
```

- First single-template APK build: passed (1m 50s including initial dependency resolution), installed and launched.
- Three-demonstration-template APK build: passed (4s).
- Full 15-template build, unit tests and lint: passed (9s). Seven unit tests, zero failures/errors/skips.
- Final build/lint after the singular-minute copy correction: passed (17s). Domain logic and catalogue were unchanged from the passing seven-test run.
- Initial lint caught an API 27 navigation-bar theme attribute with minSdk 24. Removed it; `enableEdgeToEdge()` supplies system-bar handling. Subsequent lint passes. Added explicit backup rules and a simple original vector icon to address metadata warnings.
- Remaining lint warnings advise newer Gradle/Lifecycle versions. The chosen stable versions are pinned and build successfully; Gradle 9.7.0 stays within Kotlin's published compatibility range. No lint baseline or error suppression was added.
- Room schema version 1 was generated and committed. No automated Room, Compose UI or ViewModel test suites were added.

Reports (generated, ignored): `android/app/build/reports/tests/testDebugUnitTest/index.html` and `android/app/build/reports/lint-results-debug.html`.

## Emulator walkthrough

Installed Pixel 10 Pro AVD, Android API 37, `emulator-5554`. Installed with `adb install -r`; launched `com.plantogether/.MainActivity`. The emulator reported memory pressure and software graphics. One accessibility dump briefly returned a null root during a transition; re-inspection succeeded. This was a walkthrough-tool limitation, not an observed application crash.

Recorded walkthrough results:

- Empty Sessions screen, New session, default 60 minutes / EUR 0 total.
- Alex's photography interest, neutral preferences handover, Sam's outdoors interest.
- The representative round displayed one eligible Photography walk and an honest one-plan shortage notice.
- Installed the 15-template APK over the representative build. The active Alex + Sam session remained in Sessions; its prepared candidate snapshot was preserved.
- Alex selected Photography walk; Sam's screen showed `Not selected` and `0 plans selected`. During Sam's turn, system Back and toolbar Back both showed Sam's neutral handover. Background/resume and force-stop/reopening also showed Sam's handover, with no Alex choices visible.
- Sam selected the same plan. Reveal showed exactly one mutual favourite and required an explicit radio selection before saving. Saved Photography walk, checked its first step, force-stopped/reopened and observed `Saved plan · 1 of 3 steps` in Sessions.
- Invoked Mark completed, then attempted a further restart check. The software-rendered AVD stalled on startup and accessibility returned null roots. Android diagnostics showed slow system/graphics delivery and heavy software compositor activity. Cold-started the same AVD with `-gpu host -no-snapshot-load -no-snapshot-save`, retaining disk data. It recovered and Sessions showed `Completed · tap to reopen` for Photography walk. No app code change was needed for emulator recovery; no app crash was reported by the AndroidRuntime log in the checks performed.
- New Nora + Leo session: invalid zero minutes showed `Enter a positive whole number of minutes.` Corrected to 60 minutes without losing the other settings. Games/outdoors interests produced three suggestions from nine eligible free activities.
- Nora finished with zero choices. The explicit confirmation explained that no mutual favourites could result. Leo independently selected Observation challenge; reveal showed no shared favourites and offered Choose again/adjustments.
- Choose again returned to Nora's handover with the same Observation challenge round. After Nora selected it, Leo's turn showed `Not selected` and `0 plans selected`, proving his earlier choice was cleared. Rotation during Leo's private turn returned to his neutral handover; restored the original portrait/automatic-rotation settings afterwards.
- Editing from reveal showed the reset explanation before changing the round. With one positive available minute, no suggestions were fabricated; both names, EUR 0 budget and the editable profiles remained available. Corrected the displayed singular label from `1 minutes` to `1 minute` after observing this state.
- Adjusted shared settings to 20 minutes, EUR 0, outdoors; edited only Nora's ceiling to Gentle. Both profiles and Leo's outdoors interest remained intact. Exactly two distinct suggestions appeared: A sky-watching pause (15 min) and Two tiny stories (20 min), with the two-plan shortage explanation. Relevance accurately said Nora had no direct interest match; the story had no direct match for either person and said so, while still fitting the hard limits.

- Installed the final APK after the copy correction. Both the Nora + Leo active two-plan round and the completed Photography walk remained in Sessions. Reopened Photography walk and observed `COMPLETED TOGETHER`, the original content, participant names and checked first step. Captured and visually inspected [the completed-plan screenshot](evidence/completed-plan.png); it is developer walkthrough evidence with fictional names.

The requested main-flow, privacy/recreation, zero/one/two/three-suggestion, no-overlap, round-reset and persistence checks above have been exercised. The curated Android milestone is complete. This does not imply user evaluation or completion of the backend/AI requirements.

## Limits

At the end of the **19 October** milestone, no physical Android device, organised usability study, backend, Docker execution or live AI had been verified. That APK used curated content and had no network permission. The following section records the separate 21 October increment.

## Backend and bounded personalisation — 21 October 2026

Developer verification by the assistant using fictional participants. No student
feedback, physical-device check, user study or live AI evaluation is implied.

### Environment and reproducible commands

- Current CLI: Docker 29.5.3, Compose v5.1.4. The daemon was initially unavailable;
  starting the installed Docker Desktop recovered it. ADB initially could not
  create its socket inside the sandbox; execution with the appropriate permissions
  connected successfully. These were environment limitations, not application failures.
- System `python3` was 3.9.6. Used the available bundled Python **3.12.14** to create
  ignored `backend/.venv`. Direct dependencies and their complete resolved runtime
  graph are pinned in `requirements.in` / `requirements.txt`. The Python Docker
  base is pinned to 3.12.14-slim and its observed registry digest.
- Android Studio's current bundled JDK is **25.0.3**, unlike the historical JDK
  21.0.10 at the same path. Existing Gradle/AGP/Kotlin/AndroidX pins were preserved.
- Available device: `Pixel_10`, `emulator-5554`, Android 17 / API 37, 1080×2424.
  The earlier Pixel 10 Pro walkthrough is historical. The initially running AVD
  disconnected during first inspection; its cause was not established. Cold
  starting the existing Pixel 10 with `-gpu host -no-snapshot-load
  -no-snapshot-save -no-boot-anim` and reinstalling recovered a responsive device.
  No `-wipe-data`, app data clearing, uninstall or destructive Room migration was used.

From `backend/`:

```sh
.venv/bin/python -m unittest discover -s tests -v
.venv/bin/python -m pip check
```

**Passed: six focused cases**, 0 failures/errors (final run 0.030 s); dependency
consistency passed. Cases cover valid deterministic choices, exact candidate IDs,
unsupported facts/prose/steps/framing/interest claims, missing/duplicate/reordered
IDs, malformed output, provider exception/timeout/rate limit/cancellation, the
wired HTTP validation/fallback boundary, and Groq adapter mapping via synthetic
HTTP. That last case specifically guards against false live labels on a wrong
model, truncated output or failed upstream request. No network or API key is used
by these tests. No new Android test suite/framework was added.

From the repository root:

```sh
docker compose up --build -d --wait
curl --fail http://127.0.0.1:8000/health
curl --fail -H 'Content-Type: application/json' --data-binary @backend/examples/request.json http://127.0.0.1:8000/v1/personalise
docker compose exec -T backend python -m pip check
docker compose exec -T backend id
```

**Passed actual container execution:** image built, container healthy, both real
HTTP calls returned 200, demo result contained the supplied photo-walk ID and
supported photography/outdoors focuses, dependency check passed, UID/GID were
10001. Host publication was `127.0.0.1:8000`; no service database or account is
needed. This is container execution evidence, beyond Compose configuration validation.
Fault modes were then applied with `FAKE_MODE=… docker compose up -d
--force-recreate --wait` for the manual checks below. The final service was restored
to normal fake/success mode with a four-second provider deadline.

Android checks used the existing command:

```sh
JAVA_HOME='/Applications/Android Studio.app/Contents/jbr/Contents/Home' ./gradlew :app:assembleDebug :app:testDebugUnitTest :app:lintDebug --console=plain
```

The initial integrated APK and seven tests passed; lint identified three missing
explicit `includeSubdomains` attributes in the new debug network configuration.
Added `includeSubdomains="false"` to all three addresses; the next combined check
passed (16 s). No baseline/suppression or dependency upgrade was used.

After the Android 17 permission fix described below, the in-place build stalled
while Gradle hashed generated Kotlin cache file `id-to-file.tab 2.len` under the
CloudDocs workspace. Thread/open-file inspection showed a blocked file read and
an idle compiler. The filesystem stall's underlying cause was not fully diagnosed.
Stopped only this task's build/daemon and used an identical source copy outside
CloudDocs, excluding generated state:

```sh
rsync -a --exclude=build --exclude=.gradle --exclude=.kotlin android/ /private/tmp/plan-together-android-check/
cd /private/tmp/plan-together-android-check
JAVA_HOME='/Applications/Android Studio.app/Contents/jbr/Contents/Home' ./gradlew :app:assembleDebug :app:testDebugUnitTest :app:lintDebug --console=plain --no-daemon
```

**Final Android check passed (44 s):** APK built; the original seven tests passed
with 0 failures/errors/skips; lint had 0 errors and three dependency-update
suggestions for deliberately preserved pins. Source-tree comparison with the
checkout showed no differences. The verified APK and HTML reports were copied
back to their documented ignored paths under `android/app/build/`.
SHA-256 comparison confirmed the delivered and temporary-build APKs match:
`d360b056d789cfa9040ae244f21184fbff4da47fbaf708af9784ba702d52040e`.

`:app:processReleaseMainManifest` also passed (6 s). Inspected the actual merged
release manifest: INTERNET present, `usesCleartextTraffic="false"`, no debug
network security config and no ACCESS_LOCAL_NETWORK permission. This is a manifest
check, not a release APK launch. Release defaults to curated-only operation unless
an HTTPS endpoint is explicitly configured.

### App-to-container walkthrough and findings

Installed the verified APK with `adb install -r` and actually exercised its UI.
Temporary accessibility helpers lived in `/private/tmp`; they are not part of a
new automated UI test suite. Intermittent null roots required fresh inspection.

1. Created fictional DemoDemo/DemoSam profiles with photography/outdoors and the
   default 60-minute / EUR 0 total limits. Three distinct plans from nine eligible
   templates appeared. The progress state allowed immediate curated continuation.
2. The first app request fell back despite successful host HTTP. An actual
   emulator TCP request to `10.0.2.2:8000/health` returned 200, isolating the route
   from app permissions. Current official Android documentation confirmed target
   API 37's runtime **ACCESS_LOCAL_NETWORK** requirement. Added its declaration
   only to the debug manifest and a one-time request for the default local service.
   Denial/revocation still leaves curated fallback; Settings can restore access.
   After installing the fix, the existing session was preserved and Android
   reported the permission granted. Prepared a fresh round using the reset dialog.
3. **Demo success through Android → Docker → fake provider:** Explore displayed
   the deterministic-fake notice. Photography walk displayed “Enjoy a small
   discovery together” and checked photography/outdoors focuses. Its original
   45 minutes, EUR 0 total, Outdoors/Light, description and three curated steps
   remained authoritative. Source was **Demo personalisation · fake provider**.
   [Actual screenshot](evidence/demo-personalisation.png), visually inspected.
4. First person selected Photography walk. Second person's screen showed
   **Not selected / 0 plans selected**, with the same demo content. System Back
   returned to **DemoSam's** neutral handover. Re-entering, force-stopping,
   reopening from Sessions and entering the session again also returned to that
   handover. First person's choices were not shown. Second person selected the
   same plan; reveal showed exactly one mutual favourite and required explicit
   plan selection before Save.
5. Saved Photography walk and checked its first step. Changed the backend to
   invalid-output mode, force-stopped/reopened the app and reopened the saved
   plan. Its original demo wording and checked first step remained; accessibility
   inspection confirmed a checked control. Reopening did not regenerate content.
   Final scrolling also confirmed all three original steps, “1 of 3 steps checked”
   and the persisted **Demo personalisation · fake provider** source label.
6. Created a separate Nora/Leo session (games/outdoors, same shared limits).
   `FAKE_MODE=invalid` displayed “Personalisation could not be checked. Your curated
   plans are ready.” `FAKE_MODE=failure`, after confirmed edit/reset/rebuild,
   displayed “Personalisation is unavailable. Your curated plans are ready.”
   Three eligible curated suggestions remained usable and both profiles survived.
7. Stopped the container with `docker compose stop`, then confirmed reset/rebuilt
   again. The app displayed “Could not reach or check personalisation. Your curated
   plans are ready.” Observation challenge retained 30 minutes / EUR 0 total and
   Outdoors/Light, and visibly showed **Source: Curated fallback**. Captured and
   visually inspected [the offline fallback screen](evidence/curated-fallback.png).
8. Set `FAKE_MODE=slow_success PROVIDER_TIMEOUT_SECONDS=6` (three-second delay),
   reset/rebuilt, then tapped curated continuation approximately 0.7 s after
   Rebuild. The app entered Nora's handover immediately. After the provider delay
   had elapsed, Nora's private turn still displayed **Source: Curated plan**,
   unchanged steps/facts and zero selections; delayed personalisation did not
   overwrite the frozen round. Code additionally guards the UUID, stage, unchanged
   inputs/candidates, empty choices and absence of a saved plan before applying.

Timeout/rate-limit/cancellation mapping was exercised deterministically in the
backend cases and synthetic Groq transport; timeout/rate-limit modes were not
separately walked through in the Android UI. The earlier zero/one/two-plan and
rotation checks remain the recorded 19 October evidence, rather than being
claimed as new repetitions today. The current running AVD did not contain a
pre-21-October database: legacy JSON compatibility relies on additive nullable
defaults and unchanged Room/aggregate version 1; an old-device database replay
was not performed in this increment.

### Live Groq status and remaining limits

Implemented configurable Groq REST/JSON-object adapter from current official
sources, with bounded request time/output, cancellation and no automatic retry.
The model's JSON still passes exactly the same ID/framing/interest validation;
schema-valid arbitrary prose is never accepted. Upstream model provenance and
completion status are also checked. Provider exceptions, keys and participant
inputs are not logged; keys stay in local backend environment, outside APK/Git.

Ran both local and container readiness probes:

```sh
# From backend/
.venv/bin/python -m app.check_groq
# From repository root
docker compose run --rm --no-deps backend python -m app.check_groq
```

Both exited **2**, reporting that local `GROQ_API_KEY` and `GROQ_MODEL` were not
configured; **no live request was sent**. Real credentials, current account model
access, actual limits and live output quality remain unverified. The probe checks
authenticated active models and reports observed rate-limit headers when configured;
other account limits still need checking in Groq Console. Public tables and mocked
HTTP results are not account/live evidence. Next: configure ignored local `.env`,
run the probe, then review a few actual model-labelled app outputs together.

The backend/demo/container/Android increment is complete independently of that
credential requirement. No physical device or user study was performed. Bounding
personalisation to approved presentation choices trades creative breadth for
enforceable consistency; its usefulness has not yet been evaluated with users.


## Student feedback and local-data controls — 4 November 2026

The student reviewed the actual app screens and requested a simpler Sessions introduction, less prominent card provenance, standard navigation icons and a way to delete local data. This is recorded student feedback; no organised user study is claimed.

Built an identical Android source copy at `/private/tmp/plan-together-ui-review-20261104` with Android Studio's bundled JDK, preserving the existing dependency pins:

```sh
JAVA_HOME='/Applications/Android Studio.app/Contents/jbr/Contents/Home' ./gradlew :app:assembleDebug :app:testDebugUnitTest :app:lintDebug --console=plain --no-daemon --offline
```

**Passed (1m 23s):** debug APK, all eight tests (0 failures/errors/skips), lint (0 errors, two warnings: an existing dependency update suggestion and SharedPreferences KTX style advice). The seven domain tests remain; one focused repository regression for the newly added destructive feature checks deletion waiting for an in-progress write, clearing a full saved-session aggregate, rejecting obsolete updates and allowing a new session. No automated Room/Compose/ViewModel suite was introduced.

For the manual check, a temporary Gradle init script changed only the verification build's application ID to `com.plantogether.review`. It was installed alongside `com.plantogether`; destructive checks used **only this isolated package**, with fictional Alex/Sam fixtures created from the committed Room schema: one active round and one saved Photography walk with a checked step. No deletion action was invoked in the student's application.

Actual emulator results:

- Empty Sessions showed only the plain title/subtitle in its content, a Settings gear and New session. [Screenshot](evidence/simplified-home.png) captured and visually inspected.
- Shared toolbar used a Back arrow with the accessibility label `Back`, with no visible Back text.
- Collapsed candidate cards had no Source label; expanding steps showed `Source: Curated fallback` at their bottom; collapsing hid it again. Facts, relevance and steps were preserved. Expanded screenshot was visually inspected.
- Settings deletion confirmation stated that all sessions, both profiles/choices, saved plans and checklists are permanently removed, with Cancel and Delete all. [Dialog screenshot](evidence/delete-local-data-confirmation.png) captured and visually inspected.
- Cancel preserved both fictional sessions and the saved plan.
- Confirmed deletion showed success, removed both sessions and remained empty after force-stop/reopening.
- New session still opened setup after deletion and its draft appeared in Sessions on returning with the arrow.

The emulator was intermittently slow: the first review launch took about 48 seconds and one UIAutomator call timed out. The crash buffer contained repeated Android UWB service failures, not an observed Plan Together exception. Subsequent inspection and the complete check succeeded without wiping emulator data.

The normal APK and generated test/lint reports were copied to their README paths. The normal application was updated using `adb install -r`, which preserves its data. Temporary helper scripts, fixtures and the alternate-package build remain outside the repository; no backend/provider configuration was changed. These checks do not establish live Groq behaviour.


## Original-checkout duplicate-class recovery — 4 November 2026

After the student reported an Android Studio D8 `defined multiple times` failure, inspection found **73 numbered generated `.class` copies** under `android/app/build/intermediates/built_in_kotlinc/debug/compileDebugKotlin/classes`. No matching numbered Kotlin source files existed. D8 was reading both a normal class and a stale ` 2.class` file. The origin of the extra files was not conclusively established.

Ran directly in the original CloudDocs `android/` checkout:

```sh
JAVA_HOME='/Applications/Android Studio.app/Contents/jbr/Contents/Home' ./gradlew :app:clean :app:assembleDebug :app:testDebugUnitTest --console=plain --no-daemon --offline
```

**Passed in 23 seconds:** regenerated APK, eight passing tests, zero failures/errors/skips. Post-clean inspection found zero numbered class copies. This repairs the original workspace, beyond the earlier temporary-copy build. Only generated module output was cleaned; no application sources, dependencies, installed app data or the student's newly generated JDK-25 daemon configuration were removed.

A follow-up `:app:assembleDebug --console=plain --no-daemon --offline` without cleaning also **passed in 7 seconds**, with all 39 actionable tasks up to date. This verifies the normal incremental build path after recovery.


## Relationship-focused copy and recurring output duplication — 4 November 2026

The next student review requested a warmer home invitation and consistent supportive wording through the app. Home is now “Make time for each other”, with a short relationship-focused subtitle. Clear cost/time limits, deletion consequences, private-turn rules and demo/live/fallback provenance remain. Catalogue/saved snapshots were retained; newly prepared rounds receive the new runtime messages.

The first build exposed six renewed numbered generated resource files, including `packaged_res/.../drawable/ic_arrow_back 2.xml`; `parseDebugLocalResources` failed file-name validation. The earlier clean had therefore only repaired the immediate state. No numbered source copies existed. `android/build.gradle.kts` now sets `layout.buildDirectory` outside CloudDocs for CloudDocs checkouts only. A SHA-256 prefix of the canonical checkout path isolates different checkouts. On this Mac the active module directory is `/Users/mm/Library/Caches/PlanTogether/5eefda375df01af5/app/`; ordinary checkout paths remain unchanged.

From the original `android/` directory, `:app:assembleDebug :app:testDebugUnitTest :app:lintDebug --console=plain --no-daemon --offline` passed in **43 s**: eight tests with zero failures/errors/skips, lint zero errors and two warnings. A follow-up `:app:assembleDebug` without cleaning passed in **8 s**, all 39 tasks up to date, despite the old CloudDocs output retaining numbered resource files. This checks that those stale files no longer participate in the build.

The full copy walkthrough used the separate `com.plantogether.review` package with newly entered fictional Alex/Sam profiles, rather than altering the student's existing sessions:

- Viewed the new title/subtitle and CTA, setup text and both preference forms.
- Completed both named handovers and private turns.
- Finished the first turn without choices, checked the supportive confirmation, and saw the no-shared-favourites state after the second person's selection.
- Opened the edit/reset dialog, changed time to one minute and observed the no-plan state without a misleading plans-ready notice. Restored 60 minutes; profiles were retained.
- Chose Photography walk for both people, saw one shared favourite, explicitly selected it and saved it.
- Viewed the saved steps, marked completed and saw the completion message; opened Settings.

Screenshots were captured through the flow. Home, preferences, empty-choice dialog, no-overlap, no-match and completed screens were visually inspected for wrapping and control readability. Selected evidence: [relationship-focused home](evidence/relationship-home.png), [supportive no-overlap state](evidence/supportive-no-match.png). No organised user study or live Groq evaluation is implied.

After the last wording polish, the final original-checkout APK/tests/lint check passed again in **33 seconds**. No additional tests were added for wording changes.

Android Studio was switched to the verified PlanTogether project window (the toolbar showed the correct CloudDocs checkout), and Sync Project with Gradle Files completed successfully (`prepareKotlinBuildScriptModel`, BUILD SUCCESSFUL in 3 s). No dependency upgrade prompt was accepted.

The main package was updated with `adb install -r`; its installed APK SHA-256 matched the verified APK in the active local build directory. This update preserved the existing application data.
