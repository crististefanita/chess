# Stockfish analysis on Web and Android

## Requested Lite migration

Stockfish Lite supplies calculated coaching on Web and Android and is an optional opponent. Native Basic, Advanced and Hard have their own playing policies and Elo measurements. [Provider acceptance](../docs/feedback/stockfish-web.md) · [Native A/B and Elo](../docs/testing/hard-ab-elo.md)

## Ownership

| Route | Calculation | State owner |
| --- | --- | --- |
| AI-game hint and bar | Stockfish Lite | Java match position and history |
| Manual analysis board | Stockfish Lite | Java study line and bookmark |
| Calculated opening analysis | Stockfish Lite | Exact lesson prefix |
| Interim and final Game Review | Lite free and played roots | Recorded Java match and validated evidence |
| Puzzle solution and authored theory | Catalog and legal replay | Shared Java catalog |
| Native opponent | Basic, Advanced or Hard | Java match policy |
| Stockfish Lite opponent | Shared Hard repertoire, then Lite | Saved match and legal-move validation |

Authored solutions and measured opening references keep their original provenance. [Analysis sources](../docs/board/analysis-sources.md)

## Request and validation

The initial FEN and full move prefix carry side, rights, clocks and repetition history. Java verifies provider, build, options, depth, source and every PV move. The Web broker owns request lifetime and exact-result reuse before Java applies the result.

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":20,"padding":8}}}%%
flowchart LR
    accTitle: Route a Web Stockfish request through the broker
    accDescr: Validate the private worker request, reuse an exact cached result when possible, and discard results from cancelled or replaced jobs.
    Worker["Java worker request"] -->|normalize| Lookup{"Cache hit?"}
    Lookup -->|yes| Return["Reply to worker"]
    Lookup -->|no| Search["Search Lite"]
    Search -->|finished| Owner{"Same active job?"}
    Owner -->|no| Drop["Discard result"]
    Owner -->|yes| Cache["Check cache admission"]
    Cache -->|send result| Return
    Return -->|validate context| Apply["Java applies result"]
```

<details>
<summary><strong>Legend — request ownership, cache and final validation</strong></summary>

- The request ID belongs to one worker. The broker consumes private Stockfish messages before UI listeners. Cancel or termination removes that owner's job and aborts its search. A late result from a removed job cannot reach Java.
- Each client keeps up to 64 cached results. The key binds provider/build, exact history and root, budget, MultiPV, forced move or depth, and request purpose. Cache admission requires a finished, complete and exact result for the bound source. A cache miss can return to Java even when the result is ineligible for reuse. Java decides whether the result can be used.
- Coaching and opponent searches have separate purposes. Failed startup or incomplete exact coaching is reported as unavailable. Android supplies the same Java analysis contract through the native UCI process adapter.

</details>

<details>
<summary><strong>References — request routing and validation</strong></summary>

- [Web broker](src/main/web/stockfish-broker.mjs) · [Analysis policy](src/main/web/stockfish-analysis.mjs) · [Broker tests](tests/stockfish/stockfish-broker.test.mjs) · [Transport assertions](../atf-tests/src/test/java/ro/atf/chess/ChessWebStockfishTransportTest.java)
- [StockfishCoaching](../chess-core/src/main/java/ro/atf/chess/StockfishCoaching.java) · [StockfishTransport](../chess-core/src/main/java/ro/atf/chess/StockfishTransport.java) · [Packaged-engine adapter](../android/app/src/main/java/ro/atf/chess/android/AndroidStockfish.java)

</details>

### Opponent turn

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":20,"padding":8}}}%%
flowchart LR
    accTitle: Select a legal move for the current AI turn
    accDescr: Native follows its own policy. Lite tries the shared Hard repertoire first and uses an unscored engine decision when the book has no reply.
    Choice["Opponent"] -->|Native| Native["Native"]
    Choice -->|Lite| Book["Hard book"]
    Book -->|no reply| Lite["bestmove"]
```

<details>
<summary><strong>Legend — move, context and evidence</strong></summary>

- The repertoire can reuse up to three measured roots within 40 cp for a covered exact history from `opening-reference.yaml`. The persisted game ordinal rotates eligible choices and preserves the choice on restart. The chosen opponent engine also survives resume.
- Off book, Lite returns an unscored `ENGINE_BESTMOVE`. Java validates provider, full history, legality and the current turn. A legal final UCI move can be played even if its last score is a bound. Provider failure leaves the turn available for retry.
- Retain the source context and raw UCI for decisions and failures. Lite play has its own calibration and leaves the Native Hard Elo record separate.

</details>

<details>
<summary><strong>References — opponent policy and reproductions</strong></summary>

