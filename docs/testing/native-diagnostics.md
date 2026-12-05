# Native Hard diagnostics

Use this procedure to diagnose a decision on current Native Hard. Check [open acceptance criteria](../feedback/hard.md) and follow the [paired-game protocol](hard-ab-elo.md) for playing strength.

## Reproduce the decision

1. Replay the legal prefix and keep repetition, turn and rule state. Freeze the source, runtime policy, root order, cache and total allowance for the comparison.
2. Trace the played move and a competing root at the same horizon. Record whether each relevant reply was generated, reached, interrupted or completed. Keep its window, bound, principal line and cost.
3. For an evaluation hypothesis, compare the same completed leaf positions first. For an ordering hypothesis, change only order and measure which comparisons complete within the original allowance.

At the Native Hard frontier, let `m` be the last legal move and `q` its destination. The trigger requires an occupied capture target, a reply side outside check, and a king-file ray containing an allied king and knight followed by an opposing rook or queen with no intervening piece. Search at most one additional ply from `R(s,q)`. The visits share the original allowance. The ordinary horizon remains on the report. Since this value depends on `q`, bypass the ordinary leaf cache. [Frontier definitions](../board/ai-quality.md#search-frontier-and-exchange-evaluation)

## Independent oracle

Use cold free and forced searches of the exact history at each fixed horizon. Record the engine identity, options, reached depth, WDL and legal line. A candidate with missing or mixed coverage stays unqualified. Require the established loss floor at both horizons before calling a decision a large loss.

For a root, expected score is `E = pW + pD / 2`. Compare two forced roots by subtracting their expected scores at each fixed horizon. A free search provides the reference for absolute loss. Report the two values before aggregating.

Freeze independent families, both colors, nearby counterexamples and alternative defenses before tuning. Record choices and costs per position before reporting the verdict. An improved decision and a measured change in playing strength require separate gates.

## File-pin transfer

Replay the [paired geometry cases](../../atf-tests/src/test/resources/native-hard-file-pins.yaml) in both colors. The collection covers a rook or queen pin, a king off the file, an intervening piece, check and an illegal recapture that exposes the recapturing side's king.

The [decision cases](../../atf-tests/src/test/resources/native-hard-file-pin-transfer.yaml) record the legal position, alternative, reply and both cold oracle phases. Compare activation and ablation at the same allowance and retain Advanced's choice, depth and node use. Color reversal and related branches share the original position family when judging independent transfer.

Use [the independent family and its controls](../../atf-tests/src/test/resources/native-hard-independent-file-pins.yaml) to reproduce the confirmation and the exploratory cases. A mixed sign across oracle depths remains a diagnostic observation. Qualification requires the frozen confirmation to preserve every case at both depths.

## Executable evidence

| What to verify | Owner |
|---|---|
| Played histories, original cold oracle and a legality counterexample | [Fresh game witness component](../../atf-tests/src/test/java/ro/atf/chess/NativeHardLiveGameTest.java) |
| File-pin trigger, legal recaptures and fixed-budget decision evidence | [Native file-pin component](../../atf-tests/src/test/java/ro/atf/chess/NativeHardFilePinTest.java) |
| Portable diagnostic inputs, incomplete oracle coverage and frontier defenses | [Native diagnostic component](../../atf-tests/src/test/java/ro/atf/chess/NativeHardDiagnosticTest.java) |
| Candidate position, commands and exact reproduced result | [Documentation lifecycle](documentation-lifecycle.md) |

Use the component selector for an auditable Extent report. The optional benchmark reports each ID and observation from the executable inputs. Store the smallest reproducible history and original receipt with the owning test. Keep individual case records out of this guide.
