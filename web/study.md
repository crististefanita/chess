# Study and board geometry on the Web

## Overview

Use this guide for Puzzles, Openings and Analysis board. [Web verification index](README.md) · [Opening lesson](../docs/board/openings.md)

## Study

- The **Study** menu opens **Puzzles**, **Openings**, and **Analysis board**. These screens use the shared board, the same pieces as Android, and RO/EN controls.
- Keyboard arrows move through squares in display order. The first hint stage marks the piece, and revealing the destination adds the arrow in both orientations.
- Study SVG and Game Review Canvas share [`hint-arrow.mjs`](src/main/web/hint-arrow.mjs). The geometric tip ends 12% of the cell's side length before the destination's center, with the origin, head size, shaft width and outline unchanged. Its Android counterpart is [`HintArrow`](../chess-core/src/main/java/ro/atf/chess/HintArrow.java); component checks compare the geometry across orientations, cell sizes and rounded cell bounds.

- **Puzzles** (`#puzzles`) uses the APK catalog, including Mate in 1, 2, and 3. `QuestStore` and `QuestRewards` store the current puzzle by chapter, the stage, results, and points locally. The hint first shows the piece, then the destination. **Next** is enabled after solving. The explanation has its own scroll area. On narrow screens, points and streak stay on one row; visual ellipsis never replaces the full score text. The 20 px lamp glyph keeps the 48 px action target.
- **Openings** (`#openings`) uses the catalog and `OpeningLesson` for positions, moves, history, and the book reply. Select the lesson explanation to see the full text. In AI analysis, the comparison opens the decisive move when it appears in the verified line.
- **Analysis board** (`#analysis`) uses `AnalysisLine` for moves, branching, and the cursor. The evaluation bar sits on the left, and the selection stays visible in the history and controls row. Fixed rows beside the board show captures from the selected study ply using the AI game's projection, artwork and accessible descriptions; a separate hint replay clears those rows. Game Review returns to the selected position. **Continue as a saved game** reserves a free slot and keeps the orientation and AI reply setting.

- In puzzles and matches, the three-line menu opens below its button without moving the board. Escape closes the menu and returns focus to the button.
- Clicking outside closes it. The Openings board uses the Analysis board limit and shared evaluation rail. Longer explanations scroll independently.

## The board in puzzles and matches