- [Shared book and turn policy](../chess-core/src/main/java/ro/atf/chess/ChessMatch.java) · [Exact-history reference](../chess-core/src/main/resources/opening-reference.yaml) · [Reproductions and bounded Elo](../docs/testing/engine/calibration/lite-opponent.md)

</details>

## Scores, hints and review

Both adapters request one thread, 32 MiB hash and 200,000 nodes with strength limiting disabled. Free analysis requests up to three PVs, bounded by the number of legal moves. A forced played root and an opponent search use one PV. Retain the requested budget and observed work separately.

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":20,"padding":8}}}%%
flowchart LR
    accTitle: Project exact observations into hints and Game Review
    accDescr: A completed cohort can display the score or offer close lines. Review pairs the free and played roots at the same completed depth.
    Batch["Cohort"] -->|score| Score["White"]
    Batch -->|filters| Hints["Hints"]
    Batch -->|free root| Pair["Review pair"]
    Played["Played root"] -->|same depth| Pair
```

<details>
<summary><strong>Legend — score, line selection and review</strong></summary>

- **Bar.** Normalize the side-to-move score to White, independently of board orientation. On the shared scale +1 pawn is 60% and +8 about 83%. Finite values keep both colors visible. Retain raw WDL for grading.
- **Hints.** Use the latest complete exact cohort with distinct roots and one depth, even if a deeper iteration was interrupted. Offer the leader and up to two alternatives within both 60 cp and 50 expected-score points, or with the same signed mate distance. A sole line needs no tab row. Tabs share one row, keep independent cursors and reuse the result. Match, Openings and Analysis board share the muted outline bulb.
- **Review.** Compare free and played roots at the highest common completed depth and retain the original PV and provider. Exact score consumers reject `ENGINE_BESTMOVE`. The bounded comparison preserves the observed PV, including its endpoint.

</details>

<details>
<summary><strong>References — score and review rules</strong></summary>

- [Hint line filter](../chess-core/src/main/java/ro/atf/chess/MatchHint.java) · [Score conventions and replay](../docs/board/analysis-sources.md#score-conventions) · [Per-move review](../docs/board/game-review.md#evaluating-a-ply)

</details>

## Saved analyses

| Store | Reuse and recovery |
| --- | --- |
| In-memory cache | Reuse complete results within the 64-entry cache scope. |
| Web Lite journal | Validate each complete free/played pair against the initial FEN, history, build and options. Aggregate valid pairs and complete the review only when every required pair is valid. |
| Android `stockfish-work` | Commit the pair before publishing progress. Resume missing work after restart. Branches keep the exact common history. Recollect foreign or corrupt pairs. Failed writes block completion. |
| Completed archive and diagnostics | Keep the original Full or Native provider until explicit reanalysis. Retain diagnostic UCI separately, up to 64 receipts on Android. |

[Persistence component](../atf-tests/src/test/java/ro/atf/chess/StockfishReviewPersistenceComponentTest.java) · [Native recovery and qualified evidence](../docs/testing/android/apk-review.md)

## Distribution

Stockfish.js 19.0.1 is pinned to `0d5dd7944f88c817c07a26bc4fb1905d5f9c46d6`.

| Platform | Pinned package and evidence |
| --- | --- |
| Web | 28,230-byte loader and 1,845,971-byte WASM, independently pinned. Cold startup is asynchronous and computation runs locally. Older immutable runtimes retain their published bytes. [Notices and manifest](src/main/web/stockfish/README.md) · [Build verifier](tools/verify-stockfish.mjs) |
| Android | `LITE_NET=yes` with `nn-61e7af4bb97d.nnue`. Guard API 26, PIE and 16 KB ELF LOAD alignment for `arm64-v8a`, `x86_64` and `armeabi-v7a`. Retain the original archive, GPL notices, reproducible recipe and native `uci.loop()` → `uci->loop()` patch. [Native package](../android/app/src/main/assets/stockfish/README.md) · [Package guard](../android/stockfish-package.gradle) |

## Verification

- **Web transport.** `ChessWebStockfishTransportTest` imports the original expected values, observations and verdicts from Node into Extent. Five scripts get 60 seconds each.
- **Real Web WASM.** Run `compiledPortsRunTheRealShippedEngine` in the same class. It gets 210 seconds and passes `chess.stockfish.bundle` unchanged as `J7_STOCKFISH_BUNDLE`. An absent bundle skips execution. Invalid input retains the original Node exit and bounded TAP.
- **JVM and Android.** `StockfishCoachingComponentTest`, `AndroidStockfishCoachingTest` and `ExternalEngineAnalysisTest` cover exact history, completed depth, partial and bounded lines, cancellation, independent opponent work, WDL, legal PVs and invalid archives.
- **Host process.** Enable `StockfishNativeTransportTest` separately and keep the host receipts.
- **Native recovery.** `StockfishReviewPersistenceComponentTest` exercises real journal and preference adapters with mocked disk and UCI. Two-process sanity observes packaged Lite, suffix recovery and the rendered review at 1.3× on the sanity APK.
- **Signed APK and rendered Web.** Retain packaged-engine startup, raw UCI, original assertions and a signed-APK capture in Extent. Keep separate Browser MCP geometry for font, rotation and source-sized replay when affected.

TeaVM targets Java 17 and the tests run on Java 21. Portability governance rejects Java 21-only collection calls in the shared runtime.

[Test strategy](../docs/testing/README.md) · [Web profiles](verification.md) · [Release qualification](../docs/release/README.md#qualification-and-publication) · [Open platform evidence](../docs/feedback/stockfish-web.md)

### Native UCI bursts near mate

The process reader and the search consumer run independently. A burst near mate can fill the queue before the consumer reaches the final `bestmove`.

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":20,"padding":8}}}%%
sequenceDiagram
    accTitle: Drain or cancel a burst of native UCI output
    accDescr: The reader preserves each row under queue pressure. The search accepts a complete exact cohort or stops when its owner closes.
    participant Engine as Native engine
    participant Pipe as Reader and FIFO
    participant Search as Search consumer
    Engine->>Pipe: Emit exact info rows and bestmove
    Note over Pipe: At 512 pending rows the reader waits
    alt Search continues
        loop While the search reads the queue
            Pipe-->>Search: Deliver rows in arrival order
        end
        Search->>Search: Validate bestmove and the complete cohort
    else Owner closes
        Search->>Pipe: Close and interrupt the reader
        Pipe-->>Search: Refuse more results on the closed channel
    end
```

