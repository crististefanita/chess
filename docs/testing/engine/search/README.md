# Search experiments

## Overview

These guides retain the separate decisions about search order, cache, horizon and teacher evidence. Reuse a result within its original budget and scope.

| Goal | Guide |
|---|---|
| Choose the next Hard experiment | [Hard improvement process](hard-progress.md) |
| Reuse work across equivalent histories | [Cache reuse](hard-cache-reuse.md) |
| Classify late continuation misses | [Six continuation variants](hard-continuation-copies.md) |
| Compare source-pinned variants | [Current Hard variants](hard-current-variants.md) |
| Check a targeted repair and its transfer | [Selective repair](hard-selective-repair.md) |
| Isolate a technique from Stockfish | [Stockfish lessons](hard-stockfish-lessons.md) |
| Verify forcing moves near the horizon | [Checked forcing frontier](native-forcing-frontier.md) |

- For a measured player baseline, use [Hard status](../hard-status.md).
- For a new search change, use the matching experiment below its original budget and source identity, then apply the [transfer and paired-game protocol](../../hard-ab-elo.md).
- Keep source-pinned findings with their original experiment. Record genuinely open acceptance in [Hard feedback](../../../feedback/hard.md).

[Engine verification](../README.md)
