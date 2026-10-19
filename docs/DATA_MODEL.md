# Curated milestone data and matching contract

19 October 2026. Implements R1–R4 and R6–R8; backend personalisation follows later.

## Stored session aggregate

`Session` has a UUID, creation timestamp, editable setup draft, two profiles (stable person indices 0 and 1), stage, candidate snapshots, two separate sets of selected template IDs, and an optional saved plan. Each profile stores its name, interest tags, intensity ceiling and excluded categories. Names must be nonblank and distinct (case insensitive); identity is the person index, never the name. Form drafts, including temporarily invalid input, are stored so leaving/restarting does not erase edits.

One Room row stores the session ID, timestamp and a versioned JSON aggregate. Each change replaces that row atomically. A mutex serializes read/modify/write changes; a failed write leaves the last committed state visible with an error and a retry path. This deliberately small aggregate avoids multi-table transaction machinery for two people and three candidates. JSON format version and Room schema are explicit; future schema changes require migration, never destructive fallback.

Stages: setup → preferences 1 → preferences handover → preferences 2 → explore → choices handover 1 → choices 1 → choices handover 2 → choices 2 → reveal → saved. The UI has only Sessions and a session route in Navigation Compose. Individual turns are persisted stages, not back-stack destinations. Back during a private turn returns to that person's neutral handover. Backgrounding, rotation and reopening also gate private choices behind that handover; neither can reopen the preceding person's screen. This is shared-device UI privacy, not database security.

## Catalogue and currency

Templates have stable IDs, original title/description/steps, interest tags, exclusion category tags, one primary category for variety, indoor/outdoor/either setting, ordered intensity, numeric minutes and estimated **total** cost for two. All templates are EUR estimates, stored as nonnegative integer cents. EUR is visibly fixed in setup. No conversions or live price claims. Zero-cost activities assume existing materials/devices; each description states prerequisites. Estimates exclude travel and optional spending; paid templates tell users to confirm materials fit the stated estimate before starting. User budget accepts up to two decimal places, including zero, with a decimal point or comma. No floating-point money calculations.

The catalogue grew from Photography walk to three demonstration activities (adding Observation challenge and Sketch walk), then to 15 original general templates after the complete path built. Candidate snapshots include full template facts, steps, relevance wording and the source `Curated plan`. Saved plans copy the chosen snapshot, participant names, checklist step IDs (`template-id:step-index`), checked IDs and completion flag. Reopening never regenerates plan content.

## Eligibility and ranking

Hard constraints are inclusive: template minutes ≤ available minutes; total EUR cents ≤ budget cents; compatible setting (either is compatible with indoor/outdoor); intensity ≤ both ceilings; template categories intersect neither exclusion set. Invalid setup produces no matching request. Interests never relax these constraints.

Deduplicate eligible templates by stable ID. Select up to three greedily, comparing these keys in order:

1. Number of participants with at least one matching interest, descending (both before one before neither).
2. Has a primary category not already selected, descending (variety within that relevance tier).
3. Total matching interest tags across both people, descending.
4. Stable template ID, ascending.

This is a deterministic presentation order, not a prediction of enjoyment. Relevance text lists actual intersecting tags per named participant; if there are none it says so explicitly. Return the eligible count as well as up to three snapshots: show a shortage notice for one/two and recovery actions for zero. Never pad the result.

## Choices, editing and completion

Both people choose from identical candidate IDs/facts. Multiple and zero choices are allowed; finishing zero requires confirmation. Mutual favourites are exactly `firstSelections intersect secondSelections`, displayed in candidate order. Saving requires an ID in that intersection. Several overlaps require the pair to pick which plan to save.

Choosing again clears both choice sets, preserves candidates and starts the first person's handover. Editing after candidates exist requires a reset explanation/confirmation first, clears candidates and both choice sets, and preserves both profiles and setup draft. Users can edit settings or either profile independently and regenerate; they need not re-enter the other person's preferences. Saved sessions are immutable in their setup/content; checklist and completion remain editable. Start another session for a new saved plan.

Mark completed checks all steps; unchecking a step reopens the plan. Checklist state and completion are saved after each action. No network permission, backend, API key or AI fallback claim is needed in this milestone.
