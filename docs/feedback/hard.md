# Hard · open priorities

The live selector is `LEGACY`. Read the [runtime and candidate contract](../board/hard-candidates.md), then the [ordered improvement steps](../testing/hard-progress.md) and [A/B protocol](../testing/hard-ab-elo.md). Improving measured playing strength has priority over polishing an already inspected puzzle score.


## Evidence owners

- [Game witnesses](../../atf-tests/src/test/resources/native-hard-live-petroff.yaml) provide legal prefixes, decisive defenses and cold oracle phases. [The diagnostic procedure](../testing/native-diagnostics.md) describes how to observe the next decision.
- [Calibration history](../testing/engine/calibration/four-profile-calibration.md) provides the previous measurements and their scope. Select current work using newly verified positions and the owning component.

## Current priorities

| Priority | Open step | Closure condition |
|---|---|---|
| P1 | HARD-03 · confirm transfer in games | After common regression and independent transfer, execute the [paired-game protocol](../testing/hard-ab-elo.md#paired-games-and-elo). Report candidate–live Delta Elo, pair-aware 95% interval, W/D/L/unfinished, unfinished sensitivity and p95. Compare the same identified Stockfish anchor before changing an absolute reference. No completed qualifying duel means NOT_MEASURED. |
| P1 | HARD-04 · complete learning admission | [Coaching completion](stockfish-web.md) still lacks exact observations/reviews for every declared game. Require actual observations before each move on both turns and complete final analysis. Failed or retrospectively reconstructed observations stay explicit; rating PGNs are not automatically learning data. |
| P2 | HARD-03 · diagnose the first unpinned horizon that loses expected score | The [ordering comparison](../../atf-tests/src/test/resources/native-hard-unpinned-order.yaml) follows the fixed and adaptive paths. Ordering alone did not remove the two-color loss exposed by the added horizon. Compare the chosen root and its strongest defense at the same horizon before proposing another heuristic. Preserve the rook controls. |
| P2 | HARD-06 · qualify reusable search work | Qualify the [cache candidate](../testing/engine/search/hard-cache-reuse.md) on newly frozen paired cases. Preserve position history, typed bounds and charged nodes. Reopen a historical miss after fresh reproduction. |
| P2 | HARD-07 · transferable lessons | Extract general YAML conditions, best defense, a nearby counterexample and excluded families from confirmed first WDL losses. Measure first move, whole line and conversion separately. A FEN-to-answer lookup is not playing progress. |

## Ownership and limits

- [Current measurement](../testing/engine/calibration/four-profile-calibration.md), [larger Native baseline](../testing/engine/calibration/current-profile-calibration.md) and [separate anchor refresh](../testing/engine/calibration/four-profile-calibration.md#separate-anchor-refresh) own their numbers and limits. Do not pool differently configured cohorts or copy a candidate rating into the live selector.
- Stockfish Lite owns hints, the evaluation bar and reviews; its playable mode is an external engine. [Provider priorities](stockfish-web.md) do not replace Native Hard's search or prove Native Elo.
- Rejected A3, aspiration and forcing probes remain in [variant results](../testing/engine/search/hard-current-variants.md) and the [frontier study](../testing/engine/search/native-forcing-frontier.md). Reopen a protected case only for a newly reproduced regression.
- [Archived-receipt compatibility](../testing/engine/hard-audit.md#optional-decision-metadata-and-old-receipts) and [training-060 curation](../testing/engine/puzzles/training-060-curation.md) are technical owners, not active ToDos. Changed curriculum is not an engine gain.
- Keep the active claim with its portable fixture and executable owner. [Documentation lifecycle](../testing/documentation-lifecycle.md) governs temporary files and historical references.
