# Test change register

## At a glance

Chess owns the controls for changes to its tests and qualification. The [local YAML register](../testing/test-changes.yaml) is the executable record. ATF J0 maintains the shared governance library and its own controls. [Governance Kit](https://github.com/crististefanita/atf_j0/blob/main/docs/governance/ATF_Governance_Library.md) · [J0 register](https://github.com/crististefanita/atf_j0/blob/main/docs/governance/ATF_Test_Changes_Baseline.md)

## Reviewing a change

| Stage | What to check | Owner |
|---|---|---|
| Identify the diff | Select an explicit ancestor by full Git SHA. Review committed, staged and working changes, including protected untracked and ignored paths. | [Git scope](../../release-tools/src/main/java/ro/atf/chess/release/GitTestChanges.java) |
| Declare the control | Map each affected existing protected path to one control at that base. Route standalone additions to the owning suite. Treat a rename as deletion plus addition. | [Local register](../testing/test-changes.yaml) |
| Execute the proof | Name the smallest JUnit method that preserves the contract and detects the regression. Keep the review Extent and its separate proof report at fresh paths outside the checkout. | [Execution command](../testing/README.md#test-changes-against-a-git-baseline) |
| Qualify the candidate | Bind the review receipt to the clean Git candidate and distinct baseline. Use the release guide to verify the rest of the qualification evidence. | [Release preflight](../release/README.md#qualification-and-publication) |

Review a new baseline against its own protected diff. Keep the original result with the sources and selectors that produced it. A base that already includes the change needs no new entry for that change.

```mermaid
flowchart LR
    accTitle: Reviewing a protected test change
    accDescr: The Git diff selects the local control. The JUnit proof supplies the Extent reports and the candidate review receipt.
    Diff["Git base and protected diff"] -->|selects| Control["Local YAML control"]
    Control -->|names| Method["Exact JUnit method"]
    Method -->|produces| Extent["Original Extent proof"]
    Extent -->|supports| Release["Candidate qualification"]
```

<details>
<summary><strong>Legend — diff, control and proof</strong></summary>

- The base and exact path determine the eligible control.
- The JUnit method protects the invariant and records its assertions in Extent.
- Candidate qualification uses the review receipt with the other evidence required for release.

</details>

## Recorded controls

The latest declarations open individually. Use the reviewed Git base to find earlier controls. A control on the same path with a different base belongs to a different review. [YAML source](../testing/test-changes.yaml)

```powershell
node scripts/render-test-change-register.cjs --list-bases
node scripts/render-test-change-register.cjs --base $reviewBase
node scripts/render-test-change-register.cjs --base $reviewBase --path $changedPath
```

The lookup returns recorded YAML for the exact base and optional path. Missing matches and ambiguous base/path pairs fail. Eligibility on the candidate's actual diff is checked by `TestChangeReview`. [Release check selection](../release/README.md#checks-selected-from-the-reviewed-diff)

After changing the YAML, refresh and check the declarations shown below.

```powershell
node scripts/render-test-change-register.cjs
node scripts/render-test-change-register.cjs --check
```

<!-- test-change-register:start -->

<details>
<summary><strong>CHESS-WEB-STUDY-ORIGINAL-ASSERTIONS</strong></summary>

```yaml
testChanges:
  - id: CHESS-WEB-STUDY-ORIGINAL-ASSERTIONS
    base: "8e413498f9ba187e1e3ed504b3f3f04079edec65"
    from: atf-tests/src/test/java/ro/atf/chess/ChessWebAnalysisStudyTest.java
    replacement: atf-tests/src/test/java/ro/atf/chess/ChessWebAnalysisStudyTest.java
    test: ro.atf.chess.ChessWebAnalysisStudyTest#analysisStudyUsesMockWorkersWithoutABrowser
    contract: "Preserve the exact offline study inventory and import original Node comparison values from the same execution."
    allowDelete: false
```

</details>

<details>
<summary><strong>CHESS-ANALYSIS-FLOW-EVIDENCE</strong></summary>

```yaml
testChanges:
  - id: CHESS-ANALYSIS-FLOW-EVIDENCE
    base: "8e413498f9ba187e1e3ed504b3f3f04079edec65"
    from: atf-tests/src/test/java/ro/atf/chess/GameFlowDocumentationGovernanceTest.java
    replacement: atf-tests/src/test/java/ro/atf/chess/GameFlowDocumentationGovernanceTest.java
    test: ro.atf.chess.GameFlowDocumentationGovernanceTest#theAnalysisBoardGuideKeepsHistoryLegalitySlotsAndWebReturnAuditable
    contract: "Bind the analysis journey to exact component assertions for history, terminal legality, slot capacity and Web return."
    allowDelete: false
```

</details>

<details>
<summary><strong>CHESS-LANGGRAPH-PARTIAL-RECEIPTS</strong></summary>

```yaml
testChanges:
  - id: CHESS-LANGGRAPH-PARTIAL-RECEIPTS
    base: "85d7db588b75106eed217439348919145494cd03"
    from: atf-tests/src/test/java/ro/atf/chess/release/RagPlanPreparationTest.java
    replacement: atf-tests/src/test/java/ro/atf/chess/release/RagPlanPreparationTest.java
    test: ro.atf.chess.release.RagPlanPreparationTest#pilotReportsTheGitSelectionAndValidatesPartialOriginalReceipts
    contract: "Keep the exact Git selector and admit only original XML from the bound execution while identifying missing and unexpected reports."
    allowDelete: false
```

</details>

<!-- test-change-register:end -->

## YAML control

| Field | Role |
|---|---|
| `id`, `base` | Stable, unique control ID and the full SHA of the reviewed Git base. |
| `from`, `replacement` | Exact paths from the repository root. The replacement names the file that owns the proof method. |
| `test`, `contract` | Exact JUnit `class#method` and the behavior it protects. The method must resolve once in the component or governance suite and use Extent audit. |
| `allowDelete` | Explicit deletion permission. A deletion requires `true` and a distinct replacement file. |
| `nativePath`, `nativeProbe` | The retained Android source and its stable assertion label. Declare the pair for Android-to-JVM migration. The replacement method belongs to the component suite. |

For an Android-to-JVM move, compare the old and new assertions. Retain the Android probe for behavior that requires a real device or emulator, including gestures, rendering, Android data and process restart.

`CHESS-NATIVE-HARD-ALEKHINE-ORACLE` links the source change to a component proof for the exact position and both Stockfish horizons. The diagnostic guide records the measured result. [Native Hard diagnosis](../testing/native-diagnostics.md#alekhine-search-diagnosis)
