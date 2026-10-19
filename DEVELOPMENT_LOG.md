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

## Entry template

- Date and task:
- Requirement addressed:
- What was actually done:
- Evidence (commit, screenshot, test report, or observation):
- Decision and reason:
- Difficulty or change to the original plan:
- Shared observations and lessons for the presentation:
- Next action:
