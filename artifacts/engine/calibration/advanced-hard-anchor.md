# Advanced and Hard paired calibration

## Overview

The pilot tested nominal Stockfish 19 anchors of 1,320, 1,500 and 1,700 Elo. Each profile played both colors from three starts at each setting, for 36 pilot games. The pinned executable used one thread, 16 MiB hash and 6,000 requested nodes per move. The pilot selected the shared 1,500 anchor for both profiles.

## Final results

The final cohort finished on 2026-12-11. Each profile played 16 color-reversed pairs from the same frozen starts. The final starts form five first-two-ply groups, all separate from the pilot. The protocol capped games at 400 plies and bootstrapped related starts as groups.

| Profile | Wins / Draws / Losses / Unfinished | Relative Elo | 95% interval | Protocol verdict |
|---|---:|---:|---|---|
| Advanced | 7 / 2 / 23 / 0 | 1,309 | 1,253–1,396 | Eligible |
| Hard | 19 / 2 / 11 / 0 | 1,589 | 1,475–1,666 | Eligible |

The final estimate uses only games with a board result. It retains unfinished games in the uncertainty envelope. The archived ratings include the exact numbers and both censoring bounds. This shared-anchor comparison measures the published Advanced and Hard players under the same settings.

## Evidence and replay

The [replay archive](advanced-hard-replay.zip) keeps all 100 PGNs, the independent rosters, the pilot-only anchor decision, move ledgers, collection logs and derived ratings. Playing classes came from `2611da062f2d121eaed833e13a2ef243c9727f2d`. The workspace was at `cf4daa4d5ce8c312d4d215fe767fe769692f51cd`.

**Archive SHA-256** `7266e32316b46476d9c852998451d7981b954e6ae4fafc0213f80e647442ec20`

Extract the archive into a temporary directory. Compile `receipts/NativeAnchorStudy.java` against the Chess Lab test runtime and invoke `ro.atf.chess.calibration.anchor.NativeAnchorStudy replay <measurement-directory>`. The replay reconstructs the rosters and anchor selection, checks every color leg and its legal history, matches the PGN to the final checkpoint and recalculates both estimates.

Use the [Native diagnostic procedure](../../../docs/testing/native-diagnostics.md) for individual losses and the [strength protocol](../../../docs/testing/hard-ab-elo.md) for paired candidate comparisons.
