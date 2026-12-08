# Android sanity procedures

## Overview

Select the smallest native phase that answers the change. The instrumentation owns device observations; the publisher accepts original receipts tied to that execution. [Testing strategy](../README.md)

## Android Sanity

Use an emulator for observations that require Android. Start from a dedicated checkout below `TEMP`. The launcher requires PowerShell 7, ADB, a serial and the shared lease file. Install SDK Platform 36 and prepare the matching APK and instrumentation APK before selecting a phase.

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":20,"padding":8}}}%%
flowchart LR
    accTitle: How board sanity evidence reaches Extent
    accDescr: The instrumentation produces phase receipts. The publisher checks their run identity and reports the verdict.
    Device["Sanity"] -->|records| Receipt["Receipt"]
    Receipt -->|import| Report["Extent"]
```

<details>
<summary><strong>Legend — installed app and evidence</strong></summary>

- The sanity APK has application ID `ro.atf.chess.android.sanity`. The signed distribution uses `ro.atf.chess.android` and requires the exact source SHA.
- The board runner records `prepare`, `restore`, `match-prepare`, `match-restore` and `match-settled`. The publisher checks one run ID, distinct PIDs and the expected captures.
- Test the Android adapter itself with `AndroidStockfishCoachingTest` in Maven/JUnit. Instrumentation provides the evidence for the real device and process lifecycle.

</details>

<details>
<summary><strong>References — build, runner and publisher</strong></summary>

- [App build](../../../android/app/build.gradle)
- [Sanity launcher](../../../scripts/run-android-sanity.ps1)
- [Receipt publisher](../../../atf-tests/src/test/java/ro/atf/chess/AndroidSanityPublication.java)
- [Offline receipt tests](../../../atf-tests/src/test/java/ro/atf/chess/AndroidReceiptTest.java)

</details>

### Select a native phase

| Need to observe | Start here |
|---|---|
| Installed match analysis through a real restart | `-AnalysisOnly` |
| Compact analysis in both locales | `-AnalysisOnly -CompactMatchAnalysisOnly` |
| Full board sanity and its own Extent report | Run without a phase selector. |
| Game Review through a real restart | [`-GameReviewOnly` and its three receipts](apk-review.md#android-game-review-qualification) |
| Compact replay and supplemental UI evidence | [UI evidence scopes](ui-promotion.md#android-selectors-and-receipts) |

<details>
<summary><strong>Build the APKs and run on the reserved device</strong></summary>

Run the development example or the signed example from the TMP checkout. Supply `$adb`, `$serial` and `$leaseFile` for the reserved device. Load the signing configuration before building the signed variant. [Signing and qualification](../../release/README.md#qualification-and-publication)

<!-- chess-pair: example -->
```powershell
Push-Location android
try {
    .\gradlew.bat :app:assembleSanity :app:assembleSanityAndroidTest
    if ($LASTEXITCODE) { exit $LASTEXITCODE }
} finally { Pop-Location }
./scripts/run-android-sanity.ps1 -Adb $adb -Serial $serial -LeaseFile $leaseFile -AnalysisOnly
```

<!-- chess-pair: example -->
```powershell
$sourceCommit = (git rev-parse HEAD).Trim()
Push-Location android
try {
    .\gradlew.bat -Pj7Distribution :app:assembleRelease :app:assembleReleaseAndroidTest
    if ($LASTEXITCODE) { exit $LASTEXITCODE }
} finally { Pop-Location }
./scripts/run-android-sanity.ps1 -Adb $adb -Serial $serial -LeaseFile $leaseFile -Distribution -SourceCommit $sourceCommit
```

The launcher refuses a pre-existing distribution installation. For source compatibility, run `gradlew.bat :app:lintDebug` from `android` separately. The app supports API 26 and later. The game and lessons use system navigation on API 26–32 and the platform callback from API 33.

</details>

<details>
<summary><strong>Inspect or republish board sanity evidence</strong></summary>

1. `prepare` checks the menu, color, both hint tiers, and fit in Romanian at 1.3×. It records two Tactics positions, the pending Tactical training position, the Mate in 2 pause of at least 650 ms, and the pending second defense in Mate in 3.
2. After force-stop, `restore` observes the pending reply, five-solve milestone, restored Tactics position and points, and the second unsolved Tactical training puzzle. The three match phases exercise preparation, restoration and settlement in separate processes.
3. Match all five receipts and captures to `execution.json`. Extent checks the 58 ID–label pairs in `prepare`, the 26 comparisons in `restore` and the match receipts. An `-AnalysisOnly` run has its own receipts and returns before this board publisher.

To republish, copy the original receipt group into a fresh directory without an existing `android-board-sanity.html`. Use `-Dtest=AndroidSanityPublication#publishBoardSanity`, point `chess.android.receipt` to `prepare.txt` and use the `chess.android.runId` from `execution.json`.

