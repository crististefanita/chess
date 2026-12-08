# Verifying saved progress on Android

## Overview

Puzzle progress follows chapter and puzzle IDs when a catalog changes. Start with the store tests. Use an install-over probe to observe the old install's real on-disk state opening in a new signed APK. [Puzzle progress contract](../README.md#puzzle-progress) · [Release qualification](../../release/README.md#qualification-and-publication)

## Component selection

- `QuestStoreTest#trainingExpansionRestoresAnExistingCursorAndAwardById` checks the stored ID, bookmark and score after catalog expansion.
- `QuestStoreTest#restoresLegacyPliesAndMigratesOnlyTheSelectedQuest` checks checkpoint migration and the unchanged neighboring records.
- `QuestStoreTest#aRejectedFinishDoesNotPublishPartialProgressOrRewards` checks a refused write. `QuestStoreTest#intermezzoKeepsItsCursorAndOnlyAwardsTheFirstCompletion` checks repeat-solve rewards. [Store tests](../../../atf-tests/src/test/java/ro/atf/chess/QuestStoreTest.java)

## Signed upgrade probe

Reserve a clean emulator and prepare the published APK and candidate. Use one application ID and signing certificate for the install-over. Keep the two binary identities with the measurements.

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":20,"padding":8}}}%%
sequenceDiagram
    accTitle: Compare saved progress across a signed upgrade
    accDescr: Save a fixture in the published APK, install the candidate over the same package and compare restored state by puzzle ID.
    participant A as Published APK
    participant D as Android data
    participant B as Candidate APK
    A->>D: Save the profile and record baseline
    Note over A,D: Record the first install time, version and PID
    Note over A,D: Stop the old process before upgrading
    Note over D,B: Install the candidate with adb install -r
    B->>D: Read the same package data in a new process
    D-->>B: Restore progress and cursor by puzzle ID
    Note over D,B: Compare the new version and PID with the old installation
```

<details>
<summary><strong>Legend — identity, catalog and exact observations</strong></summary>

- **Install identity.** Verify the candidate version code, original first-install time and distinct PIDs. A restart on the same APK only measures process recovery. A fresh install measures initialization.
- **Before and after.** Compare current and solved IDs, YAML positions, points, streak, the assisted attempt, cursor and pending defense. Include a completed chapter when the catalog changes. Compare **Next** after restoration.
- **When the catalog changes.** An existing ID retains its cursor even when its rank changes. For a removed ID, the store prefers its chapter when still present and picks the first unsolved puzzle in the selected order, or the first entry if all are solved. With no saved ID it starts at the first entry.
- **Evidence.** Save the original observations with APK and process identities. A signed install-over with observed restoration satisfies the [feedback criterion](../../feedback/README.md#product-verification-priorities).

</details>

<details>
<summary><strong>References — restored state and regression fixtures</strong></summary>

- [QuestStore.java](../../../chess-core/src/main/java/ro/atf/chess/QuestStore.java) · [QuestProgress.java](../../../chess-core/src/main/java/ro/atf/chess/QuestProgress.java)
- [QuestStoreTest.java](../../../atf-tests/src/test/java/ro/atf/chess/QuestStoreTest.java)

</details>

## Historical upgrade notes

<details>
<summary><strong>0.9.0 to 0.10.0 evidence described by the original guide</strong></summary>

- On the upgrade from 0.9.0 to 0.10.0, `mate-008` reopened at `23/500`, with two solves and 20 points. It was ranked third in the old catalog.
- The Android phase for a restart on the same version checks rank 3 for the data prepared in that version. An upgrade probe verifies the stored ID and its rank in the new YAML.

On API 28, a test profile saved by 0.9.0 kept 105 solved IDs, 1,072 points, the three-solve streak, the assisted attempt, and the saved final move after upgrading. On first opening, Mate in 3 played the second pending defense and kept **Next** disabled until mate.

- Also verify a previously completed mate chapter. `mate-129`, `mate2-024nn`, and `mate3-02YEp` remain last in their chapters, and every new position in these chapters appears before them.
- In the published 0.10.0 APK, Mate in 1 displayed `500/500` with `102/500` solved and **Next** disabled. **Previous** opened the puzzle at `499/500`.

</details>
