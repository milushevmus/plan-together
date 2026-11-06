# Plan Together: actual development log

The student and assistant maintain this shared log as work happens. Record completed work, decisions, obstacles, fixes, verification results, and lessons. Use the entries to draft the presentation reflection together. Add evidence links or commit IDs when available.

## 14 October 2026 - planning started

- The student reported tutor approval of Plan Together and an intended completion window of approximately two weeks.
- Rechecked the mobile-app task and oral assessment rubric.
- Established a fresh project folder; prepared scope, acceptance criteria, architecture, milestones, testing/evaluation, and assessment evidence planning.
- Selected a proposed iterative and incremental process with a personal Kanban board. This is a planning decision, not a claim that an iteration has been completed.
- Confirmed Android Studio, Android SDK directories, and Android Studio's JDK are available locally.
- Docker CLI is installed; its daemon connection failed because the socket was unavailable. Container execution is pending.
- No application/backend implementation, build, automated test, or user evaluation has been completed in this project.

Next milestone: initial wireframes and contracts, then a fresh Android application with a small complete two-person flow using curated activities.

## 14 October 2026 - simpler verification and shared documentation

- The student requested only essential automated tests and collaborative milestone documentation.
- Reduced the automated test plan to core unit tests for activity matching, mutual selections, and backend AI validation/fallback.
- Removed planned automated database/UI integration coverage and the separate contract-test suite. Kept a brief manual walkthrough and a few live AI examples for product verification and presentation evidence.
- Changed the process to a shared task board and milestone log. Decisions, problems, fixes, and lessons will be captured during development, then used to draft the reflection together.
- Updated the milestone exit conditions accordingly. No application tests have run yet.

## 14 October 2026 - materials review and wireframe preparation

- Reviewed the full previous chat, Assess and adapt prior project, and reconciled its latest decisions with the development plan: fresh Plan Together app, one phone/two people, essential unit tests, and collaborative milestone/reflection notes.
- Rechecked the mobile-app task, oral rubric, recording guidance, tutor transcript, citation/plagiarism guidance and slide template. Confirmed that the research-essay and written-project-report guides describe different assessment formats.
- Prepared WIREFRAME_BRIEF.md with eight screen families, named handovers, private-selection navigation, mutual reveal, saved checklist and recovery states. Linked the design to requirements R1-R10.
- Identified that Feature graphic.png belongs to Housemates and does not establish Plan Together branding.
- Searched connected Miro boards for Plan Together; no matching board was returned. Requested confirmation to create a new board or use a user-provided existing board, as required by Miro's board-creation tool. No board content has been created yet.
- Evidence: WIREFRAME_BRIEF.md, local material inspection and previous-chat retrieval. No implementation, application tests or user evaluation is claimed.
- Next action: review the proposed interaction flow and place the initial wireframes in the confirmed Miro destination.

## 15 October 2026 - initial wireframes ready for review

- The student explicitly approved creating a new Plan Together Miro board.
- Prepared 18 static phone-screen drafts: 12 views for setup, both participants' preferences and private choices, mutual reveal and a saved checklist; six alternate views for loading, no eligible plans, fewer than three plans, no overlap, AI fallback and completion.
- Created the wireframes as editable native Miro frames, shapes and text, with row headings and a review guide linking the main flow and recovery states. Board/frame links are saved in design/wireframes/miro-board.json.
- Difficulty and response: Miro reported that prototype containers are unavailable for the organisation. Used native board widgets and retained the local HTML drafts, rather than depending on that unavailable format.
- Verification: rendered all local drafts in a temporary headless Chrome profile; checked phone dimensions, horizontal overflow, bottom-action placement, scrolling and absence of scripts. Inspected representative screenshots. Inspected returned Miro geometry and shortened/repositioned labels that exceeded their frames. All native create/update calls completed without failed items.
- Design decisions recorded: preserve the same candidate IDs for both selection turns; use named neutral handovers; prevent back navigation from exposing the earlier person's choices; reset both selections when starting a new round; persist the chosen content and checklist.
- Evidence: WIREFRAME_BRIEF.md; design/build_wireframes.py; design/wireframes/index.html; design/wireframes/miro-board.json; native board snapshots in design/miro-state/.
- These are initial design drafts, not a working Android app, application test result or user study. Keep the agreed essential-unit-test scope and shared milestone/reflection process.
- Next action: review the flow together, record requested changes, then define the activity catalogue/data contracts and scaffold the fresh Android project.

