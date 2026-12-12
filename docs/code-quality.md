# Code quality contract

## Overview

Use this guide to decide where a change belongs and which check confirms it. Find the owning module in the [architecture atlas](architecture.md), then pick the smallest observable check in the [testing strategy](testing/README.md#choosing-the-test-level).

## Ownership and dependency direction

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":20,"padding":8}}}%%
flowchart LR
    accTitle: Android and Web reuse the chess rules
    accDescr: The Android and Web adapters both depend on chess-core for the shared rules and game state.
    Android["Android"] -->|uses rules| Core["chess-core"]
    Web["Web"] -->|uses rules| Core
```

<details>
<summary><strong>Legend — who owns each part</strong></summary>

- `chess-core` owns the rules, game state, and shared decisions consumed by both clients.
- Android owns views, preferences, lifecycle, and accessibility. Web owns browser presentation, storage, and worker messaging.
- `release-tools` checks release evidence and provides advisory routes. `atf-tests` owns the component and governance proofs.

</details>

<details>
<summary><strong>References — architecture and source checks</strong></summary>

- [Architecture atlas](architecture.md)
- [SourceBoundaryGovernanceTest](../atf-tests/src/test/java/ro/atf/chess/governance/source/SourceBoundaryGovernanceTest.java)

</details>

## Change review

1. **Place the rule.** Put shared chess decisions in the core. Keep rendering, platform storage, and lifecycle effects in their adapters.
2. **Give the transition one owner.** Use explicit outcomes at the boundary. Missing, stale, or incomplete evidence must remain distinguishable from success.
3. **Group by responsibility.** Extract a shared policy when clients can use it without importing platform APIs. Split an over-budget package along a responsibility the code already has.
4. **Choose the closest proof.** Start with a component check. Add Android or browser sanity when the behavior depends on an installed or served application. [Test-level selection](testing/README.md#choosing-the-test-level)

## Executable governance

| What we check | Executable control |
|---|---|
| Java production imports | [SourceBoundaryGovernanceTest](../atf-tests/src/test/java/ro/atf/chess/governance/source/SourceBoundaryGovernanceTest.java) |
| Java package size and directory | [Package cohesion](#package-cohesion) |
| Calls delegated to J0 | [SharedGovernanceAdoptionTest](../atf-tests/src/test/java/ro/atf/chess/governance/source/SharedGovernanceAdoptionTest.java) |
| Build declarations, Markdown, diagrams and editions | [DocumentationGovernanceTest](../atf-tests/src/test/java/ro/atf/chess/governance/documentation/DocumentationGovernanceTest.java) · [Documentation checks](governance/README.md#documentation-checks) |
| JVM suite ownership and Extent evidence | [SuiteGovernanceTest](../atf-tests/src/test/java/ro/atf/chess/governance/suites/SuiteGovernanceTest.java) · [ExtentGovernanceTest](../atf-tests/src/test/java/ro/atf/chess/governance/audit/ExtentGovernanceTest.java) |
| Active feedback and RAG routing | [Documentation lifecycle](testing/documentation-lifecycle.md) |

Use `ChessGovernanceSuite` for the full check. The [JVM suite commands](../atf-tests/test-matrix.md#jvm-suites) show how to run it and keep the report in a dedicated work directory.

<details>
<summary><strong>What the source checks observe</strong></summary>

- The import check parses Java imports in the required production roots. It rejects missing or empty roots and recognizes Unicode-escaped imports. Release tooling may use the common governance namespace.
- The [J0 Governance Kit](../lib/README.Governance.md) supplies reusable Java, Markdown and XML checks. Chess selects the inputs and decides which evidence qualifies.
- The bilingual check compares structure and links. Reviewers verify meaning and rendering in each edition and use the platform acceptance checks for installed or served behavior.

</details>

### Package cohesion

Chess allows up to eight Java files per package and source set in the governed roots. The directory must match the package declaration.

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":20,"padding":8}}}%%
flowchart LR
    accTitle: Package size and directory check
    accDescr: The check compares Java declarations with directories and applies the shared eight-file limit.
    Sources["Java"] -->|feeds| Rule["J0 rule"]
    Rule -->|reports| Report["Report"]
```

<details>
<summary><strong>Legend — how to read the package report</strong></summary>

- A package is counted independently in each governed source set.
- The inventory gives counts by package. An over-limit finding names the affected files.
- A declaration in the wrong directory fails separately. Fix the responsibility and its directory together.

</details>

<details>
<summary><strong>References — governed roots and evidence</strong></summary>

- [PackageCohesionGovernanceTest](../atf-tests/src/test/java/ro/atf/chess/governance/structure/PackageCohesionGovernanceTest.java)
- [Package cohesion evidence](../artifacts/governance/package-cohesion.md)

</details>

## Feedback ownership

Record a reproducible gap with its owner, evidence and closure criterion. Promote the confirmed rule to its owning guide and close the feedback entry after verification. [Feedback register](feedback/README.md) · [Documentation lifecycle](testing/documentation-lifecycle.md)
