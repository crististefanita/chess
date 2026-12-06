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
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":20,"padding":8}}}%%
flowchart LR
    accTitle: Reviewing a protected test change
    accDescr: The Git diff selects the local control. The JUnit proof supplies the Extent reports and the candidate review receipt.
    Diff["Git diff"] -->|selects| Control["YAML control"]
    Control -->|names| Method["JUnit method"]
    Method -->|produces| Extent["Extent"]
    Extent -->|supports| Gate["Qualification"]
```

<details>
<summary><strong>Legend — diff, control and proof</strong></summary>

- The base and exact path determine the eligible control.
- The JUnit method protects the invariant and records its assertions in Extent.
- Candidate qualification uses the review receipt with the other evidence required for release.

</details>

<details>
<summary><strong>References — source and checks</strong></summary>

- [test-changes.yaml](../testing/test-changes.yaml)
- [TestChangePolicyTest.java](../../atf-tests/src/test/java/ro/atf/chess/TestChangePolicyTest.java)

</details>

## Recorded controls

The latest declarations open individually. Use the reviewed Git base to find earlier controls. A control on the same path with a different base belongs to a different review. [YAML source](../testing/test-changes.yaml)

<details>
<summary><strong>List the available review bases</strong></summary>

```powershell
node scripts/render-test-change-register.cjs --list-bases
node scripts/render-test-change-register.cjs --base $reviewBase
node scripts/render-test-change-register.cjs --base $reviewBase --path $changedPath
```

</details>

The lookup returns recorded YAML for the exact base and optional path. Missing matches and ambiguous base/path pairs fail. Eligibility on the candidate's actual diff is checked by `TestChangeReview`. [Release check selection](../release/README.md#checks-selected-from-the-reviewed-diff)

After changing the YAML, refresh and check the declarations shown below.

<details>
<summary><strong>Regenerate the localized register</strong></summary>

```powershell
node scripts/render-test-change-register.cjs
node scripts/render-test-change-register.cjs --check
```

</details>

<!-- test-change-register:start -->

<details>
<summary><strong>CHESS-PAGES-ARTIFACT-READINESS</strong></summary>

```yaml
testChanges:
  - id: CHESS-PAGES-ARTIFACT-READINESS
    base: "42c972ae9461ad5b14728ea4374b5d0cc9c6dea4"
    from: atf-tests/src/test/java/ro/atf/chess/PagesWorkflowComponentTest.java
    replacement: atf-tests/src/test/java/ro/atf/chess/PagesWorkflowComponentTest.java
    test: ro.atf.chess.PagesWorkflowComponentTest#actualDeploymentScriptBindsTheUploadAndFailsClosedWithoutPublishingFalseSuccess
    contract: "Keep the exact upload receipt and original failure checks. Exercise delayed visibility of the same ID, bounded retries, access denial and a foreign receipt after recovery."
    allowDelete: false
```

</details>

<details>
<summary><strong>CHESS-OPENING-COMPACT-CONTROLS</strong></summary>

```yaml
testChanges:
  - id: CHESS-OPENING-COMPACT-CONTROLS
    base: "7940817ced1fb2970eea7ea467e19defb941f4e0"
    from: atf-tests/src/test/java/ro/atf/chess/ChessWebOpeningStudyTest.java
    replacement: atf-tests/src/test/java/ro/atf/chess/ChessWebOpeningStudyTest.java
    test: ro.atf.chess.ChessWebOpeningStudyTest#openingControllerPreservesLessonAndReplySemanticsWithoutABrowser
    contract: "Keep the original opening assertions and verify the shared 48 px replay controls and named comparison action across valid and invalid EN/RO branches."
    allowDelete: false
```

</details>

<details>
<summary><strong>CHESS-MATCH-ARCHIVE-RAG-LINT</strong></summary>

```yaml
testChanges:
  - id: CHESS-MATCH-ARCHIVE-RAG-LINT
    base: "60db1552e196a5c1d69dcb7c1d9f6ea722c4f5ec"
    from: atf-tests/src/test/java/ro/atf/chess/release/RagRouteCatalogTest.java
    replacement: atf-tests/src/test/java/ro/atf/chess/release/RagRouteCatalogTest.java
    test: ro.atf.chess.release.RagRouteCatalogTest#matchArchiveGuidanceIncludesRecoveryLintAndSeparateDeviceChecks
    contract: "Route archive changes to the existing recovery component, Android release lint and the separately reported device check."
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

`CHESS-NATIVE-HARD-ALEKHINE-ORACLE` links the source change to a component proof for the exact position and both Stockfish horizons. The diagnostic guide defines how to measure the result. [Native Hard diagnosis](../testing/native-diagnostics.md#independent-oracle)
