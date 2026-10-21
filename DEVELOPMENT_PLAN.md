# Plan Together: development plan

Prepared: 14 October 2026.
Updated: 21 October 2026.
Status: curated Android milestone retained; bounded FastAPI/fake-provider personalisation now works through Docker and Android, with validated framing/interest choices, curated fallback and saved snapshots. Six backend tests, seven Android tests, APK build and lint pass; developer integration walkthrough completed on 21 October. Groq adapter is implemented, but live credentials/model access/account limits and real output review remain unverified.
Target: approximately two weeks, provisionally 28 October 2026. This is a planning target, not a confirmed university deadline. Weekly availability is not yet specified.

The initial design is documented in [WIREFRAME_BRIEF.md](WIREFRAME_BRIEF.md). [CONTINUE_CHAT_PROMPT.md](CONTINUE_CHAT_PROMPT.md) preserves the 21 October handoff used to begin the now-implemented backend/demo increment. [BUILD_CHAT_PROMPT.md](BUILD_CHAT_PROMPT.md) preserves the pre-implementation handoff. Use the status above, current code and development log for subsequent work; keep this plan authoritative as implementation decisions evolve.

## Purpose and users

Plan Together helps two friends or partners find an activity they both want to do within their available time and budget. It combines each person's interests with a shared session's constraints, presents a small set of concrete plans, and reveals the plans that both participants selected.

The first version uses one Android phone. Passing the phone makes it practical to capture each person's preferences separately and choose suggestions without seeing the other person's selection. This is a UI interaction convention, not a claim of secure isolation from someone with access to the device.

The tutor's approval was reported by the student on 14 October 2026. Preserve the original approval message separately. Use a fresh application and codebase, following the tutor's earlier rejection of application reuse.

## Scope

Include:

- Session setup: available minutes, maximum total budget for both participants, currency label, and indoor/outdoor/either preference.
- Two participant profiles: display name, interests, maximum activity intensity, and excluded activity categories.
- A curated catalogue of roughly 12-18 general activity templates, sufficient to demonstrate matching and several different scenarios.
- Up to three distinct eligible plans, each with a short description, steps, estimated duration and cost category, and an explanation of its relevance to both participants.
- Private sequential selections on the same phone, followed by a reveal of mutual choices.
- Saving one selected plan, a simple completion checklist, and a completed status.
- AI personalisation through a small backend and an open-weight model API, with deterministic catalogue suggestions available when the provider is unavailable.

Future improvements:

- Remote invitations, accounts, and synchronised sessions.
- Maps, live venue availability, weather, and booking integrations.
- Learning preferences over time, larger groups, and richer feedback.
- More extensive animations and visual assets.

## Product rules and acceptance criteria

| ID | Requirement | Acceptance evidence |
| --- | --- | --- |
| R1 | Create and validate a session | A session requires positive available time and nonnegative total budget; valid settings survive recreation. |
| R2 | Capture two profiles | Each participant can edit interests and exclusions without losing the other profile. |
| R3 | Enforce hard constraints | Every eligible template respects available time, total budget, setting, both intensity limits, and both participants' excluded categories. |
| R4 | Suggest distinct activities | Return three distinct plans when enough eligible templates exist. If fewer exist, display the available plans and explain the shortage. Never manufacture a match. |
| R5 | Personalise using AI | Personalised content references only supplied template IDs and validated template facts; malformed or conflicting output falls back to catalogue content. |
| R6 | Collect private choices | Participant two cannot see participant one's selections in the selection UI. A handover screen separates turns. |
| R7 | Reveal overlap | Mutual favourites equal the intersection of both participants' selected plan IDs. No overlap offers a retry or preference adjustment without choosing for the users. |
| R8 | Save and complete a plan | A saved plan can be reopened after app restart, its checklist updated, and its completion status persisted. |
| R9 | Handle provider failures | Timeout, rate limit, and invalid model output leave session data intact and offer curated suggestions with an accurate source label. |
| R10 | Support usable Android UI | Primary workflow has clear labels, accessible controls, useful empty/error states, and works on the chosen assessment device. |
| R11 | Reproduce the project | A fresh checkout has documented Android setup, test commands, backend environment variables, a Dockerfile, and Docker Compose configuration. |

Time and cost values are template estimates, not guarantees of actual venue prices or travel time. The initial catalogue contains general activities rather than live businesses or invented venue details. Budget is total for two participants; currency is explicit. AI may propose wording and bounded variations but may not override estimated duration, budget bounds, exclusions, or activity intensity. New generated steps that change those facts must be rejected or replaced with the curated version.

