# Hard · open priorities

The live selector is `LEGACY`. Read the [runtime and candidate contract](../board/hard-candidates.md), then the [ordered improvement steps](../testing/engine/search/hard-progress.md) and [A/B protocol](../testing/hard-ab-elo.md). Improving measured playing strength has priority over polishing an already inspected puzzle score.


## Evidence owners

- [Game witnesses](../../atf-tests/src/test/resources/native-hard-live-petroff.yaml) provide legal prefixes, decisive defenses and cold oracle phases. [The diagnostic procedure](../testing/native-diagnostics.md) describes how to observe the next decision.
- [Calibration history](../../artifacts/engine/calibration/README.md) provides the previous measurements and their scope. Select current work using newly verified positions and the owning component.
- [Game-loss audit](../../artifacts/engine/calibration/hard-game-losses.md) links the first confirmed losses to the full legal history, the cold Stockfish queries and the fixed-budget probe.

## Current priorities

| Priority | Open step | Closure condition |
|---|---|---|
| P1 | HARD-03 · isolate the H5 root regression | The new both-color gate rejects the guard: one independent family loses 260.5–478‰ at H17/H19 in both budgets. The H5 quiet-queen and knight reply order agrees with Stockfish in all eight decisive comparisons. Trace the two published roots through the passer promotion at the same horizon and protect the 14 rook controls. Qualify a correction on fresh families before measuring Elo. [Executable evidence](../../atf-tests/src/test/resources/native-hard-h5-replies.yaml) |
| P1 | HARD-04 · complete learning admission | [Coaching completion](stockfish-web.md) still lacks exact observations/reviews for every declared game. Require actual observations before each move on both turns and complete final analysis. Failed or retrospectively reconstructed observations stay explicit; rating PGNs are not automatically learning data. |
| P2 | HARD-06 · qualify reusable search work | Qualify the [cache candidate](../testing/engine/search/hard-cache-reuse.md) on newly frozen paired cases. Preserve position history, typed bounds and charged nodes. Reopen a historical miss after fresh reproduction. |
| P2 | HARD-07 · transferable lessons | Extract general YAML conditions, best defense, a nearby counterexample and excluded families from confirmed first WDL losses. Measure first move, whole line and conversion separately. A FEN-to-answer lookup is not playing progress. |

## Ownership and limits

- The [four-profile method](../testing/engine/calibration/four-profile-calibration.md), [shared Native reference](../testing/engine/calibration/current-profile-calibration.md) and [anchor refresh](../testing/engine/calibration/four-profile-calibration.md#separate-anchor-refresh) explain what each comparison can establish. Read each result with its own settings.
- Stockfish Lite owns hints, the evaluation bar and reviews; its playable mode is an external engine. [Provider priorities](stockfish-web.md) do not replace Native Hard's search or prove Native Elo.
- Rejected A3, aspiration and forcing probes remain in [variant results](../testing/engine/search/hard-current-variants.md) and the [frontier study](../testing/engine/search/native-forcing-frontier.md). Reopen a protected case only for a newly reproduced regression.
- [Archived-receipt compatibility](../testing/engine/hard-audit.md#optional-decision-metadata-and-old-receipts) and [Pawn race](../testing/engine/puzzles/pawn-race.md) are technical owners, not active ToDos. Changed curriculum is not an engine gain.
- Keep the active claim with its portable fixture and executable owner. [Documentation lifecycle](../testing/documentation-lifecycle.md) governs temporary files and historical references.
