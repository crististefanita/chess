# Chess release tools

## Overview

An independent JVM module for planning, qualifying and delivering Chess releases. It produces `chess-release-tools`; Android and the Web game do not consume this JAR. [Release procedure](../docs/release/README.md)

Promotion enforces required compact UI scopes from the reviewed Git diff, independently of advisory RAG. Qualification and publication require the schema-1 request; raw-only verification cannot promote. [UI admission contract and commands](../docs/testing/android/ui-promotion.md)

## Shared mechanisms and standalone runtime

The validator uses the qualified Governance Kit and neutral Core binary for secure XML, native report facts and Markdown parsing. Chess retains receipt identities, Extent reconciliation, bilingual ordinal/sample contracts and promotion authority. [Responsibility map](../lib/README.Governance.md)

Maven copies runtime dependencies into `target/lib`; the JAR manifest and PowerShell adapter use that independent classpath. `Get-ChessReleaseClasspath` resolves selected ATF roles from `lib/library-provenance.json` and verifies their bytes before Java starts. Missing, changed or stale sidecars require a rebuild. No consumer test-class fallback is permitted. Android and Web game artifacts do not acquire these dependencies.

`ReleaseModuleLayoutTest` exercises relocated tooling, missing/tampered binary rejection, repair and the original standalone XML preflight. It uses controlled inputs without credentials, signing, upload or product E2E.

## Responsibilities

| Area | Owns |
|---|---|
| `src/main/java` | Advisory RAG, immutable Git review, evidence gates and local release synchronization. |
| `scripts` | Signing, signer continuity, authenticated download and local delivery adapters. |
| [`.atf-signing`](.atf-signing/README.md) | The existing protected identity, public certificate and relative manifest. |
| [ATF components](../atf-tests/src/test/java/ro/atf/chess/ReleaseModuleLayoutTest.java) | Module boundaries, relocated paths, recovery negatives and execution through the compiled dependency. |

The module uses the pinned Governance Kit and SnakeYAML. The kit supplies the shared Markdown and XML mechanisms and loads the neutral ATF Core. `atf-tests` consumes its artifact through Maven; the old source merger is removed. Integration tests remain in the existing ATF suites so each run has one auditable Extent publisher. Signing files and delivery scripts are outside the JAR's resources.

Git pipe readers and the input writer use independent daemon threads. Components verify a large input and repeated binary batches with one virtual-thread carrier; the existing 20-second process deadline is unchanged. This prevents a blocked stream reader from starving the writer on a small JVM.

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":20,"padding":8}}}%%
flowchart LR
    RAG["Advisory RAG"] -->|writes| Plan["JVM review plan"]
    Scripts["Delivery scripts"] -->|invokes| Gate
    Scripts -->|loads identity| Signing["Protected signing record"]
    Tests["ATF component suites"] -->|tests JAR| Gate
    Gate -->|validates| Release["Release and copy"]