## 15 October 2026 - implementation plan and new-chat handoff

- The student requested documentation of the next implementation sequence and an extensive prompt for a new chat to begin building.
- Updated DEVELOPMENT_PLAN.md with the data/catalogue contract, fresh Android foundation, complete curated flow, minimal verification, subsequent backend/AI milestone and presentation preparation, each with an exit condition.
- Created BUILD_CHAT_PROMPT.md with workspace/material references, the existing Miro board, current implementation status, R1-R11 source of truth, product/navigation rules, stack, essential test limits and collaborative logging expectations.
- Made the first implementation target explicit: a complete curated Android flow with persistence, matching/intersection unit tests and a brief manual walkthrough. Live AI comes afterwards; project scaffolding alone is not the milestone.
- Clarified that historic SDK/JDK/Docker observations must be rechecked and that catalogue money/currency facts must support actual budget filtering.
- No Android/backend code, build or application test was performed for this documentation task. The handoff is a prompt file; no new chat was automatically created.
- Next action: paste BUILD_CHAT_PROMPT.md into a new development chat opened in this workspace and begin the curated Android milestone.

## 19 October 2026 - GitHub repository and initial baseline

- Requirement addressed: R11, reproducible project history and repository evidence.
- The student requested creating the new GitHub repository before application implementation.
- Checked the workspace and project Git state: neither was an existing repository, and no applicable AGENTS.md files were found. Existing content consists of planning and design artifacts; no Android implementation was present.
- Created the private repository https://github.com/milushevmus/plan-together and initialized the local `main` branch inside `plan-together`, keeping sibling examination documents and unrelated branding outside the repository.
- Added a concise README describing the actual current status and links to the planning/design baseline, plus ignore rules for local SDK paths, IDE files, credentials, dependencies and build outputs. Preserved existing planning and design files.
- Verification: authenticated GitHub access succeeded and repository creation returned its URL. The initial commit records this planning/design baseline; application build, unit tests and device walkthrough remain pending.
- Next action: document the concise data/catalogue contract and implement the first complete curated Android flow incrementally.

## 19 October 2026 - first buildable curated Android flow

- Requirements addressed: R1–R4, R6–R8, R10 and the Android portion of R11.
- Wrote `docs/DATA_MODEL.md` before matching implementation: EUR-only integer-cent estimates, inclusive hard constraints, deterministic shared-interest/category-variety/ID ranking, persistent round snapshots and private-stage rules. Added a small local task board and technical source list.
- Created the fresh single-module Kotlin/Compose/Material 3 application under `android/`, with Navigation Compose, a constructor-injected ViewModel/repository and Room. The full session-to-saved-checklist path is implemented using one representative Photography walk, before expanding the catalogue.
- Persisted editable drafts, profiles, stage, candidate content, separate choices, saved content/checklist and completion. Private selection stages are never separate navigation destinations; pause/recreation/reopening gates choices behind the current person's handover.
- Added exactly seven focused unit tests for constraints/boundaries, deterministic ranking/shortages/distinct IDs, money parsing and exact mutual intersection. No automated database, Compose UI or broad ViewModel tests were added.
- Environment recheck: Android Studio JDK 21.0.10, Android SDK 37, installed Pixel 10 Pro AVD. The sandbox initially prevented ADB's listening socket; authorized execution outside that restriction started ADB and the emulator. Gradle 9.7.0 wrapper generated with an official SHA-256 pin. AGP 9.3.3, Kotlin/Compose compiler 2.4.20, Compose BOM 2026.09.00, Room 2.8.5 and Navigation Compose 2.10.2 are pinned; official source links and compatibility caveats are recorded in `docs/SOURCES.md`.
- Actual checks: `:app:assembleDebug` passed; APK installed and launched. `:app:testDebugUnitTest` ran 7 tests with 0 failures/errors. Initial lint failed on `windowLightNavigationBar` requiring API 27 while minSdk is 24; removed it because Activity edge-to-edge handles system bars. The next `:app:lintDebug` passed, with dependency-update and backup-configuration warnings; subsequently clarified backup metadata.
- Emulator walkthrough is in progress, not yet recorded as passed. Observed empty Sessions, session creation, Alex's preferences and neutral handover to Person 2. The emulator reports memory pressure and uses software graphics, making interaction checks slow.
- Next action: finish the representative saved-plan path, expand through three demonstration candidates to the full catalogue, then complete recovery/privacy/restart checks and record results.

