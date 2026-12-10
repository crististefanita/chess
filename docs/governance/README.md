# Documentation governance

## Overview

Use this guide to place, format and review Chess documentation. The lifecycle guide owns feedback, historical evidence and advisory RAG. [Documentation index](../README.md) · [Documentation lifecycle](../testing/documentation-lifecycle.md)

## Maintenance Rules

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":20,"padding":8}}}%%
flowchart LR
    accTitle: Where a documentation change belongs
    accDescr: A change is documented by its owner. Both editions link to that guide.
    Change["Source change"] -->|updates| Owner["Owner guide"]
    Index["Area index"] -->|routes to| Owner
    Owner -->|has editions| Pair["EN and RO"]
```

<details>
<summary><strong>Legend — place the change</strong></summary>

- The owner guide states responsibility, inputs, outcome and limits.
- The index provides a direct route. Keep an existing anchor as a route when moving a cited procedure.
- Visible labels and prose follow the bilingual contract.

</details>

<details>
<summary><strong>References — routing and editions</strong></summary>

- [DocumentationRoutingTest](../../atf-tests/src/test/java/ro/atf/chess/governance/documentation/DocumentationRoutingTest.java)
- [Bilingual documentation](../release/README.md#bilingual-documentation)

</details>

- **Project README.** Keep purpose, the APK and browser links under `Game`, an `At a glance` overview, collapsed technology and owner/build maps, edition notes and routes to testing, releases and feedback. Link technology claims to actual declarations. Distinguish runtime from verification and reactor modules from source areas.
- **Module README.** Give each Maven or Gradle module and each maintained source area a local, case-sensitive `README.md`. Describe ownership, the build or source entry point and the behavior checks. Link directly from the owner map.
- **Testing and feedback.** Put level selection and acceptance boundaries in the strategy. Keep commands, prerequisites and expected evidence with their owner. Record each open finding with priority, owner, evidence and closure criteria, then move the confirmed rule to its guide and remove the closed item. [Testing strategy](../testing/README.md)
- **Groups and links.** Each group in `docs/` has an index and at most eight immediate navigation entries. Count the Markdown files, including the index, and child groups that contain guides. Use relative targets, validate anchors after moves and use parameters for local paths.
- **Identity and evidence.** Use `chess` for current routes and Chess Lab for the app. Preserve signing and protocol identifiers and original receipts. Stage builds and measurements in an external work directory in a dedicated study directory and retain promoted evidence with its edition. Pin historical links to the commit that contains the evidence.

**Format for scanning**

- Use one title, semantic Markdown and typed fences. Use ordered steps for procedures and compact tables for comparisons. On selected tables, the shared check measures visible unbroken text runs. Check column widths in the rendered page.
- Keep visible paragraphs in the strategy, governance and AI quality guides to three sentences. Follow at most two consecutive multi-sentence paragraphs with a list, table or diagram. Fold secondary rationale and long commands.
- Use `flowchart LR` for flow, `sequenceDiagram` for message order, `stateDiagram-v2` for transitions and `classDiagram` for types. Include executable content. Flow labels occupy one line, with up to 18 characters per project README node and 24 elsewhere. Quote explicit node labels and use 2–16 characters per relationship.
- Follow each diagram with a closed legend containing short bullets, then a separate closed **References** section linking to project sources. [AI quality](../board/ai-quality.md) · [Visual contract](../../atf-tests/src/test/java/ro/atf/chess/governance/documentation/diagram/MarkdownVisualContract.java)

## Documentation Checks

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":20,"padding":8}}}%%
flowchart LR
    accTitle: Evidence and review for a documentation change
    accDescr: The check yields an Extent report. Human review checks meaning and rendering before the bilingual pair is ready.
    Change["Reviewed diff"] -->|selects| Check["Focused tests"]
    Check -->|records| Data["Extent"]
    Change -->|needs| Review["Human review"]
    Data -->|supports| Pair["EN/RO pair"]
    Review -->|checks| Pair
```

<details>
<summary><strong>Legend — automated evidence and review</strong></summary>