Soft preferences improve ranking; they never override hard constraints. The implemented deterministic rule prefers the number of participants with matching interests, then a new primary category within that relevance tier, then total matching tags, then template ID. It is documented in [docs/DATA_MODEL.md](docs/DATA_MODEL.md) and covered by the essential matching tests. It is a presentation order, not an objective measure of enjoyment. The curated milestone explicitly supports EUR only, in integer cents, with no currency conversion; the setup labels this policy.

## Technology and architecture

Use native Android with Kotlin, Jetpack Compose, Material 3, Navigation Compose, ViewModels, Coroutines/StateFlow, and Room. Use a single Android application module with clear packages and constructor injection; add framework machinery only when it solves a demonstrated problem.

Use a small Python FastAPI backend with request/response validation and a provider adapter. Package it with Docker and provide Docker Compose. Begin with a deterministic fake provider for integration development, then connect Groq through environment configuration. The model ID is configurable; validate availability and account limits before live evaluation. Provider keys remain on the backend, outside the APK and repository.

Persist sessions, profiles, selections, and saved plans locally. The backend does not need accounts or a persistent database for the first version. Send only the session/profile fields and eligible templates required to personalise a request. Do not log API keys or full participant input. A publicly deployed backend would need appropriate authentication and HTTPS; local container execution is sufficient for the initial development and demonstration setup.

```mermaid
flowchart LR
    People[Two participants] --> App[Android application]
    App <--> DB[(Room database)]
    App --> Rules[Local constraint and matching logic]
    Catalogue[Curated activity templates] --> Rules
    Rules --> Candidates[Eligible template IDs and facts]
    Candidates --> App
    App -->|Validated personalisation request| Backend[FastAPI backend in Docker]
    Backend --> Provider[Hosted open-weight model API]
    Provider --> Backend
    Backend -->|Validated response or curated fallback| App
```

The local backend now implements this boundary with a deterministic fake provider and optional Groq adapter. Android sends only participant interest tags and facts for its selected eligible templates. The provider chooses approved wording keys and supported interest focuses; free-form activity prose/steps are excluded. See [the implemented API contract](docs/PERSONALISATION_API.md) and the current labelled diagram in README. A later component view can show screen/ViewModel, repository, matching logic, and provider adapter boundaries.

Planned screens: session list; session setup; participant preferences; handover; suggested plans; private selection; mutual reveal; saved-plan detail. Reuse UI components within this fresh application as appropriate.

## Implementation sequence after wireframing

The next development chat should begin implementation, using the existing wireframes as the initial design baseline. They are design drafts, not proof of working software or completed user evaluation. Record adjustments during implementation instead of restarting the concept or wireframing exercise.

### 1. Define the data and initial catalogue

- Define sessions, the two participant profiles, stable activity/template IDs, a prepared candidate round, each participant's selection set, saved plan content, checklist items and completion status.
- Define the round's current stage/participant so recreation and reopening preserve progress without exposing earlier private choices.
- Specify numeric duration and total-cost estimates, currency handling, setting, intensity and category exclusions. Cost labels alone cannot enforce a numeric budget. Keep catalogue costs and session budget comparable without inventing currency conversions or live prices.
- Document a simple deterministic interest-ranking and tie-break rule before implementing it. Hard filtering happens first; soft preferences never relax a hard limit.
- Start the first complete flow with one representative activity, expand to three useful demonstration candidates, then grow to approximately 12-18 templates covering contrasting constraints and shortage cases.

Exit condition: concise model/catalogue documentation explains eligibility, ranking, round reset behaviour, persistence and the candidate facts the future AI adapter may not change.

### 2. Create the fresh Android foundation

- Work inside this `plan-together` folder and preserve its design/planning artifacts. Keep the university reference documents outside the eventual code repository.
- Create a native Kotlin/Compose application with Material 3, navigation, ViewModels/StateFlow, a small repository layer and Room persistence. Use one Android app module and straightforward constructor injection.
- Recheck the local SDK/JDK and current compatible stable build-tool versions. Record the actual versions and setup commands used.
- Establish the app shell, navigation, catalogue loading and local storage, then verify that the app builds and launches on an available emulator/device when possible.

Exit condition: the fresh app builds, opens an initial screen and has documented setup. If launch cannot be verified, state the exact limitation separately from build results.

