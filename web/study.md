# Study and board geometry on the Web

## Overview

**Study** opens Puzzles (`#puzzles`), Openings (`#openings`) and Analysis board (`#analysis`). The three share their board, Android artwork and EN/RO controls. [Web verification index](README.md) · [Opening lesson](../docs/board/openings.md)

## Study

Keyboard arrows follow the displayed square order. Study SVG and Game Review Canvas share [`hint-arrow.mjs`](src/main/web/hint-arrow.mjs), with [`HintArrow`](../chess-core/src/main/java/ro/atf/chess/board/HintArrow.java) on Android. The tip stops 12% of the cell side before the target center. Checks retain the origin, head, shaft and outline in both orientations, including different cell sizes and rounded bounds.

The home menu calculates its optional puzzle totals in a disposable worker. Opening a game can proceed while that read-only calculation is pending. [Saved review loading](game-review.md#loading-a-saved-review-in-edge)

### Puzzles

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":20,"padding":8}}}%%
sequenceDiagram
    accTitle: Save a puzzle move and resume its pending defense
    accDescr: The controller publishes only a current saved response. The pending defense carries its exact puzzle and ply across reopening.
    participant Page as Puzzle controller
    participant Engine as Java puzzle worker
    participant Store as Local progress
    Page->>Store: Read saved progress
    Page->>Engine: Submit action with saved progress
    Engine-->>Page: Return position and updated progress
    alt View closed or generation changed
        Note over Page: Discard the late response
    else Current view and unchanged saved input
        Page->>Store: Write changed progress before rendering
        alt Save accepted
            Page->>Page: Show accepted board and progress
            opt A defense is pending
                Page->>Engine: After 650 ms submit defense with puzzle ID and ply
                Engine-->>Page: Advance only if ID and ply are still pending
            end
        else Write fails or another view changed progress
            Note over Page,Store: Keep the old display and report the failure
        end
    end
```

<details>
<summary><strong>Legend — when the board, rewards and next puzzle advance</strong></summary>

- A correct intermediate move saves a pending defense. The worker accepts the scheduled defense only for the same puzzle ID and ply. Closing cancels the timer and invalidates late work. Reopening the saved puzzle can schedule the pending defense again. Each defense passes through the same save-before-render path.
- A solved position saves the final move and rewards together. **Next** requires a solved current puzzle and an eligible destination. At the end of the chapter it can return to the first earlier unsolved puzzle.
- The Mate in 1, 2 and 3 hints expose the piece first and then the destination arrow. The compact screen keeps full accessible labels, a separate explanation scroll area and a 48 px target for the 20 px bulb.

</details>

<details>
<summary><strong>References — puzzle controller, state and observations</strong></summary>

- [Puzzle controller](src/main/web/study-quests.mjs) · [Worker rules](src/main/java/ro/atf/chess/study/WebQuestStudy.java) · [Progress model](../chess-core/src/main/java/ro/atf/chess/puzzle/progress/QuestProgress.java)
- [Controller tests](tests/study/lessons/study-quests.test.mjs) · [Flow evidence](../docs/board/README.md#puzzle-flow-evidence)

</details>

### Openings

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":20,"padding":8}}}%%
flowchart LR
    accTitle: Keep the opening lesson and AI replay on the selected position
    accDescr: The lesson supplies the taught hint. Calculated analysis is published only for the same lesson, ply and FEN.
    Cursor["Lesson position"] -->|lesson hint| Taught["Taught move"]
    Cursor -->|AI enabled| Calc["Calculate advice"]
    Calc -->|same frame| Ready["Score and lines"]
    Calc -->|frame changed| Drop["Ignore reply"]
    Ready -->|open line| Preview["Independent replay"]
    Preview -->|close| Cursor
```

<details>
<summary><strong>Legend — taught line, calculated advice and navigation</strong></summary>

- `OpeningLesson` owns the prefix, book reply and history. The taught hint follows the lesson. **Play from here** uses the position under review. Open the lesson explanation to read the full text.
- The AI request belongs to the lesson ID, ply and FEN. The controller checks that frame and its request number when Stockfish returns. Java also checks the prepared revision and context key. One accepted result supplies the bar and recommendations.
- Replay tracks each candidate with a separate cursor. The comparison jumps to a decisive move only when the evidence and ply exist in the verified line. Closing retains the lesson cursor and source square.

</details>

<details>
<summary><strong>References — lesson, validity and replay checks</strong></summary>

- [Lesson controller](src/main/web/study-openings.mjs) · [Java adapter](src/main/java/ro/atf/chess/study/WebOpeningStudy.java) · [Opening study tests](tests/study/lessons/study-openings.test.mjs)
- [Lesson evidence](../docs/board/openings.md#opening-flow-evidence) · [Stockfish contract](stockfish.md#scores-hints-and-review)

</details>

### Analysis board

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":20,"padding":8}}}%%
flowchart LR
    accTitle: Show the study position before evaluating it
    accDescr: Standalone and contextual visits restore different state. The board renders before evaluation. Review returns to the selected ply and saving checks for a free slot.
    Menu["Standalone study"] -->|local bookmark| Board["Selected ply"]
    Game["Match context"] -->|history and ply| Board
    Board -->|request score| Eval["Evaluate revision"]
    Eval -->|current result| Board
    Board -->|review history| Review["Game Review"]
    Review -->|restore visit| Board
    Board -->|continue| Slot["Check free slot"]
```

<details>
<summary><strong>Legend — visit, evaluation and save</strong></summary>

- `AnalysisLine` validates moves, branching and the cursor. Standalone study reads and writes its local bookmark. Opening from a match takes its checkpoint, selected ply and orientation. The visit keeps its bookmark in memory.
- The worker returns the playable board first. When needed, it initializes Stockfish for the separate `evaluate` request. A seek or a route change supersedes pending evaluation. Only a reply for the current visit and latest request can update the board.
- **Review all moves** opens at the selected ply. Closing the review restores the study visit and focus to its opener. Back from contextual study returns to the originating active or archived game.
- The left rail and move strip follow the selected ply. Capture seats stay fixed and reuse AI-game artwork and accessible descriptions. Separate hint replay clears the capture rows.
- **Continue as a saved game** needs a free slot and saves the orientation and automatic-reply choice. The study closes after the save succeeds.

</details>

<details>
<summary><strong>References — state ownership and return</strong></summary>

- [Analysis session](src/main/web/study-analysis.mjs) · [Stockfish request routing](src/main/web/stockfish-analysis.mjs) · [Study navigation](src/main/web/game-review.mjs)
- [Session and late-reply tests](tests/study/analysis/analysis-study.test.mjs) · [Analysis board evidence](../docs/board/README.md#analysis-board-evidence)
- [Per-ply review](game-review.md#game-review) · [Saving a game](games.md#saved-and-finished-matches)

</details>

## The board in puzzles and matches

Analysis board defines the sizing reference. `board-layout.css` owns one square limit within `--play-column` after reserving room for header, navigation, feedback and seat rows.

| Area | Contract |
| --- | --- |
| Width | Game and study share insets and palette. The visible bar uses an 8 px rail and 5 px gap. The square takes the remaining width. |
| Height | Consumers use one height reservation. The board and 48 px controls fit the standard profile. Details scroll internally. |
| Position | Hint and continuation rows keep their space. On short screens, turn and profile share a row with full accessible text. History and reopen retain the square. |
| Header | Openings supplies title and Back. The title starts at the logical edge of the shared column. Compact landscape reduces insets. Options stay anchored and Escape restores focus. |
| Route | A different screen resets document scroll. Moving within a screen retains its scroll, and Back and Forward reuse the history entry. |

`chess-controls.css` shares the 48 px arrows and position styling. `line-navigation.mjs` shows the selected move. **Start**, amber for the first move and turquoise for the latest remain visible and accessible. A single move has both cues. Adapters keep their branch cursors and own controls, including Hint or Danger. The adapters share 14 `MatchHistorySelection` fixtures including capture, castling, promotion, reopening and branching. First-time AI setup offers Back before a match exists. Back and Cancel keep the originating saved game. [Game controls](games.md#ai-match-options)

**Landscape reference.** At **740 × 420 CSS px** with **130%** text, `OpeningLessonLayout` puts the explanation beside the board, keeps both seat captions visible and scrolls the details only. The probe measures about **257 px** on Web and **258 logical units** in the native model. The catalog stays centered and stepping keeps the rectangle. [Compact EN/RO check](../docs/testing/README.md#analysis-in-the-ai-game)

`ChessWebBoardSizingTest` checks ten independent cases. `BoardSizingGovernanceTest` enforces one CSS owner and shared limit. Browser MCP measures rendered geometry. [Size verification](../docs/testing/README.md#opening-the-web-menu)

## Explanations and upgrade progress

The upgrade fixture carries two solved puzzles and an unfinished Tactical training position from a previously published Pages bundle.

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":20,"padding":8}}}%%
flowchart LR
    accTitle: Replay a saved Study profile on the candidate build
    accDescr: Restore both solved positions and the unfinished position, inspect a read-only explanation, then award the remaining solution once.
    Saved["Previous save"] -->|load candidate| Open["Restore by ID"]
    Open -->|solved entries| Replay["Read-only replay"]
    Open -->|unfinished| Finish["Solve remaining"]
    Finish -->|award once| Total["30 points"]
    Replay -->|no write| Open
```

<details>
<summary><strong>Legend — replay, pending exercise and reward</strong></summary>

- **Tactics**, **Tactical training** and **In-between move** use the authored `QuestPayoff`. Explanations show the move, capture, material balance and available lesson or defense. **Danger** highlights the verified square and announces the reason separately.
- The candidate opens the saved Tactical training ID, ply and board, with two prior solves worth 20 points. Each solved board remains solved. Opening its explanation preserves the saved record and the replay can start on the final frame.
- After solving the remaining exercise the candidate reaches three solves and 30 points. Repeating the solution earns zero.

</details>

<details>
<summary><strong>References — authored explanations and the exported Pages profile</strong></summary>

- [QuestPayoff.java](../chess-core/src/main/java/ro/atf/chess/puzzle/QuestPayoff.java) · [study-quests.mjs](src/main/web/study-quests.mjs)
- [study-quests-worker.test.mjs](tests/study/lessons/study-quests-worker.test.mjs) · [material-progress-previous.json](tests/study/lessons/material-progress-previous.json)

</details>

| Probe | Boundary observed |
| --- | --- |
| Packaged TeaVM fixture | Replay the saved payload through the compiled `studyCommand` entry. Assert the exact ID, position, solved flag and points. |
| Browser upgrade | Keep the same origin when replacing the served bundle. Reload the previous profile and verify the same positions and totals with the UI. |
| Android signed upgrade | Observe the original data across an install-over with matching app ID and signer. [Android progress upgrade](../docs/testing/android/progress-upgrade.md#signed-upgrade-probe) |

## Study verification

Run components first with mocked storage and controls in the TMP checkout. Given `$site`, `ChessWebStudyShellTest` also runs TeaVM worker commands through Node.

```powershell
mvn -B -ntp -pl atf-tests test '-Dtest=ChessWebStudyShellTest,ChessWebQuestStudyTest,ChessWebOpeningStudyTest,ChessWebAnalysisStudyTest' "-Dchess.study.bundle=$site" "-Dchess.extent=$report"
```

| Browser MCP profile | What to check |
| --- | --- |
| Compact 360 × 640, text 130% | Mate in 1, 2 and 3, both hint stages, resume after a defense, points after reload, stable menu geometry and focus on Escape. |
| Desktop 1280 × 900, text 100% | Italian lesson and evaluation rail fit. On Analysis board, check a long line, selected ply and row, and return from Game Review. |
| Default 1280 × 720, EN/RO | In the Italian lesson switch tabs and step a recommendation. Keep the source-sized board and 48 px tabs. After close and reload check cursor, geometry, focus and zero page scroll. |

`ChessWebOpeningLandscapePlaywrightE2e` checks EN/RO at 740 × 420 with 130% text. Supply `chess.web.bundle`, `chess.web.playwright.browser`, `chess.web.playwright.source` and a fresh `chess.web.opening.extent` path.

Switch URLs between all three Study destinations and use the browser's Back and Forward controls. APK 0.15.2 at 720 × 1280, 320 dpi and 1.3× text remains the documented native reference. Record the usable window and match position and language across captures.

`ChessWebStudyPublication` embeds captures in Extent and verifies profile, original hash and Android provenance. Native frames from different releases or profiles serve as references with the full visual verdict open.

```powershell
mvn -B -ntp -pl atf-tests test '-Dtest=ChessWebStudyPublication' "-Dchess.web.study.browser=$browserReceipts" "-Dchess.web.study.native=$nativeReferences" "-Dchess.web.study.source=$sourceCommit" "-Dchess.web.study.extent=$report"
```

[Parity matrix](parity.md#contracts-and-checks) · [Published release evidence](../artifacts/releases/README.md)
