# Hard in Tactics, Intermezzo and Training

## Overview

Native Hard played all three chapters through the catalog defenses. The baseline uses `origin/main` at `376541a274dc8a6eac417f609727b548e36f3813`.

| Chapter | Baseline | Previous candidate | Current candidate |
| --- | ---: | ---: | ---: |
| Tactics | 89/100 | 100/100 | 100/100 |
| Intermezzo | 23/24 | 24/24 | 24/24 |
| Training | 114/114 | 114/114 | 114/114 |

The current candidate preserved all 238 solution routes from the previous replay, including the `tactic-097` rook entry. Four earlier Tactics improvements credited the played move after proving the material gain guaranteed by the reference line against every legal defense.

| Tactics exercise | Played move | Legal defenses covered |
| --- | --- | ---: |
| `tactic-049` | `c5c4` | 5 |
| `tactic-059` | `c6c8` | 34 |
| `tactic-065` | `d6c5` | 43 |
| `tactic-088` | `b7a6` | 41 |

Stockfish 19 Lite WASM calibrated these four positions at four million nodes per root search. The receipt includes free and forced searches, the required material floor and the recovery shown in the replay.

## The supported rook entry

In `tactic-097`, Hard verifies the rook entry and the checking pawn capture at the same depth. A single legal reply to check can extend either line within the original node budget. Hard plays `…Rc2 Kf2 …Rxe2` to complete the authored exercise. The same choice transferred to three separate positions, including reversed colors.

Stockfish Lite scored `…Rc2` at +643 centipawns and `…Qxd4+` at +3 in separate four-million-node searches. For the conversion reference, Lite played both sides at 250,000 nodes per move after `…Rc2`. Black reached checkmate 40 plies later. The receipt includes the full legal replay and the native catalog decisions.

## Native conversion after the queen capture

Starting after `…Rxe2`, Hard chose every move against Stockfish 19 Lite WASM. The replay that first validated the conversion improved the result at 250,000 nodes from repetition to checkmate. A separate replay at 500,000 nodes exposed a later repetition.

| Lite nodes per reply | Before the pawn pressure check | Current candidate |
| ---: | --- | --- |
| 250,000 | Checkmate in 80 plies | Checkmate in 80 plies |
| 500,000 | Draw by repetition after 27 plies | Checkmate in 58 plies |

| Hard played | Purpose |
| --- | --- |
| `…Qc4` | Keeps control of the opposing pawn before it can become a passer. The queen move and the pawn push tied in search. |
| `…Rf7` | Uses the king to support the rook and contest the seventh rank before the white rooks double. |
| `…a1=Q` and `…Qxa1` | The queen supports the promotion and can safely recapture the last rook. |
| `…Qf4` | In the 500,000-node replay, attacks the passed g-pawn before the white rooks can start checking repeatedly. The queen later captures the pawn on g6. |

The component tests replay both defenses through checkmate. Separate positions confirm the pressure on the passed pawn with a pawn on a6 and with colors reversed. The receipt keeps both winning games, the matching baseline outcomes and the Stockfish Lite comparisons.

## Converting the advantage

In `tactic-051`, Hard starts with `Rxh4`. When a queen check would repeat a position, Hard verifies `Rxe4`, which draws the pawn away and opens `Qxe5`. The saved line secures the required material with at most one recovery move after any reply. The receipt keeps the replay against Stockfish Lite at 250,000 nodes per reply and the two separate positions used to check transfer.

## Earlier calibration

| Verified change | Evidence |
| --- | --- |
| A queen check can also attack a minor piece. | `tactic-076` and the separate h6 position. |
| The queen can support a rook move that attacks the opposing queen. | `tactic-046` and the separate a3 position. |
| A different finish can earn the same material against every legal reply. | `tactic-011`, `tactic-084`, `tactic-087` and `intermezzo-007`. |

The earlier Stockfish Lite checks used two million nodes per root search. All 78 selected component and governance tests passed. The conversion and color-paired games were replayed with independent legality checks. [Native Hard component](../../../atf-tests/src/test/java/ro/atf/chess/engine/hard/puzzle/NativeHardMaterialFinishTest.java) · [Material payoff component](../../../atf-tests/src/test/java/ro/atf/chess/puzzle/study/QuestForcedPayoffTest.java)

## Paired Elo

The candidate scored **0 Elo** relative to `origin/main` on the frozen set of ten openings. All 20 games finished and replayed legally. The candidate recorded nine wins, two draws and nine losses. Each color pair yielded one point from two games. The result measures this set of openings.

[Catalog outcomes, Stockfish Lite calibration and playable color pairs](hard-material-chapters.json)
