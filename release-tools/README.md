# Chess release tools

## Shared mechanisms and standalone runtime

The validator uses the qualified Governance Kit and neutral Core binary for secure XML, native report facts and Markdown parsing. Chess retains receipt identities, Extent reconciliation, bilingual ordinal/sample contracts and promotion authority. [Responsibility map](../lib/README.Governance.md)

Maven copies runtime dependencies into `target/lib`; the JAR manifest and PowerShell adapter use that independent classpath. `Get-ChessReleaseClasspath` resolves selected ATF roles from `lib/library-provenance.json` and verifies their bytes before Java starts. Missing, changed or stale sidecars require a rebuild. No consumer test-class fallback is permitted. Android and Web game artifacts do not acquire these dependencies.

`ReleaseModuleLayoutTest` exercises relocated tooling, missing/tampered binary rejection, repair and the original standalone XML preflight. It uses controlled inputs without credentials, signing, upload or product E2E.

## Overview

An independent JVM module for planning, qualifying and delivering Chess releases. It produces `chess-release-tools`; Android and the Web game do not consume this JAR. [Release procedure](../docs/release/README.md)

Promotion enforces required compact UI scopes from the reviewed Git diff, independently of advisory RAG. Qualification and publication require the schema-1 request; raw-only verification cannot promote. [UI admission contract and commands](../docs/testing/ui-promotion.md)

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
flowchart LR
    RAG["Advisory RAG"] -->|selects checks| Gate["Evidence gates"]
    Scripts["Delivery scripts"] -->|invokes| Gate
    Scripts -->|loads existing identity| Signing["Protected signing record"]
    Tests["ATF component suites"] -->|tests compiled artifact| Gate
    Gate -->|validates| Release["Published release and local copy"]
```

<details>
<summary>Legend — authority and ownership</summary>

- RAG cites guidance and selects checks.
- Gates admit verified evidence; scripts perform explicit delivery steps.
- The signing identity is loaded unchanged.
- Test integration supplies original Extent assertions without making the production JAR depend on the game or ATF reporting.

</details>

## Build and commands

`ReleaseRag` writes stdout and stderr as UTF-8 bytes independently of JVM output codepages. Failures return a nonzero exit with the original UTF-8 diagnostic. This CLI contract does not replace global streams or change programmatic retrieval, citation hashes or historical receipts. Consumers must decode UTF-8; native redirection is checked with PowerShell 7.4 or newer.

[RagCliEncodingTest](../atf-tests/src/test/java/ro/atf/chess/RagCliEncodingTest.java) starts real JVMs with Windows-1252 stdout/stderr defaults and UTF-8 input. It checks Unicode paths and headings, exact redirected bytes, citation fingerprints, missing workspaces/anchors and malformed UTF-8 documents. Raw output/error bytes and process exits are embedded in Extent. Set `chess.pwsh` to the PowerShell executable when it is not on PATH.

Process fixtures keep command arguments representable in the Windows native codepage and put Romanian and wider Unicode in UTF-8 documents. This separates output validation from the launcher's earlier argv conversion; arbitrary non-native-codepage command arguments are outside this output contract.

Build in an external worktree under `C:\work\sah`, with its own Maven repository. `package` produces the thin JAR and its runtime libraries in `target/lib`. The manifest names `ReleaseGate` and records those libraries with relative paths.

Use a fresh writable Maven repository per parallel checkout. Maven 3.9+ can read an existing cache as a fallback and keeps writes in the private repository. Use `-o` only with a warm fallback. Omit `-CacheRepository` when starting without a local cache. The root bootstrap still installs the checked-in JARs and POMs from `lib/` into the private repository. An absent checked-in artifact blocks the build even if the fallback has an older copy. Reuse the same arguments for sequential commands in one checkout. [Argument tests](scripts/tests/MavenRepositoryArguments.Tests.ps1)

```powershell
$cache = Join-Path ([Environment]::GetFolderPath('UserProfile')) '.m2/repository'
$mavenRepo = @(./release-tools/scripts/New-ChessMavenArguments.ps1 -WorkRoot $workRoot -CacheRepository $cache)
mvn @mavenRepo -pl release-tools -am package
$version = ([xml](Get-Content -Raw pom.xml)).project.version
$releaseJar = "release-tools/target/chess-release-tools-$version.jar"
java -jar $releaseJar links README.md
java -cp $releaseJar ro.atf.chess.release.ReleaseRag release-tools pom.xml
```

The PowerShell adapters resolve the checkout from layout markers rather than the current directory or a fixed parent count. They can use the compiled module and `target/lib` automatically; an explicit classpath remains supported. Run the ATF components from the root with `-pl atf-tests -am`. [Suite selection](../docs/testing/README.md#jvm-suites)

## Identity and migration

The record moved from the repository root into this module without changing the encrypted key, DPAPI envelope, certificate or relative manifest. Do not create another identity to repair a path. The initializer rejects partial records and a remaining legacy root record before loading credentials; missing published keys still require explicit recovery.

Signing logs and generated certificates use an external `-WorkRoot`; downloads require a fresh external directory. Published APKs and original evidence stay in the [release area](../release/README.md). This source-layout refactoring does not rebuild or requalify the unchanged game APK.

## Hard and feedback planning

Known Hard files cite the [active priority](../docs/feedback/hard.md) and the [component, transfer and paired-Elo protocol](../docs/testing/hard-ab-elo.md) before generic board guidance. Distinct affected inputs share one citation per contract; absent owners or headings fail instead of borrowing another paragraph.

RAG is advisory. Coverage is navigation, not completed qualification or measured Elo. The [documentation lifecycle](../docs/testing/documentation-lifecycle.md) keeps completed receipts out of active feedback; unknown files still require review. HardRagGovernanceTest and FeedbackLifecycleTest exercise these boundaries offline.

## Advisory evidence

`ReleaseRag --evidence` recomputes the guidance from the reviewed Git diff of a clean candidate checkout. It links the exact `build-artifact.json` bytes, the plan and the recorded JVM execution. The ordinary path-only command still works. [Advisory verification tests](../atf-tests/src/test/java/ro/atf/chess/release/RagEvidenceReviewTest.java)

Freeze the plan before execution. Use the SHA-256 of the existing build receipt, the full reviewed ancestor and a new 32-character lowercase hexadecimal run ID. List the fully qualified JUnit classes that RAG selects for that diff. Run the entire list with `-Dtest=<fully qualified classes joined by commas in plan order>`. Surefire must record that exact selector and produce an XML file for each planned class.

```yaml
schema: 1
candidateReceiptSha256: "<SHA-256 of build-artifact.json>"
reviewBase: "<reviewed ancestor commit>"
runId: "<32 lowercase hexadecimal characters>"
checks:
  - ro.atf.chess.DocumentationGovernanceTest
