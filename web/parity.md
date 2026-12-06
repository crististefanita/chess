# APK–Web parity · Chess Lab

## Overview

**Play in browser** sits below the APK download link in the main README. The Web base URL opens the main menu; a direct route opens its requested screen. Progress stays local to the device. [Main README](../README.md#game)

## Contracts and checks

Use one component case for the initial state, actions, and observations. Match the same outcomes before comparing rendered interfaces.

- **Shared owner:** `chess-core` supplies the engine and catalog. The Android adapter writes to preferences; the Web adapter sends the same commands to the worker and stores its latest confirmed checkpoint.
- **Component checks:** Reject stale commands and test storage write failures, upgrade progress, and saved-game compatibility with controlled inputs.
- **UI sanity:** Keep one minimal Android or Web flow when the contract needs rendering, accessibility, or a real lifecycle event. [Test strategy](../docs/testing/README.md)

| Feature | Shared contract | Evidence |
|---|---|---|
| Main menu | APK and the Web base URL open **Chess Lab**, with **Games**, **Study**, and **Profile** in the same order. | RO/EN labels and groups; navigation with mocked history and storage. [Menu checks](README.md#main-menu-and-pieces) |
| Pieces and colors | Matches and Game Review share the Staunton outlines from `ChessPieceArtwork` and `BoardView` colors. | Rendering component and one move on the Web board. [Piece checks](README.md#main-menu-and-pieces) |
| Local match | Shared engine; both colors can move, and the saved checkpoint reopens. | Castling, en passant, stalemate, promotion, draws; move, restart, resume, and move again. |
| AI match | White, Black, or Random; Native Basic, Advanced, or Hard. The deployed Web runtime also offers Stockfish Lite: shared Hard repertoire first, then Java-validated Lite moves. The signed 0.18.0 APK includes this option. Clear **Let AI play its moves** to control both sides in the same match. | Shared checks cover selection, save/resume, book precedence, legal moves and fail-closed behavior; Native Elo remains separate. [AI reply control](README.md#ai-reply-control) |
| Named match seats | The core names Alex, Mira, and Atlas by AI level; each adapter places the name and captures at the same top or bottom seat after flip and history navigation. | `MatchSeatParityTest`, mocked RO/EN Web labels and geometry, packaged-worker identity, then paired compact and wide rendered receipts. [Seat contract](README.md#ai-match) |
| Captured pieces | Shared `MatchCaptures` projection selects each seat's captures and material advantage for the visible ply and board orientation. Both adapters use the same 48-unit `ChessPieceArtwork` silhouettes; Web capture icons match the APK's silhouette-only palette, outline and 82%-of-caption scale. | One recorded match fixture drives JVM, mocked DOM and packaged-worker checks for plies 13–16, flip and reload. Extent records the frame assertions; rendered parity still requires the served Web bundle and an APK receipt. [AI match](README.md#ai-match) · [Test contract](../docs/testing/README.md#analysis-in-the-ai-game) |
| Analysis in an AI match | Setup enables the left evaluation bar and history lightbulb from the starting position; the checkpoint saves the choice. | JVM and worker compare the same ply. Real RO/EN checks verify the largest usable square, fixed board, visible controls, and replay from 1/2 with reopening at 2/2. [Contract](README.md#analysis-in-an-ai-match) · [Checks](../docs/testing/README.md#analysis-in-the-ai-game) |
| Board orientation | **Flip board** persists in an active slot. In an archive preview the change is temporary. | Compare position and cursor before and after flipping, then orientation after reopening. [Checks](../docs/testing/README.md#board-orientation-in-a-game) |
| Source-sized replay | Calculated and Mating lines capture the source side at opening; steps and branches retain it. Web uses fixed rows and an internal explanation scroller; APK passes measured geometry to `ReplayBoardLayout`. | Components and MCP verify source equality, no overlap and fixed controls at three profiles. Native build and layout components leave the Android visual check separate. [Contract](../docs/board/README.md#source-sized-replay) |
| Web board size | Analysis board supplies one adaptive sizing limit for Puzzles, matches and Openings. Rails share the same width; extra text does not shrink the square again. | Compare each screen with Analysis at the same viewport and text size, then check history, replay and access to controls. [Sizing](README.md#the-board-in-puzzles-and-matches) |
| History and continuation | Active history can replace the slot; an archived ply in Game Review starts a separate match. | Continue from Game Review on Android and Web. |
| Saved and finished matches | `MatchStore` and `MatchArchive` keep ten entries each. ID and checkpoint bind analysis and resume position; eviction removes that entry's data. | Recover both lists after a bundle update. |
| Game Review | A fixed board, graph, and list share the selected position. The full-width Web header places the title beside Back, as the Android header uses its leading inset. | Browser checks cover the title bounds at 130% text, graph value, row selection, and focus after **Why?**. Confirm actual NVDA speech in RO/EN separately. [Web check](README.md#screen-readers-in-game-review) |
| Puzzles and training | Six chapters share the catalog, hints, scoring, and resumption. `QuestPayoff` supplies tactical replay and the verified threat reason. | Components and browser recover Tactics, Tactical training, and In-between move progress. [Upgrade checks](README.md#explanations-and-upgrade-progress) |
| AI match menu | `MatchControls` defines the same actions, draw and resignation outcomes, and archive policy. | Worker checks declined offers and rejects history or stale commands. Browser checks analysis, confirmation, and result retention on reload. [Match options](README.md#ai-match-options) |
| Openings | `OpeningLesson` shares the board and control geometry on compact and landscape profiles at 1.3× text scale. Web uses the native side-panel threshold in compact landscape. | Components bind the breakpoint and board fit; one EN/RO browser flow checks 740 × 420 without document scrolling and with a fixed square through Next/Previous. A signed-APK paired capture remains separate. [Profiles](../docs/testing/README.md#openings) |
| Analysis board | `AnalysisEntry` binds source, ply, and orientation for both active and archived matches. Back restores the source; study keeps its own bookmark. | Shared JVM/worker cases; mock navigation, storage, and focus restoration. [Contract check](../docs/testing/README.md#analysis-board-from-a-game) |
| Profile, language, and presentation | Local profile preserves the match name and RO/EN preference. | Verify larger text, captured pieces, material advantage, keyboard, and native accessibility equivalents. |

The game guides own the product rules and platform behavior. [Matches, puzzles, and analysis](../docs/board/README.md) · [Game Review](../docs/board/game-review.md)

## Publishing the link

Select the provider by purpose. Web and Android use pinned Stockfish Lite for calculated coaching and offer it as an opponent. Native Basic, Advanced and Hard remain independent options. [Provider and journals](stockfish.md) · [Published APK](../release/README.md)

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":20,"padding":8}}}%%
flowchart LR
    accTitle: Publish a qualified Web tree
    accDescr: The request pins the static tree. Pages validates the upload and serves the qualified bytes.
    Tree["Static tree"] -->|pins| Request["Request on main"]
    Request -->|triggers| Upload["Pages upload"]
    Upload -->|passes ID| Deploy["Pages deploy"]
    Deploy -->|serves| Proof["Verified bytes"]
```

<details>
<summary><strong>Legend — source, artifact and delivery</strong></summary>

- The request identifies the static commit and its raw-tree digest. Pushes to the request on `main` and explicit dispatch select the same policy.
- Upload hands deployment its exact artifact ID. The policy checks its name, expiry and workflow run before using Pages OIDC.
- Compare the served bytes and verify the browser checkpoint. Keep the source revision, static commit, runtime hash and Extent receipts.

</details>

<details>
<summary><strong>References — publishing checks</strong></summary>

- [Pages workflow](../.github/workflows/chess-pages.yml)
- [Deployment policy](scripts/deploy-pages.mjs)
- [Workflow component](../atf-tests/src/test/java/ro/atf/chess/PagesWorkflowComponentTest.java)

</details>

1. **Qualify the bundle.** Build in a separate external worktree. Keep the exact static tree reachable by commit or tag.
2. **Preserve runtime URLs.** Keep prior `runtime/<SHA-256>/` directories and legacy root URLs byte for byte. Commit the new runtime, `index.html`, `.nojekyll` and the generated `.gitattributes` together. Check staged blobs against the qualified bundle. The `* -text` rule preserves those bytes.
3. **Request publication.** Set the qualified static commit and `manifest_sha256` in [publication.request](publication.request), then push the request on `main`. Compute the digest in a POSIX shell:

    ```bash
    git ls-tree -r --full-tree "$SITE_COMMIT" | sha256sum
    ```

4. **Verify delivery.** Follow **Play in browser**, compare versioned files independently of cache, then check reload with cache, checkpoint resumption and offline play after first load.
5. **Record and retain.** Keep the four evidence identities in the legend. Before removing temporary static branches or tags, make the static commit reachable from both permanent branches.

<details>
<summary><strong>Retain the static commit and recover a failed delivery</strong></summary>

- For the generated static tree, use `git merge --strategy=ours --no-ff --allow-unrelated-histories <SITE_COMMIT>` on each permanent branch and compare the source tree ID before and after. Merge source changes through the ordinary source workflow.
- On a missing or ambiguous upload, inspect the run's artifact inventory. A job rerun can leave duplicate artifacts. Dispatch a fresh run on `main` with the same static commit and digest, then verify the single upload and deployed bytes.
- A repeated error with one valid artifact calls for a compatibility check before another dispatch. Keep the failure open until deployment and byte verification pass.
- After upload, the policy allows up to 15 seconds of backoff on transient REST lookups for the exact artifact ID. It rejects a foreign or expired receipt before requesting deployment.
- The policy reports the validated deployment ID, last recognized provider status, elapsed milliseconds and cancellation outcome. [Policy tests](tests/publication/pages-deployment.test.mjs) · [Pages deployment API](https://github.com/actions/deploy-pages/blob/368f82528645a54fb793d4d04e342629a3f51346/src/internal/api-client.js#L115-L153)

</details>

[Bundle structure](README.md#web-bundle-identity) · [Test strategy](../docs/testing/README.md#updating-the-web-bundle) · [Release process](../docs/release/README.md)

## Compact boundaries and captures

With enlarged text, Home reduces spacing while preserving 48 px touch targets. The Openings navigation row has a fixed height; the full text stays in the accessible button while long text is visually ellipsized. Review details locally contain visually hidden headings so only the details scroll, rather than the board or header.

The compact Web probe may apply an external qualification sheet with root font at 130%, preserving every runtime file unchanged. Declare the profile and full bundle fingerprint. MCP applies the viewport to the selected tab; verify measured dimensions for every new tab. Retain the original JPEG; conversion for the PNG contract checks identical decoded pixels without resizing. Native captures retain their original bytes.
