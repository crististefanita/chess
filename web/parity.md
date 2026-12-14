# APK–Web parity · Chess Lab

## Overview

Open **Play in browser** from the main README for the home screen. Direct routes open their own screens. Both apps keep progress locally. [Play and download](../README.md#game)

## Contracts and checks

Compare the same position, actions and expected outcome before pairing rendered captures. [Web selectors and profiles](verification.md) · [Android sanity](../docs/testing/android/sanity.md#android-sanity)

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":20,"padding":8}}}%%
flowchart LR
    accTitle: Compare APK and Web with one case
    accDescr: The shared case fixes the expected state. Android and Web supply their own rendered observations.
    Case["Fixture"] -->|input| APK["APK"]
    Case -->|input| Web["Web"]
    APK -->|observed| Pair["Evidence"]
    Web -->|observed| Pair
```

<details>
<summary><strong>Legend — common state and platform proof</strong></summary>

- The component case covers the outcome, stale commands, write failures and upgrade cases.
- Pair captures by position, orientation, cursor, locale and text scale. Retain the APK and served runtime identities.

</details>

<details>
<summary><strong>References — fixtures and receipts</strong></summary>

- [Shared board and replay](../docs/board/README.md#source-sized-replay) · [Open rendered evidence](../docs/feedback/web-parity.md)

</details>

| Feature | Shared contract | Evidence |
|---|---|---|
| Main menu | **Chess Lab** opens with **Games**, **Study**, **Profile** in order. | RO/EN labels, groups and mocked history and storage. [Menu checks](verification.md#opening-the-web-menu) |
| Pieces and colors | Matches and Game Review share the `ChessPieceArtwork` Staunton outlines and `BoardView` colors. | Rendering component and one Web move. [Piece checks](games.md#main-menu-and-pieces) |
| Local match | Both sides use the shared engine. Reload restores the saved checkpoint. | Castling, en passant, promotion, stalemate and draws. Verify resume with one more move. [Local match](games.md#local-match-and-fresh-analysis) |
| AI match | White, Black or Random. Native Basic, Advanced or Hard, or Stockfish Lite. Manual control can play both sides. | Save/resume, book precedence, Java legality and failure handling. Native Elo has its own measurement. [AI setup](games.md#ai-match) · [Stockfish contract](stockfish.md#ownership) |
| Named match seats | A new opponent draws an unused name independently of level. Legacy saves use the level fallback. | `MatchSeatParityTest`, mocked EN/RO bounds and worker identity through flip and history. Compact and wide rendered fit still needs paired receipts. [Seat contract](games.md#ai-match) |
| Captured pieces | `MatchCaptures` uses the displayed ply and orientation. Both adapters share the 48-unit silhouette, palette, outline and 82% caption scale. | Plies 13–16, flip and reload in JVM, mock DOM and worker. Retain the assertions and separate APK and served-Web captures for visual fit. [Capture evidence](verification.md#analysis-in-the-ai-game) |
| Analysis in an AI match | The slot saves the option that enables the left rail and history lightbulb from the starting position. | Same ply in JVM and worker. RO/EN proof covers the usable square, visible controls, replay from 1/2 and reopening at 2/2. [Paired fixture](verification.md#native-source-sized-replay-sanity) |
| Board orientation | Flip persists in an active slot. An archive preview uses temporary orientation. | Position and cursor through flip, orientation after reopen. [Checks](verification.md#board-orientation-in-a-game) |
| Source-sized replay | Calculated and Mating lines keep the source square through steps and branches. | Components and MCP check three profiles, fixed controls and no overlap. Android rendering has its own receipt. [Replay contract](../docs/board/README.md#source-sized-replay) |
| Web board size | Analysis board sets one adaptive limit for Puzzles, matches and Openings. | Compare square, rail and controls at equal viewport and text scale, including history and replay. [Geometry profiles](verification.md#shared-board-geometry) |
| History and continuation | Continuation preserves the selected prefix and protects the archived match. | Verify active-slot replacement and a separate match from the archive on both adapters. [Storage checks](verification.md#saved-games-archive-and-continuation) |
| Saved and finished matches | Ten entries each. ID and checkpoint bind analysis and resume state. Eviction removes the entry's data. | Recover both lists and checkpoints after an update. [List and archive checks](verification.md#saved-games-archive-and-continuation) |
| Game Review | Board, graph and move list share the selected ply. The title aligns with Back. | Header at 130% text, graph value, selected row and focus after **Why?**. Record actual NVDA speech in EN/RO separately. [Accessibility probe](game-review.md#screen-readers-in-game-review) |
| Puzzles and training | Six chapters share catalog, hints, scoring and resumption. `QuestPayoff` supplies the line and verified threat. | Recover Tactics, Tactical training and In-between move in components and the browser. [Upgrade check](study.md#explanations-and-upgrade-progress) |
| AI match menu | `MatchControls` owns draw, resignation and archive decisions. | Worker rejects stale or history commands and checks declined draws. Browser verifies analysis, confirmation and result after reload. [Options](games.md#ai-match-options) |
| Openings | `OpeningLesson` owns the lesson. Compact landscape follows the native side-panel threshold. | The component checks the breakpoint. EN/RO at 740 × 420 and text 130% checks a fixed square through Next and Previous, with no page scroll. A paired signed-APK capture remains separate. [Opening probes](study.md#study-verification) |
| Analysis board | `AnalysisEntry` binds source, ply and orientation. Back restores the source. Study keeps its own bookmark. | JVM and worker parity, mocked navigation, storage and focus return. [Study flow](study.md#analysis-board) · [Contract check](../docs/testing/README.md#analysis-board-from-a-game) |
| Profile, language, and presentation | Local profile keeps the player name and RO/EN preference. | Enlarged text, captures, material advantage, keyboard and native accessibility. [Profile and reload](games.md#main-menu-and-pieces) |

## Publishing the link

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":20,"padding":8}}}%%
flowchart LR
    accTitle: Trace a Pages publication from Git tree to verified bytes
    accDescr: Verify the requested static tree, upload its extracted files, bind the upload to the current run and check served bytes after deployment.
    Request["Commit + tree digest"] -->|verify tree| Site["Verified archive"]
    Site -->|upload| Artifact["Exact artifact ID"]
    Artifact -->|bind to run| Deploy["Pages deployment"]
    Deploy -->|succeed| Url["Published URL"]
    Deploy -->|fail or timeout| Cancel["Attempt cancellation"]
    Url -->|compare HTTPS| Verify["Delivery evidence"]
```

<details>
<summary><strong>Legend — what each identity proves</strong></summary>

- **Request.** A change to `web/publication.request` on `main` and manual dispatch on `main` feed the same verification. The job checks the exact static commit and tree digest, admits ordinary file modes, and checks for `index.html` and the `runtime` directory before uploading the extracted archive.
- **Upload and deploy.** Use the artifact ID emitted by the upload. The deploy step checks that exact ID, name, expiry and workflow run before requesting Pages OIDC. The static commit identifies content. The workflow SHA identifies the deployment source.
- **Delivery.** The job emits the URL on `succeed`. Once a deployment ID exists, a failed status read, terminal failure, missing URL or timeout triggers a cancellation attempt. Independently compare HTTPS bytes and preserve the source revision, static commit, runtime hash and Extent receipts. The APK has its own release evidence.

</details>

<details>
<summary><strong>References — deployment policy and release</strong></summary>

- [Pages workflow](../.github/workflows/chess-pages.yml) · [Request validator](scripts/validate-publication-request.mjs) · [Deploy policy](scripts/deploy-pages.mjs)
- [Workflow component](../atf-tests/src/test/java/ro/atf/chess/release/policy/PagesWorkflowComponentTest.java) · [Deployment policy tests](tests/publication/pages-deployment.test.mjs)
- [Web upgrade checks](verification.md#updating-the-web-bundle) · [Release process](../docs/release/README.md) · [Published APK](../artifacts/releases/README.md)

</details>

| When | Evidence to keep |
| --- | --- |
| Before upload | Build in an external worktree. Retain older `runtime/<SHA-256>/` directories byte for byte, along with any legacy root URLs present in the previous static tree. Commit the new runtime, `index.html`, `.nojekyll` and generated `.gitattributes` together. Check staged blobs. The `* -text` rule preserves their bytes. |
| During workflow | Record the static commit and `manifest_sha256` in [publication.request](publication.request). Keep the exact upload and deployment identities. |
| After deployment | Compare HTTPS bytes independently of cache. From the README game link, verify normal reload with cache, checkpoint resumption and offline play after first load. |

<details>
<summary><strong>Tree digest, retention and recovery</strong></summary>

```bash
git ls-tree -r --full-tree "$SITE_COMMIT" | sha256sum
```

- Keep the static commit reachable from both branches with `git merge --strategy=ours --no-ff --allow-unrelated-histories <SITE_COMMIT>`. Verify an identical source tree before removing temporary references.
- For a missing or ambiguous upload, inspect the artifact inventory. Dispatch a fresh run for the same commit and digest. Require one matching artifact and verify its served bytes. If one valid artifact still fails, check client compatibility. Keep the incident open until deploy and byte verification pass.
- Transient REST lookups retry the exact ID for up to 15 seconds. Foreign or expired receipts block deploy. Keep the deployment ID, last state, elapsed time and cancellation outcome. [Policy tests](tests/publication/pages-deployment.test.mjs) · [Pages deployment API](https://github.com/actions/deploy-pages/blob/368f82528645a54fb793d4d04e342629a3f51346/src/internal/api-client.js#L115-L153)

</details>

## Compact boundaries and captures

- Preserve 48 px targets, accessible full labels and local scroll for explanations. [Web geometry profiles](verification.md#shared-board-geometry)
- Record the measured viewport and text scale for each Browser MCP tab. Apply the 130% text sheet externally to keep runtime bytes intact. Record the full bundle fingerprint.
- Keep original JPEG and native capture bytes. If a PNG is required, verify that conversion preserves the decoded pixels and dimensions. [Study evidence](study.md#study-verification)
