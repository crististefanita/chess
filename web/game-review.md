# Game Review on the Web

## Overview

Follow the Web flow from move analysis to saving and reopening. For test selection and platform criteria, see the [Web verification index](README.md) and [Game Review rules](../docs/board/game-review.md).

## Game Review

Open Game Review over HTTPS or on `localhost` for Web Crypto and SHA-256. The JSON archive carries `id`, `checkpoint`, `review` and an optional `bookmark`. `review` is the cache that `GameReviewCodec` produced for that match checkpoint.

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":20,"padding":8}}}%%
flowchart LR
    accTitle: Choose and validate the Web comparison for one ply
    accDescr: Reuse the free leader if it matches the played move. Otherwise search the recorded root and reconcile the highest common completed depth.
    Free["Free search"] -->|exact cohort| Same{"Leader played?"}
    Same -->|yes| Reuse["Reuse leader"]
    Same -->|no| Force["Search played root"]
    Force -->|match depths| Common{"Common depth?"}
    Reuse -->|same cohort| Java["Java validation"]
    Common -->|highest| Java
    Common -->|none| Stop["Reject pair"]
    Java -->|valid| Journal["Commit pair"]
    Java -->|invalid| Stop
    Journal -->|write complete| Progress["Advance progress"]
```

<details>
<summary><strong>Legend — same move, forced root and journal</strong></summary>

- **Same move.** If the leader at the deepest complete free depth is the recorded move, reuse that observation as the played root. Otherwise run one PV restricted to that move, targeting the free depth, and select the highest depth both searches completed.
- **Validation.** The forced PV must start with the recorded move. Both observations must agree on provider, build and options. Java validates the full legal history and lines for the same ply. The [Stockfish evidence contract](stockfish.md#scores-hints-and-review) owns the exact-score rules.
- **Prepare, then aggregate.** In preparation, the journal awaits each write before reporting progress. Final aggregation with a prepared journal requires every exact position and rejects missing or changed pairs without searching. It uses validated observations for grades, accuracy and **Why?**.

</details>

<details>
<summary><strong>References — search, journal and regression cases</strong></summary>

- [Web search policy](src/main/web/stockfish-analysis.mjs) · [Web journal](src/main/web/stockfish-journal.mjs) · [Journal tests](tests/stockfish/stockfish-journal.test.mjs)
- [Evaluating a ply](../docs/board/game-review.md#evaluating-a-ply)

</details>

The UI and worker share a session revision. `GameReviewSession` and `GameReviewTimeline` handle the move, branch and step. A stale command preserves the current state. [Navigation contract](../docs/board/game-review.md#review-navigation-and-recommended-lines)

Run components first. For the browser and Extent recipes, prepare an external `$workRoot`, the compiled `$site`, the `$edge` executable and a fresh `$evidence` directory outside the site for each probe. Recipes with a `public` flag take the README URL as the last Node argument. On Android, `-GameReviewOnly` retains gesture and process-restart coverage. [Game Review strategy and evidence](../docs/testing/README.md#resuming-game-review-on-android-and-the-web)

<details>
<summary><strong>Prepare the JVM classpath</strong></summary>

Prepare the JVM classpath once before generating fixtures.

```powershell
$cpFile = Join-Path $workRoot 'game-review-classpath.txt'
mvn -B -ntp -pl atf-tests test-compile org.apache.maven.plugins:maven-dependency-plugin:3.8.1:build-classpath "-Dmdep.outputFile=$cpFile"
$dependencies = (Get-Content -LiteralPath $cpFile -Raw).Trim()
$cp = @('atf-tests/target/classes', 'atf-tests/target/test-classes', $dependencies) -join [IO.Path]::PathSeparator
```

</details>

The import probe uses a reproducible fixture and checks the position, both **Why?** lines and return to the saved move after reload.

<details>
<summary><strong>Run the JVM Game Review selection</strong></summary>

```powershell
$fixture = Join-Path $workRoot 'game-review.json'
java -cp $cp ro.atf.chess.GameReviewArchiveFixture $fixture
node ./web/tests/publication/browser-game-review.mjs $site $fixture $evidence $edge
$receipt = Join-Path $evidence 'result.json'
mvn -B -ntp -pl atf-tests test '-Dtest=ChessWebReviewPublication' "-Dchess.web.bundle=$site" "-Dchess.web.review.fixture=$fixture" "-Dchess.web.review.receipt=$receipt"
```

</details>

## Game Review move colors

The list and APK share the same colors. **Brilliant**, **Great** and **Best** use the review accent. **Mistake**, **Miss** and **Blunder** use the warning color. Other grades use the primary text color. The accessible label includes the grade.

`ChessWebReviewPresentationTest` covers all grades, final-action visibility, blockers during analysis and the shared menu route. Rendered APK/Web evidence has its own receipt. [Presentation policy](src/main/web/review-presentation.mjs)

## Resuming an archived match review

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":20,"padding":8}}}%%
flowchart LR
    accTitle: Reopen the archived report at its saved position
    accDescr: Find the game by ID and validate the saved report. Recompute from the archived checkpoint when needed and attach only after the archive still accepts it.
    Entry["Archived game ID"] -->|load checkpoint| Report{"Valid report?"}
    Report -->|yes| Bookmark["Restore bookmark"]
    Report -->|needs analysis| Worker["Analyze history"]
    Worker -->|same checkpoint| Save["Attach by game ID"]
    Save -->|commit| Bookmark
    Bookmark -->|restore| View["Review position"]
```

