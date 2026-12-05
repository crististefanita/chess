# Executable test matrix

## Overview

Use the production owner to choose the row, then run its selector in the stated executor. Rows name representative entry points and need a real selector at each level shown.

## Module × test level

<!-- chess-test-matrix -->
| Module | Unit | Component | Integration | E2E | Sources and evidence |
|---|---|---|---|---|---|
| `android` | — | — | — | — | [Sources and evidence](../android/README.md) |
| `android/app` | — | `AndroidStockfishCoachingTest` | — | `./scripts/run-android-sanity.ps1 -AnalysisOnly` | [Sources and evidence](../android/app/README.md) |
| `atf-tests` | — | `ChessComponentSuite` | `AndroidSanityPublication#publishBoardSanity` | — | [Sources and evidence](README.md) |
| `chess-core` | — | `ChessMatchTest#historyPreservesCastlingAndEnPassant` | — | — | [Sources and evidence](../chess-core/README.md) |
| `release-tools` | — | `RagPlanPreparationTest` | `pwsh -File release-tools/scripts/tests/MavenRepositoryArguments.Tests.ps1 -WorkRoot $workRoot` | — | [Sources and evidence](../release-tools/README.md) |
| `web` | `node --test --test-name-pattern "Line cursors distinguish" web/tests/navigation/line-navigation.test.mjs` | `ChessWebShellTest` | `ChessWebParityPublication#packagedWorkerProjectsInlineMatchAnalysis` | `ChessWebStockfishPlaywrightE2e#realStockfishHintReviewAndReloadRemainUsable` | [Sources and evidence](../web/README.md) |
<!-- /chess-test-matrix -->

- The dash marks a level with no entry in this map. The Android Gradle root delegates to its application. Maven compiles Chess Core as the source directory of atf-tests.
- JUnit selectors run from the project root using the Maven reactor and a fresh Extent path. Node and PowerShell selections have their own diagnostics. When a JVM wrapper imports a native receipt, Extent keeps its origin and verdict.
- The Web bundle proof needs a packaged TeaVM worker. Android and browser E2E selectors require the prepared platform and remain opt-in. The Android publisher only imports an existing receipt.

