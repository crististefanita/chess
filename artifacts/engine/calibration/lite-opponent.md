# Stockfish Lite: reliable play and bounded Elo calibration

Historical record retained from the published guide. For the maintained behavior and method, see [the guide](../../../docs/testing/engine/calibration/lite-opponent.md).

[Testing strategy](../../../docs/testing/README.md) · [Provider contract](../../../web/stockfish.md) · [Open work](../../../docs/feedback/stockfish-web.md)

## Playing and scoring are separate contracts

```mermaid
flowchart LR
    A["Pinned Lite provider"] -->|returns| B["Legal bestmove"]
    A -->|analyzes| C["Exact analysis"]
    B -->|records| D["Separate receipts"]
    C -->|records| D
```

<details>
<summary><strong>Legend — Playing and scoring</strong></summary>

- The opponent contract verifies a legal bestmove and its context.
- Coaching requires an exact observation and a legal line.
- Archive the original UCI for success and failure.

</details>

<details>
<summary><strong>References — code and checks</strong></summary>

- [LiteOpponentLeague](../../../atf-tests/src/test/java/ro/atf/chess/calibration/league/LiteOpponentLeague.java)
- [LiteOpponentRating](../../../atf-tests/src/test/java/ro/atf/chess/calibration/league/LiteOpponentRating.java)
- [ChessWebStockfishTransportTest](../../../atf-tests/src/test/java/ro/atf/chess/web/stockfish/ChessWebStockfishTransportTest.java)

</details>

At a node limit, UCI can finish an aspiration search with a legal `bestmove` whose last score is only a lower bound. The retained Catalan and Petroff checkpoints reproduce this at 200,000 requested nodes. Requiring an exact principal variation for an opponent turn incorrectly stopped both games with `No exact PV`.

Opponent search now produces `ENGINE_BESTMOVE`: provider, full position/history identity and the actual legal move. It contains no depth, score or scored lines. Java validates the context and legal move before play. Web uses the same typed boundary; Android uses the shared transport. The Hard opening repertoire still takes precedence, and provider failure never selects a Native fallback.

Hints, the evaluation bar and Game Review still require exact, legal, source-bound observations at the appropriate completed depth. An unscored opponent decision cannot be converted into a scored analysis. The fix does not make previously incomplete coaching complete.

Both successful opponent decisions and failures retain the original UCI exchange. A failure preserves its full source context before the transport is closed. Android stores these receipts atomically in its bounded journal; Web errors carry the failing request and raw provider output. A component or host-process result does not establish Android rendering or packaged execution.

Extent assertion cells are intentionally compact previews. `Checks.evidence` publishes full original context, error/UCI transcript, game results, PGNs and rating metadata as separate ATF text bodies. Each is bounded to 8 MiB by the adapter; the report's body preview limit is disabled for these explicit originals while assertion previews retain their configured limit. Evidence does not count as an assertion: an observation-only test body still fails. Governance verifies the end of a 40,000-character observation and the missing-assertion negative case, so a truncated table cannot masquerade as the complete receipt.

## Reproducible component suite

`stockfish-opponent-stops.json` contains the two original checkpoints and observed engine rows. Components replay both failures, reject illegal or stale bestmoves, preserve the raw failed coaching exchange and reject invented exact scores. The compiled Web probe also runs both checkpoints through the real pinned WASM and Java validation.

<details>
<summary><strong>Run the reproducible Lite components</strong></summary>

```powershell
mvn -o -B -ntp -pl atf-tests test '-Dtest=LiteOpponentSuite' `
  "-Dchess.stockfish.bundle=$site" "-Dchess.extent=$report"
