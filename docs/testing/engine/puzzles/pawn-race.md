# Verifying a pawn race

## Overview

In this lesson both sides promote. Play through the queen ending until Black has gained material that White cannot recover on the next move.

[Tactical curriculum](../../../board/quest-curation.md) · [Retained evidence](../../../../artifacts/puzzles/pawn-race-verification.md)

## Corrected behavior

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":20,"padding":8}}}%%
flowchart LR
    accTitle: Finish the pawn race after both promotions
    accDescr: Start with the original Lichess line, play through both promotions and earn the solve when the material gain survives the next legal reply.
    Lesson["Source"] -->|play| Queens["Both promote"]
    Queens -->|gain holds| Solved["Solve"]
```

<details>
<summary><strong>Legend — when the lesson awards the solve</strong></summary>

- `training-060` keeps its starting position, `Kxf2` key, difficulty slot and saved rewards. The lesson begins with the original Lichess line. Chess Lab authors and verifies the continuation.
- The first promotion changes the material temporarily. The lesson continues for both queens and awards the solve at `…Kg3`, when Black's two-pawn material gain survives every immediate legal White reply and the position is still playable.
- Each correct move before the finish schedules the defense and keeps **Next** locked. The explanation follows the actual moves and material through to the finish.

</details>

<details>
<summary><strong>References — lesson and checks</strong></summary>

- [Training060PayoffTest](../../../../atf-tests/src/test/java/ro/atf/chess/puzzle/study/Training060PayoffTest.java)
- [Training060TablebaseTest](../../../../atf-tests/src/test/java/ro/atf/chess/puzzle/study/Training060TablebaseTest.java)

</details>

## Source and teacher evidence

Replay the original source game through the catalog position, including its move counters. Check that the source solution is the exact prefix of the authored line. For the extension, compare each authored move with a free Stockfish search at the same completed horizon. Keep both searches and their original scores. [Source and search receipts](../../../../artifacts/puzzles/pawn-race-verification.md#source-and-search)

## Exact final-position confirmation

A tablebase gives the exact result for the final six-piece position and its legal replies. The earlier moves use the teacher comparison. [Final-position receipt](../../../../artifacts/puzzles/pawn-race-verification.md#final-position)

## Component and upgrade contracts

| Verify | Expected observation |
| --- | --- |
| Solve, interrupt and reopen | The pending defense resumes from the exact board. Both promotions stay in the explanation. The reward is granted at the finish. |
| Restore existing progress | The solved ID and original award persist. An obsolete finish reopens safely from a supported position. |
| Admit the evidence | A changed position, missing search horizon or inconsistent reply is rejected. Equivalent LF and CRLF preserve the same JSON facts. |

[Payoff and persistence tests](../../../../atf-tests/src/test/java/ro/atf/chess/puzzle/study/Training060PayoffTest.java) · [Signed Android upgrade](../../android/progress-upgrade.md#signed-upgrade-probe)