### 3. Complete the curated Android flow

Implement session creation/validation, each person's preferences, named handovers, up to three eligible suggestions, both private selection turns, mutual reveal, saving, checklist progress and completion. Reuse the preference, handover and selection layouts.

Also implement the useful alternate states: no saved sessions, invalid inputs, zero/one/two eligible activities, zero selections, no mutual favourites, returning to an earlier form, starting a new round and reopening a saved plan. Keep the same candidate IDs for both participants. Editing settings/profiles regenerates candidates and clears obsolete selections; choosing again resets both selection sets for the current candidates.

Add only the essential matching and mutual-selection unit tests. Perform a brief manual walkthrough, including back navigation during the second participant's turn and saved-plan reopening after restart.

Exit condition: two people can complete and reopen a saved plan using curated content without a backend or API key; the relevant core unit tests pass. This complete flow is the first implementation milestone, not just project scaffolding.

### 4. Add the backend and AI personalisation

Implemented 21 October: small FastAPI service, validated request/response models, deterministic fake provider, configurable Groq adapter, Dockerfile and Docker Compose configuration; six focused backend cases; asynchronous Android integration, truthful labels and persistent snapshots. Docker execution and the app's demo/invalid/unavailable/unreachable paths were exercised. Actual live provider verification remains pending local credentials and account limits; see the precise record in `docs/VERIFICATION.md`.

Reject unknown template IDs and conflicting constraint facts. Preserve the session through provider timeouts, rate limits or malformed output; display curated suggestions with an accurate source label. Test failure behaviour with the fake provider rather than depending on live requests.

Exit condition: valid personalised content is usable, invalid/unavailable AI produces a working curated fallback, backend unit tests pass and local container execution has been checked. Identify any checks that remain blocked.

### 5. Verify, document and prepare the presentation

Perform the agreed brief manual walkthrough and review a few actual AI outputs together. Fix important defects, finish the run instructions and architecture diagram, and use the shared log to prepare the presentation's process/reflection narrative. Preserve the initial wireframes for comparison with the implemented flow.

Exit condition: reproducible app/backend instructions, recorded verification evidence and a presentation near 15 minutes. Do not expand into remote sessions, maps, accounts, extensive testing or a separate reflection-writing assignment.

## Process model

Use iterative and incremental development supported by a small shared Kanban board: Backlog, Doing, Review, Done. The student and assistant work together on design, implementation, verification, and documentation. Keep one main implementation task in progress. This fits the short timeline and uncertainty about the UI and AI integration. Each increment produces demonstrable behaviour and a brief review of what changed and why.

For each completed task:

1. Record the requirement and acceptance criterion addressed.
2. Implement a small change and run the relevant checks.
3. Save the code change and evidence of its result.
4. Record a real decision, difficulty, or learning point when one occurred.

Maintain DEVELOPMENT_LOG.md together as work happens. The assistant records decisions, obstacles, fixes, verification results, and lessons at each milestone; the student can add observations during normal discussion. Use this shared record to draft the presentation's process and personal-development reflection together. Keep planned work separate from completed work and ground the reflection in recorded events and observations. No separate reflection-writing assignment is needed.

## Two-week milestones

Dates are provisional and should be adjusted to actual availability. Freeze optional scope early; preserve the final presentation buffer.

| Window | Deliverable | Exit condition |
| --- | --- | --- |
| 14-16 October | Written concept, low-fidelity wireframes, architecture, catalogue/data contracts, fresh project setup | The complete user flow and its empty/error cases are defined; fresh Android app launches. |
| 17-20 October | First complete Android flow using curated plans, local matching and persistence | Two people can create a session, select plans, reveal overlap, save a plan, and reopen it; core logic tests pass. |
| 21-23 October | Docker backend and live AI integration | Core backend unit tests pass; valid AI output is displayed; unavailable/invalid provider output produces a clear curated fallback; local Docker execution verified. |
| 24-25 October | Brief manual walkthrough, example AI-output review, and focused polish | Main flow checked, example output findings recorded, and important defects resolved. |
| 26-28 October | Repository/runbook and oral presentation | Reproducible setup, key evidence ready, final PDF slides, and a rehearsed presentation near 15 minutes. |

The first implementation milestone is the smallest complete flow. Start with one representative catalogue activity, then broaden the catalogue and matching cases. The live AI provider must not be a dependency for developing the main interaction.

## Minimal testing and evaluation

Keep automated verification to a small set of unit tests covering the core app and backend behaviour required by the task:

