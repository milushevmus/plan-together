# Plan Together: initial wireframe brief

Prepared: 14 October 2026.
Updated: 15 October 2026.
Status: initial wireframes prepared in Miro for review; Android implementation has not started.

## Basis

Reviewed the previous chat, **Assess and adapt prior project** (`codex://threads/01a0f10a-24f9-71a0-acb1-f63d9b25ea70`), the current development plan and log, the mobile-app task, the oral assessment rubric, the online-presentation guide, the tutor live-session transcript, the citation and plagiarism guidance, and the slide template. Checked the written-project-report and research-essay guides for relevance: their separate assessment formats do not determine this oral presentation's structure or length.

The prior chat records the tutor's rejection of reusing the earlier app, the student's selection of Plan Together, reported tutor approval, a provisional two-week target, and the later request to keep only essential unit tests and maintain reflection evidence together. The current development plan incorporates those latest decisions and takes precedence over earlier, broader suggestions in the chat.

The existing `Feature graphic.png` depicts the unrelated Housemates cat-introduction app. It is not a Plan Together logo or design reference. Begin with simple grayscale screens and original product wording.

Relevant local reference locations:

- `Oral Project Report.pdf`, PDF pages 2-3: mobile-app concept, interface wireframes, architecture, justified process, core tests, code documentation, backend/Docker Compose, and repository evidence.
- `Exam Guide Oral Project Report.pdf`, PDF pages 1-3: process and intermediate products, critical reflection, 15-minute presentation, PDF slides, and assessment weights.
- `Software Development Live Session February.txt`: low-fidelity wireframes are sufficient; explain the flow, decisions and development process. The transcript supports interpreting the task, rather than serving as a theoretical source in the final slides.
- `General Citation Guidelines Exam Guide.pdf`, PDF pages 4-6 and 15-16: slide-level attribution, suitable sources, AI-use distinctions and figure origins.
- `Exam Guide Online Presentation EN Nov 13 2025.pdf` and `Exam Guide Template.pptx`: later presentation preparation. This review does not verify whether the recording platform's current instructions have changed.

## Product scope carried into the design

Two friends or partners share one Android phone. They create a session, enter their individual preferences, explore up to three eligible plans, choose independently, reveal mutual favourites and save one activity with a checklist. Keep accounts, invitations, maps, live venues, booking and remote synchronisation in future work.

Time, total budget for both people, currency, setting, intensity limits and either person's excluded categories are hard constraints. AI personalises eligible catalogue activities. It cannot expand eligibility. Time and cost remain clearly labelled estimates.

## Main journey

```mermaid
flowchart TD
    Home[Sessions and saved plans] --> Setup[Session setup]
    Setup --> ProfileA[Person 1 preferences]
    ProfileA --> PassPrefs[Hand phone to Person 2]
    PassPrefs --> ProfileB[Person 2 preferences]
    ProfileB --> Plans[Explore eligible plans together]
    Plans --> PassA[Hand phone to Person 1 for private choices]
    PassA --> VoteA[Person 1 selects plans and finishes]
    VoteA --> PassB[Hand phone to Person 2 for private choices]
    PassB --> VoteB[Person 2 selects plans and finishes]
    VoteB --> Reveal[Reveal mutual favourites together]
    Reveal --> Saved[Choose and save one plan]
    Saved --> Complete[Update checklist and mark complete]
    Home --> Saved
    Plans -->|None eligible| Adjust[Edit settings or preferences]
    Adjust --> Plans
    Reveal -->|No mutual favourites| Retry[Choose again or adjust preferences]
    Retry --> PassA
    Retry --> Adjust
```

Handovers are one reusable screen with a named recipient and purpose. Preferences and private selection are also reusable screen layouts with separate participant state. Loading and recovery views are states of these screens, rather than extra application features.

## Screen inventory

| Screen | Visible content and primary action | Requirement |
| --- | --- | --- |
| 01 Sessions | Short product explanation, active sessions, saved/completed plans; **New session**. Empty view explains how two people share the phone. | R1, R8, R10 |
| 02 Session setup | Available minutes, total budget for two, currency, indoor/outdoor/either; **Continue**. Inline validation for invalid numbers. | R1, R3 |
| 03 Your preferences | Display name, interest chips, maximum intensity, excluded category chips; **Save preferences**. Reuse for each participant. | R2, R3 |
| 04 Handover | Recipient's name, next task, neutral illustration placeholder; **I'm ready**. Display no earlier choices. | R6 |
| 05 Suggested plans | Session summary; up to three distinct cards with estimated time/cost, setting, short description and relevance to both people; **Start private choices**. Plan details expand to show steps. | R3, R4, R5 |
| 06 Private selection | Current participant's name, the same candidate plans, independent select controls, selected count; **Finish my choices**. Reuse for participant two. | R6 |
| 07 Mutual reveal | Only the plans both selected, with details and a save action. If several overlap, the pair chooses one together. | R7 |
| 08 Saved plan | Saved content, estimated time/cost, checklist, persisted completion status; **Mark completed**. Reopen from Sessions. | R8 |

