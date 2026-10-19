# Build Plan Together: implementation handoff

Copy the prompt below into a new development chat opened in this project directory. Prepared on 15 October 2026. Verify the actual files and environment when work begins.

---

I want you to start building **Plan Together**, a fresh Android application for my IU Software Development course. We have already selected the concept, reviewed the course requirements, prepared the development plan and created initial wireframes. The tutor's approval of the concept was reported in our previous discussion. The immediate task is implementation.

Read the project context below and the existing files, then begin actual development. Do not stop after proposing another plan, creating documentation or scaffolding an empty app. Work incrementally toward a complete working flow with curated activities. The backend and live AI are the following milestone.

## 1. Workspace and existing materials

The workspace root is:

`/Users/mm/Library/Mobile Documents/com~apple~CloudDocs/IU/Semester7/Project Software Development`

The project folder is:

`/Users/mm/Library/Mobile Documents/com~apple~CloudDocs/IU/Semester7/Project Software Development/plan-together`

Inspect applicable AGENTS.md instructions and the current file tree first. Preserve existing planning and design files, and any implementation that may have appeared since this handoff was written. Keep the eventual code repository rooted inside `plan-together`, so the sibling university materials remain outside it. Check existing Git state before creating or changing repository structure.

Read these local project files before coding, in this order:

1. `plan-together/DEVELOPMENT_PLAN.md` — authoritative scope, R1-R11 acceptance criteria, architecture, implementation sequence, milestones and deliberately minimal testing plan.
2. `plan-together/DEVELOPMENT_LOG.md` — what has actually happened, including earlier decisions and limitations.
3. `plan-together/WIREFRAME_BRIEF.md` — user flow, screen families, interaction rules and recovery states.
4. `plan-together/design/README.md` — how to use the design artifacts.
5. `plan-together/design/wireframes/manifest.json` and `miro-board.json` — local screen inventory and verified Miro frame references.
6. Relevant local HTML drafts in `plan-together/design/wireframes/`; `index.html` is the gallery. Native board snapshots are in `plan-together/design/miro-state/`.

All paths above are relative to the workspace root unless they are absolute. The initial wireframes are on this existing Miro board:

https://miro.com/app/board/uXjVEaWERp4=/

Reuse the existing board if design inspection is helpful. Do not create another board. The 18 native screen frames illustrate eight reusable screen families and their participant/alternate states. They do not require 18 different screen implementations. Prototype containers were unavailable for this Miro organisation, so the board uses editable native shapes and text. Local HTML is static design reference, not the Android codebase; some labels were subsequently adjusted directly on the board. Longer native frames show full scroll content.

Previous chats, if additional context is genuinely needed:

- Concept and assessment discussion: `codex://threads/01a0f10a-24f9-71a0-acb1-f63d9b25ea70`, titled **Assess and adapt prior project**.
- Wireframing and this implementation handoff: `codex://threads/01a13a6e-876a-7883-ba23-c375fa2401cd`.

The local files should be sufficient to begin. Use the latest direct user instructions and current development plan when older chat suggestions differ.

## 2. Course context and current status

This is the mobile-app task for course DLBSEPPSD01_E, assessed through an oral project presentation. The tutor rejected reuse of my previously submitted application. Build this application afresh; do not copy the earlier journal app or unrelated Housemates project. `Feature graphic.png` in the workspace belongs to Housemates and is not Plan Together branding.

Relevant course materials are in the workspace root:

- `Oral Project Report.pdf`, especially PDF pages 2-3: Android task, written concept, wireframes, architecture, justified development process, core tests, code documentation, backend/Docker Compose and GitHub evidence.
- `Exam Guide Oral Project Report.pdf`: oral presentation requirements and evaluation rubric.
- `Software Development Live Session February.txt`: tutor guidance on low-fidelity wireframes, process/reflection, architecture and selective code extracts.
- `General Citation Guidelines Exam Guide.pdf` and `Plagiarism Avoidance Guidelines.pdf`: attribution and academic presentation guidance.
- `Exam Guide Online Presentation EN Nov 13 2025.pdf` and `Exam Guide Template.pptx`: later presentation preparation.

Apply the relevant available PDF/presentation skills if you need to inspect those artifacts. The research-essay and written-project-report guides describe different assessment formats; do not import their length requirements or scoring schemes into this oral project.

The final presentation target is about 15 minutes, with PDF slides and the GitHub repository link on the title slide. Keep the original university examination files and tutor correspondence local, outside the code repository and external design boards. Maintain an original project narrative and record actual technical sources as they are used.

Our provisional target was approximately two weeks, around 28 October 2026. This is a planning target, not a confirmed university deadline. No fixed weekly availability was provided. Use the current date when discussing remaining time and preserve a presentation/rehearsal buffer.

At handoff time:

- Concept, scope, acceptance criteria, initial architecture and wireframes are documented.
- Android and backend application implementation has not started.
- No Android build, application unit test or real user evaluation has been completed.
- Local HTML drafts were rendered and their layout inspected. This is design verification, not application testing.
- The wireframes are the initial implementation baseline. Do not claim a completed usability study or approval of every interaction detail. Record sensible refinements as we build.

## 3. Product and first-version scope

Plan Together helps two friends or partners find a small activity they both want to do within shared limits. Two people use **one Android phone**, passing it between them for preferences and private choices.

The first version includes:

- Session setup: available minutes, maximum **total budget for both people**, explicit currency and indoor/outdoor/either preference.
- Two profiles: display name, interests, maximum activity intensity and excluded activity categories.
- A curated catalogue of approximately 12-18 general activity templates.
- Up to three distinct eligible suggestions, with a description, steps, estimated duration/cost and an honest explanation of relevance to both participants.
- Private sequential choices with named handover screens.
- A reveal of mutual favourites, meaning exactly the intersection of both selection sets.
- Saving one plan, reopening its content/checklist, updating checklist progress and marking completion.
- Later, bounded AI personalisation through a small backend, with reliable curated fallback.

Remote invitations, accounts, synchronised devices, maps, live venue data, booking, weather integration, larger groups and learning preferences over time are future work. Keep the implementation focused on the agreed version.

## 4. First implementation milestone

Build a complete working Android flow using curated activities and local persistence:

Sessions → session setup → Person 1 preferences → handover → Person 2 preferences → explore plans together → handover to Person 1 → private choices → handover to Person 2 → private choices → mutual reveal → save a plan → checklist/completion → reopen from Sessions.

Include useful empty/error states and the essential unit tests described below. The milestone is complete when the app can perform that workflow and reopen the saved plan without a backend, network request or API key. Scaffolding and isolated screens are intermediate steps.

Start with one representative activity to establish the complete flow, then expand to three demonstration candidates and finally the planned catalogue size. Keep a buildable app throughout. Do not postpone persistence or matching until after AI integration.

## 5. Data and matching decisions

Before implementing matching, document concise models and rules in a project document, such as `docs/DATA_MODEL.md`, and update the development plan if a real decision changes it. Avoid a large specification exercise.

The model needs to represent:

- Session ID, validated shared settings, two distinct participant profiles and current progress/turn.
- Stable template IDs, interest/category tags, setting, intensity, estimated duration, comparable total-cost estimates and curated steps.
- A prepared candidate round shared by both participants, their separate selection sets and the round stage.
- A saved snapshot of the chosen plan, content-source label, checklist item IDs/states and completion status.

Use numeric duration and cost facts sufficient to enforce time and budget. A free/cheap/paid label alone cannot enforce a numeric spending limit. Keep budget and catalogue cost estimates in compatible units and currencies. Define a simple explicit currency policy; do not invent exchange rates, live prices or venue facts. Avoid floating-point money calculations when a simple integer/decimal representation is appropriate.

Apply hard constraints first:

- Duration fits the available minutes.
- Estimated total cost fits the budget for two people.
- Setting is compatible.
- Intensity is within both participants' limits.
- Neither person's excluded categories are present.