1. Activity matching: respect time, budget, setting, intensity, and either participant's exclusions; handle too few eligible activities without inventing results. Use compact parameterised cases where useful.
2. Mutual selection: return exactly the plans chosen by both people, including the no-overlap case.
3. Backend AI validation and fallback: accept valid eligible template IDs and preserve their constraint facts; reject invalid/conflicting output and return curated content when the provider fails. Use a fake provider, so tests need no API key or network access.

Avoid automated Room integration tests, Compose UI tests, broad ViewModel coverage, and a separate contract-test suite for this version. Add another test only if a specific defect or unmet core requirement warrants it. Do not test generated data-class behaviour, getters, or library internals.

Perform one brief manual walkthrough of the full two-person flow, including handover, saved-plan reopening, no mutual selection, and unavailable AI. Note what was checked and any fixes in the shared log.

Review a few live AI examples together for relevance to both participants and compliance with the supplied constraints. Record the actual model and whether each response was live AI or curated fallback. These observations support the critical reflection; an organised user study is optional future work.

## Evidence for the assessment

| Assessment area | Planned evidence |
| --- | --- |
| Relation to task / project definition | Approved problem/users/benefits, scope, written concept, requirements and acceptance criteria. |
| Process | Wireframes, initial architecture, milestones, actual task history, changes and justified technical decisions. |
| Creativity | Shared preferences, private shortlisting and mutual reveal, concrete personalised activities. |
| Critical reflection | Test and evaluation results, trade-offs, AI failures, lessons from implementation, and feasible future improvements. |
| Presentation structure / rhetoric / visuals | Clear user story, concise diagrams, selected screenshots, 2-3 explained code extracts, and a timed rehearsal. |

Keep the university's examination files and tutor correspondence outside the code repository. Document the project in original wording. Maintain a sources list as resources are actually used, including references for architectural concepts, framework/API documentation, images, and adapted material. The tutor transcript informs interpretation of the task; use primary sources for technical/theoretical claims in the final slides.

Planned 15-minute narrative: problem/users and scope (2 min); process, wireframes and architecture (3 min); product demonstration and 2-3 core implementation extracts (5 min); testing/evaluation (3 min); reflection and future work (2 min). Adjust after rehearsal. Deliver PDF slides and put the GitHub repository link on the title slide. Follow the course recording instructions when submitting.

## Current environment and outstanding items

- Initial wireframes exist as 18 native Miro screen frames with a linked review guide. The verified board/frame references are in `design/wireframes/miro-board.json`; the local HTML gallery is `design/wireframes/index.html`.
- Miro prototype containers were unavailable for the organisation, so the board uses editable native shapes/text. Local HTML drafts and native Miro snapshots are design evidence, not Android source.
- Rechecked 19 October: Android Studio JDK 21.0.10, SDK 37 and Pixel 10 Pro AVD are available. The app builds, installs and launches. Pinned stable dependency versions, official sources and compatibility notes are in [docs/SOURCES.md](docs/SOURCES.md); actual checks are in [docs/VERIFICATION.md](docs/VERIFICATION.md).
- Docker CLI is installed, but the daemon was not running during the initial check. Container verification is pending.
- A model API key and final account limits are not yet verified. Development can proceed using the fake provider.
- The curated milestone is complete under `android/`: 15 original activities, seven passing essential logic tests and the recorded main-flow/recovery/privacy/persistence emulator walkthrough. No automated database/UI or broad ViewModel suites were added. Developer verification is not a user study; physical-device and backend evaluation remain future work.
- Live AI integration follows the curated milestone. `BUILD_CHAT_PROMPT.md` is the preserved pre-implementation handoff; this current plan and the development log supersede its historic implementation status.

## Reference documents used for planning

Local course references, retained outside this project folder:

- Oral Project Report: course DLBSEPPSD01_E, mobile-app task, pages 2-3.
- Exam Guide Oral Project Report: structure, presentation length, and evaluation table, pages 1-3.
- Software Development Live Session February: process/reflection focus, acceptable multiple screens, architecture guidance, and selective code extracts.

Technical sources consulted on 14 October 2026:

- [Android architecture recommendations](https://developer.android.com/topic/architecture/recommendations)
- [FastAPI in Docker](https://fastapi.tiangolo.com/deployment/docker/)
- [Groq rate limits](https://console.groq.com/docs/rate-limits)
- [Groq structured outputs](https://console.groq.com/docs/structured-outputs)

