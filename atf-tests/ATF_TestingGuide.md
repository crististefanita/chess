# Chess testing guide

## Overview

Use this guide to go from a changed behavior to a runner, an executable selection and evidence you can inspect. The [testing strategy](../docs/testing/ATF_TestingStrategy.md) defines the levels. The [module × test level matrix](test-matrix.md) lists the available selectors and their prerequisites.

### From runner to evidence

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":20,"padding":8}}}%%
flowchart LR
    accTitle: How a test run becomes reviewable evidence
    accDescr: The selected runner produces its original result, which is checked against the behavior and execution scope.
    Runner["Runner"] -->|produces| Result["Original result"]
    Result -->|supports| Review["Scope review"]
```

<details>
<summary><strong>Legend — read the original result</strong></summary>

- A JVM run produces Surefire outcomes and Extent comparisons. Direct Node.js tests use their own test output.
- An installed Android run produces device observations, receipts and captures. Playwright records the served bundle, actual browser and observed behavior.
- Match the result to the selected source, input and boundary. A skipped case provides no passing assertion.

</details>

<details>
<summary><strong>References — configuration and evidence owners</strong></summary>

- [Maven test configuration](pom.xml)
- [Android sanity procedure](../docs/testing/android/sanity.md)
- [Stockfish Web verification](../web/stockfish.md#verification)

</details>

## Test matrix

Pick the affected boundary. Open the linked procedure for the exact selection, prerequisites and expected evidence.

| Change | First check |
|---|---|
| Rules, puzzles or games | [JVM components](test-matrix.md#jvm-suites) |
| Web navigation or shell | [Node.js or JVM](../web/tests/README.md#local-execution) |
| Packaged Web worker | [Worker parity](../web/verification.md#web-engine-parity) |
| Android coaching or analysis | [Android verification](../docs/testing/android/README.md) |
| Stockfish in the browser | [Rendered Web probe](../web/stockfish.md#rendered-stockfish-probe) |
| Documentation or evidence policy | [Governance checks](../docs/governance/README.md#documentation-checks) |

For a class or a single test method, open the [exact selectors](test-matrix.md#exact-selectors). Use the matching platform procedure when a packaged asset, real input or reload is part of the change.

## Run the offline suite

From a disposable checkout, use JDK 21, Maven and Node.js on PATH. Allocate the private Maven repository arguments and a fresh report path for each run. [Build setup](../release-tools/README.md#build-and-commands)

<details>
<summary><strong>Run the default selection or one primary suite</strong></summary>

<!-- chess-pair: example -->
```powershell
mvn @mavenRepo test "-Dchess.extent=$workRoot/jvm.html"
mvn @mavenRepo test '-Dtest=ChessComponentSuite' "-Dchess.extent=$workRoot/components.html"
mvn @mavenRepo test '-Dtest=ChessGovernanceSuite' "-Dchess.extent=$workRoot/governance.html"
```

</details>

Unfiltered Maven uses `ChessJvmSuite`. It includes component and governance cases governed by their tags. Use a single primary suite to narrow a run. [JVM suites and opt-in checks](test-matrix.md#jvm-suites)

## Read and retain the evidence

1. **Check the selection.** Verify the source revision, exact suite or method, inputs, and platform profile when applicable.
2. **Check the observation.** Use expected and actual values in Extent with the corresponding Surefire result, native receipt or browser capture. For an imported receipt, retain the original run identity and its verdict.
3. **Check the scope.** Record the boundary actually exercised and any check still needed. The optional [LangGraph review](test-matrix.md#langgraph-review) reconciles JVM plans and original receipts. [Published evidence](../artifacts/releases/README.md) goes through release qualification.

If a failure needs another run, use a fresh report and keep the original failure available for comparison. [Testing index](../docs/testing/README.md) · [Evidence lifecycle](../docs/testing/documentation-lifecycle.md)
