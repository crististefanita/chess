# Verifying saved progress on Android

## Overview

Puzzle progress follows chapter and puzzle IDs when a catalog changes. Start with the store tests. Use an install-over probe to observe the old install's real on-disk state opening in a new signed APK. [Puzzle progress contract](../README.md#puzzle-progress) · [Release qualification](../../release/README.md#qualification-and-publication)

## Component selection

- `QuestStoreTest#trainingExpansionRestoresAnExistingCursorAndAwardById` checks the stored ID, bookmark and score after catalog expansion.
- `QuestStoreTest#restoresLegacyPliesAndMigratesOnlyTheSelectedQuest` checks checkpoint migration and the unchanged neighboring records.
- `QuestStoreTest#aRejectedFinishDoesNotPublishPartialProgressOrRewards` checks a refused write. `QuestStoreTest#intermezzoKeepsItsCursorAndOnlyAwardsTheFirstCompletion` checks repeat-solve rewards. [Store tests](../../../atf-tests/src/test/java/ro/atf/chess/QuestStoreTest.java)

## Signed upgrade probe

1. Reserve a clean emulator. Use the published APK and the candidate with the same application ID and signing certificate. Record both versions and identify both binaries.
2. Install the published APK and create a small saved profile. Record the current and solved IDs, YAML catalog positions, points, streak, an assisted attempt and a pending defense. Include a completed chapter when the catalog changes.
3. Stop the process. Install the candidate over the existing package with `adb install -r` and open it in a new process. Verify the candidate version code, original first-install time and distinct process IDs. Read the stored puzzle ID in the new catalog and compare rewards, cursor, pending defense and **Next** behavior.
4. Save the original observations, APK and process identities, and the compared values together. The current [feedback criterion](../../feedback/README.md#product-verification-priorities) closes on a signed upgrade with observed state restoration. A fresh install or a restart on the same APK supplies its own evidence.

## Historical upgrade notes

<details>
<summary><strong>0.9.0 to 0.10.0 evidence described by the original guide</strong></summary>

- On the upgrade from 0.9.0 to 0.10.0, `mate-008` reopened at `23/500`, with two solves and 20 points. It was ranked third in the old catalog.
- The Android phase for a restart on the same version checks rank 3 for the data prepared in that version. An upgrade probe verifies the stored ID and its rank in the new YAML.

On API 28, a test profile saved by 0.9.0 kept 105 solved IDs, 1,072 points, the three-solve streak, the assisted attempt, and the saved final move after upgrading. On first opening, Mate in 3 played the second pending defense and kept **Next** disabled until mate.

- Also verify a previously completed mate chapter. `mate-129`, `mate2-024nn`, and `mate3-02YEp` remain last in their chapters, and every new position in these chapters appears before them.
- In the published 0.10.0 APK, Mate in 1 displayed `500/500` with `102/500` solved and **Next** disabled. **Previous** opened the puzzle at `499/500`.

</details>