<details>
<summary><strong>Legend — backpressure and exact completion</strong></summary>

- The queue blocks the reader instead of evicting earlier UCI lines. When the search drains a row, the reader can resume and deliver the remaining rows through `bestmove`.
- Only a complete exact cohort at one depth with distinct roots is eligible for a hint. Bounds or missing ranks cannot complete it. `bestmove` must also have an exact PV before the search returns.
- Close interrupts the blocked reader and schedules `stop` and `quit`. A canceled search cannot publish a hint. The burst fixture drives the actual Java process transport with deterministic rows.

</details>

<details>
<summary><strong>References — process lifecycle and regression</strong></summary>

- [StockfishTransport.java](../chess-core/src/main/java/ro/atf/chess/StockfishTransport.java) · [StockfishProcessBurstTest.java](../atf-tests/src/test/java/ro/atf/chess/StockfishProcessBurstTest.java)

</details>

| Fixture | What the component check observes |
|---|---|
| Mate in one | Three distinct hint roots at the last complete depth and the final exact free/played review pair at a common depth. |
| Mate in two and three | A saturated queue, all three MultiPV roots, the depth and signed mate distance, and the complete legal principal variation for each position. |
| Close while full | The reader exits and the canceled search publishes no hint. |

The probe supplies deterministic UCI bursts through the Java process boundary. The published reports retain separate component and signed Android receipts. [Process burst test](../atf-tests/src/test/java/ro/atf/chess/StockfishProcessBurstTest.java) · [Native transport](../chess-core/src/main/java/ro/atf/chess/StockfishTransport.java) · [Evidence for 0.18.3](../release/0.18.3/reports/README.md)

### Rendered Stockfish probe

With the [external Web build](verification.md#web-engine-parity), set `$site` to its site directory and `$chromium` to the browser executable. Use the private Maven arguments and a fresh report path. JUnit serves the bundle at a loopback address and launches the browser in headless mode.

<details>
<summary><strong>Run the rendered hint, review and reload</strong></summary>

<!-- chess-pair: example -->
```powershell
$sourceCommit = (git rev-parse HEAD).Trim()
mvn @mavenRepo -pl atf-tests -am test '-Dtest=ChessWebStockfishPlaywrightE2e#realStockfishHintReviewAndReloadRemainUsable' '-Dsurefire.failIfNoSpecifiedTests=false' `
    "-Dchess.web.bundle=$site" "-Dchess.web.playwright.browser=$chromium" `
    "-Dchess.web.playwright.source=$sourceCommit" "-Dchess.stockfish.browser.extent=$workRoot/stockfish-browser.html"
```

</details>

Read the bundle SHA-256, source revision and browser version in Extent. The scenario measures 390 × 844 at default text, 360 × 640 at 130% and 740 × 420 at 130%. It checks the Stockfish 19 Lite label and depth in the playable variation, the exact provider in full review and the selected move after reload. [Playwright test source](../atf-tests/src/test/java/ro/atf/chess/ChessWebStockfishPlaywrightE2e.java)

The separate Node fixture exercises the pinned WASM in the bundle. [Node.js package checks](tests/README.md#local-execution) · [Signed Android acceptance](../docs/testing/android/apk-review.md#android-game-review-qualification)