## Recovery and alternate states

| State | Message and available action |
| --- | --- |
| Invalid session | Explain the affected field: time must be positive; total budget cannot be negative. Retain other entered values. |
| Loading plans | Explain that eligible activities are being prepared. Keep the session intact; after provider failure, show the curated version. |
| AI unavailable or invalid output | **Personalisation unavailable. Showing curated plans.** Continue with eligible catalogue activities and an accurate source label. |
| One or two eligible plans | Show the actual count and explain that only those activities meet the settings. Continue normally. |
| No eligible plans | **No activities fit these settings.** Offer **Edit session** and **Edit preferences**. Preserve inputs and exclusions. |
| Nothing selected by a participant | Allow finishing with zero choices after a clear confirmation. This can result in no mutual favourites. |
| No mutual favourites | **No shared favourites this time.** Offer **Choose again** with the same plans, or **Adjust preferences**. Never choose an activity for the pair. |
| Plan saved or completed | Provide visible saved/completed status and a route back to Sessions. Checklist state survives restart. |

## Interaction decisions for review

1. Use explicit participant names and task labels on every handover and private-selection screen. Explain once that each person chooses on their own and the app reveals the overlap afterwards.
2. After Person 1 finishes, remove their choices from the visible navigation path. Back navigation during Person 2's turn returns to a neutral handover or the current turn; it must not expose Person 1's selection screen. This is privacy within the UI, not device security.
3. Keep plan IDs and candidate facts stable across both selection turns. Otherwise the intersection of choices would be ambiguous.
4. Editing hard constraints or profiles after plans are prepared creates a fresh candidate set and clears both selection sets, with an explanation before changing an in-progress round. Returning to an earlier form preserves its values and the other participant's profile.
5. **Choose again** resets both selection sets for the current candidate set and starts Person 1's turn. **Adjust preferences** preserves editable profile/session input, then starts a fresh round after regeneration.
6. Store the chosen plan's displayed content and checklist so reopening does not depend on the AI provider. Always label catalogue estimates and the actual content source accurately.
7. Begin with simple top app bars, labelled fields/chips, clear selection controls and one primary action per step. Avoid swipe-only interaction, colour-only meaning and unnecessary navigation tabs. Plan the eventual Compose UI around Material components.

## Illustrative walkthrough

Use fictional display names Alex and Sam, 60 available minutes, a total budget of 0 with an explicit currency label, an outdoor preference and light activity intensity. Alex likes photography and creativity; Sam likes outdoors and games. Example catalogue plans could be a photography walk, an observation challenge and a sketch walk. Their durations, steps and relevance text are design examples until the catalogue is defined.

Alex selects the photography walk and observation challenge. Sam selects the photography walk and sketch walk. The reveal shows only the photography walk. They save it, check off steps and later reopen the saved plan. A second walkthrough covers no overlap and curated fallback.

## Assessment and evidence

Preserve the initial design and record subsequent changes with their reasons. The presentation can explain how the handover, private choices and mutual reveal support the original problem, then compare the design with the implemented flow. Keep requirement IDs beside design notes to connect choices with acceptance criteria.

Retain the existing minimal test scope: matching constraints, mutual-selection intersection and backend AI validation/fallback. Wireframing adds no automated test suite. Use a short manual walkthrough to assess whether the two-person flow and recovery actions are understandable.

## Miro preparation

No existing board named Plan Together was returned by the connected Miro board search on 14 October 2026. The user subsequently confirmed creation of a new board. The initial wireframes are now on that board; its verified URL and frame links are recorded in `design/wireframes/miro-board.json`.

Created 18 editable native screen frames covering the eight screen families, participant variants, and recovery states, plus a linked review guide and row headings. Miro reported that prototype containers are unavailable for this organisation, so the import uses native shapes and text. The local HTML drafts remain available for reviewing a fixed phone viewport with scrolling and pinned actions; longer native frames show complete scroll content.

Checked the local drafts in headless Chrome and adjusted imported labels and positions after inspecting Miro's returned geometry. This is design/layout verification, not Android functionality testing or a user evaluation. Final interaction approval remains pending the student's review.

University examination PDFs and tutor correspondence remain local and were not uploaded to the board.
