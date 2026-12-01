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

- Opening-variety and completed-MultiPV changes are shipped in edition 0.18.0. Both adapters cap visible recommendations at three; an interrupted deeper batch retains the latest full exact cohort.
- Web ships the independently pinned Lite loader/WASM and a distinct Lite journal namespace. New Lite journals cannot inherit old Full observations. Older archives retain their source.
- Android Lite compiles for ARM64, x86_64 and ARMv7 at API 26 with 16 KB LOAD alignment. The disclosed native-only unique-pointer CLI patch and reproducible recipe accompany the source archive; binary/data/source pins are checked during APK builds.
- Components and compiled Web integration verify legal PVs, exact history, score perspective, complete depths, cancellation, archives and independent opponent progress. Read the current Extent counts rather than inheriting an earlier prototype's PASS.
- The selectable, resumable opponent and bound-only decision repair ship on Web and Android 0.18.0. That edition used static commit `0c501218ebfa5e1b447c6e4c9c48e52ffef69a7a` ([qualified Web entry](https://github.com/crististefanita/chess/blob/0c501218ebfa5e1b447c6e4c9c48e52ffef69a7a/index.html); Actions history retired), with all 47 served files verified. On the signed APK, both original stopped contexts complete with actual legal bestmoves; the separate 37 exact-coaching and 8 opponent checks pass. Build/lint, min API 26, signing continuity and complete README downloads are qualified.

- The MultiPV correction rejects duplicate roots and retains the last completed depth with distinct alternatives. The six-ply saved line reproduces the failure and verifies aggregation without extra searches; a repeated move cannot become a second recommendation.

## Remaining work in priority order

Completed opponent reliability and configuration-relative calibration belong to the [focused protocol and original measurements](../testing/lite-opponent.md). They do not close missing exact coaching and are not Native Hard Elo. The durable Android review path now has component and real two-process sanity evidence; its signed-delivery matrix remains separate. [Recovery contract and evidence](../testing/apk-review.md)

| Priority | Gap | Closure evidence |
|---|---|---|
| P1 | Exact coaching completion | Raw failure capture is implemented and opponent availability is separated from scoring. Reproduce the still-incomplete Advanced hints/reviews with their original contexts, preserve the actual bound and stop reason, then complete exact coaching without accepting an unscored move as an evaluation. The earlier 4/6 complete games retain their original scope; the opponent match is not a replacement learning-admission sample. [Earlier measurement](../testing/current-profile-calibration.md#collector-failures-and-technical-continuation) |
| P1 | Lite quality calibration | Compare fresh independent contexts and sacrifices/recaptures with a separately identified stronger teacher; record CP/mate/WDL disagreements and uncertainty. Package size does not establish Full-equivalent strength or Native Elo. |
| P2 | Lifecycle and rendering matrix | Complete RO/EN enlarged-text rotation, open replay restoration and cancellation/restart observations on the signed APK and served Web artifact. Components establish their own scope. |

## Evidence and promotion

[Edition 0.18.0](../../release/0.18.0/reports/README.md) closes Android opponent delivery and both stopped contexts: 807 components, 75 native assertions on the exact APK, rendered Extent and complete public/authenticated/browser downloads from the main README. The retained 0.17.1 evidence keeps its original scope. The later review repair has its own source, components and API 28 sanity receipt; it is not retroactively part of that published APK. Broader signed rendering and exact-coaching completion remain open.

Keep build, raw UCI, original receipts and self-contained Extent under `C:\work\sah`. The current signed-delivery study is `.studii/release-0.18.1`; `.studii/lite-opponent` retains the reliability/calibration collection. Older Full failures and pre-patch compilation attempts remain historical input, not new Lite qualification.

The release process requires a clean candidate, independently checked package, component/governance evidence, bounded native sanity, paired EN/RO documentation and complete README-to-APK download verification. Pages publication preserves immutable runtime bytes and verifies the served bundle after deployment. [Release procedure](../release/README.md#qualification-and-publication) · [Web publication](../../web/parity.md#publishing-the-link)

Close only the acceptance demonstrated by the identified run. Retain unresolved lifecycle/persistence/quality work here; move durable behavior into the implementation guide. Native Hard's own strength feedback remains open on its separate measurements.

## Delivery of the review repair

[0.18.1](../../release/0.18.1/reports/README.md) closes delivery of the tested source in the signed distribution and prefix recovery on that exact package, with 23 original assertions after a real restart. Compact reports distinguish the current Stockfish flow from the YAML renderer fixture. Earlier editions retain their own evidence and scope; this patch neither reclassifies Native results nor supplies a new Elo.

| Priority | Area | Remaining gap | Closure criterion |
|---|---|---|---|
| P2 | Qualification · replay entry | The old Theory probe assumed manual analysis offered Native lines; the application offers Stockfish. The YAML fixture now explicitly checks renderer compatibility. | Move the retained fixture into an Android component compatibility scope, while the release gate requires current user entries and Why with the same provenance negatives. |