```

<details>
<summary><strong>Legend — authority and ownership</strong></summary>

- RAG cites guidance and writes the advisory JVM plan. The gate evaluates release evidence independently.
- Gates admit verified evidence; scripts perform explicit delivery steps.
- The signing identity is loaded unchanged.
- Test integration supplies original Extent assertions without making the production JAR depend on the game or ATF reporting.

</details>

<details>
<summary><strong>References — source and checks</strong></summary>

- [ReleaseRag.java](src/main/java/ro/atf/chess/release/ReleaseRag.java)
- [ReleaseGate.java](src/main/java/ro/atf/chess/release/ReleaseGate.java)

</details>

## Build and commands

`ReleaseRag` writes stdout and stderr as UTF-8 bytes independently of JVM output codepages. Failures return a nonzero exit with the original UTF-8 diagnostic. This CLI contract does not replace global streams or change programmatic retrieval, citation hashes or historical receipts. Consumers must decode UTF-8; native redirection is checked with PowerShell 7.4 or newer.

[RagCliEncodingTest](../atf-tests/src/test/java/ro/atf/chess/RagCliEncodingTest.java) starts real JVMs with Windows-1252 stdout/stderr defaults and UTF-8 input. It checks Unicode paths and headings, exact redirected bytes, citation fingerprints, missing workspaces/anchors and malformed UTF-8 documents. Raw output/error bytes and process exits are embedded in Extent. Set `chess.pwsh` to the PowerShell executable when it is not on PATH.

Process fixtures keep command arguments representable in the Windows native codepage and put Romanian and wider Unicode in UTF-8 documents. This separates output validation from the launcher's earlier argv conversion; arbitrary non-native-codepage command arguments are outside this output contract.

Build in an external worktree under `C:\work\sah`, with its own Maven repository. `package` produces the thin JAR and its runtime libraries in `target/lib`. The manifest names `ReleaseGate` and records those libraries with relative paths.

Use a fresh writable Maven repository per parallel checkout. Maven 3.9+ can read an existing cache as a fallback and keeps writes in the private repository. Use `-o` only with a warm fallback. Omit `-CacheRepository` when starting without a local cache. The root bootstrap still installs the checked-in JARs and POMs from `lib/` into the private repository. An absent checked-in artifact blocks the build even if the fallback has an older copy. Reuse the same arguments for sequential commands in one checkout. [Argument tests](scripts/tests/MavenRepositoryArguments.Tests.ps1)

<details>
<summary><strong>Build and inspect the standalone CLI</strong></summary>

```powershell
$cache = Join-Path ([Environment]::GetFolderPath('UserProfile')) '.m2/repository'
$mavenRepo = @(./release-tools/scripts/New-ChessMavenArguments.ps1 -WorkRoot $workRoot -CacheRepository $cache)
mvn @mavenRepo -pl release-tools -am package
$version = ([xml](Get-Content -Raw pom.xml)).project.version
$releaseJar = "release-tools/target/chess-release-tools-$version.jar"
java -jar $releaseJar links README.md
java -cp $releaseJar ro.atf.chess.release.ReleaseRag release-tools pom.xml
```

</details>

The PowerShell adapters resolve the checkout from layout markers rather than the current directory or a fixed parent count. They can use the compiled module and `target/lib` automatically; an explicit classpath remains supported. Run the ATF components from the root with `-pl atf-tests -am`. [Suite selection](../docs/testing/README.md#jvm-suites)

## Identity and migration

The record moved from the repository root into this module without changing the encrypted key, DPAPI envelope, certificate or relative manifest. Do not create another identity to repair a path. The initializer rejects partial records and a remaining legacy root record before loading credentials; missing published keys still require explicit recovery.

Signing logs and generated certificates use an external `-WorkRoot`; downloads require a fresh external directory. Published APKs and original evidence stay in the [release area](../release/README.md). This source-layout refactoring does not rebuild or requalify the unchanged game APK.

## Hard and feedback planning

Known Hard files cite the [active priority](../docs/feedback/hard.md) and the [component, transfer and paired-Elo protocol](../docs/testing/hard-ab-elo.md) before generic board guidance. Distinct affected inputs share one citation per contract; absent owners or headings fail instead of borrowing another paragraph.

RAG is advisory. Coverage is navigation, not completed qualification or measured Elo. The [documentation lifecycle](../docs/testing/documentation-lifecycle.md) keeps completed receipts out of active feedback; unknown files still require review. HardRagGovernanceTest and FeedbackLifecycleTest exercise these boundaries offline.

## Advisory evidence

`ReleaseRag --plan` derives the schema 2 JVM plan from the committed Git diff between the reviewed ancestor and the clean checkout identified by the existing build receipt. It resolves the catalog’s direct test classes to tracked, unambiguous owners in catalog order. The same candidate, base and run ID produce identical plan bytes. [Plan and index tests](../atf-tests/src/test/java/ro/atf/chess/release/RagPlanPreparationTest.java)

Run from a fresh external candidate checkout with an existing build receipt and a full reviewed ancestor in `$base`. Prepare the external `$workRoot` and an empty external `$receipts` directory. Run the exact `JVM_SELECTOR` with its commit, run ID and plan hash. `SEPARATE_CHECK` identifies suite entry points, benchmark classes and commands whose evidence is managed separately. `NEEDS_REVIEW` identifies unmapped paths.

<details>
<summary><strong>Generate a plan and reconcile the native results</strong></summary>

<!-- chess-pair: example -->
```powershell
$run = [guid]::NewGuid().ToString('N')
$plan = Join-Path $workRoot 'rag-plan.yaml'
$receiptIndex = Join-Path $receipts 'rag-index.yaml'
$guidance = java -cp $releaseJar ro.atf.chess.release.ReleaseRag --plan $checkout $buildReceipt $base $run $plan
if ($LASTEXITCODE) { exit $LASTEXITCODE }
$guidance
$selector = ($guidance | Where-Object { $_.StartsWith('JVM_SELECTOR | ') }).Substring('JVM_SELECTOR | '.Length)
$planSha = (Get-FileHash -LiteralPath $plan -Algorithm SHA256).Hash.ToLowerInvariant()
$commit = (git -C $checkout rev-parse HEAD).Trim()
$proofArgs = @(
    "-Dtest=$selector", '-Dsurefire.failIfNoSpecifiedTests=false',
    "-Dchess.preflight.commit=$commit", "-Dchess.preflight.runId=$run",
    "-Dchess.rag.planSha256=$planSha", "-Dchess.extent=$workRoot/rag-components.html"
)
mvn @mavenRepo -pl atf-tests -am test @proofArgs
if ($LASTEXITCODE) { exit $LASTEXITCODE }
Copy-Item -Path 'atf-tests/target/surefire-reports/TEST-*.xml' -Destination $receipts
java -cp $releaseJar ro.atf.chess.release.ReleaseRag --index $checkout $buildReceipt $plan $receiptIndex
if ($LASTEXITCODE) { exit $LASTEXITCODE }
java -cp $releaseJar ro.atf.chess.release.ReleaseRag --evidence $checkout $buildReceipt $plan $receiptIndex
```

</details>

<!-- chess-pair: translated -->
`--index` reads a schema 2 plan and checks the original Surefire XML alongside the destination index. It requires the complete planned inventory and verifies each XML’s original source, run ID, plan hash, whole selector and successful cases before recording the raw file hashes. Each output file must have a fresh path. Keep the original plan bytes to replay `--evidence`.

- `RECEIPT_MATCHED` records actual matching JVM evidence. Schema 1 manual plans and the path-only command remain supported. For schema 2, both `--index` and `--evidence` recompute the full ordered check list from Git.
- `ADVISORY_ONLY` applies to the whole result. `OTHER_GUIDANCE | NOT_OBSERVED` covers remaining recommendations. `ReleaseGate` owns qualification and publication, including verification of APK bytes and platform evidence.

Pair review guards the marked example byte for byte after line-ending normalization and rejects copied prose in the marked paragraph, even when code spans or wrapping change. Put `<!-- chess-pair: example -->` immediately before a typed fence whose contents must match, or `<!-- chess-pair: translated -->` immediately before a paragraph that must be localized. Review translated meaning separately. [Focused component](../atf-tests/src/test/java/ro/atf/chess/release/PairedMarkdownContentTest.java)

## LangGraph pilot

The optional pilot replays a release review from the committed diff, schema 2 JVM plan, and original Surefire XML. It writes an external checkpoint. Release qualification and publication keep their existing authority.

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":20,"padding":8}}}%%
flowchart LR
    accTitle: Advisory LangGraph review
    accDescr: Java reconstructs the plan and verifies the receipts. LangGraph compares them and saves an advisory checkpoint.
    Inputs["Diff and plan"] -->|reviews| Java["ReleaseRag"]
    XML["Surefire XML"] -->|supplies| Java
    Java -->|returns facts| Graph["LangGraph"]
    Previous["Prior checkpoint"] -->|pins resume| Graph
    Graph -->|writes| Result["Advisory record"]
```

