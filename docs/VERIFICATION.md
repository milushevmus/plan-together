# Curated Android verification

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

No physical Android device, organised usability study, backend, Docker execution or live AI has been verified. This milestone uses curated content and has no network permission. Provider-failure checks belong to the next milestone.