## 19 October 2026 - curated Android milestone completed

- Requirements addressed: R1–R4 and R6–R8; R10 verified on the chosen emulator; Android setup/history portion of R11. R5, R9 and backend/Docker evidence for R11 remain the next milestone.
- Completed the original curated path from Sessions through validated setup, both profiles, named handovers, exploration, independent private choices, mutual reveal, explicit plan selection, saved checklist/completion and reopening. Eight reusable Compose screen families cover the initial wireframes and recovery states. A simple green/cream Material theme and original vector icon refine the initial grayscale reference without changing the platform or product scope.
- Incremental evidence: first complete single-template implementation in `75c2486`; three demonstration candidates in `a162fb8`; then expanded to 15 original templates spanning settings, costs and intensity levels. Existing candidate snapshots survived installing the expanded catalogue, confirming that ongoing rounds are independent of regeneration.
- Completed concise setup/build/test/run instructions and the current architecture diagram in README, retained technical sources and data/ranking rules in `docs/`, and updated the local task board. Planning/design originals and sibling university documents remain preserved.
- Checks: first APK build passed (1m 50s); three-plan build passed (4s); 15-template build plus seven unit tests and lint passed (9s). Seven tests, zero failures/errors/skips. Final APK build/lint after a singular-minute copy fix passed (17s). Remaining lint warnings are dependency-update suggestions for deliberately pinned compatible stable versions; no errors are suppressed. No extra Room, UI or broad ViewModel tests were added.
- Actual manual verification with fictional Alex/Sam and Nora/Leo: main flow saved Photography walk; a checked step survived force-stop/reopening; completion survived restart and a cold emulator boot. Verified second-person system/toolbar Back, background/resume, restart and rotation all lead to the current person's neutral handover. Verified invalid time, no eligible activities, one/two suggestions, three distinct suggestions from nine eligible activities, zero-choice confirmation, no overlap, Choose again clearing the earlier second-person selection, reset confirmation and independent profile edits preserving the other participant. Accurate no-interest-match explanations were visible in the two-plan case.
- Genuine obstacles/fixes: initial lint exposed an API-level theme mismatch (fixed in the first increment); the one-minute scenario exposed a plural label (fixed). The emulator initially selected software graphics under host memory pressure, then stalled during a later restart. Android diagnostics showed slow system/graphics delivery; a cold start with hardware graphics recovered without changing application code or erasing data. The installed AVD enforced 3 GB even when lower memory was requested. Record this setup difficulty separately from app defects.
- Final delivery check: installed the final APK and reopened the completed saved plan with its original content and names. Captured/visually inspected `docs/evidence/completed-plan.png`. Detailed commands, results and limitations are in `docs/VERIFICATION.md`. This is developer verification, not a user study or invented student feedback; no physical-device or AI/backend check is claimed.
- Technical observations for the later shared reflection: freezing candidate and saved content made catalogue updates/restart safe; core unit-test success alone did not establish navigation privacy, so the small manual check mattered. The data-first EUR/cent policy let the budget filter enforce a numeric limit without exchange-rate assumptions.
- Next action: implement the bounded personalisation request/response contract, FastAPI fake provider and essential invalid-output/failure fallback tests, then Docker Compose and app integration. Live credentials/model limits will be verified only at that later step.