<details>
<summary><strong>Legend — plan, resume and authority</strong></summary>

- Java rebuilds the ordered JVM selection from Git and checks the raw XML against the exact run and plan.
- LangGraph checks the prior identity, compares selections and reconciles observed receipts.
- A resumed run may add missing planned XML. Changed or removed pinned XML is invalid.
- The result lists separate checks and unresolved paths for review. The pilot leaves native probes and release admission to their owners.

</details>

<details>
<summary><strong>References — source and checks</strong></summary>

- [pilot.mjs](langgraph/pilot.mjs)
- [RagEvidenceReview.java](src/main/java/ro/atf/chess/release/RagEvidenceReview.java)
- [RagLangGraphPilotAudit.java](../atf-tests/src/test/java/ro/atf/chess/RagLangGraphPilotAudit.java)

</details>

Run the optional pilot with Node and JDK 21. Copy the [pilot directory](langgraph/) to an external work directory and install its locked dependencies with `npm ci --ignore-scripts`. Use the original build receipt and schema 2 plan prepared above. Set `$pilot` to the external `pilot.mjs` path.

<details>
<summary><strong>Start and resume an advisory checkpoint</strong></summary>

<!-- chess-pair: example -->
```powershell
$initial = Join-Path $workRoot 'pilot-start.json'
$resumed = Join-Path $workRoot 'pilot-resume.json'
node $pilot start $releaseJar $checkout $buildReceipt $base $run $plan $receipts $initial
node $pilot resume $releaseJar $checkout $buildReceipt $base $run $plan $receipts $resumed $initial
```

