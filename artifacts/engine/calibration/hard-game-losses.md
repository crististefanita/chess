# Hard game-loss audit

## Scope

From the [retained Hard league](hard-replay.zip), audit all five defeats and their opposite-color games. Screen 522 Hard moves at Stockfish depth 11. For the first confirmed case in each game, compare the free root and the played root from the full legal history at cold depths 17 and 19. Confirmation requires an expected-score loss of at least 150‰ at both checks. The first confirmed case depends on the screen.

## What the games show

| Game | Played move | Stockfish reference | Loss at H17 / H19 |
|---|---|---|---:|
| Alekhine, Hard White | `c1e3` | `f2f3` | 1,000 / 1,000‰ |
| Petroff, Hard White | `e4e5` | `b1c3` | 658 / 655‰ |
| Pirc Austrian, Hard Black | `c8d7` | `c6b4` | 324.5 / 287‰ |

All ten games supplied a confirmed case. This includes three wins and two unfinished comparison games. Every recorded Hard decision finished at depth five. The preferred H19 move was absent from nine returned Native rankings. In Pirc, three roots tied at 104 and all had zero previous visits. The activity tie-break chose `c8d7` with activity 12 over `c6b4` with activity 0. For the other cases, trace root generation, bounds and legal replies to see how the alternative was evaluated.

## Search budget experiment

Raising the base extra-node allowance from 100,000 to 200,000 kept the 200,000 maximum. Across ten reproduced positions it changed 0 moves. A change of at least 50‰ in the same direction at both oracle horizons gave 0 improvements and 0 regressions. Total charged extra nodes went from 1,526,975 to 1,893,161 (24.0%). This is a position-level budget experiment.

The priority is an instrumented equal-horizon comparison of the played root and the strongest live alternative, with the original history intact. Petroff and Alekhine give forcing-reply cases. Pirc gives a tied-root case. Preserve the rook controls and measure transfer on held-back families before a direct paired match. [Native diagnostic procedure](../../../docs/testing/native-diagnostics.md) · [Stockfish 19 search](https://github.com/official-stockfish/Stockfish/blob/sf_19/src/search.cpp) · [Fishtest match modeling](https://official-stockfish.github.io/docs/fishtest-wiki/Fishtest-Mathematics.html#engine-match-modeling)

## Replay

The [audit archive](hard-loss-study.zip) keeps the screen, original H17/H19 UCI exchanges, the two Native budget observations and the grading sources. It links to the original Hard league by SHA-256. Restore both ZIPs to a temporary directory. Compile the Java files under `receipts/` with the Chess Lab test runtime. Run `ro.atf.chess.calibration.HardLossStudy replay <hard-league-directory> <analysis-directory>` and `ro.atf.chess.calibration.HardBudgetProbe replay <analysis-directory>`. `ro.atf.chess.calibration.PircTieTrace <hard-league-directory> <analysis-directory>` verifies the archived tie. The H11 screen guides selection. The H17/H19 checks replay from their raw UCI records. [Stockfish UCI options](https://official-stockfish.github.io/docs/stockfish-wiki/UCI-Protocol-and-Stockfish-Commands.html)

**Archive SHA-256** `b87169f8f56be2c3eace9966bed7e210b07e7ab7072bde305fbbdcabc555d3eb`
