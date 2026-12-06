# Documentation governance

## Overview

This guide owns the writing, navigation and review rules. The [documentation index](../README.md) locates the domain; the [lifecycle contract](../testing/documentation-lifecycle.md) governs feedback, original evidence and advisory RAG authority.

## Maintenance Rules

- **Main README.** Purpose, APK and browser links under Game, an **At a glance**
  orientation, a collapsed technology stack and owner/build map, separate edition
  notes, and routes to testing, releases and feedback. Link technologies to their
  actual POM, Gradle or compiler declarations; distinguish source areas from
  reactor modules and runtime dependencies from verification tools.
- **Module README.** Each declared Maven or Gradle module and each maintained source area has a local `README.md`. Describe ownership, build or source entry points and the checks that establish behavior. Put its direct link in the owner map.
- **Area guide.** Ownership, inputs, outcomes, and boundaries. Put commands next to
  their prerequisites and identify the evidence that confirms the result.
- **Test strategy.** Keep level selection, acceptance boundaries and links in the [strategy](../testing/README.md). Place executable procedures beside the owning system and its evidence. Keep an existing section anchor as a route when moving a referenced procedure.
- **Format.** One title, semantic Markdown, and language tags on fenced blocks.
  Use tables for comparisons and numbered steps for procedures.
  Use `flowchart LR`, `sequenceDiagram`, `stateDiagram-v2` or `classDiagram`, with executable content after the type. Label flow relationships with concise verbs.