Only eligible templates may become suggestions. Soft interests affect ranking and explanations, never eligibility overrides. Choose and document a small deterministic ranking/tie-break rule that favours shared interests and useful variety; keep it understandable and covered by the essential matching tests. This is a routine implementation decision you can make and explain without another broad planning round. Do not present ranking as an objective enjoyment score or claim an interest match that the data does not support.

Return three distinct templates when at least three are eligible. If only one or two fit, show those and explain the shortage. If none fit, preserve inputs and offer changes. Never fabricate an eligible activity to fill the list.

## 6. Navigation, privacy and state

- Reuse one preferences layout, one handover layout and one private-selection layout with explicit participant state.
- Show the intended participant's name and the next task at handover. Earlier selections must not appear there.
- During Person 2's turn, neither toolbar/system back navigation nor recreation/resuming may expose Person 1's selection screen. Return to a neutral handover or the current turn as appropriate.
- This is UI privacy on a shared device, not secure isolation from someone who can inspect the device or database.
- Both people choose from the same stable candidate IDs and facts throughout a round.
- Allow multiple selections and the zero-selection case. Make finishing with no selections clear, including the confirmation described in the wireframe brief.
- Compute overlap as set intersection. If several plans overlap, the pair chooses which one to save; the app does not choose for them.
- No overlap offers another round or preference changes.
- Choosing again resets both selection sets for the current candidate set and begins Person 1's turn.
- Editing settings/profiles for a new round regenerates candidates and clears obsolete selections. Explain the reset before changing an in-progress round; preserve the editable input and the other participant's profile.
- Persist the chosen plan content and checklist so reopening does not depend on regenerating AI content. Preserve session inputs/progress through normal recreation and restart as specified in R1-R8.
- Use clear labels, accessible Material controls, visible selected states and useful validation. Keep one clear primary action per step. The wireframes guide hierarchy and behaviour; implement idiomatic Android scrolling, keyboard/inset handling and back navigation.

## 7. Technology and repository structure

Use the stack already selected in the development plan:

- Native Android with Kotlin, Jetpack Compose, Material 3 and Navigation Compose.
- ViewModels, Coroutines/StateFlow, a small repository boundary and Room for local persistence.
- One Android app module with clear packages and straightforward constructor injection. Add abstractions or frameworks only for a demonstrated need.
- Later, Python FastAPI, validated request/response models, a provider adapter, Dockerfile and Docker Compose.

A reasonable folder layout is `android/`, `backend/` and `docs/` under `plan-together`, preserving the existing root planning files and `design/`. Adapt to the actual workspace if needed. The web-like HTML drafts are references for rebuilding the interfaces in Compose; they are not a reason to use WebView or change platforms.

Recheck the environment. Android Studio, SDK directories including Android 36, and Android Studio's JDK 21 were observed during initial planning. Docker CLI existed, but the daemon was stopped at that time. Do not assume those historical observations describe the current state.

Verify current compatible stable Kotlin/Compose/Android Gradle Plugin/Gradle/JDK versions using official primary documentation. Do not blindly select preview dependencies or hard-code an obsolete version from chat history. Use a reproducible Gradle setup, appropriate ignores and documented commands. Use an available emulator/device when possible; distinguish building an APK from actually launching and walking through it.

## 8. Deliberately minimal verification

I explicitly asked for only the necessary tests. Preserve that choice.

For the curated Android milestone, write a small number of meaningful unit tests for:

1. Activity matching: hard constraints, relevant boundaries, distinct results and insufficient eligible templates; include the documented deterministic ranking/tie-break where useful.
2. Mutual selections: exact intersection, including empty selections and no overlap.

For the later backend milestone, add a small group of unit tests for valid AI output, unknown/conflicting template facts, malformed output and provider failure/fallback. Use a deterministic fake provider, with no credentials or network dependency.

