# Native hints and Stockfish audit

## Overview

The same board position can produce a played move, a suggested move and an evaluation. This study records each response independently, then uses a second engine to compare their quality.

```mermaid
flowchart LR
    A["Same checkpoint"] -->|records| B
    B["Move, hint and bar"] -->|compares| C
    C["Free and forced roots"] -->|reports| D["Typed verdicts"]
```

<details>
<summary><strong>Legend — Three evidence streams</strong></summary>

- The Native move, public hint and bar estimate are distinct observations.
- The teacher compares the same history at H17 and H19.
- Integrity, hint quality and Game Review have distinct verdicts.

</details>

<details>
<summary><strong>References — code and checks</strong></summary>

- [HardHintAuditedGameTest](../../../atf-tests/src/test/java/ro/atf/chess/engine/coaching/evidence/HardHintAuditedGameTest.java)
- [StockfishStudyAuditTest](../../../atf-tests/src/test/java/ro/atf/chess/engine/stockfish/StockfishStudyAuditTest.java)
- [HardHintStudyBenchmarkTest](../../../atf-tests/src/test/java/ro/atf/chess/engine/coaching/evidence/HardHintStudyBenchmarkTest.java)

</details>

- **Capture.** `HardHintAuditedGame` requires the actual Hard decision, public hint and displayed estimate before every played move, including opening prefixes and the opposing turn. Repeated inspection reuses the same receipt.
- **Oracle.** Stockfish 19 evaluates the full played history at H17 and H19 with opposing replies free. Raw UCI commands and output remain in one source-bound JSONL file.
- **Verdicts.** Evidence integrity and chess quality are separate benchmark methods. A valid audit must still report inaccurate suggestions as a quality failure. [Publisher](../../../atf-tests/src/test/java/ro/atf/chess/engine/coaching/evidence/HardHintStudyBenchmarkTest.java)

## Paired capture

| Observation before a move | What the record preserves |
|---|---|
| Hard's actual choice | The position, complete move history and what the engine searched |
| Public hint | Offered moves, continuations and the search effort behind them |
| Evaluation bar | The displayed estimate with its score perspective |

A legal move consumes the pending observation. An invalid request leaves it available for retry. Keep the actual move if the player chooses a different one. [Capture tests](../../../atf-tests/src/test/java/ro/atf/chess/engine/coaching/evidence/HardHintAuditedGameTest.java)

<details>
<summary><strong>Search limits and score ownership</strong></summary>

The ordinary move, hint and tactical proof have separate work limits. The bar has its own score. Retain the position rights, move counters, actual nodes and completed horizons with each observation. [Runtime policies](../../board/ai-quality.md)

</details>

## Oracle verification

The independent engine evaluates the exact history twice at each declared depth. One search can choose freely and one must start with the move being checked. The comparison also checks the first opposing reply and inspects the final position of each offered line.

- Keep both original UCI exchanges, the binary identity and the options used for the search.
- Accept a comparison when the achieved depth, full history, exact score and legal continuation agree with the request.
- Report the loss as the difference between the two expected scores, with negative differences counted as zero. The [study policy](../../../atf-tests/src/test/resources/hard-hint-study.yaml) owns the threshold.

[Checks for foreign or incomplete evidence](../../../atf-tests/src/test/java/ro/atf/chess/engine/stockfish/StockfishStudyAuditTest.java)

## Offline publication

Generate in a clean external checkout at an explicit path outside the repository. Pin source, compiled runtime, producer, protocol, YAML and oracle binary before play. Keep source and classes unchanged during generation. After independent replay, retain the expected file digests outside the received bundle.

<details>
<summary><strong>Run the offline hint comparison</strong></summary>

```powershell
$common = @(
  "-Dchess.hardHintStudy.output=$bundle",
  "-Dchess.hardHintStudy.revision=$measuredCommit",
  "-Dchess.hardHintStudy.planSha256=$trustedPlan",
  "-Dchess.hardHintStudy.oracleSha256=$trustedOracle",
  "-Dchess.hardHintStudy.gamesSha256=$trustedGames",
  "-Dchess.hardHintStudy.freezeSha256=$trustedFreeze",
  "-Dchess.qualification.commit=$verifierCommit"
)
mvn test '-Dtest=HardHintStudyBenchmarkTest#publishesEveryPlayedMoveAndEveryOfferedHintAgainstTheOracle' `
  "-Dchess.extent=$freshEvidenceExtent" @common
mvn test '-Dtest=HardHintStudyBenchmarkTest#measuredHintsMeetTheFrozenLargeLossFloor' `
  "-Dchess.extent=$freshQualityExtent" @common
```

</details>

Publication replays native and hint evidence without Stockfish or an emulator. Every raw row, played phase, planned oracle request and offered root must be present. Missing digests, an empty study or a substituted phase fail. The measured producer commit remains distinct from the later verifier commit.

## Interpreting the three verdicts

- **Integrity:** source, history, raw receipts and projection are complete and reproducible.
- **Hint quality:** first suggestions, all offered variants and first opposing replies stay below the frozen large-loss boundary. An integrity PASS does not imply this PASS.
- **Game Review:** `analyzeLine` preserves the recorded line and produces no rating for a capped study. Compare its labels against played-move H17/H19 evidence; disagreement is a separate finding. Local logistic points and Stockfish WDL are different models.

These studies do not estimate Elo or prove optimal play against every defense. Use the [paired native league](hard-audit.md#elo-and-unfinished-games) for source-qualified strength and confidence intervals. Repairing one fixture does not permit promotion when independent controls regress.

## Reference source-qualified collection

Read an original collection through its frozen plan, oracle phases and quality verdict. Use project-owned cases to rerun a rule. The [archive admission contract](puzzles/learning-archive.md) defines how to retain a new collection.

## Follow-up

Keep the corrected Caro–Kann pair before and after `6.e6` as a regression control. Keep the corrected Italian and Sicilian first-hint cases too. Compressed native scores, omitted stronger candidates and inaccurate secondary offers remain unresolved source-bound studies. Compare roots and defenses at one horizon and budget. Do not turn observed solutions into runtime FEN exceptions or automatically trusted training labels. Preserve the original corpus when evaluating a later candidate. [Current feedback](../../feedback/README.md)

## Comparing the corrected Caro–Kann hint

Keep the same played history and separate the public hint, manual comparison and native decision. A changed tactical frontier must recompute any exposed score under its new mode. [Mode, budget and continuity checks](../../../atf-tests/src/test/java/ro/atf/chess/engine/coaching/regression/HintRecaptureRegressionTest.java)

## Italian comparison and new thematic histories

Check legal and pinned recaptures in both colors with a cold common-horizon comparison. Keep a sound sacrifice and an interrupted comparison as controls. [Recapture components](../../../atf-tests/src/test/java/ro/atf/chess/engine/coaching/regression/HintQueenRecaptureTest.java)

## Reusing unchanged oracle evidence without relabeling

Reuse a receipt only when history, root, depth and oracle identity match the current query. Keep the original raw verdict and provenance. Compare separately the hint, preview and manual-board decision when an exact tie changes the order. [Oracle validator](../../../atf-tests/src/test/java/ro/atf/chess/engine/stockfish/StockfishStudyAudit.java) · [Tie controls](../../../atf-tests/src/test/java/ro/atf/chess/engine/coaching/HintPinSupportTest.java)
