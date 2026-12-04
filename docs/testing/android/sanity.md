# Android sanity procedures

## Overview

Select the smallest native phase that answers the change. The instrumentation owns device observations; the publisher accepts original receipts tied to that execution. [Testing strategy](../README.md)

## Android Sanity

Reserve an emulator for contracts that require Android. For release qualification, match the native receipts to the candidate APK and device.

<details>
<summary><strong>Setup, phase receipts, and negative checks</strong></summary>

- Chess Lab supports API 26 and later. The game and lessons use system navigation on API 26–32 and the platform callback from API 33.
- After a Hard move, the analysis probe sends the Android Back command and checks that the menu reopens with the game preserved. Lint checks APK APIs and resources.

- Verify compatibility of the sources packaged in the app separately.
  Run `gradlew.bat :app:lintDebug` from `android` in TMP. Maven verifies the
  engine on JDK 21. The Gradle build and lint answer different questions about
  compilation and the minimum API. The native probe confirms the behavior.

For qualification, use a reserved, clean emulator. In the TMP copy, set
`ANDROID_HOME` to SDK 36, load the signing identity, and build the distribution
APK and its instrumentation.
[Signing and qualification](../../release/README.md#qualification-and-publication)

```powershell
Push-Location android
.\gradlew.bat -Pj7Distribution :app:assembleRelease :app:assembleReleaseAndroidTest
Pop-Location
./scripts/run-android-sanity.ps1 -Adb adb -Serial <serial> -LeaseFile <registru-rezervare> -Distribution -SourceCommit <sha>
```

The runner rejects an existing installation of the distribution package.
Use the shared reservation register on shared devices. The variant with a
different application ID remains a development probe and cannot qualify the APK.

1. The first instrumentation phase checks the menu, color, both hint tiers, and layout in Romanian at a 1.3× font scale. It solves two Tactics positions and advances to the second unsolved Tactical training position. In Mate in 2 it observes the move before the defense and the pause of at least 650 ms. In Mate in 3 it closes the board with the second defense pending.
2. The runner stops the process. The second instrumentation phase checks the pending reply, the five-solve milestone, the restored position and points in Tactics, and resumption of the second unsolved Tactical training puzzle.
3. Extent requires a common run ID and distinct PIDs for the five phases. It verifies the 58 ID–label pairs in `prepare`, the 26 comparisons in `restore`, and the game receipts. The diagnostic appears next to the native comparison.

When changing instrumentation, synchronize the `prepare` inventory and per-phase assertion counts with `AndroidSanityPublication`. To regenerate the report, copy the native evidence into a fresh directory and run `-Dtest=AndroidSanityPublication#publishBoardSanity` with `-Dchess.android.receipt=<run-directory>/prepare.txt` and `-Dchess.android.runId=<runId>`. Read `runId` from `execution.json`.

`AndroidReceiptTest` verifies offline that all 58 assertions render and that a missing assertion, duplicate ID, substituted label, and phase from a different run are rejected. The resume probe also checks rejection of a foreign Tactical training label while keeping the total unchanged.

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
