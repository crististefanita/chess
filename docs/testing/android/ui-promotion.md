# UI evidence at promotion

## Overview

`ReleaseGate qualification` derives mandatory compact UI scopes from the actual reviewed Git diff. RAG remains advisory: it cites affected work but cannot qualify a release or waive a required receipt. The clean candidate, distinct ancestor, preflight executions, APK, component results and original UI observations must agree.

## Scope policy

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":20,"padding":8}}}%%
flowchart LR
    accTitle: Derive and verify the supplemental UI evidence
    accDescr: Review the clean candidate, derive required scopes from the actual diff, validate the baseline and each declared scope, then recheck source and APK.
    Candidate["Candidate + ancestor"] -->|verify preflight| Diff["Reviewed Git diff"]
    Diff -->|union of scopes| Check{"UI keys valid?"}
    Check -->|invalid keys| Reject["Reject promotion"]
    Check -->|all required| Baseline["APK + base evidence"]
    Baseline -->|bind run ID| UI["Declared UI receipts"]
    UI -->|recheck source| Result["Qualified result"]
```

<details>
<summary><strong>Legend — scope selection and admission</strong></summary>

- **Inputs.** The checkout must be clean at the candidate commit with a distinct reviewed ancestor. Preflight belongs to that review. The diff considers both the old and new paths of a rename.
- **Scope union.** A request must declare all required scopes. An unknown scope or missing mandatory entry fails. Optional scopes that are declared go through the same receipt checks.
- **Evidence.** The gate verifies the APK, native Game Review and component results. Every declared UI receipt binds to the same qualification run. Before acceptance the gate rechecks the reviewed source, changed paths and APK. RAG provides advisory citations.

</details>

<details>
<summary><strong>References — selector, receipts and refusal cases</strong></summary>

- [PromotionQualification](../../../release-tools/src/main/java/ro/atf/chess/release/qualification/PromotionQualification.java) · [UiPromotionEvidence](../../../release-tools/src/main/java/ro/atf/chess/release/qualification/UiPromotionEvidence.java)
- [UiPromotionGateTest](../../../atf-tests/src/test/java/ro/atf/chess/release/qualification/UiPromotionGateTest.java)

</details>

| Changed owner | Mandatory supplemental scopes |
|---|---|
| Android production UI Java, resources or `android/app/src/main/AndroidManifest.xml`. `AndroidStockfish.java` and `ChessProgressStore.java` are excluded from this owner rule. | `analysis-compact`, `replay-compact` |
| Web production Java, static Web sources or `web/tools/`. Historical diffs also recognize the previous `web/Build-ChessWeb.ps1` path | `web-compact` |
| Shared layout, viewport, chrome, artwork, hint presentation, match controls or opening lesson, theory or catalog | All three scopes |
| Documentation, general tooling, tests or engine-only code outside these selectors | No supplemental UI scope. The component and Game Review baseline still applies. |

Use the affected feature's functional, accessibility and engine checks to supplement the compact baseline.

The packaging selector test checks the required platform scope and its route to the owning guide. [PromotionPackagingEvidenceTest](../../../atf-tests/src/test/java/ro/atf/chess/release/qualification/PromotionPackagingEvidenceTest.java)

### Android selectors and receipts

Choose the probe from the affected feature. Use `-Distribution -SourceCommit <sha>` for signed evidence. Pass the shared `-QualificationRunId` with signed Game Review or the compact analysis and replay probes. Other phase selections use their own run identity.

<details>
<summary><strong>Select the affected Android journeys</strong></summary>

- **Puzzle board and danger.** Use `-PuzzleDangerOnly` for the danger marker. For geometry run `-PuzzleMateReplayOnly` separately at 720 × 1280 and 320 dpi and at native 1080 × 1920, both with 1.3× font. Publish Extent from both receipts and compare the commit and APK. [Puzzle probes](../README.md#puzzle-progress)
- **Puzzle header, scoring and controls.** Use `-PuzzleUxOnly` with `-PuzzleLanguage ro` for the compact profile and `-PuzzleLanguage en` for the physical profile, both at 1.3×. Publish `puzzle-ux.txt` through `AndroidSanityPublication#publishPuzzleUxSanity` and retain all six capture fingerprints per profile. [Six-chapter contract](../README.md#puzzle-progress)
- **Openings.** Add `-IncludeOpenings` to signed sanity. The runner probes it after game resumption. Publish `openings/openings.txt` and match both reports to the same commit and APK. For Opening theory or **Why?** changes keep the RO and EN compact probes at 1.3×. [Openings](../README.md#openings)
- **Compact AI game geometry.** Use `-AnalysisOnly -CompactMatchAnalysisOnly` with the signed APK. Publish from `analysis-compact-prepare-ro/analysis-compact-prepare-ro.txt`. Verify one run for the RO and EN preparation and resumption phases. Keep the report, aggregate receipt and six capture fingerprints in `additionalAndroidChecks.analysis-compact`. [Game and history](../README.md#game-and-history) · [Replay](android-replay.md#compact-release-probe)
- **Game Review.** Use the [signed qualification procedure](apk-review.md#android-game-review-qualification) for its flags, phase receipts and Extent.
- **Analysis board and Elo.** Use `-ManualAnalysisOnly` in development and `-IncludeManualAnalysis` for signed sanity. Publish `manual-analysis/manual-analysis.txt` and check the APK through `manual-analysis/execution.json`. Elo changes retain the three report and TSV replay pairs checked by `GameReviewGovernanceTest`. [Analysis board](../README.md#analysis-board) · [Anchor protocol](../../board/ai-quality.md#external-anchor-results)
- **Hints across screens.** Use signed `-AnalysisOnly -IncludeManualAnalysis`. Keep the runner’s original directory layout and both Extent reports. All three phases share the run ID. The publishers compare source, APK and instrumentation fingerprints. [Game and history](../README.md#game-and-history)
- **Saved and finished game lists.** Use signed `-MatchMenusOnly` for both menus. The runner retains the installation and resets test data between phases. Qualify each Extent report against the APK identity. `MatchStoreTest` covers persistence. For combined analysis, slots and archive verification, select `-AnalysisOnly -IncludeManualAnalysis -IncludeMatchSlots -IncludeMatchArchive`.

</details>

## Receipt contract

The Android runner accepts one explicit `-QualificationRunId` for signed Game Review and both compact groups. Pass the same ID as the component run. Standalone probes receive fresh identities, and invalid IDs fail before instrumentation.

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":20,"padding":8}}}%%
flowchart LR
    accTitle: Bind original UI evidence to the release candidate
    accDescr: Android supplies APK-bound phases and the browser supplies bundle-bound receipts. Each selected scope must reconcile its raw observations and captures with Extent.
    Android["Native phases"] -->|APK and run| Native["Native receipts"]
    Browser["Browser runs"] -->|bundle and run| Web["Driver receipts"]
    Native -->|rows and PNGs| Extent["Match Extent"]
    Web -->|rows and PNGs| Extent
    Extent -->|all scopes match| Pass["Admit UI evidence"]
    Extent -->|any mismatch| Fail["Reject candidate"]
```

<details>
<summary><strong>Legend — source, execution and report</strong></summary>

- The native lane binds the source, release APK, run, original rows, receipt hashes and unique original PNGs. Analysis requires both preparation and process restart at geometry format 2.
- The Web lane binds the source, run and exact served bundle in each locale. Its fingerprint covers every sorted relative path and file digest. Each locale has its own browser process.
- Extent must reproduce the selected scopes' identities, observations and captured images. Missing phases, failed rows, wrong profiles and substitutions fail admission. Offline component fixtures verify the rejection rules. An emulator run supplies native observations.

</details>

<details>
<summary><strong>References — receipt schemas, publisher and gate tests</strong></summary>

- [Qualification reader](../../../release-tools/src/main/java/ro/atf/chess/release/qualification/UiPromotionEvidence.java) · [Browser receipt publisher](../../../atf-tests/src/test/java/ro/atf/chess/release/qualification/CompactUiProofPublisher.java)
- [Promotion component controls](../../../atf-tests/src/test/java/ro/atf/chess/release/qualification/UiPromotionGateTest.java) · [Native run identity test](../../../atf-tests/src/test/java/ro/atf/chess/android/evidence/AndroidNativeRunIdentityTest.java)

</details>

| Scope | Measured profile | Original evidence |
|---|---|---|
| `analysis-compact` | 720×1280, 320 dpi, font 1.3 | Preparation and restart in RO and EN |
| `replay-compact` | 720×1280, 320 dpi, font 1.3 | Opening and Game Review replay in RO and EN |
| `web-compact` | 360×640 viewport, font scale `"1.3"` | `ro.json` and `en.json` with four PNGs each |

<details>
<summary><strong>Fields checked during qualification</strong></summary>

- **Native raster.** Instrumentation records `replayPhysicalWidth`, `replayPhysicalHeight` and `replayCaptureMode`. The receipt hash binds these measurements. Values must agree across the locale and restart phases of a scope and match Extent. API 28 display overrides use `screencap-full`, for example 1080×1920 for a logical 720×1280 display. The complete raster must preserve the logical aspect ratio. The standard `ui-automation` mode retains the logical raster.
- **Native rejection cases.** Missing or duplicate dimensions, a foreign profile, a cropped raster, a mode/API mismatch or a changed image or rendered identity fail qualification. The component controls regenerate coherent hashes and reports for invalid rasters to verify geometry itself. Qualification uses the original PNG bytes. These fields are required for new promotion. Historical readers and publishers use their original contracts.
- **Browser identity.** Each driver receipt records `scope`, `sourceCommit`, `runId`, `bundleSha256`, `browser`, `process`, `viewport`, `observations` and `captures`.
- **Browser observations.** The expected/actual comparisons must pass in order for `menu-fit`, `game-board-square`, `opening-navigation-stable`, `review-navigation-stable`, `controls-visible` and `no-document-overflow`. The capture map binds each filename to its SHA-256. Captures are `menu.png`, `game.png`, `opening.png` and `review.png`, stored with the locale prefix, for example `ro-menu.png`.
- **Publisher.** `CompactUiProofPublisher` reads the driver receipts and embeds their evidence in Extent. Run it on the ATF test runtime classpath with seven arguments in this order `version commit APK run raw-root bundle extent`.

</details>

The qualification request is YAML schema 1; JSON is also accepted. Paths resolve relative to the request. Preflight and qualification use separately declared run IDs. The preflight directory contains the three governance suite receipts and the actual `TestChangeReview` receipt for the clean candidate and declared ancestor. Historical release readers keep their original contracts.

```yaml
schema: 1
checkout: ../candidate
reviewBase: <full ancestor SHA>
governance: preflight/surefire-reports
preflightRunId: <32 lowercase hex characters>
components: components/surefire-reports
componentExtent: components/components.html
nativeRun: android/game-review
nativeExtent: android/game-review/android-game-review.html
ui:
  analysis-compact:
    root: android/analysis-compact
    extent: android/analysis-compact/android-analysis-compact.html
  replay-compact:
    root: android/replay-compact
    extent: android/replay-compact/android-replay-compact.html
  web-compact:
    root: browser/compact
    extent: browser/compact/web-compact.html
    bundle: browser/qualified-bundle
```

Use `ui: {}` when the diff requires no supplemental UI evidence. Do not synthesize passing driver observations to satisfy a release gate.

<details>
<summary><strong>Audit an archived hint receipt</strong></summary>

The hint archive has two Extent files and `hint-analysis-execution.json`. When `qualification.json` declares `hintAnalysisExecutionSha256`, compare it with the original receipt digest. The archive reader reconciles the three phases, their run and APK identity, and the fingerprints of HTML and embedded PNGs. Audit each edition with its original receipt contract.

</details>

## Commands

<details>
<summary><strong>Validate the promotion request</strong></summary>

<!-- chess-pair: example -->
```powershell
. ./release-tools/scripts/ReleaseWorkspace.ps1
$releaseClasspath = Get-ChessReleaseClasspath -ModuleRoot (Resolve-Path ./release-tools)
java -cp $releaseClasspath ro.atf.chess.release.ReleaseGate qualification $version $commit $apk $promotionRequest
java -cp $releaseClasspath ro.atf.chess.release.ReleaseGate publication $version $commit $apk $tagCommit $readmeCommit $readmeFile $repository $assetUrl $channel $httpStatus $downloadedApk $promotionRequest
```

</details>

Publication repeats the same admission checks. The authenticated download adapter requires `-PromotionRequest` and checks qualification before contacting GitHub. Retain the frozen producer checkout and request until publication completes. An old raw-only qualification/publication command is rejected. `ReleaseGate verify-evidence` retains the former eight-argument raw component/native verification form and explicitly reports `promotion is NOT_RUN`; it cannot qualify or publish.

## Verification

[UiPromotionGateTest](../../../atf-tests/src/test/java/ro/atf/chess/release/qualification/UiPromotionGateTest.java) uses real temporary Git repositories and synthetic driver receipts. It verifies no-UI acceptance, omitted scopes/locales, source/APK/run substitution, false counts, failed rows, changed bundles and PNGs, dirty source, renames and old-command bypasses. Actual ATF publishers generate the fixture HTML. These are offline admission tests, not Android or browser rendering acceptance. [Test strategy](../README.md)

## Native observation order

The compact match phases emit numbered observations. The publisher binds those rows to the original receipt and the gate verifies them in order.

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":20,"padding":8}}}%%
flowchart LR
    accTitle: Preserve compact Android observations in producer order
    accDescr: Preparation measures geometry before the historical hint. Restoration measures it before the localized score. Both original sequences are verified at admission.
    Prepare["Prepare"] -->|measure| History["History geometry"]
    History -->|then check| Hint["Historical hint"]
    Restore["Restore"] -->|measure| Live["Live geometry"]
    Live -->|then check| Score["Localized score"]
    Hint -->|ordered receipt| Gate["Admission"]
    Score -->|ordered receipt| Gate
```

<details>
<summary><strong>Legend — original rows and independent admission</strong></summary>

- Preparation seeks to the historical board and checks the hint for that position. Restoration opens the saved live position with the hint still hidden. The diagram shows the relative order of selected checks within each full phase.
- Admission compares the ordered label, expected value, observed value and verdict. The regression test swaps original rows and republishes coherent hashes to verify rejection. Compare with a receipt produced by instrumentation to detect divergence from a synthetic admission fixture.

</details>

<details>
<summary><strong>References — producer, publisher and rejection cases</strong></summary>

- [BoardSanity.java](../../../android/app/src/androidTest/java/ro/atf/chess/android/BoardSanity.java) · [AndroidSanityPublication.java](../../../atf-tests/src/test/java/ro/atf/chess/android/evidence/AndroidSanityPublication.java)
- [UiPromotionEvidence.java](../../../release-tools/src/main/java/ro/atf/chess/release/qualification/UiPromotionEvidence.java) · [UiPromotionGateTest.java](../../../atf-tests/src/test/java/ro/atf/chess/release/qualification/UiPromotionGateTest.java)

</details>

| Observation boundary | Evidence to keep |
| --- | --- |
| Touch after an Activity transition | Open options through the current Activity's visible View. The API 28 accessibility-root cache can be empty during the transition. [Native sanity](sanity.md#android-sanity) |
| Accessibility focus and speech | Use the separate TalkBack probes to observe gesture focus or messages sent to synthesis. [TalkBack evidence](sanity.md#talkback-probe) |
| JSON scalar arrays in Extent | The reader accepts insignificant spacing introduced by the compact preview. Changed values and changes to free text fail. Preserve the original receipts. |
