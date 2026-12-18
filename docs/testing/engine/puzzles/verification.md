# Puzzle verification

## Overview

Use the feature guide to choose the action to reproduce. Verify the saved puzzle identity, position and points separately from layout and device navigation. [Player guide](../../../board/README.md#difficulty-and-progress)

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":20,"padding":8}}}%%
flowchart LR
    accTitle: Choose the proof for a puzzle change
    accDescr: JVM checks observe rules and saved progress. The Android probe observes the packaged app and supplies a receipt for Extent.
    A["Puzzle behavior"] -->|selects| B["Rules and state"]
    B -->|checks| C["JVM checks"]
    A -->|selects| D["Rendered Android"]
    D -->|captures| E["Original receipt"]
    E -->|publishes| F["Extent"]
```

<details>
<summary><strong>Legend — choose the layer</strong></summary>

- Component tests observe the rules, history and scoring without a device.
- The Android probe observes rendering and actions in the packaged app.
- The publisher imports the original run and its image fingerprints.

</details>

<details>
<summary><strong>References — source and checks</strong></summary>

- [Puzzle replay](../../../../atf-tests/src/test/java/ro/atf/chess/puzzle/QuestReplayTest.java) · [Android runner](../../../../scripts/run-android-sanity.ps1) · [Receipt publisher](../../../../atf-tests/src/test/java/ro/atf/chess/android/evidence/AndroidSanityPublication.java)

</details>

| Goal | Start here |
|---|---|
| A legal solution, payoff or reward | [Tactics and scoring](#tactics-and-scoring) |
| The same frame after closing or reopening | [Resuming puzzle explanations](#resuming-puzzle-explanations) |
| Progress, board size or menu behavior | [Puzzle progress](#puzzle-progress) |
| What the ordinary Hard opponent finds | [Native Hard puzzle studies](#native-hard-puzzle-studies) |

## Tactics and scoring

| Check | What it proves |
|---|---|
| [Catalog and solution](../../../../atf-tests/src/test/java/ro/atf/chess/puzzle/TacticsCatalogTest.java) | Unique key, legal payoff, stable IDs and replies after the published line. |
| [Payoff and saved attempts](../../../../atf-tests/src/test/java/ro/atf/chess/puzzle/QuestPayoffTest.java) | Intermediate stages, alternative endings and restored progress. |
| [Native Hard decision and conversion](../../../../atf-tests/src/test/java/ro/atf/chess/engine/hard/puzzle/NativeHardMaterialFinishTest.java) | Compare alternatives within the node budget. Replay the endgame against multiple defenses and verify checkmate. |
| [Equivalent finish](../../../../atf-tests/src/test/java/ro/atf/chess/puzzle/study/QuestForcedPayoffTest.java) | Prove the material against every legal defense and restore the move actually played. |
| [Awards](../../../../atf-tests/src/test/java/ro/atf/chess/puzzle/progress/QuestRewardsTest.java) | Streak, cap, duplicate-award prevention and separate totals. |
| [Explanation studies](../../../../atf-tests/src/test/java/ro/atf/chess/puzzle/study/QuestDefenseStudyTest.java) | Key, legal defense, locale and material. Hard receives the board and level before the authored answer is used for comparison. |

The chapter fingerprint covers the key and result at three plies. The independent verifier replays the reference line and each reviewed continuation. It checks every legal reply at the finish and allows one move to recover the required gain on a continuation. The independent set stays in test resources.

<details>
<summary><strong>Verify the affected catalog or holdout</strong></summary>

Use `$chessJs` for the installed chess.js module. Run the command that owns the changed data.

```powershell
node scripts/verify-tactics.cjs $chessJs chess-core/src/main/resources/tactics.yaml chess-core/src/main/resources/tactics.sha256
node scripts/verify-tactics.cjs $chessJs chess-core/src/main/resources/training.yaml chess-core/src/main/resources/training.sha256
node scripts/verify-tactics.cjs $chessJs chess-core/src/main/resources/intermezzo.yaml chess-core/src/main/resources/intermezzo.sha256
node scripts/verify-tactics.cjs $chessJs atf-tests/src/test/resources/tactical-transfer-holdout.yaml atf-tests/src/test/resources/tactical-transfer-holdout.sha256
```

</details>

## Resuming puzzle explanations

| Contract | Component |
|---|---|
| Keep the saved defense and move cursor in both directions. | [Replay](../../../../atf-tests/src/test/java/ro/atf/chess/puzzle/QuestReplayTest.java) |
| Show the piece hint, move hint and explanation in order. | [Hint stages](../../../../atf-tests/src/test/java/ro/atf/chess/puzzle/QuestHintTest.java) |
| Keep the board square, 48 dp targets and space for Danger. | [Explanation layout](../../../../atf-tests/src/test/java/ro/atf/chess/puzzle/layout/PuzzleExplainLayoutTest.java) · [Board size](../../../../atf-tests/src/test/java/ro/atf/chess/board/BoardPanelLayoutTest.java) |
| Distinguish a real threat from an illegal or neutralized capture. | [Danger](../../../../atf-tests/src/test/java/ro/atf/chess/puzzle/QuestDangerTest.java) |

<details>
<summary><strong>Verify the rendered explanation</strong></summary>

For the rendered explanation, inspect the original `replayDisplay` receipt and all four board corners. At 1.3× text scale, the native runner may use a complete frame when UI Automation crops the logical 720 × 1280 profile. The 1080 × 1920 profile can use UI Automation. [Capture geometry](../../../../atf-tests/src/test/java/ro/atf/chess/board/ScreenCaptureGeometryTest.java)

</details>

## Puzzle progress

[Resume by puzzle ID](../../../board/README.md#resume-a-puzzle) and [save progress and points](../../../board/README.md#save-progress-and-points) describe the player flow. Use the same ID and compare the saved position, solved status and points after reopening.

- **Saved state.** Resume by ID after catalog growth, retry a rejected write, and award a solved exercise once. Check shared streak and chapter totals at the storage boundary. [Progress](../../../../atf-tests/src/test/java/ro/atf/chess/puzzle/progress/QuestProgressTest.java) · [Store](../../../../atf-tests/src/test/java/ro/atf/chess/puzzle/progress/QuestStoreTest.java)
- **Alternate routes.** Reopen with the defense still pending, verify the move and position, and finish the route once. Check the same flow in the compiled browser worker. [Store](../../../../atf-tests/src/test/java/ro/atf/chess/puzzle/progress/QuestStoreTest.java) · [Web worker](../../../../web/tests/study/lessons/study-quests-worker.test.mjs)
- **Navigation.** Keep options, flip and Back consistent with the allocated board area. Check locale persistence and footer targets with their component owners. [Language](../../../../atf-tests/src/test/java/ro/atf/chess/locale/AppLanguagePreferenceTest.java) · [Chrome](../../../../atf-tests/src/test/java/ro/atf/chess/puzzle/layout/PuzzleChromeLayoutTest.java) · [Android/Web presentation](../../../../atf-tests/src/test/java/ro/atf/chess/puzzle/layout/PuzzleChromePresentationComponentTest.java)
- **Catalog.** Check public uniqueness and keep the independent holdout separate. Consult the current test for counts. [Catalog inventory](../../../../atf-tests/src/test/java/ro/atf/chess/puzzle/QuestCatalogTest.java)

[Published persistence evidence](../../../../artifacts/puzzles/progress-verification.md)

<details>
<summary><strong>Select an Android probe and publish its receipt</strong></summary>

Pass the relevant switch to `scripts/run-android-sanity.ps1`. In Maven, use `-Dtest=AndroidSanityPublication#<method>` and `-Dchess.android.receipt=<receipt-path>`. Use the original run folder and its captured frames.

| Switch | Receipt | Publication method |
|---|---|---|
| `-TacticsExplanationOnly` | `tactics-explanation.txt` | `publishTacticsExplanationSanity` |
| `-TrainingFinishOnly` | `training-finish.txt` | `publishTrainingFinishSanity` |
| `-PuzzleMateReplayOnly` | `puzzle-mate-replay.txt` | `publishPuzzleMateReplaySanity` |
| `-PuzzleDangerOnly` | `puzzle-danger.txt` | `publishPuzzleDangerSanity` |
| `-PuzzleUxOnly` | `puzzle-ux.txt` | `publishPuzzleUxSanity` |

- Run the six-chapter navigation probe in `ro` at 720 × 1280 / 320 dpi and in `en` at 1080 × 1920 / 440 dpi, both at 1.3× text. Check that opening options or flipping preserves the board geometry and that Back closes options first.
- Use `puzzle_options`, `puzzle_flip_board`, `puzzle_main_menu`, `puzzle_points`, `puzzle_streak`, `quest_previous` and `quest_next` to identify the controls in the accessibility tree.

Extent binds the assertions and capture fingerprints to the run and APK. [Native prerequisites](../../README.md#android-sanity) · [Receipt publisher](../../../../atf-tests/src/test/java/ro/atf/chess/android/evidence/AndroidSanityPublication.java)

</details>

For browser behavior use the [Web acceptance checks](../../README.md#web-engine-parity).

## Native Hard puzzle studies

| Evidence | Owner |
|---|---|
| Legal candidates, exact scores, fallback and fixed budgets | [Hint candidate coverage](../../../../atf-tests/src/test/java/ro/atf/chess/engine/coaching/HintCandidateCoverageTest.java) |
| Oracle origin, clocks and full legal prefix | [FEN audit](../../../../atf-tests/src/test/java/ro/atf/chess/engine/stockfish/StockfishFenAuditTest.java) |
| Ordinary Hard against all legal mate defenses | [Native mate benchmark](../../../../atf-tests/src/test/java/ro/atf/chess/engine/hard/puzzle/NativeMateDefenseBenchmarkTest.java) |
| Root, full continuation and rejected receipts | [Promotion negative control](../../../../atf-tests/src/test/java/ro/atf/chess/engine/tactics/material/ScotchPromotionEvidenceTest.java) |

The [evidence status](../../../../artifacts/engine/calibration/status.md) tracks first accepted moves, complete authored routes and checks against all legal defenses.

Use the [study procedure](hard-puzzle-study.md) to freeze the inventory and the [learning archive](learning-archive.md#root-and-full-line-admission) to interpret independent H17/H19 comparisons. The opt-in Ruy and Scotch continuation benchmarks record their own quality verdicts. [Ruy](../../../../atf-tests/src/test/java/ro/atf/chess/engine/coaching/opening/RuyComparisonBenchmarkTest.java) · [Scotch](../../../../atf-tests/src/test/java/ro/atf/chess/engine/coaching/opening/ScotchContinuationBenchmarkTest.java)
