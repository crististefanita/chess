# Puzzle verification

## Overview

Verify catalog choices, reward updates and continuation using fixed legal positions. Use the Android or Web acceptance owner for observations tied to packaging or actual input. [Testing strategy](../../README.md)

## Tactics and scoring

<details>
<summary><strong>Checks and limits — Tactics and scoring</strong></summary>

- `QuestRewardsTest` checks the streak across chapters, the bonus cap, restoration of an assisted attempt, previous scores, and totals. `TacticsCatalogTest` checks the unique key move, absence of an immediate mate, continuity of IDs, and gains that withstand legal replies at the end of the line.
- `QuestPayoffTest` checks resuming from intermediate stages, captures, the alternative ending, and restoring older solutions. The YAML gives the provenance of the positions.
- The fingerprint contains the key move and material gain recalculated by chess.js.

- `QuestDefenseStudyTest` checks every study in the [explanation catalog](../../../../chess-core/src/main/resources/quest-defense-studies.yaml). It checks the key move, legal reply, language, board material balance, and compatibility with saved progress.
- The `measuresHardOnReviewedDefensesWithoutGivingItTheLesson` probe measures key moves and subsequent moves separately. For each fixed position, the engine receives only the board and the Hard profile.
- Agreement with the study line remains a measurement, while legality and the cap are assertions.

