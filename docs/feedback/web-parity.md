# Web · Parity with the Chess Lab APK

## Overview

The register tracks the remaining differences between APK and Web.
[Engine and adapters](../../web/README.md#shared-engine-and-platform-adapters) ·
[APK–Web matrix](../../web/parity.md)

## Opening analysis presentation

**P2 · Rendered acceptance.** Both source adapters present the first recommendation with the measured score and reuse the current result while hiding/showing AI. Mocked Web components cover one request, cycling, lesson cues, errors and stale results; Android compilation and the full TeaVM build pass. The remaining proof is a compact MCP view and the next signed-APK opening sanity: score, bar and first line together, a consistent lightbulb, and fixed board geometry while cycling. The paired rendered acceptance is still missing. [Opening behavior](../board/openings.md)

**P2 · Current rendered MultiPV acceptance.** The complete-depth/distinct-root correction is shipped, not pending deployment. Edition 0.18.0 retains the compiled Web contracts; the published byte-verified runtime is identified by the [Lite owner](../../release/0.18.0/reports/README.md). The [earlier MCP observation](https://github.com/crististefanita/chess/blob/c2be15f62c0132ff4b946b44a8b16a6c428db1fd/release/0.17.1/reports/web-mcp-observation.json) proves three initial-position tabs on its own runtime, not the exact later `1.e4 c5` context. Keep only the compact RO/EN branch-selection capture open, with the current served runtime identity. Do not reopen the implemented aggregation defect.

## What We Reuse from J4

Card Table Browser 0.2.0 and its test JAR provide card table contracts.
Extracting a game-independent utility into shared J4/Chess code makes sense when
the evidence identifies a consumer in each project, a stable API, and duplicate
code that can be removed. The candidates are revision-based transport and
browser evidence collection.
[Card Table Browser 0.2.0 packages](https://github.com/crististefanita/atf_j4/tree/3d2b7b11eedd6aadd48a82fd7858ef195e21f12e/atf-ui-browser/lib)

## WEB-01 · Engine and Application Contract

**P1 · Chess owner.** `ChessActivity` still owns menus, history, saving and delayed replies; `WebChessGame` already consumes `ChessGameSession`. Extract the shared resumption, cancellation and delayed-result decisions from `ChessActivity` and `AnalysisActivity` into a JVM-tested owner, preserving navigation and persistence policy. [Engine and projection](../testing/README.md#engine-and-projection)

**Closure checks**

- On the JVM and in the worker, use the same case with a simulated clock and
  storage. Check position, revision, allowed actions, and stale reply rejection.
- In native sanity, verify one resumption and the displayed order.
- On mobile, measure cold worker startup and time to the first analysis ply
  separately at the same budget. Test cancellation and slot changes during calculation.

<details>
<summary><strong>Screen reader speech and focus</strong></summary>

**Game Review · Web.** NVDA 2026.3.1 repeated the position and score in RO in the previous release. The graph now uses one accessible value with position and score. The component covers repeated updates, and Extent rejects a Web receipt with a duplicate description. Confirm speech on the corrected build in RO and EN. Keep focus on the graph between two plies with different scores and verify it returns to the trigger after **Why?**. [Screen reader](../../web/README.md#screen-readers-in-game-review)

</details>

## WEB-02 · Adapters and Shared Layout

**P2 · Use compact landscape width more effectively.** At 740 × 420 dp and
font 1.3, the mating source and replay both measure 285 native pixels at
320 dpi (142.5 dp). Navigation fits without page scrolling, but the vertical
stack leaves substantial unused width. Explore a shared landscape arrangement
with explanation beside the board, keeping source/replay sizing aligned and
48 dp controls. Require RO/EN component bounds and native captures before
changing the current no-jump contract.
[Puzzle explanation controls](../../atf-tests/src/test/java/ro/atf/chess/PuzzleExplainLayoutTest.java)

**P2 · Native compact accessibility readiness.** The legacy compact replay stops at a visible Game Review command because its accessibility-node snapshot reports it unavailable. Retain that failed observation; refresh and verify the actual node before any click, without increasing the timeout. Keep compact large-text Game Review and the separate RO/EN rotation probe as regression controls. These checks do not close the legacy helper's failure.

[Shared policy, callbacks and rendered checks](../testing/README.md#shared-screen-chrome) own the implemented header/navigation contract; keep only unmet geometry, lifecycle and input criteria here.

## WEB-03 · Component and E2E Tests for the Shared Contract

**Packaging boundary.** Chess consumes the released J0 Reporting and Test Kit JAR/POM pairs. J1's `atf-ui` and `atf-debug-ui` are source modules, so copying an unqualified JAR into Chess would conceal provenance. If a reusable browser adapter is needed after this local proof, request a versioned binary and consumer acceptance from the J1 owner; if a neutral Reporting contract fails, file a separate J0 owner case with a failing report and exact coordinate.

**P2 · Paired adapter evidence.** Shared chrome and the single-move cursor already have common component cases. The gap is a reusable rendered receipt for the same source position, variant, cursor and Back sequence on APK and Web. The retained older Web engine must not be presented as parity with a newer native engine.

**P2 · Rendered seats and captures.** The shared opponent identity, capture
projection, Web painter and fixed seat rows pass JVM, mocked DOM and packaged
worker checks, including history, flip and reload. The legal capture sequence
at plies 13–16 is in `match-capture-rows.json`; the owner contracts and test
names are in the [AI match guide](../../web/README.md#ai-match) and
[test strategy](../testing/README.md#analysis-in-the-ai-game). The
[publication request](../../web/publication.request) identifies the qualified
bundle; byte identity and component assertions do not establish visual parity.

**Analysis board and lists.** The study board now projects the same
capture rows as the AI match at its selected ply on both adapters. The two
ten-entry menus use one `MatchStore` and `MatchListEntry` contract; component
checks cross the eleventh active game and result after serialization. Keep the
paired rendered APK/Web receipt open for compact and wide capture-row fit,
including study history and orientation. Web's separate hint replay deliberately
hides study captures so it cannot present them as belonging to another board.

Close only with paired captures from the qualified APK and served Web bundle
at compact 130% text and a wide window. Check each name, level, captured
piece, board edge and menu without clipping or page scrolling. Bind both
captures to source and artifact identities. The earlier MCP attempt failed
before opening the tab; this does not establish present tool availability or rendered acceptance.

- Use the opening-history and mating-review cases from the [shared testing contract](../testing/README.md#shared-screen-chrome).
- Keep source/artifact identities, RO/EN profile, expected state and observed return per adapter. Worker and geometry checks cannot replace missing native or MCP rendering.
- Close only after the paired receipts show the same line and restored state, including reload/restart, on the qualified APK and served Web bundle.

## WEB-04 · Qualification and Publication

**P2 · Web upgrade continuity.** The deployed commit, catalogs and APK/Web bytes already have identified delivery receipts. Keep only the unverified upgrade journey below: saved game library, archived review and resumed ply across reload and an already open tab. [Update criterion](../testing/README.md#updating-the-web-bundle)

**Closure criterion.** Start the check from **Play in browser**, below
the APK in the README, and confirm the manifest of the served bundle. On
upgrade, verify the game library, an archived review, and the resumed ply,
including after a reload and in an already open tab.
[Web upgrade](../../web/README.md#explanations-and-upgrade-progress) ·
[Release process](../release/README.md#qualification-and-publication)

## WEB-05 · Menus and Anchored Options

**P2 · Focus, large text and remaining contexts.** The published compact Analysis board has an observed anchored menu and unchanged board without document scrolling. This does not complete the RO/EN 130% matrix for Puzzles, Game Review and Why.

Verify the last option, keyboard dismissal, focus return and the preserved source/cursor in those contexts at compact and desktop sizes. Retain a driver receipt and captures for each missing profile; no full rendered-parity claim follows from the existing component verdict. [Menu contract](../../web/README.md#main-menu-and-pieces)

## WEB-06 · Game Review color, result action and analysis reuse

**Components pass; paired rendered qualification remains open.** Web assigns the APK's grade-color groups to each move row and shows the localized **📊 Game review** action at the final position. Reopening an already analyzed ply in the same unchanged match reuses only complete, proof-carrying analysis. The cache retains the source position object for playable-line identity, resets the hint cursor on reuse, holds at most 64 positions, and clears when the match checkpoint changes. Incomplete analysis and work from another match are not reused. The cache is process-local; a reload may calculate again. `MatchAnalysisCacheComponentTest` and `ChessWebReviewPresentationTest` qualify the cache and presentation contracts with component assertions and Extent; `NavigationGovernanceTest` verifies the Android and Web adapters use the same cache contract.

Portable worker identity and the full TeaVM/parity gates belong to the [Web build guide](../../web/README.md#build-and-verification). The cache and presentation changes still need paired APK/Web rendered receipts for a finished result in RO/EN and history replay; shared-source and worker parity do not establish visual parity by themselves.

- The component gate covers every grade group, textual labels, final-only visibility, blockers during analysis, a repeat hit for the same checkpoint/ply, exact-position line replay, hint reset, 64-entry LRU eviction, checkpoint invalidation, and rejection of incomplete work.
- Close only with paired APK/Web receipts for a finished result and colored move list in RO/EN, plus an observed back/forward sequence showing that revisiting a cached AI ply returns immediately without a new search. Do not infer rendered parity from shared source alone.

The process-local hint cache above is separate from the persistent per-move review journal. The opening-reference and incremental-work component contracts are owned by the [opening guide](../board/openings.md#measured-opening-references), [review guide](../board/game-review.md#persistent-per-move-work) and [test matrix](../testing/README.md#analysis-reuse-components). Android's durable Stockfish path now passes components and a two-process API 28 sanity at font 1.3, including no-search final aggregation and stable previous/next geometry. Failed writes are component-tested. [Identified source and limits](../testing/android/apk-review.md#current-observation). Remaining platform acceptance: cached opening-reference reload, Web storage failure and paired signed-APK/Web rendering in both languages. The sanity run is not a new signed delivery.

## Cached replay source labels

**P2 · Explicit estimate provenance.** The cached opening score and PVs are Stockfish 19 measurements. HintPreview also displays a native static estimate between its first and final boards; this value is not the recorded Stockfish prefix delta. The [source map](../board/analysis-sources.md) now owns this distinction. Make the replay labels identify the native static estimate and the reference producer without conflating their perspectives. Close with component negatives for swapped sources and paired observed captions.

The earlier Browser MCP capture exposed the three cached hint selectors wrapping onto two rows at a compact viewport. The replay now scopes a single-row layout to those selectors: equal-width controls, one-line labels and the existing 48 px height. The component contract checks source widths 288, 344, 468 and 592 px, while the other line collections retain their wrapping behavior. Pixel confirmation through Browser MCP remains open; paired APK and enlarged-text RO/EN captions also remain open.

## Source-sized opening replay frame

**P2 · Rendered confirmation.** The fixed information-dialog cap no longer governs recommendation replay: it captures the source board, adds bounded padding and retains that size across tabs and arrows. Twenty-five controller cases pass, including four controlled source widths per locale and isolation from explanation dialogs. [Layout contract](../board/openings.md#replay-window-sizing)

The new frame still needs current pixel evidence at the default viewport and 360×740, including the source/replay rectangles, viewport clamp, caption visibility and a return to the unchanged lesson. The recorded Browser MCP attempt timed out before a usable capture. The preceding captures qualify the earlier three-tab frame, not this changed geometry.
