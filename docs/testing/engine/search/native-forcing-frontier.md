# Verifying a line at the search frontier

[Native diagnostics](../../native-diagnostics.md) · [Puzzle verification](../puzzles/hard-puzzle-study.md)

## Scope

A search can find the right first move and still end its explanation before a decisive reply. Replay the displayed line before checking the depth at which the engine stopped.

```mermaid
flowchart LR
    accTitle: Check the last position in a line
    accDescr: Replay the variation. If it ends in check, inspect the legal answers. Verify any change on fresh positions.
    A["Displayed line"] -->|replay| B["Last position"]
    B -->|if in check| C["Legal answers"]
    C -->|compare| D["Independent check"]
```

<details>
<summary><strong>Legend — legality and depth</strong></summary>

- The last position includes the original move history, side to move and applicable rules.
- In check, enumerate every legal evasion, including quiet moves. A legal reply can refute the displayed continuation even when the first move is sound.
- For a search change, charge the extra work to the tested budget and keep incomplete iterations visible.

</details>

<details>
<summary><strong>References — component checks</strong></summary>

- [NativeFrontierRegressionTest](../../../../atf-tests/src/test/java/ro/atf/chess/engine/tactics/frontier/NativeFrontierRegressionTest.java)
- [TacticalFrontierCheckTest](../../../../atf-tests/src/test/java/ro/atf/chess/engine/tactics/frontier/TacticalFrontierCheckTest.java)

</details>

## Qualification

Compare roots at the same completed depth, then check the continuation against free replies with an independent engine. Use both colors and preserve a sound sacrifice and a quiet defense as controls. Check the original puzzle source and its stated goal if a legal continuation disagrees with the catalog. [Native diagnostics](../../native-diagnostics.md#exchange-at-the-nominal-horizon) · [Puzzle curation](../../../board/quest-curation.md)

Treat first-move correctness, complete routes and playing strength as separate outcomes. Confirm transfer on new families before drawing a conclusion from paired games. [Paired method](../../hard-ab-elo.md)