For Tactics explanations, run `run-android-sanity.ps1 -TacticsExplanationOnly` with the ADB parameters in [Android sanity](../../README.md#android-sanity). From the board, the probe opens the normal replay for `tactic-002` and the study with the `…Kg8` reply for `tactic-043`. It verifies navigation, displayed material, and retention of points after closing.

Publish `android-tactics-explanation.html` with `-Dtest=AndroidSanityPublication#publishTacticsExplanationSanity` and `-Dchess.android.receipt=<run-directory>/tactics-explanation.txt`. Extent includes the captures and checks the run ID, receipt, and PNG fingerprints reported by instrumentation.

- For the last move in `training-069`, run `-TrainingFinishOnly`. `QuestPayoffTest` checks the immediate objective, the legal line after `Rd8+`, and scoring exactly once.
- Sanity checks access to the explanation after check, replay on the board, progress retention, and reopening the explanation after solving. Publish the report with `-Dtest=AndroidSanityPublication#publishTrainingFinishSanity` and the `training-finish.txt` receipt.

```powershell
node scripts/verify-tactics.cjs $chessJs chess-core/src/main/resources/tactics.yaml chess-core/src/main/resources/tactics.sha256
```

</details>

## Resuming puzzle explanations

<details>
<summary><strong>Checks and limits — Resuming puzzle explanations</strong></summary>

[QuestReplayTest](../../../../atf-tests/src/test/java/ro/atf/chess/QuestReplayTest.java)
uses catalog positions to verify the saved ply in Mate in 2, every frame in
both directions in Mate in 3, and the exact award of 10 points.

The native probe keeps checks for the controls at larger font size, opening
after the saved defense, board rotation, piece pixels, and progress after
closing the explanation. Even when two moves end on the same square, the
piece positions distinguish the defense from the final frame.

- On Android 9, at 720 × 1280 logical and 320 dpi, the UI Automation screenshot can crop the physical 1080 × 1920 frame. The probe checks the board and controls in the window, then uses the full frame and checks all four board corners in the PNG.
- At native 1080 × 1920, it uses UI Automation. Both runs use a 1.3× font scale.
- The replayDisplay receipt records the profile and capture source. [Geometry test](../../../../atf-tests/src/test/java/ro/atf/chess/ScreenCaptureGeometryTest.java)

</details>

## Puzzle progress

<details>
<summary><strong>Checks and limits — Puzzle progress</strong></summary>

Check scoring, navigation, saved progress, and chapter geometry in the JVM. Keep native probes for the rendered board, controls, and saved state across process restart.

<details>
<summary><strong>Chapter suites, native probes, and catalog checks</strong></summary>

`AppLanguagePreferenceTest` verifies the default selection, language
persistence, and a rejected write. `MainMenuLayoutTest` pins **Settings** in
the Profile group. The `-PuzzleUxOnly` probe selects both languages in the
selector, reopens the menu, and checks **Openings** after switching, with
the game, profile, and progress preserved.

- `QuestHintTest` covers piece → move → explanation. `PuzzleExplainLayoutTest`
  checks the explanation structure, 48 dp controls, and space reserved for
  **Danger**. The hint bulb, arrow, and book distinguish the three actions
  on screen. The explanation puts the title and exit in the header. The move
  and evidence scroll beneath the fixed board. The `-PuzzleMateReplayOnly` and
  `-PuzzleDangerOnly` probes keep native checks of the line and marker.

- The six chapter headers show chapter points and the global streak once two consecutive puzzles have been solved. The arrows and hint button sit under the board.
- The header menu shows options in the same area, preserving the board position and side length. **Flip board** changes the orientation, and **Main menu** preserves the puzzle, ply, and rewards before returning to the main screen.
- The system **Back** command closes the options first. From the game screen, it returns to **Puzzles**.
- Details can scroll. The reserved area keeps one status row and room for options so that the board uses the full width when it fits.

| Probe | Contract covered |
|---|---|
| `PuzzleChromeLayoutTest` | Compact score height at 280/320 dp, measured one- or two-line fallback, and preserved 48 dp footer targets. |
| `PuzzleChromePresentationComponentTest` | Android/Web score clipping, compact lamp glyphs and unchanged 48 dp touch targets. |
| Android sanity with `-PuzzleUxOnly` | Checks all six chapters in Romanian and English. Opens options, flips the board, and returns with progress preserved. Checks board geometry and control locking at bounds, during a reply, or before a solve. |

- Run `-PuzzleUxOnly -PuzzleLanguage ro` at 720 × 1280 and 320 dpi and `-PuzzleUxOnly -PuzzleLanguage en` at 1080 × 1920 and 440 dpi, both at a 1.3× font scale. Publish the six checkpoints from each run with `AndroidSanityPublication#publishPuzzleUxSanity`.
- Extent ties each comparison and embedded capture to the native receipt. The identifiers `puzzle_options`, `puzzle_flip_board`, `puzzle_main_menu`, `puzzle_points`, `puzzle_streak`, `quest_previous`, and `quest_next` let you check the controls through the accessibility tree.

`BoardPanelLayoutTest` checks the maximum width of the game and replay boards
at four widths, plus a short window and larger text. The Android probe
`-PuzzleDangerOnly` compares the game, puzzle, and explanation in the same window.

- `QuestDangerTest` checks mate in the final position, captures for both colors, a recapture that cancels the gain, stalemate, a pinned piece, and en passant. On Android, `-PuzzleDangerOnly` checks activation on request, hiding the marker when navigating, the accessible reason, and points retention.
- Publish the `puzzle-danger.txt` receipt through `AndroidSanityPublication#publishPuzzleDangerSanity`. Extent ties the assertions and captures to the same run and APK.

- `QuestStoreTest` uses the production store with in-memory preferences. It checks resuming the cursor by ID in **Tactics** and **Tactical training**, solving without duplicate points, the shared streak, and separate totals.
- It covers legacy preferences and retry after a rejected write. `QuestProgressTest` checks the next unsolved puzzle after the catalog grows.

- `QuestCatalogTest` checks 1,238 distinct public positions and 24 independent positions. `TacticsCatalogTest` checks the material proof for the 114 Tactical training exercises and the independent set.
- `MainMenuLayoutTest` checks titles and totals. `ChessComponentSuite` runs without an emulator.
- `DocumentationGovernanceTest` and `ReleaseGovernanceTest` verify local links, the version, and the download section.

When the material catalog changes, run the key and fingerprint verification for each affected chapter. The verifier also reconstructs the lines published in `payoff-line`, including legal replies after the last move. The fingerprint continues to track the key move and the result at a three-ply horizon.

```powershell
node scripts/verify-tactics.cjs $chessJs chess-core/src/main/resources/training.yaml chess-core/src/main/resources/training.sha256
node scripts/verify-tactics.cjs $chessJs atf-tests/src/test/resources/tactical-transfer-holdout.yaml atf-tests/src/test/resources/tactical-transfer-holdout.sha256
node scripts/verify-tactics.cjs $chessJs chess-core/src/main/resources/intermezzo.yaml chess-core/src/main/resources/intermezzo.sha256
```

</details>

</details>

## Native Hard puzzle studies

`HintCandidateCoverageTest` checks the four Sicilian roots, raw scores, queen safety, counterexamples, fallback and small budgets. `StockfishFenAuditTest` checks FEN origin, clocks and rejection of borrowed projections. [Procedure, inventory and limits](hard-puzzle-study.md)

`NativeMateDefenseBenchmarkTest` recomputes all mating exercises offline against every legal defense and shares `NativeMateAudit` with the focused components. [Commands and limits](hard-puzzle-study.md#qualification-and-next-steps)

The Ruy accepted-offer fix is protected by `RuyReplyTest`, including the Scandinavian
transfer counterexamples and the legal mirrored admission. `ScotchWitnessTest` retains
the next independent root/checkmate witness. `RuyComparisonBenchmarkTest` and
`ScotchContinuationBenchmarkTest` keep unresolved continuation quality explicitly red;
they are not ordinary green component assertions or emulator journeys. [Audit method](learning-archive.md)

`ScotchPromotionEvidenceTest` covers whole-line promotion and source substitution
offline, using all 28 raw H17/H19 phases of a rejected repair. It shares
`CoachingLineEvidence` with study publication. `ScotchReviewClassificationBenchmarkTest`
adds the actual one-turn review classification to the unresolved runtime goals.
[Root and full-line admission](learning-archive.md#root-and-full-line-admission)
