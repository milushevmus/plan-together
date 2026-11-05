# Bounded personalisation v1

21 October 2026. Android remains the eligibility authority. This local, stateless API
personalises the already selected zero-to-three curated snapshots; it cannot add,
remove, reorder or replace activities. Zero candidates bypass the service.

`POST /v1/personalise`, JSON, with `version: 1`, `participants` (exactly two objects
containing only `interests`), and `candidates` (one to three objects containing
`id`, `minutes`, `costCents`, `currency`, `setting`, `intensity`, `interests`,
`categories`). Enum values use the Android enum names. IDs must be distinct.
No names, session IDs, private choices, saved plans or checklist content is sent.
Settings/intensity ceilings/exclusions are unnecessary after Android filtering.

Example candidate: `{"id":"photo-walk","minutes":45,"costCents":0,
"currency":"EUR","setting":"OUTDOORS","intensity":"LIGHT",
"interests":["PHOTOGRAPHY","OUTDOORS"],"categories":["WALKING"]}`.

The provider returns **only** `{"choices":[{"id":"photo-walk",
"framing":"SHARED_MOMENT","focus":["PHOTOGRAPHY","OUTDOORS"]}]}`.
There must be exactly one choice per supplied ID, in the supplied order. `focus`
has exactly two entries: each must be a tag in that participant's intersection
with the candidate tags, or null only when that intersection is empty.

Approved framing keys and their exact Android text:

| Key | Displayed text |
| --- | --- |
| SHARED_MOMENT | Make room for a shared moment. |
| SMALL_DISCOVERY | Enjoy a small discovery together. |
| TIME_TOGETHER | A little time for the two of you. |

These are presentation choices, never new activity instructions. Android renders
the chosen framing and a verified focus sentence per participant, using local
names. Original title, description, steps, all constraints and the existing full
relevance explanation stay authoritative. Free-form generated prose is deliberately
unsupported: validating echoed numbers cannot establish that prose is safe.
Unknown fields (including facts, prose or steps in provider output) invalidate
the whole result. Both backend and Android validate IDs and focus membership.

Response: `version`, `source` (`DEMO`, `LIVE_AI`, `CURATED_FALLBACK`), nullable
`model`, nullable `reason`, and `choices`. Success has choices and no reason;
fallback has an empty choices array, null model and a reason from `timeout`,
`rate_limit`, `provider_unavailable`, `invalid_output`. Android keeps its complete
curated snapshots on fallback. Invalid requests receive 422 with no echoed input.
Transport failure is handled locally as curated fallback.

Demo is deterministic and explicitly labelled **Demo personalisation · fake
provider**. Live output is labelled **Live AI · Groq (model)** only after a real
successful provider call. Failure is **Curated fallback** with a concise notice.
The server, not provider output, sets provenance. No participant input or provider
exception body is logged. `GET /health` reports readiness, not live credentials.

The provider has one bounded attempt (default 4 s); Android has an 8 s overall
deadline and bounded socket timeouts. Cancellation closes the connection.
Curated candidates are persisted first. Personalisation runs outside repository
locks. A fresh UUID identifies each prepared round; a response applies only to
that token while still in Explore with unchanged input/candidates and no choices.
Entering private choices or editing cancels pending work and invalidates its token.
Leaving/restarting never regenerates saved or existing rounds; interrupted work
remains curated. A pending Explore round can continue immediately with curated
content, freezing it before either private turn.
