# Native Hard progress: steps and decisions

## Overview

Start from the open criterion. Reproduce the actual decision, test one change and record the smallest evidence that can settle the question. [Open feedback](../../../feedback/hard.md) · [Measurement protocol](../../hard-ab-elo.md) · [Stockfish Lite ownership](../../../feedback/stockfish-web.md)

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

- [HardDocumentationTest](../../../../atf-tests/src/test/java/ro/atf/chess/governance/ai/HardDocumentationTest.java)
- [HardConfirmationCoverageTest](../../../../atf-tests/src/test/java/ro/atf/chess/engine/hard/confirmation/HardConfirmationCoverageTest.java)
- [HardRagGovernanceTest](../../../../atf-tests/src/test/java/ro/atf/chess/governance/ai/HardRagGovernanceTest.java)

</details>

## Working baseline

Freeze the live public route and identify every experimental arm. Keep parent and candidate on the same starts, cache and budget accounting. Give a budget change its own experiment. [Runtime and candidate contract](../../../board/hard-candidates.md)

| Need | Reference |
|---|---|
| Establish the comparison budget and reference | [Paired-games protocol](../../hard-ab-elo.md) |
| Trace a reply beyond the displayed line | [Search frontier verification](native-forcing-frontier.md) |
| Check whether the catalog goal is sound | [Puzzle curation and control](../puzzles/pawn-race.md) |
| Verify a gain in reused work | [Cache reuse](hard-cache-reuse.md) |

## Execution order

| Step | Evidence to collect |
|---|---|
| 1 · Verify audit integrity | Verify the original fixture and digest. Omit a newly introduced receipt field only when null and preserve any observed new value. Keep the failing and corrected Extent assertions. |
| 2 · Qualify an exact optimization | Compare legal move order, decisions, PVs, depth and charging. Alternate arm order in fresh warmed JVMs. Include both dense and sparse controls. |
| 3 · Reproduce the first playing failure | Compare roots at a shared horizon. Record generation, order, completed roots, bounds, reply and cost. Distinguish an isolated root result from the actual full decision. |
| 4 · Test one general mechanism | Add the nearest counterexamples and compare on frozen independent families. Keep Basic and Advanced unchanged within a Hard-only scope. Measure conversion and defense through the recorded ending. |
| 5 · Turn verified losses into study data | Keep each source game and equivalent positions together. Use YAML for the general conditions, decisive defense, counterexample and oracle provenance. |
| 6 · Compare playing strength | After tactical and transfer admission, run the paired comparison under the measurement protocol. Report `NOT_MEASURED` when the resolved sample is insufficient. |

If a tactical check fails, revisit the original decision and its counterexamples before another paired campaign. [Reproduction and oracle procedure](../../native-diagnostics.md)

## Repeatable checks

| Direction | Question | Qualification |
|---|---|---|
| Speed | Where does the actual decision spend time or allocate memory? | Independent legality check, identical decision and work, repeatable CPU and wall-time measurements |
| Strength | Which legal reply or score changes the decision? | Typed bounds and legal lines, independent transfer, conversion and paired ΔElo with uncertainty |

Name each arm and keep the shared parent visible. Check any combination as a separate arm.

## Coach and learning journal

Stockfish Lite owns calculated coaching. The Native opponent owns its played move. Preserve both at the same legal checkpoint when a study claims complete coaching. [Coaching acceptance](../../../feedback/stockfish-web.md)

- **Before each played move.** Keep the actual actor, its decision and the original observations on both turns with full history and provider identity.
- **After the game.** Keep the complete final review. An offline oracle can independently compare free and played roots at a shared horizon. Record aborted or missing work with its own status.
- **For composed starts.** Store the initial FEN and subsequent move prefix. Recreate the position, including clocks and applicable repetition history, before joining an oracle phase.
- **Before learning admission.** Replay source, moves and observations against their receipt. Preserve alternative defenses and evidence boundaries. [Learning archive](../puzzles/learning-archive.md)

## Clean feedback and evidence

Keep the open criterion with its executable check. Publish the evidence that supports a reference baseline, confirms a live regression or qualifies the proposed change. Store the patches and original receipts for other trials in the external work archive. [Documentation and evidence lifecycle](../../documentation-lifecycle.md#evidence-storage-and-archived-paths)
