# Chess release tools

## Overview

The standalone JVM module builds `chess-release-tools`. Use RAG to select checks, LangGraph to resume an advisory review and `ReleaseGate` to qualify or deliver an edition. [Release procedure](../docs/release/README.md)

## Shared mechanisms and standalone runtime

- The pinned Governance Kit and ATF Core provide Markdown and secure XML processing. Chess owns release identities, Extent reconciliation, bilingual checks and admission. [Responsibility map](../lib/README.Governance.md)
- Maven places runtime libraries in `target/lib`. The JAR manifest and `Get-ChessReleaseClasspath` use that layout. The adapter verifies dependencies against `lib/library-provenance.json` before launch. Rebuild if a runtime file is absent, altered or stale.
- `atf-tests` consumes the compiled JAR through Maven and publishes Extent from its suites. Android and Web have separate runtimes. `ReleaseModuleLayoutTest` covers relocation, tampered dependencies and XML preflight. [Module component](../atf-tests/src/test/java/ro/atf/chess/release/policy/ReleaseModuleLayoutTest.java)

## Responsibilities

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":20,"padding":8}}}%%
flowchart LR
    accTitle: Release tools and their outputs
    accDescr: RAG produces an advisory plan. ReleaseGate validates promotion evidence. Delivery scripts perform the authorized steps.
    RAG["ReleaseRag"] -->|selects| Plan["Advisory plan"]
    Proof["Promotion request"] -->|submits| Gate["ReleaseGate"]
    Gate -->|validates| Delivery["Release or local copy"]
```

<details>
<summary><strong>Legend — release authority</strong></summary>

- The plan selects JVM checks and points to evidence owned by other checks.
- Qualification and publication require the schema 1 promotion request. The gate derives compact UI scopes from the reviewed diff.
- PowerShell scripts handle signing, authenticated download and local synchronization.

</details>

<details>
<summary><strong>References — source and checks</strong></summary>

- [ReleaseRag.java](src/main/java/ro/atf/chess/release/rag/ReleaseRag.java) · [ReleaseGate.java](src/main/java/ro/atf/chess/release/ReleaseGate.java) · [UI admission](../docs/testing/android/ui-promotion.md)

</details>

## Build and commands

Build from the checkout root in an external worktree. Set `$workRoot` to an existing external directory and use a writable Maven repository per checkout. Maven 3.9+ can read a warm fallback cache. Use `-o` only with that cache, or omit `-CacheRepository` when no cache is available. The bootstrap installs the pinned binaries and POMs from `lib/`. [Maven argument tests](scripts/tests/MavenRepositoryArguments.Tests.ps1)

<details>
<summary><strong>Build and inspect the standalone CLI</strong></summary>

```powershell
$cache = Join-Path ([Environment]::GetFolderPath('UserProfile')) '.m2/repository'
$mavenRepo = @(./release-tools/scripts/New-ChessMavenArguments.ps1 -WorkRoot $workRoot -CacheRepository $cache)
mvn @mavenRepo -pl release-tools -am package
if ($LASTEXITCODE) { exit $LASTEXITCODE }
$version = ([xml](Get-Content -Raw pom.xml)).project.version
$releaseJar = "release-tools/target/chess-release-tools-$version.jar"
java -jar $releaseJar links README.md
if ($LASTEXITCODE) { exit $LASTEXITCODE }
java -cp $releaseJar ro.atf.chess.release.rag.ReleaseRag . release-tools/pom.xml
```

</details>

`ReleaseRag` writes stdout and stderr as UTF-8. Failures return a nonzero exit with the original diagnostic. The output contract begins after Windows passes the command arguments to Java. `RagCliEncodingTest` checks exact redirected bytes using PowerShell 7.4+ and embeds the diagnostic in Extent. Set `chess.pwsh` if needed. [RagCliEncodingTest](../atf-tests/src/test/java/ro/atf/chess/release/rag/RagCliEncodingTest.java)

## Identity and migration

The protected identity lives in the module. The initializer rejects partial records and a legacy root record. Recover the existing key when it is missing. Signing reports and generated certificates use an external `-WorkRoot`. Authenticated downloads use a fresh external directory. [Signing record](.atf-signing/README.md) · [Published editions](../artifacts/releases/README.md)

## Hard and feedback planning

Hard routes cite the active priority and paired Elo protocol before general board guidance. An unresolved path yields `NEEDS_REVIEW`. A missing owner or heading in a known route fails. `HardRagGovernanceTest` and `FeedbackLifecycleTest` verify the rules. [Hard feedback](../docs/feedback/hard.md) · [Hard comparison protocol](../docs/testing/hard-ab-elo.md) · [Documentation lifecycle](../docs/testing/documentation-lifecycle.md)

## RAG in Actions

**Chess RAG review** runs for pull requests and pushes to either edition. **Run workflow** also accepts a full ancestor SHA for a wider review. The job summary shows the result for the exact revision.

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":20,"padding":8}}}%%
flowchart LR
    accTitle: From the Git diff to the RAG review artifact
    accDescr: Actions plans the checks from the diff, runs eligible JVM classes and uses LangGraph to verify original receipts and list gaps.
    Diff["Git diff"] -->|plan| Tests["Selected JVM checks"]
    Tests -->|Surefire XML| Graph["LangGraph"]
    Graph -->|retain| Evidence["Review artifact"]
```

