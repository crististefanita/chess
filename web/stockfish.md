# Stockfish analysis on Web and Android

## Requested Lite migration

The current source uses **Stockfish Lite** for calculated hints, the evaluation bar, opening analysis, the manual board and Game Review. Native Basic, Advanced and Hard remain available, with a separate **Stockfish Lite** opponent option. That option reuses the shared Hard repertoire while it has a reply, then asks Stockfish Lite to choose its move; Java validates its provider, full context and legal move. It does not change or inherit the Elo of Native Hard. Catalog solutions and stored opening references retain their recorded provenance. [Acceptance and remaining work](../docs/feedback/stockfish-web.md) · [Native A/B and Elo](../docs/testing/hard-ab-elo.md)

## Ownership

| Route | Calculation | State owner |
|---|---|---|
| AI-game hint and evaluation bar | Stockfish Lite | Selected Java match position and complete history |
| Manual analysis board | Stockfish Lite | Java study line and bookmark |
| Calculated opening analysis | Stockfish Lite | Exact opening lesson prefix |
| Interim and final Game Review | Stockfish Lite free/played comparisons | Recorded Java game and validated provider evidence |
| Puzzle solution and authored theory | Verified catalog and legal replay | Shared Java catalog |
| Opponent move, Native choice | Native Basic, Advanced or Hard | Shared Java match policy |
| Opponent move, optional Stockfish choice | Shared Hard repertoire, then Stockfish Lite | Saved Java match and exact legal-move validation |

The bar displays White's engine evaluation on the shared gradual centipawn scale. +1 pawn occupies 60% and +8 about 83%; finite scores leave both colors visible. Observed WDL remains unchanged for review and grading. The visual scale is not an Elo measurement or a measured human win probability. Changing opponent level cannot weaken the coaching engine or select another analysis provider.

## Request and validation

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"sequence":{"mirrorActors":false,"messageMargin":24,"wrap":true}}}%%
sequenceDiagram
    participant UI as Position
    participant Native as Native worker
    participant Lite as Stockfish Lite
    participant Java as Java validator
    par Coaching
        UI->>Lite: Analyze full history
        Lite-->>Java: Exact scores and lines
        Java-->>UI: Source-bound coaching
    and Opponent turn
        alt Native selected
            UI->>Native: Choose move
            Native-->>UI: Revision-bound reply
        else Lite selected without a book reply
            UI->>Lite: Choose move
            Lite-->>Java: Bestmove and raw trace
            Java-->>UI: Validated legal reply
        end
    end
