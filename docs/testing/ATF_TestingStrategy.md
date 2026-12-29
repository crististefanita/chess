# Testing Strategy

<!-- atf-testing-strategy-owner -->

## Overview

Choose the smallest check that can observe the behavior at risk. Add a platform probe when packaging, rendering or lifecycle is part of the contract. [Test execution and evidence](#test-execution-and-evidence) · [Testing index and executable selections](README.md).

Keep dates and figures with the original execution. Publish evidence for a reference result, an active regression or an accepted change. [Evidence lifecycle](documentation-lifecycle.md#evidence-storage-and-archived-paths) · [Review with LangGraph](../release/README.md#langgraph-pilot)

## From change to evidence

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":20,"padding":8}}}%%
flowchart LR
    accTitle: From change to evidence
    accDescr: A change leads to a JVM check or a platform probe. Each produces evidence specific to its runner.
    Change["Change"] -->|selects| JVM["JVM check"]
    Change -->|needs UI| Platform["Platform probe"]
    JVM -->|records| Evidence["Original evidence"]
    Platform -->|produces| Evidence
```

<details>
<summary><strong>Legend — what each route observes</strong></summary>

- **JVM check** exercises a rule, state transition or adapter with controlled inputs.
- **Platform probe** observes real Android or Web behavior. Android can produce a receipt for later import. Playwright writes its own browser report.
- **Original evidence** connects the observation to the run, inputs and boundary. Qualification checks its provenance and scope.

</details>

<details>
<summary><strong>References — source and checks</strong></summary>

- [test-matrix.md](../../atf-tests/test-matrix.md)
- [docs/testing/android](android/README.md)
- [web/tests](../../web/tests/README.md)

</details>

## Choosing the Test Level

Use a fixed position, one state transition or a controlled adapter input. Reserve complete games for measurements that require the final result.

| Level | Use it for | Read in the evidence |
|---|---|---|
| Unit | Move legality and deterministic scoring | Expected and observed result for a rule. |
| Component | Hints, replay, recovery and geometry | Controlled input and a failure or recovery case. [JVM suites](README.md#jvm-suites) |
| Integration | JVM and Web engine parity or persisted state across adapters | Results for the real boundary and the specific inputs. [Web engine parity](README.md#web-engine-parity) |
| Governance | Source/run identity, document parity and invalid receipts | The reviewed rule and the rejected counterexample. [Git baseline](#test-changes-against-a-git-baseline) |
| E2E or platform sanity | Packaging, real restart, rendering and accessibility | An original receipt and the matching capture. [UI qualification](android/ui-promotion.md) |
| Benchmark | Transfer, paired Elo and timing | Fixed budget, independent reference and measured scope. [A/B and Elo](hard-ab-elo.md) |

- **Choose the runner.** Use Maven/JUnit for the Android recommendation component and instrumentation for review in the installed app. The Web Stockfish end-to-end check serves the prepared bundle through loopback. [Selection by boundary](#test-matrix)
- **Identify what ran.** For Android, record the installed APK and device profile. For Web, record the browser and served build. Keep the original receipts and any captures required by the claim. [Published evidence](../../artifacts/releases/README.md#published-release)
- **Find the actual assertions.** The feature guides own the method and Extent assertion labels. [Game flow](../board/README.md#game-flow-evidence) · [Puzzles](../board/README.md#puzzle-flow-evidence) · [Openings](../board/openings.md#opening-flow-evidence)

<details>
<summary><strong>Game Review and saved-session examples</strong></summary>

- **Game Review on JVM** · Check archive identity, bookmark fallback and recovery after a refused write. Exercise legacy import and explicit external reanalysis at the storage boundary. [Game Review coverage](../../atf-tests/README.md#game-review-bookmark-coverage)
- **Opening the archive** · Exercise missing IDs, malformed storage keys and unreadable results. Check that viewing the list preserves the saved data and that the next completed save writes the result and recovered order together. [Finished-game recovery](../board/README.md#recovering-the-finished-game-list)
- **Session restoration** · Verify what reopens after a restart or a refused selection. Use controlled storage and engine responses for journal ownership. Compare JaCoCo method counters with identical class bytes and test selection. [Persistence coverage](../../atf-tests/README.md#persistence-coverage)
- **Game Review on Android** · Observe the displayed position after an app process restart. [Android qualification](android/apk-review.md#android-game-review-qualification)

</details>

<details>
<summary><strong>Three examples of selecting by risk</strong></summary>

| Change | Smallest useful check | Platform evidence |
|---|---|---|
| A legal move leaves the opening line | Check that the lesson refuses it and accepts the authored move. | Use a real gesture when the adapter's input handling changes. |
| A narrow window squeezes the replay board | Check that long explanations leave the board square unchanged. | Check one affected rendered profile when layout resources change. [Android replay](android/android-replay.md#compact-release-probe) |
| The final review repeats a saved search | Restore the collector from stored data and verify it requests only missing work. | Use the signed probe when actual process restart or packaged provider behavior is at risk. [Android Game Review](android/apk-review.md#android-game-review-qualification) |

- Opening line — `OpeningLessonTest#onlyTheAuthoredMoveStartsTheLessonReply`.
- Replay layout — `ReplayBoardLayoutTest#longExplanationsCannotReallocateTheMeasuredSquare`.
- Review restore — `StockfishReviewPersistenceComponentTest#processRestartResumesOnlyMissingPairsAndFinalAssemblyPerformsNoSearch`.

</details>

## Test execution and evidence

Use this section to find a runner, an executable selection and evidence for the changed behavior.

[Choosing the test level](#choosing-the-test-level) · [Module × test level matrix](../../atf-tests/test-matrix.md)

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

- [Maven test configuration](../../atf-tests/pom.xml)
- [Android sanity procedure](android/sanity.md)
- [Stockfish Web verification](../../web/stockfish.md#verification)

</details>

### Test matrix

Pick the affected boundary. Open the linked procedure for the exact selection, prerequisites and expected evidence.

| Affected boundary | First check |
|---|---|
| Rules, puzzles or games | [JVM components](../../atf-tests/test-matrix.md#jvm-suites) |
| Web navigation or shell | [Node.js or JVM](../../web/tests/README.md#local-execution) |
| Packaged Web worker | [Worker parity](../../web/verification.md#web-engine-parity) |
| Android coaching or analysis | [Android verification](android/README.md) |
| Stockfish in the browser | [Rendered Web probe](../../web/stockfish.md#rendered-stockfish-probe) |
| Documentation or evidence policy | [Governance checks](../governance/README.md#documentation-checks) |

For a class or a single test method, open the [exact selectors](../../atf-tests/test-matrix.md#exact-selectors). Use the matching platform procedure when a packaged asset, real input or reload is part of the change.

### Run the offline suite

From a disposable checkout, use JDK 21, Maven and Node.js on PATH. Allocate the private Maven repository arguments and a fresh report path for each run. [Build setup](../../release-tools/README.md#build-and-commands)

<details>
<summary><strong>Run the default selection or one primary suite</strong></summary>

<!-- chess-pair: example -->
```powershell
mvn @mavenRepo test "-Dchess.extent=$workRoot/jvm.html"
mvn @mavenRepo test '-Dtest=ChessComponentSuite' "-Dchess.extent=$workRoot/components.html"
mvn @mavenRepo test '-Dtest=ChessGovernanceSuite' "-Dchess.extent=$workRoot/governance.html"
```

</details>

Unfiltered Maven uses `ChessJvmSuite`. It includes component and governance cases governed by their tags. Use a single primary suite to narrow a run. [JVM suites and opt-in checks](../../atf-tests/test-matrix.md#jvm-suites)

### Read and retain the evidence

1. **Check the selection.** Verify the source revision, exact suite or method, inputs, and platform profile when applicable.
2. **Check the observation.** Use expected and actual values in Extent with the corresponding Surefire result, native receipt or browser capture. For an imported receipt, retain the original run identity and its verdict.
3. **Check the scope.** Record the boundary actually exercised and any check still needed. The optional [LangGraph review](../../atf-tests/test-matrix.md#langgraph-review) reconciles JVM plans and original receipts. [Published evidence](../../artifacts/releases/README.md) goes through release qualification.

If a failure needs another run, use a fresh report and keep the original failure available for comparison. [Testing index](README.md) · [Evidence lifecycle](documentation-lifecycle.md)

## Test changes against a Git baseline

Use the [test change register guide](../governance/ATF_Test_Changes_Baseline.md#reviewing-a-change) to review the protected diff, choose the smallest proof and fill in the [YAML control](test-changes.yaml).

<details>
<summary><strong>Review the change against its Git base</strong></summary>

```powershell
mvn test "-Dtest=TestChangeReview" "-Dchess.testChanges.base=$reviewBase" "-Dchess.extent=$testChangeExtent"
```

</details>

- Set reviewBase to the full SHA of the common ancestor chosen for review and testChangeExtent to a fresh HTML path in TMP. The test archives the decision and writes a separate Extent report for the executed methods.
- The distribution preflight accepts the receipt for a clean Git candidate and a distinct baseline. [Preflight](../release/README.md#qualification-and-publication)
