# Decision-local Native search reuse

[Stockfish lessons](hard-stockfish-lessons.md) · [Open priorities](../../../feedback/hard.md) · [Measurement protocol](../../hard-ab-elo.md)

## Scope and cache contract

```mermaid
flowchart LR
    accTitle: Decision-local cache reuse
    accDescr: A cache entry combines a search key and depth with an exact score or bound. Each visited hit consumes work.
    A["One Hard decision"] -->|pins| B
    B["Key and depth"] -->|stores| C
    C["Exact score or bound"] -->|reuses| D["Charged reuse"]
```

<details>
<summary><strong>Legend — Reuse inside a decision</strong></summary>

- Context includes history, remaining depth and frontier semantics.
- Use an exact value or a bound sufficient for the requested window.
- Every visited hit still consumes work.

</details>

<details>
<summary><strong>References — code and checks</strong></summary>

- [HintFrontierTest](../../../../atf-tests/src/test/java/ro/atf/chess/engine/coaching/regression/HintFrontierTest.java)
- [NativeMinimaxWindowTest](../../../../atf-tests/src/test/java/ro/atf/chess/engine/hard/search/NativeMinimaxWindowTest.java)

</details>

A candidate may share a bounded cache between the ordinary Hard search and its confirmations within one decision. Compare reuse enabled and disabled with the same compiled code and search policy.

| Contract | Retained evidence |
|---|---|
| Lifetime | One Hard decision |
| Owner | Root, history, quiet clock, repetition and opening context |
| Key | Position, rights and en passant, depth, mate distance, objective, extensions and frontier |
| Entry | `EXACT`, `LOWER` or `UPPER` |
| Work | Every visited hit counts toward the inherited ceiling |

- **Comparison.** Keep budget, evaluation and repertoire fixed. Basic and Advanced stay independent of this table.
- **Window.** Reuse a bound only when it answers the requested window. The displayed PV requires its own evidence.
- **Interrupted search.** Completed children can remain usable. Admit only complete frames. Reuse across positions or games would require separate history and mate-distance normalization.

The source references are Stockfish 19's [transposition contract](https://github.com/official-stockfish/Stockfish/blob/sf_19/src/tt.h) and [search implementation](https://github.com/official-stockfish/Stockfish/blob/sf_19/src/search.cpp). Their ideas motivate the experiment; their pruning constants and deeper-horizon values are not copied as certified Chess Lab answers.

## Qualification

Compare enabled and disabled reuse under the same runtime policy. Keep legal move order, selected move, completed depth, principal variation and charged work visible across both runs. Include warm, cold and interrupted searches, plus an independent small-tree reference.

Use a single capacity for search and proof work. A separate proof must account for entries already occupying shared storage. Basic and Advanced remain controls when the change applies to Hard. [Runtime and candidate contract](../../../board/hard-candidates.md)

To claim a speed improvement, repeat CPU and wall-time measurements on fresh runs in both dense and sparse positions. If decisions change, apply the independent transfer and paired game protocol for strength. [Hard improvement process](hard-progress.md)
