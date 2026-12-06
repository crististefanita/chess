# Web verification

## Overview

Use these probes for the packaged browser worker, real rendering and persistent browser state. The JVM and Node selectors narrow the contract before a rendered probe is needed. [Testing strategy](../docs/testing/README.md)

## Web engine parity

Run from the checkout root with PowerShell 7, JDK 21, Maven and Node.js. Use a fresh external `$workRoot`. Add `-Offline` to the build and `-o` to Maven when all dependencies are available in the cache.

<details>
<summary><strong>Build and verify the local bundle</strong></summary>

```powershell
$site = ./web/Build-ChessWeb.ps1 -WorkRoot $workRoot
$report = Join-Path (Split-Path -Parent $site) 'web-parity.html'
mvn -B -ntp -pl atf-tests -am test '-Dtest=ChessWebRulesComponentTest,ChessWebParityPublication,SuiteGovernanceTest' '-Dsurefire.failIfNoSpecifiedTests=false' "-Dchess.web.bundle=$site" "-Dchess.extent=$report"
```

</details>

<details>
<summary><strong>Resource generation and worker portability</strong></summary>

The Web build compiles the Java 17 engine with TeaVM 0.15.0 into an ES module. The worker runs the rules, catalogs, local match, and analysis commands.

- On the JVM and Android, the loader reads YAML from the classpath. The Web build passes the same resources through SnakeYAML 2.2 during generation, rejecting duplicate keys and collection aliases. The generated data preserves types, order, and text. The ECO index retains the original bytes. The Web compiler receives the portable loader and engine classes. SnakeYAML stays in the generation step. [Web loader](src/main/java/ro/atf/chess/ChessResourceLoader.java) · [Generator](tools/GenerateChessResources.java)

- In the code under test, using SnakeYAML in the browser prevented rule initialization at `System.getLogger`. Generation resolves the dependency at build time. Checkpoint serialization retains the existing format through a `StringBuilder` that also works in the TeaVM runtime. The same cases verify the starting position, castling, en passant, promotion, game results, checkpoint restoration, openings, and puzzles.

- The portable core uses `PortableSha256` for Hard proof IDs and Game Review checkpoint identity. It emits standard SHA-256 bytes without JCA provider discovery, preserving the existing hex and Base64 values. `PortableSha256Test` checks known vectors, padding boundaries, and parity with the JDK; `ChessWebParityPublication` compares both IDs from the compiled worker with JVM output. `TeaVmPortabilityGovernanceTest` rejects provider or class-loader lookup in production core sources. A successful Java compile is not a Web pass: build the TeaVM bundle and run `ChessWebParityPublication` before qualifying worker behavior.

</details>

<details>
<summary>Checks and limits — Web engine parity</summary>

