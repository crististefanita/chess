# Using Stockfish to verify Native Hard

[Native diagnostics](../../native-diagnostics.md) · [Paired Elo protocol](../../hard-ab-elo.md)

## The role of each engine

| Role | What it answers | Owner |
|---|---|---|
| Native Hard | Which move does the opponent play under its live policy? | [Hard runtime](../../../board/hard-candidates.md) |
| Stockfish Lite coach | What analysis can the app show for this position? | [Stockfish integration](../../../../web/stockfish.md) |
| Independent Stockfish | How do two legal choices compare with the same history and search settings? | [Independent checks](../../native-diagnostics.md#independent-oracle) |
| Rating anchor | How did the player score in paired games under a fixed reference policy? | [Profile calibration](../calibration/README.md) |

## Checking one mechanism

Recreate the same history for every comparison, then check the unrestricted search and each forced candidate at the same completed depth. Keep the engine version, options and actual result with the legal line. Include a nearby position where the proposed rule should choose differently.

For a search optimization, compare exact scores and bounds in the same window and verify the charged work. For a change to playing decisions, verify complete continuations and transfer before paired games. [Small-tree minimax check](../../../../atf-tests/src/test/java/ro/atf/chess/engine/hard/search/NativeMinimaxWindowTest.java) · [Decision-local cache](hard-cache-reuse.md) · [Oracle receipt audit](../../../../atf-tests/src/test/java/ro/atf/chess/engine/stockfish/StockfishStudyAuditTest.java)
