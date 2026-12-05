# Native diagnostic reference

## Scope

The current diagnostic table covers played moves by Native Hard. Current priorities and promotion criteria live in [Hard feedback](../feedback/hard.md) and the [measurement protocol](hard-ab-elo.md).

## Fresh game witnesses

Native Hard played two new games from the Petroff, with colors reversed, on source `dd43a4595b8bba767a6139d9d4500d0acba60fb5`. It won as White in 113 plies and lost as Black in 199. The opponent used Stockfish 19 with `UCI_Elo=1500` and 6,000 nodes, solely to produce diagnostic positions.

Cold Stockfish 19 checks replay complete histories at H17 and H19. The table gives loss in expected WDL score per thousand from the Native player's perspective. Both horizons use one thread, 32 MiB hash and full strength.

| Native side and ply | Played | Free choice | WDL loss H17 / H19 |
|---|---|---|---:|
| White 12 | `Nd2` | `Nc3` | 189.5 / 290 |
| White 26 | `Ne4` | `f3` | 861.5 / 870 |
| Black 7 | `…d5` | `…Nxe4` | 403 / 440.5 |

After `14.Ne4 Re8`, the rook pins the knight to the king. The component verifies that `Nc5` is illegal on the pinned board and legal after the king leaves the e-file and Black plays `…Nd7`. The two free searches prefer `f3`, with development or king safety preceding the knight move.

Native H5 recorded `…d5` as its principal reply and scored `Ne4` at +220 cp. Trace coverage and ranking of `…Re8` under the same budget in the [current priority](../feedback/hard.md#current-priorities).

The [portable fixture](../../atf-tests/src/test/resources/native-hard-live-petroff.yaml) carries both move lists and the original cold phases. Run [`NativeHardLiveGameTest`](../../atf-tests/src/test/java/ro/atf/chess/NativeHardLiveGameTest.java) for game replay, the pin and its counterexample, and foreign-history rejection. Use the paired-game protocol for playing strength.

## Retained Native diagnostic register

The replay of 4 December 2026 uses the live `LEGACY` selector and restores the complete pre-move history for each position. The work column gives achieved search depth and extra nodes. Each loss is measured against free Stockfish play at H17/H19 from the compatible receipts stored in the repository.

<!-- native-hard-positions -->
| Position | Played then | Hard now | Depth / extra nodes | Free oracle H17/H19 | WDL loss H17/H19 (‰) | Verdict |
|---|---|---|---:|---|---:|---|
| `alekhine-hard-black` | `c5f2` | `c5e7` | 5 / 200000 | `e8g8` | 0.0 / 0.0 | Below 150‰ at both horizons |
| `english-11` | `d8f6` | `d8f6` | 5 / 200000 | `b8c6` | 350.5 / 394.0 | Large loss reproduced |
| `french-20` | `f1b5` | `e5c4` | 6 / 175874 | `e5c4` | 0.0 / 0.0 | Below 150‰ at both horizons |
| `kings-gambit-hard-black` | `f8b4` | `f8b4` | 5 / 100000 | `f8g7` | 300.0 / 329.0 | Large loss reproduced |
| `kings-indian-bd7` | `c8d7` | `c8d7` | 5 / 200000 | `e7e6` | 231.0 / 242.0 | Large loss reproduced |
| `nimzo-rubinstein-hard-white` | `d1b3` | `d1b3` | 5 / 168460 | `c3a4` | 250.5 / 244.5 | Large loss reproduced |
| `petroff-hard-white` | `h2h3` | `h2h3` | 5 / 100000 | `b1d2` | 206.0 / 236.5 | Large loss reproduced |
| `queens-gambit-21` | `d8a5` | `d8a5` | 5 / 100000 | `a6a5` | 225.5 / 219.5 | Large loss reproduced |
| `scandinavian-12` | `g2g4` | `c3e4` | 4 / 200000 | `f1c4` | 25.5 / 110.5 | Below 150‰ at both horizons |
| `slav-hard-black` | `e4c3` | `e4c3` | 5 / 200000 | `a6b4` | 284.5 / 230.5 | Large loss reproduced |
<!-- /native-hard-positions -->

A position falls in the large-loss group only when both horizons reach 150‰. An ungraded root needs its own free/forced corroboration. These are position replays. A strength claim requires the [paired-game protocol](hard-ab-elo.md#paired-games-and-elo).

Portable inputs retain the move prefix, original selection and the cold oracle phases. [League losses](../../atf-tests/src/test/resources/hard-defeat-witnesses.yaml) · [Learning losses](../../atf-tests/src/test/resources/hard-learning-witnesses.yaml) · [Continuation and control](../../atf-tests/src/test/resources/hard-continuation-witnesses.yaml) · [King’s Indian](../../atf-tests/src/test/resources/kings-indian-first-loss.yaml) · [Replay and scope checks](../../atf-tests/src/test/java/ro/atf/chess/NativeHardDiagnosticTest.java)

Select `NativeHardDiagnosticTest` explicitly with `-Dtest=NativeHardDiagnosticTest` in the Maven reactor for a fresh Extent. The two fast checks keep the register aligned with the portable cases and prevent unknown scores from qualifying a choice.

## Alekhine search diagnosis

For `alekhine-hard-black`, Stockfish 19 prefers `11…O-O` at H17 and H19. The baseline Native Hard search at H5 stopped after `…Qxf2+` with a score of +304 cp, before the legal `Kxf2` recapture. Both roots are visited again at H6. That iteration exhausts the 200,000 extra-node budget, so the result comes from H5. The position and original oracle receipts are in the league witness above.

The frontier check applies to piece-for-pawn checking sacrifices. It searches legal evasions when the king can capture the queen. Each reply is charged to the current budget. Hard chooses `…Be7` at H5. Stockfish confirms 0‰ loss against `…O-O` at H17 and H19. [Stockfish receipts](../../atf-tests/src/test/resources/native-hard-alekhine-oracle.yaml)

The eight new positions keep the Hard move, including the sound Traxler sacrifice. The broader probe worsened the Slav by 484‰ at H17 and 471‰ at H19 and was rejected.
