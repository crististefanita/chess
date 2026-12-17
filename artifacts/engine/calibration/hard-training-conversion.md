# Hard Training conversion

## Overview

Hard solves **113 of 114** Training exercises, compared with **80 of 114** on the previous published revision.

| Exercise | Verified result |
| --- | --- |
| Training 060 | Hard independently chooses `…Kf1` after comparing king escapes and the queen block at six plies. It wins the continuation against Stockfish Lite in 55 plies. The catalog still follows its authored line at that step. |
| Training 081 | `…fxe1=B` and `…fxe1=R` reach the same position after `Rxe1`. The material finish is credited and the saved replay keeps the bishop promotion. |
| Training 084 | `Bxc4+` takes the same queen one move earlier and retains the required material against every legal reply. Hard wins the fresh continuation against Stockfish Lite in 195 plies. |

Against `origin/main` at `3beb3a09`, Hard scores **9 wins, 4 draws and 7 losses**. The paired estimate is **+35 Elo** with a 95% interval of **0 to +89**. Ten opening positions are played with both colors and all 20 games finish within the 220-ply cap.

Stockfish Lite searches 250,000 nodes per reply in the conversion replays. The catalog follows its published defenses and records whether each exercise reaches an accepted finish.

[Replay and measurements](hard-training-conversion.json) · [Native decision checks](../../../atf-tests/src/test/java/ro/atf/chess/engine/hard/puzzle/NativeHardMaterialFinishTest.java) · [Payoff and restore checks](../../../atf-tests/src/test/java/ro/atf/chess/puzzle/study/QuestForcedPayoffTest.java)
