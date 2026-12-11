# Testing strategy

## Overview

The [Testing strategy](ATF_TestingStrategy.md) owns level selection, acceptance and evidence. Use this index for product journeys, suite selectors and platform procedures.

### From change to evidence

[From change to evidence](ATF_TestingStrategy.md#from-change-to-evidence)


<details>
<summary><strong>Where to go next</strong></summary>

- **Choose a check** · [Test levels](#choosing-the-test-level) · [JVM suites](#jvm-suites)
- **Observe a platform** · [Android](#android-sanity) · [Web](#web-engine-parity)
- **Measure strength** · [Hard priorities](engine/search/hard-progress.md) · [Transfer and paired Elo](hard-ab-elo.md)
- **Review a change** · [Git baseline](#test-changes-against-a-git-baseline) · [Documentation governance](../governance/README.md)
- **Audit a release** · [Extent](#extent-reporting) · [Qualification](../release/README.md#qualification-and-publication) · [Published evidence](../../release/README.md#published-release)

</details>

### Guide groups

- [Test execution](execution/README.md#overview) · find the selector, platform probe or evidence gate.
- [Testing guide](../../atf-tests/ATF_TestingGuide.md) · choose a runner and locate its evidence.
- [Executable selectors by module](../../atf-tests/test-matrix.md) · scan the ✅ coverage map, then open the exact selectors.
- [Android verification](android/README.md) owns native replay, final review and upgrade procedures.
- [Engine verification and studies](engine/README.md) links current Hard evidence, calibration, search experiments and puzzle curation.
- [UI qualification](android/ui-promotion.md) and [documentation lifecycle](documentation-lifecycle.md) own admission and evidence retention.

## Choosing the Test Level

[Choosing the Test Level](ATF_TestingStrategy.md#choosing-the-test-level)

## Coverage by product journey

| Player goal | First verification | Platform evidence when needed |
|---|---|---|
| Play a legal move and reach a result | [Move legality and outcomes](../../chess-core/verification.md#position-legality-invariants) | One gesture or native input check when input changes |
| Create, save and review a game | [Game flow evidence](../board/README.md#game-flow-evidence) | Installed restart or browser reload when persistence integration changes |
| Solve a puzzle and unlock the next one | [Puzzle flow evidence](../board/README.md#puzzle-flow-evidence) | TalkBack focus or signed upgrade when the component cannot observe it |
| Follow an opening and replay its line | [Opening flow evidence](../board/openings.md#opening-flow-evidence) | One real control when keyboard, input or rendering changes |
| Explore history and save a separate study | [Analysis board evidence](../board/README.md#analysis-board-evidence) | Source, cursor and focus after return from review on the affected platform |
| Change language or player profile | [Menu and pieces](../../web/README.md#main-menu-and-pieces) | Rendered labels or accessibility when the platform adapter changes |

For each changed behavior, name the player action, observable outcome and nearest refusal or recovery case. Report the covered behaviors and remaining platform observations separately.

JaCoCo shows which code branches the tests exercised. Replay verifies what happened in a game, and calibration estimates playing strength under a defined comparison. [Calibration method](engine/calibration/README.md) · [Measurement evidence](../../artifacts/engine/calibration/README.md)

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

[Automated verification](../../.github/workflows/chess-components.yml) runs `ChessComponentSuite` and `ChessGovernanceSuite` separately for the pushes and pull requests selected by the workflow. Each job retains the tested commit, its Extent report and Surefire XML. Android and packaged-site acceptance use their platform gates.

The governance suite checks package size and directory ownership directly from
Java sources. The report lists the packages and files that need review. [Package cohesion](../code-quality.md#package-cohesion)

### External-evidence gates

[Opt-in inputs and fail-closed admission](../../atf-tests/test-matrix.md#external-evidence-gates)

## Test changes against a Git baseline

[Test changes against a Git baseline](ATF_TestingStrategy.md#test-changes-against-a-git-baseline)

## Extent Reporting

Read the original comparison first. The scenario and phase tie it to the execution that produced it. Extent measures the JUnit run from setup through teardown.

### Reading a comparison

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":20,"padding":8}}}%%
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

<details>
<summary><strong>References — source and checks</strong></summary>

- [ExtentAudit.java](../../atf-tests/src/test/java/ro/atf/chess/audit/ExtentAudit.java)
- [ExtentGovernanceTest.java](../../atf-tests/src/test/java/ro/atf/chess/governance/audit/ExtentGovernanceTest.java)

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
