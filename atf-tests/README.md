# Chess verification

## Overview

This Maven consumer compiles the shared game core and runs JVM components, governance and explicitly selected benchmarks. ATF Reporting, Test Kit and Governance Kit are test-scoped libraries. [Strategy](../docs/testing/README.md) · [Architecture](../docs/architecture.md)

Shared source, Markdown, Maven and XML mechanisms are executed by Governance Kit; Chess retains the targeted module, diagram and receipt policies. `SharedGovernanceAdoptionTest` rejects missing delegate calls and shared-namespace shadows. The independent release validator also consumes the common binary outside this test scope. [Responsibility map](../lib/README.Governance.md)

- [Executable test matrix](test-matrix.md) locates the selectors, prerequisites and reporting boundaries by production owner.

## Public audit API

- [`audit.Checks`](src/test/java/ro/atf/chess/audit/Checks.java) records comparisons, expected rejections and original observed verdicts. Assertions still throw on failure; snapshots are immutable and full evidence retains its existing bound.
- [`audit.ExtentAudit`](src/test/java/ro/atf/chess/audit/ExtentAudit.java) owns parameter injection, real setup/body/teardown phases, diagnostics and the shared report session. An observation or cleanup-only assertion cannot qualify an empty test body.
- [NodeComponentRun](src/test/java/ro/atf/chess/audit/node/NodeComponentRun.java) owns the subprocess for Pages, Openings, Web analysis layout, the evaluation bar and Stockfish transport. It shares one deadline across launch and execution, confirms bounded cleanup and keeps a TAP excerpt in Extent on process failure. The [runner tests](src/test/java/ro/atf/chess/audit/node/NodeComponentRunTest.java) check the executable, arguments and run identity.
- [NodeTapReceipt](src/test/java/ro/atf/chess/audit/node/NodeTapReceipt.java) admits the original assertions only after the final TAP plan matches every declared case. Repeated verdicts, a bailout or a partial stream invalidate the receipt. [Parser tests](src/test/java/ro/atf/chess/audit/node/NodeTapReceiptTest.java) exercise those checks without Node.
- New test packages import these public types. They do not import root-package helpers or game types to publish an assertion. This is a local test-support API, not an application dependency or a new distributed library.
- The old root-package `Checks` and `ExtentAudit` are compatibility adapters. They add no comparison, phase or publishing implementation; the extension supplies only the legacy parameter type and instance. Remove them after their last consumer migrates.

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":20,"padding":8}}}%%
flowchart LR
    Legacy["Root tests"] -->|uses| Adapter["Adapters"]
    Adapter -->|delegates| Audit["Audit API"]
    Docs["Diagram tests"] -->|uses| Audit
    Audit -->|publishes| Report["Reporting"]
