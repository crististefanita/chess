# Engine verification

## Overview

Select here for move legality, hints and measured search quality. The component checks exercise fixed positions; independent analysis and paired games use their own inputs and receipts. [Testing strategy](../docs/testing/README.md)

## Engine and projection

<details>
<summary>Native Hard and Lite — measurement protocols</summary>

- [Measured Native Hard status](../docs/testing/engine/hard-status.md) separates all-defense mate proofs, material conversion and the paired Elo snapshot.
- [Native Hard A/B and Elo](../docs/testing/hard-ab-elo.md) governs the next speed/strength children, per-move Stockfish observations, new-family puzzle transfer and pair-aware rating comparisons. It keeps algorithm, budget and time-control experiments separate.
- [Checked-frontier evidence](../docs/testing/engine/search/native-forcing-frontier.md) separates correct first moves from unclosed Native PVs, with portable captured Stockfish references and negative component tests.
- [Four-profile diagnostic](../docs/testing/engine/calibration/four-profile-calibration.md) adds Stockfish Lite, current puzzle routes, exact-prefix continuations, original receipts and explicit unresolved quality goals. The [larger three-profile baseline](../docs/testing/engine/calibration/current-profile-calibration.md) retains its original 300-game scope and uncertainty.
- [Lite opponent reliability and calibration](../docs/testing/engine/calibration/lite-opponent.md) separates legal unscored engine moves from exact coaching, replays both bound-only stops and audits the predeclared pilot/final Elo design within 100 games.
- [Separate anchor refresh](../docs/testing/engine/calibration/four-profile-calibration.md#separate-anchor-refresh) calibrates Basic against a weaker anchor and reduces Lite censoring through a disjoint pilot, a frozen final roster, negative components and raw-game replay. Pilot and final attempts share one 100-game ceiling.
- [Six-copy continuation study](../docs/testing/engine/search/hard-continuation-copies.md) separates budget, horizon and reuse experiments; teacher-confirmed gains, true regressions and a corrupted curriculum reference have distinct gates.
- [Decision-local cache reuse](../docs/testing/engine/search/hard-cache-reuse.md) separates typed-cache correctness, generated work, scoped CPU cost and the corrected paired measurement; imported evidence is not another Native execution.
- [Training-060 curation](../docs/testing/engine/puzzles/training-060-curation.md) preserves source/progress while verifying the real promotion payoff, with portable raw teacher proof and negative components.

</details>

<details>
<summary>Opening and repertoire evidence</summary>

Opening variety is governed by [OpeningVarietyTest](../atf-tests/src/test/java/ro/atf/chess/OpeningVarietyTest.java): complete authored-pool coverage, native decisions for all levels, atomic persistence failures, legacy checkpoints, history and slot replacement. The same-position hint and final review must remain identical across game choices. A new audited game measures transfer quality separately from these deterministic component contracts.

Repertoire changes need their own scope check: freeze the independently verified root and all offered PV plies, compare free opposing replies at H17/H19, preserve the existing horizon and node allowance, and include a context where the same piece move is sound. An exact-position correction must not be reported as a general search or Elo gain. [Native example and independent evidence](../atf-tests/src/test/java/ro/atf/chess/NimzoRepertoireTest.java)

</details>

<details>
<summary>Checks and limits — Engine and projection</summary>

Check move legality, board projections, and catalog solutions in the JVM. Compare move sets against the independent chess.js oracle.

<details>
<summary>Rule and catalog checks, oracles, and regeneration commands</summary>

`ChessComponentTest` checks the starting position, orientation, and legality against independent oracles. Cases include position counts for the first three plies, castling, en passant, promotion, and checkmate.

`BoardPanelLayoutTest` verifies panel geometry for tall and short windows and taller labels. It calculates board size from the space left after measuring both labels.

- `MainMenuLayoutTest` checks the order of the six chapter entries, their RO/EN labels, and scrolling in a short window. `QuestStepTest` checks the pieces and side to move before and after the defense, resumption, and navigation locking until solved. It also covers replaying an alternate mate from the catalog with its explanation, and returning to the reference line for old or invalid data.

- `QuestCatalogTest` enumerates every legal move for all 500 puzzles and requires exactly one mating solution. One probe distinguishes check with a legal defense from checkmate.
- Another checks stalemate, castling through check, and an en passant capture that would expose the mover's king. It compares the full move-set fingerprint with [`quest-oracle.yaml`](src/main/resources/quest-oracle.yaml), produced by `chess.js` 1.4.0.

`QuestCatalogTest` recalculates the strictly increasing Mate in 1 order from YAML and checks catalogs for repeated positions. Negative cases cover an alternative mate, an incorrect theme, a retired ID, a similar position with the same solution, and copies created by symmetry. `QuestProgressTest` verifies resumption after reordering and removal of a position without awarding credit for its replacement.

`QuestHintTest` checks all 500 puzzles to ensure that the first tier reveals only the origin and the second reveals the destination validated by the engine. After the opponent's defense, the hint must use the next position. `QuestProgressTest` checks milestones after resumption and reordering, idempotent solves, and completion of a catalog of a different size.

- `MateExplanationTest` compares the checking pieces and explanations of escape squares for all 500 puzzles with the fingerprint produced by chess.js. The `mate-101` and `mate-102` probes use catalog positions and check that they start in check, along with the hints and every legal defense. A separate probe requires a legal defense after a check that leaves the opponent legal moves.

```powershell
./scripts/update-mate-one-order.ps1 -ChessJs $chessJs
```

Set `$chessJs` to the CommonJS file from the extracted chess.js 1.4.0 package. The verifier reads the version from `package.json`. The independent engine runs in TMP, outside the APK. [chess.js](https://github.com/jhlywa/chess.js/tree/v1.4.0) · [Regenerating the order and evidence](../docs/board/quest-curation.md#configuring-the-chapters)

`MateInTwoCatalogTest` checks exactly 300 positions, the absence of an immediate mate, a single key move, every legal defense, and all mates in the resulting branches. The fingerprint calculated by Chess Lab must match the one chess.js produced independently.

```powershell
node scripts/verify-mate-in-two.cjs $chessJs chess-core/src/main/resources/mate-in-two.yaml chess-core/src/main/resources/mate-in-two.sha256
```

`MateInThreeCatalogTest` checks 200 positions with mate in exactly three, a unique first move, and all winning continuations after the first defense. It compares the fingerprint with the one calculated by chess.js 1.4.0.

```powershell
node scripts/verify-mate-in-three.cjs $chessJs chess-core/src/main/resources/mate-in-three.yaml chess-core/src/main/resources/mate-in-three.sha256
```

</details>

### Position legality invariants

[VirtualLegalityComponentTest](../atf-tests/src/test/java/ro/atf/chess/VirtualLegalityComponentTest.java)
and [RayOccupancyComponentTest](../atf-tests/src/test/java/ro/atf/chess/RayOccupancyComponentTest.java)
provide eight component tests. They compare complete ordered legal and tactical
move lists, check and outcome, repetition keys and resulting boards against the
test-only [LegalityReferencePosition](../atf-tests/src/test/java/ro/atf/chess/LegalityReferencePosition.java)
and [LegalityReferenceRules](../atf-tests/src/test/java/ro/atf/chess/LegalityReferenceRules.java),
frozen from `800d1a527df3d8f094b2538767dcee82ed58cf8e`. This whole-position
reference retains the earlier legality calculation independently of the
optimized virtual-attack and occupancy path.

Coverage includes known move-tree counts, seeded differential walks, parent
immutability, rejected public moves, every promotion choice, both-color
en passant and castling rook transfers. Ray controls cover the nearest blocker
in every direction, empty rays and bits 0 and 63. Controlled YAML variants
preserve accepted movement vectors and leap/ray modes. Every occupancy mask
must equal the pieces on the final board. These are
[rule-preservation contracts](../docs/board/ai-quality.md#position-legality-and-occupancy);
search quality and performance require their own evidence.

### Adaptive Hard budget

`HardAdaptivePolicyTest` checks typed YAML keys, the base and maximum boundary,
minimum complete depth, measured cache reuse, king-file risk, and isolation between
decisions. A reserved exchange verification counts toward the same allowance.
An actual nested proof test checks the final base nodes and the final maximum
nodes, with and without the unresolved-exchange signal.
`AiOpeningRegressionTest` retains the exposed-pawn capture and defended-pawn
controls after a fifth ply completes. `MatchSetupTest` and
`RookEndgameHistoryTest` check the configured maximum and legal results.
The history probe replays a frozen sequence, so changing the search allowance
does not generate a different fixture before the assertion.

Use the current `hard-adaptive.yaml` when comparing fixed 100,000, fixed 200,000,
and adaptive search. Compare every move from the same source and keep the full
history. A higher budget can change the preferred move, so check the opposing
reply and the resulting WDL with Stockfish. Report actual decisions, completed
depths, nodes, and CPU time before interpreting the Elo estimate.
The learned-ordering league uses its own frozen source and policy. Its Elo
estimate belongs to that exact comparator.

### Hint integrity and shared opening play

`HintFrontierTest` compares `…Nxc2+` through `Qxc2`, the initial bishop recapture,
and two sound mating sacrifices with displaced-support counterexamples. Warm,
cold, and disabled caches must agree after a narrow-window cutoff. YAML rejects
more than 200,000 hint nodes, and actual public decisions count the initial
horizons, tactical frontier, and common-depth comparison within that ceiling.

`MatchHintTest`, `HintComparisonTest`, and `HintPreviewTest` require the bulb,
comparison, destination tap, and replay to retain the same scored moves.
Playback preserves the checkpoint and adds no unscored response. Comparison
assertions distinguish the nominal completed horizon from its bounded frontier.

`OpeningPlayTest` covers Basic, Advanced, and Hard from different human openings,
rebranching, exact transpositions, lost castling rights, and the real exit from
theory. Profile and review-only overrides keep their scopes. Every authored
frame and whole documented continuation is replayed by the actual rules.

[Hint frontier](../atf-tests/src/test/java/ro/atf/chess/HintFrontierTest.java) · [Opening contracts](../atf-tests/src/test/java/ro/atf/chess/OpeningPlayTest.java) · [Web replay parity](../atf-tests/src/test/java/ro/atf/chess/WebHintReplayComponentTest.java)

`HintRecaptureRegressionTest` protects the forcing pawn/piece capture comparison, the preceding good hint, warm/cold/disabled cache identity, interrupted exchanges and bounded YAML. [Measured Caro–Kann correction](../docs/board/ai-quality.md#carokann-hint-and-forcing-pawn-recapture-verification)

`HintQueenRecaptureTest` protects the Italian developing queen attack, the legal pawn recapture, scoped seed/comparison cache, completed-budget fallback, manual-board/tap identity and sound queen offers. Disabling the allowance must reproduce the old first hint. [Measured Italian correction](../docs/board/ai-quality.md#italian-queen-recapture-and-hint-continuity)

`HintPinSupportTest` governs exact-score defensive ties, safe reinforcement of a relatively pinned minor, counterexamples, both colors, numerical precedence, preserved history and the shared manual/game hint path. The target stays H5 at 200k, with −21/−21 cp unchanged. [Sicilian audit](../docs/board/ai-quality.md#sicilian-exact-ties-and-pin-reinforcement)

### Offline hint collection

`HintAuditSessionTest` validates the versioned plan, full-history resumption,
trusted receipt anchors, actual material, unavailable ranks, and protected output
with mocks. Its separately tagged benchmark records real short paths and
same-position budget comparisons through one engine call per decision.
The Extent report preserves source identity, checkpoints, FEN, offered and
compared variants, reply facts, actual depths and nodes. [Run and interpretation](../docs/testing/engine/hint-audit.md)

`HardHintAuditedGameTest` binds native play, public hints and the bar at each checkpoint. `StockfishStudyAuditTest` rejects altered raw UCI, roots, histories, horizons and oracle identities. `HardHintStudyBenchmarkTest` publishes the recorded collection offline with separate integrity and chess-quality verdicts. [Paired audit and publication](../docs/testing/engine/hard-hint-study.md)

### Native Hard game audit

Every ply, including an opposing reply, requires the actual history-aware Hard analysis. Components reject missing or foreign receipts; the benchmark publisher replays evidence before Elo and Extent. [Protocol, command and interpretation](../docs/testing/engine/hard-audit.md)

Start another campaign only after a named candidate changes a retained failure through a general mechanism. First compare independent minimax and narrow/full TT bounds, cold/warm cache behavior, repetitions, legal evasions and interruption. Use puzzles to isolate the cause, preserving accepted stages, sound sacrifices and free defenses. Then freeze fresh related families before teacher scoring, and require complete-line and conversion evidence before a paired candidate–parent duel. Keep WDL/CP/mate diagnostics separate from ΔElo and retain unfinished games. Allocation savings alone do not qualify speed; extra frontier work with unchanged choices does not qualify stronger play. [Current priorities and consumed controls](../docs/feedback/hard.md)

### Stockfish coaching and Android transport

- [Stockfish qualification](../web/stockfish.md#verification) separates components, real host transport, the pinned Web WASM and the actual Android APK. `ChessWebStockfishTransportTest` imports original Node assertion values and verdicts into Extent and rejects foreign or empty receipts. Shared provider validation does not make browser or host results into an Android device PASS. Native Hard remains the independent opponent.

The shared [StockfishCoaching](src/main/java/ro/atf/chess/StockfishCoaching.java) facade and [StockfishTransport](src/main/java/ro/atf/chess/StockfishTransport.java) transport are separate from the Native opponent. Match, manual-board, opening and review requests must carry the full initial FEN/history, exact source/options and legal PVs. Free/played comparisons use one common completed depth, never mixed bounds or a partial MultiPV iteration. A longer PV is not a stronger move, a completed search is not an exhaustive proof, and the requested node cap is not actual consumed work.

The component gate covers `StockfishCoachingComponentTest`, `AndroidStockfishCoachingTest` and `ExternalEngineAnalysisTest`: exact histories, complete cohorts, cancellation, archive integrity and WDL perspective. A stalled Stockfish search must allow the independently scheduled Native opponent to finish with the same move, horizon and work. The compiled Web probe checks this boundary with the real Java opponent as well. Extent retains the actual run counts and assertions; components alone do not qualify Android rendering.

`StockfishNativeTransportTest` is an explicit opt-in real-host probe, enabled with `chess.stockfish.executable` and an external `chess.stockfish.receipts` directory. Its one current PASS retains the actual host process transcript, validated hints/review and process-close outcome. The source, executable digest and raw `position`/`go`/`info`/`bestmove` remain auditable; the host binary does not stand in for the Android package.

Android targets API 26 with `arm64-v8a`, `x86_64` and `armeabi-v7a`, using local Stockfish Lite 19 and its compatible pinned small NNUE data. Verify the [package manifest](../android/app/src/main/assets/stockfish/manifest.json), per-ABI binary/source/data hashes, corresponding-source notices and [Gradle package guard](../android/stockfish-package.gradle). Source compilation and lint pass for the current [opponent decision contract](../docs/testing/engine/calibration/lite-opponent.md); the source licence and packaged recipe retain their pinned bytes. A newly signed package still needs its own bounded Android acceptance. The identified APK must start its packaged engine and exercise match/manual/opening/review behavior, cancellation and restart with raw UCI, assertions and captures; no emulator/device PASS is inferred from components or the host probe.

Keep persistence scopes explicit: Web and Android journals durably resume complete per-ply external comparisons. Android's separate `stockfish-work` namespace is independent of the 64-entry RAM cache, diagnostic receipts and completed archives. `StockfishReviewPersistenceComponentTest` tests recovery, history/provider changes, corrupted evidence and rejected writes. `ReviewControlsLayoutTest` checks compact navigation geometry; the two-process native sanity separately observes packaged Lite and rendering at font 1.3. [APK review acceptance](../docs/testing/android/apk-review.md) · [Provider and storage contract](../web/stockfish.md#saved-analyses)

</details>
