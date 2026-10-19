# Initial wireframes

Prepared for review on 15 October 2026. The application is not implemented.

- `wireframes/index.html`: local gallery of 18 static HTML drafts. Open in a browser. Buttons illustrate intended actions; they do not implement session logic.
- `wireframes/manifest.json`: screen inventory and main/recovery groupings.
- `wireframes/miro-board.json`: verified board URL and deep links to the 18 native screen frames.
- `miro-state/`: latest native Miro SVG snapshots, including server-assigned widget IDs for future edits. These are Canvas Composer source documents, not standalone rendered SVG images.
- `build_wireframes.py`: generates the local HTML drafts using the Python standard library.
- `export_miro_wireframes.cjs`: renders the drafts with Playwright and exports native frame/widget layouts. Its runtime paths are specific to this workspace host.

Miro prototype containers are unavailable for this organisation. The board therefore uses editable native shapes and text. Some labels have been shortened or repositioned directly on the board to fit Miro's rendering. The native snapshots preserve those edits; regenerating HTML does not update the board.

The browser drafts use a 390 by 844 viewport with scrollable content and pinned bottom actions. Native board frames extend where necessary to display full scroll content.

See `../WIREFRAME_BRIEF.md` for the design rationale, interaction rules, requirements and recovery cases. See `../DEVELOPMENT_LOG.md` for the actual milestone record.
