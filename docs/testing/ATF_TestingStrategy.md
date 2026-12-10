# Testing Strategy

<!-- atf-testing-strategy-owner -->

## Overview

Choose the smallest check that can observe the behavior at risk. Add a platform probe when packaging, rendering or lifecycle is part of the contract. [Testing guide](../../atf-tests/ATF_TestingGuide.md) · [Testing index and executable selections](README.md).

## From change to evidence

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":20,"padding":8}}}%%
flowchart LR
    accTitle: From change to evidence
    accDescr: A change leads to a JVM check or a platform probe. Each produces evidence specific to its runner.
    Change["Change"] -->|selects| JVM["JVM check"]
    Change -->|needs UI| Platform["Platform probe"]
    JVM -->|records| Evidence["Original evidence"]
    Platform -->|produces| Evidence
```

<details>
<summary><strong>Legend — what each route observes</strong></summary>

- **JVM check** exercises a rule, state transition or adapter with controlled inputs.
- **Platform probe** observes real Android or Web behavior. Android can produce a receipt for later import. Playwright writes its own browser report.
- **Original evidence** connects the observation to the run, inputs and boundary. Qualification checks its provenance and scope.

</details>

<details>
<summary><strong>References — source and checks</strong></summary>

- [test-matrix.md](../../atf-tests/test-matrix.md)
- [docs/testing/android](android/README.md)
- [web/tests](../../web/tests/README.md)

</details>

## Choosing the Test Level

Use a fixed position, one state transition or a controlled adapter input. Reserve complete games for measurements that require the final result.

| Level | Use it for | Read in the evidence |
|---|---|---|
| Unit | Move legality and deterministic scoring | Expected and observed result for a rule. |
| Component | Hints, replay, recovery and geometry | Controlled input and a failure or recovery case. [JVM suites](README.md#jvm-suites) |
| Integration | JVM and Web engine parity or persisted state across adapters | Results for the real boundary and the specific inputs. [Web engine parity](README.md#web-engine-parity) |
| Governance | Source/run identity, document parity and invalid receipts | The reviewed rule and the rejected counterexample. [Git baseline](#test-changes-against-a-git-baseline) |
| E2E or platform sanity | Packaging, real restart, rendering and accessibility | An original receipt and the matching capture. [UI qualification](android/ui-promotion.md) |
| Benchmark | Transfer, paired Elo and timing | Fixed budget, independent reference and measured scope. [A/B and Elo](hard-ab-elo.md) |

The Android coaching component runs through Maven/JUnit, while the installed-app analysis runs through instrumentation. The Web Stockfish E2E serves the prepared bundle on loopback. Compare the [runner and evidence guide](../../atf-tests/ATF_TestingGuide.md#test-matrix) before choosing a platform probe.

For native E2E, identify the installed APK and device profile. For Web, record the browser and the served build. Keep the original receipts and only the captures needed for the claim. [Published evidence](../../release/README.md#published-release)

Use the exact method and Extent assertion labels in the feature guide. [Game flow](../board/README.md#game-flow-evidence) · [Puzzles](../board/README.md#puzzle-flow-evidence) · [Openings](../board/openings.md#opening-flow-evidence)

- **Game Review on JVM** · Check the stored format, archive identity and recovery after a refused write. If the bookmark is missing or invalid, the review opens on the recorded result. When the saved variation is unavailable, the session opens at the saved ply in recorded history. At the archive boundary, verify that an unusable report leaves the game available, a stale checkpoint cannot restore its bookmark, and a refused write preserves the saved cursor. Check missing digests in the portable ledger, rejection of active or mismatched legacy reviews, and atomic replacement of an archived report and cursor on explicit external reanalysis. [Game Review coverage](../../atf-tests/README.md#game-review-bookmark-coverage)
- **Opening the archive** · Exercise missing IDs, metadata without a checkpoint, and unreadable or unfinished entries. Verify that independent finished games remain readable and lookup leaves the snapshot intact. [Persistence coverage](../../atf-tests/README.md#persistence-coverage)
- **Session restoration in MatchStore** · Check the resume target and durable bytes after a refused selection. With controlled storage and UCI responses, verify archive fallback when a slot loses its checkpoint. Exercise journal ownership when a legacy save has no ID or the opening choice changes, and check that stale, shorter or invalid writes preserve the accepted journal. Compare JaCoCo method counters using identical class bytes and the same test selection. [Persistence coverage](../../atf-tests/README.md#persistence-coverage)
- **Game Review on Android** · Observe the displayed position after an app process restart. [Android qualification](android/apk-review.md#android-game-review-qualification)

<details>
<summary><strong>Three examples of selecting by risk</strong></summary>

| Change | Smallest useful check | Platform evidence |
|---|---|---|
| A legal move leaves the opening line | Check that the lesson refuses it and accepts the authored move. | Use a real gesture when the adapter's input handling changes. |
| A narrow window squeezes the replay board | Check that long explanations leave the board square unchanged. | Check one affected rendered profile when layout resources change. [Android replay](android/android-replay.md#compact-release-probe) |
| The final review repeats a saved search | Restore the collector from stored data and verify it requests only missing work. | Use the signed probe when actual process restart or packaged provider behavior is at risk. [Android Game Review](android/apk-review.md#android-game-review-qualification) |

- Opening line — `OpeningLessonTest#onlyTheAuthoredMoveStartsTheLessonReply`.
- Replay layout — `ReplayBoardLayoutTest#longExplanationsCannotReallocateTheMeasuredSquare`.
- Review restore — `StockfishReviewPersistenceComponentTest#processRestartResumesOnlyMissingPairsAndFinalAssemblyPerformsNoSearch`.

</details>

## Test changes against a Git baseline

Use the [test change register guide](../governance/ATF_Test_Changes_Baseline.md#reviewing-a-change) to review the protected diff, choose the smallest proof and fill in the [YAML control](test-changes.yaml).

<details>
<summary><strong>Review the change against its Git base</strong></summary>

```powershell
mvn test "-Dtest=TestChangeReview" "-Dchess.testChanges.base=$reviewBase" "-Dchess.extent=$testChangeExtent"
```

</details>

- Set reviewBase to the full SHA of the common ancestor chosen for review and testChangeExtent to a fresh HTML path in TMP. The test archives the decision and writes a separate Extent report for the executed methods.
- The distribution preflight accepts the receipt for a clean Git candidate and a distinct baseline. [Preflight](../release/README.md#qualification-and-publication)
