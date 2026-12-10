# Native Hard progress: steps and decisions

## Overview

Start from the open criterion. Reproduce the actual decision, test one change and record the smallest evidence that can settle the question. [Open feedback](../feedback/hard.md) · [Measurement protocol](hard-ab-elo.md) · [Stockfish Lite ownership](../feedback/stockfish-web.md)

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":20,"padding":8}}}%%
flowchart LR
    accTitle: Choose the smallest experiment that answers the question
    accDescr: Follow the evidence from reproducing a decision to an exact speed comparison or a paired strength comparison.
    A["Current priority"] -->|reproduce| B["Reproduced decision"]
    B -->|profile| C["Exact optimization"]
    B -->|isolate| D["Strength hypothesis"]
    C -->|verify| E["Parity and cost"]
    D -->|qualify| F["Transfer and games"]
    E -->|publish| G["Evidence and verdict"]
    F -->|publish| G
```

<details>
<summary><strong>Legend — Choose the smallest experiment that answers the question</strong></summary>

- Reproduce the live decision and its first relevant failure before choosing a change.
- An exact optimization needs parity and repeatable cost improvement. A behavior change needs transfer and game evidence.
- Close feedback only for the criterion demonstrated by its source-bound receipt.

</details>

<details>
<summary><strong>References — source and checks</strong></summary>

- [HardDocumentationTest](../../atf-tests/src/test/java/ro/atf/chess/governance/ai/HardDocumentationTest.java)
- [HardConfirmationCoverageTest](../../atf-tests/src/test/java/ro/atf/chess/engine/hard/confirmation/HardConfirmationCoverageTest.java)
- [HardRagGovernanceTest](../../atf-tests/src/test/java/ro/atf/chess/governance/ai/HardRagGovernanceTest.java)

</details>

## Working baseline

Freeze the live public route and identify every experimental arm. Keep parent and candidate on the same starts, cache and budget accounting. Give a budget change its own experiment. [Runtime and candidate contract](../board/hard-candidates.md)

<details>
<summary><strong>Prior studies and how to reuse them</strong></summary>

| Study | Reuse |
|---|---|
| [Three-profile calibration](engine/calibration/current-profile-calibration.md) | Interpret the relative anchor and replay scope for its frozen cohort. |
| [Continuation copies](engine/search/hard-continuation-copies.md) · [Catalog curation](engine/puzzles/pawn-race.md) | Check whether a missed line is an engine failure or an invalid training target. |
| [Selective repair](engine/search/hard-selective-repair.md) | Read the paired result together with its extra cost and transfer limits. |
| [Cache reuse](engine/search/hard-cache-reuse.md) | Check history, typed bounds and charged work under its own matched comparison. |
| [Checked forcing frontier](engine/search/native-forcing-frontier.md) | Keep first-move correctness separate from the verified continuation. |
| [Candidate variants](engine/search/hard-current-variants.md) | Read A3 as a search-key experiment with parity and an incomplete performance case on dense positions. |

</details>

## Execution order

| Step | Evidence to collect |
|---|---|
| 1 · Repair audit integrity | Verify the original fixture and digest. Omit a newly introduced receipt field only when null and preserve any observed new value. Keep the failing and corrected Extent assertions. |
| 2 · Qualify an exact optimization | Compare legal move order, decisions, PVs, depth and charging. Alternate arm order in fresh warmed JVMs. Include both dense and sparse controls. |
| 3 · Reproduce the first playing failure | Compare roots at a shared horizon. Record generation, order, completed roots, bounds, reply and cost. Distinguish an isolated root result from the actual full decision. |
| 4 · Test one general mechanism | Add the nearest counterexamples and compare on frozen independent families. Keep Basic and Advanced unchanged within a Hard-only scope. Measure conversion and defense through the recorded ending. |
| 5 · Turn verified losses into study data | Keep each source game and equivalent positions together. Use YAML for the general conditions, decisive defense, counterexample and oracle provenance. |
| 6 · Compare playing strength | After tactical and transfer admission, run the paired comparison under the measurement protocol. Report `NOT_MEASURED` when the resolved sample is insufficient. |

When a tactical guard fails, any match with that legal candidate remains diagnostic. After three failed variants of the same mechanism, revisit the evidence or choose another confirmed loss family. [Reproduction and oracle procedure](native-diagnostics.md)

## The two directions after A3

| Direction | Question | Qualification |
|---|---|---|
| Speed | Where does the actual decision spend time or allocate memory? | Independent legality check, identical decision and work, repeatable CPU and wall-time measurements |
| Strength | Which legal reply or score changes the decision? | Typed bounds and legal lines, independent transfer, conversion and paired ΔElo with uncertainty |

Name each arm and keep the shared parent visible. Check any combination as a separate arm.

## Coach and learning journal

Stockfish Lite owns calculated coaching. The Native opponent owns its played move. Preserve both at the same legal checkpoint when a study claims complete coaching. [Coaching acceptance](../feedback/stockfish-web.md)

- **Before each played move.** Keep the actual actor, its decision and the original observations on both turns with full history and provider identity.
- **After the game.** Keep the complete final review. An offline oracle can independently compare free and played roots at a shared horizon. Record aborted or missing work with its own status.
- **For composed starts.** Store the initial FEN and subsequent move prefix. Recreate the position, including clocks and applicable repetition history, before joining an oracle phase.
- **Before learning admission.** Replay source, moves and observations against their receipt. Preserve alternative defenses and evidence boundaries. [Learning archive](engine/puzzles/learning-archive.md)

## Clean feedback and evidence

Keep open criteria in feedback and durable mechanisms in their owning guide or executable fixture. Record the disposition of a rejected variant with its evidence. Close a criterion after its source-bound checks pass.

Under the external `SAH_STUDY_ROOT`, keep a study index, Extent with original assertions, and the PGN or journal needed for replay. Keep a separate log when it adds evidence that Extent does not contain. Record imported evidence with its original run identity.
