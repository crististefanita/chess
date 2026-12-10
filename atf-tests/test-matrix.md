# Executable test matrix

## At a glance

Start with the behavior that changed. Find the source owner and select the smallest test level that can observe the behavior at risk.

### Choosing the smallest useful test

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":20,"padding":8}}}%%
flowchart LR
    accTitle: Choose the test that can observe the change
    accDescr: Follow the change from its source owner to the smallest test and the result it produces.
    Change["Change"] -->|locates| Owner["Source owner"]
    Owner -->|selects| Test["Test boundary"]
    Test -->|produces| Evidence["Result"]
```

<details>
<summary><strong>Legend — selection and scope</strong></summary>

- The source owner tells you where to start. Chess Core runs through `atf-tests`.
- Select the smallest boundary that exercises the behavior. Use an Android or browser journey when the risk depends on the platform.
- Keep the result with its selector, runner and original inputs.

</details>

<details>
<summary><strong>References — owners and selection</strong></summary>

- [Testing strategy](../docs/testing/ATF_TestingStrategy.md)
- [ATF test owner](README.md)

</details>

| I need to… | Start here |
|---|---|
| Find the right module and runner | [Detailed module × test level matrix](#detailed-module--test-level-matrix) |
| Run a JVM suite or an exact test method | [JVM suites](#jvm-suites) |
| Run Android or Web checks, or import an existing receipt | [Executors and evidence](#executors-and-evidence) |
| Run a study with external inputs | [External-evidence gates](#external-evidence-gates) |
| Review how LangGraph checks JVM evidence | [LangGraph review](#langgraph-review) |
| Review a change to this page | [Matrix governance](#matrix-governance) |

<a id="module--test-level"></a>

## Detailed module × test level matrix

✅ marks an offline JVM component check. Named executors mark another available level. Expand a module below for its exact selectors.

<!-- chess-coverage-summary -->
| Owner | Available checks |
| --- | --- |
| [`android`](../android/README.md) | Delegates to `android/app` |
| [`android/app`](../android/app/README.md) | ✅ Component · [Device](#executors-and-evidence) |
| [`atf-tests`](README.md) | ✅ Component · [Receipt](#executors-and-evidence) |
| [`chess-core`](../chess-core/README.md) | ✅ Component |
| [`release-tools`](../release-tools/README.md) | ✅ Component · [PowerShell](#executors-and-evidence) |
| [`web`](../web/README.md) | [Node.js](#executors-and-evidence) · ✅ Component · [Worker](#executors-and-evidence) · [Playwright](#executors-and-evidence) |
<!-- /chess-coverage-summary -->

The marks show which boundary this map can select. For execution results, check the selected test’s original report or receipt. Read the [ATF-J8 matrix](https://github.com/crististefanita/atf_j8/blob/74606f07b54adf27e694df15838eef70a6ee9964/docs/testing/ATF_TestingGuide.md) for the presentation convention.

### Exact selectors

`chess-core` runs through Maven’s `atf-tests` module. Select a JUnit class or method with `-Dtest`. Run the listed Node.js and PowerShell commands from the project root.

<!-- chess-test-matrix -->
<details>
<summary><code>android</code></summary>

Gradle root delegates to the application. [Sources and evidence](../android/README.md)

</details>

<details>
<summary><code>android/app</code></summary>

JVM coaching presentation and native analysis in the installed app. [Sources and evidence](../android/app/README.md)

- **Component** `AndroidStockfishCoachingTest`
- **E2E** `./scripts/run-android-sanity.ps1 -AnalysisOnly`

</details>

<details>
<summary><code>atf-tests</code></summary>

Offline product contracts and import of original Android board sanity evidence. [Sources and evidence](README.md)

- **Component** `ChessComponentSuite`
- **Integration** `AndroidSanityPublication#publishBoardSanity`

</details>

<details>
<summary><code>chess-core</code></summary>

Match history retains castling and en passant when replayed. [Sources and evidence](../chess-core/README.md)