<details>
<summary><strong>Legend — read the Actions result</strong></summary>

- **Plan.** A pull request uses its merge revision and base. A push compares against its previous revision. A manual run without a base uses the first parent.
- **Evidence.** LangGraph starts before the tests and resumes against the exact plan and original Surefire XML. The artifact includes citations, plan, logs and both checkpoints.
- **Result.** `RECEIPTS_MATCHED` confirms all selected JVM classes. `NO_JVM_CHECKS` means the diff selected none. `NEEDS_REVIEW` keeps unmapped paths visible. A failed test or invalid or missing planned evidence fails the job.
- **Reuse pilot.** With `shared_governance` selected at dispatch, the same native documentation report supplies the RAG review and the governance run. The supplemental suite executes the remaining governance inventory. When selected, the original `DocumentationGovernanceTest` report is read again against its commit, full selector, run identity and pinned bytes. See `governance-reuse.yaml` in the artifact. The full governance suite continues to verify its own selection.
- **Release.** The source review lists platform checks and other separately executed checks. An edition still follows the release qualification flow.

</details>

<details>
<summary><strong>References — workflow and verifier</strong></summary>

- [Actions workflow](../.github/workflows/chess-rag.yml) · [Runner](scripts/Invoke-ChessRagCi.ps1) · [Source plan verifier](src/main/java/ro/atf/chess/release/rag/RagCiReview.java)
- [Release qualification](../docs/release/README.md#qualification-and-publication)

</details>

## Advisory evidence

Use an existing build receipt, the full reviewed ancestor in `$base` and a clean candidate checkout in `$checkout`. Run the example from that checkout root with a fresh external `$workRoot` and an empty external `$receipts` directory.

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":20,"padding":8}}}%%
flowchart LR
    accTitle: Exact JVM plan and evidence
    accDescr: The reviewed diff and build receipt identify the ordered plan. The exact selector produces Surefire XML which is indexed and checked again.
    Source["Diff and build receipt"] -->|plan| Plan["Ordered JVM plan"]
    Plan -->|run selector| XML["Original Surefire XML"]
    XML -->|index| Index["Receipt digests"]
    Index -->|evidence| Facts["Verified JVM evidence"]
```

<details>
<summary><strong>Legend — plan and receipts</strong></summary>

- `--plan` resolves tracked test owners in catalog order. The same candidate, base and run ID yield identical schema 2 plan bytes.
- `JVM_SELECTOR` lists direct JVM classes. `SEPARATE_CHECK` identifies suites, benchmarks or commands with separate evidence. `NEEDS_REVIEW` identifies unmapped paths. A diff with no direct JVM classes keeps path guidance and cannot produce a plan.
- `--index` requires all planned XML and rejects extra reports. `--evidence` verifies the original bytes again using the index. Both recalculate the ordered selectors from Git for schema 2.

</details>

<details>
<summary><strong>References — source and checks</strong></summary>

- [RagEvidenceReview.java](src/main/java/ro/atf/chess/release/rag/RagEvidenceReview.java) · [RagPlanPreparationTest](../atf-tests/src/test/java/ro/atf/chess/release/rag/RagPlanPreparationTest.java)

</details>

<details>
<summary><strong>Generate a plan and reconcile the native results</strong></summary>

<!-- chess-pair: example -->
```powershell
$run = [guid]::NewGuid().ToString('N')
$plan = Join-Path $workRoot 'rag-plan.yaml'
$receiptIndex = Join-Path $receipts 'rag-index.yaml'
$guidance = java -cp $releaseJar ro.atf.chess.release.rag.ReleaseRag --plan $checkout $buildReceipt $base $run $plan
if ($LASTEXITCODE) { exit $LASTEXITCODE }
$guidance
$selectorLine = $guidance | Where-Object { $_.StartsWith('JVM_SELECTOR | ') } | Select-Object -First 1
if ($null -eq $selectorLine) { throw 'Missing JVM_SELECTOR' }
$selector = $selectorLine.Substring('JVM_SELECTOR | '.Length)
if ([string]::IsNullOrWhiteSpace($selector)) { throw 'Empty JVM_SELECTOR' }
$planSha = (Get-FileHash -LiteralPath $plan -Algorithm SHA256).Hash.ToLowerInvariant()
$commit = (git -C $checkout rev-parse HEAD).Trim()
if ($LASTEXITCODE) { exit $LASTEXITCODE }
$probeTemp = Join-Path $workRoot 'jvm-probes'
New-Item -ItemType Directory -Force -Path $probeTemp | Out-Null
$forkTemp = '-DargLine=-Djava.io.tmpdir="{0}"' -f $probeTemp
$proofArgs = @(
    $forkTemp,
    "-Dtest=$selector", '-Dsurefire.failIfNoSpecifiedTests=false',
    "-Dchess.preflight.commit=$commit", "-Dchess.preflight.runId=$run",
    "-Dchess.rag.planSha256=$planSha", "-Dchess.extent=$workRoot/rag-components.html"
)
mvn @mavenRepo -pl atf-tests -am test @proofArgs
if ($LASTEXITCODE) { exit $LASTEXITCODE }
foreach ($suite in $selector.Split(',')) {
    $xml = Join-Path $checkout "atf-tests/target/surefire-reports/TEST-$suite.xml"
    Copy-Item -LiteralPath $xml -Destination $receipts -ErrorAction Stop
}
java -cp $releaseJar ro.atf.chess.release.rag.ReleaseRag --index $checkout $buildReceipt $plan $receiptIndex
if ($LASTEXITCODE) { exit $LASTEXITCODE }
java -cp $releaseJar ro.atf.chess.release.rag.ReleaseRag --evidence $checkout $buildReceipt $plan $receiptIndex
```

</details>

<!-- chess-pair: translated -->
`RECEIPT_MATCHED` reports verified JVM evidence. `OTHER_GUIDANCE | NOT_OBSERVED` leaves other guidance open. Use a fresh path for each output. Preserve the plan, index and original XML together. The path-only command and manual schema 1 review remain available. ReleaseGate owns APK and platform admission.

Marked examples are compared after line-ending normalization. Marked translated prose is checked for copy-through. Review the meaning of EN and RO during pair review. [PairedMarkdownContentTest](../atf-tests/src/test/java/ro/atf/chess/release/documentation/PairedMarkdownContentTest.java)

## LangGraph pilot

The optional pilot reads Java’s `--pilot` snapshot, runs the three graph nodes and writes an external advisory checkpoint.

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":20,"padding":8}}}%%
flowchart LR
    accTitle: LangGraph review and resume
    accDescr: The graph checks the resume identity, compares the ordered selectors and reconciles the observed receipts.
    Resume["Run identity"] -->|pins| Order["Selector order"]
    Order -->|checks| Receipts["Surefire XML"]
```

<details>
<summary><strong>Legend — resume and receipts</strong></summary>

- `verifyResume` checks commit, review base, run ID and the digests of the build receipt and exact plan.
- `compareSelection` compares the two ordered lists. `reconcileReceipts` records `MISSING`, `OBSERVED`, `REVALIDATED` or `INVALID`.
- A resumed run can fill missing receipts. Changed or removed pinned XML is invalid. To replace it, start a new plan and run.

</details>

<details>
<summary><strong>References — source and checks</strong></summary>

- [pilot.mjs](langgraph/pilot.mjs) · [RagEvidenceReview.java](src/main/java/ro/atf/chess/release/rag/RagEvidenceReview.java)

</details>

Use Node and JDK 21. Copy the [pilot directory](langgraph/) outside the checkout, install its locked dependencies with `npm ci --ignore-scripts` and set `$pilot` to the copied `pilot.mjs`. Use the same build receipt and schema 2 plan for both commands, with a fresh file for each checkpoint.

<details>
<summary><strong>Start and resume an advisory checkpoint</strong></summary>

<!-- chess-pair: example -->
```powershell
$initial = Join-Path $workRoot 'pilot-start.json'
$resumed = Join-Path $workRoot 'pilot-resume.json'
node $pilot start $releaseJar $checkout $buildReceipt $base $run $plan $receipts $initial
if ($LASTEXITCODE) { exit $LASTEXITCODE }
node $pilot resume $releaseJar $checkout $buildReceipt $base $run $plan $receipts $resumed $initial
```

</details>

| Condition | Result | Exit |
|---|---|---|
| Selection differs | `DIFFERENT` | 2 |
| Unexpected or invalid XML | `RECEIPTS_INVALID` | 2 |
| Path needs review | `NEEDS_REVIEW` | 2 |
| Planned XML missing | `PENDING` | 0 |
| Planned XML verified | `RECEIPTS_MATCHED` | 0 |

The table shows decision order. An invalid invocation or rejected resume exits with 1. Read the checkpoint status even when exit is 0. Every checkpoint is `ADVISORY_ONLY`.

Run the optional audit with the external pilot directory in `chess.langgraph.dir`. It compares staged runtime files to the candidate and imports the original Node assertions into a fresh Extent report. The property is required to enable the audit. [RagLangGraphPilotAudit.java](../atf-tests/src/test/java/ro/atf/chess/release/rag/RagLangGraphPilotAudit.java)

<details>
<summary><strong>Run the optional LangGraph audit</strong></summary>

<!-- chess-pair: example -->
```powershell
$pilotDir = Split-Path -Parent $pilot
mvn @mavenRepo -pl atf-tests -am test '-Dtest=RagLangGraphPilotAudit' '-Dsurefire.failIfNoSpecifiedTests=false' "-Dchess.langgraph.dir=$pilotDir" "-Dchess.extent=$workRoot/langgraph-audit.html"
```

</details>

For direct Node tests set `CHESS_ASSERTIONS_MODULE` to the [project assertion adapter](../web/tests/support/atf-node.mjs). The JVM audit supplies this path itself.