## 21 October 2026 - continuation prompt for the backend milestone

- The student requested a prompt for a new chat to continue development.
- Rechecked local Git state/history, the current plan/log, README, data model, verification/task records and relevant source. At inspection, `main` was clean and aligned with `origin/main` at the completed curated milestone `3dffa88`; no backend folder/implementation was present.
- Created `CONTINUE_CHAT_PROMPT.md` with the completed Android baseline, reading order, code entry points, bounded-personalisation requirements and the next working target: FastAPI/fake provider, essential tests, Docker Compose, Android integration and accurate fallback. Preserved the original `BUILD_CHAT_PROMPT.md` as a historical handoff and linked the new prompt from the plan.
- Carried forward EUR integer-cent facts, private stage/candidate stability, non-destructive persistence, minimal tests, known emulator setup difficulties and honest separation of fake/live/fallback evidence. Highlighted asynchronous integration risks around locked repository updates and stale responses.
- Documentation task only: no backend/Android implementation, new application tests, container checks, live AI call or user evaluation was performed. No new chat was created automatically. The next development chat should inspect current state and begin the backend increment.

## 21 October 2026 - bounded backend, Docker and Android increment completed

- Requirements addressed: R5's validated personalisation boundary/demo path, R9 fallback, backend/container portion of R11; preserved the curated R1–R4/R6–R8 behaviour and checked the shared-device R10 flow. Actual live R5 evaluation remains pending credentials.
- Inspected current checkout before implementation: `main` at `3dffa88`, with newer plan/log edits and the untracked continuation handoff. Preserved those documents and the existing app; no reset, replacement application or sibling university-material import was used. No applicable AGENTS.md was found.
- Wrote `docs/PERSONALISATION_API.md` first. Chose an enforceable contract: the provider selects approved generic framing and one supported interest focus per person for exactly the supplied candidate IDs/order. Arbitrary generated prose/steps/fact fields are rejected. Echoing valid numeric facts would not prove prose consistency, so catalogue facts, descriptions, steps and checklist IDs remain authoritative. Android sends interests and eligible facts only; names, private selections and saved/checklist data are excluded.
- Implemented stateless FastAPI/Pydantic service, deterministic fake/fault modes, configurable Groq REST adapter and a credential-safe active-model/limits probe. Pinned stable direct dependencies and the resolved graph for Python 3.12.14. Added Dockerfile with pinned official Python digest and local-loopback Compose service. Credentials remain environment-only and ignored.
- Implemented asynchronous Android client and guarded application of results outside repository locks: curated snapshots are persisted first; a new UUID identifies the round; edit/private-choice entry cancels and invalidates pending work. Network work has bounded deadlines/socket timeouts and closes on cancellation. Immediate curated continuation freezes the round. Added nullable JSON defaults without changing Room schema/format version 1. Exact displayed personalisation/source is copied into saved snapshots.
- Genuine integration finding: emulator host TCP to `10.0.2.2:8000` succeeded while the app fell back. Current Android 17 documentation identified target API 37's new runtime local-network permission. Added a debug-only declaration and one-time request; retained curated fallback on denial. HTTP exceptions are debug resources scoped to the emulator alias/loopback; actual merged release manifest contains neither that config nor the local-network permission and keeps cleartext disabled.
- Checks: six focused backend tests pass, with deterministic providers/synthetic HTTP and no key/network requirement; both host and container dependency checks pass. Docker image built and the container reached healthy; actual health/personalisation requests returned 200; the service runs as UID 10001. Seven existing Android tests, APK build and lint pass. No Room/UI/broad ViewModel/contract-test suites or additional test framework were introduced.
- Environment findings/fixes: Docker Desktop and ADB needed appropriate execution permissions/startup. The available AVD is now Pixel 10 / Android 17 API 37. Its initial connection disappeared; a cold start with host graphics recovered it without data wiping. Android Studio's bundled JDK is now 25.0.3, unlike the historical JDK 21 at that path; project dependency pins were unchanged. Lint required explicit subdomain flags (fixed). The final in-place build stalled on a generated CloudDocs Kotlin-cache file read; an identical source copy under `/private/tmp` passed all checks in 44 s. Verified APK/reports were copied to their documented ignored output paths. Detailed commands and limits are in `docs/VERIFICATION.md`.
- Actual developer walkthrough with fictional participants: real app-to-container demo output and truthful fake-provider label; first-person choice not exposed in the second person's zero-selection UI; second-person Back/restart returned to that person's handover; exact one-plan overlap and explicit save; saved demo wording/checked step survived restart with the provider switched to invalid output. A separate session exercised invalid provider, provider unavailable and a stopped backend; all retained usable curated plans and clear notices/source labels. Continuing approximately 0.7 s into a delayed three-second successful response left the private round curated after the response delay elapsed.
- Live status: local and container Groq probes both exited 2 because key/model configuration is absent. No live request was sent. Real credential validity, model access, real account limits and a few live output reviews remain pending. Synthetic adapter tests and demo screenshots are explicitly not live AI evidence or student feedback.
- Evidence/history: backend/container increment `e27e4eb`; Android integration `11d395f`; actual screenshots `docs/evidence/demo-personalisation.png` and `docs/evidence/curated-fallback.png`. Updated README, architecture/data contract, sources, verification and the small task board. The repository remains local/private in the existing project; no new remote repository or visibility change was made.
- Shared reflection material: a successful backend HTTP call did not prove app access under the new platform permission; manual integration exposed that gap. Restricting AI to checked presentation choices provides a defensible safety boundary at the cost of creative freedom. Freezing before private turns and persisting exact snapshots kept asynchronous work from changing what the pair selected. These are technical observations from real work, not invented personal learning or user evaluation.
- Next concrete action: configure Groq key/model in ignored local environment, verify actual account access/limits with the probe and console, and review a few real app examples together. Preserve the provisional 26–28 October presentation/rehearsal buffer; 28 October remains a planning target, not a confirmed university deadline.

