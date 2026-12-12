# Openings

## Overview

Open **Study → Openings** to practice an annotated lesson. To explore your own position or compare continuations, use the Analysis board.

[Choose a lesson](#choose-a-lesson) · [Browse lesson history](#browse-lesson-history) · [Follow a line on the Analysis board](README.md#follow-a-line-and-return)

## Choose a lesson

Choose a lesson and the side you want to play. The chosen color sits at the bottom, and the app plays the replies from the lesson.

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":20,"padding":8}}}%%
flowchart LR
    accTitle: From the opening catalog to the lesson
    accDescr: Choose a line and play as White or Black. Play the move shown in the lesson and follow the reply on the board.
    Openings["Openings"] -->|choose| Lesson["Choose lesson"]
    Lesson -->|pick a side| Side["White or Black"]
    Side -->|start| Play["Play the lesson"]
```

<details>
<summary><strong>Legend — play the lesson</strong></summary>

- The heading gives the opening and variation. The text below the board explains the move and the plan it serves.
- Play the taught move on the board to get the catalog reply. A legal move from another variation keeps the current step. The forward arrow can play the next lesson move. If the reply is paused, use the arrow again or choose **Resume lesson**.
- **Lesson hint** marks the piece. **Show move** adds the arrow and explains the taught move. Tap the marked destination to play it.

</details>

<details>
<summary><strong>References — lesson and source</strong></summary>

- [Lesson state](../../chess-core/src/main/java/ro/atf/chess/opening/study/OpeningLesson.java) · [Opening lesson tests](../../atf-tests/src/test/java/ro/atf/chess/opening/study/OpeningLessonTest.java)
- [Web lesson controls](../../web/src/main/web/study-openings.mjs)

</details>

<details>
<summary><strong>Lessons and their plans</strong></summary>

| Lesson | Position studied | Key idea |
|---|---|---|
| Italian Game | Giuoco Pianissimo, C54 | Support the center with c3 and d3, develop the pieces, and castle. [Chess.com](https://www.chess.com/openings/Italian-Game) |
| Ruy Lopez | Closed Variation with 6.d3, C84 | Put pressure on the c6 knight and reinforce the e4 pawn. [Chess.com](https://www.chess.com/openings/ruy-lopez-opening) · [C84 line in the Lichess catalog](https://github.com/lichess-org/chess-openings/blob/master/c.tsv#L1193) |
| Caro–Kann Defense | Advance, Short Variation, B12 | Develop the bishop before e6, then attack the base of the pawn chain as Black. [Chess.com](https://www.chess.com/openings/Caro-Kann-Defense-Advance-Variation) · [Short Variation in the Lichess catalog](https://github.com/lichess-org/chess-openings/blob/master/b.tsv#L302) |
| Queen's Gambit Declined | Orthodox Defense, D63 | Black supports d5 and develops the kingside pieces. [Chess.com](https://www.chess.com/openings/Queens-Gambit-Declined-Orthodox-Defense) |
| Sicilian Defense | Najdorf Variation, B90 | Trade the c-pawn for the d-pawn and control b5 with a6. [Chess.com](https://www.chess.com/openings/Sicilian-Defense-Open-Najdorf-Variation) |
| Scotch Game | Blackburne Attack, C45 | Open the center quickly and pressure the d4 knight. [Chess.com](https://www.chess.com/openings/Scotch-Game) · [Blackburne line in Lichess](https://github.com/lichess-org/chess-openings/blob/master/c.tsv#L753) |
| French Defense | Advance Variation, C02 | White gains space on e5, and Black attacks the base on d4 with c5. [Chess.com](https://www.chess.com/openings/French-Defense-Advance-Variation) · [6.a3 line in Lichess](https://github.com/lichess-org/chess-openings/blob/master/c.tsv#L60) |
| Scandinavian Defense | Classical Variation, B01 | Develop with tempo against the queen and free the bishop with Bf5. [Classical line in Lichess](https://github.com/lichess-org/chess-openings/blob/master/b.tsv#L95) |
| London System | Against the fianchetto, A48 | Play Bf4 before e3 and develop so both sides can castle. [Chess.com](https://www.chess.com/openings/London-System) · [Be2 line in Lichess](https://github.com/lichess-org/chess-openings/blob/master/a.tsv#L642) |
| English Opening | Four Knights and fianchetto, A29 | Control d5 with the c-pawn and respond to the central break before White castles. [Nb6 line in Lichess](https://github.com/lichess-org/chess-openings/blob/3ba6b20d31b2e6125cb0e6a2e792f400717d9d39/a.tsv#L453) |
| Catalan Opening | Open Catalan, Classical Line, E05 | Develop the bishop on g2 and castle before deciding how to recover the c4 pawn. [Classical line in Lichess](https://github.com/lichess-org/chess-openings/blob/3ba6b20d31b2e6125cb0e6a2e792f400717d9d39/e.tsv#L17) |
| Nimzo-Indian Defense | Classical Variation, Keres Defense, E32 | Black pins the c3 knight, and White prepares to recapture with the queen to preserve the pawn structure. [Keres line in Lichess](https://github.com/lichess-org/chess-openings/blob/3ba6b20d31b2e6125cb0e6a2e792f400717d9d39/e.tsv#L169) |
| Alapin Sicilian | Barmen Defense, Modern Line, B22 | White prepares d4 with c3, and Black replies early with d5. [Barmen line in Lichess](https://github.com/lichess-org/chess-openings/blob/3ba6b20d31b2e6125cb0e6a2e792f400717d9d39/b.tsv#L451) |
| King's Indian Defense | Aronin–Taimanov Variation, E97 | Study White's broad center, Black's e5 counterattack, and the closed position after d5. [Aronin–Taimanov line in Lichess](https://github.com/lichess-org/chess-openings/blob/master/e.tsv#L358) |

</details>

## Browse lesson history

Use the arrows above the board or tap the progress indicator to revisit a played position. Use **Back** to return to the current lesson step. Choose **Play from here** when you want to practice again from the earlier position.

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":20,"padding":8}}}%%
flowchart LR
    accTitle: Review a played position and choose where to continue
    accDescr: History shows an earlier position and freezes the pending reply. Back returns to the current lesson position. Play from here restarts practice from the selected position.
    Lesson["Lesson in progress"] -->|browse| History["Played position"]
    History -->|Back| Current["Current lesson step"]
    History -->|play from here| Restart["Practice from here"]
```

<details>
<summary><strong>Legend — two ways to return</strong></summary>

- The history cursor shows one ply and its explanation. An earlier position pauses the pending reply and prevents live play while you browse.
- **Back** returns to the current lesson position and preserves the moves already played. **Play from here** keeps the moves through the displayed position and lets you practice from there.
- At the end, revisit the line with the arrows or start the lesson again.

</details>

<details>
<summary><strong>References — lesson history</strong></summary>

- [Opening lesson state](../../chess-core/src/main/java/ro/atf/chess/opening/study/OpeningLesson.java) · [History and replay checks](../../atf-tests/src/test/java/ro/atf/chess/opening/study/OpeningLessonTest.java)

</details>

<details>
<summary><strong>Lesson controls and calculated analysis</strong></summary>

- Within the same window, the board keeps its position and size as you step through moves. The progress indicator and buttons reserve their height, and **Lesson hint**, **Resume lesson**, and **Play from here** share the same space.

- **AI analysis** evaluates the displayed position, including positions in history and at the end of the lesson. The score, bar and first recommendation appear together from one completed analysis. The monochrome lightbulb uses the AI game’s active green tint and cycles through its available continuations without starting another search. Hiding and showing AI at the same position reuses that result; changing position clears it, and a late result cannot replace the new frame. Lesson guidance keeps its own highlighted move. When the AI suggestion matches your lesson move, you can play it by tapping the destination. A different suggestion is labeled as an AI variation. [AI hint policy](ai-quality.md)

</details>

## Opening flow evidence

Use the same lesson, color and history step when comparing the JVM and Web flows. Check the original Extent assertion rows for the affected control. [Platform qualification](../testing/android/ui-promotion.md)

[Published opening and study evidence](../../artifacts/study/openings-analysis-verification.md)

<details>
<summary><strong>JUnit selectors and Extent comparisons</strong></summary>

<!-- chess-pair: example -->
```text
opening-lesson
ro.atf.chess.opening.study.OpeningLessonTest#onlyTheAuthoredMoveStartsTheLessonReply(ro.atf.chess.audit.Checks)
A legal alternative cannot advance the lesson
The authored move commits the first position
The authored move makes the scripted reply available

lesson-hint
ro.atf.chess.opening.study.OpeningLessonTest#lessonHintCuesRevealThePieceThenTheAuthoredMove(ro.atf.chess.audit.Checks)
The first lesson hint reveals only e2
Show move reveals the e2 to e4 arrow

lesson-replay
ro.atf.chess.opening.study.OpeningLessonTest#reviewingPausesPendingRepliesAndReplayingStartsAtTheSelectedPosition(ro.atf.chess.audit.Checks)
A reviewed position requires explicit replay
A queued reply cannot fire while reviewing
Replaying from the middle preserves the selected two-move prefix
The learner can replay Nf3 from the restored prefix
```

</details>

## Lesson configuration

- **Order and identity.** The order in `openings.yaml` sets menu order. Each lesson has a stable ID, an ECO code, an HTTPS source, and a title, a variation, and a plan in Romanian and English.
- **Moves and ideas.** In `line`, each step contains the UCI move and its idea in both languages. For castling, specify the king’s move, such as `e1g1`.
- **Validation.** The engine replays all moves from the starting position and identifies the lesson and step for an illegal move. [YAML catalog](../../chess-core/src/main/resources/openings.yaml)
- **Add a line.** Check the ECO code and moves against the source. Explain what the move changes on the board and what plan it prepares. Preserve the ID when editing the text and add a separate entry for a new variation.
- **Verify the change.** Run the component suite for both colors and the Android check for navigation, replay, and hints. [Lichess ECO dataset](https://github.com/lichess-org/chess-openings) · [Testing strategy](../testing/README.md#openings)

## Opening theory hints on the analysis board

The lightbulb on the [Analysis board](README.md#analysis-board) looks up continuations for the exact position, including castling and en passant rights. It checks again after moves and when you return to an earlier position.

| When the position has… | The lightbulb offers |
|---|---|
| Matching catalog lessons | Up to three annotated lines in catalog order. Lines sharing a first move keep their different continuations. |
| Only ECO coverage | Complete ECO continuations without lesson annotations. |
| No documented line | A calculated engine variation. |

Tap the label below the board to open the replay. Choose a line and use its arrows. **Back** restores the study position. [Follow a line and return](README.md#follow-a-line-and-return) · [Game Review replay](game-review.md#review-navigation-and-recommended-lines)

## Measured opening references

[OpeningReference](../../chess-core/src/main/java/ro/atf/chess/opening/book/OpeningReference.java) reads [opening-reference.yaml](../../chess-core/src/main/resources/opening-reference.yaml) for a legal lesson prefix. The lookup preserves the full UCI history, side to move and special rights. Each stored score identifies its producer and completed depth.

<details>
<summary><strong>Reference settings, scores and regeneration</strong></summary>

The reference loader rejects invalid producer fields, illegal or duplicate lines and inconsistent deltas. The legacy reader can calculate locally for a missing prefix. Current calculated coaching uses Stockfish Lite on Android and Web. [Analysis sources](analysis-sources.md)

- **Measured source.** Stockfish 19, depth 16, one thread, 16 MiB hash and MultiPV 3, with a fresh game and cleared hash for every prefix. The YAML records the engine binary digest. These are bounded reference evaluations, not universal scores or a native strength claim.
- **One result.** The bar and up to three legal continuations use the same record and completed depth. Keep only roots within 40 cp of the best. An authored lesson move is not automatically the measured best move. The reference has no native forcing-proof receipt.
- **Opponent variety.** New AI games use the same stored Stockfish roots at an exact covered prefix, rotating pseudo-randomly among the measured options with a saved per-game ordinal. Verified repertoire overrides remain first; uncovered histories keep the current curated-theory and search behavior. No live Stockfish process is started for the opponent move, and old checkpoints retain their deterministic legacy choice. The shared Java implementation and YAML keep Web and APK behavior aligned.
- **Delta.** Store scores from White's perspective: current cp minus the preceding prefix cp; the initial delta is zero. Flipping the board or choosing Black does not reverse this convention. The cached Web reference uses **Ref. Δ** and names the producer and depth in replay. The native static estimate has its own caption and follows the side to move at the replay source. Android calculated replay displays its Stockfish Lite observation.
- **Regeneration.** Export actual catalog prefixes with [ExportOpeningReferenceInputs](../../scripts/ExportOpeningReferenceInputs.java), then run [generate-opening-reference.cjs](../../scripts/generate-opening-reference.cjs) with the prefix file, Stockfish 19 binary, output YAML and raw UCI log paths. Retain raw logs outside the checkout. [Component evidence](../testing/README.md#analysis-reuse-components)

</details>

## Replay window sizing

The recommendation replay starts from the measured source board. Changing the line or step keeps that square fixed within the available window. Closing returns focus to the recommendation.

<details>
<summary><strong>Sizing and focus checks</strong></summary>

Wide Web lessons share a row for the explanation and recommendation. Lesson hint, AI and best-move controls keep their own 48 px row. At 1280 × 720, compare the square and lesson ply before replay, after returning by keyboard and after reload. The controls fit without page scrolling. Focus returns to the recommendation when the dialog closes. [Web geometry](../../web/verification.md#shared-board-geometry)

The recommendation dialog captures the source board width before opening, through the shared rememberBoardSize adapter. Its frame adds only padding and borders to that square, bounded by the current viewport and the common Analysis-board limit. The fixed information-dialog width no longer shrinks this replay. Tab changes and Next/Previous reuse the captured size; reopening captures the current source again.

When two or three hint choices are available, their buttons share one row and divide the replay width evenly. The text stays on one line and may truncate only when the viewport is narrower than the label; the control remains at least 48 px high. This replay-only rule does not change wrapping in other line collections. A comparison action appears below the board only for a verified move and ply in an available branch. Live lines without tactical evidence still keep their navigation and selected tab.

This scope applies only to the recommendation replay. Lesson selection, history and explanation dialogs retain their existing bounds. Narrow or short windows may constrain the square or scroll the dialog when its full readable content cannot fit. [Component checks](../testing/README.md#analysis-reuse-components) · [Sizing adapter](../../web/src/main/web/study-board-size.mjs)

</details>
