# Hard · open priorities

The live selector is `LEGACY`. Read the [runtime and candidate contract](../board/hard-candidates.md), then the [ordered improvement steps](../testing/hard-progress.md) and [A/B protocol](../testing/hard-ab-elo.md). Improving measured playing strength has priority over polishing an already inspected puzzle score.


## Evidence owners

- [Current source-qualified calibration](../testing/engine/calibration/four-profile-calibration.md#current-0181-source-run) owns the measured ratings, first-move/full-route counts and their limits. These are source-bound observations, not a new qualified engine.
- The same guide owns the 17-route Stockfish audit and material-alternative judging contract. The original receipts remain external; the refreshed acceptance counts are still an [open catalog gate](README.md#product-verification-priorities).
- The [quiet history experiment](../testing/engine/search/hard-stockfish-lessons.md#quiet-history-ab--2026-12-03) narrows the next target. Compare the first opposing replies and leaf values after `…e6` versus `…Bd7`, and `…Re8+` versus `…dxc3`, at the same horizon. Check a near counterexample before trying a new evaluation or frontier rule. Track the Ruy Lopez compared-reply assertion on the hint path.

- The [Native Hard replay](../testing/native-diagnostics.md#alekhine-search-diagnosis) closes the unsound Alekhine sacrifice. The next large loss in the register is the English, 350.5‰ at H17 and 394.0‰ at H19. Diagnose the first decisive reply with the Slav and Traxler as controls.

## Current priorities

| Priority | Open step | Closure condition |
|---|---|---|
| P1 | HARD-03 · qualify a general playing repair | Prepare the [measured selective repair](../testing/engine/search/hard-selective-repair.md) through explicit nomination/confirmation policy. First close the current King's Indian, Scotch and Ruy assertion failures. Freeze the 24 Hard puzzle first-move misses as a diagnostic cohort; derive transferable motifs with independently checked best defenses and counterexamples, then score whole-line completion on disjoint families. Preserve old defaults, exact/bounded/incomplete comparisons, sound sacrifices and continuation controls. Require actual mechanism activity, free defenses and conversion. The [root-confidence investigation](../testing/engine/search/hard-stockfish-lessons.md) remains part of this gate. A different work allowance is a separate arm, not an equal-budget algorithm gain. |
| P1 | HARD-03 · confirm transfer in games | After common regression and independent transfer, execute the [paired-game protocol](../testing/hard-ab-elo.md#paired-games-and-elo). Report candidate–live Delta Elo, pair-aware 95% interval, W/D/L/unfinished, unfinished sensitivity and p95. Compare the same identified Stockfish anchor before changing an absolute reference. No completed qualifying duel means NOT_MEASURED. |
| P1 | HARD-04 · complete learning admission | [Coaching completion](stockfish-web.md) still lacks exact observations/reviews for every declared game. Require actual observations before each move on both turns and complete final analysis. Failed or retrospectively reconstructed observations stay explicit; rating PGNs are not automatically learning data. |
| P2 | HARD-06 · qualify reusable search work | The [cache child](../testing/engine/search/hard-cache-reuse.md) still lacks its separately frozen complete paired comparison, and the known training-090 loss remains a regression. Keep exact context, typed bounds, history and node accounting. Do not resume a stopped cohort or inherit another child's Elo. |
| P2 | HARD-07 · transferable lessons | Extract general YAML conditions, best defense, a nearby counterexample and excluded families from confirmed first WDL losses. Measure first move, whole line and conversion separately. A FEN-to-answer lookup is not playing progress. |

## Ownership and limits

- [Current measurement](../testing/engine/calibration/four-profile-calibration.md), [larger Native baseline](../testing/engine/calibration/current-profile-calibration.md) and [separate anchor refresh](../testing/engine/calibration/four-profile-calibration.md#separate-anchor-refresh) own their numbers and limits. Do not pool differently configured cohorts or copy a candidate rating into the live selector.
- Stockfish Lite owns hints, the evaluation bar and reviews; its playable mode is an external engine. [Provider priorities](stockfish-web.md) do not replace Native Hard's search or prove Native Elo.
- Rejected A3, aspiration and forcing probes remain in [variant results](../testing/engine/search/hard-current-variants.md) and the [frontier study](../testing/engine/search/native-forcing-frontier.md). Reopen a protected case only for a newly reproduced regression.
- [Archived-receipt compatibility](../testing/engine/hard-audit.md#optional-decision-metadata-and-old-receipts) and [training-060 curation](../testing/engine/puzzles/training-060-curation.md) are technical owners, not active ToDos. Changed curriculum is not an engine gain.
- Store builds and original evidence under `C:\work\sah`. [Documentation lifecycle](../testing/documentation-lifecycle.md) defines how historical paths remain recoverable after cleanup.
