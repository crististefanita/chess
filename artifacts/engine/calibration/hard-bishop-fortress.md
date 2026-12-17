# Hard bishop fortress

## Overview

In this final position from Training 081, Black needs to keep the outside pawn and prevent White from exchanging it into a draw. Hard now considers the quiet bishop move that prepares a capture on b3.

```mermaid
flowchart LR
    accTitle: The bishop prevents the corner fortress
    accDescr: The king move leaves a drawing pawn exchange. The bishop move covers the exchange and protects the winning endgame.
    King["King moves to e3"] -->|allows| Exchange["White can draw with b3"]
    Bishop["Bishop moves to d5"] -->|covers| Capture["The bishop can take on b3"]
```

<details>
<summary><strong>Legend — the two plans</strong></summary>

- **King move.** In the seven-piece tablebase, b3 is the only drawing defence after Ke3.
- **Bishop move.** Bd5 is the only winning move in the starting position. After b3, the a-pawn protects the bishop's capture.

</details>

| Check | Result |
| --- | --- |
| Fresh Stockfish Lite replay | Hard chooses Bd5 and converts the endgame in 37 plies. The earlier engine chose Ke3 and won in 145 plies. Lite searches 250,000 nodes per move in both games. |
| Transfer | Hard finds the same defence when the files, colours, or both are reversed. |
| Search budget | The engine compares each tied king move at the same depth and charges the extra work to Hard's existing node allowance. |
| Training catalog | Both versions solve 76 of the 114 authored lines and make the same recorded choices throughout the catalog. |
| Paired Elo | The candidate scores 7 wins, 4 draws and 7 losses against `origin/main`. Both games in the remaining pair reached the ply cap. The estimate across the nine completed pairs is 0 Elo. |

[Replay and position checks](hard-bishop-fortress.json) · [Component test](../../../atf-tests/src/test/java/ro/atf/chess/engine/hard/puzzle/NativeHardBishopCornerDefenceTest.java)