<details>
<summary><strong>Legend — archive, report and bookmark</strong></summary>

- **Finished games → Analyze game** resolves the archive by its stable ID. A stored report must decode against that match and analysis identity. If it is missing or invalid, a new report starts from the archived checkpoint.
- An AI review can use a journal keyed by game ID. The journal validates the exact move sequence and engine identity. A changed history can reuse its common validated prefix. A new review attaches only if the archive still accepts the same checkpoint and the ledger commit succeeds.
- **Open analysis** restores the saved ply, branch, line step and **Why?** state. Imported and active-match reviews use separate local storage. Legacy migration attaches a report only to a single matching archived checkpoint. Eviction at the ten-match limit removes the archive's report and bookmark with the entry.

</details>

<details>
<summary><strong>References — validation, storage and recovery</strong></summary>

- [Browser archive controller](src/main/web/game-review.mjs) · [Report and bookmark validation](src/main/java/ro/atf/chess/WebGameReview.java) · [Archived entry storage](../chess-core/src/main/java/ro/atf/chess/match/storage/MatchStore.java)
- [Exact journal](src/main/web/stockfish-journal.mjs) · [Journal recovery tests](tests/review/review-progress.test.mjs) · [Component checks](../docs/testing/README.md#resuming-game-review-on-android-and-the-web)

</details>

The archive probe calculates two reviews with the real worker and checks both positions after reload. Extent compares both reports with a fresh Stockfish reference. [Exact comparison](verification.md#stockfish-review-comparison-in-extent). For the public destination, publish to Extent with `-Dchess.web.archive.reviews.public=true`.

<details>
<summary><strong>Inspect an archived review</strong></summary>

```powershell
node ./web/tests/publication/browser-game-review.mjs $site --archives $evidence $edge
$receipt = Join-Path $evidence 'result.json'
mvn -B -ntp -pl atf-tests test '-Dtest=ChessWebArchiveReviewsPublication' "-Dchess.web.bundle=$site" "-Dchess.web.archive.reviews.receipt=$receipt"
```

</details>

## Continuing from Game Review

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":20,"padding":8}}}%%
flowchart LR
    accTitle: Continue from a legal archive position in a new game
    accDescr: The game ID and revision must match. Only a played position before the last move can allocate a new slot. If no slot is free the review stays open.
    Review["Archived review"] -->|check cursor| History{"Earlier played ply?"}
    History -->|yes| Slot{"Free slot?"}
    History -->|change selection| Review
    Slot -->|save prefix| Match["New active game"]
    Slot -->|full| Keep["Review stays open"]
```

<details>
<summary><strong>Legend — legal cursor, slot and archive</strong></summary>

- **Continue from here** requires the open archive ID and current review revision. Choose a ply before the final move in the played history. From **Why?** or a replay line, return to history before continuing.
- A free slot receives a new game with the played prefix, orientation and original game mode. For an AI origin, confirmation chooses automatic replies. The original archive keeps its report and bookmark.
- If all ten slots are active or the save fails, the review stays open. The browser enters the new game after its ledger is committed.

</details>

<details>
<summary><strong>References — continuation checks</strong></summary>

- [Worker revision check](src/main/java/ro/atf/chess/WebGameReview.java) · [Shared continuation rules](../chess-core/src/main/java/ro/atf/chess/match/storage/MatchLedger.java)
- [Component contract](../atf-tests/src/test/java/ro/atf/chess/review/ArchivedReviewContinuationTest.java) · [Component and sanity checks](../docs/testing/README.md#saved-games-archive-and-continuation)

</details>

The continuation probe verifies the new match, its save and the original archive after reload. For the public destination, publish to Extent with `-Dchess.web.archive.continuation.public=true`.

<details>
<summary><strong>Verify continuing from Game Review</strong></summary>

```powershell
node ./web/tests/publication/browser-game-review.mjs $site --review-continue $evidence $edge
$receipt = Join-Path $evidence 'result.json'
mvn -B -ntp -pl atf-tests test '-Dtest=ChessWebArchiveContinuationPublication' "-Dchess.web.bundle=$site" "-Dchess.web.archive.continuation.receipt=$receipt"
```

</details>

## Loading a saved review in Edge

Both graph and accessibility probes open the original archived game before opening its saved report.

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":20,"padding":8}}}%%
flowchart LR
    accTitle: Follow the saved game and the separate Study summary
    accDescr: Boot restores the ledger before the menu is ready. The archive uses the main worker. The optional Study summary has a disposable worker.
    Page["Page entry"] -->|restore| Ledger["Game ledger"]
    Ledger -->|show menu| Home["Home ready"]
    Home -->|open archive| Archive["Archived game"]
    Archive -->|open review| Review["Saved report"]
    Home -->|show totals| Study["Study summary"]
```

<details>
<summary><strong>Legend — startup, archive and optional totals</strong></summary>

- Startup restores the ledger and migrates the saved report. The driver waits for the home menu and the completed startup state. On graph reload it waits for the exact saved position and selected row.
- Opening an archived game and its cached report uses the main worker and the exact fixture checkpoint. The home Study totals use a separate worker that closes on reply or error. Its result is shown only in the same visit.
- The startup and graph restoration waits are bounded at 60 seconds. Touch, cursor, geometry, keyboard and accessibility assertions keep their own checks. A timeout records the route, busy panels and status.

</details>

<details>
<summary><strong>References — runtime and Extent publishers</strong></summary>

- [game-review.mjs](src/main/web/game-review.mjs) · [study-quests.mjs](src/main/web/study-quests.mjs) · [browser-game-review.mjs](tests/publication/browser-game-review.mjs)
- [ChessWebReviewGraphPublication](../atf-tests/src/test/java/ro/atf/chess/web/evidence/review/ChessWebReviewGraphPublication.java) · [ChessWebReviewAccessibilityPublication](../atf-tests/src/test/java/ro/atf/chess/web/evidence/review/ChessWebReviewAccessibilityPublication.java)

</details>

## Game Review graph

A touch selects one recorded ply for the graph, board and history. Reopening an archived report restores that ply from its bookmark.

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":20,"padding":8}}}%%
flowchart LR
    accTitle: From a graph touch to a saved review position
    accDescr: The shared plot maps a touch to a recorded ply. The applied review state updates all three views and its archive bookmark.
    Tap["Graph touch"] -->|x and width| Map["Plot coordinates"]
    Map -->|clamp and round| Ply["Recorded ply"]
    Ply -->|apply review| View["Board and row"]
    Ply -->|save cursor| Bookmark["Archive bookmark"]
    Bookmark -->|reopen| View
```

<details>
<summary><strong>Legend — plot span, selected move and bookmark</strong></summary>

- The workspace sends the touch offset and measured CSS width. The shared Java layout clamps to the inset plot and rounds to the closest ply. In the compact fixture, using the full width would select 183 instead of 184.
- The applied state moves the marker and exposes the selected history row. The neutral axis and White-relative score stay consistent with the plot. The board and controls stay fixed while the report scrolls. Pieces retain their Staunton outlines and eligible AI games show their Elo estimate.
- The archived bookmark records the ply in the History branch. Reload restores the board, marker and row without a second touch.

</details>

<details>
<summary><strong>References — shared geometry and rendered assertions</strong></summary>

- [Review workspace](src/main/web/review-workspace.mjs) · [Review controller](src/main/web/game-review.mjs) · [GameReviewGraphLayout.java](../chess-core/src/main/java/ro/atf/chess/review/layout/GameReviewGraphLayout.java)
- [GameReviewGraphParityTest](../atf-tests/src/test/java/ro/atf/chess/review/GameReviewGraphParityTest.java) · [ChessWebReviewGraphPublication](../atf-tests/src/test/java/ro/atf/chess/web/evidence/review/ChessWebReviewGraphPublication.java)

</details>

The 185-ply fixture checks the left edge, midpoint, ply 184 at 390 × 844 and 1024 × 768, and reload at the compact size. Set `-Dchess.web.graph.public=true` to validate a receipt from the public destination. [Component and sanity checks](../docs/testing/README.md#saved-games-archive-and-continuation)

<details>
<summary><strong>Long game fixture and browser check</strong></summary>

```powershell
$fixture = Join-Path $workRoot 'review-graph.json'
java -cp $cp ro.atf.chess.review.GameReviewGraphFixture $fixture
node ./web/tests/publication/browser-game-review.mjs $site $fixture $evidence $edge
$receipt = Join-Path $evidence 'result.json'
mvn -B -ntp -pl atf-tests test '-Dtest=ChessWebReviewGraphPublication' "-Dchess.web.bundle=$site" "-Dchess.web.graph.fixture=$fixture" "-Dchess.web.graph.receipt=$receipt"
```

</details>

## Keyboard navigation in Game Review

Tab reaches the board, controls, graph and selected history row. Focus and announcements follow the intent of the action after the worker responds.

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":20,"padding":8}}}%%
flowchart LR
    accTitle: Apply a review command before routing focus and feedback
    accDescr: The worker checks the expected revision. The UI applies the accepted state and routes feedback only when the user's focus remains current.
    Input["Review command"] -->|expected rev| Version{"Worker outcome"}
    Version -->|stale| Recover["Recovery path"]
    Version -->|applied| State["Apply and render"]
    State -->|focus unchanged| Focus["Choose focus"]
    Focus -->|by action| Output["One feedback path"]
    State -->|focus moved| Preserve["Keep user focus"]
```

<details>
<summary><strong>Legend — revision, focus and speech source</strong></summary>

- A stale command has a separate recovery path. Archived and imported reviews restore their durable state. A study review reports the failure and keeps its current visit.
- The controller skips hidden or disabled focus candidates. If the user moved focus during the command, it leaves the new focus alone. It routes announcements only after an applied action and while the document has focus.
- The report scrolls only far enough to reveal the relevant control. The graph updates the same selected ply on the board and in history. Opening and closing **Why?** retain the report position.

</details>

<details>
<summary><strong>References — focus policy, announcements and checks</strong></summary>

- [Review controller](src/main/web/game-review.mjs) · [Focus candidates](src/main/web/review-focus.mjs) · [Announcement routing](src/main/web/review-announcement.mjs)
- [Keyboard and focus tests](tests/review/accessibility/review-focus.test.mjs) · [ChessWebReviewAccessibilityTest](../atf-tests/src/test/java/ro/atf/chess/web/review/ChessWebReviewAccessibilityTest.java)

</details>

| Action | Preferred focus | Announcement source |
|---|---|---|
| Graph slider arrows, Home, End or Page Up and Down | Graph slider | Updated control value with selected position, move and White's score when available. |
| History arrows Up or Down, Home or End | Selected history row | Row focus with move and position. |
| Open **Why?** or use **Back** | **Back** on open, **Why?** on return | Focus on the expected control. |
| Toolbar actions | Trigger or an available neighboring control | Status message. |

Graph, history and explanation actions fall back to status when the preferred announcement target is unavailable.

Node components publish the focus contracts to Extent. The Edge probe uses 1.3× text and the same four-ply mate position as APK qualification. For the public destination, use `-Dchess.web.focus.public=true`. [Test strategy](../docs/testing/README.md#saved-games-archive-and-continuation)

<details>
<summary><strong>Record focus and keyboard evidence</strong></summary>

```powershell
$componentReport = Join-Path $workRoot 'review-focus-components.html'
mvn -B -ntp -pl atf-tests test '-Dtest=ChessWebReviewAccessibilityTest' "-Dchess.extent=$componentReport"
$focusFixture = Join-Path $workRoot 'review-focus.json'
java -cp $cp ro.atf.chess.GameReviewArchiveFixture $focusFixture --focus
node ./web/tests/publication/browser-game-review.mjs $site $focusFixture $evidence $edge
$receipt = Join-Path $evidence 'result.json'
mvn -B -ntp -pl atf-tests test '-Dtest=ChessWebReviewFocusPublication' "-Dchess.web.bundle=$site" "-Dchess.web.focus.fixture=$focusFixture" "-Dchess.web.focus.receipt=$receipt"
```

</details>

## Screen readers in Game Review

Choose the probe by the observation required.

| Evidence | What it observes |
| --- | --- |
| Node components | EN/RO text and announcement routing, including status fallback. [Keyboard contract](#keyboard-navigation-in-game-review) · [Component publisher](../atf-tests/src/test/java/ro/atf/chess/web/review/ChessWebReviewAccessibilityTest.java) |
| Edge accessibility tree | The focused slider keeps the same node and exposes the committed value after Left and Right. The selected row and **Why?** return keep their focus, while focus and range changes avoid duplicate live status. [Extent admission](../atf-tests/src/test/java/ro/atf/chess/web/evidence/review/ChessWebReviewAccessibilityPublication.java) |
| Screen reader and synthesis | Record the reader, language and messages sent to the synthesizer in a separate run. [Android TalkBack probe](../docs/testing/android/sanity.md#talkback-probe) |

For a receipt from the public destination, set `-Dchess.web.accessibility.public=true`. The Edge probe reuses the keyboard fixture.

<details>
<summary><strong>Run the screen-reader probe</strong></summary>

```powershell
node ./web/tests/publication/browser-game-review.mjs --accessibility $site $focusFixture $evidence $edge
$receipt = Join-Path $evidence 'result.json'
mvn -B -ntp -pl atf-tests test '-Dtest=ChessWebReviewAccessibilityPublication' "-Dchess.web.bundle=$site" "-Dchess.web.accessibility.fixture=$focusFixture" "-Dchess.web.accessibility.receipt=$receipt"
```

</details>
