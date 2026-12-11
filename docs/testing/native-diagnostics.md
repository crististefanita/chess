# Native Hard diagnostics

Use this procedure to diagnose a decision on current Native Hard. Check [open acceptance criteria](../feedback/hard.md) and follow the [paired-game protocol](hard-ab-elo.md) for playing strength.

## Reproduce the decision

1. Replay the legal prefix and keep repetition, turn and rule state. Freeze the source, runtime policy, root order, cache and total allowance for the comparison.
2. Trace the played move and a competing root at the same horizon. Record whether each relevant reply was generated, reached, interrupted or completed. Keep its window, bound, principal line and cost.
3. For an evaluation hypothesis, compare the same completed leaf positions first. For an ordering hypothesis, change only order and measure which comparisons complete within the original allowance.

## Native recapture frontier

Let `s` be the state after the last legal move `m` and `q` its destination. The trigger `P(s,m)` requires an occupied capture target and a reply side outside check. The king-file ray must contain the allied king and knight followed by an opposing rook or queen, with no piece between them.

Search at most one extra ply from `R(s,q)` and charge its visits to the original allowance. Keep the nominal horizon in the report. Cache an exact recapture value under a key that includes `q`. An ordinary leaf has no capture target. [Definitions of the frontier](../board/ai-quality.md#search-frontier-and-exchange-evaluation)

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":20,"padding":8}}}%%
flowchart LR
    accTitle: Native recapture frontier
    accDescr: The file-pin predicate selects legal recaptures and the remaining budget determines whether the iteration completes.
    Horizon["Horizon h"] -->|tests| Pin{"Pin trigger P?"}
    Pin -->|no| Leaf["Ordinary leaf"]
    Pin -->|yes| Capture["Recaptures on q"]
    Capture -->|uses visits| Complete{"Complete?"}
    Complete -->|yes| Bound["Score or bound"]
    Complete -->|no| Last["Last iteration"]
```

<details>
<summary><strong>Legend — scope, budget and completion</strong></summary>

- **Predicate P** checks the capture, the king-file ray and the reply side.
- **Square q** limits the extra ply to legal recaptures on the capture destination.
- **Exact cache** shares the configured capacity across frontier and ordinary entries. A hit still consumes its visit.
- **Completion** determines what the search can retain within the shared allowance.

</details>

<details>
<summary><strong>References — source and checks</strong></summary>

- [NativeHardFilePinTest.java](../../atf-tests/src/test/java/ro/atf/chess/engine/tactics/queen/NativeHardFilePinTest.java)
- [NativeHardQueenFileTest.java](../../atf-tests/src/test/java/ro/atf/chess/engine/tactics/queen/NativeHardQueenFileTest.java)

</details>

## Ordering at a shared horizon

At H5, reuse the stored reply to order the first two levels below a root move when the side to move at the root has a knight pinned on the king’s file. Compare the stored reply with the generated legal moves. If there is a match, explore it first. The stored move contributes no score or bound.

Count each root only after its search returns a score or a valid bound. Keep total legal roots and completed comparisons together for each horizon. An early cutoff supplies a typed bound. Budget interruption keeps the last eligible result under the existing stability rule.

Qualify fixed and adaptive search separately at the same cache capacity. Require both colors, independent families, rook controls and cold WDL checks for changed choices. [Executable review](../../atf-tests/src/test/java/ro/atf/chess/engine/tactics/frontier/NativeFrontierWitnessTest.java)

For tied moves, first re-search each move at the same depth with a fresh full window. If they still tie, test the next depth under the original allowance. Count a winner only when every tied move has an exact score or a bound that proves it cannot tie the winner. Record interrupted work and the later paired comparison. [Root-tie evidence](../../artifacts/engine/calibration/hard-root-ties.md)

Trace an unstable boundary capture through the legal reply, then replay the full published catalog before comparing paired strength. [Training frontier study](../../artifacts/engine/calibration/hard-training-frontier.md)

When extending ordering beyond the file-pin predicate, compare the cost of the same horizon before counting additional roots. Test reply order, root order and the budget extension separately. A preferred move is an ordering observation. The search must prove its score or bound in the current window. [Stockfish 19 move selection](https://github.com/official-stockfish/Stockfish/blob/sf_19/src/movepick.cpp)

## Independent oracle

Use cold free and forced searches of the exact history at each fixed horizon. Record the engine identity, options, reached depth, WDL and legal line. A candidate with missing or mixed coverage stays unqualified. Require the established loss floor at both horizons before calling a decision a large loss.

For a root, expected score is `E = pW + pD / 2`. Compare two forced roots by subtracting their expected scores at each fixed horizon. A free search provides the reference for absolute loss. Report the two values before aggregating.

Freeze independent families, both colors, nearby counterexamples and alternative defenses before tuning. Record choices and costs per position before reporting the verdict. An improved decision and a measured change in playing strength require separate gates.

| Observation | Interpretation |
|---|---|
| A root has the same value at a common completed horizon while the last completed horizons differ | Attribute the changed selection to search completion before changing the evaluation. |
| A root value changes at the same horizon under the same search contract | Trace the first differing legal reply, bound or leaf value. |
| Oracle deltas have different signs across fixed horizons | Keep the case for diagnosis and qualify the change on the frozen controls. |

## File-pin transfer

Replay the [paired geometry cases](../../atf-tests/src/test/resources/native-hard-file-pins.yaml) in both colors. The collection covers a rook or queen pin, a king off the file, an intervening piece, check and an illegal recapture that exposes the recapturing side's king.

The [decision cases](../../atf-tests/src/test/resources/native-hard-file-pin-transfer.yaml) record the legal position, alternative, reply and both cold oracle phases. Compare activation and ablation at the same allowance and retain Advanced's choice, depth and node use. Color reversal and related branches share the original position family when judging independent transfer.

Use [the independent family and its controls](../../atf-tests/src/test/resources/native-hard-independent-file-pins.yaml) to reproduce the confirmation and the exploratory cases. A mixed sign across oracle depths remains a diagnostic observation. Qualification requires the frozen confirmation to preserve every case at both depths.

## Exchange at the nominal horizon

Establish the nominal horizon before changing the leaf evaluator. Compare the same legal roots at that depth with a fresh full window and one cache capacity.

| Observation | Required comparison |
|---|---|
| Budgets publish different horizons | Match the depth, then compare the finished roots and proof type. |
| A capture ends the visible line | Replay every relevant legal reply. Compare the static value and one charged, targeted recapture at the same frontier. |
| The preferred root changes | Recheck every new selected move with Stockfish at H17/H19. Require both colors, independent families, rook controls and Advanced parity. |

Bind FEN, legal prefix, bound type and oracle identity to the [component witness](../../atf-tests/src/test/java/ro/atf/chess/engine/tactics/frontier/NativeDutchFrontierTest.java). The recapture proof is separate from the nominal variation. [Stockfish 19 search and quiescence](https://github.com/official-stockfish/Stockfish/blob/sf_19/src/search.cpp)

Compare the guard within each budget and compare the budgets within each revision. For exact forced roots from the same position, set `E = W + D/2` in permille. Compute `Δguard = E(live) − E(parent)` and `Δbudget = E(adaptive) − E(fixed)` separately at H17 and H19. A change to a later reply under the same published root cannot by itself pass the positional gate.

For two replies from the same parent, compare exact H5 scores in a full window and normalize the leaf to the defending side. When the side to move changes, use `1000 − E` for WDL and negate centipawns. A new search started at a replayed leaf can expose a shorter horizon or a different continuation. The forced-reply result at the parent is the comparable oracle for ordering replies. [H5 component](../../atf-tests/src/test/java/ro/atf/chess/engine/tactics/queen/NativeHardHorizonReplyTest.java)

## Executable evidence

| What to verify | Owner |
|---|---|
| Played histories, original cold oracle and a legality counterexample | [Fresh game witness component](../../atf-tests/src/test/java/ro/atf/chess/engine/hard/league/NativeHardLiveGameTest.java) |
| File-pin trigger, legal recaptures and fixed-budget decision evidence | [Native file-pin component](../../atf-tests/src/test/java/ro/atf/chess/engine/tactics/queen/NativeHardFilePinTest.java) |
| Recapture key, charged reuse and scores at a common completed horizon | [Queen-file search component](../../atf-tests/src/test/java/ro/atf/chess/engine/tactics/queen/NativeHardQueenFileTest.java) |
| Portable diagnostic inputs, incomplete oracle coverage and frontier defenses | [Native diagnostic component](../../atf-tests/src/test/java/ro/atf/chess/engine/hard/evidence/NativeHardDiagnosticTest.java) |
| Recapture branches, root eligibility and both-color counterexamples | [Exchange frontier witness](../../atf-tests/src/test/java/ro/atf/chess/engine/tactics/frontier/NativeDutchFrontierTest.java) |
| New guard activations, both-color WDL, budget attribution and rook controls | [Recapture transfer component](../../atf-tests/src/test/java/ro/atf/chess/engine/tactics/queen/NativeHardRecaptureTransferTest.java) |
| Candidate position, commands and exact reproduced result | [Documentation lifecycle](documentation-lifecycle.md) |

Use the component selector for an auditable Extent report. The optional benchmark reports each ID and observation from the executable inputs. Store the smallest reproducible history and original receipt with the owning test. Keep individual case records out of this guide.
