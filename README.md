# Plan Together

A fresh native Android application for two friends or partners choosing an activity on one shared phone. Built for the IU Software Development course (DLBSEPPSD01_E).

The pair sets shared limits, enters individual preferences, explores eligible activities, chooses privately, and reveals mutual favourites. A chosen plan can be saved with a checklist.

## Current status

The concept, development plan and initial wireframes are documented. Android and backend implementation have not started. There is no runnable application, build command or application test result yet.

The first implementation milestone is the complete curated Android flow with local persistence and essential matching/intersection unit tests. Backend and AI personalisation follow that milestone.

## Project materials

- [Development plan](DEVELOPMENT_PLAN.md): scope, requirements R1–R11, architecture, milestones and minimal verification.
- [Development log](DEVELOPMENT_LOG.md): actual progress, decisions and verification evidence.
- [Wireframe brief](WIREFRAME_BRIEF.md): interaction and recovery rules.
- [Design artifacts](design/README.md): static HTML drafts and the existing Miro board references. Open `design/wireframes/index.html` locally to browse the drafts.

Planned implementation folders are `android/`, `backend/` and `docs/`. The selected Android stack is Kotlin, Jetpack Compose, Material 3, Navigation Compose, ViewModels/StateFlow and Room; the later backend uses Python FastAPI and Docker Compose.

The Git repository is rooted in `plan-together/`. Sibling university examination files and unrelated project branding remain outside it. Credentials, local SDK paths, IDE files and build outputs are ignored.
