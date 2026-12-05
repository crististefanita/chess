# Native Hard diagnostics

Use this procedure to diagnose a decision on current Native Hard. Check [open acceptance criteria](../feedback/hard.md) and follow the [paired-game protocol](hard-ab-elo.md) for playing strength.

## Reproduce the decision

1. Replay the legal prefix and keep repetition, turn and rule state. Freeze the source, runtime policy, root order, cache and total allowance for the comparison.
2. Trace the played move and a competing root at the same horizon. Record whether each relevant reply was generated, reached, interrupted or completed. Keep its window, bound, principal line and cost.
3. For an evaluation hypothesis, compare the same completed leaf positions first. For an ordering hypothesis, change only order and measure which comparisons complete within the original allowance.

Native Hard can verify a legal recapture beyond the nominal horizon when a capture leaves a knight pinned to its king by a rook or queen on the same file. Each reply consumes the current search allowance. The extra reply adjusts the frontier score and the reported principal variation retains its ordinary horizon. A score that depends on the preceding capture square bypasses the ordinary leaf cache.

## Independent oracle

Use cold free and forced searches of the exact history at each fixed horizon. Record the engine identity, options, reached depth, WDL and legal line. A candidate with missing or mixed coverage stays unqualified. Require the established loss floor at both horizons before calling a decision a large loss.

Freeze independent families, both colors, nearby counterexamples and alternative defenses before tuning. Record choices and costs per position before reporting the verdict. An improved decision and a measured change in playing strength require separate gates.

## File-pin transfer

Replay the [paired geometry cases](../../atf-tests/src/test/resources/native-hard-file-pins.yaml) in both colors. The collection covers a rook or queen pin, a king off the file, an intervening piece, check and an illegal recapture that exposes the recapturing side's king.

The [decision cases](../../atf-tests/src/test/resources/native-hard-file-pin-transfer.yaml) record the legal position, alternative, reply and both cold oracle phases. Compare activation and ablation at the same allowance and retain Advanced's choice, depth and node use. Color reversal and related branches share the original position family when judging independent transfer.

## Executable evidence

| What to verify | Owner |
|---|---|
| Played histories, original cold oracle and a legality counterexample | [Fresh game witness component](../../atf-tests/src/test/java/ro/atf/chess/NativeHardLiveGameTest.java) |
| File-pin trigger, legal recaptures and fixed-budget decision evidence | [Native file-pin component](../../atf-tests/src/test/java/ro/atf/chess/NativeHardFilePinTest.java) |
| Portable diagnostic inputs, incomplete oracle coverage and frontier defenses | [Native diagnostic component](../../atf-tests/src/test/java/ro/atf/chess/NativeHardDiagnosticTest.java) |
| Candidate position, commands and exact reproduced result | [Documentation lifecycle](documentation-lifecycle.md) |

Use the component selector for an auditable Extent report. The optional benchmark reports each ID and observation from the executable inputs. Store the smallest reproducible history and original receipt with the owning test. Keep individual case records out of this guide.