`ChessWebRulesComponentTest` checks the engine and catalogs on the JVM. `ChessWebParityPublication` executes the same cases in the TeaVM worker for all resources used. Run the probe explicitly with the bundle from TMP. [Web build and probes](#web-engine-parity)

`PortableSha256Test` verifies standard SHA-256 vectors, block-padding boundaries, and identical proof-history and Game Review checkpoint IDs against the JDK reference. `ChessWebParityPublication` sends both IDs through the compiled worker and compares them with JVM output. `TeaVmPortabilityGovernanceTest` rejects provider discovery and dynamic class loading in production core sources, including a negative fixture. The release path must still compile the actual TeaVM bundle and run `ChessWebParityPublication`; JVM success alone does not qualify Web execution.

### Opening the Web menu

`ChessWebShellTest` compares the Web title and groups with the APK resources. Navigation components simulate browser history, direct access to a section, and returning to the menu. Governance checks the public address in the README, and the sanity run starts at that link in a fresh profile. [Menu contract](games.md#main-menu-and-pieces)

- For the initial color, `MatchSetupTest` and `ChessWebParityPublication#packagedWorkerResolvesAndSavesTheSharedColorChoices` use the same fixture with explicit outcomes for White, Black, and both random results. The report verifies the number of draws, orientation, turn, and color retention after reopening.
- The test adapter also checks rejection of an AI reply from an expired revision. `ChessWebShellTest` compares the order and RO/EN option text with Android resources.

`ChessWebStudyShellTest` checks the common rule and control structure. `ChessWebBoardSizingTest` evaluates the actual CSS expressions against ten independent fixtures for screen width, height, rail and text scale, including rejected arithmetic inputs. `BoardSizingGovernanceTest` checks the single sizing owner and the consumers' scroll policy. These components qualify the contract; they do not replace browser layout measurement.

In Browser MCP, use Analysis board as the reference at the same viewport and text size. Compare Puzzles, AI, reopened Saved games and Openings at 360 × 640, 740 × 420 and 1280 × 900 CSS px. Measure the square, rail and controls before and after navigation. Standard AI and puzzle pages must not require document scrolling; explanations scroll in their own area. Preserve 48 px targets, all eight ranks and no horizontal overflow. [Sizing rule](study.md#the-board-in-puzzles-and-matches)

### Menu and hint parity

- `ChessWebShellTest` compares the home and game actions with Android and checks
  import recovery on its own route. Name and Settings are the last home actions.
- `ChessWebOptionsMenuTest` tests the real menu controller with simulated bounds,
  viewport changes, keyboard input and focus. Include compact and desktop sizes,
  130% text, a scrolled origin and long lists.
- `HintReplayPresentationTest` checks the shared replay layout, independent line
  cursors and the Android adapter. The selected history position is preserved.
- [`HintArrowTest`](../atf-tests/src/test/java/ro/atf/chess/HintArrowTest.java) checks the tip's actual position against the destination center for short and long horizontal, vertical, diagonal and knight moves, in both orientations and at different cell sizes. It compares the JVM model, Web SVG and mocked review Canvas on the same measured-cell cases, including odd-sized boards with rounded cell edges. The expected gap is 12% of the cell side; the Android adapter delegates to the tested model.
- `WebUiParityGovernanceTest` requires RAG to cite these component checks and
  the owning section. An unknown surface remains flagged for review.

Use the MCP browser for the rendered Web check and Android for the native
adapter. Keep those observations distinct from the offline component verdict.

### Shared board geometry

The native panel, study SVG, review Canvas and inline AI analysis share one geometry contract. Inspect the [architecture atlas](../docs/architecture.md#engine-and-platform-boundaries) before changing a platform adapter.

- `HintArrowTest` compares the JVM model and real Web renderers with mocked bounds, including rounded cells and both orientations. Keep the complete assertion values and the 12% destination-center clearance.
- `BoardPanelLayoutTest`, `MatchAnalysisParityTest` and `ChessWebBoardSizingTest` protect the usable square, analysis rail and stable board while navigating or resuming.
- RAG cites these component checks and a focused Android/MCP observation for each registered geometry adapter. A citation is a plan, not a completed run.
- Render only the affected flow at compact RO/EN, 130% text, with the same source position and cursor. Bind the signed APK and served bundle identities to their receipts; offline geometry does not certify rendered parity.

### Controlling AI replies

- Select `ChessWebParityPublication#packagedWorkerKeepsAiIdentityThroughManualControl` in the Maven command for the TeaVM bundle. `MatchControlsTest` and the worker read the same fixture for toggling control without a manual move and for a legal move played by the AI side.
- The worker probe requires the same ID, slot, and checkpoint after reopening, rejects replies from expired revisions, and verifies the manual move's effect on the Elo estimate. `MatchLedgerTest` also checks classification when loading old saves.
- [Maven command](#web-engine-parity) · [Shared data](../atf-tests/src/test/resources/match-automation-cases.json)

- `MatchControlsTest` checks switch availability at the current position, in history, and after the game ends. `ChessWebShellTest` checks the RO and EN labels against Android resources.
- A simulated clock and computation verify cancellation through `AbortSignal` and ignoring a result delivered after cancellation. In the UI sanity run, switch to manual mode on the AI's turn, make a legal move, and reopen the same slot.
- Re-enable automation on the AI's turn and observe a single reply. [Game contract](games.md#ai-reply-control)

### Analysis in the AI game

Compare the same checkpoint and ply in the JVM and worker. Use native and browser probes for the rendered bar, lightbulb, and fixed board.

`MatchCapturesTest` verifies the selected ply, both board orientations, seat ownership, AI captures, and restored history. The mocked `match-captures.test.mjs` checks all five capturable kinds, shared 48-unit silhouettes, APK-matched capture palette and 82% icon scale, grouped counts, RO/EN accessible labels, fixed top/bottom rows, and invalid or stale capture data. The style contract reads the native capture painter as its reference. These component checks run without an emulator.

`AnalysisCaptureParityTest` applies that same capture projection to the manual study line and executes the mocked Web analysis controls under Extent. It checks the exact historical ply, opposing reply, flip, start, reload and replay clearing. Native `AnalysisActivity` uses `MatchCapturesView`, while the Web adapter uses `renderMatchCaptures`. The separate rendered APK/Web comparison still owns visual fit.

`MatchSeatParityTest` checks the shared random-name roster independently of difficulty and executes the mocked Web seat cases under Extent. `MatchSetupTest` injects a bounded random draw, then verifies the selected name survives move play, checkpoint restore, store recreation, and both Saved and Finished rows; it rejects malformed names and proves two concurrent Basic matches plus Advanced and Hard retain distinct identities after store recreation. The packaged-worker list probe checks that Saved rows publish their names and that the same-level matches and all three levels retain their identities after a simulated browser refresh and resume. Together these components verify native and packaged-worker identity persistence, while retaining level-based fallback names for legacy checkpoints. The seat cases cover labels beside their capture rows, normal and flipped orientation, historical turn markers, RO/EN descriptions, long-name truncation, and fixed compact/wide row geometry. Rendered compact and wide receipts are still needed to close visual parity.

`match-capture-rows.json` records one legal, manually played API 28 match
through two AI captures and one human capture. The JVM projection, mocked Web
renderer, and packaged TeaVM worker consume the same frame expectations at
plies 13–16. The worker also checks board flip and reload;
`ChessWebParityPublication#packagedWorkerProjectsRecordedApkCaptureFrames`
writes a separate Extent assertion for each frame. This shared component
evidence does not claim that the currently served Pages bundle renders the same UI.

`publication-request.test.mjs` accepts exactly one static commit and manifest
digest and rejects malformed, duplicate or substituted requests. The Pages
workflow reads this validated request only when it changes on `main` and checks
the complete static Git tree before deployment.

`MatchHistorySelectionTest` verifies the single game-move cursor against fourteen shared cases. The Web component covers both wire formats, unchanged live announcements, history growth, branching and stale cursors. The compiled worker checks projection parity and orientation. In Browser MCP, step from Start through the first, intermediate and latest move at compact, landscape and desktop sizes; verify one label between the arrows, boundary cues and an unchanged board rectangle. The APK adapter uses the shared cursor in game mode and preserves the Analysis board's history strip.

`NavigationGovernanceTest` registers the shared title, Back and navigation styling, the adapters that consume the line projection and the variant collections that must remain available. Component probes retain the Analysis board's complete history, both opening and calculated-line branches, and puzzle hint/Danger controls. A rendered Web check visits Games, Puzzles, Openings and Analysis board, including their contextual Back path; it must not infer Android rendering from Web captures.

`ReplayBoardLayoutTest` checks the native source-side contract, fixed controls,
long explanations, resizing and missing geometry. `ChessWebStudyShellTest#replayChromeKeepsFixedSlots`
publishes the CSS chrome checks in Extent; mocked owners separately exercise
capture before hiding the source, independent branches, stepping and reopening.
For Browser MCP, open Calculated line, Mating line and an Analysis preview on
each profile above. Compare the source and replay sides, then every board and
arrow rectangle after Next, Previous, a branch change and return. Record the
document height, dialog scroll range and embedded captures. The explanation
may scroll; the board and controls remain fixed. Native compilation and pure
layout components prepare APK parity but do not qualify Android rendering.
[Shared replay contract](../docs/board/README.md#source-sized-replay)

### Native source-sized replay sanity

Use the [Android replay guide](../docs/testing/android/android-replay.md#source-sized-replay-and-enlarged-text) for device projection, profile selection and Extent receipt validation.

<details>
<summary>Shared cases, screens, and receipts</summary>

Select `MatchAnalysisParityTest` and
`ChessWebParityPublication#packagedWorkerProjectsInlineMatchAnalysis` in the
Maven command for the TeaVM bundle. The shared cases fix the checkpoint and the
displayed ply. Each case also declares its opening choice; start the match with
that choice before comparing its versioned checkpoint. This prevents a fixture
from expecting opening provenance that the test did not create. Compare the option after restoration, White's evaluation, the
mating line from the historical position, and the terminal state.
[Maven command](README.md) · [Shared data](../atf-tests/src/test/resources/match-analysis-cases.json)

`ChessWebShellTest` exercises switching positions during computation and
rejecting a hint that is no longer legal in the displayed position in Node.
A worker mock tracks the state of the bar, clearing the selection once, and
line replay. The off-book position and the mate case compare the analysis
result in the game and on the Analysis board.

- In the UI probe, open the main menu with an analysis already imported. The title remains alone in the header, and analysis can be opened from the import area.
- Start a game with the checkbox cleared and verify that the panel is absent. Start another with analysis enabled and compare the bar and board rectangles at the starting position.
- Trigger the hint button in the history row and step one ply in the preview, then check the position and focus restoration. Compare source and replay sides for **Calculated line**, puzzle replay and Analysis board at 360 × 640, 1280 × 900 and 740 × 420 CSS px. Verify 64 square cells, visible controls, no horizontal overflow and a new source measurement on reopening. Components cover capture before hiding the meter, invalid geometry and stepping without recapture. After reopening the game, verify the saved checkbox, orientation, and layout at larger text size.
- [Web contract](games.md#analysis-in-an-ai-match)

- For the paired RO/EN probe, start from the same game after **1.e4 e5**.
  Select position 1/2 and verify the left bar, the +0.05 evaluation for
  White, and the hint **…Nc6**. Replay steps 0 → 1 → 2 → 1 on the variation board.
  Close at 1/2 and reopen the same slot at 2/2. The bar reads +0.19 for White.
  On the Web, the probe also verified the new hint **Nf3**.

| Adapter | Compact profile, 1.3× text | Probe and evidence |
|---|---|---|
| Android | 720 × 1280, 320 dpi | Verify the isolated or signed APK in RO and EN, including setup and an actual restart. The publisher checks receipts and captures. |
| Web | 360 × 640 CSS px | The MCP browser measures the board and saves captures in history, replay, return, and resumption. `ChessWebMatchAnalysisPublication` ties both languages to the run, revision, and runtime. |

For Android, use `-AnalysisOnly -CompactMatchAnalysisOnly`. Add `-Distribution -SourceCommit <sha>` for the exact signed APK. Import the original receipts and captures with `AndroidSanityPublication#publishCompactMatchAnalysisSanity`.

The Web publisher receives the receipts directory through
`-Dchess.web.match.browser`, the runtime directory through
`-Dchess.web.match.runtime`, and the execution values through
`-Dchess.web.match.runId` and `-Dchess.web.match.source`. Choose a new HTML
file through `-Dchess.web.match.extent`. Negative tests check substituted
receipts, distorted coordinates, and deviations from the common line.

- Compare the board before and after using the arrows, on returning from the
  preview, and after reopening the slot. For the APK, verify the largest square
  after measuring the usable space without the system bars and reserving room
  for players and controls. The measured Android profile leaves a 694 × 665 px
  rectangle for the board after reserving the evaluation bar and gap. The 665 px
  side (332.5 dp) reaches the height limit. The Web follows the shared Analysis
  board reference instead of the native geometry. Its 8 px rail and 5 px gap
  remain alongside the full square. Compare the Web result with Analysis at
  the same viewport and text size. The hint retains a 48 px target; on short
  pages, keep it in the viewport without changing the square. **Mate in 1** keeps its
  rectangle after solving, Next, and Back.

</details>

### Updating the Web bundle

In the component test, verify that the addresses in `index.html` point to the
same version for all styles and the entry module, including after a change to
a single file. Follow the relative imports and worker through to the TeaVM engine
in the version directory. A bundle with the same manifest must have the same
runtime address. [Pages delivery diagram](parity.md#publishing-the-link)

- For sanity in the MCP browser, keep a profile that opened the previous release and has a saved game. After publication, reload normally from the README link with the cache enabled.
- Verify the addresses actually requested, slot resumption, and that the bar and hint button work. In Extent, record the revision, runtime directory, checkpoint, and captures.
- Identify the Actions deployment using the exact static commit and runtime manifest. An HTTP probe bypasses cache to verify the bytes served for each file. [Web publication](parity.md#publishing-the-link)

The same-tab migration probe reopened the slot on the public site with the
styles and module from the same version. The hint button indicated e2–e4.
The local probe with the cache enabled also kept the position after 1.e4 Nc6
before requesting a new hint.

### Board orientation in a game

- `MatchControlsTest` verifies that the action is available in a game and in history. `MatchStoreTest` and `ChessWebParityPublication#packagedWorkerPreservesTheMatchWhenFlipping` use the same fixture for preserving the position, history, and orientation upon reopening.
- The worker rejects a pending reply from the old revision. `ChessWebShellTest` uses a simulated clock to verify that the old schedule is replaced by a single reply at the current revision.
- [Verification command](#web-engine-parity)

- In the UI probe, open a game, return to a historical ply, and select **Flip board**. Compare the corners, turn, ply, and board rectangle.
- Verify that focus returns to the header button and check the orientation after reopening. The archive fixture checks the new slot's orientation on continuation and the original perspective when reopening the archive.
- [Game behavior](games.md#ai-match)

### Saved games, archive, and continuation

Use components for slot and archive state, continuation, graph selection, and logical focus. Keep real UI probes for rendering and assistive technology.

<details>
<summary>Storage, navigation, and focus checks</summary>

`MatchStoreTest`, `MatchLedgerTest`, and `MatchLedgerPreferencesTest` check migration, order, retention, and slot selection. Cases cover overwriting the active slot, a separate continuation from the archive, and refusal when all slots are occupied. `ChessWebLedgerPublication` checks the library after reloading, checkpoints, and Edge captures. [Web probes](games.md#saved-and-finished-matches)

`MatchListsProjectionTest` crosses both ten-entry limits in one durable snapshot: the eleventh active game replaces the oldest slot, a completed game leaves Saved, and the eleventh result removes only the oldest archive. It reopens storage and checks the shared list entries without an emulator. With `chess.web.bundle`, a packaged-worker test repeats both eleven-entry boundaries and verifies the Web Saved and Finished projections after reload.

`ChessWebMatchListPresentationTest` checks the opponent label for every AI level in both languages without a browser. `ChessWebMatchListPlaywrightE2e` keeps one rendered flow: open both lists, finish a local match, reload the archived board, and navigate Analysis board history at a compact viewport. It records actions, measured fit, screenshots, point assertions, source commit, and bundle hash in one Extent report. Use the official J0 Reporting and Test Kit JAR/POM contracts. The Debug UI is a read-only inspector for an existing report, not an E2E runner. [Run command](games.md#saved-and-finished-matches)

`MatchLedgerReviewTest` checks persistence of analysis and the resume position per archive entry, rejection of a checkpoint or cache from another game, migration of a single result, and complete eviction. `ChessWebArchiveReviewsPublication` validates two worker-calculated reviews, the positions restored after reload, and captures from the same run. [Resuming archived analysis](game-review.md#resuming-an-archived-match-review)

- `ArchivedReviewContinuationTest` checks the exact position in history, the separate slot, a full library, and a single AI reply on resumption. `ChessWebArchiveContinuationPublication` compares browser evidence with the original checkpoint, analysis, and resume position, including after a move in the new game.
- Android keeps the native probe for continuing from the archive under `-GameReviewOnly`. [Continuing from Game Review](game-review.md#continuing-from-game-review)

- `GameReviewGraphParityTest` uses the 185-ply game from the APK and separately verified control positions. On the JVM, it checks point 184 at native geometry and at two Web widths, both endpoints, the original Staunton pieces, and capture dimensions.
- Android sanity keeps native touch and rendering checks. `ChessWebReviewGraphPublication` requires coordinates sent from the UI to the worker, the board position, the visible row, and the archive marker after reloading.
- [Game Review graph](game-review.md#game-review-graph)

- `ChessWebReviewAccessibilityTest` checks focus destinations, history bounds, and required scrolling in Node. `GameReviewSessionTest` checks returning to the played position after **Why?**.
- `MatchAnalysisCacheComponentTest` verifies completed-only analysis reuse, exact source identity for playable hints, cursor reset, invalidation, incomplete-work rejection, and LRU eviction without a browser or emulator. `ChessWebReviewPresentationTest` runs the grade-color and final-action component contracts in Node and reports the assertions through Extent. `NavigationGovernanceTest` checks that both Web and Android adapters consult this cache before searching, retain the source position used by playable hints, and release it at the proper boundary.
- The Edge sanity run keeps the Tab, arrow-key, and visible focus return probe at 1.3× font scale. The compact Android RO/EN baseline verifies fit and position retention.
- [Keyboard controls in Game Review](game-review.md#keyboard-navigation-in-game-review) · [Compact replay](../docs/testing/README.md#shared-replay-on-a-compact-screen)

For screen readers, `ChessWebReviewAccessibilityTest` checks RO/EN text, graph bounds, and the source of each announcement. The sanity run tracks the graph value, selected row, and return from **Why?**. Extent identifies the source of each observation, such as the Chromium tree, an Android event, or a request to the speech synthesizer. [Web screen reader](game-review.md#screen-readers-in-game-review) · [TalkBack probe](../docs/testing/README.md#talkback-probe)

On Android, `-MatchMenusOnly` verifies the lists and opening saved and finished rows. `-GameReviewOnly` checks an alternative move in the continuation and retention of the archive entry. [Game and history](../docs/testing/README.md#game-and-history)

</details>

### Web Study

The component tests simulate the board, storage, and timer. They check arrow geometry in both orientations, RO/EN labels from the APK resources, access to long explanations, focus, history, resumption of a defense, and replies delayed until after the screen closes.

`ChessWebStudyShellTest` also runs the compiled worker when it receives `-Dchess.study.bundle`. The Extent report records opening the six chapters, the RO/EN opening catalog, the analysis position, Game Review isolation, and refusal to continue when all ten slots are occupied. [Study controls](study.md#study)

### Resuming Game Review on Android and the Web

- `GameReviewSessionTest` checks ply selection, both branches, the bookmark, and rejection of expired commands. `ChessGameSessionTest` checks the restored position and analysis of an unfinished line.
- Edge probes use the compiled bundle for import, new analysis, and a real reload. The Extent publisher verifies moves, the analysis cache, bundle identity, and captures.
- [Run commands](game-review.md#game-review)

</details>