```

<details>
<summary><strong>Legend — test owners and reporting boundary</strong></summary>

- Both test populations share one audit implementation and one report-session owner per JUnit root. Existing root-package consumers keep their selectors and parameter types; moved diagram classes have an explicit package migration.
- The diagram package owns Markdown and legend policy, not game rules. Its public visual inspector is also consumed by the wider documentation scan.
- Extent records actual assertion values, verdicts and phases. A JVM fixture does not establish native or browser rendering.

</details>

<details>
<summary><strong>References — source and checks</strong></summary>

- [Checks.java](src/test/java/ro/atf/chess/audit/Checks.java)
- [ExtentAudit.java](src/test/java/ro/atf/chess/audit/ExtentAudit.java)
- [MarkdownVisualContract.java](src/test/java/ro/atf/chess/governance/documentation/diagram/MarkdownVisualContract.java)

</details>

## Focused governance suite

`ChessDiagramGovernanceSuite` selects the two diagram test classes and their twelve original methods in `ro.atf.chess.governance.documentation`. It is a focused subset; `ChessGovernanceSuite` remains their sole primary owner, and `ChessJvmSuite` discovers them through that owner.

The focused cases exercise label budgets, collapsed legends and references to existing sources. The main documentation scan applies the same controls to the maintained guides.

From an isolated checkout with JDK 21, a prepared Maven repository and an external work directory:

<details>
<summary><strong>Run the diagram suite</strong></summary>

```powershell
mvn -pl atf-tests -am test '-Dtest=ChessDiagramGovernanceSuite' '-Dsurefire.failIfNoSpecifiedTests=false' "-DargLine=-Djava.io.tmpdir=$workRoot" "-Dchess.extent=$workRoot/diagram-governance.html"
```

</details>

Use a fresh report path. Running the focused subset and its primary suite is two executions with overlapping tests, not additional coverage. Benchmarks and native/browser publishers retain their existing separate input gates.

## Persistence coverage

**Chess persistence coverage** runs this profile when storage, its selected tests or the profile inputs change. The Actions artifact retains the original results, the JaCoCo method counters and the class fingerprint. [Actions workflow](../.github/workflows/chess-persistence-coverage.yml)

Run from an external source snapshot with JDK 21 and an existing external `$workRoot`. Use a fresh Extent path for every execution.

<details>
<summary><strong>Measure and verify MatchStore</strong></summary>

<!-- chess-pair: example -->
```powershell
$flags = @(& ./release-tools/scripts/New-ChessMavenArguments.ps1 -WorkRoot $workRoot)
mvn @flags -pl atf-tests -am -Pcoverage-audit "-Dchess.extent=$workRoot/match-store.html" clean verify
```

</details>

- The default selection contains `MatchStoreTest`, `MatchLedgerReviewTest`, `MatchStoreRecoveryTest` and `StockfishReviewPersistenceComponentTest`. It also runs the explicit reanalysis method in `ExternalEngineAnalysisTest` and the existing journal components `ReviewJournalComponentTest` and `ReviewIncrementalPersistenceComponentTest`. The profile uses one Surefire fork and preserves caller JVM flags. `verify` enforces the measured floor of 167 executed branches and 168 executed lines in `MatchStore`.
- To measure a smaller comparison cohort, set `-Dchess.coverage.tests=<selector>` and run `clean test org.jacoco:jacoco-maven-plugin:0.8.13:report@match-store-coverage-report`. Use the default `clean verify` for the coverage gate.
- Keep the Surefire XML, Extent, elapsed time, `atf-tests/target/coverage/jacoco.exec`, the `coverage/report` HTML/XML/CSV and the SHA-256 of `target/classes/ro/atf/chess/match/storage/MatchStore.class`. The default measurement covers the outer `MatchStore` class.
- Require the execution file, the matching class, the selected test inventory and the successful JaCoCo check in the build log. A skipped check is incomplete. Compare matching class bytes for parity experiments. When the store changes, report method counter changes alongside the old and new class identities.
- Recovery components cover refused writes, retry after reopening, damaged archive fields and a playable save with unreadable order. Branch counters omit exception handlers. [Recovery components](src/test/java/ro/atf/chess/match/storage/MatchStoreRecoveryTest.java) · [Coverage counters](https://www.jacoco.org/jacoco/trunk/doc/counters.html) · [Maven check](https://www.jacoco.org/jacoco/trunk/doc/check-mojo.html)
- The archive recovery cases reopen portable snapshots with missing, mistyped, truncated or duplicated indices. The write-refusal case fills the archive, verifies the unchanged snapshot, and retries with the same game ID, normal retention and preserved reviews. [Recovery components](src/test/java/ro/atf/chess/match/storage/MatchStoreRecoveryTest.java)
- The review position recovery case verifies that an out-of-range cursor and a refused write preserve the saved analysis and playable variation after reopening. It then verifies that a successful retry restores the newly selected position. [Recovery components](src/test/java/ro/atf/chess/match/storage/MatchStoreRecoveryTest.java)
- When selecting a saved game fails, the previous resume target survives reopening. A successful retry switches to the selected game in one transaction. [Saved selection](src/test/java/ro/atf/chess/match/storage/MatchStoreRecoveryTest.java)
- Stockfish recovery reads the complete journal from the archive when the slot retains its ID but loses its checkpoint, and after the slot is reused. Work without a durable ID is canceled before search or storage. A change to the opening choice cancels old work even when the moves match, and the reopened game collects fresh evidence. Shorter or invalid writes leave the accepted journal intact. [Stockfish journal](src/test/java/ro/atf/chess/review/persistence/StockfishReviewPersistenceComponentTest.java)
- Archived review components check the report separately from the saved cursor. Missing, malformed or foreign reports yield no cached analysis and leave the archived game available. A report write requires the exact finished checkpoint. A refused write preserves all stored bytes and a retry replaces only the report. [Archive recovery tests](src/test/java/ro/atf/chess/match/storage/MatchStoreRecoveryTest.java)
- A bookmark for the previous checkpoint is refused after the archive checkpoint changes. The portable ledger requires a checkpoint digest for report and cursor writes. Reopening after a refused write restores the committed pair. [Bookmark ownership](src/test/java/ro/atf/chess/match/storage/MatchStoreTest.java) · [Portable ledger](src/test/java/ro/atf/chess/match/storage/MatchLedgerReviewTest.java)
- Legacy migration records a skipped check for active games or reports bound to another checkpoint. Explicit external reanalysis requires valid external evidence for the finished archive. A successful replacement stores the new report and clears the old cursor in one transaction. Validation or storage failure preserves the previous pair. [Legacy migration](src/test/java/ro/atf/chess/match/storage/MatchLedgerReviewTest.java) · [External replacement](src/test/java/ro/atf/chess/engine/stockfish/ExternalEngineAnalysisTest.java)
- Archive lookup refuses missing and unknown IDs. A checkpoint key can be present even when the entry cannot reopen. The recovered list keeps readable finished games and leaves damaged entries on disk. [Archive recovery tests](src/test/java/ro/atf/chess/match/storage/MatchStoreRecoveryTest.java)
- Archive-order components exercise missing, mistyped and inconsistent indexes, along with foreign storage keys and unusable IDs. They check the recovered order after reopening and the atomic save of that order with the next result. [Finished-game recovery](../docs/board/README.md#recovering-the-finished-game-list) · [Recovery component](src/test/java/ro/atf/chess/match/storage/MatchStoreRecoveryTest.java)

### Game Review bookmark coverage

Measure one class per run in a fresh external `$workRoot`. Start with the bookmark codec and the session and persistence tests.

<details>
<summary><strong>Measure the saved review position</strong></summary>

<!-- chess-pair: example -->
```powershell
$flags = @(& ./release-tools/scripts/New-ChessMavenArguments.ps1 -WorkRoot $workRoot)
$subject = 'GameReviewBookmark'
$evidence = Join-Path $workRoot $subject
$tests = 'GameReviewSessionTest,MatchStoreTest,MatchLedgerReviewTest,MatchStoreRecoveryTest'
mvn @flags -pl atf-tests -am -Pcoverage-audit `
    "-Dchess.coverage.subject=$subject" "-Dchess.coverage.tests=$tests" `
    "-Dchess.coverage.data=$evidence.exec" "-Dchess.coverage.report=$evidence-report" `
    "-Dchess.extent=$evidence.html" clean test `
    org.jacoco:jacoco-maven-plugin:0.8.13:report@match-store-coverage-report