</details>

| Observation | Result | Exit |
|---|---|---|
| The diff and ordered plan select different classes. | `DIFFERENT` | 2 |
| A receipt is foreign, failed, unexpected or no longer matches an admitted digest. | `RECEIPTS_INVALID` | 2 |
| A path needs review and receipt validation found no invalid result. | `NEEDS_REVIEW` | 2 |
| A planned JVM receipt is still absent. | `PENDING` | 0 |
| Every planned JVM receipt passed and matched. | `RECEIPTS_MATCHED` | 0 |

An invalid input or resume exits with 1. Use a fresh path for each checkpoint. The checkpoint pins commit, review base, run ID and the digests of the build receipt, exact plan and observed XML. Replacing admitted XML requires a new plan and run.

The `RagLangGraphPilotAudit` entry belongs to advisory evidence and runs separately from the default JVM suite. Select it directly and supply the locked external pilot directory in `chess.langgraph.dir`. JUnit skips the audit when the property is absent or empty.

Use a fresh Extent report to retain the original Node assertions and run identity. [Audit source](../atf-tests/src/test/java/ro/atf/chess/RagLangGraphPilotAudit.java)

<details>
<summary><strong>Run the optional LangGraph audit</strong></summary>

<!-- chess-pair: example -->
```powershell
$pilotDir = Split-Path -Parent $pilot
mvn @mavenRepo -pl atf-tests -am test '-Dtest=RagLangGraphPilotAudit' '-Dsurefire.failIfNoSpecifiedTests=false' "-Dchess.langgraph.dir=$pilotDir" "-Dchess.extent=$workRoot/langgraph-audit.html"
```

</details>

For a direct Node run from the external directory, set `CHESS_ASSERTIONS_MODULE` to the [project assertion adapter](../web/tests/support/atf-node.mjs). `RagLangGraphPilotAudit` supplies that path when it imports the original assertions into Extent.
