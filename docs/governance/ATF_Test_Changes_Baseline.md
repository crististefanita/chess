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
<summary><strong>CHESS-NATIVE-HARD-ALEKHINE-ORACLE</strong></summary>

```yaml
testChanges:
  - id: CHESS-NATIVE-HARD-ALEKHINE-ORACLE
    base: "3f21e7fe8457f89ff03930b4ee5058284d4e4dfd"
    from: atf-tests/src/test/java/ro/atf/chess/HardLearningWitnesses.java
    replacement: atf-tests/src/test/java/ro/atf/chess/NativeHardDiagnosticTest.java
    test: ro.atf.chess.NativeHardDiagnosticTest#alekhineReceiptRequiresTheExactPositionAndBothQualityOracles
    contract: "Retain the original loss and reject unknown or foreign alternatives while grading independently measured choices at H17 and H19."
    allowDelete: false
```

</details>

<details>
<summary><strong>CHESS-PROMOTION-GUIDE-OWNER</strong></summary>

```yaml
testChanges:
  - id: CHESS-PROMOTION-GUIDE-OWNER
    base: "acba59d7e7d611d192b4431cd0d853d99f95d7bb"
    from: atf-tests/src/test/java/ro/atf/chess/UiPromotionGateTest.java
    replacement: atf-tests/src/test/java/ro/atf/chess/UiPromotionGateTest.java
    test: ro.atf.chess.UiPromotionGateTest#authenticatedAdapterRequiresAdmissionBeforeNetworkUse
    contract: "Require the same preflight order and verify the actual citation to the relocated Android promotion guide."
    allowDelete: false
```

</details>

<details>
<summary><strong>CHESS-BOLD-MARKDOWN-DIAGRAMS</strong></summary>

```yaml
testChanges:
  - id: CHESS-BOLD-MARKDOWN-DIAGRAMS
    base: "acba59d7e7d611d192b4431cd0d853d99f95d7bb"
    from: atf-tests/src/test/java/ro/atf/chess/governance/documentation/MarkdownDiagramGovernanceTest.java
    replacement: atf-tests/src/test/java/ro/atf/chess/governance/documentation/MarkdownDiagramGovernanceTest.java
    test: ro.atf.chess.governance.documentation.MarkdownDiagramGovernanceTest#typeCheckingPreservesTheExistingEdgeAndLegendRequirements
    contract: "Use a canonical bold title in the fixture and retain the independent edge, type, and legend checks."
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
