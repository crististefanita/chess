# Analysis sources and selectable lines

## Required coaching contract

Use **Stockfish Lite** for on-demand hints, the evaluation bar, comparisons and intermediate or final Game Review across Android and Web, including localhost. The selected opponent level and coaching provider are independent. If the result is missing, display the unavailable state and preserve the provider. [Implementation and acceptance](../feedback/stockfish-web.md)

Keep the provenance of stored opening measurements, catalog solutions and calculated coaching explicit. [Measurement protocol](../testing/hard-ab-elo.md)

## Scope

Chess Lab consumes measured Stockfish 19 references in **Openings**. The APK and TeaVM worker share Java rules, catalogs and storage contracts. Web hints, opening analysis, the manual board and new Game Reviews use the local Stockfish WebAssembly engine. Android uses the local Lite transport for the same calculated coaching surfaces; platform acceptance remains separately reported. The generator's executable and stored reference YAML remain a separate source. [Current implementation and Android acceptance](../feedback/stockfish-web.md) · [Web provider and validation](../../web/stockfish.md)

| Context | Calculation owner | Meaning |
|---|---|---|
| Known opening prefix: bar and recommended continuations | Stockfish 19, recorded in [opening-reference.yaml](../../chess-core/src/main/resources/opening-reference.yaml) | Exact lesson history, depth 16, Threads 1, Hash 16 MiB, MultiPV 3; retain at most three roots within 40 cp of the best. |
| Opponent move at a covered opening prefix | The same stored Stockfish 19 roots, selected by the shared Java [OpeningRepertoire](../../chess-core/src/main/java/ro/atf/chess/opening/book/OpeningRepertoire.java) | A saved per-game ordinal rotates pseudo-randomly among the measured roots. Exact history must match; verified repertoire overrides stay authoritative and uncovered positions use the existing curated theory/search behavior. No live engine call is added to opponent moves. |
| Calculated opening coaching on Android | [StockfishCoaching](../../chess-core/src/main/java/ro/atf/chess/engine/stockfish/StockfishCoaching.java) with the full lesson history | Stockfish Lite supplies the displayed bar and recommendations. Missing stored data cannot select Native coaching. |
| Web opening and manual-board analysis | [Local Stockfish engine](../../web/stockfish.md) with the Java context validator | A live source-bound search; its depth, WDL and PVs are separate from stored opening references. |
| Documented theory paths | [OpeningTheory](../../chess-core/src/main/java/ro/atf/chess/opening/book/OpeningTheory.java) | Up to three authored or ECO continuations in catalog order, without a claim that each is engine-best. |
| AI-game and manual-board hint | [MatchHint](../../chess-core/src/main/java/ro/atf/chess/analysis/MatchHint.java) validates the provider result | Web and Android use their pinned Stockfish Lite transports. Opponent difficulty never weakens the coaching engine. Only close alternatives are offered. |
| Intermediate and final game review | [GameReview](../../chess-core/src/main/java/ro/atf/chess/review/GameReview.java) validates best/played comparisons | Native [ReviewJournal](../../chess-core/src/main/java/ro/atf/chess/review/persistence/ReviewJournal.java) is distinct from external Stockfish evidence. Android migration must preserve provider-bound journals; aggregation requires complete same-provider samples. |
| Static estimate in cached Web replay | [HintPreview](../../chess-core/src/main/java/ro/atf/chess/engine/analysis/HintPreview.java) | Separately labelled endpoint comparison from the source side to move. The recorded Stockfish delta remains a White score. |

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":20,"padding":8}}}%%
flowchart LR
    Offline["Stockfish 19"] -->|measures| Catalog["Opening YAML"]
    Catalog -->|offers| Reference["Exact-prefix lines"]
    History["Full history"] -->|requests| Lite["Stockfish Lite"]
    Lite -->|returns| Journal["Validated analysis"]
    Journal -->|feeds| Review["Game Review"]
