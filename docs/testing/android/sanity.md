# Android sanity procedures

## Overview

Select the smallest native phase that answers the change. The instrumentation owns device observations; the publisher accepts original receipts tied to that execution. [Testing strategy](../README.md)

## Android Sanity

Use an emulator for observations that require Android. Start from a dedicated checkout below `TEMP`. The launcher requires PowerShell 7, ADB, a serial and the shared lease file. Install SDK Platform 36 and prepare the matching APK and instrumentation APK before selecting a phase.

<details>
<summary><strong>Check the ADB server, boot and API level</strong></summary>

Before building, check the device through the same ADB server the runner will use. Use its `-AdbHost` and `-AdbPort` values, which default to `localhost` and `5037`. Require the `device` state, completed boot (`1`) and an API level at least as high as `minSdk` in [Gradle](../../../android/app/build.gradle).

<!-- chess-pair: example -->
```powershell
$adbHost = 'localhost'
$adbPort = 5037
$adbServer = @('-H', $adbHost, '-P', "$adbPort")
& $adb @adbServer devices -l
& $adb @adbServer -s $serial get-state
& $adb @adbServer -s $serial shell getprop sys.boot_completed
& $adb @adbServer -s $serial shell getprop ro.build.version.sdk
```

These commands read device state. Instrumentation, receipts and captures establish the sanity result.

</details>


```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":20,"padding":8}}}%%
flowchart LR
    accTitle: Follow the five native board sanity phases
    accDescr: Restore puzzle progress after a force-stop, reset the test package for the match and observe the pending and settled AI reply in separate processes.
    Prepare["prepare"] -->|force-stop| Restore["restore"]
    Restore -->|reset test data| Match["match-prepare"]
    Match -->|force-stop| Resume["match-restore"]
    Resume -->|force-stop| Settled["match-settled"]
    Settled -->|check 5 receipts| Report["Extent verdict"]
```

<details>
<summary><strong>Legend — two fixtures, five processes and one report</strong></summary>

- **Puzzle fixture.** `prepare` saves progress with a defense pending. `restore` reopens after force-stop, resumes pending work and checks the saved chapter progress. After a successful restore, the launcher force-stops and clears the test package for the match fixture.
- **Match fixture.** `match-prepare` commits the human move before the AI reply. `match-restore` verifies exactly one reply and inspects history. `match-settled` opens after another force-stop and checks that the saved reply is not played a second time.
- **Admission.** Each phase must pass before the runner advances. The publisher reads the original rows and captures, checks the expected run ID, requires five distinct PIDs and records a failing verdict for incomplete evidence.
- **Build.** Development uses `ro.atf.chess.android.sanity`. A signed run uses `ro.atf.chess.android` with the reviewed source SHA. `AndroidStockfishCoachingTest` covers adapter routing without Android instrumentation.

</details>

<details>
<summary><strong>References — build, runner and publisher</strong></summary>

- [App build](../../../android/app/build.gradle)
- [Sanity launcher](../../../scripts/run-android-sanity.ps1) · [BoardSanity](../../../android/app/src/androidTest/java/ro/atf/chess/android/BoardSanity.java)
- [Receipt publisher](../../../atf-tests/src/test/java/ro/atf/chess/android/evidence/AndroidSanityPublication.java)
- [Offline receipt tests](../../../atf-tests/src/test/java/ro/atf/chess/android/evidence/AndroidReceiptTest.java)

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

Use the same `$adbHost` and `$adbPort` values as in the ADB check above. Run the development example or the signed example from the TMP checkout. Supply `$adb`, `$serial` and `$leaseFile` for the reserved device. Load the signing configuration before building the signed variant. [Signing and qualification](../../release/README.md#qualification-and-publication)

<!-- chess-pair: example -->
```powershell
Push-Location android
try {
    .\gradlew.bat :app:assembleSanity :app:assembleSanityAndroidTest
    if ($LASTEXITCODE) { exit $LASTEXITCODE }
} finally { Pop-Location }
./scripts/run-android-sanity.ps1 -Adb $adb -AdbHost $adbHost -AdbPort $adbPort -Serial $serial -LeaseFile $leaseFile -AnalysisOnly
```

<!-- chess-pair: example -->
```powershell
$sourceCommit = (git rev-parse HEAD).Trim()
Push-Location android
try {
    .\gradlew.bat -Pj7Distribution :app:assembleRelease :app:assembleReleaseAndroidTest
    if ($LASTEXITCODE) { exit $LASTEXITCODE }
} finally { Pop-Location }
./scripts/run-android-sanity.ps1 -Adb $adb -AdbHost $adbHost -AdbPort $adbPort -Serial $serial -LeaseFile $leaseFile -Distribution -SourceCommit $sourceCommit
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

Choose the evidence according to what the probe observes.

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":20,"padding":8}}}%%
flowchart LR
    accTitle: Choose the TalkBack evidence for gestures or speech
    accDescr: Gesture verification uses Android accessibility focus events. Speech verification uses synthesis observed within the marked action.
    Input["TalkBack action"] -->|touch swipes| Gesture["Focus events"]
    Input -->|review speech| Speech["Synthesis receipt"]
    Gesture -->|ordered markers| Trace["Gesture report"]
    Speech -->|action intervals| Review["Speech report"]
```

<details>
<summary><strong>Legend — focus, synthesis and evidence scope</strong></summary>

- The gesture route verifies active color → hinted piece → destination in both orientations. Android accessibility focus and the matching frames prove the touch sequence. The report records whether the anchor was placed programmatically or reached by touch.
- The Game Review speech route binds the same archived fixture, locale receipts and captures to one run. The observer supplies accepted TalkBack text and PCM inside the marked actions. The report verifies those intervals.
- JVM checks exercise hint projection, graph selection and formatting. The two native reports retain their original evidence and answer different questions.

</details>

<details>
<summary><strong>References — gesture oracle and speech receipts</strong></summary>

- [TalkBack publisher](../../../atf-tests/src/test/java/ro/atf/chess/android/evidence/TalkBackPublication.java) · [Game Review speech reader](../../../atf-tests/src/test/java/ro/atf/chess/android/evidence/review/GameReviewSpeechEvidence.java)
- [Hint projection test](../../../atf-tests/src/test/java/ro/atf/chess/puzzle/QuestHintTest.java) · [Graph layout test](../../../atf-tests/src/test/java/ro/atf/chess/review/layout/GameReviewGraphLayoutTest.java)

</details>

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
