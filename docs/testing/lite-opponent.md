# Stockfish Lite: reliable play and bounded Elo calibration

[Testing strategy](README.md) · [Provider contract](../../web/stockfish.md) · [Open work](../feedback/stockfish-web.md)

## Playing and scoring are separate contracts

At a node limit, UCI can finish an aspiration search with a legal `bestmove` whose last score is only a lower bound. The retained Catalan and Petroff checkpoints reproduce this at 200,000 requested nodes. Requiring an exact principal variation for an opponent turn incorrectly stopped both games with `No exact PV`.

Opponent search now produces `ENGINE_BESTMOVE`: provider, full position/history identity and the actual legal move. It contains no depth, score or scored lines. Java validates the context and legal move before play. Web uses the same typed boundary; Android uses the shared transport. The Hard opening repertoire still takes precedence, and provider failure never selects a Native fallback.

Hints, the evaluation bar and Game Review still require exact, legal, source-bound observations at the appropriate completed depth. An unscored opponent decision cannot be converted into a scored analysis. The fix does not make previously incomplete coaching complete.

Both successful opponent decisions and failures retain the original UCI exchange. A failure preserves its full source context before the transport is closed. Android stores these receipts atomically in its bounded journal; Web errors carry the failing request and raw provider output. A component or host-process result does not establish Android rendering or packaged execution.

## Reproducible component suite

`stockfish-opponent-stops.json` contains the two original checkpoints and observed engine rows. Components replay both failures, reject illegal or stale bestmoves, preserve the raw failed coaching exchange and reject invented exact scores. The compiled Web probe also runs both checkpoints through the real pinned WASM and Java validation.

```powershell
mvn -o -B -ntp -pl atf-tests test '-Dtest=LiteOpponentSuite' `
  "-Dchess.stockfish.bundle=$site" "-Dchess.extent=$report"
```

Supply the external qualified Web build as `$site`. Without it, the compiled-runtime test is explicitly skipped. `LiteOpponentSuite` imports original Node assertion values into ATF Extent; a TAP count or a missing assertion cannot qualify the test. The suite also covers strict coaching, provider isolation, rating mathematics and calibration-policy negatives.

## Nonsaturated calibration, at most 100 games

[The YAML policy](../../atf-tests/src/test/resources/lite-opponent-calibration.yaml) fixes the game ceiling, pilot nodes, anchor configuration, opening families, prefix lengths and bootstrap before play. [LiteOpponentLeague](../../atf-tests/src/test/java/ro/atf/chess/LiteOpponentLeague.java) collects into a fresh external directory under `C:\work\sah` using frozen playing classes.

- Pilot: two opening families, both colors, at each predeclared anchor budget. If neither resolved score falls in the declared interval, use the predeclared fallback budget. All pilot and fallback games count toward the same ceiling.
- Selection: choose the pilot anchor closest to 50%; report capped games separately. No final outcome selects or changes the anchor.
- Final: other opening families and short prefixes declared by YAML, with both colors. Prefixes within a family are correlated, so uncertainty is resampled by family, not by treating all games as independent starts.
- Every game retains its complete legal move ledger, original provider observations, anchor commands, PGN and result. At the ply cap it remains unfinished; it is never adjudicated as a draw to obtain Elo.
- The estimate is performance relative to the configured desktop Stockfish 19 anchor and its node budget. It is not human/FIDE Elo, Full-equivalent strength, or a Native Hard Delta Elo. If the final sample saturates, keep the infinite or unavailable result and describe the limitation.

The initial 3000-anchor collection remained saturated after its small pilot. It was stopped prospectively with 46 attempts, including three interrupted games whose flushed ledgers remain intact. That whole collection stays exploratory and is excluded from the new estimate. A separately frozen 3190-anchor policy excludes every already-started family, selects its anchor only from new pilots and assigns five other families to the final 40-game sample. The YAML charges all 46 earlier attempts against the overall 100-game limit. This redesign is disclosed rather than pooling differently configured games into a favorable rating.

To audit the finished collection, add `-Dchess.liteLeague=$collection` to the suite command. The importer replays every move, reconstructs PGNs and terminal results, checks exclusion of pilot families and recomputes the final rating, family interval and unfinished-game sensitivity. Negative controls reject modified ledgers and foreign phases even when their digest is recomputed.

## Evidence and delivery

Set `SAH_STUDY_ROOT` to `C:\work\sah`. The stable entry is `.studii/active-j7-offline-evaluation/README.md`; current repair evidence is `.studii/lite-opponent`. Extent embeds expected/actual assertions and verdicts. Original PGN/UCI ledgers remain separate because they permit independent offline replay; temporary compiler output does not become a permanent study artifact.

The delivery owner must build and sign a new APK from the merged source, run its bounded platform sanity and verify README-to-asset download through RAG. This task qualifies the shared/Web contracts and Android build separately; it does not replace the already published APK.