`AndroidReceiptTest` checks the offline report and rejects missing assertions, duplicate IDs, substituted labels and foreign phases. Its resume case rejects a foreign Tactical training label even when the total matches.

</details>

## Upgrading saved progress

Exercise legacy records, retention and write failures in JVM components. Use the [signed progress-upgrade procedure](progress-upgrade.md#signed-upgrade-probe) when the contract spans two installed APK versions.

## Shared replay on a compact screen

Use the [compact Android replay probe](android-replay.md#compact-release-probe) for the signed APK, 1.3× text and both locales. For cursor restoration after rotation, use the [open replay probe](android-replay.md#rotation-while-replay-is-open).

## TalkBack probe

<details>
<summary><strong>Checks and limits — TalkBack probe</strong></summary>

1. Enable TalkBack on the emulator. In **Mate in 1**, open **Hint**, then **Show move**. Touch the side to move and swipe right twice through emulator touch input. After each gesture, capture the Android `TYPE_VIEW_ACCESSIBILITY_FOCUSED` event and the frame with the focus. Repeat after **Flip board**. [Emulator touch input](https://developer.android.com/studio/run/emulator-console)
2. Use a deterministic position with Black to move and a black queen on d8, then navigate to h4 with either color at the bottom. Record the current device, API, focus events, and captures in the Extent run. Do not reuse a result from another run.
3. `QuestHintTest` checks projection in both orientations. The sanity run checks updates to native links. The swipe probe has its own report and uses focus events as evidence.

To republish, run `TalkBackPublication#publishTalkBackGestures` from the TMP copy and specify the log through `-Dchess.talkback.gestures`. The single-probe log contains `J7FocusProbe` events and `J7ProbeMarker` markers from `BLACK_ANCHOR_START` to `WHITE_DESTINATION_END`. Put `emulator.json`, the `BLACK-color.png`, `BLACK-PIECE.png`, and `BLACK-DESTINATION.png` captures, and their `WHITE-*` counterparts in the same directory.

- For speech, enable **Display speech output**. On the fifth solve, compare the single mate and milestone announcement with what is announced after flipping, returning from the menu, and restarting.
- Keep synthesized PCM only when diagnosing speech output; record the announced text and focus transitions with the current Extent run.

### Game Review

- Enable TalkBack and **Explore by touch** on the emulator. Run the native `talkback-review-ro` and `talkback-review-en` phases from the TMP copy.
- Both use the same archived game. Focus the graph, then the selected move.
- Enter **Why?** and return with **Back**. Check focus on the button that opened the explanation and the saved ply.

On API 28, TalkBack 7.2 synthesized position 3 of 4 and White's score of zero percent once per language. The probe also captured audio for the selected move and on returning to **Why?**. `GameReviewGraphLayoutTest` verifies the same graph point and score formatting offline. [Web screen reader](../../../web/README.md#screen-readers-in-game-review)

- To audit speech, run `TalkBackPublication#publishGameReviewTalkBack` with `-Dchess.talkback.review` pointing to the `run-<id>` directory. For each language, keep the native receipt, execution metadata, and three captures together.
- The shared `talkback.log` contains `J7ReviewProbe` action boundaries and `J7ReviewSpeech` receipts with text and PCM audio accepted by the observer for the TalkBack process. Extent verifies identity, digests, and announcements in each interval.
- [Web probe](../../../web/README.md#screen-readers-in-game-review)

[Chessboard](../../board/README.md) · [Release process](../../release/README.md)

</details>