```

</details>

For reopening, repeat the command once for `GameReviewSession` and once for `GameReviewTimeline` with `$tests = 'GameReviewSessionTest,GameReviewTimelineTest'`. Read the session constructor and timeline `restore` counters alongside the assertions for the final board and the saved history ply. [Session tests](src/test/java/ro/atf/chess/review/GameReviewSessionTest.java)

Check that each report contains exactly the selected class. Keep its class SHA-256, the exact selector, Surefire XML and the original JaCoCo files. The MatchStore `verify` command applies the persistence floor.

## Preservation checks

- The [game flow evidence](../docs/board/README.md#game-flow-evidence) names four existing JVM methods and their exact Extent comparisons. Select the affected method directly. `GameFlowDocumentationGovernanceTest` verifies the mapping from the guide to the test body. The guide accepts LF and CRLF line endings. A blank line separates evidence records.
- The [puzzle flow evidence](../docs/board/README.md#puzzle-flow-evidence) selects the small JVM checks for reopening a puzzle, revealing hints and unlocking Next. `GameFlowDocumentationGovernanceTest` checks their exact comparison labels within the named methods.
- The [opening flow evidence](../docs/board/openings.md#opening-flow-evidence) maps the lesson, hint cues and replay to three focused JVM methods and their exact Extent comparisons.

- `AuditApiComponentTest` consumes the API from a foreign package and checks recorded failures, read-only snapshots, evidence bounds, real lifecycle phases and false-PASS rejection.
- `ExtentGovernanceTest` retains the legacy consumer and receipt-negative assertions. Running old and new consumers in one collection also checks their shared session ownership.
- `SuiteGovernanceTest` checks primary-suite identity, default/benchmark separation and the focused subset. `AuditBoundaryGovernanceTest` parses Java dependencies, rejects malformed source and exercises replacement-proof admission through the public extension. Governance Kit provides syntax and publication checks. Chess owns the selected inventory and verdicts. [Library contract](../lib/README.Governance.md)
- Extraction evidence compares discovered methods and the original expected/actual/verdict rows before and after relocation. Preserve method names and tags, normalize only the declared package/parameter changes, and reject any unaccounted method loss.

- [`NodeComponentRunTest`](src/test/java/ro/atf/chess/audit/node/NodeComponentRunTest.java) checks ordered script arguments, the optional bundle path, run identity and bounded cleanup. For a Stockfish migration, compare original TAP assertions and Extent verdicts with a valid bundle, an invalid bundle and the optional selector disabled. Compare JaCoCo method counters using the matching class bytes for each run. [Stockfish component checks](src/test/java/ro/atf/chess/web/stockfish/ChessWebStockfishTransportTest.java) · [Coverage protocol](../docs/testing/README.md#jvm-suites)
- [`MatchEvaluationTest`](src/test/java/ro/atf/chess/analysis/MatchEvaluationTest.java) exercises the final score directly in JVM. It rejects an active match and checks the neutral share for each draw. For A/B/C studies, compare JaCoCo method counters from identical `MatchEvaluation.class` bytes and document the JVM rejection independently. The Java adapter parity and the Node rendering fixture retain their original selectors. [Coverage protocol](../docs/testing/README.md#jvm-suites)

[Documentation policy](../docs/governance/README.md) · [Remaining work](../docs/feedback/README.md)
