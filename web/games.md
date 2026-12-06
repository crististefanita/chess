# Web games and navigation

## Overview

Use this guide for the home menu, AI setup and controls, saved games, and fresh local analysis. [Web verification index](README.md) · [Game behavior](../docs/board/README.md#game-against-the-computer)

## Main menu and pieces

- **Play in browser** in the README opens the **Chess Lab** main menu, including when matches or a review have been saved. Groups follow the APK order.
- **Saved games** appears when there are active matches, and **New game vs computer** opens setup. Explicit URLs such as `#ai`, `#openings`, and `#review` open the requested screen.
- **Profile** validates the name through `PlayerProfile`, and **Settings** stores the language in the browser. [Feature matrix](parity.md#contracts-and-checks)

- The home screen ends with Name and Settings.
- Imported reviews and their resumption controls live on the review screen
  at `#review`. An existing match review reopens from its match or archive.

- The local match, AI match, and Game Review use the shared silhouettes and details in `ChessPieceArtwork`. Web receives the outlines from the worker and draws them in the APK's 48 × 48 coordinate space.
- `ChessWebShellTest` verifies order and RO/EN text against Android resources, mocked persistence, and SVG reuse. The MCP sanity check opens the menu and verifies all six piece types before the first move.
- [Test strategy](../docs/testing/README.md#game-and-history)

## AI match

Color, opponent, and automation belong to the saved match slot. Changing the name, language, or board orientation keeps the current position. New AI setup offers Native Basic, Advanced and Hard, plus **Stockfish Lite**. The fourth option retains the shared Hard opening repertoire, then uses the pinned Stockfish Lite engine for opponent moves; Java validates each selected move against the current saved position. It is a separate opponent mode, not a change to Native Hard's algorithm or measured Elo. Checkpoint version 7 persists the engine choice; older checkpoints restore as Native.

MatchCaptures supplies the top and bottom capture rows from the selected history ply and board orientation. Both adapters use the same 48-unit `ChessPieceArtwork` silhouettes. Web matches the APK's capture-specific painter: silhouette only, the same light/dark fill and outline, and an icon scaled to 82% of the caption text. It groups repeated pieces, shows +N for material advantage, and keeps empty rows mounted so bot replies and history navigation never move the board. The board continues to use its separate detailed piece rendering.

Each new AI match draws one display name from the shared roster that is not already assigned to another active AI match, independently of difficulty. The name is stored in that match's checkpoint; Saved and Finished rows, reloads, continuations, and both adapters keep the same identity. Old checkpoints retain their established level-based names. The APK and Web show the opponent's name with **AI + level** beside that player's captured pieces and in Saved/Finished rows, while the profile name appears beside the human captures. In compact windows both fit within the reserved seat row; wider windows stack each name above its captures. With the evaluation rail visible, the seat content follows the same board-column offset. The rows stay mounted through flip, history, and reload, so their content never changes the board's square position. Long names truncate visually but remain complete in the accessible label and title.

<details>
<summary><strong>Setup, local preferences, and reload probe</strong></summary>

- **New game vs computer** opens the same choices as Android, with White, Black, or Random and the three Native levels or Stockfish Lite. Each adapter stores the selected engine, color and opponent name in the checkpoint. Concurrent matches keep distinct names across resume and browser refresh; legacy checkpoints restore as Native.
- The browser saves the current turn before displaying the move and schedules a search after the 650 ms pause when automatic replies are enabled. After reload, the position and saved automation determine whether an AI reply follows.
- The worker rejects stale revisions, and an already saved reply leaves the player to move.

- Under **Game options**, **Flip board** changes perspective at the same position, including in history. An active match stores orientation in its slot and restores it on reopening.
- When previewing an archived match, **Continue from here** passes the displayed orientation to the new slot. The archive keeps its saved orientation.
- [Orientation verification](../docs/testing/README.md#board-orientation-in-a-game)

- From the main menu, change the language in **Settings** and the display name in **Name**. Saving the language reopens the same menu, including when the browser stores a review.
- Return to the main menu to edit **Name** or **Settings**, then reopen the saved match. The browser stores the profile separately, so the match checkpoint is preserved.
- The default language is English, and a blank name shows **You** or **Tu** depending on the language. `ChessWebShellTest` verifies reload with mocked storage, history, and URL.
- [Test strategy](../docs/testing/README.md)

Use `$site`, `$edge`, and a fresh `$evidence` directory in TMP.

```powershell
node ./web/tests/publication/browser-game-review.mjs $site --ai $evidence $edge
$receipt = Join-Path $evidence 'result.json'
mvn -B -ntp -pl atf-tests test '-Dtest=ChessWebBotPublication' "-Dchess.web.bundle=$site" "-Dchess.web.bot.receipt=$receipt"
```

- The check starts the browser under `/chess/`, reloads on the computer's turn, and verifies the move with the JVM. It then changes the name and language, reloads, and confirms the match has the same checkpoint.
- The report embeds the screenshots. To check the public destination, pass the README URL as the last Node argument and add `-Dchess.web.bot.public=true` when publishing to Extent.
- The driver verifies the served files before the Edge check. [Android check](../docs/testing/README.md#game-and-history)

</details>

## AI reply control

- At the current position of an AI match, clear **Let AI play its moves** to play for the computer's side as well. The checkbox is inactive while navigating history.
- The choice is saved in the same slot and applies on reopening. The browser computes the reply separately from saving it.
- Disabling replies cancels the scheduled reply or calculation in flight. Re-enabling them on the AI's turn requests exactly one reply, saved only at the current revision.

- Match type, current automation, and the marker for manually played AI-side moves are distinct fields. Playing a legal move for the computer makes the match ineligible for the Elo estimate.
- Switching and resuming automation retain identity and eligibility. Game Review can analyze the match and continue an archived AI match with automatic replies, retaining the marker used for the Elo estimate.
- Older libraries retain the classification used by the version that saved them. [Shared JVM and TeaVM checks](../docs/testing/README.md#controlling-ai-replies)

## Analysis in an AI match

- When setting up a new match, enable analysis to display the evaluation bar and in-game hints. The checkbox starts cleared.
- The choice belongs to the slot and is retained on reopening. In any match, study the position separately and play both sides through **Analysis board** in game options.

- The bar spans the full height of the board's left edge. The score appears above history, and the lightbulb sits beside the arrows, including at the starting position.
- Bar color follows board orientation, and the score uses White's perspective. History navigation reuses a completed evaluation for an already analyzed ply; a new position is calculated once.
- Only complete, proof-carrying analyses are kept in a bounded, in-memory cache of 64 positions for the unchanged match. A changed match checkpoint clears it, and returning to a cached position resets the hint cursor. Reloading the app starts with an empty cache.
- At the final position, the result offers the same **📊 Game review** action as the APK. It opens only at the match end; browsing an earlier ply shows the position status without that action.

- The lightbulb clears the current selection and shows the recommended move. The suggestion button opens the line on the preview board, where arrows step through the moves without changing the match.
- **Calculated line**, **Mating line** and Analysis board previews inherit the visible source board's side before opening. Steps and branch changes retain the square; reopening measures the current source again. Fixed header and navigation rows surround the board. The explanation scrolls in the remaining area, without overlapping the square or scrolling the whole dialog.
- Closing returns to the history ply, and reopening the slot resumes at the end of the match with the hint hidden. The analysis board also offers opening theory.
- At the current position, tapping the marked destination plays the legal hint when there is no board selection. The browser calculates analysis in a separate worker.
- Changing the position or leaving the match invalidates the previous result. [Component and UI checks](../docs/testing/README.md#analysis-in-the-ai-game)

## AI match options

The AI match menu uses the same command projection as Android. Verify shared match results before probing platform navigation.

- Name and new-game setup are reached from the main menu. The area below an
  active AI board contains the game's controls and analysis.
- Three-line menus open beside their trigger. The shared placement uses the
  visible viewport, opens above when needed, and scrolls long lists internally.
  Escape and outside dismissal close the panel, with focus restored on request.

<details>
<summary><strong>Mocked commands, browser flows, and Extent</strong></summary>

- The menu follows the APK's `MatchControls`. **Analysis board** opens at the displayed position. **Game review** is available at the end and during play when **AI analysis for a new game** was enabled and the game has moves. History retains navigation actions. An accepted draw and a confirmed resignation keep the same ID in the archive. If the AI declines an offer, the match continues from the same position.

- The **Analysis board** command from an active or finished match uses `AnalysisEntry`. Study starts at the displayed ply and retains orientation.
- **Back** returns to the same match with selection and focus restored. Contextual study has its own bookmark for the visit, and reloading the URL opens standalone study.
- [Shared JVM and Web cases](../docs/testing/README.md#analysis-board-from-a-game)

</details>

## Saved and finished matches

The lists separate active slots from archived results. The selected ply and continuation depend on which list opened the match.

<details>
<summary><strong>Storage, history, and browser proof</strong></summary>

- **Saved games** shows only active matches. **Finished games** shows only archived results.
- Both lists use `MatchStore` and keep at most ten entries each, newest first. The UI displays the date, ply count, and profile; AI rows retain the opponent's chosen name and level.
- In an AI match, the result is from the player's perspective.

- The board arrows change the displayed position. **Continue from here** asks for confirmation and keeps moves through the selected position.
- For an active match, it rewrites the current slot. From the archive, it starts a separate match in a free or reusable slot and keeps the source.
- When all slots are active, the user stays at the selected position. In an AI match, confirmation can keep automatic replies enabled or switch to manual control.

- The browser stores the library as one versioned local record. On first opening, it saves local and AI matches from the previous Web version together.
- On later openings, it reads the saved library. Changing the match or the history position invalidates commands from the previous revision.
- [APK–Web parity matrix](parity.md#contracts-and-checks)

Use `$site`, `$edge`, and a fresh `$evidence` directory in TMP.

```powershell
node ./web/tests/publication/browser-game-review.mjs $site --ledger $evidence $edge
$receipt = Join-Path $evidence 'result.json'
mvn -B -ntp -pl atf-tests test '-Dtest=ChessWebLedgerPublication' "-Dchess.web.bundle=$site" "-Dchess.web.ledger.receipt=$receipt"
```

For the public destination, pass the URL from the README as the last Node argument and add `-Dchess.web.ledger.public=true` when publishing to Extent.

The short `ChessWebMatchListPlaywrightE2e` runs the packaged site in a real Chromium browser. It migrates one local and one AI game, checks both lists, completes the local game, reloads its archived board, and checks the Analysis board's geometry and history. Its Extent report embeds the screenshots, click actions, point assertions, source commit, browser version, and bundle fingerprint. `ChessWebMatchListPresentationTest` checks every supported AI level in RO and EN without a browser; `MatchListsProjectionTest` owns both ten-entry limits. Give the Playwright test a fresh report path, the packaged site, the Chromium executable, and the full source commit. [Test strategy](../docs/testing/README.md#saved-games-archive-and-continuation)

```powershell
mvn -B -ntp -pl atf-tests test '-Dtest=ChessWebMatchListPlaywrightE2e' "-Dchess.web.bundle=$site" "-Dchess.web.playwright.browser=$edge" "-Dchess.web.playwright.source=$sourceCommit" "-Dchess.web.playwright.extent=$extent"
```

</details>

## Local match and fresh analysis

- **Local game** accepts moves from both sides and offers a choice of promotion piece. The worker validates every move.
- The page saves the canonical checkpoint before displaying the resulting position. Reload starts a new worker and restores the history, side to move, and legal moves from the checkpoint.
- [Feature matrix](parity.md#contracts-and-checks)

- **Analyze game** captures the confirmed checkpoint and calculates the report with `GameReview.analyzeLine` at the budget from `game-review.yaml`. A dedicated worker reports progress by ply.
- **Cancel analysis** stops the calculation worker, and the match can continue from the same checkpoint. The page accepts the finished review when the match still matches the analyzed snapshot.
- The local game report has no Elo estimate. [Analysis policy](../docs/board/game-review.md#evaluating-a-ply)

With the build's `$site`, `$edge` pointing to the Edge executable, and a fresh `$evidence` directory in TMP, play the match through the UI and publish the receipt. Extent verifies resume, the fresh review, and screenshots bound to the tested bundle. [Shared and native checks](../docs/testing/README.md#resuming-game-review-on-android-and-the-web)

<details>
<summary><strong>Run fresh analysis in an active match</strong></summary>

```powershell
node ./web/tests/publication/browser-game-review.mjs $site --active $evidence $edge
$receipt = Join-Path $evidence 'result.json'
mvn -B -ntp -pl atf-tests test '-Dtest=ChessWebGamePublication' "-Dchess.web.bundle=$site" "-Dchess.web.game.receipt=$receipt"
```

</details>