## 4 November 2026 - student screen feedback and local-data controls

- Student feedback from actual app screenshots: remove the slogan and introductory clutter; use one plain Sessions title/subtitle; put suggestion provenance below expanded steps; use standard icon navigation; provide local-data deletion.
- Replaced the Sessions copy with “Plan something together” and a short time/budget explanation. Moved data-storage/sharing information into Settings, opened from a gear icon. Shared Material 3 toolbars now use a mirrored Back arrow and accessibility label; redundant Back-to-sessions footer buttons were removed. Primary task actions keep their labelled Material 3 buttons.
- Candidate snapshots retain truthful provenance, now shown only after expanded steps in Explore/private choices/reveal; saved details keep it at the bottom.
- Implemented confirmed deletion of all stored session aggregates, including profiles, choices, saved plans and checklist progress. The ViewModel locks choices, cancels/joins pending personalisation jobs and clears data under the repository mutex; success follows the committed deletion. No schema reset, destructive migration, dependency upgrade or provider change was used.
- Added one focused regression for this destructive action. Eight Android tests, APK build and lint passed on an identical source copy outside CloudDocs. Lint: zero errors and two recommendations.
- Actual emulator review used a separate temporary `com.plantogether.review` package with fictional fixtures, protecting the student's existing app data. Checked clean Sessions, source expand/collapse, arrow navigation, deletion cancellation, confirmed deletion surviving restart and successful creation afterwards. Visually inspected the home, expanded-card and confirmation screenshots. Details and evidence are in `docs/VERIFICATION.md`.
- The emulator was slow at initial launch and one accessibility inspection timed out; later checks completed without data wiping. Kept this environment observation separate from app behaviour.
- Copied the normal APK/reports to the documented ignored paths and updated the existing app with `adb install -r`. Updated README, data rules and task board. Live Groq credentials/evaluation and presentation preparation remain outstanding.

## 4 November 2026 - Android Studio duplicate-class build recovery

