# Puzzle and Elo evidence status

## Overview

| Question | Status | Evidence |
|---|---|---|
| How far does native Hard get in Training? | 114 of 114 exercises | [Completed Training run](training-060-continuation.md) · [Earlier calibration and paired Elo](hard-training-conversion.md) |
| How far does the native Hard candidate get in Tactics and Intermezzo? | 100 of 100 in Tactics and 24 of 24 in Intermezzo | [Three-chapter replay and paired Elo](hard-material-chapters.md) |
| Can Hard finish the game after the queen capture in `tactic-097`? | Checkmate against Stockfish Lite at 250,000 and 500,000 nodes per reply | [Native conversion replay](hard-material-chapters.md#native-conversion-after-the-queen-capture) |
| Can each published mate be forced against every legal reply? | Verified with Native Hard | [Native mate defenses](#native-mate-defenses) |
| How far do the profiles get through the published solutions? | Full catalogs measured and replayed | [Four-profile collection](#four-profile-collection) · [Native Hard rerun](#native-hard-rerun) |
| What relative Elo does the retained league support? | Two finite estimates and two saturated scores | [Four-profile collection](#four-profile-collection) |
| Which anchor measurements are verified? | The Basic/Lite and Advanced/Hard cohorts have separate pilot and final records. | [Basic and Lite](#anchor-pilot-and-lite-final) · [Advanced and Hard](advanced-hard-anchor.md) |

A **first move** passes the opening step. A **complete route** follows the published defenses to the goal. The **mate defense** check branches over every legal reply and runs Hard again from each reply.

## Four-profile collection

Collected on 2026-12-10 from `b4cc178897972606b5538f9cef5689dbac769dcf`. The [portable archive](four-profile-replay.zip) includes the plans, 96 PGNs, move ledgers, all four puzzle ledgers and the rating projection. Each profile started 1,238 puzzles and played both colors in 12 opening families.

| Profile | First move | Complete route | Wins / Draws / Losses / Unfinished | Anchor | Relative Elo (95% interval) |
|---|---:|---:|---:|---:|---|
| Basic | 854 | 773 | 0 / 0 / 24 / 0 | 1,500 | Lower saturation |
| Advanced | 1,115 | 1,066 | 8 / 0 / 13 / 3 | 1,500 | 1,416 (1,220–1,620) |
| Hard | 1,214 | 1,185 | 14 / 1 / 5 / 4 | 1,500 | 1,668 (1,442–1,874) |
| Stockfish Lite (Web) | 1,237 | 1,222 | 24 / 0 / 0 / 0 | 2,600 | Upper saturation |

The plans specify a 6,000-node anchor and 200,000 nodes for Lite. The interval groups games by opening family and accounts for games that reached the ply cap. Saturation leaves the estimate without a finite value at that end. Read each estimate relative to its own anchor and settings. The completed Hard routes leave 53 catalog cases open under the all-routes goal.

**Archive SHA-256** `9a930dad0a47e92dc7daa79a53c0e2e92f7872e4f0985798dddb45dec8d99d91`

The 2026-12-10 verification passed the full replay in both editions. The English run also passed 24 component cases for progress, storage, payoff and replay. The explicit all-routes check failed on the 53 recorded gaps.

## Native Hard rerun

Collected from `2611da062f2d121eaed833e13a2ef243c9727f2d` on 2026-12-10. The [Hard replay](hard-replay.zip) retains the plans, original PGNs, ledgers and derived results. The fixed catalog and opening families make this a repeat measurement for the same scope.

The catalog has 24 first-move misses and 53 incomplete routes. The archive's `puzzles/gaps.csv` lists the first unaccepted move for each incomplete route.

| Chapter | Catalog | First move | Complete route |
|---|---:|---:|---:|
| Mate in one | 500 | 500 | 500 |
| Mate in two | 300 | 300 | 300 |
| Mate in three | 200 | 200 | 200 |
| Tactics | 100 | 95 | 87 |
| Training | 114 | 95 | 76 |
| Intermezzo | 24 | 24 | 22 |

Hard played 24 games in 12 color pairs against the 1,500 anchor. 15 wins, 5 losses and 4 unfinished games give a relative Elo of 1,691 (95% interval 1,442–1,917). The opening families were reused and the interval is wide.

**Archive SHA-256** `73e05f23178772de95b4eefef46dbcfc0c15725df399735db6b1e6fe7f4662df`

## Native mate defenses

`NativeMateDefenseBenchmarkTest` passed on the Romanian source `c5ffc4e9105c73183e0a8a42927d8fba1aebd766` on 2026-12-10. It checked all 1,000 mate puzzles, 2,236 Hard decisions, 1,236 defensive branches and 1,500 terminating lines. The separate [mate evidence](mate-defense.md) preserves the earlier source-bound receipt.

## Anchor pilot and Lite final

| Collection | Recorded outcome | Evidence |
|---|---|---|
| Four-profile anchor pilot | 16 planned games replayed. The pilot selected 256 nodes for Basic and 250,000 for Lite. | [Pilot replay archive](anchor-pilot-replay.zip) |
| Basic and Lite anchor final | 76 final games replayed under the pilot settings. | [Anchor final](anchor-final.md) |
| Stockfish Lite final | 40 final games and 12 pilot and fallback games replayed. | [Lite final archive](lite-final-replay.zip) |

On 2026-12-10 the interrupted anchor game resumed at ply 77 and drew by repetition at ply 133. The original trace ends after `isready` without `readyok`. The Lite final trace acknowledged readiness and progressed to 110,471 nodes before the `bestmove` deadline. Both positions returned legal moves when continued from their recorded histories. The offline collector allowed 120 seconds for readiness and 900 seconds for the opponent search, with the original node budgets.

The pilot archive retains both colors, the exact resumed prefix, the original timeout and the replayed selection. The two selected settings resolved three of four games and scored 50% in the resolved games. Those are pilot outcomes. The separate anchor final uses the sealed selection and keeps its estimate with its own cohort.

**Pilot archive SHA-256** `608e31a4da6a268ccd745cdb35944a5d8c259dad4eaef5dd85199682c65c9871`

The separate Lite final finished on 2026-12-11. Its 20 color pairs produced 7 wins, 11 draws, 6 losses and 16 capped games at 240 plies. The published plan uses desktop Stockfish at nominal UCI_Elo 3190 with 4,000,000 requested nodes and Lite at 200,000. The 24 games with a board result give a relative Elo of **3204** with a descriptive 95% interval of **3027–3411** across 3 opening clusters.

The archive contains the 16 original final results, all 24 remaining results, the pilot and fallback, and the original Lite timeout trace. The four started games with missing results continued from their recorded histories or planned opening when the ledger was empty. After VM restarts, games continued from the last saved move. Original prefix bytes and results were checked before the final replay. The declared 46 earlier attempts remain in the policy budget. Their original ledgers were unavailable for replay.

**Lite final archive SHA-256** `45ef5e0a5c5d753fe3cfb1f499009ab082ae310ffbe6fb7892ed9c2fe6173954`

The pilot and the standalone Lite archives include the replay source and results in `receipts/`.

## Replay the collection

Extract the archive into a temporary directory. Run the existing [calibration replay suite](../../../docs/testing/engine/calibration/four-profile-calibration.md#replay-and-evidence) with its root as `chess.fourProfiles`. That replay checks legal history, recorded choices, ratings and puzzle verdicts. The [puzzle verification guide](../../../docs/testing/engine/puzzles/verification.md) covers progress, rewards and replay in the app.
