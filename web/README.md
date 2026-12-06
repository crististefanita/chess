# The Chess Lab engine in the browser

## Overview

Use this index to find the appropriate Web guide. [Verification](verification.md) owns test selection and receipts. [APK–Web parity](parity.md#contracts-and-checks) owns cross-platform contracts. [Stockfish coaching](stockfish.md) owns provider and search policy. [Open findings](../docs/feedback/web-parity.md)

## Build and verification

Each row links to a check or the guide that owns its procedure. [Select checks and evidence](verification.md#overview)

| Profile | Runnable selector or browser route | Evidence to retain |
| --- | --- | --- |
| JVM and mocked Web UI | [ChessWebShellTest](../atf-tests/src/test/java/ro/atf/chess/ChessWebShellTest.java) · [ChessWebOpeningStudyTest](../atf-tests/src/test/java/ro/atf/chess/ChessWebOpeningStudyTest.java) | Menu, lesson and focus assertions in Extent. |
| Packaged TeaVM worker | [ChessWebParityPublication](../atf-tests/src/test/java/ro/atf/chess/ChessWebParityPublication.java), with `chess.web.bundle` | JVM and worker outcomes for the same resources and positions. |
| Browser MCP · opening replay | [Study profiles and procedure](study.md#study-verification) | Served bundle, source and replay bounds, focus and restored ply. |
| Chromium · compact landscape | [ChessWebOpeningLandscapePlaywrightE2e](../atf-tests/src/test/java/ro/atf/chess/ChessWebOpeningLandscapePlaywrightE2e.java) | Adjacent lesson panels, fixed board, fit and captures in its own Extent. |
| Packaged browser · saved and finished games | [ChessWebMatchListPlaywrightE2e](../atf-tests/src/test/java/ro/atf/chess/ChessWebMatchListPlaywrightE2e.java) | Native assertions, actions and captures for lists, reload and study navigation. |
| Browser MCP · Study captures | [ChessWebStudyPublication](../atf-tests/src/test/java/ro/atf/chess/ChessWebStudyPublication.java) imports the capture receipts. | Profile, revision and original capture digests. Archived APK captures serve as references. |
| Pages · published bundle | [PagesWorkflowComponentTest](../atf-tests/src/test/java/ro/atf/chess/PagesWorkflowComponentTest.java) and the [Pages delivery check](parity.md#publishing-the-link) | Component verdict, then Actions deployment and HTTPS byte comparison for the selected static tree. |

[Build recipe](verification.md#web-engine-parity) · [Test packages](tests/README.md) · [Published release evidence](../release/README.md)

### Web bundle identity

The sorted runtime manifest determines `runtime/<SHA-256>/`. [Versioned assets and reload verification](verification.md#updating-the-web-bundle)

## Shared engine and platform adapters

Android and Web use the same rules, catalogs, and Java match contracts from
`chess-core`. Each platform adapter owns its own screens, board, and
navigation.

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":20,"padding":8}}}%%
flowchart LR
    Core["Java and YAML"] -->|packages| Native["Android APK"]
    Core -->|compiles| Bundle["TeaVM bundle"]
    Bundle -->|loads worker| Browser["Web UI"]
    Native -->|persists| Prefs["SharedPreferences"]
    Browser -->|persists| Local["localStorage"]
```

<details>
<summary><strong>Legend · From the engine to both applications</strong></summary>

- Gradle bundles the YAML resources in the APK. The native adapter renders
  through Android `View` and wires `MatchStore` to app preferences.
  [Gradle](../android/app/build.gradle) · [Native storage](../android/app/src/main/java/ro/atf/chess/android/AndroidGamePreferences.java)
- The Web generator reads the same YAML files at build time. TeaVM compiles
  the engine and Java adapter into an ES module, and the browser runs it
  in the worker. The UI converts input to commands and saves state for the
  Web origin. [Build](Build-ChessWeb.ps1) · [Worker](src/main/web/engine-worker.mjs)
- Portable cases compare results on the JVM and in the bundled worker.
  Adapter tests measure position, controls, and accessibility for each
  UI. [Contracts and checks](parity.md#contracts-and-checks)

</details>

<details>
<summary><strong>References — source and checks</strong></summary>

- [Build-ChessWeb.ps1](Build-ChessWeb.ps1)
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
