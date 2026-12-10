# Stockfish Lite in play and analysis

[Engine calibration](README.md) · [Web and Android contract](../../../../web/stockfish.md) · [Measurement evidence](../../../../artifacts/engine/calibration/lite-opponent.md)

## At a glance

Stockfish Lite is an optional opponent and the engine behind hints, the evaluation bar and Game Review. An opponent needs a legal move for the current turn. Analysis also needs a verified score and a legal continuation.

## Playing and scoring are separate contracts

```mermaid
flowchart LR
    accTitle: What Stockfish Lite returns to the player
    accDescr: The current position goes to the engine. Play needs a verified legal move. Coaching also needs an exact score and line. Both paths retain the original exchange.
    A["Current position"] -->|play| B["Legal move"]
    A -->|coach| C["Exact analysis"]
    B -->|preserve| D["Original exchange"]
    C -->|preserve| D
```

<details>
<summary><strong>Legend — Playing and scoring</strong></summary>

- **Legal move.** Lite follows the Hard opening book first. Outside the book, Chess Lab checks the engine's move and verifies that it belongs to the current position and turn.
- **Exact analysis.** A hint or Game Review keeps the verified score, the legal continuation and the depth actually completed. A legal playing move can still be available when the last score is only a bound.
- **Original exchange.** Keep the engine request and response with the position and move history for both success and failure. If the provider is unavailable, the player can retry the same turn.

</details>

<details>
<summary><strong>References — playing and analysis</strong></summary>

- [StockfishTransport](../../../../chess-core/src/main/java/ro/atf/chess/engine/stockfish/StockfishTransport.java)
- [StockfishCoaching](../../../../chess-core/src/main/java/ro/atf/chess/engine/stockfish/StockfishCoaching.java)
- [Opponent mode component](../../../../atf-tests/src/test/java/ro/atf/chess/android/stockfish/StockfishOpponentModeComponentTest.java)

</details>

## Reproducible component suite

| Question | Appropriate check |
|---|---|
| Can an opponent play while its score is still provisional? | Component cases for legal, stale and illegal decisions |
| Does the compiled Web bundle use the same contract? | [Web Stockfish transport probe](../../../../atf-tests/src/test/java/ro/atf/chess/web/stockfish/ChessWebStockfishTransportTest.java) with the compiled bundle |
| Can a desktop Stockfish process supply a hint and review? | [Native UCI transport probe](../../../../atf-tests/src/test/java/ro/atf/chess/android/stockfish/StockfishNativeTransportTest.java) with a pinned executable |
| Does the signed Android package behave the same way? | Signed-package checks with separate opponent and analysis receipts |

## Verifying the signed Android package

The packaged-engine check reuses the reference positions from the component suite. The [release workflow](../../../release/README.md) owns the signed-package verdict and APK identity.

## How Lite strength is measured

A pilot chooses the reference opponent for a separate final group. The result is a rating relative to the selected settings, with uncertainty and unfinished games reported alongside it.

```mermaid
flowchart LR
    accTitle: How the Lite calibration uses a pilot
    accDescr: Fix the roster and limits first. Use the pilot to select the anchor. Estimate strength from the separate final games and report unfinished games separately.
    A["Frozen plan"] -->|sets up| B["Pilot games"]
    B -->|select| C["Reference opponent"]
    C -->|plays| D["Separate final games"]
    D -->|summarize| E["Estimate and limits"]
```

<details>
<summary><strong>Legend — Pilot and final games</strong></summary>

- Predeclare the anchor options and fallback, and count every attempt against the game limit. Freeze any redesigned plan before collecting a new estimate.
- Play both colors. Keep related opening starts together when estimating uncertainty, even when the opening labels differ.
- Record capped games as unfinished. A sweep can leave the estimate unbounded. Claims about a candidate's improved strength need [paired games on reserved positions](../../hard-ab-elo.md).

</details>

<details>
<summary><strong>References — calibration plan and rating</strong></summary>

- [Lite calibration policy](../../../../atf-tests/src/test/resources/lite-opponent-calibration.yaml)
- [LiteOpponentLeague](../../../../atf-tests/src/test/java/ro/atf/chess/calibration/league/LiteOpponentLeague.java)
- [LiteLeagueEvidenceTest](../../../../atf-tests/src/test/java/ro/atf/chess/calibration/league/LiteLeagueEvidenceTest.java)

</details>

## Evidence and delivery

The [calibration evidence index](../../../../artifacts/engine/calibration/README.md) leads to the recorded results. The [archive admission guide](../puzzles/learning-archive.md) explains what makes a game suitable for study.

<details>
<summary><strong>Run the Lite suite and replay an archived league</strong></summary>

Use a fresh external report path. Supply the compiled Web bundle, original league collection and verified desktop executable for their respective probes. Run each selection with its own Extent report.

```powershell
mvn -o -B -ntp -pl atf-tests test '-Dtest=LiteOpponentSuite' `
  "-Dchess.stockfish.bundle=$site" "-Dchess.liteLeague=$collection" `
  "-Dchess.extent=$report"
mvn -o -B -ntp -pl atf-tests test '-Dtest=StockfishNativeTransportTest' `
  "-Dchess.stockfish.executable=$engine" "-Dchess.stockfish.receipts=$uci" `
  "-Dchess.extent=$nativeReport"
```

The league importer replays the original legal moves and recomputes the rating, interval and unfinished-game sensitivity. Preserve the plan, source identity, PGNs, raw engine exchanges and report with the result.

</details>
