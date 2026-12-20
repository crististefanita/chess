# Web verification

## Overview

Start with the smallest check that can observe the change. Use the same position, orientation and locale when comparing adapters. [Profile index](README.md#build-and-verification) · [Test strategy](../docs/testing/README.md)

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":20,"padding":8}}}%%
flowchart LR
    accTitle: Select the checks for a Web change
    accDescr: Choose a component, bundled worker or rendered probe according to the behavior under review.
    Change["Web change"] -->|logic| Test["JVM or Node"]
    Change -->|parity| Worker["TeaVM worker"]
    Change -->|interaction| Screen["Browser probe"]
```

<details>
<summary><strong>Legend — choose what to observe</strong></summary>

- Components isolate rules, storage, timing and rejected inputs.
- A bundled-worker check compares real TeaVM output with the JVM on the same fixtures.
- A platform probe records the actual rendered behavior. Keep the candidate identity and observed values with each receipt.

</details>

<details>
<summary><strong>References — selection and proof</strong></summary>

- [Test packages](tests/README.md) · [JVM and worker comparison](../atf-tests/src/test/java/ro/atf/chess/web/evidence/parity/ChessWebParityPublication.java) · [APK–Web contracts](parity.md#contracts-and-checks)

</details>

## Web engine parity

| Selection | Observation |
| --- | --- |
| `ChessWebRulesComponentTest` | JVM rules, results and catalogs. |
| `ChessWebParityPublication` with `chess.web.bundle` | Same-fixture JVM/worker results and publication layout. The two historical root aliases must both exist or both be absent. |
| `PortableSha256Test` · `TeaVmPortabilityGovernanceTest` | JDK hash vectors and portability, including refusal of dynamic provider or class loading. |

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":20,"padding":8}}}%%
flowchart LR
    accTitle: Build the portable engine and verify the packaged worker
    accDescr: Generate portable resources on the build JVM, translate the shared Java engine and adapter, then compare the packaged worker with JVM reference results.
    Data["YAML and ECO index"] -->|generate| Portable["Portable loader"]
    Portable -->|compile Java 17| Engine["TeaVM module"]
    Engine -->|package runtime| Bundle["Immutable runtime"]
    Bundle -->|run same cases| Parity["JVM-worker proof"]
```

<details>
<summary><strong>Legend — generation, packaging and parity</strong></summary>

- The generator uses SnakeYAML on the build JVM and preserves ECO index bytes. The compile step uses the generated loader in place of the ordinary resource loader, plus shared Java sources and the Web adapter. SnakeYAML stays outside TeaVM's translation classpath.
- The packager verifies Stockfish assets before creating the runtime. It hashes the sorted file manifest to name `runtime/<SHA-256>/`, then rewrites `index.html` to address that runtime. An existing immutable file is accepted only when its bytes match.
- `ChessWebParityPublication#workerAndJvmShareTheRulesAndData` runs the same fixtures through `run-parity-worker.mjs` and checks the publication layout. It accepts both historical root aliases together or neither. A lone root worker or engine fails this check. The [Pages procedure](parity.md#publishing-the-link) separately binds the qualified static tree, deployment artifact and served bytes.

</details>

<details>
<summary><strong>References — build, packager and parity checks</strong></summary>

- [Build entry point](tools/Build-ChessWeb.ps1) · [Resource generator](tools/GenerateChessResources.java) · [Compiler dependencies](tools/teavm-dependencies.xml)
- [Web packager](tools/package-web.mjs) · [Packager tests](tests/publication/package-web.test.mjs) · [Parity publisher](../atf-tests/src/test/java/ro/atf/chess/web/evidence/parity/ChessWebParityPublication.java)

</details>

Run from the checkout root with PowerShell 7, JDK 21, Maven and Node.js. Choose a fresh external `$workRoot` and prepare its private Maven arguments. The Web compiler has its own dependency resolution. Use `-Offline` for the Web build and `-o` for the Maven selection only when their caches are complete. [Private repository setup](../release-tools/README.md#build-and-commands)

<details>
<summary><strong>Build the runtime and compare the packaged worker with JVM</strong></summary>

<!-- chess-pair: example -->
```powershell
$site = ./web/tools/Build-ChessWeb.ps1 -WorkRoot $workRoot
$report = Join-Path (Split-Path -Parent $site) 'web-parity.html'
mvn @mavenRepo -pl atf-tests -am test '-Dtest=ChessWebRulesComponentTest,ChessWebParityPublication,SuiteGovernanceTest' '-Dsurefire.failIfNoSpecifiedTests=false' "-Dchess.web.bundle=$site" "-Dchess.extent=$report"
```

</details>

The clean build and the static tree pinned by [publication.request](publication.request) use versioned runtime URLs. Both omit the legacy root worker and engine. In a retained tree that carries the aliases, keep the pair and its original bytes.

Use the same `$site` for the worker checks and any later [rendered Stockfish probe](stockfish.md#rendered-stockfish-probe). [Direct Node.js checks against the bundle](tests/README.md#local-execution) use their own diagnostics.

### Opening the Web menu

- **Component.** `ChessWebShellTest` checks EN/RO title and groups against Android, direct routes, history and return. `MatchSetupTest` supplies color choices to `ChessWebParityPublication#packagedWorkerResolvesAndSavesTheSharedColorChoices`.
- **Browser MCP.** Start at the main README link in a fresh profile. Record menu order, selected locale and return from the route exercised. [Menu and pieces](games.md#main-menu-and-pieces)

### Menu and hint parity

| Selection | Observation |
| --- | --- |
| `ChessWebOptionsMenuTest` · `WebUiParityGovernanceTest` | Bounds, Escape, focus and unknown surfaces. Include compact and desktop, text 130%, a scrolled origin and long lists. |
| `HintReplayPresentationTest` · `HintArrowTest` | Independent replay cursors and the tip ending 12% of the cell side short of the target center, including rounded cells and both orientations. |

Keep the expected and measured positions in Extent. Use Browser MCP and a separate Android capture for the affected surface. [Study and navigation](study.md#study)

### Shared board geometry

`BoardPanelLayoutTest`, `ChessWebBoardSizingTest` and `BoardSizingGovernanceTest` cover the square, evaluation rail, height budget and invalid sizes. `NavigationGovernanceTest` checks the shared title, Back and line projection. [Sizing and navigation](study.md#the-board-in-puzzles-and-matches)

Use the [Study profile and command table](study.md#study-verification) for compact, desktop and landscape runs. It includes the `ChessWebOpeningLandscapePlaywrightE2e` selector.

For a changed replay, record all 64 square cells, source and replay sides, control rectangles, dialog scroll range and stable positions through Next, Previous and branch changes. Bind Web observations to the served runtime and Android observations to the APK. [Replay contract](../docs/board/README.md#source-sized-replay)

### Controlling AI replies

- **Select.** `MatchControlsTest` and `ChessWebParityPublication#packagedWorkerKeepsAiIdentityThroughManualControl` share the [automation fixture](../atf-tests/src/test/resources/match-automation-cases.json). `ChessWebShellTest` checks cancellation and EN/RO labels. `MatchLedgerTest` covers legacy classifications.
- **Retain.** Slot, ID, checkpoint, rejection of a stale reply, one new reply on re-enable, and Elo eligibility after a manual move. [Reply control and behavior](games.md#ai-reply-control)

### Analysis in the AI game

- **Shared match.** `MatchAnalysisParityTest` checks the same opening, named v6 checkpoint and ply, including evaluation, mate and terminal state. The JVM also checks legacy checkpoints. On the packaged worker, select `packagedWorkerProjectsInlineMatchAnalysis` in `ChessWebParityPublication`. [Shared cases](../atf-tests/src/test/resources/match-analysis-cases.json)
- **Recorded captures.** `MatchCapturesTest`, `AnalysisCaptureParityTest` and `packagedWorkerProjectsRecordedApkCaptureFrames` in the same publication check Extent values at plies 13–16, flip and reload. [Capture frames](../atf-tests/src/test/resources/match-capture-rows.json) · [Mocked renderer](tests/match/presentation/match-captures.test.mjs)
- **Seats and history.** `MatchSeatParityTest`, `MatchSetupTest` and `MatchHistorySelectionTest` check stable seats, distinct opponent names, start and boundary labels, and the same displayed ply.

`MatchAnalysisParityTest` owns the required Native numeric cases on the JVM. The packaged-worker method requires `-Dchess.web.nativeCompatibility=true` for the former Native provider. Each compatibility case has a 600-second subprocess limit for the Native search compiled with TeaVM. The default worker checks retain their 180-second limit. For current Stockfish behavior, use the [provider checks](stockfish.md#verification).

Use the [AI analysis guide](games.md#analysis-in-an-ai-match) for the UI journey. Pair compact and wide captures when claiming visual fit.

### Native source-sized replay sanity

| Adapter | Compact profile | Evidence |
| --- | --- | --- |
| Android | 720 × 1280 · 320 dpi · 1.3× | EN/RO setup, replay and process restart. |
| Web | 360 × 640 · 130% | EN/RO browser captures at history, replay, return and resume. |

- **Component.** `ReplayBoardLayoutTest` and `ChessWebStudyShellTest#replayChromeKeepsFixedSlots` check the fixed frames and invalid geometry. `ChessWebMatchAnalysisEvidenceTest` checks that a batch from the live position cannot qualify the history score or variation.
- **Android.** Run `-AnalysisOnly -CompactMatchAnalysisOnly`, with `-Distribution -SourceCommit <sha>` for the exact signed APK. Import the original receipts with `AndroidSanityPublication#publishCompactMatchAnalysisSanity`. [Device setup and receipt](../docs/testing/android/android-replay.md#source-sized-replay-and-enlarged-text)
- **Web.** `ChessWebMatchAnalysisPublication` verifies `chess.web.match.browser`, `chess.web.match.runtime`, `chess.web.match.runId` and `chess.web.match.source`. Use a fresh `chess.web.match.extent`. The publisher runs Node against that immutable runtime and saves the reference batches beside the original captures. [Stockfish reference](tests/match/analysis/stockfish-match-reference.mjs) · [JVM publisher](../atf-tests/src/test/java/ro/atf/chess/web/evidence/match/ChessWebMatchAnalysisPublication.java)

| Checkpoint | Assertion |
| --- | --- |
| History after 1.e4 | The meter, localized Stockfish label and indicated move match the exact batch for ply 1. The forward and backward arrows preserve the game board rectangle. |
| Line and return | Steps 0 → 1 → 2 → 1 show the first move, reply and rewind from the same PV. The replay stays square and fixed. Closing restores ply 1 and its hint. |
| Reopen at 2/2 | The initial hint is hidden. Revealing it again uses the separate exact batch for ply 2. |
| Usable width | At 130%, the 8 px rail, 5 px gap and square fill the padded content width. Each bulb target remains fully visible at 48 px or larger. |

<details>
<summary><strong>Publish both compact browser receipts</strong></summary>

Use the same run ID, source revision and immutable runtime for the EN and RO captures. Give Node on PATH access to that runtime, or set `-Dchess.web.node=<path>`.

```powershell
mvn -B -ntp -pl atf-tests test '-Dtest=ChessWebMatchAnalysisPublication' `
    "-Dchess.web.match.browser=$browserReceipts" "-Dchess.web.match.runtime=$runtime" `
    "-Dchess.web.match.runId=$runId" "-Dchess.web.match.source=$sourceCommit" `
    "-Dchess.web.match.extent=$extent"
```

</details>

### Updating the Web bundle

- **Component.** `PagesWorkflowComponentTest` owns the static-tree workflow. [Request tests](tests/publication/publication-request.test.mjs) reject malformed, duplicate and substituted requests.
- **Delivery.** Match the exact static commit and manifest with the Actions run, then compare the served bytes over HTTPS. [Pages procedure](parity.md#publishing-the-link)
- **Browser MCP.** Reuse the profile that saved a game on the preceding bundle. Reload from the README with cache enabled. Record requested asset URLs, the resumed checkpoint, evaluation and working hint.

### Board orientation in a game

`MatchControlsTest`, `MatchStoreTest` and `ChessWebParityPublication#packagedWorkerPreservesTheMatchWhenFlipping` check the same position, history and orientation. `ChessWebShellTest` checks the old reply is replaced by one at the current revision. On the [game journey](games.md#ai-match), record the historical ply, board corners and focus after return.

### Saved games, archive, and continuation

| Selection | Evidence |
| --- | --- |
| `MatchStoreTest` · `MatchLedgerTest` · `MatchLedgerPreferencesTest` · `MatchListsProjectionTest` | Migration, both ten-entry limits, replacement and reopening. |
| `ChessWebMatchListPresentationTest` · `ChessWebMatchListPlaywrightE2e` · `ChessWebLedgerPublication` | Label parity, initial lists, reload, checkpoints and captures. The loopback server must deliver WASM as `application/wasm` and the browser must reload without page errors. [Saved-game commands](games.md#saved-and-finished-matches) |
| `MatchLedgerReviewTest` · `ArchivedReviewContinuationTest` · `ChessWebArchiveReviewsPublication` · `ChessWebArchiveContinuationPublication` | Independent archive identities, saved review, exact branch point and refusal with full slots. [Archive recovery](game-review.md#resuming-an-archived-match-review) · [Continuation](game-review.md#continuing-from-game-review) |

Android uses `-MatchMenusOnly` and `-GameReviewOnly` for its own receipts. [Native sanity](../docs/testing/android/sanity.md#android-sanity)

### Web Study

For a change to the Analysis board adapter, RAG selects `ChessWebAnalysisStudyTest` and lists the separate `study-analysis-worker.mjs` probe against the built site. [Compiled study probes](study.md#study-verification) · [Compiled Analysis job](../.github/workflows/chess-web-analysis.yml)

For the affected surface, select `ChessWebQuestStudyTest`, `ChessWebOpeningStudyTest` or `ChessWebAnalysisStudyTest`. `ChessWebStudyShellTest` also runs the worker with `chess.study.bundle`. [Study profiles, commands and captures](study.md#study-verification)

### Resuming Game Review on Android and the Web

| Selection | Evidence |
| --- | --- |
| `ChessGameSessionTest` · `GameReviewSessionTest` · `MatchAnalysisCacheComponentTest` | Restored position, branch cursor, cache identity, invalidation and refusal of stale commands. |
| `GameReviewGraphParityTest` · `ChessWebReviewGraphPublication` | Selected graph point and visible move remain linked after reload. [Graph probe](game-review.md#game-review-graph) |
| `ChessWebReviewPresentationTest` · `ChessWebReviewAccessibilityTest` | Grades, focus, bounds, and the source of each announcement. [Keyboard probe](game-review.md#keyboard-navigation-in-game-review) · [Screen reader probe](game-review.md#screen-readers-in-game-review) |

The [review commands](game-review.md#game-review) own import and a real reload. [TalkBack probe](../docs/testing/android/sanity.md#talkback-probe)

### Choose the reference by engine

| Probe | Reference | What must agree |
| --- | --- | --- |
| Native Hard reply after reload | JVM Native calculation from the exact saved setup and opening choice | One UCI reply, the new checkpoint and Black to move. [AI match probe](games.md#ai-match) |
| Native analysis compatibility | Native numeric fixtures on JVM and the explicit TeaVM compatibility adapter | Same Native evaluation and variation for the same checkpoint and ply. [AI analysis checks](#analysis-in-the-ai-game) |
| Import, graph, keyboard and screen reader | The same imported JVM report and its digest | Selected move, graph point, line, focus and speech after restore. [Game Review probes](game-review.md#game-review) |
| Fresh active and archived reports | Independent run of the packaged Stockfish WASM in calculation order | Exact projected review and both batches per ply. [Stockfish comparison](#stockfish-review-comparison-in-extent) |
| Compact analysis in an AI match | Exact packaged Stockfish batches for the history and live positions | Localized score, meter, hint and replay from the displayed ply. [Compact receipt](#native-source-sized-replay-sanity) |

Both runtimes derive the shuffle seed from the same board fields and use the original JVM bounded-index rule. Saved choices keep their historical JVM order. The parity snapshot checks sequences from the initial position and after 1.e4, including cycle boundaries and a large saved choice. [Portable opening selection](../chess-core/src/main/java/ro/atf/chess/opening/book/OpeningRepertoire.java) · [Seeded reply regression](../atf-tests/src/test/java/ro/atf/chess/web/evidence/ChessWebBotEvidenceTest.java)

### Stockfish review comparison in Extent

The active-game and archive publishers compare reports from the same Stockfish build and search policy. The JVM decodes both reports against the exact checkpoint, verifies the legal lines and reconstructs the graded review. The separate Native parity checks still compare the internal engine on JVM and TeaVM.

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":20,"padding":8}}}%%
flowchart LR
    accTitle: Compare browser and reference Stockfish reviews on the JVM
    accDescr: Edge records the review from the served bundle. A fresh Node process runs the same pinned Stockfish from the checkpoint. The JVM decodes both results and checks every ply.
    Edge["Edge review"] -->|receipt| Jvm["JVM review check"]
    Checkpoint["Exact checkpoint"] -->|fresh run| Node["Pinned WASM in Node"]
    Node -->|reference| Jvm
    Jvm -->|per-ply rows| Extent["Extent"]
```

<details>
<summary><strong>Legend — reproducible inputs and exact checks</strong></summary>

- Edge supplies the checkpoint, report or ledger, observations and captures. The active probe covers cancellation, an unfinished line and fresh analysis after `d8h4`. The archive probe checks two independent reports, their rating modes and their bookmarks after reload.
- The reference starts a fresh Node process per probe and feeds the same checkpoint and rating sequence through the packaged broker. This preserves reuse of earlier exact searches within the probe. It verifies the Stockfish script and WASM digests and writes the reference reviews and diagnostics beside the browser receipt.
- Extent checks report equality, grades, scores, depth and both lines per ply. It also checks each complete free and played batch, including centipawns or mate distance, WDL, PVs, node counts and selective depth. Elapsed time stays in the original evidence as host telemetry and is excluded from equality.

</details>

<details>
<summary><strong>References — reference run and receipt validation</strong></summary>

- [Node Stockfish reference](tests/publication/stockfish-review-reference.mjs) · [JVM comparison](../atf-tests/src/test/java/ro/atf/chess/web/stockfish/WebStockfishReviewReference.java) · [Comparator regression test](../atf-tests/src/test/java/ro/atf/chess/web/stockfish/WebStockfishReviewReferenceTest.java)
- [Active-game publication](../atf-tests/src/test/java/ro/atf/chess/web/evidence/ChessWebGamePublication.java) · [Archive publication](../atf-tests/src/test/java/ro/atf/chess/web/evidence/review/ChessWebArchiveReviewsPublication.java)

</details>

Run the [active-game probe](games.md#local-match-and-fresh-analysis) and the [archive probe](game-review.md#resuming-an-archived-match-review) one at a time with the built site and a fresh evidence folder per probe. The publishers use `node` on PATH, configurable with `-Dchess.web.node=<path>`.

## Review the evidence with LangGraph

Use LangGraph to check that the original JVM results belong to the reviewed change. Actions starts from a source diff. The release pilot also binds the build receipt. Browser and Android publishers supply their own observations to ReleaseGate.

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"sequence":{"actorMargin":32,"width":104,"messageMargin":24,"diagramMarginX":8,"diagramMarginY":8}}}%%
sequenceDiagram
    accTitle: Follow the LangGraph review from Java input to checkpoint
    accDescr: LangGraph checks identity before comparing the plan and the original XML. A mismatched identity stops the review.
    participant Input as Review
    participant Graph as LangGraph
    Input->>Graph: Start or resume
    alt Valid identity
        Graph->>Graph: Compare plan and XML
        Graph-->>Input: New checkpoint
    else Changed identity
        Graph-->>Input: Stop with error
    end
```

<details>
<summary><strong>Legend — identity, order and receipt pins</strong></summary>

- **Inputs.** Actions compares the source and its review base. The release pilot adds the build receipt digest. [Actions workflow and evidence](../release-tools/README.md#rag-in-actions)
- **Resume.** `verifyResume` checks the same review scope, commit, base, run ID and plan digest. For a release review it also checks the build receipt digest. A changed identity stops the review before a checkpoint is written.
- `compareSelection` compares the lists in order. `reconcileReceipts` runs for either comparison result and applies the first matching row below. A pinned XML must retain its admitted hash. A received original is pinned, and an unchanged pin is revalidated.
- Each result is written to a new file outside the checkout with mode `ADVISORY_ONLY`. Existing checkpoint bytes are preserved. The CLI reports a distinct exit code for a negative review result and for an execution error.

</details>

<details>
<summary><strong>References — review and acceptance</strong></summary>

- [Pilot commands](../release-tools/README.md#langgraph-pilot) · [LangGraph implementation](../release-tools/langgraph/pilot.mjs) · [RagLangGraphPilotAudit](../atf-tests/src/test/java/ro/atf/chess/release/rag/RagLangGraphPilotAudit.java) · [Release qualification](../docs/release/README.md#qualification-and-publication)

</details>

| First matching condition | Checkpoint status |
|---|---|
| The diff selection and exact plan differ, including their order. | `DIFFERENT` |
| An unexpected or invalid receipt exists, or an admitted XML changed or disappeared. | `RECEIPTS_INVALID` |
| A reviewed path still requires manual review. | `NEEDS_REVIEW` |
| The source review selected zero direct JVM classes. | `NO_JVM_CHECKS` |
| A planned receipt has yet to arrive. | `PENDING` |
| Every planned receipt matches and the preceding conditions are absent. | `RECEIPTS_MATCHED` |
