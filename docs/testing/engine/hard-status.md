# How Native Hard is evaluated

[Engine checks](README.md) · [Retained Hard studies](../../../artifacts/engine/calibration/README.md)

## At a glance

A puzzle can expose a missed idea, an engine comparison can help explain it, and paired games can estimate the effect on playing strength. Each question needs its own evidence.

```mermaid
flowchart LR
    accTitle: How Hard improvements are evaluated
    accDescr: Puzzle and game records identify a position, an independent engine helps explain the decision, and new positions and paired games test a candidate change.
    A["Puzzle or game"] -->|find a case| B["Original position"]
    B -->|compare| C["Engine analysis"]
    C -->|test transfer| D["New positions"]
    D -->|measure| E["Paired games"]
```

<details>
<summary><strong>Legend — From a missed idea to a measured change</strong></summary>

- Preserve the position, the rules that apply and the moves leading to it. Position and move history can each affect the verdict.
- Treat the independent engine's analysis as a second observation. Keep its limits and settings with the finding.
- Require new positions and adversarial replies before claiming transfer. A strength claim uses paired games and their uncertainty.

</details>

<details>
<summary><strong>References — Puzzle and proof</strong></summary>

- [Hard puzzle study](../../../atf-tests/src/test/java/ro/atf/chess/engine/hard/puzzle/HardPuzzleStudyBenchmarkTest.java)
- [Mate defense proof](../../../atf-tests/src/test/java/ro/atf/chess/engine/hard/puzzle/NativeMateDefenseBenchmarkTest.java)

</details>

## Puzzle results

Catalog replay records the first accepted move, the written route and the accepted stages. Material puzzles and mate puzzles can behave differently, so inspect them separately. Use the [puzzle study](puzzles/hard-puzzle-study.md) for proof against free defenses and independent oracle checks.

## Relative Elo snapshot

Read each retained estimate with its anchor, source and unfinished games in the [evidence index](../../../artifacts/engine/calibration/README.md). The [shared Native reference](calibration/current-profile-calibration.md) explains the comparison. The [paired protocol](../hard-ab-elo.md) defines how to evaluate a candidate.

## First confirmed losses in the retained league

Use a completed game and its original move history to locate the first decision whose loss persists under independent checking. Preserve the alternatives and the reasons for the diagnosis. Choose new work through the [Hard promotion gates](../../feedback/hard.md).

## Bounded queen-reply verification

The queen-reply control checks whether a promising line survives a free reply. The [component check](../../../atf-tests/src/test/java/ro/atf/chess/engine/tactics/queen/HardQueenReplyTest.java) includes weaker alternatives, malformed policy and changed context. The evidence index carries the original study verdict.

## Evidence and next study

Keep the producer identity, position, limits and complete observation history with each study. A runtime change needs a chess principle that survives counterexamples and previously reserved opening families.

## Qualified outside-pawn race

The [outside-pawn contract](puzzles/pawn-race.md) explains why the far pawn matters and follows its defense through the catalog payoff. Independent reply proof and ordinary Hard play answer different questions.