- **Component** `ChessMatchTest#historyPreservesCastlingAndEnPassant`

</details>

<details>
<summary><code>release-tools</code></summary>

RAG plan preparation and Maven workspace arguments. [Sources and evidence](../release-tools/README.md)

- **Component** `RagPlanPreparationTest`
- **Integration** `pwsh -File release-tools/scripts/tests/MavenRepositoryArguments.Tests.ps1 -WorkRoot $workRoot`

</details>

<details>
<summary><code>web</code></summary>

Line navigation, Web shell, packaged worker, and the Stockfish hint, review and reload journey. [Sources and evidence](../web/README.md)

- **Unit** `node --test --test-name-pattern "Line cursors distinguish" web/tests/navigation/line-navigation.test.mjs`
- **Component** `ChessWebShellTest`
- **Integration** `ChessWebParityPublication#packagedWorkerProjectsInlineMatchAnalysis`
- **E2E** `ChessWebStockfishPlaywrightE2e#realStockfishHintReviewAndReloadRemainUsable`

</details>
<!-- /chess-test-matrix -->

## Executors and evidence

| Boundary | Before running | What the result supports |
|---|---|---|
| Maven / JUnit | Use JDK 21, Maven and Node.js on PATH. Set a fresh Extent path for each run. | The selected JVM assertions. The Web shell component tests include Node.js accessibility contracts. |
| Web / Node.js | Run the exact test name filter in the matrix from the project root. | The isolated line navigation contract and its Node.js diagnostics. |
| Release tools / PowerShell | Use PowerShell 7 and an allocated `$workRoot`. | Script-level validation of Maven repository arguments and its diagnostics. |
| Android / board sanity receipt | Provide the original board sanity `prepare` receipt at `chess.android.receipt` with the other phase files and captures from that run. | The original board sanity verdict and its provenance in Extent. |
| Android / installed app | Prepare `-Adb`, `-Serial` and `-LeaseFile`, then use `-AnalysisOnly` for the matrix entry. [Android runner](../docs/testing/android/sanity.md) | The instrumented analysis path on the selected device. |
| Web / packaged worker | Provide `chess.web.bundle`. For the numeric selector in the matrix, also enable `chess.web.nativeCompatibility=true`. [Web build](../web/README.md) | Worker parity and, when explicitly enabled, compatibility with the former Native provider. |
| Web / Playwright | Provide `chess.web.bundle`, `chess.web.playwright.browser` and a fresh `chess.stockfish.browser.extent`. [Stockfish Web](../web/stockfish.md#verification) | The real browser journey through a Stockfish hint, review and reload. |

### Publishing an Android receipt

The publisher imports the output of board sanity. The matrix’s `-AnalysisOnly` entry runs a separate Android journey.

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":20,"padding":8}}}%%
flowchart LR
    accTitle: From board sanity to the Extent report
    accDescr: Board sanity produces a native receipt. The JUnit publisher imports it into Extent.
    Runner["Board sanity"] -->|produces| Receipt["Native receipt"]
    Receipt -->|feeds| Publisher["JUnit publisher"]
    Publisher -->|records| Report["Extent report"]
```

<details>
<summary><strong>Legend — receipt provenance</strong></summary>

- Board sanity produces the original receipt, the phase files and the captures.
- `AndroidSanityPublication#publishBoardSanity` imports that run. TalkBack uses a dedicated publisher.
- Extent retains the imported verdict and its origin.

</details>

<details>
<summary><strong>References — runner and publisher</strong></summary>

- [Android sanity guide](../docs/testing/android/sanity.md)
- [Publication source](src/test/java/ro/atf/chess/android/evidence/AndroidSanityPublication.java)

</details>

## JVM suites

Use the default entry point for offline checks. In an IDE, run a suite as JUnit. To isolate one contract in Maven, use a class or an exact method with `-Dtest`.

| JUnit entry point | What it checks |
|---|---|
| `ChessJvmSuite` | Default Maven entry point for components and governance. Excludes every `benchmark`-tagged test. |
| `ChessComponentSuite` | Offline JVM checks for rules, positions and puzzles, progress, games, openings, hints and geometry. Includes Web accessibility contracts run through Node.js. |
| `ChessGovernanceSuite` | Production source boundaries, suite inventory, Extent results and diagnostics, local documentation links, AI policy and release qualification. |
| `ChessDiagramGovernanceSuite` | Focused Markdown and diagram checks through the public audit API. Its twelve methods already belong to the primary `ChessGovernanceSuite`. Count each method once. |
| `ChessBenchmarkSuite` | Stockfish, the offline league and the Elo anchor. Each opt-in probe requires its documented inputs. |

From the project root in the disposable checkout, allocate a separate `$mavenRepo` for each parallel checkout. Use a fresh `$workRoot` for the reports. [Private repository setup](../release-tools/README.md#build-and-commands)

<details>
<summary><strong>Run the JVM selection</strong></summary>

<!-- chess-pair: example -->
```powershell
mvn @mavenRepo test "-Dchess.extent=$workRoot/jvm.html"
mvn @mavenRepo test '-Dtest=ChessComponentSuite' "-Dchess.extent=$workRoot/components.html"
mvn @mavenRepo test '-Dtest=ChessGovernanceSuite' "-Dchess.extent=$workRoot/governance.html"
mvn @mavenRepo test '-Dtest=ChessMatchTest#historyPreservesCastlingAndEnPassant' "-Dchess.extent=$workRoot/match-history.html"
```

</details>

[JUnit suite sources](src/test/java/ro/atf/chess/suites)

### External-evidence gates

Receipt-backed probes appear as skipped when their output property is absent or blank. Supplying the path enables the probe and requires the study protocol's pinned revision and digests. Missing, foreign or altered receipts then fail the enabled probe.

| Probe | Opt-in property |
|---|---|
| Hard hint audit | `chess.hardHintStudy.output` |
| Hard league publication | `chess.hardLeague.output` |
| Native puzzle study | `chess.puzzleStudy.output` |
| Hint-audit collection | `chess.hintAudit.output` |
| Learning archive and postgame audit | `chess.learning.output` |

`SuiteGovernanceTest` verifies suite membership and the opt-in boundary. Its clean-input check runs the receipt-backed classes without the input properties and expects the benchmark cases to be skipped. [Stockfish, league and Elo setup](../docs/board/ai-quality.md#checks-for-every-change)

<details>
<summary>Benchmark and audit evidence</summary>

- **Offline league.** `AiLeagueBenchmarkTest` plays 72 games with at most three workers and independently verifies each replay. Use a fresh TSV at `-Dchess.league` and a fresh Extent path to retain results and checkpoints.
- **Hard transfer.** In `ChessBenchmarkSuite`, one `HardQuestTransferBenchmarkTest` probe checks every public and independent puzzle using position and objective. The other measures the Hard opponent from the position alone, with chapter totals, misses and the cap in Extent. The Tactical training floor is 39 for the frozen set of 48 IDs. [Regression thresholds](src/test/resources/hard-quest-transfer.yaml)
- **Puzzle search.** Retain the search from the same call and distinguish repertoire from adaptive ceilings. The audit uses negative cases and frozen accuracy floors. [Puzzle audit contract](../docs/testing/engine/hard-audit.md#position-only-puzzle-audit)
- **RAG CLI and receipts.** [RagCliEncodingTest](src/test/java/ro/atf/chess/release/rag/RagCliEncodingTest.java) launches separate JVMs and uses PowerShell 7.4+ (`pwsh` on PATH or `chess.pwsh`). Legacy stdout and stderr code pages must still yield valid UTF-8 bytes. Unicode fixtures preserve citation hashes. Invalid workspaces, missing anchors and malformed input fail without a success receipt. Extent retains the command, exit result and original bytes.

</details>

<details>
<summary>Shift-left comparison and coaching evidence</summary>

- **Compare A/B/C on identical fixtures.** Run the current suite, the candidate with existing checks, and the candidate with direct unit tests. Keep one boundary check per deployed adapter. [MatchStore example](README.md#persistence-coverage)
- **Measure matching production bytecode.** Use fresh JaCoCo execution files and matching class bytes. Report scoped line and branch counters, expected negative mutations and exception cases separately. [JaCoCo counters](https://www.jacoco.org/jacoco/trunk/doc/counters.html)
- **Audit coaching work.** `CoachingProofTest`, `CoachingProofOracleTest` and `CoachingStabilityTest` exercise forcing chains, reserve accounting, interruption, cache and root selection. Record ordinary nodes and the proof receipt separately.
- **Preserve provenance.** Keep the original format of old journals. Completed tactical checks and independent Stockfish or Elo measurements each support their own conclusion.

</details>

## LangGraph review

The opt-in pilot reconciles the ordered JVM plan with the original Surefire XML. Maven and JUnit own the test verdicts.

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":20,"padding":8}}}%%
flowchart LR
    accTitle: LangGraph reconciles the plan and the receipts
    accDescr: The ordered JVM plan and the original Surefire receipts feed the advisory review.
    Plan["Exact JVM plan"] -->|sets order| Audit["LangGraph review"]
    Receipts["Surefire XML"] -->|supplies| Audit
    Audit -->|writes| Result["Advisory checkpoint"]
```

<details>
<summary><strong>Legend — advisory scope</strong></summary>

- Resume checks the recorded run and its pinned inputs. The reconciliation distinguishes missing, observed, revalidated and invalid receipts.
- `RagLangGraphPilotAudit` reads the existing pilot artifacts. Enable it with `chess.langgraph.dir` and use a fresh Extent path.
- Android, Web and release qualification use their own evidence gates.

</details>

<details>
<summary><strong>References — pilot and executable audit</strong></summary>

- [LangGraph audit command](../release-tools/README.md#langgraph-pilot)
- [Audit source](src/test/java/ro/atf/chess/release/rag/RagLangGraphPilotAudit.java)

</details>



## Matrix governance

| Check | What it verifies |
|---|---|
| [TestMatrixGovernanceTest](src/test/java/ro/atf/chess/governance/suites/TestMatrixGovernanceTest.java) | One row per maintained owner, exact level and selector, direct link to the owner README, and selector resolution. |
| [SuiteGovernanceTest](src/test/java/ro/atf/chess/governance/suites/SuiteGovernanceTest.java) | One primary suite per audited JVM method, plus offline and opt-in boundaries. |
| [DocumentationGovernanceTest](src/test/java/ro/atf/chess/governance/documentation/DocumentationGovernanceTest.java) | Local files and Markdown anchors, including feedback links. |
| [MarkdownDiagramGovernanceTest](src/test/java/ro/atf/chess/governance/documentation/diagram/MarkdownDiagramGovernanceTest.java) | Portable Mermaid structure, labelled flow edges and adjacent collapsed legends. |
| [DocumentationPairGovernanceTest](src/test/java/ro/atf/chess/governance/documentation/DocumentationPairGovernanceTest.java) | The pair gate compares tracked EN/RO document inventory, structure and link destinations. Review translation meaning in both editions. |

When an owner or selector changes, verify it in the source and build declarations, update the marked table in both editions and run the governance suite. Keep commands, evidence limits and section routes aligned across EN and RO. [Writing rules](../docs/governance/README.md) · [Evidence lifecycle](../docs/testing/documentation-lifecycle.md)

For new flows, use `LR` to keep ownership and evidence readable from left to right. Give each diagram one question, short quoted nodes and labelled arrows, then put its legend and local references underneath. [ATF-J0 diagram practices](https://github.com/crististefanita/atf_j0/blob/cb654a4c/docs/practices/README_Atf_DocumentationBestPractices.md#diagrams-one-question-one-perspective)