```

Pass the candidate commit and the declared run ID through `chess.preflight.commit` and `chess.preflight.runId` when executing the selected classes. Also pass `-Dchess.rag.planSha256=<SHA-256 of the exact plan file>` so Surefire records the plan in the original XML. Keep the plan and outputs in the external verification workspace.

<!-- chess-pair: translated -->
Place the receipt index beside the matching `TEST-*.xml` files. Record the SHA-256 of the unchanged plan and the full bytes of each raw receipt.

```yaml
schema: 1
planSha256: "<SHA-256 of the exact plan file>"
receipts:
  ro.atf.chess.DocumentationGovernanceTest: "<SHA-256 of its raw Surefire XML>"
```

<!-- chess-pair: example -->
```powershell
java -cp $releaseJar ro.atf.chess.release.ReleaseRag --evidence $checkout $buildReceipt $plan $receiptIndex
```

- `RECEIPT_MATCHED` identifies a planned class whose original bytes, source, execution ID, plan and passing test cases agree. The candidate binding also records the APK identity declared by the build receipt.
- `OTHER_GUIDANCE | NOT_OBSERVED` covers the remaining recommendations, including native runs and commands outside the attached JVM scope.
- `ADVISORY_ONLY` applies to the whole result. `ReleaseGate` owns qualification and publication, including verification of the APK bytes and the required platform evidence.

Pair review guards the marked example byte for byte after line-ending normalization and rejects copied prose in the marked paragraph, even when code spans or wrapping change. Put `<!-- chess-pair: example -->` immediately before a typed fence whose contents must match, or `<!-- chess-pair: translated -->` immediately before a paragraph that must be localized. Review translated meaning separately. [Focused component](../atf-tests/src/test/java/ro/atf/chess/release/PairedMarkdownContentTest.java)
