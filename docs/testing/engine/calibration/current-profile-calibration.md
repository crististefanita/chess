# Native profiles: the shared reference

[Engine calibration](README.md) · [Native baseline evidence](../../../../artifacts/engine/calibration/README.md)

## At a glance

Basic, Advanced and Hard play both colors from the same starting positions against one configured reference opponent. Holding those conditions fixed makes the three Native profiles easier to compare.

```mermaid
flowchart LR
    accTitle: How Native profiles are compared
    accDescr: Shared opening positions produce paired games with reversed colors against the same anchor. A separate coaching sample preserves hints and review.
    A["Shared openings"] -->|pair colors| B["Native games"]
    B -->|summarize| C["Relative rating"]
    B -->|preselect| D["Coaching sample"]
```

<details>
<summary><strong>Legend — Shared reference and coaching sample</strong></summary>

- The desktop reference plays the opponent. Stockfish Lite provides hints and review for a sample selected before play.
- Finished games determine the central estimate. Unfinished games remain visible in the sensitivity analysis.
- Catalog replay can show where a profile missed a move. A change to the catalog can change the total independently of how the profile plays.

</details>

<details>
<summary><strong>References — Rating and replay</strong></summary>

- [Rating calculation](../../../../atf-tests/src/test/java/ro/atf/chess/calibration/rating/AiProfileRating.java)
- [Evidence reader](../../../../atf-tests/src/test/java/ro/atf/chess/calibration/observations/AiProfileEvidence.java)

</details>

## When to use each result

| Question | Appropriate evidence |
|---|---|
| How did the three profiles play against this anchor? | The source-bound Native baseline and its uncertainty |
| Does a code change improve strength? | A [paired candidate comparison](../../hard-ab-elo.md) on reserved positions |
| Is a game ready for study? | Original observations, complete coaching and review under the [admission contract](../puzzles/learning-archive.md) |

## Reproduce the baseline

1. Freeze the source, policies, binaries and opening roster before play. Preselect games that will receive coaching.
2. Keep the original decisions, UCI exchanges and PGNs. A technical continuation starts from the exact prefix and records the new engine session separately.
3. Replay legal moves and terminal results, then recompute puzzle verdicts and the family-based interval. Preserve missing colors, duplicates or foreign records as audit failures and remember that an unfinished game contributes no resolved score.

[Rating checks](../../../../atf-tests/src/test/java/ro/atf/chess/calibration/rating/AiProfileRatingTest.java) · [Evidence reader](../../../../atf-tests/src/test/java/ro/atf/chess/calibration/observations/AiProfileEvidence.java) · [Four-profile method](four-profile-calibration.md)