```

</details>

Supply the external qualified Web build as `$site`. Without it, the compiled-runtime test is explicitly skipped. `LiteOpponentSuite` imports original Node assertion values into ATF Extent; a TAP count or a missing assertion cannot qualify the test. The suite also covers strict coaching, provider isolation, rating mathematics and calibration-policy negatives.

The four-profile collection import, its explicit unresolved quality goals and the Lite league import are benchmark-tagged audit cases. They remain in their named/direct selections; missing historical collections cannot create skipped product cases in release qualification. `CalibrationSuiteSelectionTest` discovers the actual JUnit plans and protects both boundaries. Real compiled Web and host-engine probes retain their explicit artifact inputs.

Legacy learning frames retain their original checkpoint and canonical digest. The audit mapper reads their implied Native/default-name setup without inventing a new producer; explicit modern engine/name fields remain validated and affect identity. Components reject null/unknown engines and a Lite decision substituted into a historical Native envelope. The Android menu contract now checks all four choices, in the actual consumed order. These are test/audit compatibility repairs; the playing algorithms are unchanged.

## Signed Android regression

The qualification reader follows the actual Extent case/phase hierarchy. Informational child cards stay inside the body they document; their titles cannot create a new testcase or phase. Negative governance cases reject bodies without evaluated assertions, including reports with setup-only assertions or escaped assertion markup. The raw Surefire case set still has to match the rendered report exactly.

The packaged-engine smoke retains its original 37 coaching assertions and adds eight separate opponent assertions from the same two checkpoint fixtures. The Android and component fixture bytes must match. Offline import rejects changed context, transcript, invented scores and failed original verdicts. Both sections retain their complete raw evidence in Extent; an opponent decision never qualifies exact coaching.

## Nonsaturated calibration, at most 100 games

[The YAML policy](../../../atf-tests/src/test/resources/lite-opponent-calibration.yaml) fixes the game ceiling, pilot nodes, anchor configuration, opening families, prefix lengths and bootstrap before play. [LiteOpponentLeague](../../../atf-tests/src/test/java/ro/atf/chess/calibration/league/LiteOpponentLeague.java) collects into a fresh external directory under `SAH_STUDY_ROOT` using frozen playing classes.

- Pilot: two opening families, both colors, at each predeclared anchor budget. If neither resolved score falls in the declared interval, use the predeclared fallback budget. All pilot and fallback games count toward the same ceiling.
- Selection: choose the pilot anchor closest to 50%; report capped games separately. No final outcome selects or changes the anchor.
- Final: other opening labels and short prefixes declared by YAML, with both colors. Labels can share a start. `rating-clusters.json` groups them by their first two actual plies, derived from the plan without reading outcomes. The interval resamples those correlated clusters, retaining their actual game weights; it does not count duplicate prefixes or related labels as independent families. The ordinary equal-family rating API retains its strict sampling guard.
- Every game retains its complete legal move ledger, original provider observations, anchor commands, PGN and result. At the ply cap it remains unfinished; it is never adjudicated as a draw to obtain Elo.
- The estimate is performance relative to the configured desktop Stockfish 19 anchor and its node budget. It is not human/FIDE Elo, Full-equivalent strength, or a Native Hard Delta Elo. If the final sample saturates, keep the infinite or unavailable result and describe the limitation.

If an anchor remains inadequate after its pilot, stop prospectively and preserve every started game, including interrupted ledgers. Exclude that whole exploratory collection from a redesigned estimate. Freeze the new policy before play, exclude previously started families and charge earlier attempts against the same overall ceiling. The collection's README owns the concrete redesign, counts and results; differently configured lots are not pooled into a favorable rating.

Opening-label exclusions do not prove unseen-position transfer: different labels can share the same prefix. This calibration measures the fixed playing configuration on its declared roster. A claim about new-family tactical learning requires the stronger canonical-position and source-game exclusion protocol from [Native A/B evaluation](../../../docs/testing/hard-ab-elo.md).

To audit the finished collection, add `-Dchess.liteLeague=$collection` to the suite command. The importer replays every move, reconstructs PGNs and terminal results, checks exclusion of pilot families and recomputes the final rating, family interval and unfinished-game sensitivity. Negative controls reject modified ledgers and foreign phases even when their digest is recomputed.

The current summary is `rating-clustered.json`. A retained older producer's `rating.json` can contain its original nominal-label fit; it is not silently overwritten. `LiteOpponentRating plan` derives the structural cluster plan, and `LiteOpponentRating summarize` performs the corrected post-collection fit using the separately identified analysis classes. Neither step changes a played move or the frozen playing engine.

The retained final calibration has 40 games: 13 wins, 9 draws, 8 losses and 10 unfinished, against desktop Stockfish 19 at UCI_Elo 3190 / 4M requested nodes. Lite keeps its repertoire and 200k policy. Resolved-game performance is 3248, with a descriptive clustered/censoring 95% envelope of 3101–3411 and unfinished all-loss/all-win sensitivity of 3146–3327. Three correlated starting clusters underlie the opening labels; every pilot and interrupted attempt counts toward 98 started games. The original collection and corrected `rating-clustered.json` remain under `.studii/lite-opponent` in `SAH_STUDY_ROOT`. This configuration-relative result establishes neither Android execution, human Elo nor Native Hard improvement.

## Evidence and delivery

Set `SAH_STUDY_ROOT` to the external study directory. Follow the [archive admission contract](../../../docs/testing/engine/puzzles/learning-archive.md) to locate the source-qualified collection through its external README; current repair evidence is `.studii/lite-opponent`. Extent embeds expected/actual assertions and verdicts. Original PGN/UCI ledgers remain separate because they permit independent offline replay; temporary compiler output does not become a permanent study artifact.

For each edition, build and sign the merged source, run bounded platform sanity and verify README-to-asset download through RAG. [Edition 0.18.0](https://github.com/crististefanita/chess/blob/c83becefe66fb81f0841cd1edf3f96f44ed67959/release/0.18.0/reports/README.md) retains the exact signed APK qualification: 807 components and 75 native assertions, including both formerly stopped opponent contexts. Its original execution scopes remain separate from the earlier calibration study.
