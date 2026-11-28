# Stockfish Lite on Web and Android: coaching, opponent, and remaining work

## Provider contract

Stockfish Lite owns calculated hints, the evaluation bar and interim/final Game Review on Web and Android. Native Basic, Advanced and Hard remain available; a separate Stockfish Lite match option uses the shared Hard repertoire, then Stockfish Lite moves validated by Java. Stored opening references and authored puzzle solutions retain their original source. [Implementation and verification](../../web/stockfish.md) · [Native improvement protocol](../testing/hard-ab-elo.md)

| Surface | Required evidence |
|---|---|
| AI game, either color and every opponent level | One exact full-history Lite observation supplies the bar and up to three close recommendations. Stalled or failed coaching cannot block or alter the Native opponent. |
| Stockfish Lite opponent | The saved engine mode uses the Hard opening repertoire when available, otherwise a full-strength Lite UCI search; Java checks the full context and legal bestmove. Resume preserves engine choice. Failure never falls back to Native Hard. This mode has no Native AI Elo. |
| Manual board and Openings | Branch/cursor changes reject stale results; source-sized replay preserves the board and selected line. Missing stored reference never selects Native coaching. |
| Interim and final review | Free and played roots share a completed depth and provider. Archive reopening preserves identity; partial or foreign work cannot be labelled complete. |
| Puzzle explanations | Catalog replay remains verified rule knowledge. Any calculated coaching line or score needs its declared Lite provider; audit wrong-move and payoff routes separately. |

The vertical bar now uses the shared gradual centipawn projection, independently of WDL saturation. Raw Stockfish WDL remains review evidence; neither value is human Elo. The scale and both production adapters have offline component coverage. A longer PV is not a deeper completed search or stronger play. [Source conventions](../board/analysis-sources.md)

## Verified edition

- Live opening-variety and completed-MultiPV changes are retained in the integration candidate. Both adapters cap visible recommendations at three; an interrupted deeper batch retains the latest full exact cohort.
- Web ships the independently pinned Lite loader/WASM and a distinct Lite journal namespace. New Lite journals cannot inherit old Full observations. Older archives retain their source.
- Android Lite compiles for ARM64, x86_64 and ARMv7 at API 26 with 16 KB LOAD alignment. The disclosed native-only unique-pointer CLI patch and reproducible recipe accompany the source archive; binary/data/source pins are checked during APK builds.
- Components and compiled Web integration verify legal PVs, exact history, score perspective, complete depths, cancellation, archives and independent opponent progress. Read the current Extent counts rather than inheriting an earlier prototype's PASS.
- The selectable, resumable opponent and bound-only decision repair are live in Web. Pages deployed static commit `0c501218ebfa5e1b447c6e4c9c48e52ffef69a7a` in run [46171239008](https://github.com/crististefanita/chess/actions/runs/46171239008); public requests matched `index.html` and all 46 current runtime files. The real compiled Java/WASM probe replays both stopped contexts. Android compilation and lint pass at min API 26 after restoring the pinned source licence and portable API usage; the published 0.17.1 APK does not contain the current opponent mode. Its signed delivery and platform sanity remain open.

- The MultiPV correction rejects duplicate roots and retains the last completed depth with distinct alternatives. The six-ply saved line reproduces the failure and verifies aggregation without extra searches; a repeated move cannot become a second recommendation.

## Remaining work in priority order

The Catalan and Petroff opponent stops are reproduced from their original checkpoints: a 200k node limit ends with a legal final `bestmove` and a lower-bound-only score. Opponent play now accepts a separate, unscored `ENGINE_BESTMOVE`; exact hints and Review still reject that payload. Failed searches preserve full context and raw UCI before closing. The two actual fixtures and real compiled Web probe belong to the [focused reliability suite](../testing/lite-opponent.md). This closes the opponent contract defect, not the separate incomplete-coaching cases or Android delivery. Setup, seats and saved menus retain **Stockfish Lite** and `STOCKFISH_LITE`.

The separate 40-game Lite calibration scored **13 wins, 9 draws, 8 losses and 10 unfinished** against desktop Stockfish 19 configured at UCI_Elo 3190 / 4M requested nodes. Lite retains its product repertoire and 200k policy. Resolved-game performance is **3248**, with a descriptive cluster/censoring 95% envelope **3101–3411**; unfinished all-loss/all-win sensitivity is **3146–3327**. Shared starting prefixes form three correlated clusters, not five independent opening labels. All pilots and interrupted exploratory attempts count toward the **98-game** total. This is configuration-relative Web/WASM evidence, not human/FIDE Elo, Android qualification or a Native Hard gain. Original ledgers and the corrected `rating-clustered.json` are in `.studii/lite-opponent` under `C:\work\sah`; the original nominal-label fit remains separate. [Method and replay](../testing/lite-opponent.md)

| Priority | Gap | Closure evidence |
|---|---|---|
| P1 | Android delivery of the current opponent contract | Shared transport and Android compilation/lint are qualified separately. Build and sign a new APK from the merged fix through RAG, exercise the packaged opponent and strict coaching on Android, then verify the complete download from the main README. The existing 0.17.1 APK is not replaced by source or Web evidence. |
| P1 | Android durable partial review work | Persist and revalidate completed per-ply free/played observations after process death. Current Android RAM reuse and durable completed reviews are separate scopes. Verify missing work, branches, failed writes, history/provider changes and final aggregation. |
| P1 | Exact coaching completion | Raw failure capture is implemented and opponent availability is separated from scoring. Reproduce the still-incomplete Advanced hints/reviews with their original contexts, preserve the actual bound and stop reason, then complete exact coaching without accepting an unscored move as an evaluation. The earlier 4/6 complete games retain their original scope; the opponent match is not a replacement learning-admission sample. [Earlier measurement](../testing/current-profile-calibration.md#collector-failures-and-technical-continuation) |
| P1 | Lite quality calibration | Compare fresh independent contexts and sacrifices/recaptures with a separately identified stronger teacher; record CP/mate/WDL disagreements and uncertainty. Package size does not establish Full-equivalent strength or Native Elo. |
| P2 | Lifecycle and rendering matrix | Complete RO/EN enlarged-text rotation, open replay restoration and cancellation/restart observations on the signed APK and served Web artifact. Components establish their own scope. |

## Evidence and promotion

[Edition 0.17.1](../../release/0.17.1/reports/README.md) closes the identified acceptance: 735 components, 67 native assertions on the exact APK, Web review and three tabs observed through MCP, and complete downloads from the main README on both channels. The manual scope is explicit; the broader rendering matrix and P1 work above remain open.

Keep build, raw UCI, original receipts and self-contained Extent under `C:\work\sah`. The current integration study is `studii/2026-11-26-stockfish-lite-release`; older `.studii/stockfish-lite-web` and `.studii/stockfish-android-build` handoffs remain historical input, including failed Full installs and pre-patch native compilation. They are not Lite qualification.

The release process requires a clean candidate, independently checked package, component/governance evidence, bounded native sanity, paired EN/RO documentation and complete README-to-APK download verification. Pages publication preserves immutable runtime bytes and verifies the served bundle after deployment. [Release procedure](../release/README.md#qualification-and-publication) · [Web publication](../../web/parity.md#publishing-the-link)

Close only the acceptance demonstrated by the identified run. Retain unresolved lifecycle/persistence/quality work here; move durable behavior into the implementation guide. Native Hard's own strength feedback remains open on its separate measurements.