- Tests check rules they can observe, including format, links, diagrams, documented owners and selectors.
- Reviewers compare claims with source and build declarations. They check meaning, translation, upstream links, rendering and command results.
- Extent records the check. The committed EN/RO pair verifies both editions. Historical evidence retains its original identity.

</details>

<details>
<summary><strong>References — checks and qualification</strong></summary>

- [ChessGovernanceSuite](../../atf-tests/src/test/java/ro/atf/chess/suites/ChessGovernanceSuite.java)
- [DocumentationGovernanceTest](../../atf-tests/src/test/java/ro/atf/chess/governance/documentation/DocumentationGovernanceTest.java)
- [Qualification](../release/README.md#qualification-and-publication)

</details>

| Check area | Executable source |
|---|---|
| Prose, links and groups | [DocumentationGovernanceTest](../../atf-tests/src/test/java/ro/atf/chess/governance/documentation/DocumentationGovernanceTest.java) |
| Diagram and legend | [DiagramLegendContractTest](../../atf-tests/src/test/java/ro/atf/chess/governance/documentation/diagram/DiagramLegendContractTest.java) · [Focused suite](../../atf-tests/src/test/java/ro/atf/chess/suites/ChessDiagramGovernanceSuite.java) |
| Selected tables | [HardDocumentationTest](../../atf-tests/src/test/java/ro/atf/chess/governance/ai/HardDocumentationTest.java) |
| README and build ownership | [ModuleReadmeGovernanceTest](../../atf-tests/src/test/java/ro/atf/chess/governance/documentation/ModuleReadmeGovernanceTest.java) · [ReadmeStackGovernanceTest](../../atf-tests/src/test/java/ro/atf/chess/governance/documentation/ReadmeStackGovernanceTest.java) |
| Documented game flows | [GameFlowDocumentationGovernanceTest](../../atf-tests/src/test/java/ro/atf/chess/governance/documentation/GameFlowDocumentationGovernanceTest.java) · [Executable matrix](../../atf-tests/test-matrix.md) |

Use JDK 21 from the checkout root and set `$workRoot` to an existing external directory. The diagram suite is a focused subset. Use `ChessGovernanceSuite` for the full component governance checks.

With `-o`, use a cache that already contains the required artifacts and plugins.

<details>
<summary><strong>Run diagram governance with Extent</strong></summary>

```powershell
$cache = Join-Path ([Environment]::GetFolderPath('UserProfile')) '.m2/repository'
$mavenRepo = @(./release-tools/scripts/New-ChessMavenArguments.ps1 -WorkRoot $workRoot -CacheRepository $cache)
mvn @mavenRepo -pl atf-tests -am test '-Dtest=ChessDiagramGovernanceSuite' '-Dsurefire.failIfNoSpecifiedTests=false' "-Dchess.extent=$workRoot/diagram-governance.html"
```

</details>

- Use [ProjectDocumentationIdentityTest](../../atf-tests/src/test/java/ro/atf/chess/governance/documentation/navigation/ProjectDocumentationIdentityTest.java) for current routes and historical Git targets, and [AiDocumentationBudgetTest](../../atf-tests/src/test/java/ro/atf/chess/governance/source/AiDocumentationBudgetTest.java) for claim-to-YAML budget checks.
- Review the [committed EN/RO pair](../release/README.md#bilingual-documentation) before publishing. Record protected test changes in the [local test change register](ATF_Test_Changes_Baseline.md).

## Self-contained project documentation

Keep Chess behavior, commands, selectors and evidence routes in Chess. Use ATF J0 for the contracts and provenance of shared ATF libraries, and upstream references for the dependencies or specifications they own. [DocumentationAutonomyTest](../../atf-tests/src/test/java/ro/atf/chess/governance/documentation/DocumentationAutonomyTest.java)

### ATF practices and Chess checks

- J0 owns the shared documentation and test-level practices in `README_Atf_DocumentationBestPractices.md` and `ATF_TestingStrategy.md`. J1 provides an example of their adoption by a consumer project.
- Chess checks the selected JAR/POM pair, calls to shared mechanisms and its own assertions. Compare each product claim with the source and the evidence at the level that observes the behavior. [Governance Kit](../../lib/README.Governance.md) · [Chess testing strategy](../testing/README.md)