Do not add automated Room integration tests, Compose UI tests, broad ViewModel coverage, a separate contract-test suite, tests of generated data classes/getters or library internals. Add another test only if an actual defect or unmet core requirement justifies it. Do not turn this project into a testing-framework exercise.

Run the relevant unit tests and build checks. Perform one brief manual walkthrough of the main flow, including the second person's back navigation, no eligible plans, fewer than three suggestions, no overlap and saved-plan reopening. Later include unavailable AI and a few actual live examples. Record the commands, actual results, defects and fixes. If a check cannot run, identify the exact limitation; do not call it passed.

## 9. Backend and AI milestone after the curated flow

Keep AI out of the critical path for building the Android interaction. After the curated milestone works, the planned next steps are:

1. Define a small validated personalisation contract using the already eligible template IDs and facts.
2. Build the FastAPI service and deterministic fake provider.
3. Add the essential validation/fallback unit tests, Dockerfile and Docker Compose setup.
4. Integrate the app with the service and verify the emulator/device-to-local-backend configuration rather than assuming every environment uses the same localhost address.
5. Connect Groq through backend environment variables when credentials, an available model and the account's actual limits have been verified. Keep the provider/model configurable.

The model may personalise wording and bounded variations. It cannot introduce unknown activity IDs, change budget/duration/setting/intensity facts, bypass exclusions or invent real venues. Validate both the response structure and its consistency with the allowed templates; fall back to curated content when output conflicts. Do not assume schema-valid JSON is automatically factually valid.

Timeout, rate-limit and invalid-output paths must preserve the session and provide usable curated suggestions with an accurate source label. Provider keys stay on the backend, outside the APK and repository. Do not log secrets or full participant inputs. The initial backend does not need accounts, a persistent database, a complex agent framework or public cloud deployment. Start with local Docker execution.

## 10. Working style and documentation

Work with me as a collaborator, and keep the implementation manageable. Use the existing iterative approach and a lightweight task board: Backlog, Doing, Review, Done. Keep one main implementation task in progress. Use a simple local tracker if needed; a new external project-management service is unnecessary.

Make routine implementation decisions, explain their reasons briefly and keep progressing. Ask for clarification only when missing information materially affects the product or you encounter a real blocker. Do not repeatedly ask me to approve normal scaffolding, file edits, sensible dependency choices or every implementation step.

Do not restart brainstorming, replace the approved product concept, create another wireframe board or expand into future features. Do not stop after a plan or an empty project when the curated milestone can be advanced. Check existing work before making changes and preserve user edits.

Maintain `DEVELOPMENT_LOG.md` together with me at meaningful milestones. Record the requirement addressed, what actually changed, why, genuine difficulties, verification evidence, fixes and lessons. Separate planned work from completed work. Do not fabricate personal experiences, feedback, test success or progress.

We will later draft the process and personal-learning reflection together from those real records and our discussions. Do not assign me a separate task to write personal reflection notes. I can add observations during normal collaboration.

Keep source comments and documentation useful for explaining the app. Maintain a concise README with setup/build/test/run instructions, the data/ranking decisions and an architecture diagram showing the Android app, local persistence/matching and later backend/provider responsibilities. Capture actual technical sources as used. We will assemble slides, publication evidence and the final presentation after the product milestones.

## 11. First actions and handoff expectations

Start by checking the files and environment, then give a brief update about the first implementation increment. Document the concise data/catalogue contract, set up the fresh Android project, and build toward the full curated flow. Use the available tools and applicable skills to do the work, not merely describe how I could do it.

Keep the app buildable while adding matching, navigation and persistence. Run the essential checks as they become relevant and update our log at meaningful points. If environment/network/device limitations block a check, record the exact failure and continue other useful work where possible.

At the end of a development turn, report what is actually working, what was checked and any real remaining limitation. Link relevant local files and give the next concrete action. Do not claim the complete milestone merely because screens exist or the build command was started.

**Begin implementing Plan Together now. The first target is the complete curated Android flow with local persistence and the essential matching/intersection unit tests.**
