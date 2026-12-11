# Hard Training frontier

## The 53 incomplete routes

The audit replayed the legal history of all 53 incomplete routes, including 38 Training cases. Stockfish preferred the published move by at least 50‰ at both H17 and H19 on 36 of the 38 Training cases and 6 of the other 15. The study used 12 Training cases for development and held 26 for transfer.

## The search change

In training-032, the Hard H5 line ended with the queen taking a piece. The king capturing the queen was the sole legal reply. The studies tested broad queen recaptures, that single forced reply, and re-search triggered by the end of the line Hard would actually choose. The final variant starts its own cache, charges the original allowance and keeps the ordinary choice if the proof is interrupted.

| Variant | Training | Full catalog | Recovered / lost routes |
|---|---:|---:|---:|
| Reference Hard | 76 / 114 | 1,185 / 1,238 | — |
| Broad recapture | 72 / 114 | 1,180 / 1,238 | 2 / 7 |
| Sole king reply | 75 / 114 | 1,184 / 1,238 | 0 / 1 |
| Re-search of the selected line | 76 / 114 | 1,185 / 1,238 | 0 / 0 |

Stockfish confirmed 6 of 7 new losses for broad recapture and 1 of 1 for the sole-reply variant. Re-search of the selected line had 0 recovered transfer routes, 14 of 14 identical rook controls and all 1,000 mates forced against every legal defense.

On training-032, re-search recovered move two and the route still stopped on move three. The legal continuation rated h3g4 500‰ above e4c3 at both oracle depths. The archive keeps both forced lines.

## Paired strength

| Variant versus reference Hard | Pairs | Wins / Draws / Losses / Capped | ΔElo | 95% interval |
|---|---:|---:|---:|---|
| Broad recapture | 24 | 18 / 2 / 27 / 1 | −67 | −163 … +14 |
| Re-search of the selected line | 16 | 14 / 4 / 14 / 0 | 0 | 0 … 0 |

In the re-search duel, 16 of 16 pairs followed identical move histories. The point estimate and bootstrap interval are zero in this symmetric sample.

The sole king-reply variant measured 1,522 relative Elo (1,432–1,620 at 95%) in 16 pairs against Stockfish 19 at nominal 1,500 Elo and 6,000 nodes. Its 32 games yielded 15 wins, 4 draws, 13 losses and 0 capped games. The variants remain experimental. The gates require a gain outside development, catalog preservation and a positive lower Elo bound. [Paired method](../../../docs/testing/hard-ab-elo.md)

## Evidence and replay

The archive keeps puzzle ledgers, all 112 PGNs, raw UCI and the exact patches. Replay reconstructs the counts and Elo from the legal histories. Verification classes are in the receipts folder. [Replay archive](hard-training-frontier-replay.zip)

**SHA-256** 749bfd5583792c7a508d12bf3fe7b1fab5b9d2ca035e69ba78d3fa0ac4ac506c
