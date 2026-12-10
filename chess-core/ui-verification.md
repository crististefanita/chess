# Shared game and board verification

## Overview

Use fixed positions and saved histories for board navigation, openings, games and review. The feature owners identify the cases that need real rendering or a platform lifecycle. [Testing strategy](../docs/testing/README.md)

## Analysis board from a game

<details>
<summary>Checks and limits — Analysis board from a game</summary>

- `AnalysisLineTest` and the TeaVM worker read `contextual-analysis.json`. The cases fix the checkpoint, visible ply, and orientation for an AI game, an archive entry after resignation, and a checkmate position.
- They check branching, rejection of an invalid cursor, and retention of the source. The component test with mocks checks returning to the game and opening control, keeping the independent study bookmark, and ignoring replies delayed until after exit.
- [APK–Web contracts](../web/parity.md#contracts-and-checks)

Run from the TMP copy with `$site` from the Web build.

```powershell
mvn -B -ntp -pl atf-tests -am test '-Dtest=AnalysisLineTest,ChessWebAnalysisStudyTest,ChessWebStudyShellTest#packagedWorkerSharesTheContextualAnalysisCasesWithTheJvm' '-Dsurefire.failIfNoSpecifiedTests=false' "-Dchess.study.bundle=$site" "-Dchess.extent=$report"
```

In sanity, open a game at a historical move, open the Analysis board, and return. Check the cursor, orientation, and focus. Legality and persistence cases remain in components. [Analysis board on the Web](../web/README.md#study)

</details>

## Openings

<details>
<summary>Checks and limits — Openings</summary>

- `OpeningCatalogTest` checks playthrough for both colors, distinct final positions, and recognition of new lines in the ECO index. `OpeningLessonTest` checks a single ply per press, the pause before a reply, and replay from history.
- `MatchAiGovernanceTest` checks Stockfish comparison positions for every lesson. In the English and Nimzo-Indian, the new positions measure Black's reply before the knight retreat and the exchange on c3, respectively.
- In the Catalan and Alapin, comparison starts with White to move after the last reply in the lesson.

- For APK–Web visual parity, `OpeningLessonTest` checks the board side length, the two-column threshold, and fit after measuring labels. `ChessWebOpeningStudyTest` checks hint tiers and the display contract without a browser.
- The opening display components also require the score, bar and first recommendation from one completed result. They count analysis requests while cycling, hiding and showing AI; reject a late result after leaving and returning to the same frame; preserve lesson cues; and cover pending, failed and empty results. These mocked checks do not certify Android rendering.
- `BoardSizingGovernanceTest` binds the compact Web media threshold to `OpeningLessonLayout.sidePanelBreakpoint()` and requires an internal details scroller. One Playwright E2E then checks the actual 740 × 420, 130% EN/RO lesson: no document overflow, both captions, adjacent details, a square within 2 px of the native model, stable geometry across Next/Previous, and embedded screenshots. Its report records the browser, source commit, bundle hash, actions and point assertions. This Web control does not replace the separate signed-APK capture.

```powershell
mvn -B -ntp -pl atf-tests -am test '-Dtest=OpeningLessonTest,BoardSizingGovernanceTest,ChessWebOpeningStudyTest,ChessWebOpeningLandscapePlaywrightE2e' '-Dsurefire.failIfNoSpecifiedTests=false' "-Dchess.web.bundle=$site" "-Dchess.web.playwright.browser=$edge" "-Dchess.web.playwright.source=$sourceCommit" "-Dchess.web.opening.extent=$openingExtent" "-Dchess.extent=$componentExtent"
```
- In sanity, open Italian Game C54 as White at `0 / 12`, then reveal `e2–e4`. Repeat at a 1.3× font scale on a compact 360 × 640 logical-unit profile and a 1280 × 900 landscape profile.
- The target side lengths are 288 and 592 units. Compare board position before and after the hint, the outline on `e2`, complete text, and controls measuring at least 48 units.
- Record Android density and usable area, the Web viewport, and paired captures in Extent. [Lessons](../docs/board/openings.md) · [Study probes](../web/README.md#study)

On Android, run sanity with `-OpeningsOnly`. The probe plays the indicated destination in the Italian Game and the AI suggestion compatible with the lesson. It checks the message for the AI-suggested Spanish line, navigation in both directions, replay from an earlier position, and a board oriented for Black.

With two presses of **Next**, the probe compares coordinates and dimensions for the board and the `a1` and `h8` squares when **Continue lesson** appears and when **Lesson hint** returns. It uses the emulator window and two compact native measurements, up to 320 × 480 dp and 280 × 440 dp. Extent requires both comparisons, even when the total number of assertions is correct.

```powershell
mvn test '-Dtest=AndroidSanityPublication#publishOpeningSanity' "-Dchess.android.receipt=$receipt"
```

Set `$receipt` to `openings.txt` in the TMP directory printed by the runner. The report includes native assertions and frames for the catalog, hint, analysis, and replay.

For the signed APK, use `-Distribution -IncludeOpenings -SourceCommit <sha>`. The probe uses the same APK installed for the base sanity run and saves the receipt and captures in the `openings` subdirectory.

</details>

## Game and History

<details>
<summary>Checks and limits — Game and History</summary>

Verify matches, storage, and review in components. Use Android sanity for process restarts, native navigation, and rendered evidence.

<details>
<summary>Test owners, native probes, and Extent publication</summary>

`ChessGameBotSessionTest` checks the profile and color after restoration, turn ownership, and rejection of a duplicate reply. `ChessWebBotPublication` publishes the Edge probe at `/chess/` and compares the worker's move with the JVM move. [Web sanity with AI](../web/README.md#ai-match)

`-ActiveMatchOnly` checks the exact position after restarting on the player's turn. Publish the `active-match-prepare.txt` receipt with `AndroidSanityPublication#publishActiveMatchSanity`.

- `-PendingBotOnly` stops the process on the bot's turn in an Advanced game with the player as Black. On relaunch, the probe checks that there is a single legal reply after the history, and checks the profile and position.
- Publish `pending-bot-prepare.txt` with `AndroidSanityPublication#publishPendingBotSanity` and `-Dchess.android.receipt=$receipt`. Extent ties the captures to the APK, run, and distinct PIDs.

- `MatchControlsTest` checks menu controls in the active game, in history, and
  after the result. This includes draws only on the player's turn and the meaning
  of the **Let AI move** checkbox. `MatchToolbarResourcesTest` checks the shared
  header, touch targets, text fit, and RO/EN labels. The native probe opens the
  menu at 1.3× font scale, flips the board while preserving its coordinates,
  and checks the selected position in the move strip.

- `MatchStoreTest` runs production persistence with in-memory preferences and a fixed clock. It checks disjoint lists after migration and restart, atomic saving when the game ends, reuse of the archived slot, and the ten-active-game cap.
- `MatchListEntryTest` rejects constructing a row for the wrong menu. `MatchArchiveTest` also checks the analysis codec, cap, and checkpoint identity.

- `MatchListEntryTest` checks the displayed data for in-progress games, completed games, draws, resignations, and old saves. `MainMenuLayoutTest` checks Romanian and English text, the hierarchy of title, moves, and date, label contrast, and the **Back** button's position.
- `MatchSlotsTest` checks replacement order, manual control, and rejection of stale AI replies. Android keeps one flow per menu, with a list capture and a check that the game opens.

`ChessMatchTest` checks resumption from every position of a finished game, saving the new variation, castling, en passant, and position repetition. `GameReviewTest` checks missed mate, compared lines, ECO transposition, changes in classification with the threshold setting, cancellation, and estimation from the player's perspective. `GameReviewGovernanceTest` checks defaults, budget, Elo references, and legality of imported lines. [Method, interaction, and thresholds](../docs/board/game-review.md)

- For geometry, `GameReviewLayoutTest` checks the largest square, fixed controls, and space left for the explanation on compact and wide portrait profiles, including larger text. The same calculation positions the board in opening theory and **Why?**.
- `GameReviewGraphLayoutTest` checks selection at each point's center on narrow graphs and long games, rounding between points, endpoints, and cases with no usable width. `GameReviewTimelineTest` checks alignment with the game, the opening label disappearing after the first navigation action, cursor bounds, jumping to a key moment, replaying the variation, and returning to the played position with history preserved.

- The native probe, exact APK qualification flags and Extent publication are in [Android Game Review qualification](../docs/testing/android/apk-review.md#android-game-review-qualification).

`GameReviewTimelineTest` covers allowed and missed mate, promotion to queen and rook, a decisive capture, a compensated exchange, unequal horizons, and invalid older lines. `MatchStoreTest` verifies bookmark restoration after reopening storage, separate continuation, and invalidation when identity changes. `AndroidReceiptTest` rejects a substituted capture, phase taken from another run, and a reported restart with the same PID.

`GameReviewTest` reconciles the table with individual moves, including zeros and reversed roles when the player has Black. `MatchActionsTest` checks refusal, reopening the saved result, moving from history, and rejecting a save that overwrites checkmate. [Player flow](../docs/board/README.md#game-against-the-computer)

- For AI analysis, run `-AnalysisOnly`. The first phase starts from a saved game and checks the hint button in history, two plies in the variation, board geometry, and returning to the cursor with the save unchanged.
- The phase in `analysis-restore/` checks the position and hidden hint after restart. There are five assertions before the restart and two after it.
- `-IncludeManualAnalysis` also runs the manual board under the same ID.

- `MatchHintTest` checks variation order, the playable destination, exact promotion, and priority of manual selection. It includes a case where the suggested move belongs to the side that has already played.
- `MatchEvaluationTest` checks White's perspective, formatting, and bar proportions for an advantage, equality, and the result. `MatchSetupTest` checks color choices, AI depths, previous saves, and the engine's opening move when the human plays Black.
- `PlayerProfileTest` checks name validation, and `MainMenuLayoutTest` checks grouping and options in both dropdowns.

- `HintPreviewTest` checks engine steps on real positions, exact restoration, mate, compensated exchanges, and rejection of illegal lines. The Sicilian probe follows `…Qxf2+ Kxf2` and checks the difference from the starting position from Black's perspective.
- `MatchHintTest` covers one, two, and three lines and excludes a positive alternative beyond the 25 cp window. `HintComparisonTest` checks the shared ordering of the hint button, dialog, and tap-to-move in the Sicilian, Caro–Kann, and Catalan for both colors.
- Extent records the moves, shared horizon, and usage below the configured cap. The probes replay both lines, preserve the variation on returning, and reject a hint from another frame.
- The Réti and Alekhine check that the move stays in place when a reversal remains unconfirmed. The explanation checks a mating reply, an uncompensated capture, and the score difference.
- `AndroidReceiptTest` reproduces a substituted PNG and a foreign phase without an emulator, even when the metadata has been updated. Extent keeps the native results, ID, APK fingerprint, and captures verified against the instrumentation fingerprints.

```powershell
mvn test '-Dmaven.repo.local=target/maven-repo' '-Dtest=AndroidSanityPublication#publishMatchAnalysisSanity' '-Dchess.android.receipt=<run-directory>/analysis-prepare.txt'
```

`ChessMatchTest` checks reconstruction before and after the bot reply, access to historical positions, checkmate, castling, en passant, and repetition. After the puzzle phases, the runner starts with fresh data and executes `match-prepare`, `match-restore`, and `match-settled` in separate processes, retaining the game between them. It checks the starting position, arrows, direct selection, return to the last move, move locking in history, and the saved game's identity.

The native AI match shows one selected-move label. Its history sanity oracle compares that label with `MatchHistorySelection.at(match, ply).compact()` after navigation and restore; a wrong value reports expected and observed text. The manual Analysis board retains its full move-list oracle. Hint readiness, selected position and history text remain separate checks.

The native AI-match probe waits for a completed verified hint rather than treating the short UI-transition window as an engine deadline. The signed Android probe allows up to 90 seconds, reports the actual panel and bulb state on timeout, and still requires the exact selected position, hidden hint, legal recommendation, and unchanged saved game. The shorter 12-second window remains for ordinary UI transitions.

</details>

</details>

## Analysis Board

<details>
<summary>Checks and limits — Analysis Board</summary>

- `AnalysisLineTest` checks navigation, branching, special moves, and prefix export. A cursor in history can open review of the finished source game if the whole line preserves its moves.
- A different branch, in-progress game, or manually played mate uses study analysis. `GameReviewTest` checks analysis of all moves and the Elo criteria.
- `MatchSlotsTest` checks the tenth slot, refusal at capacity, and rejection of stale AI replies. `MainMenuLayoutTest` covers the localized menu entry.

- For Android, use `-ManualAnalysisOnly` or `-IncludeManualAnalysis`.
  The probe opens the board from the menu, plays `1.d4` outside the three
  initial suggestions, confirms the refreshed list, then switches between two
  paths sharing their first move and follows the Italian Game to the final ply
  on the full-screen fixed board. It checks the final move explanation, returning
  with the arrow, and closing the preview at the original cursor. After leaving
  the repertoire, it checks the engine hint. When returning to history, the
  capture shows the theory label under the fixed board. The final assertion
  confirms that the suggested move creates no saved game. `OpeningTheoryTest`
  covers the three paths, all YAML moves, transpositions, castling, and the
  transition from lessons to the ECO index and engine. It verifies the Alapin and
  the switch to the engine, branching in the French, and the Catalan suffix
  after transposition. It also checks `1.d4 Nf6 2.c4 g6`, where new positions
  produce three other paths, then one, and returning to history restores the
  list. Publish `manual-analysis.txt` with
  `-Dtest=AndroidSanityPublication#publishManualAnalysisSanity` and
  `-Dchess.android.receipt=$receipt`. The report has five assertions and one
  capture tied to the receipt. The probe confirms all four board corners in the
  PNG. On API 28, when logical and physical dimensions differ, it captures the
  full physical frame. In the combined run, the Extent publisher also checks
  the game phase ID in the parent directory. [Usage](../docs/board/README.md#analysis-board)

- `-MatchMenusOnly` runs both menus on the same installation. For separate development probes, use `-MatchSlotsOnly` or `-MatchArchiveOnly`.
- Publish with `AndroidSanityPublication#publishMatchSlotsSanity` or `#publishMatchArchiveSanity` and the phase receipt. Extent ties the assertion, embedded capture, and fingerprint to the same Android step.
- Execution identity includes the process, commit, distribution APK fingerprint, and a native run ID. `-MatchMenusOnly` uses one ID across Saved and Finished; separate probes generate their own ID. Extent rejects a missing or substituted native marker and a pair from different runs. [Saved and finished games](../docs/board/README.md#game-against-the-computer)

</details>

## Shared screen chrome

`UiChrome` defines control sizes and Back destinations. Android applies the policy in native views. Web consumes generated constants and routes.

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":20,"padding":8}}}%%
flowchart LR
    accTitle: Shared navigation policy
    accDescr: Java UiChrome feeds Android and Web. Both adapters share the same navigation policy.
    Policy["UiChrome"] -->|sets bounds| Android["Android"]
    Policy -->|exports| Web["Web"]
```

<details>
<summary><strong>Legend — policy and rendered evidence</strong></summary>

- **Android** applies the policy through `ChessHeader` and `CenteredControls`.
- **Web** receives the output of `GenerateUiChrome` for the DOM and CSS.
- **Shared cases** check both adapters. Native and MCP captures establish the actual rendered behavior.

</details>

<details>
<summary><strong>References — source and checks</strong></summary>

- [UiChrome.java](src/main/java/ro/atf/chess/locale/UiChrome.java)
- [BoardPanelLayoutTest.java](../atf-tests/src/test/java/ro/atf/chess/board/BoardPanelLayoutTest.java)

</details>

<details>
<summary>Layout contracts, fixtures and acceptance</summary>

- **Header and options.** Titles start beside Back and may wrap to two lines. Back keeps a 48 dp/CSS px target at enlarged text. Options sit at the right and open an anchored popup with internal scroll.
- **Game Review.** A full-width Web header keeps the leading inset and title bounds. Other Web headers center the Back and title group. The browser receipt checks 390 CSS px at 130% text. Android keeps its 16 dp inset. `NavigationGovernanceTest` checks both adapter declarations.
- **Controls and Back.** The move rail stays centered within 384 logical px. The compact **AI** checkbox keeps its accessible name and checked state. Back returns replay to source, puzzles to chapters and chapters to Home. The model preserves the variant, line cursor and saved game.
- **Components.** `UiChromeParityTest` and `chrome-contract.test.mjs` share `ui-chrome-cases.json`. Coverage includes narrow, compact, short, landscape, desktop and fractional-density windows at enlarged text. Wrong routes, offscreen popups and generated drift fail.
- **Native overlay.** Measure popup content before anchoring it and lay out its child in a scroll area. Compare fixed board bounds and only unoccluded pixels after opening. Top-align enlarged captions. `AndroidAdapterApiTest` guards API 28 Java adapter and instrumentation compatibility, including `Stream.toList()`.
- **Paired rendering.** Use `1.e4 c5 2.c3 h5` for Alapin history and `1.f3 e5 2.g4 Qh4#` for Review and **Why?**. Each adapter records source, variant, cursor, legal controls and returned state. Collect actual observations on each platform.
- **Qualification.** `GenerateUiChrome` must reproduce the tracked module. UI-only reuse records the qualified engine commit and digest. [APK–Web matrix](../web/parity.md) · [Release process](../docs/release/README.md)

</details>

## Analysis reuse components

- **OpeningReferenceComponentTest** visits every current catalog frame without a live search provider, checks legal continuations and White deltas, and rejects stale producer fields, duplicate prefixes and illegal PVs. A removed leaf must invoke the live provider exactly once. The mocked Web controller also checks the localized reference label, provenance and cycling without another request.
- **ReviewJournalComponentTest** uses actual native comparisons and preference transactions: aggregation parity, restart, missing work, branch trimming, policy/version corruption, illegal evidence, replaced owner, failed commit and collector cancellation. Completed raw comparisons remain separate from the final classification context.
- **ReviewProgressWebComponentTest** runs eight Node cases with controlled workers/storage: retention, stale writer, joining, coalescing, durable-write barrier, failure/retry and surviving partial work. The existing opening wrapper runs all 26 controller cases. Both wrappers publish audited assertions through ATF Reporting. No browser or emulator is involved.

- **ReviewIncrementalPersistenceComponentTest** connects the real background collector to MatchStore. It verifies one durable native comparison per played move, interruption after ply two, recovery with only two missing writes, and exact cached-score aggregation without a new provider call. Recreating the store is a component simulation of restart; it does not claim an Android process probe.

- **HintSelectableLinesComponentTest** checks all measured catalog frames, one/two/three-line playback and rejection of a fourth candidate before the native slots. Six additional DOM cases exercise every tab, its active state and independent cursor in both languages; they retain all earlier controller comparisons. [Source conventions](../docs/board/analysis-sources.md)

- The two opening replay-sizing cases use controlled source widths of 288, 344, 468 and 592 px. They require one capture per opening, stable geometry across tabs/steps, a new capture after reopening, and removal of the sizing override for ordinary dialogs. CSS checks keep the lesson-board guard while admitting only the scoped replay frame. Actual pixel fit is checked separately through MCP.

- The three-choice replay layout contract keeps every hint selector on one row at 288, 344, 468 and 592 px source widths. Buttons share the available width, preserve the touch height and keep their labels to one line; the global wrapping rule remains for unrelated line collections. This is CSS/component evidence, not a rendered screenshot.

Run from the isolated checkout with JDK 21 and Node; choose an external work directory for TMP and Extent.

```powershell
$env:TMP = $workRoot
$env:TEMP = $workRoot
mvn -pl atf-tests -am test '-Dtest=OpeningReferenceComponentTest,HintSelectableLinesComponentTest,ReviewJournalComponentTest,ReviewIncrementalPersistenceComponentTest,ReviewProgressWebComponentTest,ChessWebOpeningStudyTest,GameReviewTest' '-Dsurefire.failIfNoSpecifiedTests=false' "-DargLine=-Djava.io.tmpdir=$workRoot" "-Dchess.extent=$workRoot/analysis-reuse.html"
```

Compile both Android and TeaVM after shared-code changes. Component and compilation receipts establish their own boundaries; APK/Web rendering, physical restart and quota behavior in a real browser require separately selected platform evidence. [Opening data](../docs/board/openings.md#measured-opening-references) · [Journal contract](../docs/board/game-review.md#persistent-per-move-work)

[Audit API and package extraction](../atf-tests/README.md) define the compatibility boundary and focused-suite execution.
