# Governance Kit

## Scope

Chess consumes the qualified J0 publication `atf.api:atf-governance-kit:1.0.0-g19`.
The library owns reusable mechanisms. Chess owns admitted inputs, module policy and evidence decisions.

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":20,"padding":8}}}%%
flowchart LR
    Sources["Admitted sources"] -->|feeds| Kit["Shared mechanisms"]
    Kit -->|return facts| Policy["Chess policy"]
    Policy -->|records| Evidence["JUnit and Extent"]
```

<details>
<summary><strong>Legend — implementation and policy ownership</strong></summary>

- Source inventory admits exact local inputs; missing required roots fail.
- The library parses input and returns typed facts or diagnostics.
- Chess selects the profile and retains original negative assertions.
- JUnit and Extent record executed checks; library adoption is not game or release qualification.

</details>

<details>
<summary><strong>References — source and checks</strong></summary>

- [library-provenance.json](library-provenance.json)
- [SharedGovernanceAdoptionTest.java](../atf-tests/src/test/java/ro/atf/chess/governance/source/SharedGovernanceAdoptionTest.java)
- [PackageCohesionGovernanceTest.java](../atf-tests/src/test/java/ro/atf/chess/governance/structure/PackageCohesionGovernanceTest.java)

</details>

| Mechanism | Shared API | Local responsibility |
|---|---|---|
| Java inventory and syntax | `SourceInventory`, `JavaSourceContext`, `JavaSourceFacts` | Required modules, forbidden imports and Android API 26 policy. |
| Package cohesion | `PackageCohesionRules` | Eight Java files per package and source set, with matching declarations and directories. |
| Markdown and diagrams | `MarkdownSource`, `MermaidGraph`, `MarkdownChecks`, `LegendBodyRules` | Supported types, LR relationships, localized summaries and strict bullet legends and opt-in visible-run budgets for selected tables. |
| Links and Maven facts | `MarkdownLinkSyntax`, `MarkdownAnchorIndex`, `MavenProject` | Required routes, module graph and restricted source-declaration queries. |
| XML documents and reports | `XmlDocuments`, `NativeXmlReports` | Chess receipt schema, source/run identity and Extent reconciliation. |
| Binary admission | `PublishedLibrary`, `LibraryIdentity` | Exact coordinates, source seal and physical/loaded archive pins. |
| Implementation ownership | `LegacyImplementationRules` | Explicit facade paths and actual delegated targets; no copied common engine. |

[Source policy](../docs/code-quality.md) · [Test owners](../atf-tests/README.md)

## Build and evidence

The [root POM](../pom.xml) centralizes the selected version and installs the delivered standalone JAR/POM. The [manifest](library-provenance.json) carries its source-input seal and 198 executed producer tests. That result does not replace Chess consumer acceptance.

The [test POM](../atf-tests/pom.xml) selects Governance Kit and neutral Core c6 in test scope. The independent [release validator](../release-tools/pom.xml) uses them as runtime tooling dependencies. They do not enter Android or Web game code. Core c4 and the existing Console, Mock, Reporting and Test Kit generations retain their original descriptor and byte identities.

The [PowerShell adapter](../release-tools/scripts/ReleaseWorkspace.ps1) validates selected runtime sidecars against the manifest before launching Java. Missing, changed or stale ATF sidecars fail with a rebuild hint. It does not fall back to consumer test classes.

<details>
<summary><strong>Run the focused shared-library controls</strong></summary>

Use a complete JDK 21, Maven and an owned external temporary directory. Resolve dependencies normally before selecting offline mode.

```powershell
$workRoot = Join-Path (Split-Path (Get-Location).Path -Parent) ('chess-verification-' + (Get-Date -Format yyyyMMdd-HHmmss))
New-Item -ItemType Directory -Path $workRoot | Out-Null
mvn -B -ntp -pl atf-tests -am test '-Dtest=SharedGovernanceAdoptionTest,PackageCohesionGovernanceTest,PlatformLibraryProvenanceTest,SourceBoundaryGovernanceTest,ReleaseModuleLayoutTest,MarkdownDiagramGovernanceTest,DiagramLegendContractTest' '-Dsurefire.failIfNoSpecifiedTests=false' "-DargLine=-Djava.io.tmpdir=$workRoot" "-Dchess.extent=$workRoot/governance-report.html"
```

</details>

`SharedGovernanceAdoptionTest` rejects a shadow namespace and a facade whose required common call was removed, then verifies their repairs. `PlatformLibraryProvenanceTest` binds all seven pairs and the loaded Governance Kit/Core archives. `ReleaseModuleLayoutTest` checks missing/tampered sidecars and the real standalone preflight, without signing or publishing.

## Deliberate local boundaries

<details>
<summary><strong>Existing edition-specific Java</strong></summary>

The adoption preserves four pre-existing localized Java deltas; the new shared adapters are identical in both editions.

- [Documentation roles and localized fixtures](../atf-tests/src/test/java/ro/atf/chess/governance/documentation/DocumentationGovernanceTest.java).
- [Release documentation fixtures](../atf-tests/src/test/java/ro/atf/chess/release/policy/ReleaseGovernanceTest.java).
- [Localized approval fixtures](../atf-tests/src/test/java/ro/atf/chess/release/changes/TestChangePolicyTest.java).
- [Translated RAG guidance](../release-tools/src/main/java/ro/atf/chess/release/rag/RagEditionText.java).

</details>

Chess retains its schema-1 Node assertion decoder: run IDs, row indices and escaping belong to its own assertion protocol. Release promotion, APK identity, bilingual ordinal/sample contracts and Extent reconciliation are local authority. Their consumers use common input parsing; those policy decisions are not delegated.

The Android API probe retains its AST visitor because the accepted API set is Chess-specific. Its compiler and source snapshots are common. The Web replay compiler creates a real artifact; it is not a duplicate source-analysis engine.

No new E2E scenario, Atlas generation, emulator or product algorithm is introduced by this adoption. [Acceptance strategy](../docs/testing/README.md)

