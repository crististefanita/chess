# Four playing profiles: Elo and puzzle calibration

[Engine calibration](README.md) · [Retained measurement evidence](../../../../artifacts/engine/calibration/README.md)

## At a glance

Chess Lab offers **Basic**, **Advanced**, **Hard** and **Stockfish Lite**. The first three use the built-in Java opponent. Stockfish Lite follows the Hard opening repertoire and then plays with a pinned Stockfish engine.

| Reader's question | What to look at |
|---|---|
| How well does a profile play a full game? | Paired games against a configured reference opponent |
| How well does it solve an exercise? | First accepted move and completion of the catalog route |
| Can I verify a published figure? | Exact source, settings and original records in the evidence index |

## How games become a rating estimate

An **anchor** is a reference opponent whose settings are fixed for the test. The estimate describes how a profile plays against that anchor under those conditions.

```mermaid
flowchart LR
    accTitle: How paired games become a rating estimate
    accDescr: Fixed settings produce games with reversed colors. Replay separates finished from unfinished games for the estimate.
    A["Fixed settings"] -->|set up| B["Both colors"]
    B -->|play| C["Original records"]
    C -->|replay| D["Finished games"]
    D -->|estimate| E["Relative Elo"]
    C -->|keep separate| F["Unfinished games"]
```

<details>
<summary><strong>Legend — From games to Elo</strong></summary>

- **Both colors.** Each profile plays the same opening with White and Black. Related starts stay together when calculating uncertainty.
- **Unfinished games.** A game stopped at the agreed move limit remains unfinished. Sensitivity shows how the estimate changes if all such games count as losses or all count as wins.
- **Relative Elo.** Use the interval with the estimate. A clean sweep makes the estimate unbounded. Each anchor and budget defines its own comparison, and human ratings use a different scale.

</details>

<details>
<summary><strong>References — Games and estimation</strong></summary>

- [Game collector](../../../../atf-tests/src/test/java/ro/atf/chess/calibration/FourProfileMeasurement.java)
- [Rating calculation](../../../../atf-tests/src/test/java/ro/atf/chess/calibration/rating/AiProfileRating.java)

</details>

## How a puzzle is checked

The player sees the chess position and chooses a move before the checker reads the solution. The report counts first moves and completed catalog routes separately.

```mermaid
flowchart LR
    accTitle: How a puzzle move is checked
    accDescr: The player chooses before the catalog checks the move. An accepted move advances along the catalog route. A different move ends the attempt for separate inspection.
    P["Puzzle position"] -->|player picks| M["Recorded move"]
    M -->|then check| C{"Catalog accepts?"}
    C -->|yes| N["Next stage or done"]
    C -->|no| S["Stop and inspect"]
```

<details>
<summary><strong>Legend — From a move to a puzzle verdict</strong></summary>

- **First move.** Count the decision made from the starting position.
- **Full route.** Count completion along the defenses in the catalog. A proof against every legal defense needs its own check.
- **Different move.** Keep the exact position and the moves already played. An independent engine can help decide whether the move lost value or offered a sound alternative to the catalog route.

</details>

<details>
<summary><strong>References — Puzzle replay</strong></summary>

- [Prefix and verdict verification](../../../../atf-tests/src/test/java/ro/atf/chess/calibration/FourProfileEvidenceTest.java)

</details>

## Separate anchor refresh

A short pilot can tell whether a reference opponent is suitable. The main measurement uses different opening starts and the anchor selected by the pilot.

- Fix the pilot, fallback, game limit and main roster before play. Count every attempt against the declared budget.
- Choose the anchor using pilot results alone. Require enough finished games and a score away from both extremes.
- Report the main results separately. An inadequate pilot calls for a recorded stop under the plan.

[Anchor selection rules](../../../../atf-tests/src/test/resources/anchor-refresh.yaml) · [Stockfish's explanation of engine Elo](https://official-stockfish.github.io/docs/stockfish-wiki/Stockfish-FAQ.html#the-elo-rating-of-stockfish)

## Replay and evidence

Keep collections in a separate study directory. Save the source identity, rules, openings, move records, game scores, unfinished games and original reports together. Replay checks whether the saved observations support the reported figures.

| Claim | Verification |
|---|---|
| Games, ratings and puzzle verdicts match the collection | [Four-profile replay suite](../../../../atf-tests/src/test/java/ro/atf/chess/suites/FourProfileCalibrationSuite.java) |
| The pilot selected the right anchor and stayed separate | [Anchor replay suite](../../../../atf-tests/src/test/java/ro/atf/chess/suites/AnchorCalibrationSuite.java) |
| Lite returned a playable move or exact analysis | [Lite opponent contract](lite-opponent.md) |
| Release checks have matching receipts | [LangGraph release review](../../../release/README.md#langgraph-pilot) |

<details>
<summary><strong>Replay a retained collection</strong></summary>

Extract the [portable calibration collection](../../../../artifacts/engine/calibration/four-profile-replay.zip) to a temporary directory and point `$evidence` to its root. Assemble the [separate anchor collection](../../../../artifacts/engine/calibration/anchor-final.md#replay) and point `$anchorEvidence` to its measurement directory. Write each report to a unique path in an external work directory, such as a subdirectory of `$env:TEMP`.

```powershell
mvn -o -B -ntp -pl atf-tests test '-Dtest=FourProfileCalibrationSuite' `
  "-Dchess.fourProfiles=$evidence" "-Dchess.extent=$report"
mvn -o -B -ntp -pl atf-tests test '-Dtest=AnchorCalibrationSuite' `
  "-Dchess.anchorRefresh=$anchorEvidence" "-Dchess.extent=$anchorReport"
```

For a new collection use [FourProfileMeasurement](../../../../atf-tests/src/test/java/ro/atf/chess/calibration/FourProfileMeasurement.java) or [AnchorCalibration](../../../../atf-tests/src/test/java/ro/atf/chess/calibration/anchor/AnchorCalibration.java), with the playing classes and engine binaries prepared and fixed before collection. Continue an interrupted game only under the documented exact-prefix rule and retain its original attempt.

</details>

A replay verifies the collection. A strength improvement requires a [paired candidate comparison](../../hard-ab-elo.md). Android and Web execution have their own [test evidence](../../README.md).
