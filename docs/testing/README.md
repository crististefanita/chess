# Testing strategy

## Overview

Start with the smallest check that can observe the change. Use a platform probe when packaging, rendering or lifecycle is part of the contract.

### From change to evidence

```mermaid
%%{init: {"themeVariables":{"fontSize":"15px"},"themeCSS":".edgeLabel, .edgeLabel p { font-size: 12px !important; } .node rect { rx: 6px; ry: 6px; }","flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":22,"padding":6}}}%%
flowchart LR
    accTitle: From change to evidence
    accDescr: A change selects a JVM component or a platform probe. Each produces evidence for Extent.
    Change["Change"] -->|selects| JVM["JVM check"]
    Change -->|needs UI| Platform["Platform probe"]
    JVM -->|records| Extent["Extent"]
    Platform -->|supplies| Extent
```

<details>
<summary><strong>Legend — what each route observes</strong></summary>

- **JVM check** exercises a rule, state transition or adapter with controlled inputs.
- **Platform probe** observes real Android or Web behavior. Extent imports the original receipt.
- **Extent** shows the measured comparisons. Qualification reviews their source and scope.

</details>

<details>
<summary><strong>Where to go next</strong></summary>

- **Choose a check** · [Test levels](#choosing-the-test-level) · [JVM suites](#jvm-suites)
- **Observe a platform** · [Android](#android-sanity) · [Web](#web-engine-parity)
- **Measure strength** · [Hard priorities](hard-progress.md) · [Transfer and paired Elo](hard-ab-elo.md)
- **Review a change** · [Git baseline](#test-changes-against-a-git-baseline) · [Documentation governance](../governance/README.md)
- **Audit a release** · [Extent](#extent-reporting) · [Qualification](../release/README.md#qualification-and-publication) · [Published evidence](../../release/README.md#published-release)

</details>

### Guide groups

- [Executable selectors by module](../../atf-tests/test-matrix.md) · choose the exact command and evidence source.
- [Android verification](android/README.md) owns native replay, final review and upgrade procedures.
- [Engine verification and studies](engine/README.md) links current Hard evidence, calibration, search experiments and puzzle curation.
- [UI qualification](android/ui-promotion.md) and [documentation lifecycle](documentation-lifecycle.md) own admission and evidence retention.

## Choosing the Test Level

Use a fixed position, one state transition or a controlled adapter input. Reserve complete games for measurements that require the final result.

| Level | Use it for | Read in the evidence |
|---|---|---|
| Unit or JVM component | Rules, hints, replay, recovery and geometry | Expected and observed values for one contract. [JVM suites](#jvm-suites) |
| Governance | Source/run identity, document parity and invalid receipts | The reviewed rule and the rejected counterexample. [Git baseline](#test-changes-against-a-git-baseline) |
| Android or Web sanity | Packaging, real restart, rendering and accessibility | An original receipt and the matching capture. [UI qualification](android/ui-promotion.md) |
| Benchmark | Transfer, paired Elo and timing | Fixed budget, independent reference and measured scope. [A/B and Elo](hard-ab-elo.md) |

Use the exact method and Extent assertion labels in the feature guide. [Game flow](../board/README.md#game-flow-evidence) · [Puzzles](../board/README.md#puzzle-flow-evidence) · [Openings](../board/openings.md#opening-flow-evidence)

<details>
<summary><strong>Three examples of selecting by risk</strong></summary>

| Change | Smallest useful check | Platform evidence |
|---|---|---|
| A legal move leaves the opening line | `OpeningLessonTest#onlyTheAuthoredMoveStartsTheLessonReply` checks the refusal and the authored move. | Use a real gesture when the adapter's input handling changes. |
| A narrow window squeezes the replay board | `ReplayBoardLayoutTest#longExplanationsCannotReallocateTheMeasuredSquare` checks the sizing rule. | Check one affected rendered profile when layout resources change. [Android replay](android/android-replay.md#compact-release-probe) |
| The final review repeats a saved search | `StockfishReviewPersistenceComponentTest#processRestartResumesOnlyMissingPairsAndFinalAssemblyPerformsNoSearch` recreates the collector from stored data. | Use the signed probe when actual process restart or packaged provider behavior is at risk. [Android Game Review](android/apk-review.md#android-game-review-qualification) |

</details>

## Engine and projection

[Rules, projections and independent oracles](../../chess-core/verification.md#engine-and-projection)

### Position legality invariants

[Legal positions and move-set checks](../../chess-core/verification.md#position-legality-invariants)

### Adaptive Hard budget

[Budget and tactical controls](../../chess-core/verification.md#adaptive-hard-budget)

### Hint integrity and shared opening play

[Legal hints and repertoire choices](../../chess-core/verification.md#hint-integrity-and-shared-opening-play)

### Offline hint collection

[Fixed-horizon and Node comparisons](../../chess-core/verification.md#offline-hint-collection)

### Native Hard game audit

[Native game receipt](../../chess-core/verification.md#native-hard-game-audit)

### Stockfish coaching and Android transport

[Engine transport and coaching](../../chess-core/verification.md#stockfish-coaching-and-android-transport)

## Web engine parity

[Browser contracts and commands](../../web/verification.md#web-engine-parity)

### Opening the Web menu

[Initial menu and locale](../../web/verification.md#opening-the-web-menu)

### Menu and hint parity

[Shared menu and hint controls](../../web/verification.md#menu-and-hint-parity)

### Shared board geometry

[Board size and layout invariants](../../web/verification.md#shared-board-geometry)

### Controlling AI replies

[Manual takeover and result cancellation](../../web/verification.md#controlling-ai-replies)

### Analysis in the AI game

[Analysis and history on the live board](../../web/verification.md#analysis-in-the-ai-game)

### Native source-sized replay sanity

[Source-sized native and Web replay](../../web/verification.md#native-source-sized-replay-sanity)

### Updating the Web bundle

[Bundle packaging and integrity](../../web/verification.md#updating-the-web-bundle)

### Board orientation in a game

[Player color and board orientation](../../web/verification.md#board-orientation-in-a-game)

### Saved games, archive, and continuation

[Storage and continuation](../../web/verification.md#saved-games-archive-and-continuation)

### Web Study

[Study routes](../../web/verification.md#web-study)

### Resuming Game Review on Android and the Web

[Durable review resumption](../../web/verification.md#resuming-game-review-on-android-and-the-web)

## Tactics and scoring

[Legal scoring, rewards and exact goals](engine/puzzles/verification.md#tactics-and-scoring)

## Resuming puzzle explanations

[Continuation, explanations and hints](engine/puzzles/verification.md#resuming-puzzle-explanations)

## Puzzle progress

[Local progress and migration](engine/puzzles/verification.md#puzzle-progress)

## JVM suites

[Suite selectors and Extent commands](../../atf-tests/test-matrix.md#jvm-suites)

### External-evidence gates

[Opt-in inputs and fail-closed admission](../../atf-tests/test-matrix.md#external-evidence-gates)

## Test changes against a Git baseline

- Compare the change against the reviewed commit's full SHA. Use a Git worktree in TMP with the required history.
- The check reads HEAD, the index, and the working files separately. A move appears as deletion of the old path and addition of the new path.
- The check also covers edits within a test.

| Change | Requirement |
|---|---|
| Independent addition | Add it to the appropriate inventory and suite. |
| Edit to a test, resource, or selector | Record a control with the baseline, exact path, contract, and the method that checks it. |
| Deletion or move | Explicit deletion approval and a replacement test in a separate file. |
| Move from Android to the JVM | The method moves to the component suite, and the control identifies the retained native probe. |

- In the [testChanges register](test-changes.yaml), add a control for each affected existing path. Specify the ID, baseline, source path, replacement path, exact class and method, retained contract, and permission to delete.
- When moving a native check, add the path and stable label of the retained Android check. The reviewer confirms assertion equivalence and keeps Android evidence for gestures, rendering, Android data, or an actual restart.
- The Git check verifies selection, executes the JVM method, and confirms the reference to the native control.

```powershell
mvn test "-Dtest=TestChangeReview" "-Dchess.testChanges.base=$reviewBase" "-Dchess.extent=$testChangeExtent"
```

- Set reviewBase to the full SHA of the common ancestor chosen for review and testChangeExtent to a fresh HTML path in TMP. The test archives the decision and writes a separate Extent report for the executed methods.
- A new baseline requires reconciling the register. Remove the entry when the baseline revision already includes the change.
- The distribution preflight accepts the receipt for a clean Git candidate and a distinct baseline. [Preflight](../release/README.md#qualification-and-publication)

## Extent Reporting

Read the original comparison first. The scenario and phase tie it to the execution that produced it. Extent measures the JUnit run from setup through teardown.

### Reading a comparison

```mermaid
%%{init: {"themeVariables":{"fontSize":"15px"},"themeCSS":".edgeLabel, .edgeLabel p { font-size: 12px !important; } .node rect { rx: 6px; ry: 6px; }","flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":22,"padding":6}}}%%
flowchart LR
    accTitle: Reading a comparison in Extent
    accDescr: Open the scenario, select TEST BODY, then inspect Assertions.
    Scenario["Scenario"] -->|open| Body["TEST BODY"]
    Body -->|expand| Assertions["Assertions"]
```

<details>
<summary><strong>Legend — what to verify in the report</strong></summary>

- **Scenario** identifies the exact method or native probe and carries the execution status.
- **TEST BODY** contains the assertions required for an audited JVM PASS. Setup and teardown remain visible in their own phases.
- **Assertions** shows expected, observed and verdict for each comparison. Native actions and captures stay attached to their observed step.

</details>

- **JVM verdict.** A normally completed test requires at least one evaluated body assertion. `ExtentGovernanceTest` covers PASS, FAIL, SKIP, missing assertions and retained diagnostics in direct and suite execution.
- **Native checkpoint.** Saved and Finished games pair the action, the observed position and last-move highlight with the embedded PNG. Missing, invalid, substituted or repeated captures produce a diagnostic FAIL.
- **Release trace.** Keep the Game Review receipt, APK identity and Extent together. Verify the commit and fingerprints, then check the captured rows in the edition dossier. [Release qualification](../release/README.md#qualification-and-publication)

<details>
<summary><strong>Evidence storage and pixel coordinates</strong></summary>

- **Storage.** Keep the original producer source, PGN/UCI, receipts and protected signer under the external study root. Useful retained evidence lives under `.studii/retained`. [Lifecycle and archives](documentation-lifecycle.md#evidence-storage-and-archived-paths)
- **Image mapping.** A UI Automation capture may have smaller raster dimensions than the display. Pixel checks map the actual display to bitmap coordinates. View visibility uses native window bounds.

</details>

### Receipt identity and evaluated comparisons

- **Component admission.** `ComponentQualification` matches the source, run, suite, testcase inventory and passing raw receipts. `ReleaseGovernanceTest` exercises the rejection paths.
- **Rendered inspection.** `ReportArtifactInspector.inspect(path, profile)` takes an independently declared inventory. Inspect live **Tests** in MCP. Hidden templates and projected copies have separate DOMs.
- **Disclosure state.** Closing a parent hides its descendants. Reopening restores their prior disclosure state.

## Android Sanity

[Native phases and receipt publication](android/sanity.md#android-sanity)

## Upgrading saved progress

[Release upgrade verification](android/sanity.md#upgrading-saved-progress)

## Analysis board from a game

[Position import and controls](../../chess-core/ui-verification.md#analysis-board-from-a-game)

## Openings

[Opening lesson and restart checks](../../chess-core/ui-verification.md#openings)

## Game and History

[Saved, finished and review journeys](../../chess-core/ui-verification.md#game-and-history)

## Analysis Board

[Manual study and rendered checks](../../chess-core/ui-verification.md#analysis-board)

## Shared replay on a compact screen

[Compact and rotated replay](android/sanity.md#shared-replay-on-a-compact-screen)

## TalkBack probe

[Focus, gestures and speech](android/sanity.md#talkback-probe)

### Game Review

[Game Review focus and announcements](android/sanity.md#game-review)

### Native Hard puzzle studies

[Offline puzzle studies and evidence](engine/puzzles/verification.md#native-hard-puzzle-studies)

## Shared screen chrome

[Chrome policy and renderer checks](../../chess-core/ui-verification.md#shared-screen-chrome)

## Analysis reuse components

[Incremental and resumed analysis](../../chess-core/ui-verification.md#analysis-reuse-components)
