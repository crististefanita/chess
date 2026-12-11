# Native Hard tie re-search

## Full-window diagnosis

Pirc uses the original legal prefix from the [game-loss audit](hard-game-losses.md). Each tied Black move completed a fresh, full-window search at both depths. The values use Native's evaluation scale.

| Move | H5 exact | H6 exact |
|---|---:|---:|
| `c6b4` | 104 | −101 |
| `c8d7` | 104 | −122 |
| `e7e5` | 104 | −257 |

The shared-budget full-window attempt had 92,580 of 200,000 extra nodes left after H5. It finished `c6b4` and ran out of nodes during `c8d7`. The measured candidate tests two or three tied roots first at H6. A weaker move may finish with a valid upper bound. The candidate needs a strict winner across the shortlist and can use it when the broader H6 result is unavailable. At the same ceiling it chose `c6b4` in Pirc.

In Pirc the shortlist used 86,217 extra nodes. Two cold forced roots measured a gain of 365‰ at H17 and 346.5‰ at H19 for `c6b4` over `c8d7`.

## Independent controls and A/B

| Measurement | Result |
|---|---|
| Frozen transfer | 72 positions in six families. 0 changed, with 0 stable gains, 0 stable regressions and 0 critical regressions. |
| Rook controls | 14 out of 14 matched on move, depth, extra nodes and top-ranked moves. Advanced matched in these controls and on the transfer histories. |
| Direct Native A/B | 16 color pairs. Candidate 16 wins, 4 draws, 12 losses and 0 capped games. 12 pairs diverged in move history. |
| Relative change | +44 Elo, 95% interval −11 to +100. |
| Charged work | Matched-position p95 200,000 → 200,000 extra nodes. |

The transfer compares the two played moves in cold Stockfish 19 searches on the same legal history at depths 17 and 19. A stable change is at least 50‰ in the same direction at both depths. A loss of at least 150‰ at both depths is critical. The match used the same adaptive policy, a 300-ply cap and complete color pairs. The fixed pilot applies a minimum gain of +5 Elo with a positive lower 95% censoring bound, after the position and rook controls pass. The pilot remained inconclusive for promotion. The candidate remains a diagnostic experiment. [Paired method](../../../docs/testing/hard-ab-elo.md)

The retrospective first-divergence audit uses the first different move at the same history in each diverging pair. Across 12 positions, the largest absolute difference at either depth was 1.5‰.

Only five of the 72 transfer decisions ended in an H5 tie. Four met the shortlist size. Three ran out of budget and one remained tied through H6. The eight-way tie was outside the tested rule.

## Next diagnostic

Two archived losses show a reversal outside ties. In Alekhine, the exact difference for the played move versus the Stockfish alternative changed from +196 at H5 to −57 at H6. In Petroff it changed from +154 to −52. Trace the first forcing reply behind each reversal and test a charged verification on fresh families before expanding the shortlist. The receipts preserve both full-window lines.

## Replay

The [replay archive](hard-root-ties-replay.zip) keeps all 32 PGNs, the move ledgers, transfer scores, raw UCI and the exact candidate and study adapter patches. Its source manifest binds both published parents and the class hashes. Extract to a temporary directory, compile `HardTieStudy.java` and `HardLossStudy.java` in `receipts/` with the Chess Lab test runtime and run `ro.atf.chess.calibration.HardTieStudy replay <study-directory>`. The replay reconstructs the games and ratings. Compile `PostGameTieAudit.java` as well and run `ro.atf.chess.calibration.PostGameTieAudit replay <study-directory>` to verify the retrospective oracle records. The candidate patch can be rebuilt separately from the adapter. `PircWindowProbe` reproduces the six exact Native scores and `HardTieControls` checks the rook sample.

**Archive SHA-256** `75a3c5c83924469c770015271930368ee1220cf2ea5bb24c1a85b6d8303691eb`
