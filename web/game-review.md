# Game Review on the Web

## Overview

Use this guide for archive import, replay, continuation, graph, keyboard and accessibility. [Web verification index](README.md) · [Game Review rules](../docs/board/game-review.md)

## Game Review

- Serve the `site` directory over HTTPS or on `localhost`, where Web Crypto can calculate SHA-256. Open Game Review and load a JSON archive with `id`, `checkpoint`, `review`, and optionally `bookmark`.
- `review` is the cache that `GameReviewCodec` produced for the same finished match. The tests generate a reproducible archive with `GameReviewArchiveFixture`.

- `GameReviewSession` uses `GameReviewTimeline` on Android and in the worker. Commands select the ply, open **Why?**, switch branches, and step through the line. A command with a stale revision preserves the current state. Closing the explanation returns to the selected move. Each platform stores its progress locally. The browser keeps imported reviews and active-match reviews in the Game Review space. It keeps reviews of finished matches in the library entries. [Navigation contract](../docs/board/game-review.md#review-navigation-and-recommended-lines)

Run the component tests first, then the Edge check on the real build and the Extent publisher. On Android, `-GameReviewOnly` retains gesture and process-restart coverage. [Game Review strategy and evidence](../docs/testing/README.md#resuming-game-review-on-android-and-the-web)

After running the tests above, choose `$fixture` and a fresh `$evidence` directory in TMP. Set `$edge` to the Edge executable.

<details>
<summary><strong>Run the JVM Game Review selection</strong></summary>

```powershell
$cpFile = Join-Path $workRoot 'game-review-classpath.txt'
mvn -B -ntp -pl atf-tests dependency:build-classpath "-Dmdep.outputFile=$cpFile"
$classes = (Resolve-Path atf-tests/target/classes, atf-tests/target/test-classes).Path
$runtimeClasspath = ($classes + (Get-Content -LiteralPath $cpFile -Raw).Trim()) -join [IO.Path]::PathSeparator
java -cp $runtimeClasspath ro.atf.chess.GameReviewArchiveFixture $fixture
node ./web/tests/publication/browser-game-review.mjs $site $fixture $evidence $edge
$receipt = Join-Path $evidence 'result.json'
mvn -B -ntp -pl atf-tests test '-Dtest=ChessWebReviewPublication' "-Dchess.web.bundle=$site" "-Dchess.web.review.fixture=$fixture" "-Dchess.web.review.receipt=$receipt"
```

</details>

## Game Review move colors

The move list keeps the localized grade text and also mirrors the APK's grade colors: Brilliant, Great, and Best use the review accent; Mistake, Miss, and Blunder use the warning color. Other grades retain the primary text color. The grade remains in the accessible move label, so color is not the only signal.

`review-presentation.mjs` owns the grade-tone groups and final-action eligibility. Component tests cover every grade, final-only visibility, and action blockers while analysis runs; the presentation test also guards the shared menu route. This does not replace paired APK/Web rendering receipts.

## Resuming an archived match review

- From **Finished games**, open the match and choose **Analyze game**. The first opening saves the analysis under the match ID and checkpoint.
- **Open analysis** preserves the move, branch, step, and **Why?** state, including after page reload. Removing the entry at the ten-match limit also removes its analysis.
- An analysis in the previous format is attached automatically once when the checkpoint identifies exactly one entry. Standalone analyses remain available from Game Review.
- [Component checks](../docs/testing/README.md#resuming-game-review-on-android-and-the-web)

The Edge check computes two distinct analyses with the real worker and verifies both positions after reload. Use a fresh evidence directory when checking the public destination as well.

<details>
<summary><strong>Inspect an archived review</strong></summary>

```powershell
node ./web/tests/publication/browser-game-review.mjs $site --archives $evidence $edge
$receipt = Join-Path $evidence 'result.json'
mvn -B -ntp -pl atf-tests test '-Dtest=ChessWebArchiveReviewsPublication' "-Dchess.web.bundle=$site" "-Dchess.web.archive.reviews.receipt=$receipt"
```

</details>

For the public destination, pass the URL from the README as the last Node argument and add `-Dchess.web.archive.reviews.public=true` when publishing to Extent.

## Continuing from Game Review

- In the review of a finished match, select a position from the played history and confirm **Continue from here**. The match starts immediately after the selected ply in a free or reusable slot, with the original analysis and resume position preserved.
- When **Why?** or a line is open, return to history. The final position offers no continuation.
- For AI matches, confirmation can retain automatic replies. When all ten slots are active, the review stays open.

The Edge check verifies the flow, the new match's save, and the original archive after reload. Use a fresh evidence directory.

<details>
<summary><strong>Verify continuing from Game Review</strong></summary>

```powershell
node ./web/tests/publication/browser-game-review.mjs $site --review-continue $evidence $edge
$receipt = Join-Path $evidence 'result.json'
mvn -B -ntp -pl atf-tests test '-Dtest=ChessWebArchiveContinuationPublication' "-Dchess.web.bundle=$site" "-Dchess.web.archive.continuation.receipt=$receipt"
```

</details>

For the public destination, pass the URL from the README as the last Node argument and add `-Dchess.web.archive.continuation.public=true` when publishing to Extent. [Component and sanity checks](../docs/testing/README.md#saved-games-archive-and-continuation)

## Game Review graph

Selecting a point on the graph selects the same ply on the board and in the list. The 185-ply fixture checks that late moves remain reachable.

<details>
<summary><strong>Long game fixture and browser check</strong></summary>

- The board and controls stay fixed, and the report scrolls separately, as in the APK. The graph uses White's score, a neutral axis, a marker for the selected position, and the same touch calculation as Android.
- A touch selects the same ply on the board, in the move list, and in the archive bookmark. Web and Android draw the pieces from the same Staunton outlines.
- New reviews of eligible AI matches also use the APK's Elo estimate.

Generate the 185-ply fixture in TMP. The driver verifies touch at two widths, including point 184, then reloads the page and verifies the retained position and review.

```powershell
$cpFile = Join-Path $workRoot 'graph-classpath.txt'
mvn -B -ntp -pl atf-tests test-compile org.apache.maven.plugins:maven-dependency-plugin:3.8.1:build-classpath "-Dmdep.outputFile=$cpFile"
$dependencies = (Get-Content -LiteralPath $cpFile -Raw).Trim()
$cp = @('atf-tests/target/classes', 'atf-tests/target/test-classes', $dependencies) -join [IO.Path]::PathSeparator
$fixture = Join-Path $workRoot 'review-graph.json'
java -cp $cp ro.atf.chess.GameReviewGraphFixture $fixture
node ./web/tests/publication/browser-game-review.mjs $site $fixture $evidence $edge
$receipt = Join-Path $evidence 'result.json'
mvn -B -ntp -pl atf-tests test '-Dtest=ChessWebReviewGraphPublication' "-Dchess.web.bundle=$site" "-Dchess.web.graph.fixture=$fixture" "-Dchess.web.graph.receipt=$receipt"
```

For the public destination, pass the URL from the README as the last Node argument and add `-Dchess.web.graph.public=true` when publishing to Extent. [Component and sanity checks](../docs/testing/README.md#saved-games-archive-and-continuation)

</details>

## Keyboard navigation in Game Review

- Tab moves through the board, available controls, graph, and selected row. The graph arrows keep focus on the graph and synchronize the board and history.
- In the list, Up and Down, Home, and End change the position and move focus to the resulting row. **Why?** opens replay with focus on **Back**.
- Closing it restores focus to **Why?** and keeps the ply and report position.

Run the focus component tests with Node through Maven. Extent records each expected contract. The Edge check uses the keyboard at 1.3× text scale on the same four-ply mate position used for APK qualification. [Test strategy](../docs/testing/README.md#saved-games-archive-and-continuation)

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

Use the classpath from the graph check and a fresh evidence directory. For a public deployment, pass the URL from the README as the last Node argument and add `-Dchess.web.focus.public=true`.

## Screen readers in Game Review

- The graph exposes the position, recorded move, and White's score. The current row announces the move and position.
- **Back** from **Why?** returns focus to the trigger and preserves the ply. `ChessWebReviewAccessibilityTest` checks the RO and EN mapping and the choice of announcement channel.
- Use one source for each action's message through the control's value, focus, or status region.

The Edge check records values and focus changes from the browser accessibility tree. Use the keyboard check fixture and a fresh directory for each language.

<details>
<summary><strong>Run the screen-reader probe</strong></summary>

```powershell
node ./web/tests/publication/browser-game-review.mjs --accessibility $site $focusFixture $evidence $edge
$receipt = Join-Path $evidence 'result.json'
mvn -B -ntp -pl atf-tests test '-Dtest=ChessWebReviewAccessibilityPublication' "-Dchess.web.bundle=$site" "-Dchess.web.accessibility.fixture=$focusFixture" "-Dchess.web.accessibility.receipt=$receipt"
```

</details>

For the public check, pass the URL from the README as the last argument and add `-Dchess.web.accessibility.public=true`. For a speech check, record the reader, language, and messages actually sent to the synthesizer. [Test strategy](../docs/testing/README.md#talkback-probe)