- The student supplied an Android Studio `assembleDebug` failure at `dexBuilderDebug`. Inspected the reported paths and found 73 generated numbered class copies (for example `MainActivity 2.class`) beside the normal classes. Some were identical and others stale; no numbered Kotlin source copies were present. The file-duplication mechanism was not established, so the CloudDocs location alone is not treated as proof of its cause.
- Ran `:app:clean :app:assembleDebug :app:testDebugUnitTest --offline` directly in the original `android/` directory, rather than using the temporary verification copy. Passed in 23 seconds: APK built, all eight tests passed with zero failures/errors/skips, and numbered generated class copies fell to zero.
- A subsequent normal `:app:assembleDebug` without cleaning passed in seven seconds (all 39 tasks up to date), confirming the original checkout's incremental build works again.
- No application source or dependency changes were needed. Preserved the student's newly generated `android/gradle/gradle-daemon-jvm.properties` (JDK 25), the existing UI/data-control changes and installed app data. Added the targeted recovery command to README.

## 4 November 2026 - warmer relationship-focused product wording

- The student asked for a more inviting home headline and a consistent friendlier voice throughout the app, focused on strengthening relationships. Kept the English interface inclusive of friends and partners. Home now says “Make time for each other” / “Grow closer through small moments you both enjoy”, with “Plan time together” as the action.
- Reviewed setup, preferences, handovers, private choices, reveal, saved/completed plans and runtime errors/personalisation notices. Replaced technical progression terms with clear action wording, made zero-choice/no-overlap states supportive, and kept constraints, deletion warnings and provenance explicit. New empty rounds no longer announce that plans are ready. Matching, original catalogue facts/steps, validated framing keys, persistence and stored snapshots remain intact.
- A new build failed on `ic_arrow_back 2.xml`: six numbered generated resource copies had reappeared after the earlier successful clean/rebuild. This establishes that cleaning alone was temporary. No numbered source copies were present. Added a narrowly scoped build configuration: only CloudDocs checkouts put generated output in `~/Library/Caches/PlanTogether/<canonical-path-hash>/`; ordinary checkouts retain default Gradle directories. Consulted Gradle's primary API docs, listed in SOURCES. The precise mechanism creating extra files remains unproven.
- Original-checkout build, eight tests and lint passed with the relocated output (43 s); a subsequent uncleaned incremental build passed in 8 s while the old synced output still contained numbered copies. README now describes the active cache paths and Android Studio sync.
- The final wording polish passed APK, eight tests and lint again in 33 seconds. Android Studio sync for the verified PlanTogether checkout completed successfully without upgrading dependencies.
- Completed an actual two-person UI walkthrough in the isolated review package with fictional Alex/Sam: setup and both profiles, both handovers/private turns, zero-choice confirmation, no shared favourites, editing/reset, one-minute zero-match state, restoring time with both profiles kept, a mutual favourite, explicit save, checklist completion and Settings. Captured the screens and visually inspected home, preferences, empty-choice dialog, no-overlap, no-match and completed layouts. Saved two selected screenshots in docs/evidence. No new test suite/framework was added.

## 5 November 2026 - live Groq verification

- Configured the ignored local `.env` for the student's Groq Free account. The authenticated model lookup found `openai/gpt-oss-20b`. One synthetic readiness request passed validation and returned `LIVE_AI`.
- The live response reported an organisation limit of 1,000 requests per day and 8,000 tokens per minute. The probe did not measure other quota windows.
- Ran the Docker Compose backend and prepared two rounds with fictional profiles on the Pixel 10 emulator using an isolated debug package built from `fd79fda`. Both displayed `Live AI · Groq (openai/gpt-oss-20b)` below the expanded steps.
- Photography walk showed a photography focus for Alex and an outdoors focus for Sam. The card showed the original three steps, 45 minutes and EUR 0 total. Paper game mini-match showed a games focus for Nora and no direct interest match for Leo, whose interest was music. The card showed the original three steps, 20 minutes and EUR 0 total.

## Entry template

- Date and task:
- Requirement addressed:
- What was actually done:
- Evidence (commit, screenshot, test report, or observation):
- Decision and reason:
- Difficulty or change to the original plan:
- Shared observations and lessons for the presentation:
- Next action:
