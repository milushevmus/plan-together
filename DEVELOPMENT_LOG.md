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

## Entry template

- Date and task:
- Requirement addressed:
- What was actually done:
- Evidence (commit, screenshot, test report, or observation):
- Decision and reason:
- Difficulty or change to the original plan:
- Shared observations and lessons for the presentation:
- Next action:
