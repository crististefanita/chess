# Learning archive admission

## Overview

Use the archive to reproduce a played decision, audit its coaching, or select a position for study.

| Task | Start here |
|---|---|
| Capture a new game | [Required evidence](#required-evidence) |
| Audit a move or a line | [Admission and quality](#admission-and-quality) |
| Reproduce a collection | [Reproduction and retention](#reproduction-and-retention) |
| Qualify an ordering change | [Learned ordering studies](#learned-ordering-studies) |

## Required evidence

```mermaid
flowchart LR
    Move["Before each move"] -->|records| Frame["Hard and public hint"]
    Frame -->|binds| Journal["Chained journal"]
    Journal -->|replays| Replay["Integrity verdict"]
    Replay -->|selects| Oracle["Stockfish H17/H19"]
    Oracle -->|grades| Quality["Quality verdicts"]
    Replay -->|reports| Report["Extent"]
    Quality -->|reports| Report
```

<details>
<summary><strong>Legend — from a move to its evidence</strong></summary>

- White, Black, theory and Stockfish moves all have their own pre-move frame.
- The collector flushes each journal entry before advancing the board. A failed write keeps the pending analysis and position.
- Integrity reproduces the source and legal history. Stockfish grades the recorded choices and lines.

</details>

<details>
<summary><strong>References — journal and oracle</strong></summary>

- [Journal contract](../../../../atf-tests/src/test/java/ro/atf/chess/LearningGameAudit.java)
- [Component checks](../../../../atf-tests/src/test/java/ro/atf/chess/LearningGameAuditTest.java)
- [Archive benchmark](../../../../atf-tests/src/test/java/ro/atf/chess/LearningArchiveBenchmarkTest.java)
- [Stockfish receipt](../../../../atf-tests/src/test/java/ro/atf/chess/StockfishStudyAudit.java)

</details>

| Evidence | What it binds |
|---|---|
| Native Hard decision | Source and policy, initial FEN, legal history, side, clocks, chosen move, depth, nodes and line. |
| Public hint | A separate request for 200,000 ordinary nodes, offered lines and any separately charged proof reserve. |
| Original game | Chained move and opponent receipts, PGN, frozen plan and manifest digests. |

Record the work actually used. Hint and native decision can finish within their independent allowances. [Budget and search policy](../../../board/ai-quality.md)

## Admission and quality

| Verdict | Check |
|---|---|
| Integrity | Replay every actual ply in order and verify the producer and trusted digests. |
| Native move quality | Compare the recorded Native choice with an unrestricted Stockfish search from the same position. |
| Hint and review quality | Compare every offered root, hypothetical reply and endpoint in both colors. Keep public hint and post-game verdicts distinct. |
| Transfer and Elo | Use untouched families first, then the paired-game protocol for a strength claim. |

For a common position and oracle depth, let `E = W + D/2` in permille (wins plus half the draws) and `L = max(0, E_free − E_forced)`. A stable large loss means `L ≥ 150` at both H17 and H19. Bind both queries to the same full history, origin, binary and options. [Oracle contract](../../../../atf-tests/src/test/java/ro/atf/chess/StockfishStudyAudit.java) · [League protocol](../hard-audit.md#elo-and-unfinished-games)

## Reproduction and retention

1. Read the external collection index for the producer revision, runtime and trusted hashes. Start a new collection for a new observed run.
2. Keep the original PGN, UCI, journal and review together. Preserve anti-leakage fingerprints when retiring incomplete historical material.
3. Put small replayable regressions in project fixtures. Retain the full collected evidence in the external archive.

For a composed origin, use the standard starting FEN clocks until other counters are qualified. Report traces stopped at a ply cap as unfinished.

<details>
<summary><strong>Run the archive benchmark</strong></summary>

Set `$archive`, `$producer`, `$manifestHash` and `$oracleManifestHash` from the original collection metadata. Choose a fresh `$extent` path and run from an external checkout.

```powershell
mvn -pl atf-tests -am test '-Dtest=LearningArchiveBenchmarkTest' '-Dsurefire.failIfNoSpecifiedTests=false' "-Dchess.learning.output=$archive" "-Dchess.learning.revision=$producer" "-Dchess.learning.manifestSha256=$manifestHash" "-Dchess.learning.oracleManifestSha256=$oracleManifestHash" "-Dchess.extent=$extent"
```

</details>

**Release review.** The LangGraph pilot compares the ordered schema 2 test plan with the reviewed Git diff and checks original Surefire XML on resume. The archive owns PGN/UCI replay and quality verdicts. [LangGraph pilot](../../../release/README.md#langgraph-pilot)

## Post-game review and hint endpoints

| Observation | Evidence |
|---|---|
| Game reached a result | `GameReview.analyze` and a complete `review.json` bound to the final checkpoint and original journal. |
| Replay stopped at a cap | `analyzeLine` and an unfinished trace. |
| Review uses extra proof work | Keep its ordinary and reserve accounting when the receipt supplies them. The review policy configures 85,000 ordinary additional nodes. |
| Hint reaches its displayed endpoint | Verify the last move and inspect legal capture or quiet defenses. A sound sacrifice remains a positive control for the line. |

Retain the played and recommended review branches, grades and score perspective. A completed game's local rating estimate follows its actor roles. League Elo comes from paired games. [Review policy](../../../../chess-core/src/main/resources/game-review.yaml) · [Review audit](../../../../atf-tests/src/test/java/ro/atf/chess/LearningReviewAudit.java) · [Post-game benchmark](../../../../atf-tests/src/test/java/ro/atf/chess/LearningPostgameBenchmarkTest.java)

## Reconfirming a queen capture

Keep the original counterexample. Compare the corrected hint at the same completed horizon and capture scope, retaining the actual work and each offered branch. Add a sound sacrifice and fresh defenses to verify transfer. [Portable witnesses](../../../../atf-tests/src/test/resources/hard-learning-witnesses.yaml) · [Current-source benchmark](../../../../atf-tests/src/test/java/ro/atf/chess/HardLearningWitnessBenchmarkTest.java)

## Finished-game continuation studies

| Condition | Handling |
|---|---|
| Automatic draw | Use fivefold repetition and the 75-move rule if the collector lacks a draw-claim action. |
| Diagnostic cap | Keep the history, reason for stopping and line review. |
| Later oracle or prose correction | Record it with its own source identity and preserve original bytes. |

Compare every hypothetical ply and quiet opposing defense. Write a small first-loss witness in the project when it can reproduce the rule. [Hint protocol](../hard-hint-study.md) · [Documentation lifecycle](../../documentation-lifecycle.md)

## Root and full-line admission

- Verify the corrected root with exact free and forced receipts.
- Verify every later ply from its real prefix and report stable losses and conflicting depth grades.
- Admit the line when the root passes and no stable large loss or unresolved depth dispute remains. Bind the native body to the complete teacher inventory. [Negative control](../../../../atf-tests/src/test/java/ro/atf/chess/ScotchPromotionEvidenceTest.java)

## Learned ordering studies

Split by source game, transposition and color-equivalent family before fitting. Include sound and losing alternatives. Measure move order, complete decisions, defenses and conversion separately at matched budgets. [Study protocol](hard-puzzle-study.md) · [Open learning priorities](../../../feedback/hard-learning.md)

<details>
<summary><strong>Interpret the historical ordering control</strong></summary>

- The frozen linear study changed ordering and retained the same final choices on its tactical transfer lot.
- Its paired game interval included equality. The historical H5/44k result remains scoped to its original runtime.
- Keep the original identity and already inspected controls in the external index. Test new families on the live profile before making a strength claim.

</details>
