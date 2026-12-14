# Android replay verification

## Overview

The Android instrumentation verifies that replay keeps the measured source board, usable controls and the selected move. Select the probe for the change. Start with the shared geometry and cursor tests for changes inside the model. [Board contract](../../board/README.md#source-sized-replay) · [Test strategy](../README.md#choosing-the-test-level)

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":20,"padding":8}}}%%
flowchart LR
    accTitle: Replay verification from source to report
    accDescr: The fixture checks the source geometry and the cursor. A platform probe records the actual result for Extent.
    Source["Board"] -->|replay| Probe["Capture"]
    Probe -->|import| Extent["Extent"]
```

<details>
<summary><strong>Legend — choose the evidence</strong></summary>

- Components cover geometry and cursor behavior on fixed inputs.
- The compact, enlarged and rotation probes each observe a different device contract.
- The publisher checks the original receipt and binds captures to the exact run.

</details>

<details>
<summary><strong>References — model and publisher</strong></summary>

- [ReplayBoardLayout.java](../../../chess-core/src/main/java/ro/atf/chess/board/ReplayBoardLayout.java)
- [AndroidSanityPublication.java](../../../atf-tests/src/test/java/ro/atf/chess/android/evidence/AndroidSanityPublication.java)

</details>

| Check | What to observe |
|---|---|
| JVM components | Geometry, legal branch selection and cursor restoration with fixed positions. |
| [Compact signed APK](#compact-release-probe) | Opening theory and both **Why?** variations in portrait, RO and EN. |
| [Source size and enlarged text](#source-sized-replay-and-enlarged-text) | The source board at three profiles. The signed enlarged run observes each chosen orientation. |
| [Rotation with replay open](#rotation-while-replay-is-open) | Activity recreation with the selected line and cursor visible. |

Use `ReplayBoardLayoutTest` and `ReplayCheckpointTest` for the JVM checks.

For a release, the [UI scope policy](ui-promotion.md) decides which receipts are required. The [edition catalog](../../../artifacts/releases/README.md#published-release) identifies the actual archived report.

## Compact release probe

Build the signed app and its instrumentation in the external checkout. Reserve a clean emulator and set `$adb`, `$serial` and `$leaseFile` for that device. Use the reviewed commit and the same qualification run ID as the component suite.

<details>
<summary><strong>Capture the compact replay probe</strong></summary>

<!-- chess-pair: example -->
```powershell
./scripts/run-android-sanity.ps1 -Adb $adb -Serial $serial -LeaseFile $leaseFile `
    -Distribution -ReplayCompactOnly -SourceCommit $commit -QualificationRunId $runId
```

</details>

The probe uses a 720 × 1280 portrait profile at 320 dpi and 1.3× font scale. It starts with independent RO and EN fixtures and restores the former display settings. Each locale opens Opening theory and both **Why?** variations, scrolls the explanation, moves along the line and returns. Compare the board and controls across branches and steps. The packaged legacy replay fixture checks geometry and navigation. Current Stockfish coaching has its own probe. [Stockfish analysis](apk-review.md#focused-checks)

Set `$receipt` to `replay-compact-ro/replay-compact-ro.txt` under the printed run directory. Keep both locale folders together. The publisher writes `android-replay-compact.html` beside them.

<details>
<summary><strong>Publish the compact replay receipt</strong></summary>

<!-- chess-pair: example -->
```powershell
mvn -B -ntp -pl atf-tests -am test '-Dtest=AndroidSanityPublication#publishReplayCompactSanity' `
    '-Dsurefire.failIfNoSpecifiedTests=false' "-Dchess.android.receipt=$receipt"
```

</details>

Extent binds 12 original assertions and four captures to the APK, commit, display profile, device and shared run ID. It requires distinct processes for the two locales.

## Source-sized replay and enlarged text

Run `run-android-sanity.ps1 -ReplayViewportOnly` from the external build copy. Use the shared emulator lease and explicit ADB server and serial. Build `:app:assembleSanity` and `:app:assembleSanityAndroidTest`.

| Logical dp | Display px | Density |
|---|---|---|
| 360 × 640 | 720 × 1280 | 320 dpi |
| 740 × 420 | 1480 × 840 | 320 dpi |
| 1280 × 900 | 1920 × 1350 | 240 dpi |

- **Profile.** Run Calculated line, Analysis hints and Mating line in EN and RO, with font 1.0. The wide profile stays below the API 28 width cap. Silent clamping fails admission.
- **Geometry.** Android system bars reduce the usable content window. Use measured dp and display density when comparing it with Web CSS viewports.
- **Twenty ordered checks.** Verify the measured source side, every rank, fixed 48 dp controls, Next/Previous, a real calculated and theory branch, and return. `ReplayViewportFixture` shares the two legal calculated alternatives with the JVM component. Wait for the enabled hint and completed score with its natural candidate set.
- **Cleanup.** The runner restores size, density and font in `finally` and releases the lease. The isolated package preserves the normal app.

Publish from the external full checkout, with `<run>` set to the runner's
printed directory:

<details>
<summary><strong>Publish the source-sized replay receipt</strong></summary>

```powershell
mvn -B -ntp test '-Dtest=AndroidSanityPublication#publishSourceReplaySanity' `
    '-Dchess.android.receipt=<run>'
```

</details>

`android-source-sized-replay.html` embeds the native checks and four captures
per profile/language. It verifies the run, process, APK, receipt/capture hashes
and exact display marker. Missing, substituted or duplicate assertions and a
wrong profile fail closed in `AndroidSourceReplayReceiptTest`.
Next/Previous also require the expected displayed ply, branch selection and
the actual mating move; unchanged coordinates alone cannot satisfy navigation.
This development sanity does not qualify a signed release APK.
Use `-Dchess.extent=<report>` for a fresh explicit report path. Report durations
refer to receipt validation/publication; native action latency is not measured.

Run an explicit Android publisher in its own JUnit invocation, with a fresh
report path. Do not combine it with component tests under the same
`chess.extent`: both own their report session, and existing-output admission
must reject overwriting one report with the other.

The signed enlarged run checks the display that the resumed Activity actually uses. On API 28, that check joins Activity readiness, the primary input viewport and the full capture.

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":20,"padding":8}}}%%
flowchart LR
    accTitle: Calibrate replay against the active display
    accDescr: Wait for the focused Activity and requested rotation. On API 28 match the primary viewport and verify the full raster before checking content.
    Start["Target Activity"] -->|wait for focus| Ready["Stable layout"]
    Ready -->|observe rotation| Api{"API 28?"}
    Api -->|yes| Input["Primary viewport"]
    Api -->|other API| Usual["Capture geometry"]
    Input -->|match display| Full["Full framebuffer"]
    Full -->|map content| Check["Source checks"]
    Usual -->|map content| Check
    Input -->|does not match| Retry["Wait or fail"]
    Full -->|wrong raster| Fail["Reject capture"]
```

<details>
<summary><strong>Legend — Activity, viewport and original capture</strong></summary>

- The enlarged and open-replay rotation phases wait for the current focused Activity, its observed rotation and laid-out content. A portrait launcher can trigger recreation. The check retries if the viewport still reflects the previous orientation.
- API 28 requires a unique matching projection for display `0`. The logical frame covers the display and the physical frame is the complete centered content rectangle. `deviceSize` and `physicalFrame` already use post-orientation coordinates. The supported rotations are 0° and 90°.
- Pixel checks use the validated rectangle within the original PNG, including when the framebuffer has letterboxing. A cropped raster fails the check. Persistent missing, foreign, ambiguous or unsupported viewport data fails calibration. The standard path uses `ScreenCaptureGeometry` with its aspect-ratio checks.

</details>

<details>
<summary><strong>References — calibration and rejection cases</strong></summary>

- [Instrumentation and Activity readiness](../../../android/app/src/androidTest/java/ro/atf/chess/android/BoardSanity.java) · [Framebuffer projection](../../../atf-tests/src/test/java/ro/atf/chess/capture/FramebufferProjection.java)
- [Projection component tests](../../../atf-tests/src/test/java/ro/atf/chess/board/FramebufferProjectionTest.java) · [Standard capture geometry](../../../atf-tests/src/test/java/ro/atf/chess/capture/ScreenCaptureGeometry.java)

</details>

API 28 projection coordinates follow the active orientation. [Android display projection](https://github.com/aosp-mirror/platform_frameworks_base/blob/android-9.0.0_r61/services/core/java/com/android/server/display/DisplayDevice.java#L147-L208).

For enlarged text and physical rotation, build the signed app **and** its
instrumentation with `-Pj7Distribution :app:assembleRelease :app:assembleReleaseAndroidTest`.
On a clean emulator use `-Distribution -ReplayEnlargedOnly -SourceCommit <sha>`.
This retains the three logical profiles and both locales at font 1.3. The
portrait case is rotation 0; the two landscape cases require observed rotation
90, with the unrotated display dimensions reversed before freezing rotation.
Requested settings alone cannot qualify a physical turn.
Each case starts and stabilizes at its declared orientation. This matrix does
not rotate an already open replay dialog or certify its state restoration.

The enlarged phase retains the twenty geometry/cursor checks and adds Back
return checks for calculated, theory and mating dialogs. Back must restore the
source rectangle and input focus to the source window; this does not certify
TalkBack accessibility focus. All text growth stays within the explanation
viewport, while board and touch controls remain outside page scrolling.
The runner restores size, density, font and user rotation settings in `finally`.

Publish with `AndroidSanityPublication#publishSignedSourceReplaySanity` and the
same receipt directory. It requires a release variant, matching app/test signer
and installed APK bytes, exact font/rotation/profile markers, twenty-three
ordered assertions and four bound captures per locale/profile. The separate
`publishEnlargedSourceReplaySanity` entry point is development-only and cannot
qualify a signed APK. [Signing identity](../../release/README.md#qualification-and-publication).

## Rotation while replay is open

Use the signed build with `-Distribution -ReplayRotationOnly -SourceCommit <sha>`. The compact EN/RO probe rotates each already open surface 0° → 90° → 0° and observes a different resumed Activity at each turn.

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":20,"padding":8}}}%%
flowchart LR
    accTitle: Restore an open replay after Activity recreation
    accDescr: Capture UI state before suspending. Rebuild the source in the new Activity, then restore only matching replay state.
    Open["Open replay"] -->|save UI state| Saved["ReplayCheckpoint"]
    Saved -->|recreate| Source["Rebuild source"]
    Source -->|check identity| Same{"Replay matches?"}
    Same -->|yes| Replay["Restore selection"]
    Same -->|no| Ignore["Skip old replay"]
    Replay -->|Back| Return["Recreated source"]
```

<details>
<summary><strong>Legend — saved identity and fresh views</strong></summary>

- The checkpoint carries source identity, mode, ordered UCI lines, revealed offer, selected branch and an independent cursor per line. Suspension snapshots the state before cancelling analysis. The new Activity recreates views and work from saved data.
- For a calculated or theory replay, the source is analyzed again and the revealed move and offer must match. The dialog also checks replay kind and all ordered line signatures. A mating replay rebuilds the authored payoff and checks its source, kind and line.
- The accepted snapshot restores selection and cursors. The reopened replay measures the source board in the new orientation. **Back** returns to the recreated source window. Rotation preserves the historical position and leaves the stored game unchanged.

</details>

<details>
<summary><strong>References — saved state, dialogs and verification</strong></summary>

- [ReplayCheckpoint](../../../chess-core/src/main/java/ro/atf/chess/match/storage/ReplayCheckpoint.java) · [MatchAnalysisView](../../../android/app/src/main/java/ro/atf/chess/android/review/MatchAnalysisView.java)
- [HintPreviewDialog](../../../android/app/src/main/java/ro/atf/chess/android/review/HintPreviewDialog.java) · [QuestPayoffDialog](../../../android/app/src/main/java/ro/atf/chess/android/puzzle/QuestPayoffDialog.java)
- [ReplayCheckpointTest](../../../atf-tests/src/test/java/ro/atf/chess/match/storage/ReplayCheckpointTest.java) · [OpenReplayRotationReceiptTest](../../../atf-tests/src/test/java/ro/atf/chess/android/evidence/replay/OpenReplayRotationReceiptTest.java)

</details>

| Evidence | What it establishes |
|---|---|
| Observation | Revealed AI suggestion, selected calculated or theory branch, every branch cursor, the mating ply, historical source board and unchanged stored game. |
| Admission | 32 checks per locale, eight ordered recreation markers per process, measured 1.3 font and profile, matching signed APK bytes and 16 distinct embedded captures across EN/RO. |
| Scope | Activity recreation with a dialog open. Process death and TalkBack focus or speech have separate probes. |

Publish with `AndroidSanityPublication#publishOpenReplayRotationSanity`, `-Dchess.android.receipt=<run>` and a fresh `-Dchess.extent=<report>`. The receipt tests reject missing steps, substituted assertions, duplicate rotations and a different profile.
