# Training 060 continuation

## Overview

Hard completes **114 of 114** Training exercises against the catalog's replies. The other 113 exercises retain the same decisions, search depths and node counts as the previous run.

| Check | Result |
| --- | --- |
| Native choices | Hard chooses `…Kf1` and plays the alternate route through `…Kxh3`. The route matches 23 plies from the fresh Stockfish Lite replay. |
| Material payoff | `…Kxh3` reaches the required gain. `Qxe3` is the only immediate reply that reduces it below the target, and `…Qxe3` restores it. |
| Independent verification | chess.js verifies the continuation and the unchanged catalog fingerprint. A version that ends before securing the gain is rejected. |
| Progress | The alternate position and pending reply survive reopening. The original route remains playable and the exercise awards points once. |

The engine search is the same as in the paired Elo measurement. The catalog now plays the verified continuation and credits its demonstrated payoff. [Prior calibration and paired Elo](hard-training-conversion.md)

[Native route and catalog result](training-060-continuation.json) · [Native component](../../../atf-tests/src/test/java/ro/atf/chess/engine/hard/puzzle/NativeHardMaterialFinishTest.java) · [Compiled Web check](../../../web/tests/study/lessons/study-quests-worker.test.mjs)