```

<details>
<summary><strong>Legend — calculated coaching and catalog knowledge</strong></summary>

- The diagram describes calculated coaching separately from catalog knowledge.
- Web runs its pinned engine locally on demand; the Android Stockfish adapter is validated against its own executable and data pins.
- Java validates legal replay for both transports.
- Stored references keep their original measured depth and source; they are not relabelled as new live searches.
- Native proof-based catalog checking is independent of the coaching provider.

</details>

<details>
<summary><strong>References — source and checks</strong></summary>

- [opening-reference.yaml](../../chess-core/src/main/resources/opening-reference.yaml)
- [StockfishCoaching.java](../../chess-core/src/main/java/ro/atf/chess/engine/stockfish/StockfishCoaching.java)
- [stockfish-broker.mjs](../../web/src/main/web/stockfish-broker.mjs)

</details>

## Score conventions

- **Vertical advantage bar:** the shared Java `MatchEvaluation.whiteShare()` maps the measured White score `cp` to `0.5 + 0.5 × cp / (400 + |cp|)`. Equal play stays at 50%; +1, +3 and +8 pawns occupy about 60%, 71% and 83%. Every finite centipawn score leaves the other segment visible. Mate estimates and final results retain their endpoints; draws stay centered. Web and Android use the same projection in games, openings and the analysis board. Orientation only reverses the track direction. This display scale is not WDL or a calibrated probability; raw CP, mate distance, WDL, legal PV and provider evidence remain intact for review and grading. [Executable scale and adapter contracts](../../atf-tests/src/test/java/ro/atf/chess/board/EvaluationBarScaleTest.java)

- **Reference score:** White centipawns at the recorded search horizon. **Ref. Δ** is the current exact-prefix score minus its parent-prefix score. Orientation does not change its sign.
- **Replay estimate:** static endpoint minus starting value, from the side to move at the replay source. Cached Web replay shows its perspective beside the values and names the reference engine separately. Live calculated replay uses the external observation. [Audited Web component](../../atf-tests/src/test/java/ro/atf/chess/web/study/ChessWebOpeningStudyTest.java)
- **Game Review:** legacy native same-horizon scores become per-mille loss, grades and accuracy under [game-review.yaml](../../chess-core/src/main/resources/game-review.yaml). External reviews retain Stockfish WDL at a common completed depth; the same contract is required for the Android migration. An eligible result can add a rating estimate under its existing opponent policy; changing the analyzer does not recalibrate an opponent.
- **Search evidence:** PV length, completed depth and selective depth are different quantities. Record actual nodes/time and the requested cap separately. A depth-16 reference or a longer PV is neither a human Elo measurement nor a proof of every future defense; free/played comparisons require the same context, provider and completed horizon.

## Selectable lines

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":20,"padding":8}}}%%
flowchart LR
    accTitle: From a completed search to a replay branch
    accDescr: One complete MultiPV batch supplies the close alternatives. The selected branch keeps its own cursor.
    Batch["Complete MultiPV"] -->|filters| Close["Close scores"]
    Close -->|offers| Tabs["Up to three lines"]
    Tabs -->|opens| Replay["Branch cursor"]
```

<details>
<summary><strong>Legend — batch, selectors and return</strong></summary>

- Web uses the latest complete exact batch at one finished depth. On interruption it keeps that batch and then filters close alternatives.
- Show a selector row for two or three lines. Keep one row with visual truncation, full accessible names and targets 48 CSS px on Web or 48 dp on Android.
- Switching branches preserves independent plies. Closing restores the source position. The Android dialog has three stable branch IDs and the reference loader rejects a fourth line.

</details>

<details>
<summary><strong>References — selection and replay checks</strong></summary>

- [Stockfish broker](../../web/src/main/web/stockfish-broker.mjs)
- [HintSelectableLinesComponentTest](../../atf-tests/src/test/java/ro/atf/chess/engine/coaching/replay/HintSelectableLinesComponentTest.java)

</details>

Web DOM components exercise each RO/EN selector, retained cursors, Back/Next and one completed analysis request. Rendering requires separate evidence.

## Evidence and updates

Reference generation records the exact Stockfish binary digest and fixed settings. Retain the prefix input and raw UCI transcript outside the checkout; regenerate after changing the lesson paths and run the [component selection](../testing/README.md#analysis-reuse-components). [Generation contract](openings.md#measured-opening-references)

Keep reference metadata separate from native static replay estimates and native review-work identity. Only complete comparisons enter the journal; policy/version mismatches trigger explicit missing-work recovery. [Persistence contract](game-review.md#persistent-per-move-work)
