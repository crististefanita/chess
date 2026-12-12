# How Game Review is calculated

## Overview

Game Review shows what was played, what the engine recommends and how the evaluation changed. Android and Web retain the game, its report and its review position in their local storage.

| I want to… | Start here |
|---|---|
| Review a finished game | Open it in **Finished games**, then choose its analysis. [Reopen a saved report](#saving-and-verification) |
| Continue a calculation after closing or restarting | Open Game Review for the same game. [Resume the calculation](#persistent-per-move-work) |
| Revisit a moment in an ongoing game or study | Enable **AI analysis** for a game with moves, or choose **Review all moves** on the study board. [Navigate the review](#review-navigation-and-recommended-lines) |

<details>
<summary><strong>References — calculations and provenance</strong></summary>

- [Stockfish Lite provider](../../web/stockfish.md) owns comparison provenance, the evaluation bar and the selected-move graph. Legacy reports retain the source that produced them.
- [Analysis sources](analysis-sources.md) explains the separate opening references and static replay evaluation. [GameReview.java](../../chess-core/src/main/java/ro/atf/chess/review/GameReview.java) owns grades, accuracy and the two lines. Eligible finished matches can include Elo.

</details>

## From match to report

The report uses a completed comparison between the best and played moves at each position. The archive can store the completed report beside the result.

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":20,"padding":8}}}%%
flowchart LR
    accTitle: From a game to its review
    accDescr: Review prepares comparisons from the recorded moves. Complete comparisons feed the report, which can be saved against the exact finished game.
    Move["Recorded moves"] -->|provides| Work["Compare choices"]
    Work -->|collects| Pairs["Complete comparisons"]
    Pairs -->|builds| Report["Review report"]
    Report -->|attaches| Archive["Finished game"]
```

<details>
<summary><strong>Legend — what becomes a report</strong></summary>

- A game in progress or a study can be reviewed after one recorded move. An active game uses **AI analysis**.
- Every complete comparison ties the played and recommended moves to the same history, engine and completed depth.
- The report calculates grades and accuracy. An eligible finished match adds Elo. The archive saves the report only for its matching finished game.

</details>

<details>
<summary><strong>References — source and checks</strong></summary>

- [StockfishReviewJournal.java](../../chess-core/src/main/java/ro/atf/chess/review/persistence/StockfishReviewJournal.java)
- [ReviewIncrementalPersistenceComponentTest.java](../../atf-tests/src/test/java/ro/atf/chess/review/persistence/ReviewIncrementalPersistenceComponentTest.java)

</details>

- The ECO index identifies the last named position, including positions reached by transposition. It separately marks the move prefix that actually follows a book line. A move in that prefix receives the **Book** grade only if its loss against the recommendation is below 100‰. [ECO index](../../chess-core/src/main/java/ro/atf/chess/opening/book/OpeningIndex.java)

## Evaluating a ply

- **Stockfish comparisons.** Before each played move, retain the full initial FEN and history. Compare the free recommendation and, when different, the constrained played root at their highest common completed depth under the same engine build and resource policy. Only exact completed rows qualify; an incomplete batch, missing comparison or illegal PV prevents a completed review. Preserve raw CP/mate, WDL, actual nodes, selective depth and time. A requested node cap is not the work reported by a branch, and PV length is not completed depth or strength. Android must satisfy this same contract before qualification; failure must not invoke Native analysis.

- **Native legacy scope.** A ply is a move by one side. The original analyzer identifies root moves that immediately lead to an automatic draw by material, repetition or the quiet-move counter. It compares both roots at one completed depth, starting at three plies and attempting six with a tactical extension and an ordinary allowance of 85,000 additional nodes. Exhaustion retains the previous completed result. These native settings and the formula below describe historical/native evidence, not the Stockfish policy. [Search](../../chess-core/src/main/java/ro/atf/chess/engine/analysis/TacticalAnalysis.java) · [Configuration](../../chess-core/src/main/resources/game-review.yaml)

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":20,"padding":8}}}%%
flowchart LR
    History["Exact history"] -->|replays| Pair["Best and played"]
    Depth["Common depth"] -->|qualifies| Pair
    Pair -->|compares| Loss["Loss"]
    Loss -->|classifies| Grade["Move grade"]
    Grade -->|filters| Accuracy["Accuracy"]
    Pair -->|plots White| Plot["Played score"]
```

<details>
<summary><strong>Legend — how the scores flow</strong></summary>

- Both roots use the same completed depth and provider. The loss drives classification.
- Accuracy excludes book and forced moves. The graph displays the played score from White's perspective.

</details>

<details>
<summary><strong>References — source and checks</strong></summary>

- [GameReview.java](../../chess-core/src/main/java/ro/atf/chess/review/GameReview.java)
- [game-review.yaml](../../chess-core/src/main/resources/game-review.yaml)

</details>

- Native legacy scores are relative to the side to move and use the following local conversion. Stockfish WDL diagnostics instead use `W + D/2` in per mille for that same side; retain raw CP/mate when WDL saturates. Visible evaluation is normalized to White once, independently of board orientation. A Stockfish mate estimate is not a native `CoachingProof` or an exhaustive proof, and no such certificate is invented.

```text
points(cp) = round(1000 / (1 + exp(-cp / 220)))
loss = max(0, points(recommendation) - points(played move))
```

- For example, if the recommendation scores +220 cp and the played move scores 0 cp, the values are 731‰ and 500‰. The loss is **231‰**. On the graph, 500‰ means balance. For a move by Black, the plotted value is `1000 − points(played move)`, so the upper side always favors White. The first point uses the evaluation of the recommendation in the starting position. [Calculation and graph](../../chess-core/src/main/java/ro/atf/chess/review/GameReview.java) · [Android display](../../android/app/src/main/java/ro/atf/chess/android/review/GameReviewDialog.java)

- In native legacy positions from the verified repertoire, the report recommends the repertoire reply and evaluates both lines at the same completed depth. A proven terminal line or automatic draw at the root keeps priority. If the local evaluation of the played move exceeds the recommendation score, the loss stays zero. External comparisons preserve both actual free/constrained scores, including finite-search selectivity differences. [Repertoire](../../chess-core/src/main/resources/ai-repertoire.yaml)

- The native legacy analyzer may use its separately accounted `CoachingProof` reserve. Its ceiling and incomplete status remain separate from the ordinary budget and inherited H3 bootstrap. External Stockfish observations retain their own provenance and work instead. Retain the applicable source's complete receipt after restart. [Native reserve contract](ai-quality.md#dynamic-coaching-frontier)

## Grades and accuracy

- The engine checks the rules in the order below. The first applicable rule determines the grade. The table shows the default thresholds from the `classification` section of [game-review.yaml](../../chess-core/src/main/resources/game-review.yaml). Governance tests verify the values, integer units, and threshold order. Previously saved reviews retain their original result. All moves appear in the table, and the player's column remains the first numerical column when they play Black.

| Order | Grade | Condition |
|---|---|---|
| 1 | Book | In the ECO prefix, with a loss below 100‰. |
| 2 | Forced | There is only one legal move. |
| 3 | Brilliant | Score at least equal to the recommendation, depth of at least 4, played score of at least 550‰, and an accepted sacrifice of at least 200 cp in the reply found. Also requires an advantage of at least 100‰ over the estimated alternative or a single proven mate in the search. |
| 4 | Tactically excellent | Score at least equal to the recommendation, depth of at least 4, an advantage of at least 100‰ over the alternative, and a crossed engine evaluation threshold. The recommendation reaches at least 750‰ with the alternative below 700‰, or at least 450‰ with the alternative below 400‰. |
| 5 | Best | The internal score for the move reaches at least the recommendation score. |
| 6 | Missed opportunity | The opponent just lost at least 100‰, the recommendation reaches at least 750‰, and the played move scores at most 550‰. |
| 7–11 | Blunder, mistake, inaccuracy, good, excellent | The thresholds are ≥200‰, ≥100‰, ≥50‰, ≥20‰, and below 20‰, respectively. |

- Accuracy is calculated separately for each side from losses on moves with a choice. Book and forced moves are excluded.

```text
accuracy = round(100 - total losses / (10 × number of moves with a choice))
```

- With two eligible moves losing 231‰ and 50‰, the rounded accuracy is **86%**. With no eligible moves, the field remains blank. [Classification and aggregation](../../chess-core/src/main/java/ro/atf/chess/review/GameReview.java)

## How Elo is estimated

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":20,"padding":8}}}%%
flowchart LR
    A["AI reference rating"] -->|anchors| E["Elo estimate"]
    B["Match result"] -->|informs| E
    C["At least 10 decisions"] -->|enables| E
    E -->|produces| D["Value and interval"]
    H["Moves played for AI"] -->|limits| F["Accuracy and grades"]
```

<details>
<summary><strong>Legend — eligibility for an Elo estimate</strong></summary>

- The configured opponent rating and the match outcome supply the estimate after ten decisions with a choice.
- Playing for the opponent limits the result to positional review. The report keeps the accuracy and grades.

</details>

<details>
<summary><strong>References — source and checks</strong></summary>

- [GameReviewPolicy.java](../../chess-core/src/main/java/ro/atf/chess/review/GameReviewPolicy.java)
- [GameReviewTest.java](../../atf-tests/src/test/java/ro/atf/chess/review/GameReviewTest.java)

</details>

- Estimated Elo uses the outcome and the reference rating of the AI profile. For the player, `s` is 1 for a win, 0.5 for a draw, and 0 for a loss. The formula applies after at least ten moves with a choice.

```text
p = (1 + s) / 3
Elo difference = round(400 × log10(p / (1 - p)))
estimate = reference Elo + Elo difference
```

- The single result updates a uniform expected-score distribution to `Beta(1 + s, 2 − s)`. The display adds the Elo differences from the 5% and 95% quantiles to the ends of the AI reference interval. For example, a loss against **Advanced**, with a reference of 1461 and enough decisions, yields **≈1341 (549–1900)**. The interval reflects how little information a single match provides. The AI reference comes from the local calibration protocol with Stockfish. [External calibration](ai-quality.md#external-anchor-results) · [Configuration](../../chess-core/src/main/resources/game-review.yaml)

## Saving and verification

Open the same game from **Finished games**. A usable report opens at the saved selection. If the report is missing or incompatible, Game Review prepares it from the archived moves.

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":20,"padding":8}}}%%
flowchart LR
    accTitle: Reopen the analysis of a finished game
    accDescr: The archive opens either the saved compatible report or prepares a report using the original game. A valid bookmark restores the selected move and line step.
    Game["Finished game"] -->|checks| Report{"Usable report?"}
    Report -->|yes| Bookmark["Restore selection"]
    Report -->|no| Prepare["Prepare report"]
```

<details>
<summary><strong>Legend — report and bookmark</strong></summary>

- **Report.** The archived report contains scores and lines for the exact saved game. A damaged or incompatible report is prepared again from that game's moves.
- **Bookmark.** The last successful save remembers the selected move, line, step and whether **Why?** was open. A missing or unreadable bookmark opens at the final position. A saved line or step the report can no longer show falls back to the played position.
- **Back from Why?** Closing the explanation retains the selected move. Starting a new game from an archived move keeps the original game and report.

</details>

<details>
<summary><strong>References — archive and bookmark</strong></summary>

- [Match archive](../../chess-core/src/main/java/ro/atf/chess/match/storage/MatchStore.java) · [Web archive controller](../../web/src/main/web/game-review.mjs)
- [Archive tests](../../atf-tests/src/test/java/ro/atf/chess/match/storage/MatchArchiveTest.java) · [Bookmark tests](../../atf-tests/src/test/java/ro/atf/chess/review/GameReviewSessionTest.java) · [Game and history checks](../testing/README.md#game-and-history)

</details>

## Review navigation and recommended lines

Choose a move from the list, graph or arrows. **Why?** shows the played and recommended lines from the same starting position. **Back** returns to the selected move.

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":20,"padding":8}}}%%
flowchart LR
    accTitle: Navigate a reviewed move and its lines
    accDescr: One selected move drives the board and report. Opening a line preserves the selected move and remembers the replay step.
    Controls["List, graph, arrows"] -->|select| Cursor["Review cursor"]
    Cursor -->|synchronizes| View["Board and report"]
    Cursor -->|opens| Replay["Compared lines"]
    Replay -->|restores| Cursor
    Replay -->|saves| Bookmark["Resume bookmark"]
```

<details>
<summary><strong>Legend — review cursor and lines</strong></summary>

- The list, graph and arrows select one shared cursor. Board, report and marker follow it.
- Line replay retains the source move and step. Back returns to the selected move.

</details>

<details>
<summary><strong>References — source and checks</strong></summary>

- [GameReviewSession.java](../../chess-core/src/main/java/ro/atf/chess/review/GameReviewSession.java)
- [GameReviewGraphParityTest.java](../../atf-tests/src/test/java/ro/atf/chess/review/GameReviewGraphParityTest.java)

</details>

<details>
<summary><strong>Display, controls and explanation details</strong></summary>

- Game Review measures usable window space after accounting for the header and system areas. In portrait, the board is the largest square that leaves room for the controls and the start of the scrollable report. In a wide window, the report moves to the side when it stays readable and the board can grow. The cursor, hint, and opening name may change without moving the board.

- The arrows move by one ply, and **Next key moment** jumps to the next marked position. The list and graph support direct selection. The board, notation, grade, scores, and graph marker follow the same cursor. The arrows are disabled at the endpoints. The toolbar uses 48 dp targets and accessible labels in Romanian and English. In very narrow windows, the toolbar scrolls horizontally. Score details, graph, accuracy, Elo, comparison, and the move list scroll together.

- Plotted points and touches use the same horizontal projection, including the graph insets. Tapping selects the nearest ply and synchronizes the marker, board, and highlight in the move list. The starting position has no list row. A tap in the margins selects the starting or ending position. The accessibility action for a row scrolls directly to the requested move, including in a long match.

- The identified opening name appears when the review opens. The first navigation action or line activation removes it from the report. **Opening details** in the actions menu shows the name and ECO code on demand.

- The lightbulb opens the recommended line directly in Game Review. For a move that loses score, **Why?** opens the same full-screen window as Opening Theory. The board and arrows remain fixed, and the explanation scrolls separately. **After move** and **Recommended** both start at the position before the selected move. The first move in **After move** is the one played in the match, and the continuation includes the calculated replies. **Back** restores the selected move and returns the graph and list to their previous positions. [Opening theory on the analysis board](openings.md#opening-theory-hints-on-the-analysis-board)

- For a move that loses score, the explanation uses lines validated against the rules and position history. In the `g4` example, the played line shows `…Qh4#`. For mate by promotion, the explanation names the piece that reached the last rank. For material, it compares branches at the same step count and names the capture that causes the greatest loss still present at the end of the comparison. The net deficit describes the whole comparison. When the recommended branch proves a missed material gain at the same horizon, the explanation names the capture and the value that remains after the defense. When tactical proof is unavailable, the explanation shows the played evaluation, the recommended evaluation, and their common depth from the side-to-move perspective. An illegal cached line remains unavailable. [Move check](../../atf-tests/src/test/java/ro/atf/chess/review/GameReviewTimelineTest.java)

- In the actions menu, **Show on board** closes Game Review and sets the active cursor to the selected ply. **Try this move again** asks for confirmation before continuing from the previous position for the player's moves, or for either side in study. Cancellation or a lack of free slots keeps the analysis on the current line and step. Confirmed continuation from the archive opens a new match from the original prefix.

- `GameReviewTimeline` validates each move and side against the source. `GameReviewLayout` chooses the geometry from measured dimensions. Component checks and the Android flow verify synchronization, line navigation, and preservation of the match. [Sanity and Extent](../testing/README.md#game-and-history)

</details>

<a id="measured-review-limitations"></a>
## Limits of the review

A legal replay verifies the moves in the displayed line. Classification also depends on the scores and policy used by that report. A change to a hint and a change to review grading require separate checks. [Review comparisons](../testing/engine/hard-hint-study.md) · [Analysis sources](analysis-sources.md)

## Persistent per-move work

If the calculation stops, reopen Game Review for that game. The engine starts with the comparisons it can verify from the saved journal and searches only the missing moves.

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":20,"padding":8}}}%%
flowchart LR
    accTitle: Resume an interrupted Game Review calculation
    accDescr: Restore the compatible saved comparisons. Search and save the missing ones. Build the report when all comparisons are available. An already complete journal skips the search.
    Game["Same game and engine"] -->|checks| Journal["Verified journal"]
    Journal -->|has gaps| Missing["Missing comparisons"]
    Journal -->|all ready| Report["Complete report"]
    Missing -->|saves all| Report
```

<details>
<summary><strong>Legend — what survives an interruption</strong></summary>

- The journal keeps complete best/played comparisons in order. It checks the original position, move history, engine version and options. A branch keeps the common part of the history and recalculates the changed moves.
- The app reports progress after the write succeeds. A refused write leaves the last saved work available for retry. A worker from a replaced game cannot attach results to the replacement.
- When all comparisons are ready, the report uses them without new searches. The bookmark from the archived report controls where reading resumes.

</details>

<details>
<summary><strong>References — recovery and replay</strong></summary>

- [Android journal and restart checks](../testing/android/apk-review.md#incremental-work) · [Web review journal](../../web/game-review.md#resuming-an-archived-match-review)
- [Stockfish persistence test](../../atf-tests/src/test/java/ro/atf/chess/review/persistence/StockfishReviewPersistenceComponentTest.java) · [Web progress tests](../../web/tests/review/review-progress.test.mjs)
- [Published persistence evidence](../../artifacts/game-review/persistence-verification.md)

</details>

<details>
<summary><strong>Storage, engine identity and scheduling</strong></summary>

- **Storage.** Android writes `stockfish-work` through MatchStore. Web uses a separate Lite journal beside the game ledger. The most complete compatible journal stays saved. Archive eviction removes the game and its stored work. [ReviewJournal](../../chess-core/src/main/java/ro/atf/chess/review/persistence/ReviewJournal.java) · [StockfishReviewJournal](../../chess-core/src/main/java/ro/atf/chess/review/persistence/StockfishReviewJournal.java)
- **Evidence.** Each comparison retains the legal lines, common depth and source-specific work. Native retains actual proof and policies, while Stockfish retains its build, options, score and reported work. Explicit Stockfish reanalysis replaces the report and resets its bookmark under the same game ID and history.
- **Scheduling.** The background collector combines quick updates. The final request joins work already in progress. Closing the Android review stops its calculation. The separate study-board review runs on demand. [Reuse checks](../testing/README.md#analysis-reuse-components)

</details>