- **Platform prerequisites.** Android needs `-Adb`, `-Serial` and `-LeaseFile`. The browser E2E needs `chess.web.bundle`, `chess.web.playwright.browser` and a fresh `chess.stockfish.browser.extent`. [Android runner](../docs/testing/android/sanity.md) · [Stockfish Web](../web/stockfish.md#verification)

## JVM suites

Use the default entry point for offline checks. Select a suite for a boundary, or run the exact method when a change affects one contract.

<details>
<summary>Shift-left comparison and coaching evidence</summary>

- **Compare A/B/C on the same fixtures.** Run the live suite, the candidate with existing checks, and the candidate with direct units. Keep one boundary check per deployed adapter. [MatchStore example](README.md#persistence-coverage)
- **Measure the same production bytecode.** Use fresh JaCoCo execution files and matching class bytes. Report scoped line and branch counters, expected negative mutations, and exception cases separately. [JaCoCo counters](https://www.jacoco.org/jacoco/trunk/doc/counters.html)
- **Audit coaching work.** `CoachingProofTest`, `CoachingProofOracleTest` and `CoachingStabilityTest` cover forcing chains, reserve accounting, interruption, cache and root selection. Record ordinary nodes and the proof receipt separately.
- **Preserve provenance.** Old journals retain their recorded shape. Completed tactical checks and independent Stockfish or Elo measurements each support their own conclusion.

</details>

| JUnit entry point | What it checks |
|---|---|
| `ChessComponentSuite` | Rules, positions and puzzles, progress, games, openings, hints, and geometry verified in the JVM. Includes Web accessibility contracts run through Node.js. Runs offline. |
| `ChessGovernanceSuite` | Production source boundaries, suite inventory, Extent results and diagnostics, local documentation links, AI policy, and release qualification. |
| `ChessDiagramGovernanceSuite` | Focused Markdown/diagram subset in its own package, through the public audit API. Its twelve methods still belong only to the primary `ChessGovernanceSuite`; do not combine this subset with its parent to count another execution. |
| `ChessBenchmarkSuite` | Stockfish, the offline league, and the Elo anchor. Each probe starts when given its documented inputs. |
| `ChessJvmSuite` | The default Maven entry point. Runs components and governance; evidence-backed benchmarks stay opt-in. |

### External-evidence gates

`ChessJvmSuite` excludes benchmark-tagged methods, so a clean Maven run never tries to open a developer's external study directory. In `ChessBenchmarkSuite`, receipt-backed probes are enabled only when their evidence output property is nonblank; with no directory they appear as skipped, not as passing assertions. Once enabled, the probe still requires its separately pinned revision and digest properties and fails on missing, foreign, or altered receipts.

| Probe | Opt-in property |
|---|---|
| Hard hint audit | `chess.hardHintStudy.output` |
| Hard league publication | `chess.hardLeague.output` |
| Native puzzle study | `chess.puzzleStudy.output` |
| Hint-audit collection | `chess.hintAudit.output` |
| Learning archive and postgame audit | `chess.learning.output` |

`SuiteGovernanceTest` verifies the default/benchmark suite boundary and these input gates. The targeted clean-input run also invokes the receipt-backed classes without properties and asserts that their benchmark cases are skipped. The individual study protocols own the additional revision and digest arguments.

`SuiteGovernanceTest` also verifies the separate opt-in LangGraph audit. Select `RagLangGraphPilotAudit` with `chess.langgraph.dir` and a fresh Extent path. [LangGraph audit command](../release-tools/README.md#langgraph-pilot)

From the TMP copy, with JDK 21, Maven, and Node.js available on PATH, run the suite you need. Allocate `$mavenRepo` separately in each parallel checkout. [Private repository setup](../release-tools/README.md#build-and-commands)

<details>
<summary><strong>Run the JVM selection</strong></summary>

```powershell
mvn @mavenRepo test "-Dchess.extent=$workRoot/jvm.html"
mvn @mavenRepo test '-Dtest=ChessComponentSuite' "-Dchess.extent=$workRoot/components.html"
mvn @mavenRepo test '-Dtest=ChessGovernanceSuite' "-Dchess.extent=$workRoot/governance.html"
```

</details>

- In the IDE, run the suite class as a JUnit test. For a single case, use its class or method directly, for example `-Dtest=ChessMatchTest#historyPreservesCastlingAndEnPassant`.
- Use a fresh Extent file for each run. `ChessJvmSuite` is the safe default report and excludes every `benchmark`-tagged test. Run `ChessBenchmarkSuite` separately with its documented inputs to collect or replay external evidence.
- [JUnit entry points](src/test/java/ro/atf/chess/suites)

JUnit marks external-evidence probes skipped when their output/receipt directory is absent; the gate is attached to each evidence-backed class or method and verified by `SuiteGovernanceTest`. Supplying an output path opts into the probe, after which missing or changed receipts fail normally. The default Maven run never executes benchmark-tagged methods. [Setting up Stockfish, the league, and the Elo anchor](../docs/board/ai-quality.md#checks-for-every-change)

`AiLeagueBenchmarkTest` plays the 72 league games in a pool of at most three workers and independently verifies replay of each result. Use a fresh TSV path in `-Dchess.league` and a fresh Extent report. This covers concurrent searches and retention of each game's checkpoints.

- `HardQuestTransferBenchmarkTest` runs in `ChessBenchmarkSuite`. One probe requires the correct solution for every public and independent puzzle, using the position and objective.
- The other measures the Hard opponent's decision using only the position. Extent shows chapter totals, misses, and compliance with the cap.
- The threshold of 39 in Tactical training applies to the 48 IDs in the frozen set. [Regression thresholds](src/test/resources/hard-quest-transfer.yaml)

- `SuiteGovernanceTest` compares the plans discovered by JUnit. Each audited JVM method belongs to one primary suite.
- Android and TalkBack receipt publication have explicit entry points. `DocumentationGovernanceTest` checks local files and Markdown anchors, including those in feedback.

- **RAG CLI.** [RagCliEncodingTest](src/test/java/ro/atf/chess/RagCliEncodingTest.java) runs the compiled CLI in separate JVMs and PowerShell 7.4+ (`pwsh` on PATH or `chess.pwsh`). Legacy stdout and stderr code pages must still produce valid UTF-8 bytes.
- **RAG evidence.** Valid Unicode fixtures preserve citation hashes. Invalid workspaces, missing anchors and malformed input fail without a success receipt. Extent retains the command, exit result and original stdout/stderr bytes.

Puzzle auditing retains the actual search from the same call and distinguishes repertoire from adaptive ceilings, with negative tests and frozen accuracy floors. [Contract and interpretation](../docs/testing/engine/hard-audit.md#position-only-puzzle-audit)
