# Native hints and Stockfish audit

## Overview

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

- [HardHintAuditedGameTest](../../../atf-tests/src/test/java/ro/atf/chess/HardHintAuditedGameTest.java)
- [StockfishStudyAuditTest](../../../atf-tests/src/test/java/ro/atf/chess/StockfishStudyAuditTest.java)
- [HardHintStudyBenchmarkTest](../../../atf-tests/src/test/java/ro/atf/chess/HardHintStudyBenchmarkTest.java)

</details>

- **Capture.** `HardHintAuditedGame` requires the actual Hard decision, public hint and displayed estimate before every played move, including opening prefixes and the opposing turn. Repeated inspection reuses the same receipt.
- **Oracle.** Stockfish 19 evaluates the full played history at H17 and H19 with opposing replies free. Raw UCI commands and output remain in one source-bound JSONL file.
- **Verdicts.** Evidence integrity and chess quality are separate benchmark methods. A valid audit must still report inaccurate suggestions as a quality failure. [Publisher](../../../atf-tests/src/test/java/ro/atf/chess/HardHintStudyBenchmarkTest.java)

## Paired capture

Native Hard keeps its configured 100k–200k additional-node allowance; initial H3 is outside that counter. The Native hint’s ordinary search uses its own 200k node limit for the seed, tactical frontier and comparison. Its tactical proof has a separate node counter and ceiling. The bar uses its own estimate. None of these native centipawn scores is a Stockfish score or a calibrated win probability. [Policies](../../board/ai-quality.md)

The receipt retains checkpoint, FEN, side, clocks, rights, actual native PVs, every offered hint, diagnostic comparison candidates, selected and seed horizons, nodes and displayed White estimate. Public suggestions need not equal the native choice. Playing a different legal opposing move preserves its identity rather than relabeling the suggestion as played.

[Paired-capture components](../../../atf-tests/src/test/java/ro/atf/chess/HardHintAuditedGameTest.java) reject missing, altered or foreign evidence. Invalid play retains the pending receipt; a legal move consumes it. The collector runs each native/hint search once per checkpoint.

## Oracle verification

Use cold Stockfish 19 processes, one thread, 32 MiB hash, full strength and WDL output. Only a tested first move is constrained. Grade every actual choice and public suggestion against a free-root search at the same history and completed horizon. Independently grade the first opposing reply in each PV and inspect its endpoint. Deeper hypothetical replies are not exhaustively graded by this collection.

`StockfishStudyAudit` checks the binary, run and source, exact commands, achieved depth, unbounded UCI score, WDL, actual nodes and legal PV. A cutoff bound cannot impersonate an exact value. Identical FEN and clocks do not authorize a different history. Query projection rejects a missing offered variant, another root or another horizon. [Negative components](../../../atf-tests/src/test/java/ro/atf/chess/StockfishStudyAuditTest.java)

Expected score is `W + D/2` in permille for the side to move. Retain raw free and constrained values; diagnostic loss is their difference clamped at zero. The fixed large-loss boundary is 150‰. Small differences between separate cold searches are not Elo gains. [Study policy](../../../atf-tests/src/test/resources/hard-hint-study.yaml)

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

Keep the same played history and separate the public hint, manual comparison and native decision. A changed tactical frontier must recompute any exposed score under its new mode. [Mode, budget and continuity checks](../../../atf-tests/src/test/java/ro/atf/chess/HintRecaptureRegressionTest.java)

## Italian comparison and new thematic histories

Check legal and pinned recaptures in both colors with a cold common-horizon comparison. Keep a sound sacrifice and an interrupted comparison as controls. [Recapture components](../../../atf-tests/src/test/java/ro/atf/chess/HintQueenRecaptureTest.java)

## Reusing unchanged oracle evidence without relabeling

Reuse a receipt only when history, root, depth and oracle identity match the current query. Keep the original raw verdict and provenance. Compare separately the hint, preview and manual-board decision when an exact tie changes the order. [Oracle validator](../../../atf-tests/src/test/java/ro/atf/chess/StockfishStudyAudit.java) · [Tie controls](../../../atf-tests/src/test/java/ro/atf/chess/HintPinSupportTest.java)
