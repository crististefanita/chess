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

- [PromotionQualification](../../../release-tools/src/main/java/ro/atf/chess/release/PromotionQualification.java) · [UiPromotionEvidence](../../../release-tools/src/main/java/ro/atf/chess/release/UiPromotionEvidence.java)
- [UiPromotionGateTest](../../../atf-tests/src/test/java/ro/atf/chess/UiPromotionGateTest.java)

</details>

| Changed owner | Mandatory supplemental scopes |
|---|---|
| Android production UI Java or resources. `AndroidStockfish.java` and `ChessProgressStore.java` are excluded from this owner rule. | `analysis-compact`, `replay-compact` |
| Web production Java, static Web sources or `web/tools/` | `web-compact` |
| Shared layout, viewport, chrome, artwork, hint presentation, match controls or opening lesson, theory or catalog | All three scopes |
| Documentation, general tooling, tests or engine-only code outside these selectors | No supplemental UI scope. The component and Game Review baseline still applies. |

Use the affected feature's functional, accessibility and engine checks to supplement the compact baseline.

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

The Android runner accepts one explicit `-QualificationRunId` for signed Game Review and both compact groups. Pass the same ID as the component run; independently launched standalone probes still receive fresh identities. Invalid IDs fail before instrumentation. `AndroidNativeRunIdentityTest` executes the shared PowerShell helper.

- Native compact scopes use the existing instrumentation and Extent publishers at 720×1280, 320 dpi and font 1.3, in RO and EN. Analysis includes preparation and process restart with geometry format 2. All phases bind source, release APK, qualification run, original rows, receipt hashes and unique captured PNGs. Missing phases, wrong profiles, failed rows and substituted rendered or raw captures block admission.
- Browser compact evidence uses `ro.json` and `en.json`, a 360×640 viewport and font scale `"1.3"`. Each original driver receipt records `scope`, `sourceCommit`, `runId`, `bundleSha256`, `browser`, distinct `process`, `viewport`, `observations` and `captures`. Observations must cover the ordered IDs `menu-fit`, `game-board-square`, `opening-navigation-stable`, `review-navigation-stable`, `controls-visible`, `no-document-overflow`, with passing expected/actual comparisons. The driver captures `menu.png`, `game.png`, `opening.png`, `review.png`; store files as `ro-menu.png`, etc. Capture maps contain filename-to-SHA-256 values. The bundle fingerprint covers every sorted relative file and its digest. The browser receipt binds the served bundle, not an Android installation.
- [CompactUiProofPublisher](../../../atf-tests/src/test/java/ro/atf/chess/CompactUiProofPublisher.java) validates original browser observations and embeds their comparisons, identities and PNGs in Extent. It renders evidence; it does not execute the browser. Its seven arguments are `version commit APK run raw-root bundle extent`, using the ATF test runtime classpath.

Native receipts additionally record `replayPhysicalWidth`, `replayPhysicalHeight` and `replayCaptureMode`, measured by instrumentation and bound by the receipt hash. On API 28 with a display override, `screencap-full` requires the complete physical raster with the logical aspect ratio: for example 1080×1920 for logical 720×1280. Cropped 720×1280 evidence is rejected in that case. Without this workaround, `ui-automation` retains the logical raster. A different API cannot claim the workaround. Physical geometry and capture mode must agree across a scope's locale/restart phases and appear unchanged in Extent.

Qualification never resizes an image. Missing/duplicate dimensions, a foreign logical profile or aspect ratio, mode/API mismatch, substituted PNGs and changed rendered identity fail closed. The [component controls](../../../atf-tests/src/test/java/ro/atf/chess/UiPromotionGateTest.java) compare promotion with the native capture policy and regenerate coherent hashes/publishers for invalid rasters. New promotion requires these fields; historical publishers/readers retain their original contracts. Offline synthetic proof does not claim a fresh emulator execution.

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

[UiPromotionGateTest](../../../atf-tests/src/test/java/ro/atf/chess/UiPromotionGateTest.java) uses real temporary Git repositories and synthetic driver receipts. It verifies no-UI acceptance, omitted scopes/locales, source/APK/run substitution, false counts, failed rows, changed bundles and PNGs, dirty source, renames and old-command bypasses. Actual ATF publishers generate the fixture HTML. These are offline admission tests, not Android or browser rendering acceptance. [Test strategy](../README.md)

## Native observation order

Compact preparation records geometry before the historical hint; restoration records geometry before the localized score. Admission preserves each original numbered row in that observed order, including its expected value, actual value and verdict. Rehashed or republished rows with exchanged steps still fail. A test fixture generated from the admission labels alone cannot expose a disagreement with the native producer; reconcile the original Android receipt before publication.

For the touch sanity, use the visible View of the current Activity to open the options menu after an Activity transition. The accessibility-root cache on API 28 can be empty at that transition. Do not claim TalkBack activation or speech from a successful touch. Keep those acceptance probes separate.

The reader also reconciles insignificant spacing in JSON scalar arrays with ATF’s compact preview. Changed values and altered spacing in free text remain rejected; original receipts are not rewritten.