```

<details>
<summary><strong>Legend — independent computation and state</strong></summary>

- Coaching and opponent work use independent requests. Both start from full source history.
- Native workers return a revision-bound move. The selected Lite opponent searches when the Hard repertoire has no reply.
- Java validates provider evidence, context and legality. An unavailable opponent result exposes retry.
- Changing the position cancels its coaching request. Late replies cannot replace the current display.

</details>

<details>
<summary><strong>References — source and checks</strong></summary>

- [stockfish-broker.mjs](src/main/web/stockfish-broker.mjs)
- [StockfishCoaching.java](../chess-core/src/main/java/ro/atf/chess/StockfishCoaching.java)
- [ChessWebStockfishTransportTest.java](../atf-tests/src/test/java/ro/atf/chess/ChessWebStockfishTransportTest.java)

</details>

Every request carries the original FEN and full move prefix, including side, rights, clocks and repetition history. Equal board placement does not establish equal context. Java validates provider/build/options, exact depth, source identity and every PV move. Failed startup or incomplete evidence reports unavailability; there is no Native coaching fallback.

[StockfishCoaching](../chess-core/src/main/java/ro/atf/chess/StockfishCoaching.java) and [StockfishTransport](../chess-core/src/main/java/ro/atf/chess/StockfishTransport.java) implement native orchestration. [AndroidStockfish](../android/app/src/main/java/ro/atf/chess/android/AndroidStockfish.java) verifies the packaged engine and network. Web's [policy](src/main/web/stockfish-analysis.mjs) uses the separately pinned WASM worker.

## Scores, hints and review

Both platforms request one thread, 32 MiB hash, 200,000 nodes and MultiPV 3 without skill limiting. Requested nodes and observed work remain distinct. Stockfish reports the side-to-move score; the displayed bar normalizes it to White, independently of orientation.

Only fully completed exact MultiPV cohorts are comparable. The latest complete common-depth batch survives an interrupted deeper iteration; ranks from different depths are never combined. Offer at most three selectable lines: always the leader, plus alternatives within 60 cp and 50 expected-score points, or with the same mate distance. Three close lines remain visible when available. A sole sound line has no empty selector row. Tabs share one row, preserve independent replay cursors and do not run another search. The outline bulb uses the same muted color across Openings, AI and the Analysis board.

Game Review compares the free root with the actual played root at their highest common completed depth. It retains the complete observed PV and provider identity. A bounded search is not an exhaustive tactical proof. No unscored Native continuation or static leaf score is appended to an external PV.

Covered opponent opening histories reuse the independently measured roots from `opening-reference.yaml`, up to three within 40 cp for Native choices. The persisted per-game ordinal rotates eligible choices before repetition and restores the same choice after restart. In **Stockfish Lite**, the shared Hard authored repertoire has precedence; when it has no reply for the exact history, Stockfish Lite searches with the pinned full-strength, one-thread, 200,000-node policy. Saved engine identity survives resume. Opponent turns in this mode are engine searches and do not create Native Hard Elo observations.

An opponent search returns the typed, unscored `ENGINE_BESTMOVE`. A node-limited final UCI move remains playable even if its score is only a bound; no scored PV, depth or evaluation is invented. Exact hints, the bar and Review reject this decision payload and retain their completed-depth requirements. Both successful decisions and failed analysis attempts retain full context and raw UCI evidence. [Reproductions and bounded Elo protocol](../docs/testing/engine/calibration/lite-opponent.md)

## Saved analyses

The Web incremental collector stores complete per-ply free/played observations in the Lite-specific namespace. Exact initial FEN, full history, engine build and options govern reuse. Final review aggregates validated complete work; missing, modified or foreign evidence cannot be saved as complete. Old Full and Native archives keep their original provider until explicit reanalysis.

Android also retains provider-bound complete comparisons in MatchStore's separate `stockfish-work` journal. Each pair is committed before progress; process restart resumes only missing work. Branches keep the exact common history, foreign/corrupt evidence is recollected, and failed writes prevent completion. The 64-entry RAM hint cache, at most 64 diagnostic UCI receipts and completed archives remain separate scopes. [Implementation and native recovery evidence](../docs/testing/android/apk-review.md)

## Distribution

The source is Stockfish.js 19.0.1 at `0d5dd7944f88c817c07a26bc4fb1905d5f9c46d6`. The Lite Web loader is 28,230 bytes and WASM is 1,845,971 bytes, independently pinned to the upstream release. [Vendor notices and manifest](src/main/web/stockfish/README.md) · [Build verifier](tools/verify-stockfish.mjs)

Android uses the compatible `nn-61e7af4bb97d.nnue` network and the same fork's `LITE_NET=yes` build. API 26, PIE and 16 KB ELF LOAD alignment are checked for `arm64-v8a`, `x86_64` and `armeabi-v7a`. The unmodified source archive, GPL notices, reproducible recipe and disclosed native-only `uci.loop()` → `uci->loop()` patch accompany the package. [Native package](../android/app/src/main/assets/stockfish/README.md) · [Independent package guard](../android/stockfish-package.gradle)

Lite has a smaller network; package size establishes neither equivalent Full strength nor a new Native Hard Elo. Cold Web loading is asynchronous and local computation needs no remote analysis service. Previously published immutable runtimes retain their bytes for older open tabs.

## Verification

`ChessWebStockfishTransportTest` imports the original Node expected, actual and verdict rows into Extent. The shared runner gives the five transport scripts 60 seconds and the compiled WASM selector 210 seconds. The compiled selector stays disabled when `chess.stockfish.bundle` is absent or empty. A supplied path reaches Node verbatim through `J7_STOCKFISH_BUNDLE`. An invalid path fails with the original Node exit and bounded TAP diagnostics. [Test strategy](../docs/testing/README.md)

`StockfishCoachingComponentTest`, `AndroidStockfishCoachingTest` and `ExternalEngineAnalysisTest` cover exact histories, common completed depths, partial/bounded cohorts, cancellation, independent opponent progress, WDL perspective, legal PVs, closed owners and archive negatives. `StockfishNativeTransportTest` is a separately enabled host-process probe and cannot qualify an Android executable.

The external durable path is covered by [StockfishReviewPersistenceComponentTest](../atf-tests/src/test/java/ro/atf/chess/StockfishReviewPersistenceComponentTest.java): actual facade/journal/preference adapter with mocked disk/UCI boundaries. The separate two-process Android sanity observes packaged Lite, durable suffix recovery and the actual review UI at font 1.3; it qualifies the sanity APK, not a new signed release. [Native scope and reproduction](../docs/testing/android/apk-review.md)

The signed APK must start its packaged engine and retain raw UCI, original assertions and a capture in Extent. Package/build success and mocked components are not a device PASS. Font, rotation and source-sized replay retain their existing component and platform scopes. [Release procedure](../docs/release/README.md#qualification-and-publication) · [Unmet acceptance](../docs/feedback/stockfish-web.md)

TeaVM targets Java 17 even when tests run on Java 21. The portability guard rejects Java 21-only collection methods. Keep native diagnostic benchmarks separate from the production Stockfish provider, and retain explicit skips rather than calling them PASS.
