# Training material payoff

## Overview

A capture can finish a material puzzle before the last move of the reference line. The capture must secure the full gain even after the opponent replies.

| Exercise | Capture played by Hard |
| --- | --- |
| Training 038 | Bxf3 |
| Training 059 | Qxb5 |
| Training 114 | Kxf8 |

Hard solves **79 of 114** Training exercises, up from **76 of 114**. The move choices in the catalog are identical across the two runs. For Training 059, the component test checks every legal reply and restores the actual capture from saved progress.

[Catalog comparison](training-material-finish.json) · [Component test](../../../atf-tests/src/test/java/ro/atf/chess/engine/hard/puzzle/NativeHardMaterialFinishTest.java)
