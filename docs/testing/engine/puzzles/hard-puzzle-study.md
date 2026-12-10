# Native Hard puzzle studies

## Overview

Measure the ordinary Hard opponent on the public catalog. Each stage keeps the actual decision, the catalog verdict and any reference intervention. A separate benchmark checks mate against every legal defense. [AI protocol](../../../board/ai-quality.md#checks-for-every-change) · [Puzzle catalog](../../../board/quest-curation.md)

| Need | Start here |
|---|---|
| Collect from the live catalog | [Freeze and execute](#freeze-and-execute) |
| Read Extent and its two verdicts | [Publish and interpret](#publish-and-interpret) |
| Decide whether a change is ready for games | [Qualification and next steps](#qualification-and-next-steps) |
| Inspect a winning-plan proof | [Auditing winning-plan certificates](#auditing-winning-plan-certificates) |

## Freeze and execute

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":20,"padding":8}}}%%
flowchart LR
    accTitle: Observing one stage
    accDescr: Hard decides before reading the answer. The same receipt supports two distinct verdicts.
    Position["Frozen position"] -->|runs| Choice["Hard decision"]
    Choice -->|records| Receipt["Stage evidence"]
    Receipt -->|validates| Integrity["Receipt integrity"]
    Receipt -->|grades| Result["Canonical quality"]
```

<details>
<summary><strong>Legend — Observing one stage</strong></summary>

- The opponent receives position and history. The catalog applies its objective after search.
- Integrity checks origin, charged work and the legal variation. Quality checks accepted stages and completed exercises.
- After a deviation, subsequent stages on the catalog path carry an intervention marker.

</details>

<details>
<summary><strong>References — source and checks</strong></summary>

- [Native collector](../../../../atf-tests/src/test/java/ro/atf/chess/puzzle/study/NativeCatalogCollector.java)
- [Search receipt audit](../../../../atf-tests/src/test/java/ro/atf/chess/engine/hard/puzzle/HardQuestAudit.java)
- [Catalog benchmark](../../../../atf-tests/src/test/java/ro/atf/chess/engine/hard/puzzle/HardPuzzleStudyBenchmarkTest.java)

</details>

Freeze the commit, compiled inputs, catalog, loaded policies and run identity. Keep the build and results in an external study directory. For each canonical stage, retain the initial FEN, complete prefix and checkpoint. Use `StudyFen` to replay the source clock and en passant rights.

Compare like budgets. The ordinary adaptive allowance is 100,000–200,000 additional nodes at up to H6, with a conditional rook-endgame extension. A covered repertoire position uses its own 44,000-node allowance. Initial H3 work is outside the additional-node counter. Grade a failed-stage budget sweep within its selected scope. [Adaptive budget](../../../board/ai-quality.md#adaptive-foreground-budget)

## Publish and interpret

| Extent verdict | What it confirms |
|---|---|
| Integrity | The receipts match the catalog, positions and replayed decisions. |
| All solved | Every exercise completes along its canonical route without intervention. |

Read **first moves**, **accepted stages** and **complete canonical exercises** separately. A canonical completion covers the authored defense. The declared-objective solver and the all-defenses benchmark provide their own results.

<details>
<summary><strong>Publish the original native collection</strong></summary>

Supply the external study directory, the producer commit and independently retained SHA-256 values for the three source files.

```powershell
mvn -pl atf-tests -am test '-Dtest=HardPuzzleStudyBenchmarkTest' '-Dsurefire.failIfNoSpecifiedTests=false' `
  "-Dchess.puzzleStudy.output=$study" "-Dchess.puzzleStudy.revision=$producer" `
  "-Dchess.puzzleStudy.nativeSha256=$nativeHash" "-Dchess.puzzleStudy.identitySha256=$identityHash" `
  "-Dchess.puzzleStudy.catalogSha256=$catalogHash" "-Dchess.extent=$study/puzzles.html"
```

Use the full class for both verdicts. For a single verdict, replace the `-Dtest` value with its selector below.

```text
HardPuzzleStudyBenchmarkTest#publishesEveryNativeCanonicalStageWithoutInventingCompleteSolutions
HardPuzzleStudyBenchmarkTest#nativeHardMustActuallyCompleteEveryCanonicalExerciseToClaimAllSolved
```

Integrity rechecks digests, catalog coverage, order, origin, budget, legal PV, clocks and acceptance. The all-solved check requires zero incomplete canonical exercises.

</details>

For oracle checks, compare cold free and forced Stockfish searches at H17/H19 with identical FEN, prefix, binary and options. Preserve raw UCI, exact score, WDL and legal PV. A missed material objective can still retain a win. Confirm WDL loss at both horizons before calling it a playing regression. [Composed-position receipt checks](../../../../atf-tests/src/test/java/ro/atf/chess/engine/stockfish/StockfishFenAuditTest.java)

## Qualification and next steps

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":20,"padding":8}}}%%
flowchart LR
    accTitle: Admission to strength measurement
    accDescr: Fixed controls precede independent transfer and paired games. Each step reports its own outcome in Extent.
    Controls["Fixed controls"] -->|preserve| Transfer["Untouched families"]
    Transfer -->|qualifies| Duel["Paired games"]
    Controls -->|records| Report["Extent"]
    Transfer -->|records| Report
    Duel -->|records| Report
```

<details>
<summary><strong>Legend — Admission to strength measurement</strong></summary>

- The controls preserve accepted stages, mate defenses and budget contracts.
- Transfer uses families selected before evaluation. Its result determines admission to ΔElo measurement.
- Strength comparisons need reversed colors and game results bound to the compared revisions.

</details>

<details>
<summary><strong>References — source and checks</strong></summary>

- [Rook controls](../../../../atf-tests/src/test/java/ro/atf/chess/engine/hard/continuation/RookRootReentryTest.java) · [All mate defenses](../../../../atf-tests/src/test/java/ro/atf/chess/engine/hard/puzzle/NativeMateDefenseBenchmarkTest.java)
- [Paired-game protocol](../../hard-ab-elo.md#paired-games-and-elo)

</details>

| Question | Required proof |
|---|---|
| Does Hard force mate? | The separate mate benchmark explores every legal defense and retains the actual choices, depths, nodes, variations and terminal result. |
| Does material search improve? | Preserve accepted stages and compare the first failure at a shared horizon. Record the free opposing reply and distinguish a catalog miss from confirmed WDL loss. |
| Can the candidate enter a match? | Fixed regressions and independent transfer pass first. A paired match measures actual outcomes, uncertainty and unfinished sensitivity. |

<details>
<summary><strong>Run the all-defenses mate benchmark</strong></summary>

```powershell
mvn -pl atf-tests -am test '-Dtest=NativeMateDefenseBenchmarkTest' '-Dsurefire.failIfNoSpecifiedTests=false' `
  "-Dchess.extent=$study/native-mates.html"
```

</details>

The LangGraph release pilot reconciles the Git-derived plan with original JVM receipts. Puzzle, oracle and paired results keep their own evidence and verdicts. [Advisory LangGraph review](../../../../release-tools/README.md#langgraph-pilot) · [Measured mate scope](../../../board/ai-quality.md#qualified-rook-mate-readmission) · [Open work](../../../feedback/README.md#overview)

## Loaded policy and extended continuations

| Boundary | What to keep |
|---|---|
| Policy identity | The loaded promotion-exchange policy and adaptive allowance. An override has its own diagnostic profile. |
| Promotion exchange | Exact full-window superiority at both completed even horizons, legal capture and recapture, and real material gain. Keep a one-node interruption control with the same cap and cache. |
| Free continuation | Freeze starts and ply cap. Follow each actual move and the free reply. Keep paired analyses, Basic/Advanced parity, PGN and the termination reason. |
| Oracle loss | At each completed horizon, report `max(0, E(free) − E(forced))` from the same referee. Store the first verified loss with history, defense and counterexample. |

A disabled mechanism must restore move, depth, work and PV. Keep contextual YAML for study outside runtime policy. [Promotion controls](../../../../atf-tests/src/test/java/ro/atf/chess/engine/tactics/pawn/PromotionExchangePolicyTest.java) · [Oracle receipt audit](../../../../atf-tests/src/test/java/ro/atf/chess/engine/stockfish/StockfishStudyAudit.java)

## Auditing winning-plan certificates

- **Decode and replay.** Use `HardQuestAudit.read` and `HardQuestAudit.validate(game, analysis)` with the full match. An old receipt can omit `pawnProof`; a variation longer than its ordinary horizon requires a verified certificate.
- **Check the proof.** Bind `pawnPushPolicy`, strategy and history digests, quiet clock, plan length, defender coverage, cache and visits. Proof work is part of the ordinary decision allowance.
- **Test boundaries.** Cover budget interruption, unsafe promotion, stalemate, rook-pawn draws, a foreign history and the fifty-move claim. Measure actual conversion to a terminal result separately from a plan ending in safe queen material.

Keep the FEN quiet clock and the native clock visible. The composed-match API starts the latter at zero. Verify the origin explicitly before comparing a real draw claim. [Bounded pawn-proof controls](../../../../atf-tests/src/test/java/ro/atf/chess/engine/tactics/pawn/PawnPushProofTest.java) · [Historical defeat audit](../hard-status.md#first-confirmed-losses-in-the-retained-league)

## Qualifying a selective frontier change

1. **Freeze the trigger.** Select from baseline receipts, before candidate and oracle results. Exclude source-game, canonical-position and color-mirror overlap. Keep the dataset version, license and exact first-move projection.
2. **Measure independent transfer.** Keep rejected variants and distinguish large WDL recoveries, small differences and positions still losing. An inspected family becomes a regression control. Keep the complete candidate search or a pinned baseline with complete changed rows.
3. **Run paired games after admission.** Record original PGNs, per-move decisions and outcomes. Studies that claim complete coaching also need original pre-move hints and a final review. An unavailable hint retains its failure and provenance. [Learning admission](learning-archive.md)

## Portable native collection

Run `ro.atf.chess.puzzle.study.NativeCatalogCollector <external directory> <producer commit>` with the pinned test classpath. Use a fresh destination outside the checkout. The collector writes `identity.json`, `catalog.json` and digest-enveloped `native.jsonl`. The publisher adds `qualified-grades.json` and verifies it on republication.

| Input | Bound evidence |
|---|---|
| Identity | Loaded `nativePolicy`, `promotionExchangePolicy`, `pawnPushPolicy`, `queenReplyPolicy` and `pawnBlockadePolicy` snapshots |
| Catalog | Chapters, stable IDs, FENs, authored lines and objectives |
| Stage | Actual `nativeQuietPlies`, source FEN and prefix, analysis, accepted stage and intervention flags. Native receipts have empty hint score credits. |

Keep historical inputs with the producer and compatible reader that created them. The current reader rejects missing or foreign policy snapshots and native clocks. [Metadata controls](../../../../atf-tests/src/test/java/ro/atf/chess/puzzle/study/NativeModelAuditTest.java) · [Measured snapshot](../hard-status.md)
