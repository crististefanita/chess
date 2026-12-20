# The Chess Lab engine in the browser

## Overview

Use this index to find the appropriate Web guide. [Verification](verification.md) owns test selection and receipts. [APK–Web parity](parity.md#contracts-and-checks) owns cross-platform contracts. [Stockfish coaching](stockfish.md) owns provider and search policy. [Open findings](../docs/feedback/web-parity.md)

## Build and verification

Each row links to a check or the guide that owns its procedure. [Select checks and evidence](verification.md#overview)

| Profile | Where to run it | Evidence to retain |
|---|---|---|
| Node.js · navigation | [Local execution](tests/README.md#local-execution) | Test output for the selected cursor and navigation cases. |
| JVM · mocked Web UI | [Web shell](../atf-tests/src/test/java/ro/atf/chess/web/shell/ChessWebShellTest.java) · [Opening study](../atf-tests/src/test/java/ro/atf/chess/web/study/ChessWebOpeningStudyTest.java) | Extent comparisons for menus, lessons and focus. |
| Packaged TeaVM worker | [Worker parity](verification.md#web-engine-parity) | JVM and worker results for the same resources and positions. |
| Browser MCP · opening replay | [Study profiles](study.md#study-verification) | Bundle identity, replay bounds, focus and restored ply. |
| Chromium · compact landscape | [Landscape test](../atf-tests/src/test/java/ro/atf/chess/web/evidence/study/ChessWebOpeningLandscapePlaywrightE2e.java) | Panel fit, fixed board and captures in its own Extent report. |
| Chromium · saved and finished games | [Match list test](../atf-tests/src/test/java/ro/atf/chess/web/evidence/match/ChessWebMatchListPlaywrightE2e.java) | Original assertions and captures for lists, reload and study. |
| Chromium · Stockfish | [Rendered Stockfish probe](stockfish.md#rendered-stockfish-probe) | Hint, review and reload for the exact bundle and browser. |
| Browser MCP · Study captures | [Study publisher](../atf-tests/src/test/java/ro/atf/chess/web/evidence/study/ChessWebStudyPublication.java) | Original capture digests, profile and revision. |
| Published Pages bundle | [Workflow test](../atf-tests/src/test/java/ro/atf/chess/release/policy/PagesWorkflowComponentTest.java) · [Pages delivery](parity.md#publishing-the-link) | Component verdict, Actions run and HTTPS byte comparison. |

[Build recipe](verification.md#web-engine-parity) · [Test packages](tests/README.md) · [Published release evidence](../artifacts/releases/README.md)

### Web bundle identity

The sorted runtime manifest determines `runtime/<SHA-256>/`. [Versioned assets and reload verification](verification.md#updating-the-web-bundle)

## Shared engine and platform adapters

Android and Web use the same rules, catalogs, and Java match contracts from
`chess-core`. Each platform adapter owns its own screens, board, and
navigation.

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":20,"padding":8}}}%%
flowchart LR
    accTitle: Shared Java engine in the APK and the browser
    accDescr: Gradle packages the Java engine and YAML in the APK. TeaVM compiles the browser worker used by the Web interface.
    Core["Java + YAML"] -->|Gradle| Native["APK"]
    Core -->|TeaVM| Browser["Worker"]
    Browser -->|serves| UI["Web UI"]
```

<details>
<summary><strong>Legend · From the engine to both applications</strong></summary>

- Gradle bundles the YAML resources in the APK. The native adapter renders
  through Android `View` and wires `MatchStore` to app preferences.
  [Gradle](../android/app/build.gradle) · [Native storage](../android/app/src/main/java/ro/atf/chess/android/storage/AndroidGamePreferences.java)
- The Web generator reads the same YAML files at build time. TeaVM compiles
  the engine and Java adapter into an ES module, and the browser runs it
  in the worker. The UI converts input to commands and saves state for the
  Web origin. [Build](tools/Build-ChessWeb.ps1) · [Worker](src/main/web/engine-worker.mjs)
- Portable cases compare results on the JVM and in the bundled worker.
  Adapter tests measure position, controls, and accessibility for each
  UI. [Contracts and checks](parity.md#contracts-and-checks)

</details>

<details>
<summary><strong>References — source and checks</strong></summary>

- [Build-ChessWeb.ps1](tools/Build-ChessWeb.ps1)
- [engine-worker.mjs](src/main/web/engine-worker.mjs)
- [build.gradle](../android/app/build.gradle)

</details>

## AI match

[AI setup and profile](games.md#ai-match)

### AI reply control

[Automatic and manual replies](games.md#ai-reply-control)

### AI match options

[Match menu and focus](games.md#ai-match-options)

### Analysis in an AI match

[Evaluation, hints and replay](games.md#analysis-in-an-ai-match)

### Game Review move colors

[Move grades and colors](game-review.md#game-review-move-colors)

### The board in puzzles and matches

[Board sizing and navigation](study.md#the-board-in-puzzles-and-matches)

## Saved and finished matches

[Saved games and history](games.md#saved-and-finished-matches)

## Game Review

[Import and verify Game Review](game-review.md#game-review)

### Resuming an archived match review

[Restore an archived review](game-review.md#resuming-an-archived-match-review)

### Continuing from Game Review

[Continue from a reviewed ply](game-review.md#continuing-from-game-review)

### Game Review graph

[Graph and selected ply](game-review.md#game-review-graph)

### Keyboard navigation in Game Review

[Focus and keyboard](game-review.md#keyboard-navigation-in-game-review)

### Screen readers in Game Review

[Accessibility tree and speech](game-review.md#screen-readers-in-game-review)

## Main menu and pieces

[Main menu and pieces](games.md#main-menu-and-pieces)

## Study

[Study overview](study.md#study) · [Puzzles](study.md#puzzles) · [Openings](study.md#openings) · [Analysis board](study.md#analysis-board)

### Explanations and upgrade progress

[Explanations, progress and upgrade](study.md#explanations-and-upgrade-progress)

## Local match and fresh analysis

[Local match and fresh analysis](games.md#local-match-and-fresh-analysis)