- **Documentation groups.** Each group under `docs/` has a `README.md` and at most eight immediate entries: its index, Markdown guides and child groups containing guides. Organize by responsibility and update links after a move. Build outputs and release dossiers live outside this tree.
- **Visible prose.** In the strategy, governance and [AI quality](../board/ai-quality.md) guides, use at most three sentences per visible paragraph. Follow at most two consecutive paragraphs of two or more sentences with a list, table or diagram. Put secondary rationale and long examples in a closed disclosure.
- **Identity.** Use `chess` for current repository and checkout routes, and Chess Lab for the app. Preserve opaque signing/protocol identifiers and immutable historical receipts. Pin historical evidence to the commit that actually contains it; a build tag may predate the later report.
- **Language.** Review prose and visible labels in both branches against the
  [bilingual documentation contract](../release/README.md#bilingual-documentation).
- **Links.** Use relative paths and existing anchors. Verify the destination after
  moving a document. Use parameters for local paths in examples.
- **Feedback.** State the observation, priority, owner, evidence, and closure criteria.
  Move each confirmed rule into its guide and remove the closed item.
- **Evidence.** Build and measure in an owned external directory under `C:\work\sah`; TMP in older commands means disposable staging, not a required Windows directory. Promoted evidence stays in the identified release dossier.
- **Legends and references.** Explain owners, relationships and evidence limits in short top-level bullets. Keep the legend, source links and commands in separate disclosures.
- Keep the smallest useful recipe visible. Collapse longer command blocks with a task-specific label and leave prerequisites and expected evidence near the recipe.
- Use a horizontal flowchart for ownership or evidence flow. Keep a state or sequence diagram where transitions or message order are the subject.

The automated checks below protect parts of this contract. Review the diagram's claims, source references and rendering in both editions.

- **Flowchart labels.** Use at most 18 characters per node in the project README and 24 elsewhere. Use 2–16 characters for relationships. Quote explicit square or diamond labels and keep labels on one line.
- **Source references.** Place a separate closed **References** disclosure immediately after each legend. Link to existing files inside the checkout, such as code, test sources, declarations or owner guides.

## Documentation Checks

Run from the TMP copy with JDK 21. If you use `-o`, the selected Maven repository
must already contain the dependencies and plugins.

<details>
<summary><strong>Run the governance suite</strong></summary>

```powershell
mvn -pl atf-tests -am test '-Dtest=ChessGovernanceSuite' '-Dsurefire.failIfNoSpecifiedTests=false' '-Dchess.extent=target/doc-governance.html'
```

</details>

`ChessGovernanceSuite` includes `SourceBoundaryGovernanceTest` for production
import boundaries, plus `DocumentationGovernanceTest`,
`DocumentationPairGovernanceTest`, `MarkdownDiagramGovernanceTest`,
`SuiteGovernanceTest`, `ExtentGovernanceTest`, and release governance. Together
they check README routing, local navigation, bilingual structure, Markdown,
report auditing, and publication rules.

| Question | Executable check | Review |
|---|---|---|
| Can readers scan the page? | [Prose check] and [diagram checks] | Read at desktop and narrow widths. Each diagram answers one question. |
| Are the columns readable? | Shared visible-run check on selected tables. | Use short headings and link labels. Put long selectors beside the commands and review the table at narrow and wide widths. |
| Is the check at the right level? | [Game flow checks] | Choose the smallest fixture and identify the observation that needs Android or Web. |
| Can someone audit the result? | Link, edition index and EN/RO parity checks | Use the original execution report and keep the generic strategy stable. |

[Prose check]: ../../atf-tests/src/test/java/ro/atf/chess/DocumentationGovernanceTest.java
[diagram checks]: ../../atf-tests/src/test/java/ro/atf/chess/governance/documentation/MarkdownDiagramGovernanceTest.java
[Game flow checks]: ../../atf-tests/src/test/java/ro/atf/chess/GameFlowDocumentationGovernanceTest.java

During review, compare claims against sources and build declarations.
Check information ownership, example fidelity, rendering, and command results.
[Qualification](../release/README.md#qualification-and-publication)

<details>
<summary><strong>What the documentation guards prove</strong></summary>

- `ProjectDocumentationIdentityTest` rejects former project labels in current prose, routes and anchors, and locally resolves pinned Chess evidence in the named Git objects. Keep the referenced tags/commits available; an exported tree alone cannot prove historical provenance.
- `AiDocumentationBudgetTest` compares the hint overview and ordinary-budget table with the YAML ordinary and proof-reserve limits.
- [ModuleReadmeGovernanceTest](../../atf-tests/src/test/java/ro/atf/chess/ModuleReadmeGovernanceTest.java) derives the Maven reactor and literal Gradle module paths, then adds the maintained Android, Chess Core and Web areas. It checks case-sensitive names, owner introductions and local links.
- [ReadmeStackGovernanceTest](../../atf-tests/src/test/java/ro/atf/chess/ReadmeStackGovernanceTest.java) compares the collapsed technology and owner maps with live Java/Android targets, reactor modules, test scopes and automation owners; negative cases reject stale declarations and invented module ownership.
- Opaque signing/protocol identifiers and immutable release receipts retain their original names.
- Prose meaning, translation fidelity and foreign external links still need review; these guards do not certify them.

</details>

[Documentation lifecycle](../testing/documentation-lifecycle.md) governs feedback cleanup, historical paths and the separate authority of source, tests, RAG and execution evidence.

[DiagramLegendContractTest](../../atf-tests/src/test/java/ro/atf/chess/governance/documentation/DiagramLegendContractTest.java) preserves localized bullet legends, source-line diagnostics, matching fences and read-only inspection. Negative cases cover empty, expanded, nested and unclosed legends, prose, tables and code. `DocumentationGovernanceTest` applies the same contract to authored guides; it does not inspect immutable historical release receipts.

[Group organization control](../../atf-tests/src/test/java/ro/atf/chess/DocumentationGovernanceTest.java) checks all authored `docs/` groups. Its negative case rejects the ninth entry and a subgroup without an index.

- [Executable matrix](../../atf-tests/test-matrix.md) maps modules to their real executors. TestMatrixGovernanceTest verifies the owner list, level, selector and direct owner link. It discovers opt-in tests without opening Android or a browser.

[Local test change register](ATF_Test_Changes_Baseline.md).

## Self-contained project documentation

Keep Chess behavior, commands, test selectors and evidence routes in Chess guides. Within the ATF workspace, use ATF J0 as the external reference for shared library contracts, coordinates and provenance. Cite upstream technical documentation when it owns a dependency or specification.

The governance suite checks active Markdown references for links to other project repositories under the same owner. [Documentation autonomy test](../../atf-tests/src/test/java/ro/atf/chess/DocumentationAutonomyTest.java)
