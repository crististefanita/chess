# The Chessboard

## Overview

The [analysis source map](analysis-sources.md) identifies stored opening references, calculated Stockfish Lite analysis on Android and Web, and saved Game Review evidence.

- **Scope.** The shared engine owns move legality. Android and Web render that position through their own adapters. [Web adapter and shared contract](../../web/README.md)
- **Checks.** `BoardPanelLayoutTest` checks geometry, `QuestHintTest` checks hints, and `MatchActionsTest` checks game commands. `ChessWebQuestStudyTest` checks the study controls without Android.
- **Start here.** [Puzzles](#tactics-and-points) · [Hints](#hint-and-explanation-controls) · [Resume a puzzle](#resume-a-puzzle) · [Openings](openings.md#choose-a-lesson) · [Analysis board](#analysis-board) · [Game against the computer](#game-against-the-computer).


| Reader goal | Owner guide |
|---|---|
| Understand puzzle identity and curation | [Catalog contract](quest-curation.md) |
| Interpret AI choices and evidence limits | [AI evaluation](ai-quality.md) |
| Inspect the experimental Hard A search and its gates | [Hard A contract](hard-candidates.md) |
| Follow review state and navigation | [Game Review](game-review.md) |
| Save or reopen a game | [Saved and finished games](#browse-saved-and-finished-games) |
| Understand how the finished-game list recovers | [Archive recovery](#recovering-the-finished-game-list) |
| Choose component or platform proof | [Test strategy](../testing/README.md) |

## Tactics and points

Choose a chapter under **Puzzles**. Mate chapters ask you to force checkmate. In **Tactics** and **Tactical training**, follow the material combination through to its required finish. In **In-between move**, look for the forcing move before recapturing.

[Use a hint](#hint-and-explanation-controls) · [Resume a puzzle](#resume-a-puzzle) · [Save progress and points](#save-progress-and-points)

<details>
<summary><strong>Chapter goals and scoring</strong></summary>

- **Tactics.** A playable exercise continues through the opponent’s replies. A key-only exercise can offer **Defense study**, which shows a reply selected by Stockfish. **Tactic explained** shows the line, captures and material change.
- **Tactical training.** Look for combinations such as rook play, intermediate moves and promotions prepared by a sacrifice. An early capture or an alternate promotion can finish the exercise when it secures the same material against every legal reply. [Catalog and verification](quest-curation.md#tactical-training-and-verification-set)
- **Forced payoff.** A final capture can also qualify when a short continuation secures the gain against every legal reply. Open **Explain** to see how the position reaches that gain.
- **In-between move.** A forcing check or capture may come before the expected recapture. The chapter increases in difficulty in three tiers. [Catalog and scoring](quest-curation.md#intermediate-move)
- **Points.** The first solution earns 10 points. An unassisted streak adds 2 points per puzzle from the second solution, up to 20 per puzzle. The flame follows the streak across chapters. A mistake or hint ends it, while the first solution still earns base points. [Puzzle Points model](https://support.chess.com/en/articles/9681952-what-are-puzzle-points-on-chess-com)

</details>

## Board and hints

Tap a piece to see its legal destinations, then tap a destination. Promotion asks you to choose the piece. **Flip board** changes the view and the turn marker follows the side to move.

<details>
<summary><strong>Board layout, access and waiting for a reply</strong></summary>

- Green and cream squares frame the Staunton pieces. The open notch and
  taller silhouette distinguish the bishop from the pawn. Coordinates sit on
  the edge, and the last move marks both origin and destination.
- When you enter a chapter, the side solving the puzzle starts at the bottom. **Previous** and **Next** keep the orientation and coordinates. The side-to-move marker follows the active color. Use **Flip board** to change orientation.
- Labels and messages have reserved space. At the same window size and font scale, the board keeps its position and size when the puzzle, history move, or analysis changes. In short windows, the board stays square and shrinks to leave room for the controls.
- In puzzles and **Explain**, the board uses all available width when it fits vertically. The message and progress are below the board. If space is short, the details area can scroll while the controls stay visible.
- Each square can receive focus and announces its coordinate, piece, and legal destination when available. The status bar announces whose turn it is and the result detected by the engine.
- A wrong attempt preserves the position. If the move gives check, the app shows the opponent's reply and the following response, plus the net material gain or the result when the line ends in checkmate or stalemate. When several replies have the same score, the message shows how many there are and identifies an alternative. Tap the message to read it in full. An immediate stalemate has its own message.
- In Mate in 2 and Mate in 3, the correct move appears immediately. The reference defense follows after 650 ms while the board is in the foreground. During the pause, the marker shows the opposing color to move, and the board and hints wait for the reply. The marker then returns to the player and the last move highlights the defense.

</details>

### Hint and explanation controls

Use the button below the board. First reveal the piece, then the move. Choose **Explain** to see how the line works.

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":20,"padding":8}}}%%
flowchart LR
    accTitle: From a piece hint to the explanation
    accDescr: The hint button first marks the piece, then draws the move. The next press explains the line. A solved puzzle opens the explanation directly.
    Piece["Show piece"] -->|then| Move["Show move"]
    Move -->|then| Explain["Explain"]
    Solved["Solved puzzle"] -->|opens| Explain
```

<details>
<summary><strong>Legend — what each press reveals</strong></summary>

- **Show piece** marks and announces the square to move from. **Show move** adds the destination, the arrow and the promotion piece when needed.
- While the opponent is replying, the button shows **Waiting**. The next position starts again with the piece hint. Asking for an unfinished puzzle’s hint ends the streak.
- **Explain** opens a separate replay. A solved puzzle shows the finish you played when it was saved. Close the replay to return to the puzzle with its progress intact.

</details>

<details>
<summary><strong>References — hint and replay</strong></summary>

- [Hint controls](../../chess-core/src/main/java/ro/atf/chess/puzzle/QuestHint.java) · [Hint tests](../../atf-tests/src/test/java/ro/atf/chess/puzzle/QuestHintTest.java)
- [Puzzle replay](../../chess-core/src/main/java/ro/atf/chess/puzzle/QuestReplay.java) · [Replay tests](../../atf-tests/src/test/java/ro/atf/chess/puzzle/QuestReplayTest.java)

</details>

<details>
<summary><strong>Replay, arrow geometry and accessibility</strong></summary>

- The arrow's geometric tip ends 12% of the square's side length before the destination's center, along the move's direction. The origin, head size and width keep the same proportions on APK and Web. Android uses the measured cell centers through [`HintArrow`](../../chess-core/src/main/java/ro/atf/chess/board/HintArrow.java), including when integer pixel rounding gives adjacent cells slightly different widths.
- The screen reader announces the color and piece for **Hint**, then includes the destination for **Show move**. When you reach a milestone, the checkmate confirmation also announces it. The progress bar keeps the milestone visible when you return.
- In **Mate in 1**, **Explain** opens the checkmate position on a separate board. In **Mate in 2** and **Mate in 3**, the arrows navigate the line one ply at a time. While solving, the line starts at the current position. After solving, it starts from the beginning and shows the played finish, including an accepted alternative mate. The last step explains the check and the escape squares.
- In the explanation, the current move appears first below the fixed board, above the scrollable reason. **Danger**, between the arrows, outlines the mated king or the captured piece's square and announces the reason. For a capture, it calculates the minimum material gain that remains after any legal reply. A recapture that removes the gain, an opposing checkmate, and stalemate suppress the marker. The arrows clear it whenever the position changes. The Back arrow beside the title returns to the puzzle with progress and points preserved.

- The two-step hint model follows Daily Puzzle. The explanation remains a separate action, as does explicitly revealing the solution in Lichess Training. [Chess.com Daily Puzzle](https://support.chess.com/en/articles/8708990-how-does-the-daily-puzzle-work) · [Lichess Puzzle Training](https://lichess.org/training/daily)

</details>

### Puzzle flow evidence

[Puzzles](#tactics-and-points) → [Hint](#hint-and-explanation-controls) → [Next](#difficulty-and-progress).

The JVM checks use saved IDs and a single fixed move. They cover resuming a puzzle, the piece/move/explanation actions, the squares revealed by each hint, and the Next lock before and after the current solve. [Platform evidence requirements](../testing/android/ui-promotion.md) cover rendered controls and gestures.

<details>
<summary><strong>Exact JUnit selectors and Extent comparisons</strong></summary>

Open `TEST BODY → Assertions` for the named method in Extent. The lines after the selector are the exact comparison labels.

<!-- chess-pair: example -->
```text
puzzles
ro.atf.chess.puzzle.progress.QuestProgressTest#restartAndReorderRetainCurrentAndAllSolvedIdentities(ro.atf.chess.audit.Checks)
Resume the same quest now at a different index
The selected unfinished quest remains unfinished

hint-levels
ro.atf.chess.puzzle.QuestHintTest#labelsTheNextActionWithoutChangingTheHintStage(ro.atf.chess.audit.Checks)
The visible action names what the next press will reveal
A completed puzzle always offers the explanation
The pending defense disables guidance at every level

hint-squares
ro.atf.chess.puzzle.QuestHintTest#displayMappingPreservesHintRolesInBothOrientations(ro.atf.chess.audit.Checks)
The piece-only hint leaves no destination after a flip
White below anchors the same piece at row 1 column 4 and destination at row 5 column 8

next-puzzle
ro.atf.chess.puzzle.progress.QuestProgressTest#unlocksNextOnlyForTheCurrentSolve(ro.atf.chess.audit.Checks)
A solve outside the chapter leaves Next locked
Solving the current puzzle unlocks the following position
Opening the next puzzle requires its own solve
```

</details>

### Source-sized replay

Calculated line, Mating line and AI/theory previews capture the visible source
square when they open. Navigation changes pieces and text without measuring
the preview as a new source. Reopening captures the current source again.
`MatchViewport` selects compact native seat rows on narrow portrait windows
and windows up to 480 dp high, leaving more height for the same square.

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":20,"padding":8}}}%%
flowchart LR
    Square["Source square"] -->|captures| Size["Fixed size"]
    Size -->|sets CSS px| Web["Web"]
    Size -->|sets pixels| Android["Android"]
    Web -->|lays out| Frame["Replay frame"]
    Android -->|lays out| Frame
    Step["Move or branch"] -->|updates| Frame
```

<details>
<summary><strong>Legend · Source, adapters and fixed rows</strong></summary>

- Web stores `--replay-board-side`; fixed rows prevent text from overlapping
  the square or arrows. The standard AI hint row and continuation slot reserve
  their space before an action. Short-window metadata shares one line. Replay
  columns use `minmax(0, 1fr)` so an explanation scrollbar cannot widen the
  board's track and shift its center between steps.
- Android passes `board.getWidth()` through `MatchAnalysisView` and the puzzle
  replay entry. `ReplayBoardLayout` keeps that measured side, allocates fixed
  controls, then gives the remainder to the explanation. A rotated or narrower
  window clamps the square to the new usable area; an unmeasured source uses
  a bounded fallback. The general Game Review layout keeps its own policy.
- Compare usable CSS pixels and native logical units, including each platform's
  insets. The contract is equivalent presentation and stable navigation, not
  identical raw pixels across displays. Components qualify the calculation;
  native sanity qualifies actual APK rendering. [Verification](../testing/README.md#analysis-in-the-ai-game)

</details>

<details>
<summary><strong>References — source and checks</strong></summary>

- [ReplayBoardLayout.java](../../chess-core/src/main/java/ro/atf/chess/board/ReplayBoardLayout.java)
- [AnalysisReplayDialog.java](../../android/app/src/main/java/ro/atf/chess/android/review/AnalysisReplayDialog.java)
- [ChessWebBoardSizingTest.java](../../atf-tests/src/test/java/ro/atf/chess/web/shell/ChessWebBoardSizingTest.java)

</details>

Rotation keeps the chosen variation and every line cursor. The recreated
APK source captures its new board side before reopening the same continuation.
An inline AI hint stays inline; Back closes the replay and restores its source.

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":20,"padding":8}}}%%
flowchart LR
    Open["Open replay"] -->|pauses| Save["Save replay"]
    Save -->|recreates| Source["Source and lines"]
    Source -->|compares| Match{"Exact match?"}
    Match -->|yes| Restore["Restore cursors"]
    Match -->|no| Drop["Discard replay"]
```

<details>
<summary><strong>Legend · Restoration · source identity and independent cursors</strong></summary>

- `ReplayCheckpoint` validates the source, mode, ordered UCI signatures, branch and cursor bounds.
- `MatchAnalysisView` owns calculation cancellation and exact-line restoration.
- `ChessActivity` and `AnalysisActivity` save small values in instance state; no UI object is retained.

</details>

<details>
<summary><strong>References — source and checks</strong></summary>

- [ReplayCheckpoint.java](../../chess-core/src/main/java/ro/atf/chess/match/storage/ReplayCheckpoint.java)
- [QuestReplayTest.java](../../atf-tests/src/test/java/ro/atf/chess/puzzle/QuestReplayTest.java)

</details>


## Rules and puzzles

- [`chess-rules.yaml`](../../chess-core/src/main/resources/chess-rules.yaml) declares piece vectors, sliding or jumping movement, pawn direction, captures, promotion, and the setup for both types of castling. The engine applies obstacles, alternating turns, king safety, and expiry of en passant rights. The safety conditions remain mandatory when loading the standard profile.

- [`tactical-analysis.yaml`](../../chess-core/src/main/resources/tactical-analysis.yaml) limits the horizon to at most three plies. The in-game message uses two, starting with the opponent's reply. Each side chooses its own best continuation. Checkmate takes precedence, stalemate scores zero, and other positions are compared by material at the end of the line. The displayed gain is the material difference from the position after the player's attempt. Scores tied at this horizon stay in one group, and UCI ordering determines the displayed line. Repetition, the no-capture or pawn-move rule, and positional evaluation require an analysis with history and a longer horizon.

- [`quests.yaml`](../../chess-core/src/main/resources/quests.yaml) stores the FEN position, UCI solution, and theme of each puzzle. The set has 500 positions, 250 with each color to move. The catalog includes compositions with castling mate, en passant, promotion to a knight, and defense while in check.

| ID | Hint | Solution |
|---|---|---|
| `mate-101` | Bishop on `h6` | `Nd2#` answers the black rook's check and opens the h-file for White's queen. |
| `mate-102` | Pawn on `h3` | `hxg4#` captures the checking knight and clears the h-file for White's rook. |

- [`mate-in-two.yaml`](../../chess-core/src/main/resources/mate-in-two.yaml) has 300 positions with a single first move that forces mate. After that move, the app plays the reference defense and accepts any legal mate from the resulting position. Hints follow the current move, and the explanation shows the full line. [Selection and provenance](quest-curation.md#mate-in-two-moves)

- [`mate-in-three.yaml`](../../chess-core/src/main/resources/mate-in-three.yaml) contains 200 positions with mate in exactly three and a single winning first move. The game applies the two reference defenses, shows how many moves remain after the first defense, and accepts any legal mate on the last move. [Selection and provenance](quest-curation.md#mate-in-three-moves)

- [`tactics.yaml`](../../chess-core/src/main/resources/tactics.yaml) adds 100 positions with a single move that wins material within the chapter's horizon. The selection covers forks, pins, discovered attacks, and deflections.

## Analysis board

Open **Study → Analysis board** to explore both colors. Use the magnifier next to a game’s history to study the position currently displayed, with that game’s moves available for navigation.

A fresh board starts from the initial position. On Web, reopening the standalone board can restore its own saved study. A study opened from a game keeps the source game separate.

### Follow a line and return

With **AI analysis** enabled, tap the lightbulb. Open the line label below the board, choose a variation and use the replay arrows. Use **Back** from the replay to return to the study position.

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":20,"padding":8}}}%%
flowchart LR
    accTitle: Return from a replay to the same study position
    accDescr: The preview starts at the selected study position. Each line keeps its own replay step. Back returns to the position and history selection that opened the preview.
    Position["Study position"] -->|open| Replay["Open line replay"]
    Replay -->|choose| Cursor["Line and step"]
    Cursor -->|Back| Restored["Same study position"]
```

<details>
<summary><strong>Legend — the study position and the replay step</strong></summary>

- The selected study move stays fixed while you walk through a replay. Each available line remembers its own step for as long as that replay is open.
- Opening theory can offer up to three lines. The label identifies theory or a calculated variation. The theory guide explains which source supplies the line.
- **Back** returns to the same study position and selected history move. To apply a hint, return to the board and tap the marked destination, including for the indicated promotion.

</details>

<details>
<summary><strong>References — lines and return</strong></summary>

- [Theory and fallback](openings.md#opening-theory-hints-on-the-analysis-board) · [Analysis sources](analysis-sources.md#selectable-lines)
- [Replay state checks](../../atf-tests/src/test/java/ro/atf/chess/match/storage/ReplayCheckpointTest.java) · [Web study return](../../web/tests/study/analysis/analysis-study.test.mjs)

</details>

| Action | What you get |
|---|---|
| **Back** from a replay | The position and selected move that opened it. |
| **Reset line** | The position and continuation from when you entered the board. |
| Play a different move from history | A new study continuation from the selected position. |

<details>
<summary><strong>Manual moves, review and saving a study</strong></summary>

- The rows immediately above and below the square show the selected position's captured pieces and material advantage. They use the same owner, silhouettes and fixed space as the AI game. Seeking, flipping and restoring recalculate the rows from the study line; a different hint replay hides them until returning to the study position.

- After resignation or a draw by agreement, the final position remains playable in analysis. Checkmate and automatic endings remain terminal. You can explore from an earlier position.
- In **Analysis board options**, the **AI analysis** checkbox controls the bar, the lightbulb, and **Review all moves**. The report traverses the entire current line, even if the arrows have taken you to an earlier position. It compares White and Black using the graph, move categories, and accuracy. From any move's details you can return to the board or start from the position before the move.
- When the line preserves the moves of a finished game, the same command opens **Game review**, with the player, AI, graph, every move, and the available Elo estimates. If the game has a place in the archive, the report is saved there. An edited branch or a manually played line remains a study by color, with accuracy and categories.
- **Continue as a saved game** keeps the history up to the selected position and uses an empty slot out of ten. Select **Let AI play its moves** for automatic replies. Clear it to play both colors. The game you entered study from keeps its saved state. When all slots are occupied, the board keeps the line open. A continuation that starts with a study prefix retains the graph and accuracy at the end, with Elo unavailable for that line.

- Navigation and manual play for both colors follow the individual analysis flow. [Chess.com Analysis Board](https://support.chess.com/en/articles/8583825-how-do-i-use-the-analysis-board)

</details>

### Analysis board evidence

Run these components to check history, terminal legality, study capacity and Web return. The Web adapter reports the original Node assertions for stale replies, isolated bookmarks, focus return and unavailable storage. Check real rendering or native focus only when that boundary changes.

[Published opening and study evidence](../../artifacts/study/openings-analysis-verification.md)

<details>
<summary><strong>Selectors and Extent comparisons</strong></summary>

<!-- chess-pair: example -->
```text
analysis-history
ro.atf.chess.analysis.AnalysisLineTest#exploresBothColorsFromHistoryAndPreservesTheOriginalCheckpoint(ro.atf.chess.audit.Checks)
Both colors are playable and the divergent move replaces only the study suffix
Previous, next and reset address exact positions
The checkpoint and result of the saved game are unaffected

terminal-study
ro.atf.chess.analysis.AnalysisLineTest#historyKeepsSpecialMoveRightsAndRejectsIllegalOrTerminalPlay(ro.atf.chess.audit.Checks)
An attempted move for the inactive color is rejected
A new move at mate is rejected
Earlier positions in a finished game can start a playable analysis branch

save-study
ro.atf.chess.match.storage.MatchSlotsTest#aStudyContinuationOccupiesOnlyTheFreeSlotAndCannotDisplaceTenGames(ro.atf.chess.audit.Checks)
The continuation takes the tenth place
A full list has no replacement target for a study line

study-web-return
ro.atf.chess.web.study.ChessWebAnalysisStudyTest#analysisStudyUsesMockWorkersWithoutABrowser(ro.atf.chess.audit.Checks)
The script covers session recovery, localized feedback and Analysis board controls
```

</details>

## Game against the computer

- The main menu groups **New game**, **Saved games**, and **Finished games** under **Games**. Puzzles, openings, and the analysis board are in **Study**, and the player's name is in **Profile**. Both game lists open as dedicated screens in the style of the **Puzzles** menu. **Back** stays visible while you scroll and returns to the screen you came from.

### Browse saved and finished games

Games are saved as you play. Open **Saved games** to continue playing, or **Finished games** to revisit a result and its analysis.

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":20,"padding":8}}}%%
flowchart LR
    accTitle: Where your game goes
    accDescr: Each accepted move saves the game. A game in progress reopens from its latest position. After the result is saved, the archive opens the board and history.
    Move["Move played"] -->|saves| Saved["Saved game"]
    Saved -->|reopens| Resume["Resume play"]
    Saved -->|finish| Finished["Finished games"]
    Finished -->|opens| History["Board and history"]
```

<details>
<summary><strong>Legend — save, reopen and continue</strong></summary>

- The app saves the moves, side to play, game settings and board orientation together. Reopening restores the last successful save.
- Finishing the game records the result and moves it to **Finished games** in the same save. Saved games follow creation order. The archive normally lists the newest finishes first.
- Each list holds up to ten games. Continuing from an archived position uses a free slot and preserves the original game and its review.

</details>

<details>
<summary><strong>References — storage and navigation</strong></summary>

- [Match storage](../../chess-core/src/main/java/ro/atf/chess/match/storage/MatchStore.java)
- [Recovery contract](../../atf-tests/src/test/java/ro/atf/chess/match/storage/MatchStoreRecoveryTest.java)
- [Analysis entry and review](game-review.md)

</details>

| To do this | Open | What returns |
|---|---|---|
| Keep playing | **Games → Saved games** | The latest saved position and the turn. |
| Revisit a result | **Games → Finished games** | The result, board and moves. |
| Read or finish the analysis | Game Review for that game | The saved selection or the remaining analysis work. [How Game Review resumes](game-review.md#saving-and-verification) |

- **New game.** The app uses the first empty slot, then an archived slot. If they are all active, setup announces replacement of the oldest saved game.
- **Archive limit.** The eleventh completion evicts the oldest result and its review, bookmark and work journal.
- **Recovery.** Saved games fall back to slot order if their saved order cannot be read. Older entries without a date retain their title and move count.

### Recovering the finished-game list

The archive stores each game's moves and result separately from the list's order. If the order is lost, **Finished games** can still show the games that can be opened.

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":20,"padding":8}}}%%
flowchart LR
    accTitle: How Finished games chooses an order
    accDescr: The list uses a usable saved order or recovers one from readable finished games. The next successful completion saves the selected order with its result.
    Open["Finished games"] -->|checks| Order{"Order usable?"}
    Order -->|yes| List["Show games"]
    Order -->|no| Rebuild["Recover order"]
    Rebuild -->|displays| List
    Rebuild -->|on next finish| Save["Save result and order"]
```

<details>
<summary><strong>Legend — saved order and recovery</strong></summary>

- **Order usable.** Keep the saved sequence when it matches the archive's recognized IDs or the subset whose finished games can still be opened.
- **Recover order.** Use readable finished games, newest finish first. Undated games follow the dated results, and match IDs give entries with the same or missing finish date a stable order.
- **Save result and order.** Browsing reads the archive. The next successful completion commits the result and the selected order together. If the write is refused, the prior snapshot stays available for retry.

</details>

<details>
<summary><strong>References — archive storage and recovery</strong></summary>

- [Archive storage](../../chess-core/src/main/java/ro/atf/chess/match/storage/MatchStore.java)
- [Recovery criteria](../testing/ATF_TestingStrategy.md#choosing-the-test-level)

</details>

### Game flow evidence

[New game](#start-resume-and-navigate) → [Saved games and Finished games](#browse-saved-and-finished-games) → [Game Review](#game-review-and-hints).

Select the component for the rule you are checking. The opening fixture stops after White's reply. Persistence starts from saved checkpoints, a resignation or an already archived result. For device navigation, rendering and process recovery, consult the [platform evidence requirements](../testing/android/ui-promotion.md).

<details>
<summary><strong>Exact JUnit selectors and Extent comparisons</strong></summary>

Open `TEST BODY → Assertions` for the named method in Extent. The line after each selector is the exact comparison label.

<!-- chess-pair: example -->
```text
new-game
ro.atf.chess.match.MatchSetupTest#resumesAfterTheComputersWhiteOpeningForABlackPlayer(ro.atf.chess.audit.Checks)
The same match resumes on the human's Black turn

saved-games
ro.atf.chess.match.storage.MatchStoreRecoveryTest#damagedSavedGameOrderStillLetsThePlayerResumeTheExactGame(ro.atf.chess.audit.Checks)
A new store resumes the same game, position and orientation

finished-games
ro.atf.chess.match.storage.MatchStoreTest#movesCompletedGamesOutOfSavedAfterCommitAndRestart(ro.atf.chess.audit.Checks)
Restart keeps active and finished games in disjoint menus

game-review
ro.atf.chess.match.storage.MatchStoreTest#reopensAnArchivedReviewBookmarkWithoutRewritingTheGameOrReport(ro.atf.chess.audit.Checks)
Reopening with a new store restores the exact branch and step
```

</details>

### Game controls and preferences

- Name and new-game setup are available from the main menu. The game toolbar
  follows the same action inventory on Android and Web.

- The **Let AI play its moves** checkbox sits in the header on the menu row.
  Clear it to play legal moves for both colors. The option is saved separately
  for each game, and selecting it on the AI's turn starts the reply. In the
  history of an active game the checkbox stays visible and disabled. After the
  result, the header shows only the menu. When you switch games, a reply in
  progress is canceled and can be recalculated on return. If you played for
  the AI, analysis shows accuracy and categories for each color, and Elo
  estimates are unavailable for that game.

- The three-line button opens **Game options**. Here you can flip the board,
  return to the **Main menu**, open **Saved games**, and send the current
  position to the **Analysis board**. During play you can offer a draw on your
  turn. The AI declines when it has a material advantage and accepts otherwise.
  **Resign game** asks for confirmation and saves the AI's win. Returning to the
  main menu keeps the game available to resume. In history, navigation,
  orientation, and study controls are available.

- From the main menu, **Puzzles** groups the chapters and their progress. In **Profile**, tap the name to edit or reset it. The name is at most 10 characters and appears at the player's seat, including in a resumed game.

- In the same menu, **Settings** opens the **Română / English** selector. Choose
  the language and tap **Save**. The language changes immediately and is kept
  when you reopen the app. Before the first choice, the app uses the device
  language. The same profile, games, and progress are available in both languages.

### Start, resume, and navigate

- In **New game**, choose White, Black, or Random and the AI level. The game resolves a random choice once and puts the player's color at the bottom. When you play Black, the computer opens as White. Alex plays at Basic, Mira at Advanced, and Atlas at Hard. Basic searches two plies in ordinary positions and three in elementary rook or queen endgames against a king; Advanced searches four. Normal Hard attempts six, starting with 100,000 additional nodes and an adaptive reserve up to 200,000. Explicit repertoire paths retain their configured allowance. A changed final-depth leader retains the previous complete result unless the new result proves a winning mate. In rook endgames Hard can extend by one ply, up to seven, using repetition history and the same active allowance. On equal scores, the engine favors less-visited positions and moves that develop pieces or occupy the center. The reply appears after at least 650 ms. [Policy and Stockfish validation](ai-quality.md)

- Reopen from **Saved games** or let the app resume the active game. If an automatic computer reply is due, it starts again from the saved turn and plays once. Earlier saves restore with White and Basic.

- In an AI game on mobile, the board has the largest side that fits around
  the system bars, player rows, and controls. When analysis is enabled, the
  bar occupies a strip on the left, along the board's full height. History moves
  change the displayed position without moving the board. The lightbulb stays
  next to the arrows, with a touch target of at least 48 dp.
  [Compact RO/EN check](../testing/README.md#analysis-in-the-ai-game)

- Below the game board, the arrows step through every move. Only the selected move appears between them; **Start** names the initial position. Amber marks the first move and turquoise the latest, with matching accessible descriptions. A single move has both cues. On Android, the arrow with a stop returns to the latest move. Controls retain 48 dp touch targets, and earlier positions are locked. A reply added while browsing updates the boundary without replacing the selected position. The Analysis board keeps its separate complete history strip. [Move navigation on Chess.com](https://support.chess.com/en/articles/10328363-how-do-i-use-game-review-on-the-app)

- Select a position in history and tap **Continue from here** below the board. Confirmation preserves the position and the moves leading to it. Moves after the selected position are removed from the saved game. The **Let AI play its moves** checkbox starts the reply when it is the computer's turn. You can also continue from a finished game. A continuation from the archive uses an empty slot.

### Game Review and hints

- **Game review** occupies the app window while it calculates, with **Close** in the header. Scroll through the graph, accuracy, Elo estimates, table, and move list on the same screen. In the table, **Player** is always the first numeric column, including when you play Black. Each category has its own row, with zero when absent. [Game Review reference](https://support.chess.com/en/articles/10328363-how-do-i-use-game-review-on-the-app)

[Analysis diagrams and formulas](game-review.md)

- When the game ends, open **Game review** from **Game options** or below the
  result. With **AI analysis** enabled, the report is available after the first
  move of an ongoing game. The automatic reply waits until you close it.

- Selecting a move in the list or graph synchronizes the board, score, notation,
  and category. The controls let you navigate and jump to the next key moment.
- **Why?** explains the difference between the selected move and the recommendation.
  You can step through both lines with the arrows. The lightbulb shows the next move in the recommended line.
- Archived analysis reopens at the last move, line, and step you viewed.
  **Show on board** returns to the selected position in the game.
- **Try this move again** offers to resume from the preceding position. After confirmation,
  the archived game remains available and the branch uses a separate slot.
- The AI benchmark and Elo estimate appear in the analysis of a finished game when
  applicable. [Analysis and estimation method](game-review.md)

- Select **AI analysis** before starting. The vertical bar reflects the evaluation of the displayed position, including when browsing history. The longer segment indicates the side with the advantage, and flipping the board swaps the ends of the segments. The text shows the positional score in pawn units. `+1.25 · White` favors White, and `−1.25 · Black` favors Black. The bar uses a gradual visual scale: +1 pawn occupies 60%, +4 occupies 75%, and +8 about 83%. Only a mate estimate or a final win fills the track; a draw stays centered. This is an advantage indicator, not a win probability. [Chess.com evaluation convention](https://support.chess.com/en/articles/8379354-computer-evaluation-numbers-on-chess-com)

- Tap the lightbulb in the toolbar below the board for the current recommended line and the first move's arrow. When you control the side to move, tap the indicated destination to play the first move. In history you can consult the line and choose **Continue from here** to play from the displayed position. On the AI's turn you can wait for its reply or clear **Let AI play its moves** to play that move.

- The hint uses the Hard search kernel, regardless of the opponent's level.
  Initial search, tactical exchanges, and comparison share a ceiling of 200,000
  nodes. Up to 150,000 of those nodes compare alternatives at a common depth.
  The lightbulb cycles through up to three lines within 0.25 pawns of the leader.
  The search evaluates captures and recaptures before ranking these lines.
  For a proved mate, the lines have the same result and distance.
  [AI evaluation](ai-quality.md)

- After using the lightbulb, **View line** opens the board at the position you
  were viewing. The first forward arrow plays the recommendation and the second
  shows the reply. Playback follows the exact continuation that was evaluated,
  including its verified exchanges, and does not add a move after ranking.
  The starting score, final score, and difference appear below the board from
  the perspective of the side originally to move. An advantage can come from
  positional evaluation, and checkmate and stalemate have their own results.
  The arrows step through all available plies.

- Calculated hints and opening theory use the same full-screen replay surface
  on Android. The board and arrows keep their bounds while details scroll below.
  Each line retains its own step when you switch between alternatives.

- The first lightbulb variation and the recommended line agree. Tapping the
  destination plays the exact marked move. **Back to position** restores the
  cursor and hint, including on the manual board. Changing the position and
  ending the game hide the hint. The **AI analysis** option persists on resume.

### Material and outcomes

- Captured pieces and +N material advantage follow the displayed ply, including in history and after reopening. Android keeps each tray with its player name; Web keeps fixed-height trays directly above and below the board. Both rows follow seat ownership when the board flips, group duplicate pieces with a count, and reserve their height when empty so the board does not shift. [Chess.com display reference](https://support.chess.com/en/articles/8708638-how-can-i-see-the-captured-pieces-and-material-count)

- The engine applies castling, en passant, and promotion choice. The game ends at checkmate, stalemate, common insufficient-material configurations, the fifth occurrence of the position, or 75 moves by each side without a capture or pawn move. Draw claims are part of the competition rules. [FIDE Laws of Chess](https://handbook.fide.com/chapter/e012023)

## Difficulty and progress

Every chapter remembers which puzzle you opened. The progress bar shows how many puzzles in the current chapter are solved.

### Resume a puzzle

Open the same chapter in **Puzzles**. The app restores the puzzle you last opened and the position you reached.

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":20,"padding":8}}}%%
flowchart LR
    accTitle: How a chapter reopens its saved puzzle
    accDescr: The chapter restores the saved puzzle and stage. If an opposing reply was pending, the app applies it once before you play again.
    Chapter["Reopen chapter"] -->|restores| Saved["Saved position"]
    Saved -->|checks| Pending{"Reply pending?"}
    Pending -->|yes| Reply["Play the reply"]
    Pending -->|no| Board["Return to board"]
    Reply -->|once| Board
```

<details>
<summary><strong>Legend — what reopening restores</strong></summary>

- **Same puzzle.** The stored ID identifies the puzzle even when its number changes. If a puzzle was retired, the chapter tries its first unsolved puzzle, then the first puzzle if all are solved.
- **Same stage.** An unfinished puzzle returns to its last saved position. If the opponent's reply was pending, the delay starts again in the foreground and the reply is applied once.
- **Same finish.** A solved puzzle shows the finishing move stored for that attempt. Older or incompatible finishes use the reference line. The hint button resets to the first tier for an unfinished puzzle when it reopens.

</details>

<details>
<summary><strong>References — puzzle identity and restoration</strong></summary>

- [Saved puzzle store](../../chess-core/src/main/java/ro/atf/chess/puzzle/progress/QuestStore.java) · [Stage restoration](../../atf-tests/src/test/java/ro/atf/chess/puzzle/QuestStepTest.java)
- [Stable puzzle IDs](../../chess-core/src/main/resources/quest-retired.yaml) · [Restoration tests](../../atf-tests/src/test/java/ro/atf/chess/puzzle/progress/QuestStoreTest.java)

</details>

### Save progress and points

Progress saves as you play. A correct intermediate move saves the stage. Completing the puzzle saves the finished position and its award together.

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":20,"padding":8}}}%%
flowchart LR
    accTitle: When a puzzle saves progress and points
    accDescr: A correct intermediate move commits the stage. A completed solution records the finish and points together. The next puzzle becomes available after a successful save if the chapter has one.
    Move["Accepted move"] -->|no| Finished{"Goal reached?"}
    Finished -->|not yet| Stage["Save stage"]
    Finished -->|yes| Save["Save solve and points"]
    Save -->|unlocks| Next["Next puzzle"]
```

<details>
<summary><strong>Legend — what is written to storage</strong></summary>

- The app keeps each puzzle’s ID and latest accepted stage, plus the chapter selection. A refused write leaves the previous saved position available.
- The first successful finish saves the played ending, solved ID and points together. Reviewing or reopening the solution preserves the original award.
- The chapter bar counts solved IDs in the current catalog. It shows goals at 5, 15, 30, 50 and 75 where applicable, plus chapter completion. **Next** stays in the same chapter when another puzzle is available.

</details>

<details>
<summary><strong>References — progress and rewards</strong></summary>

- [Progress and goals](../../chess-core/src/main/java/ro/atf/chess/puzzle/progress/QuestProgress.java) · [Reward rules](../../chess-core/src/main/java/ro/atf/chess/puzzle/progress/QuestRewards.java)
- [Puzzle verification](../testing/engine/puzzles/verification.md#puzzle-progress)

</details>

<details>
<summary><strong>Catalog order and milestones</strong></summary>

- Mate in 1 starts with the bishop checkmate and continues in strictly increasing internal score order. The YAML profile sets weights for the number of legal moves, deceptive checks, unique defenses, special moves, and mate starting from check. The derived order is loaded from `quest-order.yaml`. Mate in 2 and Mate in 3 follow the ratings in their catalogs, and Tactics follows the `difficulty` field. [YAML profile](../../chess-core/src/main/resources/quest-difficulty.yaml) · [Catalog maintenance](quest-curation.md#configuring-the-chapters)
- A solved ID from an older save still contributes its base points when the original award is unavailable. The active chapter total counts IDs that are still in the catalog. Retired IDs remain in save history.
- [Chess rules and starting position](https://handbook.fide.com/chapter/e012023)

</details>

## Header and navigation

Back sits beside the title; contextual options stay at the right. The same contract applies to chapters, saved games, openings and replay. Move controls remain centered without changing board or cursor state. [Shared policy and checks](../testing/README.md#shared-screen-chrome)