- In a mobile AI match, the board and evaluation bar together use the available width inside the shared page insets when width limits the square's side. When analysis is enabled, the bar and its gap occupy a strip on the left.
- Analysis board is the sizing reference. `board-layout.css` owns one adaptive limit, bounded by the shared column and the reference screen's header, navigation, feedback and seat rows. The reference geometry stays unchanged. Navigating history and reopening a slot retain the square.
- Between the game arrows, show only the move that produced the selected position, for example **1. e2–e4** or **1… e7–e5**. **Start** identifies the initial position. The first move is amber and the latest is turquoise; a single move combines both cues. Accessible labels name the boundary as well. Continuation stays outside this row. `MatchHistorySelection` owns the JVM cursor; Web and APK adapters share fourteen cases, including capture, castling, promotion, reopening and branching.
- Openings supplies the title-and-Back header pattern; Analysis board supplies the compact navigation controls. `chess-controls.css` shares title scale, 48 px arrows and position styling. `line-navigation.mjs` projects the boundary of the selected line. Game, study and preview adapters keep their own wording, complete history and branch selectors; switching a line retains its owner's cursor. Puzzle navigation keeps its hint or Danger control. Back returns to the context that opened the screen, and options stay anchored to their own trigger.
- Header titles align to the logical start even inside a centered catalog. In a game, automation precedes the rightmost options button. Shared menus align with the nearest edge of their trigger, open below or above according to the available space, and remain inside the visible viewport. Verify the beginning of the title text, not only its expanding container.
- The first AI setup has Back even before a game exists. Back and Cancel leave the form through the same action and retain the saved game that opened it.
- New game, saved games and study screens use `--play-column`, the same page insets and the base palette from Analysis board. Compact landscape reduces the page inset for every screen. The header does not acquire a wider canvas than its content. A visible evaluation bar uses the common 8 px rail and 5 px gap; the square uses the remaining width up to the shared limit.
- A different game or study route resets inherited document scroll before displaying its content. Stepping through moves on the same screen preserves the page position; Back and Forward do not add a duplicate route entry.
- Puzzles, AI matches, reopened saved matches and Openings consume that same reference limit. Puzzle scores or longer explanations do not subtract a second height allowance. Standard AI and puzzle windows keep the board and 48 px controls in the viewport; puzzle details scroll internally. The AI hint reserves its row before revealing the move. Short windows place turn and profile on one line, with accessible full text and visual ellipsis when needed. The continuation row keeps its space even while hidden.
- At 740 × 420 CSS px with 130% text, an opening lesson follows the native `OpeningLessonLayout` breakpoint: its board and explanation occupy adjacent columns, both seat captions stay visible, and only the details column can scroll. The Web board measures about 257 px beside the native model's 258 logical-unit square; Next and Previous retain its rectangle. The document itself stays within the viewport. The lesson catalog still uses the centered column.
- [Compact RO/EN check](../docs/testing/README.md#analysis-in-the-ai-game)

`ChessWebBoardSizingTest` checks ten independent size fixtures, including rails,
short windows and larger text. `BoardSizingGovernanceTest` keeps one CSS owner
and prevents a second height reduction in its consumers. Browser MCP supplies
the rendered comparison. [Size verification](../docs/testing/README.md#opening-the-web-menu)

## Explanations and upgrade progress

- **Tactics**, **Tactical training**, and **In-between move** use the same `QuestPayoff` line as the APK. Replay shows the move, capture, material balance, and the lesson or defense study when available.
- **Danger** marks the verified square and announces the reason separately. The arrows move through replay without changing the solved status or score.

- The upgrade check starts from the public bundle and solves one puzzle each in Tactics and In-between move. It leaves Tactical training after the opponent's first reply, then serves the candidate at the same URL.
- Reload must preserve the exact position, the two solved puzzles, and the 20 points. Solving the remaining puzzle must raise the total to 30.
- In the component, `material-progress-previous.json` contains a save produced by the previously published Pages bundle, with the source revision and reference positions.

## Study verification

For the default **1280 × 720 CSS px** profile, open the Italian lesson in EN and RO. Select a recommendation, switch tabs and step forward and back. Verify the source-sized board and one row of 48 px tabs. After close and reload, compare the lesson cursor and board rectangle, check zero page scroll, and confirm keyboard focus returned to the opener on close.

For the automated landscape control, select `ChessWebOpeningLandscapePlaywrightE2e` with `chess.web.bundle`, `chess.web.playwright.browser`, `chess.web.playwright.source` and a fresh `chess.web.opening.extent` path. It checks both languages at 740 × 420 with text at 130%.

Tests with mocked storage and controls run in the TMP checkout. For the integrated check, pass the TeaVM bundle. The test runs the worker commands through Node.js.

```powershell
mvn -B -ntp -pl atf-tests test '-Dtest=ChessWebStudyShellTest,ChessWebQuestStudyTest,ChessWebOpeningStudyTest,ChessWebAnalysisStudyTest' "-Dchess.study.bundle=$site" "-Dchess.extent=$report"
```

For the visual check, use the MCP browser at 360 × 640 CSS px with text at 130%, then at 1280 × 900 CSS px with text at 100%. The native compact reference is APK 0.15.2 at 720 × 1280, 320 dpi, and 1.3× text scale. Record the usable window size and keep the same position and language in both screenshots.

| Flow | MCP browser verification |
|---|---|
| Puzzles | Solve one puzzle each in Mate in 1, 2, and 3. Verify both hint stages, resume after a defense, and points after reload. Measure the board before and after opening the menu, then check that Escape restores focus. |
| Openings | Open the Italian lesson. Verify the board position before and after a hint, the bar fit, and access to controls on compact, desktop, and short landscape windows. |
| Analysis board | Play a line long enough to require scrolling. Select a step in history, verify the bar, position, and selected row, then open Game Review and return. |

Also test changing the URL among the three Study destinations, then using the browser's Back and Forward controls. `ChessWebStudyPublication` embeds images in Extent and verifies the profile, original hash, and provenance of the Android frames. Native screenshots from other releases or profiles serve as references and leave the full visual verdict open.

```powershell
mvn -B -ntp -pl atf-tests test '-Dtest=ChessWebStudyPublication' "-Dchess.web.study.browser=$browserReceipts" "-Dchess.web.study.native=$nativeReferences" "-Dchess.web.study.source=$sourceCommit" "-Dchess.web.study.extent=$report"
```

[Parity matrix](parity.md#contracts-and-checks) · [Published release evidence](../release/README.md)
